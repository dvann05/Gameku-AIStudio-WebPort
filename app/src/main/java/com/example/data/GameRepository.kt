package com.example.data

import android.content.Context
import com.example.R
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import org.json.JSONArray
import org.json.JSONObject

class GameRepository(
    private val db: FirebaseFirestore? = null,
    private val auth: FirebaseAuth? = null,
    private val appContext: Context? = null
) {
    constructor(context: Context) : this(
        db = FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        ),
        auth = Firebase.auth,
        appContext = context.applicationContext
    )

    private val slotSaveCache = HashMap<String, PlayerSave>(4)

    private fun slotCacheKey(userId: String, slotId: String): String = "$userId:$slotId"

    private fun requireDb(): FirebaseFirestore =
        db ?: throw IllegalStateException("Mode Offline: Fitur multiplayer memerlukan koneksi Firebase.")

    private fun requireUserId(): String {
        return auth?.currentUser?.uid
            ?: throw IllegalStateException("Mode Offline: Masuk dengan Google untuk fitur online.")
    }

    private fun sanitizeName(raw: String): String {
        val cleaned = raw.trim().replace(Regex("\\s+"), " ").take(30)
        return if (cleaned.isBlank()) "Perintis Lembah" else cleaned
    }

    private fun saveDocRef(userId: String, slotId: String = DEFAULT_SLOT_ID) =
        requireDb().collection("users").document(userId).collection("game_saves").document(slotId)

    private fun saveCollectionRef(userId: String) =
        requireDb().collection("users").document(userId).collection("game_saves")

    private fun profileDocRef(userId: String) =
        requireDb().collection("realm_profiles").document(userId)

    private fun localSaveKey(userId: String, slotId: String = DEFAULT_SLOT_ID): String =
        if (slotId == DEFAULT_SLOT_ID) "save_$userId" else "save_${userId}_$slotId"

    private fun localFurnitureKey(userId: String, slotId: String = DEFAULT_SLOT_ID): String =
        if (slotId == DEFAULT_SLOT_ID) "furniture_$userId" else "furniture_${userId}_$slotId"

    // --- 0. MULTI-CHARACTER SLOTS (4 SLOTS PER GOOGLE ACCOUNT) ---

    suspend fun loadCharacterSlots(userId: String): List<CharacterSlotInfo> {
        val cloudBySlot = mutableMapOf<String, PlayerSave>()
        if (db != null) {
            try {
                val uid = requireUserId()
                if (uid == userId) {
                    val snap = saveCollectionRef(userId).get().await()
                    for (doc in snap.documents) {
                        if (doc.id in CHARACTER_SLOT_IDS && doc.exists()) {
                            runCatching { parsePlayerSave(doc, userId) }.getOrNull()?.let { parsed ->
                                cloudBySlot[doc.id] = parsed
                            }
                        }
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                handleFirestoreError(e, OperationType.LIST, "users/$userId/game_saves")
            }
        }

        return CHARACTER_SLOT_IDS.mapIndexed { index, slotId ->
            val cloud = cloudBySlot[slotId]
            val local = loadLocalSaveOrNull(userId, slotId)
            val chosen = when {
                cloud != null && local != null ->
                    if (isLocalMoreProgressed(local, cloud)) local else cloud
                cloud != null -> cloud
                local != null -> local
                else -> null
            }
            if (chosen != null) {
                persistLocalSave(chosen, sync = false, slotId = slotId)
            }
            CharacterSlotInfo(
                slotIndex = index,
                slotId = slotId,
                save = chosen
            )
        }
    }

    suspend fun createCharacterInSlot(
        userId: String,
        slotId: String,
        displayName: String,
        gender: String = CharacterAppearance.GENDER_MALE
    ): Result<PlayerSave> {
        val cleanName = sanitizeName(displayName)
        val safeGender = when (gender) {
            CharacterAppearance.GENDER_FEMALE_SWORD -> CharacterAppearance.GENDER_FEMALE_SWORD
            CharacterAppearance.GENDER_MAGE -> CharacterAppearance.GENDER_MAGE
            else -> CharacterAppearance.GENDER_MALE
        }
        val starterWeaponId = if (safeGender == CharacterAppearance.GENDER_MAGE) "staff_01" else "sword_01"
        val starterInv = PlayerSave().inventory
            .filterKeys { it != "sword_01" && it != "staff_01" } + (starterWeaponId to 1L)
        val initial = PlayerSave(
            userId = userId,
            displayName = cleanName,
            inventory = starterInv,
            appearance = CharacterAppearance(
                gender = safeGender,
                characterCreated = true
            )
        ).let { it.copy(powerScore = it.computePowerScore()) }
        slotSaveCache[slotCacheKey(userId, slotId)] = initial
        persistLocalSave(initial, sync = true, slotId = slotId)
        if (db == null) {
            return Result.success(initial)
        }
        val path = "users/$userId/game_saves/$slotId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Sesi pengguna tidak cocok." }
            saveDocRef(userId, slotId).set(buildSaveCreateMap(initial)).await()
            runCatching { syncRealmProfile(initial) }
            Result.success(initial)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            // Keep locally created character playable even if cloud write is temporarily offline
            Result.success(initial)
        }
    }

    suspend fun deleteCharacterSlot(userId: String, slotId: String): Result<Unit> {
        val prefs = appContext?.getSharedPreferences("gameku_local_save", Context.MODE_PRIVATE)
        prefs?.edit()
            ?.remove(localSaveKey(userId, slotId))
            ?.remove(localFurnitureKey(userId, slotId))
            ?.commit()
        slotSaveCache.remove(slotCacheKey(userId, slotId))
        if (db == null) return Result.success(Unit)
        val path = "users/$userId/game_saves/$slotId"
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Sesi pengguna tidak cocok." }
            saveDocRef(userId, slotId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // --- 1. LOAD OR INITIALIZE PRIVATE GAME SAVE ---

    suspend fun loadOrCreateSave(
        userId: String,
        defaultName: String,
        slotId: String = DEFAULT_SLOT_ID
    ): Result<PlayerSave> {
        if (db == null) {
            val loaded = loadLocalSave(userId, defaultName, slotId)
            slotSaveCache[slotCacheKey(userId, slotId)] = loaded
            return Result.success(loaded)
        }
        val path = "users/$userId/game_saves/$slotId"
        val localBackup = loadLocalSaveOrNull(userId, slotId)
        return try {
            val uid = requireUserId()
            check(uid == userId) { "Sesi pengguna tidak cocok." }
            val snapshot = saveDocRef(userId, slotId).get().await()
            if (snapshot.exists()) {
                val cloudSave = parsePlayerSave(snapshot, userId)
                val chosen = if (localBackup != null && isLocalMoreProgressed(localBackup, cloudSave)) {
                    runCatching {
                        saveDocRef(userId, slotId).update(buildSaveUpdateMap(localBackup)).await()
                        syncRealmProfile(localBackup)
                    }
                    localBackup
                } else {
                    cloudSave
                }
                slotSaveCache[slotCacheKey(userId, slotId)] = chosen
                persistLocalSave(chosen, slotId = slotId)
                Result.success(chosen)
            } else {
                val cleanName = sanitizeName(defaultName)
                val initial = (localBackup ?: PlayerSave(
                    userId = userId,
                    displayName = cleanName
                )).let { it.copy(powerScore = it.computePowerScore()) }
                slotSaveCache[slotCacheKey(userId, slotId)] = initial
                persistLocalSave(initial, slotId = slotId)
                runCatching {
                    val payload = buildSaveCreateMap(initial)
                    saveDocRef(userId, slotId).set(payload).await()
                    syncRealmProfile(initial)
                }
                Result.success(initial)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, path)
            val fallback = localBackup ?: loadLocalSave(userId, defaultName, slotId)
            slotSaveCache[slotCacheKey(userId, slotId)] = fallback
            persistLocalSave(fallback, slotId = slotId)
            Result.success(fallback)
        }
    }

    suspend fun savePlayerProgress(
        save: PlayerSave,
        slotId: String = DEFAULT_SLOT_ID
    ): Result<Unit> {
        val normalized = save.copy(
            displayName = sanitizeName(save.displayName),
            gold = save.gold.coerceIn(0L, 99999999L),
            xp = save.xp.coerceIn(0L, 99999999L),
            level = save.level.coerceIn(1L, 999L),
            energy = save.energy.coerceIn(0L, save.maxEnergy),
            houseLevel = save.houseLevel.coerceIn(1L, 12L),
            axeLevel = save.axeLevel.coerceIn(1L, 5L),
            pickaxeLevel = save.pickaxeLevel.coerceIn(1L, 5L),
            rodLevel = save.rodLevel.coerceIn(1L, 5L),
            swordLevel = save.swordLevel.coerceIn(1L, 5L),
            powerScore = save.computePowerScore()
        )
        // Always persist locally first so progress is never lost on network/rules failure
        slotSaveCache[slotCacheKey(save.userId, slotId)] = normalized
        persistLocalSave(normalized, slotId = slotId)
        if (db == null) {
            return Result.success(Unit)
        }
        val path = "users/${save.userId}/game_saves/$slotId"
        return try {
            val uid = requireUserId()
            check(uid == save.userId) { "Sesi pengguna tidak cocok." }
            val docRef = saveDocRef(uid, slotId)
            val existing = docRef.get().await()
            if (existing.exists()) {
                docRef.update(buildSaveUpdateMap(normalized)).await()
            } else {
                docRef.set(buildSaveCreateMap(normalized)).await()
            }
            syncRealmProfile(normalized)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    private suspend fun syncRealmProfile(save: PlayerSave): Result<Unit> {
        val path = "realm_profiles/${save.userId}"
        return try {
            val uid = requireUserId()
            check(uid == save.userId)
            val docRef = profileDocRef(uid)
            val existing = docRef.get().await()
            val cleanName = sanitizeName(save.displayName)
            val title = save.activeDisplayTitle.take(40)
            if (existing.exists()) {
                docRef.update(
                    mapOf(
                        "displayName" to cleanName,
                        "title" to title,
                        "houseLevel" to save.houseLevel.coerceIn(1L, 12L),
                        "powerScore" to save.powerScore.coerceIn(0L, 99999999L),
                        "gold" to save.gold.coerceIn(0L, 99999999L),
                        "level" to save.level.coerceIn(1L, 999L),
                        "structuresCount" to save.structures.size.coerceAtMost(10).toLong(),
                        "outfitId" to save.appearance.outfitId.take(40),
                        "hatId" to save.appearance.hatId.take(40),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            } else {
                docRef.set(
                    mapOf(
                        "userId" to uid,
                        "displayName" to cleanName,
                        "title" to title,
                        "houseLevel" to save.houseLevel.coerceIn(1L, 12L),
                        "powerScore" to save.powerScore.coerceIn(0L, 99999999L),
                        "gold" to save.gold.coerceIn(0L, 99999999L),
                        "level" to save.level.coerceIn(1L, 999L),
                        "structuresCount" to save.structures.size.coerceAtMost(10).toLong(),
                        "outfitId" to save.appearance.outfitId.take(40),
                        "hatId" to save.appearance.hatId.take(40),
                        "visibility" to "public",
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, path)
            Result.failure(e)
        }
    }

    // --- 2. PUBLIC LEADERBOARD (SOVEREIGN POWER RANKINGS) ---

    fun observeRealmLeaderboard(): Flow<List<RealmProfile>> = flow {
        if (db == null) {
            emit(emptyList())
            return@flow
        }
        val uid = requireUserId()
        val path = "realm_profiles"
        emitAll(
            requireDb().collection(path)
                .whereEqualTo("visibility", "public")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        RealmProfile::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.powerScore }
                }
                .catch { error ->
                    logFlowError(error, OperationType.LIST, path, uid)
                    throw error
                }
        )
    }

    // --- 3. PLAYER-TO-PLAYER TRADE MARKETPLACE ---

    fun observeOpenTradeListings(): Flow<List<TradeListing>> = flow {
        if (db == null) {
            emit(emptyList())
            return@flow
        }
        val uid = requireUserId()
        val path = "trade_listings"
        emitAll(
            requireDb().collection(path)
                .whereEqualTo("status", "OPEN")
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        TradeListing::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .catch { error ->
                    logFlowError(error, OperationType.LIST, path, uid)
                    throw error
                }
        )
    }

    fun observeMySellerListings(userId: String): Flow<List<TradeListing>> = flow {
        if (db == null) {
            emit(emptyList())
            return@flow
        }
        val uid = requireUserId()
        check(uid == userId)
        val path = "trade_listings"
        emitAll(
            requireDb().collection(path)
                .whereEqualTo("sellerId", userId)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        TradeListing::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    ).sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .catch { error ->
                    logFlowError(error, OperationType.LIST, path, uid)
                    throw error
                }
        )
    }

    suspend fun createTradeListing(
        sellerName: String,
        itemId: String,
        quantity: Int,
        priceGold: Int
    ): Result<String> {
        val path = "trade_listings"
        return try {
            val uid = requireUserId()
            require(itemId.isNotBlank() && itemId.length <= 40) { "Item tidak valid." }
            require(quantity in 1..999) { "Jumlah harus 1-999." }
            require(priceGold in 1..999999) { "Harga harus 1-999999 emas." }
            val docRef = requireDb().collection(path).document()
            val payload = mapOf(
                "sellerId" to uid,
                "sellerName" to sanitizeName(sellerName),
                "itemId" to itemId,
                "quantity" to quantity.toLong(),
                "priceGold" to priceGold.toLong(),
                "status" to "OPEN",
                "sellerClaimed" to false,
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun buyTradeListing(listingId: String, buyerName: String): Result<TradeListing> {
        val path = "trade_listings/$listingId"
        return try {
            val uid = requireUserId()
            require(listingId.isNotBlank()) { "ID listing tidak valid." }
            val docRef = requireDb().collection("trade_listings").document(listingId)
            val cleanBuyer = sanitizeName(buyerName)
            val purchased = requireDb().runTransaction { tx ->
                val snap = tx.get(docRef)
                if (!snap.exists()) throw IllegalStateException("Dagangan sudah tidak tersedia.")
                val status = snap.getString("status") ?: ""
                val sellerId = snap.getString("sellerId") ?: ""
                if (status != "OPEN") throw IllegalStateException("Dagangan ini sudah terjual atau dibatalkan.")
                if (sellerId == uid) throw IllegalStateException("Tidak dapat membeli dagangan sendiri.")
                tx.update(
                    docRef,
                    mapOf(
                        "status" to "SOLD",
                        "buyerId" to uid,
                        "buyerName" to cleanBuyer,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                TradeListing(
                    id = snap.id,
                    sellerId = sellerId,
                    sellerName = snap.getString("sellerName") ?: "",
                    itemId = snap.getString("itemId") ?: "",
                    quantity = snap.getLong("quantity") ?: 1L,
                    priceGold = snap.getLong("priceGold") ?: 1L,
                    status = "SOLD",
                    buyerId = uid,
                    buyerName = cleanBuyer,
                    sellerClaimed = false
                )
            }.await()
            Result.success(purchased)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun cancelTradeListing(listingId: String): Result<Unit> {
        val path = "trade_listings/$listingId"
        return try {
            requireUserId()
            require(listingId.isNotBlank())
            requireDb().collection("trade_listings").document(listingId).update(
                mapOf(
                    "status" to "CANCELLED",
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun claimTradeProceeds(listingId: String): Result<Unit> {
        val path = "trade_listings/$listingId"
        return try {
            requireUserId()
            require(listingId.isNotBlank())
            requireDb().collection("trade_listings").document(listingId).update(
                mapOf(
                    "sellerClaimed" to true,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // --- 4. VILLAGE SOCIAL CHAT ---

    fun observeVillageMessages(): Flow<List<VillageMessage>> = flow {
        if (db == null) {
            emit(emptyList())
            return@flow
        }
        val uid = requireUserId()
        val path = "village_messages"
        emitAll(
            requireDb().collection(path)
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .limit(80)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        VillageMessage::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                        .filter { it.channel == "valley_plaza" || it.channel.isBlank() }
                        .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .catch { error ->
                    logFlowError(error, OperationType.LIST, path, uid)
                    throw error
                }
        )
    }

    suspend fun sendVillageMessage(
        senderName: String,
        senderTitle: String,
        rawText: String
    ): Result<Unit> {
        val path = "village_messages"
        return try {
            val uid = requireUserId()
            val text = rawText.trim().take(200)
            require(text.isNotEmpty()) { "Pesan tidak boleh kosong." }
            val docRef = requireDb().collection(path).document()
            docRef.set(
                mapOf(
                    "senderId" to uid,
                    "senderName" to sanitizeName(senderName),
                    "senderTitle" to senderTitle.trim().take(40).ifBlank { "Perintis Lembah" },
                    "channel" to "valley_plaza",
                    "text" to text,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun deleteVillageMessage(messageId: String): Result<Unit> {
        val path = "village_messages/$messageId"
        return try {
            requireUserId()
            require(messageId.isNotBlank())
            requireDb().collection("village_messages").document(messageId).delete().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, path)
            Result.failure(e)
        }
    }

    // --- 5. MULTIPLAYER CO-OP PARTIES ---

    fun observeOpenParties(): Flow<List<PartyGroup>> = flow {
        if (db == null) {
            emit(emptyList())
            return@flow
        }
        val uid = requireUserId()
        val path = "parties"
        emitAll(
            requireDb().collection(path)
                .whereEqualTo("status", "OPEN")
                .snapshots()
                .map { snapshot ->
                    snapshot.documents.mapNotNull { parseParty(it) }
                        .sortedByDescending { it.createdAt ?: Timestamp(0, 0) }
                }
                .catch { error ->
                    logFlowError(error, OperationType.LIST, path, uid)
                    throw error
                }
        )
    }

    fun observeMyParties(userId: String): Flow<List<PartyGroup>> = flow {
        if (db == null) {
            emit(emptyList())
            return@flow
        }
        val uid = requireUserId()
        check(uid == userId)
        val path = "parties"
        emitAll(
            requireDb().collection(path)
                .whereArrayContains("memberUids", userId)
                .snapshots()
                .map { snapshot ->
                    snapshot.documents.mapNotNull { parseParty(it) }
                        .filter { it.status == "OPEN" }
                        .sortedByDescending { it.updatedAt ?: Timestamp(0, 0) }
                }
                .catch { error ->
                    logFlowError(error, OperationType.LIST, path, uid)
                    throw error
                }
        )
    }

    suspend fun createParty(
        partyName: String,
        targetActivity: String,
        leaderInfo: PartyMemberInfo
    ): Result<String> {
        val path = "parties"
        return try {
            val uid = requireUserId()
            val cleanTitle = partyName.trim().replace(Regex("\\s+"), " ").take(30)
            require(cleanTitle.length >= 2) { "Nama party minimal 2 karakter." }
            val activity = if (targetActivity in listOf("HUNT", "RAID", "EXPLORE")) targetActivity else "HUNT"
            val docRef = requireDb().collection(path).document()
            val payload = mapOf(
                "leaderId" to uid,
                "leaderName" to sanitizeName(leaderInfo.displayName),
                "partyName" to cleanTitle,
                "targetActivity" to activity,
                "status" to "OPEN",
                "memberUids" to listOf(uid),
                "members" to mapOf(uid to leaderInfo.copy(uid = uid, displayName = sanitizeName(leaderInfo.displayName)).toMap()),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            docRef.set(payload).await()
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun joinParty(partyId: String, memberInfo: PartyMemberInfo): Result<Unit> {
        val path = "parties/$partyId"
        return try {
            val uid = requireUserId()
            require(partyId.isNotBlank())
            val docRef = requireDb().collection("parties").document(partyId)
            val cleanInfo = memberInfo.copy(uid = uid, displayName = sanitizeName(memberInfo.displayName))
            requireDb().runTransaction { tx ->
                val snap = tx.get(docRef)
                if (!snap.exists()) throw IllegalStateException("Party tidak ditemukan.")
                val status = snap.getString("status") ?: "CLOSED"
                if (status != "OPEN") throw IllegalStateException("Party sudah ditutup.")
                val existingUids = (snap.get("memberUids") as? List<*>)?.mapNotNull { it as? String } ?: emptyList()
                if (existingUids.contains(uid)) return@runTransaction
                if (existingUids.size >= 4) throw IllegalStateException("Party sudah penuh (4/4 pemain).")
                val existingMembers = ((snap.get("members") as? Map<*, *>) ?: emptyMap<Any, Any>())
                    .entries.mapNotNull { (k, v) ->
                        val key = k as? String ?: return@mapNotNull null
                        val value = v as? Map<*, *> ?: return@mapNotNull null
                        key to value
                    }.toMap().toMutableMap()
                existingMembers[uid] = cleanInfo.toMap()
                tx.update(
                    docRef,
                    mapOf(
                        "memberUids" to (existingUids + uid),
                        "members" to existingMembers,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }.await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun leaveParty(partyId: String): Result<Unit> {
        val path = "parties/$partyId"
        return try {
            val uid = requireUserId()
            require(partyId.isNotBlank())
            val docRef = requireDb().collection("parties").document(partyId)
            requireDb().runTransaction { tx ->
                val snap = tx.get(docRef)
                if (!snap.exists()) return@runTransaction
                if (snap.getString("status") != "OPEN") return@runTransaction
                val leaderId = snap.getString("leaderId") ?: ""
                if (leaderId == uid) {
                    tx.update(
                        docRef,
                        mapOf(
                            "status" to "CLOSED",
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                    return@runTransaction
                }
                val existingUids = (snap.get("memberUids") as? List<*>)?.mapNotNull { it as? String } ?: emptyList()
                if (!existingUids.contains(uid)) return@runTransaction
                val nextUids = existingUids.filter { it != uid }
                val existingMembers = ((snap.get("members") as? Map<*, *>) ?: emptyMap<Any, Any>())
                    .entries.mapNotNull { (k, v) ->
                        val key = k as? String ?: return@mapNotNull null
                        val value = v as? Map<*, *> ?: return@mapNotNull null
                        if (key == uid) null else key to value
                    }.toMap()
                tx.update(
                    docRef,
                    mapOf(
                        "memberUids" to nextUids,
                        "members" to existingMembers,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }.await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun syncPartyMemberPosition(partyId: String, memberInfo: PartyMemberInfo): Result<Unit> {
        if (db == null) return Result.success(Unit)
        val path = "parties/$partyId"
        return try {
            val uid = requireUserId()
            require(partyId.isNotBlank())
            val cleanInfo = memberInfo.copy(uid = uid, displayName = sanitizeName(memberInfo.displayName))
            requireDb().collection("parties").document(partyId).update(
                mapOf(
                    "members.$uid" to cleanInfo.toMap(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // --- 6. MULTIPLAYER CO-OP BOSS RAIDS ---

    fun observeBossRaids(): Flow<List<BossRaidSession>> = flow {
        if (db == null) {
            emit(emptyList())
            return@flow
        }
        val uid = requireUserId()
        val path = "boss_raids"
        emitAll(
            requireDb().collection(path)
                .whereEqualTo("visibility", "public")
                .limit(20)
                .snapshots()
                .map { snapshot ->
                    snapshot.documents.mapNotNull { parseBossRaid(it) }
                        .sortedWith(
                            compareBy<BossRaidSession> { if (it.status == "ACTIVE") 0 else 1 }
                                .thenByDescending { it.createdAt ?: Timestamp(0, 0) }
                        )
                }
                .catch { error ->
                    logFlowError(error, OperationType.LIST, path, uid)
                    throw error
                }
        )
    }

    suspend fun summonBossRaid(
        bossDef: RaidBossDef,
        creatorName: String,
        partyId: String?
    ): Result<String> {
        val path = "boss_raids"
        return try {
            val uid = requireUserId()
            val cleanCreator = sanitizeName(creatorName)
            val docRef = requireDb().collection(path).document()
            val payload = mutableMapOf<String, Any>(
                "bossId" to bossDef.id,
                "bossName" to bossDef.name.take(40),
                "tier" to bossDef.tier.toLong(),
                "maxHp" to bossDef.maxHp,
                "currentHp" to bossDef.maxHp,
                "status" to "ACTIVE",
                "visibility" to "public",
                "creatorId" to uid,
                "creatorName" to cleanCreator,
                "participantUids" to listOf(uid),
                "contributions" to mapOf(
                    uid to mapOf("displayName" to cleanCreator, "damage" to 0L)
                ),
                "claimedUids" to emptyList<String>(),
                "createdAt" to FieldValue.serverTimestamp(),
                "updatedAt" to FieldValue.serverTimestamp()
            )
            if (!partyId.isNullOrBlank()) {
                payload["partyId"] = partyId.take(128)
            }
            docRef.set(payload).await()
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, path)
            Result.failure(e)
        }
    }

    suspend fun surrenderBossRaid(raidId: String): Result<Unit> {
        return try {
            requireUserId()
            requireDb().collection("boss_raids").document(raidId)
                .update(
                    mapOf(
                        "status" to "SURRENDERED",
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun dealRaidBossDamage(
        raidId: String,
        attackerName: String,
        damage: Long
    ): Result<Boolean> {
        val path = "boss_raids/$raidId"
        return try {
            val uid = requireUserId()
            require(raidId.isNotBlank() && damage > 0L)
            val cleanName = sanitizeName(attackerName)
            val docRef = requireDb().collection("boss_raids").document(raidId)
            val defeatedNow = requireDb().runTransaction { tx ->
                val snap = tx.get(docRef)
                if (!snap.exists()) return@runTransaction false
                val status = snap.getString("status") ?: "DEFEATED"
                val curHp = (snap.get("currentHp") as? Number)?.toLong() ?: 0L
                if (status != "ACTIVE" || curHp <= 0L) return@runTransaction false

                val existingParticipants = (snap.get("participantUids") as? List<*>)
                    ?.mapNotNull { it as? String } ?: emptyList()
                val nextParticipants = if (existingParticipants.contains(uid)) {
                    existingParticipants
                } else {
                    if (existingParticipants.size >= 12) throw IllegalStateException("Ruang raid penuh (maks 12 pemain).")
                    existingParticipants + uid
                }

                val existingContribs = ((snap.get("contributions") as? Map<*, *>) ?: emptyMap<Any, Any>())
                    .entries.mapNotNull { (k, v) ->
                        val key = k as? String ?: return@mapNotNull null
                        val map = v as? Map<*, *> ?: return@mapNotNull null
                        key to map
                    }.toMap().toMutableMap()

                val prevDmg = ((existingContribs[uid]?.get("damage")) as? Number)?.toLong() ?: 0L
                val appliedDmg = damage.coerceAtMost(curHp)
                val nextHp = (curHp - appliedDmg).coerceAtLeast(0L)
                val nextStatus = if (nextHp == 0L) "DEFEATED" else "ACTIVE"

                existingContribs[uid] = mapOf(
                    "displayName" to cleanName,
                    "damage" to (prevDmg + appliedDmg)
                )

                tx.update(
                    docRef,
                    mapOf(
                        "currentHp" to nextHp,
                        "status" to nextStatus,
                        "participantUids" to nextParticipants,
                        "contributions" to existingContribs,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                nextHp == 0L
            }.await()
            Result.success(defeatedNow)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    suspend fun claimRaidBossReward(raidId: String): Result<Unit> {
        val path = "boss_raids/$raidId"
        return try {
            val uid = requireUserId()
            require(raidId.isNotBlank())
            val docRef = requireDb().collection("boss_raids").document(raidId)
            requireDb().runTransaction { tx ->
                val snap = tx.get(docRef)
                if (!snap.exists()) throw IllegalStateException("Data Raid tidak ditemukan.")
                val status = snap.getString("status") ?: "ACTIVE"
                if (status != "DEFEATED") throw IllegalStateException("Bos Raid belum dikalahkan.")
                val participants = (snap.get("participantUids") as? List<*>)?.mapNotNull { it as? String } ?: emptyList()
                if (!participants.contains(uid)) throw IllegalStateException("Kamu harus ikut menyerang Bos Raid terlebih dahulu.")
                val claimed = (snap.get("claimedUids") as? List<*>)?.mapNotNull { it as? String } ?: emptyList()
                if (claimed.contains(uid)) throw IllegalStateException("Hadiah Raid ini sudah diklaim.")
                tx.update(
                    docRef,
                    mapOf(
                        "claimedUids" to (claimed + uid),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }.await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, path)
            Result.failure(e)
        }
    }

    // --- HELPERS ---

    private fun parseParty(doc: DocumentSnapshot): PartyGroup? {
        val data = doc.data ?: return null
        val uids = (data["memberUids"] as? List<*>)?.mapNotNull { it as? String } ?: emptyList()
        val membersRaw = (data["members"] as? Map<*, *>) ?: emptyMap<Any, Any>()
        val membersMap = membersRaw.entries.mapNotNull { (k, v) ->
            val key = k as? String ?: return@mapNotNull null
            val m = v as? Map<*, *> ?: return@mapNotNull null
            key to PartyMemberInfo.fromMap(key, m)
        }.toMap()
        return PartyGroup(
            id = doc.id,
            leaderId = data["leaderId"] as? String ?: "",
            leaderName = data["leaderName"] as? String ?: "Pemimpin",
            partyName = data["partyName"] as? String ?: "Tim Petualang",
            targetActivity = data["targetActivity"] as? String ?: "HUNT",
            status = data["status"] as? String ?: "OPEN",
            memberUids = uids,
            members = membersMap,
            createdAt = doc.getTimestamp("createdAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE),
            updatedAt = doc.getTimestamp("updatedAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
        )
    }

    private fun parseBossRaid(doc: DocumentSnapshot): BossRaidSession? {
        val data = doc.data ?: return null
        val participants = (data["participantUids"] as? List<*>)?.mapNotNull { it as? String } ?: emptyList()
        val claimed = (data["claimedUids"] as? List<*>)?.mapNotNull { it as? String } ?: emptyList()
        val contribs = ((data["contributions"] as? Map<*, *>) ?: emptyMap<Any, Any>())
            .entries.mapNotNull { (k, v) ->
                val uid = k as? String ?: return@mapNotNull null
                val m = v as? Map<*, *> ?: return@mapNotNull null
                RaidContribution(
                    uid = uid,
                    displayName = m["displayName"] as? String ?: "Petualang",
                    damage = (m["damage"] as? Number)?.toLong() ?: 0L
                )
            }.sortedByDescending { it.damage }

        return BossRaidSession(
            id = doc.id,
            bossId = data["bossId"] as? String ?: "golem_titan",
            bossName = data["bossName"] as? String ?: "Bos Raid",
            tier = (data["tier"] as? Number)?.toInt() ?: 1,
            maxHp = (data["maxHp"] as? Number)?.toLong() ?: 2600L,
            currentHp = (data["currentHp"] as? Number)?.toLong() ?: 0L,
            status = data["status"] as? String ?: "ACTIVE",
            visibility = data["visibility"] as? String ?: "public",
            creatorId = data["creatorId"] as? String ?: "",
            creatorName = data["creatorName"] as? String ?: "Perintis",
            partyId = data["partyId"] as? String,
            participantUids = participants,
            contributions = contribs,
            claimedUids = claimed,
            createdAt = doc.getTimestamp("createdAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE),
            updatedAt = doc.getTimestamp("updatedAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
        )
    }

    private fun logFlowError(error: Throwable, op: OperationType, path: String, uid: String) {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) return
        val ex = firestoreError ?: (error as? Exception)
        if (ex != null && auth?.currentUser?.uid == uid) {
            handleFirestoreError(ex, op, path)
        }
    }

    private fun buildSaveCreateMap(save: PlayerSave): Map<String, Any> =
        buildSaveUpdateMap(save) + mapOf(
            "userId" to save.userId,
            "createdAt" to FieldValue.serverTimestamp()
        )

    private fun buildSaveUpdateMap(save: PlayerSave, forCloud: Boolean = true): Map<String, Any> {
        val maxSta = save.maxEnergy.coerceAtLeast(100L)
        val encodedEnergy = if (forCloud && maxSta > 100L) {
            kotlin.math.round(save.energy.coerceIn(0L, maxSta) * 100.0 / maxSta.toDouble())
                .toLong()
                .coerceIn(0L, 100L)
        } else if (forCloud) {
            save.energy.coerceIn(0L, 100L)
        } else {
            save.energy.coerceIn(0L, maxSta)
        }
        return mapOf(
        "displayName" to sanitizeName(save.displayName),
        "gold" to save.gold.coerceIn(0L, 99999999L),
        "xp" to save.xp.coerceIn(0L, 99999999L),
        "level" to save.level.coerceIn(1L, 999L),
        "energy" to encodedEnergy,
        "houseLevel" to save.houseLevel.coerceIn(1L, 12L),
        "powerScore" to save.powerScore.coerceIn(0L, 99999999L),
        "axeLevel" to save.axeLevel.coerceIn(1L, 5L),
        "pickaxeLevel" to save.pickaxeLevel.coerceIn(1L, 5L),
        "rodLevel" to save.rodLevel.coerceIn(1L, 5L),
        "swordLevel" to save.swordLevel.coerceIn(1L, 5L),
        "inventory" to save.inventory.entries.take(300).associate { it.key to it.value.coerceAtLeast(0L) },
        "structures" to save.structures.take(10),
        "placedStructures" to save.placedStructures.take(10).map { it.toMap() },
        "estateUnlocked" to save.estateUnlocked,
        "pasturePens" to save.pasturePens.take(12).map { it.toMap() },
        "farmPlots" to save.farmPlots.take(32).map { it.toMap() },
        "animals" to save.animals.take(100).map { it.toMap() },
        "questProgress" to save.questProgress.entries.take(40).associate { it.key to it.value.coerceAtLeast(0L) },
        "claimedQuests" to save.claimedQuests.take(40),
        "npcAffinity" to save.npcAffinity.entries.take(20).associate { it.key to it.value.coerceAtLeast(0L) },
        "appearance" to save.appearance.toMap(),
        "ownedCosmetics" to save.ownedCosmetics.distinct().take(40),
        "statPoints" to save.statPoints.coerceIn(0L, 9999L),
        "statStr" to save.statStr.coerceIn(0L, 9999L),
        "statInt" to save.statInt.coerceIn(0L, 9999L),
        "statVit" to save.statVit.coerceIn(0L, 9999L),
        "statAgi" to save.statAgi.coerceIn(0L, 9999L),
        "statLuk" to save.statLuk.coerceIn(0L, 9999L),
        "statSta" to save.statSta.coerceIn(0L, 9999L),
        "dailyRaidCount" to save.dailyRaidCount.coerceIn(0L, 50L),
        "dailyRaidDate" to save.dailyRaidDate.take(16),
        "updatedAt" to FieldValue.serverTimestamp()
        )
    }

    private fun parsePlayerSave(doc: DocumentSnapshot, fallbackUid: String): PlayerSave {
        val data = doc.data ?: return PlayerSave(userId = fallbackUid)
        val createdAt = doc.getTimestamp("createdAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
        val updatedAt = doc.getTimestamp("updatedAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
        return parsePlayerSaveFromMap(data, fallbackUid, createdAt, updatedAt, isCloudEnergyPct = true)
    }

    private fun parsePlayerSaveFromMap(
        data: Map<String, Any?>,
        fallbackUid: String,
        createdAt: Timestamp? = null,
        updatedAt: Timestamp? = null,
        isCloudEnergyPct: Boolean = false
    ): PlayerSave {
        val rawInv = (data["inventory"] as? Map<*, *>)?.entries?.mapNotNull { (k, v) ->
            val key = k as? String ?: return@mapNotNull null
            val qty = (v as? Number)?.toLong() ?: 0L
            if (qty > 0L) key to qty else null
        }?.toMap() ?: emptyMap()

        val rawStructures = (data["structures"] as? List<*>)?.mapNotNull { it as? String } ?: emptyList()

        val parsedPlacedStructures = (data["placedStructures"] as? List<*>)?.mapNotNull { entry ->
            (entry as? Map<*, *>)?.let { PlacedStructure.fromMap(it) }
        }?.filter { it.structureId.isNotBlank() && it.x > 0f && it.y > 0f } ?: emptyList()

        // Auto-migrate legacy built structures (built before v1.27.1) into inventory so they appear in Tas!
        val migratedInv = rawInv.toMutableMap()
        for (sid in rawStructures) {
            val isPlaced = parsedPlacedStructures.any { it.structureId == sid }
            val itemId = GameCatalog.structureItemId(sid)
            if (!isPlaced && (migratedInv[itemId] ?: 0L) <= 0L) {
                migratedInv[itemId] = 1L
            }
        }

        val rawEstateUnlocked = data["estateUnlocked"] as? Boolean ?: false

        val parsedPens = (data["pasturePens"] as? List<*>)?.mapNotNull { entry ->
            (entry as? Map<*, *>)?.let { PlacedPasturePen.fromMap(it) }
        } ?: emptyList()

        val parsedPlots = (data["farmPlots"] as? List<*>)?.mapNotNull { entry ->
            (entry as? Map<*, *>)?.let { FarmPlotState.fromMap(it) }
        }?.filter { it.x > 0f && it.y > 0f } ?: emptyList()

        val parsedAnimals = (data["animals"] as? List<*>)?.mapNotNull { entry ->
            (entry as? Map<*, *>)?.let { LivestockState.fromMap(it) }
        } ?: emptyList()

        val rawQuests = (data["questProgress"] as? Map<*, *>)?.entries?.mapNotNull { (k, v) ->
            val key = k as? String ?: return@mapNotNull null
            key to ((v as? Number)?.toLong() ?: 0L)
        }?.toMap() ?: emptyMap()

        val rawClaimed = (data["claimedQuests"] as? List<*>)?.mapNotNull { it as? String } ?: emptyList()

        val rawAffinity = (data["npcAffinity"] as? Map<*, *>)?.entries?.mapNotNull { (k, v) ->
            val key = k as? String ?: return@mapNotNull null
            key to ((v as? Number)?.toLong() ?: 0L)
        }?.toMap() ?: emptyMap()

        val parsedAppearance = CharacterAppearance.fromMap(data["appearance"] as? Map<*, *>)
        val parsedCosmetics = ((data["ownedCosmetics"] as? List<*>)?.mapNotNull { it as? String }
            ?: emptyList()).plus(CosmeticCatalog.defaultOwnedIds).distinct()

        val parsedLv = (data["level"] as? Number)?.toLong()?.coerceIn(1L, 999L) ?: 1L
        val rawStr = (data["statStr"] as? Number)?.toLong()?.coerceIn(0L, 9999L) ?: 0L
        val rawInt = (data["statInt"] as? Number)?.toLong()?.coerceIn(0L, 9999L) ?: 0L
        val rawVit = (data["statVit"] as? Number)?.toLong()?.coerceIn(0L, 9999L) ?: 0L
        val rawAgi = (data["statAgi"] as? Number)?.toLong()?.coerceIn(0L, 9999L) ?: 0L
        val rawLuk = (data["statLuk"] as? Number)?.toLong()?.coerceIn(0L, 9999L) ?: 0L
        val rawSta = (data["statSta"] as? Number)?.toLong()?.coerceIn(0L, 9999L) ?: 0L
        val rawDailyRaidCount = (data["dailyRaidCount"] as? Number)?.toLong()?.coerceIn(0L, 50L) ?: 0L
        val rawDailyRaidDate = (data["dailyRaidDate"] as? String)?.take(16) ?: ""
        val rawSp = (data["statPoints"] as? Number)?.toLong()?.coerceIn(0L, 9999L)
            ?: if (parsedLv > 1L && (rawStr + rawInt + rawVit + rawAgi + rawLuk + rawSta) == 0L) (parsedLv - 1L) * 5L else 0L

        val baseSave = PlayerSave(
            userId = data["userId"] as? String ?: fallbackUid,
            displayName = data["displayName"] as? String ?: "Perintis",
            gold = (data["gold"] as? Number)?.toLong() ?: 1000L,
            xp = (data["xp"] as? Number)?.toLong() ?: 0L,
            level = parsedLv,
            energy = (data["energy"] as? Number)?.toLong() ?: 100L,
            houseLevel = (data["houseLevel"] as? Number)?.toLong() ?: 1L,
            powerScore = (data["powerScore"] as? Number)?.toLong() ?: 145L,
            axeLevel = (data["axeLevel"] as? Number)?.toLong() ?: 1L,
            pickaxeLevel = (data["pickaxeLevel"] as? Number)?.toLong() ?: 1L,
            rodLevel = (data["rodLevel"] as? Number)?.toLong() ?: 1L,
            swordLevel = (data["swordLevel"] as? Number)?.toLong() ?: 1L,
            inventory = migratedInv,
            structures = rawStructures,
            placedStructures = parsedPlacedStructures,
            estateUnlocked = rawEstateUnlocked,
            pasturePens = parsedPens,
            farmPlots = parsedPlots,
            animals = parsedAnimals,
            questProgress = rawQuests,
            claimedQuests = rawClaimed,
            npcAffinity = rawAffinity,
            appearance = parsedAppearance,
            ownedCosmetics = parsedCosmetics,
            statPoints = rawSp,
            statStr = rawStr,
            statInt = rawInt,
            statVit = rawVit,
            statAgi = rawAgi,
            statLuk = rawLuk,
            statSta = rawSta,
            dailyRaidCount = rawDailyRaidCount,
            dailyRaidDate = rawDailyRaidDate,
            createdAt = createdAt,
            updatedAt = updatedAt
        )
        val maxSta = baseSave.maxEnergy.coerceAtLeast(100L)
        val decodedEnergy = if (isCloudEnergyPct && maxSta > 100L && baseSave.energy <= 100L) {
            kotlin.math.round(baseSave.energy.coerceIn(0L, 100L) * maxSta.toDouble() / 100.0)
                .toLong()
                .coerceIn(0L, maxSta)
        } else {
            baseSave.energy.coerceIn(0L, maxSta)
        }
        return baseSave.copy(energy = decodedEnergy)
    }

    private fun loadLocalSaveOrNull(userId: String, slotId: String = DEFAULT_SLOT_ID): PlayerSave? {
        val prefs = appContext?.getSharedPreferences("gameku_local_save", Context.MODE_PRIVATE) ?: return null
        val raw = prefs.getString(localSaveKey(userId, slotId), null)
        if (!raw.isNullOrBlank()) {
            try {
                val map = jsonObjectToMap(JSONObject(raw))
                return parsePlayerSaveFromMap(map, userId)
            } catch (_: Exception) {
                // Fall back if corrupted
            }
        }
        return null
    }

    private fun isLocalMoreProgressed(local: PlayerSave, cloud: PlayerSave): Boolean {
        if (local.level != cloud.level) return local.level > cloud.level
        if (local.xp != cloud.xp) return local.xp > cloud.xp
        if (local.houseLevel != cloud.houseLevel) return local.houseLevel > cloud.houseLevel
        if (local.gold != cloud.gold) return local.gold > cloud.gold
        if (local.farmPlots.size != cloud.farmPlots.size) return local.farmPlots.size > cloud.farmPlots.size
        if (local.animals.size != cloud.animals.size) return local.animals.size > cloud.animals.size
        if (local.ownedCosmetics.size != cloud.ownedCosmetics.size) return local.ownedCosmetics.size > cloud.ownedCosmetics.size
        return local.inventory.values.sum() > cloud.inventory.values.sum()
    }

    private fun loadLocalSave(userId: String, defaultName: String, slotId: String = DEFAULT_SLOT_ID): PlayerSave {
        loadLocalSaveOrNull(userId, slotId)?.let { return it }
        return PlayerSave(
            userId = userId,
            displayName = sanitizeName(defaultName)
        ).let { it.copy(powerScore = it.computePowerScore()) }
    }

    fun persistLocalSave(save: PlayerSave, sync: Boolean = true, slotId: String = DEFAULT_SLOT_ID) {
        val prefs = appContext?.getSharedPreferences("gameku_local_save", Context.MODE_PRIVATE) ?: return
        try {
            val map = buildSaveUpdateMap(save, forCloud = false).filterKeys { it != "updatedAt" } + ("userId" to save.userId)
            val json = toJsonValue(map) as JSONObject
            prefs.edit().putString(localSaveKey(save.userId, slotId), json.toString())
                .also { if (sync) it.commit() else it.apply() }
        } catch (_: Exception) {
            // Ignore local storage errors
        }
    }

    fun persistLocalFurniture(
        userId: String,
        items: List<PlacedFurniture>,
        slotId: String = DEFAULT_SLOT_ID
    ) {
        val prefs = appContext?.getSharedPreferences("gameku_local_save", Context.MODE_PRIVATE) ?: return
        try {
            val arr = JSONArray()
            for (f in items.take(64)) {
                arr.put(
                    JSONObject()
                        .put("furnitureId", f.furnitureId)
                        .put("itemId", f.itemId)
                        .put("x", f.x.toDouble())
                        .put("y", f.y.toDouble())
                        .put("rotation", f.rotation.coerceIn(0, 3))
                )
            }
            prefs.edit().putString(localFurnitureKey(userId, slotId), arr.toString()).apply()
        } catch (_: Exception) {
            // Ignore local storage errors
        }
    }

    fun loadLocalFurniture(userId: String, slotId: String = DEFAULT_SLOT_ID): List<PlacedFurniture> {
        val prefs = appContext?.getSharedPreferences("gameku_local_save", Context.MODE_PRIVATE) ?: return emptyList()
        val raw = prefs.getString(localFurnitureKey(userId, slotId), null) ?: return emptyList()
        return try {
            val arr = JSONArray(raw)
            val list = ArrayList<PlacedFurniture>(arr.length())
            for (i in 0 until arr.length()) {
                val obj = arr.optJSONObject(i) ?: continue
                val id = obj.optString("furnitureId")
                val itemId = obj.optString("itemId")
                if (id.isNotBlank() && itemId.isNotBlank()) {
                    list.add(
                        PlacedFurniture(
                            furnitureId = id,
                            itemId = itemId,
                            x = obj.optDouble("x", 560.0).toFloat(),
                            y = obj.optDouble("y", 440.0).toFloat(),
                            rotation = obj.optInt("rotation", 0).coerceIn(0, 3)
                        )
                    )
                }
            }
            list
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun loadLocalFriends(userId: String): Map<String, String> {
        val prefs = appContext?.getSharedPreferences("gameku_local_save", Context.MODE_PRIVATE) ?: return emptyMap()
        val raw = prefs.getString("friends_$userId", null) ?: return emptyMap()
        return try {
            val obj = JSONObject(raw)
            val out = LinkedHashMap<String, String>()
            val keys = obj.keys()
            while (keys.hasNext()) {
                val k = keys.next()
                val v = obj.optString(k, "Petualang")
                if (k.isNotBlank()) out[k] = v
            }
            out
        } catch (_: Exception) {
            emptyMap()
        }
    }

    fun saveLocalFriends(userId: String, friends: Map<String, String>) {
        val prefs = appContext?.getSharedPreferences("gameku_local_save", Context.MODE_PRIVATE) ?: return
        try {
            val obj = JSONObject()
            friends.forEach { (k, v) -> obj.put(k, v) }
            prefs.edit().putString("friends_$userId", obj.toString()).apply()
        } catch (_: Exception) {
            // Ignore local storage errors
        }
    }

    private fun toJsonValue(value: Any?): Any = when (value) {
        null -> JSONObject.NULL
        is Map<*, *> -> JSONObject().apply {
            value.forEach { (k, v) -> if (k is String) put(k, toJsonValue(v)) }
        }
        is List<*> -> JSONArray().apply {
            value.forEach { put(toJsonValue(it)) }
        }
        else -> value
    }

    private fun jsonObjectToMap(obj: JSONObject): Map<String, Any?> {
        val result = mutableMapOf<String, Any?>()
        val keys = obj.keys()
        while (keys.hasNext()) {
            val key = keys.next()
            result[key] = fromJsonValue(obj.opt(key))
        }
        return result
    }

    private fun fromJsonValue(value: Any?): Any? = when (value) {
        null, JSONObject.NULL -> null
        is JSONObject -> jsonObjectToMap(value)
        is JSONArray -> List(value.length()) { idx -> fromJsonValue(value.opt(idx)) }
        else -> value
    }

    companion object {
        const val DEFAULT_SLOT_ID = "primary"
        val CHARACTER_SLOT_IDS = listOf("primary", "slot_2", "slot_3", "slot_4")
    }
}

data class CharacterSlotInfo(
    val slotIndex: Int,
    val slotId: String,
    val save: PlayerSave?
)
