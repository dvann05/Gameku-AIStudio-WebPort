package com.example.data

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

data class FarmPlotState(
    val plotIndex: Int = 0,
    val cropId: String = "",
    val stage: Int = 0, // 0=empty, 1=planted, 2=growing, 3=ripe
    val watered: Boolean = false,
    val plantedAtMs: Long = 0L,
    val x: Float = 0f,
    val y: Float = 0f
) {
    fun toMap(): Map<String, Any> = mapOf(
        "plotIndex" to plotIndex.toLong(),
        "cropId" to cropId,
        "stage" to stage.toLong(),
        "watered" to watered,
        "plantedAtMs" to plantedAtMs,
        "x" to x.toDouble(),
        "y" to y.toDouble()
    )

    companion object {
        fun fromMap(map: Map<*, *>): FarmPlotState = FarmPlotState(
            plotIndex = (map["plotIndex"] as? Number)?.toInt() ?: 0,
            cropId = map["cropId"] as? String ?: "",
            stage = (map["stage"] as? Number)?.toInt() ?: 0,
            watered = map["watered"] as? Boolean ?: false,
            plantedAtMs = (map["plantedAtMs"] as? Number)?.toLong() ?: 0L,
            x = (map["x"] as? Number)?.toFloat() ?: 0f,
            y = (map["y"] as? Number)?.toFloat() ?: 0f
        )
    }
}

data class PlacedPasturePen(
    val penId: String = "",
    val x: Float = 900f,
    val y: Float = 860f,
    val penType: String = "chicken"
) {
    fun toMap(): Map<String, Any> = mapOf(
        "penId" to penId,
        "x" to x.toDouble(),
        "y" to y.toDouble(),
        "penType" to penType
    )

    companion object {
        fun fromMap(map: Map<*, *>): PlacedPasturePen = PlacedPasturePen(
            penId = map["penId"] as? String ?: "pen_${System.currentTimeMillis()}",
            x = (map["x"] as? Number)?.toFloat() ?: 900f,
            y = (map["y"] as? Number)?.toFloat() ?: 860f,
            penType = map["penType"] as? String ?: "chicken"
        )
    }
}

data class LivestockState(
    val animalId: String = "",
    val animalType: String = "chicken",
    val name: String = "Kiki",
    val readyAtMs: Long = 0L,
    val penId: String = ""
) {
    fun toMap(): Map<String, Any> = mapOf(
        "animalId" to animalId,
        "animalType" to animalType,
        "name" to name,
        "readyAtMs" to readyAtMs,
        "penId" to penId
    )

    companion object {
        fun fromMap(map: Map<*, *>): LivestockState = LivestockState(
            animalId = map["animalId"] as? String ?: "",
            animalType = map["animalType"] as? String ?: "chicken",
            name = map["name"] as? String ?: "Ternak",
            readyAtMs = (map["readyAtMs"] as? Number)?.toLong() ?: 0L,
            penId = map["penId"] as? String ?: ""
        )
    }
}

data class PlacedFurniture(
    val furnitureId: String = "",
    val itemId: String = "furn_chair",
    val x: Float = 560f,
    val y: Float = 440f,
    val rotation: Int = 0 // 0=Depan, 1=Belakang, 2=Kiri, 3=Kanan
)

data class PlacedStructure(
    val structureId: String = "",
    val x: Float = 0f,
    val y: Float = 0f
) {
    fun toMap(): Map<String, Any> = mapOf(
        "structureId" to structureId,
        "x" to x.toDouble(),
        "y" to y.toDouble()
    )

    companion object {
        fun fromMap(map: Map<*, *>): PlacedStructure = PlacedStructure(
            structureId = map["structureId"] as? String ?: "",
            x = (map["x"] as? Number)?.toFloat() ?: 0f,
            y = (map["y"] as? Number)?.toFloat() ?: 0f
        )
    }
}

data class PlayerSave(
    val userId: String = "",
    val displayName: String = "Perintis",
    val gold: Long = 1000L,
    val xp: Long = 0L,
    val level: Long = 1L,
    val energy: Long = 100L,
    val houseLevel: Long = 1L,
    val powerScore: Long = 145L,
    val axeLevel: Long = 1L,
    val pickaxeLevel: Long = 1L,
    val rodLevel: Long = 1L,
    val swordLevel: Long = 1L,
    val inventory: Map<String, Long> = mapOf(
        "sword_01" to 1L,
        "wood" to 8L,
        "stone" to 4L,
        "wheat_seed" to 5L,
        "carrot_seed" to 2L,
        "bread" to 20L,
        "health_potion" to 20L,
        "mana_potion" to 10L
    ),
    val structures: List<String> = emptyList(),
    val placedStructures: List<PlacedStructure> = emptyList(),
    val estateUnlocked: Boolean = false,
    val pasturePens: List<PlacedPasturePen> = emptyList(),
    val farmPlots: List<FarmPlotState> = emptyList(),
    val animals: List<LivestockState> = emptyList(),
    val questProgress: Map<String, Long> = emptyMap(),
    val claimedQuests: List<String> = emptyList(),
    val npcAffinity: Map<String, Long> = mapOf("elder_arya" to 10L),
    val appearance: CharacterAppearance = CharacterAppearance(),
    val ownedCosmetics: List<String> = CosmeticCatalog.defaultOwnedIds,
    val statPoints: Long = 0L,
    val statStr: Long = 0L,
    val statInt: Long = 0L,
    val statVit: Long = 0L,
    val statAgi: Long = 0L,
    val statLuk: Long = 0L,
    val statSta: Long = 0L,
    val dailyRaidCount: Long = 0L,
    val dailyRaidDate: String = "",
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
) {
    val maxEnergy: Long
        get() {
            val strStaBonus = if (appearance.isMage) statStr * 1L else statStr * 2L
            val agiStaBonus = statAgi * 2L
            return (100L + statSta * 8L + strStaBonus + agiStaBonus).coerceAtMost(9999L)
        }

    fun staminaCost(baseCost: Long): Long {
        if (baseCost <= 0L) return 0L
        val reduction = (statSta * 0.03).coerceAtMost(0.65)
        return kotlin.math.round(baseCost * (1.0 - reduction)).toLong().coerceAtLeast(1L)
    }

    fun computeMaxHp(): Int {
        val strHpBonus = if (appearance.isMage) (statStr * 2L).toInt() else (statStr * 4L).toInt()
        val vitHpBonus = (statVit * 8L).toInt()
        val tierHpBonus = CharacterTiers.byTier(appearance.equippedTier).bonusHp
        return (CombatCatalog.maxPlayerHp(level, swordLevel) + vitHpBonus + strHpBonus + tierHpBonus)
            .coerceAtMost(99999)
    }

    fun computeMaxMp(): Int {
        val isMage = appearance.isMage
        val baseMp = if (isMage) 80 else 60
        val levelMp = level.toInt() * (if (isMage) 6 else 5)
        val intMp = (statInt * (if (isMage) 8L else 4L)).toInt()
        return (baseMp + levelMp + intMp).coerceAtMost(9999)
    }

    val strDamageMultiplier: Float
        get() = if (!appearance.isMage) 1f + (statStr * 0.012f) else 1f

    fun intDamageMultiplier(isSkill: Boolean): Float =
        if (appearance.isMage) 1f + (statInt * 0.015f)
        else if (isSkill) 1f + (statInt * 0.010f)
        else 1f

    val vitDefBonus: Float
        get() = (statVit * 0.004f).coerceAtMost(0.35f)

    val agiSpeedBonus: Float
        get() = (statAgi * 0.004f).coerceAtMost(0.28f)

    val agiDodgeBonus: Float
        get() = (statAgi * 0.0035f).coerceAtMost(0.22f)

    val lukCritBonus: Float
        get() = (statLuk * 0.004f).coerceAtMost(0.30f)

    val lukGoldMultiplier: Float
        get() = 1f + (statLuk * 0.006f).coerceAtMost(0.40f)

    fun estimateDisplayAttack(equippedWeaponId: String?): Int {
        val base = CombatCatalog.basePlayerAttack(level, swordLevel, powerScore)
        val eqId = equippedWeaponId?.takeIf { countOf(it) > 0 }
        val eqWeaponBonus = (GameCatalog.itemById[eqId]?.powerValue ?: 0) / 4
        val wFx = GameCatalog.weaponEffectById[eqId]
        val weaponElemMult = 1f + ((wFx?.bonusDamagePercent ?: 0) / 100f)
        val classMult = if (appearance.isMage) intDamageMultiplier(isSkill = false) else strDamageMultiplier
        return ((base + eqWeaponBonus) * classMult * weaponElemMult).toInt().coerceAtLeast(12)
    }

    fun effectiveDailyRaidCount(today: String): Long =
        if (dailyRaidDate == today) dailyRaidCount else 0L

    fun withDailyRaidIncrement(today: String): PlayerSave =
        copy(dailyRaidCount = effectiveDailyRaidCount(today) + 1L, dailyRaidDate = today)

    val sovereignTitle: String
        get() = GameCatalog.sovereignTitle(powerScore)

    val activeDisplayTitle: String
        get() = RetentionCatalog.resolveDisplayTitle(this)

    fun ownsCosmetic(cosmeticId: String): Boolean {
        val def = CosmeticCatalog.byId[cosmeticId]
        return (def != null && def.goldPrice == 0) || ownedCosmetics.contains(cosmeticId)
    }

    fun computePowerScore(): Long {
        val housePower = if (estateUnlocked) {
            GameCatalog.houseTiers.firstOrNull { it.level == houseLevel.toInt() }?.powerBonus?.toLong() ?: 150L
        } else 0L
        val penPower = pasturePens.size * 55L
        val plotPower = farmPlots.size * 15L
        val structurePower = structures.sumOf { id ->
            GameCatalog.structures.firstOrNull { it.id == id }?.powerBonus?.toLong() ?: 0L
        }
        val toolPower = ((axeLevel - 1) + (pickaxeLevel - 1) + (rodLevel - 1) + (swordLevel - 1)) * 85L
        val animalPower = animals.sumOf { a ->
            GameCatalog.animalByType[a.animalType]?.powerBonus?.toLong() ?: 40L
        }
        val questPower = claimedQuests.sumOf { qId ->
            GameCatalog.quests.firstOrNull { it.id == qId }?.powerBonus?.toLong() ?: 0L
        }
        val cosmeticPower = ownedCosmetics.distinct().sumOf { cId ->
            CosmeticCatalog.byId[cId]?.powerBonus?.toLong() ?: 0L
        }
        val invPower = inventory.entries.sumOf { (itemId, count) ->
            val v = GameCatalog.itemById[itemId]?.powerValue?.toLong() ?: 0L
            (count.coerceAtMost(99L) * v)
        }
        val combatTrophyPower = ((questProgress["monsters_slain"] ?: 0L).coerceAtMost(200L) * 4L) +
            ((questProgress["bosses_raided"] ?: 0L).coerceAtMost(50L) * 120L)
        val affinityPower = npcAffinity.values.sum() * 2L
        val goldPower = (gold / 10L).coerceAtMost(2500L)
        val levelPower = level * 30L
        return (housePower + penPower + plotPower + structurePower + toolPower + animalPower + questPower + cosmeticPower + invPower + combatTrophyPower + affinityPower + goldPower + levelPower)
            .coerceIn(0L, 99999999L)
    }

    fun countOf(itemId: String): Int = (inventory[itemId] ?: 0L).toInt()
}

@Keep
@IgnoreExtraProperties
data class RealmProfile(
    @DocumentId val id: String = "",
    val userId: String = "",
    val displayName: String = "Perintis",
    val title: String = "Perintis Lembah",
    val houseLevel: Long = 1L,
    val powerScore: Long = 100L,
    val gold: Long = 0L,
    val level: Long = 1L,
    val structuresCount: Long = 0L,
    val outfitId: String = "tunic_emerald",
    val hatId: String = "hat_explorer",
    val visibility: String = "public",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class TradeListing(
    @DocumentId val id: String = "",
    val sellerId: String = "",
    val sellerName: String = "",
    val itemId: String = "",
    val quantity: Long = 1L,
    val priceGold: Long = 10L,
    val status: String = "OPEN", // OPEN, SOLD, CANCELLED
    val buyerId: String? = null,
    val buyerName: String? = null,
    val sellerClaimed: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@Keep
@IgnoreExtraProperties
data class VillageMessage(
    @DocumentId val id: String = "",
    val senderId: String = "",
    val senderName: String = "",
    val senderTitle: String = "",
    val channel: String = "valley_plaza",
    val text: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

data class PartyMemberInfo(
    val uid: String = "",
    val displayName: String = "Perintis",
    val level: Int = 1,
    val powerScore: Long = 100L,
    val outfitId: String = "tunic_emerald",
    val hatId: String = "hat_explorer",
    val zone: String = "Alun-Alun Desa",
    val posX: Float = 4220f,
    val posY: Float = 2960f,
    val title: String = "",
    val weaponId: String = "",
    val facing: String = "down",
    val action: String = "idle",
    val equippedTier: Int = 1,
    val heroClass: String = "WARRIOR",
    val isPartyMember: Boolean = false,
    val hp: Int = 100,
    val maxHp: Int = 100
) {
    fun toMap(): Map<String, Any> = mapOf(
        "displayName" to displayName.take(30),
        "level" to level.toLong(),
        "powerScore" to powerScore,
        "outfitId" to outfitId.take(40),
        "hatId" to hatId.take(40),
        "zone" to zone.take(40),
        "posX" to posX.toDouble(),
        "posY" to posY.toDouble()
    )

    companion object {
        fun fromMap(uid: String, raw: Map<*, *>): PartyMemberInfo = PartyMemberInfo(
            uid = uid,
            displayName = raw["displayName"] as? String ?: "Perintis",
            level = (raw["level"] as? Number)?.toInt() ?: 1,
            powerScore = (raw["powerScore"] as? Number)?.toLong() ?: 100L,
            outfitId = raw["outfitId"] as? String ?: "tunic_emerald",
            hatId = raw["hatId"] as? String ?: "hat_explorer",
            zone = raw["zone"] as? String ?: "Alun-Alun Desa",
            posX = (raw["posX"] as? Number)?.toFloat() ?: 4220f,
            posY = (raw["posY"] as? Number)?.toFloat() ?: 2960f
        )
    }
}

data class PartyGroup(
    val id: String = "",
    val leaderId: String = "",
    val leaderName: String = "",
    val partyName: String = "Tim Petualang",
    val targetActivity: String = "HUNT", // HUNT, RAID, EXPLORE
    val status: String = "OPEN", // OPEN, CLOSED
    val memberUids: List<String> = emptyList(),
    val members: Map<String, PartyMemberInfo> = emptyMap(),
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
) {
    val damageBonusPercent: Int
        get() = ((memberUids.size.coerceIn(1, 4) - 1) * 15 + 10).coerceAtMost(55)
}

data class RaidContribution(
    val uid: String = "",
    val displayName: String = "Petualang",
    val damage: Long = 0L
)

data class BossRaidSession(
    val id: String = "",
    val bossId: String = "golem_titan",
    val bossName: String = "Titan Kristal Aether",
    val tier: Int = 1,
    val maxHp: Long = 2600L,
    val currentHp: Long = 2600L,
    val status: String = "ACTIVE", // ACTIVE, DEFEATED
    val visibility: String = "public",
    val creatorId: String = "",
    val creatorName: String = "",
    val partyId: String? = null,
    val participantUids: List<String> = emptyList(),
    val contributions: List<RaidContribution> = emptyList(),
    val claimedUids: List<String> = emptyList(),
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null
) {
    val hpFraction: Float
        get() = if (maxHp <= 0L) 0f else (currentHp.toFloat() / maxHp.toFloat()).coerceIn(0f, 1f)
}
