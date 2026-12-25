package com.example.game

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.ChristmasEvent
import com.example.data.MonsterSpecies
import com.example.data.BossRaidSession
import com.example.data.CombatCatalog
import com.example.data.FarmPlotState
import com.example.data.GameCatalog
import com.example.data.GameRepository
import com.example.data.ItemCategory
import com.example.data.MonsterLoot
import com.example.data.MultiplayerClient
import com.example.data.LivestockState
import com.example.data.NpcDef
import com.example.data.PartyGroup
import com.example.data.PartyMemberInfo
import com.example.data.PlacedPasturePen
import com.example.data.PlacedStructure
import com.example.data.PlayerSave
import com.example.data.RaidBossDef
import com.example.data.RealmProfile
import com.example.data.RemotePlayer
import com.example.data.TradeListing
import com.example.data.UiState
import com.example.data.VillageMessage
import com.google.firebase.firestore.FirebaseFirestoreException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.random.Random

enum class HeroActionKind {
    NONE,
    SWORD,
    SKILL,
    SKILL2,
    CHOP,
    MINE,
    FARM_HOE,
    FARM_WATER,
    FARM_HARVEST,
    FISH_CATCH
}

enum class ActivePanel {
    NONE,
    INVENTORY,
    BUILD,
    WARDROBE,
    QUESTS,
    SOCIAL,
    TRADE,
    LEADERBOARD,
    NPC_DIALOG,
    PROFILE,
    SETTINGS,
    WORLD_MAP,
    PARTY,
    RAID,
    SHOP_WEAPONS,
    SHOP_SEEDS,
    SHOP_MAGIC,
    ESTATE_GATE,
    ESTATE_SHOP,
    HOUSE_ACTION,
    WOOD_WORKSHOP,
    STONE_WORKSHOP,
    SANTA_EXCHANGE
}

data class ActiveBuffState(
    val label: String = "",
    val atkBonusPercent: Int = 0,
    val speedBonusPercent: Int = 0,
    val defBonusPercent: Int = 0,
    val remainingSec: Float = 0f
) {
    val isActive: Boolean get() = remainingSec > 0f
}

data class CookingJob(
    val jobId: Long,
    val recipeId: String,
    val outputItemId: String,
    val outputQty: Int,
    val xpReward: Int,
    val finishAtMs: Long,
    val totalSec: Int
)

enum class HouseNpcActivity(val label: String) {
    MOPPING("Mengepel Lantai"),
    COOKING("Memasak"),
    SITTING("Duduk Santai"),
    DANCING("Menari")
}

enum class HouseNpcExpression {
    SMILE,
    HAPPY,
    SHY,
    SURPRISED,
    SAD,
    POUT
}

data class HouseNpcDialogState(
    val speaker: String = "Luna",
    val text: String = "",
    val expression: HouseNpcExpression = HouseNpcExpression.SMILE,
    val remainingSec: Float = 0f
)

data class HouseNpcState(
    val name: String = "Luna",
    val x: Float = 860f,
    val y: Float = 520f,
    val targetX: Float = 860f,
    val targetY: Float = 520f,
    val facing: AnimalFacing = AnimalFacing.DOWN,
    val activity: HouseNpcActivity = HouseNpcActivity.MOPPING,
    val isMoving: Boolean = false,
    val animTime: Float = 0f,
    val activityTimerSec: Float = 72f,
    val subActionTimerSec: Float = 12f,
    val targetFurnitureId: String? = null
)

data class ActiveSkill2State(
    val active: Boolean = false,
    val elapsed: Float = 0f,
    val castDuration: Float = 1.0f,
    val totalDuration: Float = 1.66f,
    val impacted: Boolean = false,
    val targetMonsterId: String? = null,
    val targetRaidId: String? = null,
    val targetX: Float = 0f,
    val targetY: Float = 0f,
    val tier: Int = 1
)

data class MageProjectile(
    val id: Long,
    val startX: Float,
    val startY: Float,
    val targetX: Float,
    val targetY: Float,
    val elapsed: Float = 0f,
    val flightDuration: Float = 0.28f,
    val impactDuration: Float = 0.18f,
    val tier: Int = 1,
    val isSkill1: Boolean = false
) {
    val totalDuration: Float get() = flightDuration + impactDuration
}

data class WorkshopJob(
    val jobId: Long,
    val workshopId: String,
    val recipeId: String,
    val outputItemId: String,
    val outputQty: Int,
    val batchCount: Int,
    val xpReward: Long,
    val finishAtMs: Long,
    val totalSec: Int
)

data class GameWorldUiState(
    val loading: Boolean = true,
    val loadError: String? = null,
    val save: PlayerSave = PlayerSave(),
    val inEstate: Boolean = false,
    val inHouseInterior: Boolean = false,
    val inMiningCave: Boolean = false,
    val caveReturnX: Float = WorldBounds.STARTER_MINE_CAVE_X,
    val caveReturnY: Float = WorldBounds.STARTER_MINE_CAVE_Y + 70f,
    val caveNodes: List<ResourceNode> = WorldLayout.createMiningCaveNodes(),
    val houseFurniture: List<com.example.data.PlacedFurniture> = emptyList(),
    val houseNpc: HouseNpcState = HouseNpcState(),
    val houseNpcDialog: HouseNpcDialogState? = null,
    val heldFurnitureRotation: Int = 0,
    val playerX: Float = 4220f,
    val playerY: Float = 2960f,
    val facingX: Float = 0f,
    val facingY: Float = 1f,
    val walkPhase: Float = 0f,
    val moving: Boolean = false,
    val sprinting: Boolean = false,
    val swingTimer: Float = 0f,
    val heroAction: HeroActionKind = HeroActionKind.NONE,
    val useMageClass: Boolean = false,
    val skillFlashTimer: Float = 0f,
    val skillCooldown: Float = 0f,
    val skill2: ActiveSkill2State = ActiveSkill2State(),
    val skill2Cooldown: Float = 0f,
    val mageProjectiles: List<MageProjectile> = emptyList(),
    val playerHp: Int = 116,
    val maxPlayerHp: Int = 116,
    val playerMp: Int = 65,
    val maxPlayerMp: Int = 65,
    val playerHitFlash: Float = 0f,
    val worldTime: Float = 0f,
    val nodes: List<ResourceNode> = WorldLayout.createInitialNodes(),
    val monsters: List<WorldMonster> = WorldLayout.createInitialMonsters(),
    val animalPositions: List<AnimalWorldPos> = emptyList(),
    val popups: List<FloatingPopup> = emptyList(),
    val nearbyTarget: NearbyTarget? = null,
    val currentZone: String = "Alun-Alun Desa",
    val inCombatZone: Boolean = false,
    val waypoint: WaypointTarget? = null,
    val bossTelegraphProgress: Float = 0f,
    val bossHitFlash: Float = 0f,
    val bossX: Float = WorldBounds.RAID_ARENA_X,
    val bossY: Float = WorldBounds.RAID_ARENA_Y,
    val bossFacing: AnimalFacing = AnimalFacing.DOWN,
    val bossIsMoving: Boolean = false,
    val bossAttackAnimTimer: Float = 0f,
    val bossAttackAnimDuration: Float = 0.72f,
    val selectedSeedId: String = "wheat_seed",
    val heldItemId: String? = null,
    val equippedWeaponId: String? = "sword_01",
    val activeBuff: ActiveBuffState = ActiveBuffState(),
    val activeCooking: List<CookingJob> = emptyList(),
    val activeWorkshopJobs: List<WorkshopJob> = emptyList(),
    val fishing: FishingMinigameState = FishingMinigameState(),
    val activePanel: ActivePanel = ActivePanel.NONE,
    val activeNpc: NpcDef? = null,
    val bannerMessage: String? = null,
    val savingCloud: Boolean = false,
    val particles: List<WorldParticle> = emptyList(),
    val screenShakeTimer: Float = 0f,
    val screenShakeIntensity: Float = 0f,
    val teleportFxTimer: Float = 0f,
    val teleportFxDuration: Float = 1.35f,
    val teleportFxX: Float = 0f,
    val teleportFxY: Float = 0f,
    val teleportFxTier: Int = 1,
    val dayTimePhase: Float = 0.12f, // 0..1 (660s full cycle: 5m Siang, 1m Sore, 5m Malam)
    val isRaining: Boolean = false,
    val weatherTimerSec: Float = 135f,
    val emoteBubbles: Map<String, ActiveEmoteBubble> = emptyMap(),
    val raidDamageBoard: Map<String, Pair<String, Long>> = emptyMap(),
    val trackedRaidId: String? = null,
    val surrenderedRaidIds: Set<String> = emptySet()
)

class GameViewModel(
    private val repository: GameRepository,
    val currentUserId: String,
    private var initialDisplayName: String,
    val slotId: String = GameRepository.DEFAULT_SLOT_ID
) : ViewModel() {

    private val _uiState = MutableStateFlow(GameWorldUiState())
    val uiState: StateFlow<GameWorldUiState> = _uiState.asStateFlow()

    private val _sfxEvents = MutableSharedFlow<SfxEvent>(extraBufferCapacity = 32)
    val sfxEvents: SharedFlow<SfxEvent> = _sfxEvents.asSharedFlow()

    private fun emitSfx(type: SfxType, volume: Float = 0.80f, pitchJitter: Float = 0.06f) {
        _sfxEvents.tryEmit(SfxEvent(type, volume, pitchJitter))
    }

    fun toggleHeroClass() {
        _uiState.update { it.copy(useMageClass = !it.useMageClass) }
        val isMage = _uiState.value.useMageClass
        emitSfx(if (isMage) SfxType.MAGIC else SfxType.SWORD, volume = 0.72f)
        showBanner(if (isMage) "Gaya Hero: Penyihir Aether!" else "Gaya Hero: Ksatria Lembah!")
    }

    // Live Cloud Streams (Two-Tier CancellationException -> FirebaseFirestoreException Unwrapping)
    val leaderboardState: StateFlow<UiState<List<RealmProfile>>> = repository.observeRealmLeaderboard()
        .map<List<RealmProfile>, UiState<List<RealmProfile>>> { UiState.Success(it) }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val root = firestoreError ?: error
            Log.w(TAG, "Leaderboard observe error", root)
            emit(UiState.Error(root.message ?: "Gagal memuat peringkat penguasa."))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val openTradesState: StateFlow<UiState<List<TradeListing>>> = repository.observeOpenTradeListings()
        .map<List<TradeListing>, UiState<List<TradeListing>>> { UiState.Success(it) }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val root = firestoreError ?: error
            Log.w(TAG, "Open trades observe error", root)
            emit(UiState.Error(root.message ?: "Gagal memuat pasar trade."))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val myTradesState: StateFlow<UiState<List<TradeListing>>> = repository.observeMySellerListings(currentUserId)
        .map<List<TradeListing>, UiState<List<TradeListing>>> { UiState.Success(it) }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val root = firestoreError ?: error
            Log.w(TAG, "My trades observe error", root)
            emit(UiState.Error(root.message ?: "Gagal memuat dagangan saya."))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    private val _liveWsChatMessages = MutableStateFlow<List<VillageMessage>>(emptyList())

    val chatState: StateFlow<UiState<List<VillageMessage>>> = combine(
        repository.observeVillageMessages()
            .map<List<VillageMessage>, UiState<List<VillageMessage>>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val root = firestoreError ?: error
                Log.w(TAG, "Chat observe error", root)
                emit(UiState.Success(emptyList()))
            },
        _liveWsChatMessages
    ) { fsUi, liveWs ->
        val fsList = (fsUi as? UiState.Success)?.data.orEmpty()
        if (fsUi is UiState.Loading && liveWs.isEmpty()) {
            UiState.Loading
        } else {
            val merged = ArrayList<VillageMessage>(fsList.size + liveWs.size)
            merged.addAll(fsList)
            for (wsMsg in liveWs) {
                val wsSec = wsMsg.createdAt?.seconds ?: 0L
                val alreadyInFs = fsList.any { fs ->
                    fs.senderId == wsMsg.senderId &&
                        fs.text == wsMsg.text &&
                        kotlin.math.abs((fs.createdAt?.seconds ?: 0L) - wsSec) <= 18L
                }
                if (!alreadyInFs) merged.add(wsMsg)
            }
            UiState.Success(
                merged.sortedByDescending { it.createdAt?.seconds ?: 0L }.take(80)
            )
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val openPartiesState: StateFlow<UiState<List<PartyGroup>>> = repository.observeOpenParties()
        .map<List<PartyGroup>, UiState<List<PartyGroup>>> { UiState.Success(it) }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val root = firestoreError ?: error
            Log.w(TAG, "Open parties observe error", root)
            emit(UiState.Error(root.message ?: "Gagal memuat daftar party."))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val myPartiesState: StateFlow<UiState<List<PartyGroup>>> = repository.observeMyParties(currentUserId)
        .map<List<PartyGroup>, UiState<List<PartyGroup>>> { UiState.Success(it) }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val root = firestoreError ?: error
            Log.w(TAG, "My parties observe error", root)
            emit(UiState.Error(root.message ?: "Gagal memuat party saya."))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    val bossRaidsState: StateFlow<UiState<List<BossRaidSession>>> = repository.observeBossRaids()
        .map<List<BossRaidSession>, UiState<List<BossRaidSession>>> { UiState.Success(it) }
        .catch { error ->
            val firestoreError = generateSequence(error) { it.cause }
                .filterIsInstance<FirebaseFirestoreException>()
                .firstOrNull()
            if (firestoreError == null && error is CancellationException) throw error
            val root = firestoreError ?: error
            Log.w(TAG, "Boss raids observe error", root)
            emit(UiState.Error(root.message ?: "Gagal memuat Raid Bos."))
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), UiState.Loading)

    private val multiplayerClient = MultiplayerClient(
        scope = viewModelScope,
        selfUid = currentUserId
    )
    val mpConnected: StateFlow<Boolean> = multiplayerClient.connected
    val mpOnlineCount: StateFlow<Int> = multiplayerClient.onlineCount
    val mpRemotePlayers: StateFlow<List<RemotePlayer>> = multiplayerClient.remotePlayers
    val mpLiveParty: StateFlow<com.example.data.LivePartyState> = multiplayerClient.livePartyState

    private val incomingPromptQueue = ArrayDeque<com.example.data.IncomingP2pPrompt>()
    private val _incomingPrompt = MutableStateFlow<com.example.data.IncomingP2pPrompt?>(null)
    val incomingPrompt: StateFlow<com.example.data.IncomingP2pPrompt?> = _incomingPrompt.asStateFlow()

    private val _activeTrade = MutableStateFlow<com.example.data.DirectTradeSession?>(null)
    val activeTrade: StateFlow<com.example.data.DirectTradeSession?> = _activeTrade.asStateFlow()

    private val _privateChats = MutableStateFlow<Map<String, List<com.example.data.PrivateChatMessage>>>(emptyMap())
    val privateChats: StateFlow<Map<String, List<com.example.data.PrivateChatMessage>>> = _privateChats.asStateFlow()

    private val _activePrivateChatPartner = MutableStateFlow<Pair<String, String>?>(null)
    val activePrivateChatPartner: StateFlow<Pair<String, String>?> = _activePrivateChatPartner.asStateFlow()

    private val _unreadDmUids = MutableStateFlow<Set<String>>(emptySet())
    val unreadDmUids: StateFlow<Set<String>> = _unreadDmUids.asStateFlow()

    private val _friends = MutableStateFlow<Map<String, String>>(repository.loadLocalFriends(currentUserId))
    val friends: StateFlow<Map<String, String>> = _friends.asStateFlow()

    @Volatile
    private var analogX: Float = 0f

    @Volatile
    private var analogY: Float = 0f

    @Volatile
    private var fishingReelHeld: Boolean = false

    private var popupIdCounter = 1L
    private var cookJobIdCounter = 1L
    private var saveJob: Job? = null
    private var bannerJob: Job? = null
    private var lastStaRegenMs = System.currentTimeMillis()
    private var lastMpRegenMs = System.currentTimeMillis()
    private var sprintStaAccum = 0f
    private var lastPartySyncMs = 0L
    private var lastSyncedX = 0f
    private var lastSyncedY = 0f
    private var bossPulseTimer = 0f
    private var bossAiTrackedRaidId: String? = null
    private var bossPatrolTargetX = WorldBounds.RAID_ARENA_X
    private var bossPatrolTargetY = WorldBounds.RAID_ARENA_Y
    private var bossPatrolPause = 0.8f
    private var lastRaidAttackMs = 0L
    private var autoGatherNodeId: String? = null
    private var autoGatherCooldown: Float = 0f
    private val inFlightCloudActions = mutableSetOf<String>()

    init {
        loadInitialSave()
        startGameLoop()
        observeMultiplayerRealtimeEvents()
    }

    private fun observeMultiplayerRealtimeEvents() {
        viewModelScope.launch {
            multiplayerClient.emoteEvents.collect { ev ->
                val nowMs = System.currentTimeMillis()
                _uiState.update { state ->
                    state.copy(
                        emoteBubbles = state.emoteBubbles + (ev.uid to ActiveEmoteBubble(
                            uid = ev.uid,
                            text = ev.emote,
                            expiresAtMs = nowMs + 4000L
                        ))
                    )
                }
            }
        }
        viewModelScope.launch {
            multiplayerClient.chatEvents.collect { ev ->
                if (ev.uid.isBlank() || ev.text.isBlank()) return@collect
                val nowMs = System.currentTimeMillis()
                val wsMsg = VillageMessage(
                    id = "ws_${ev.uid}_${nowMs}",
                    senderId = ev.uid,
                    senderName = ev.name.ifBlank { "Petualang" },
                    senderTitle = "",
                    channel = "valley_plaza",
                    text = ev.text,
                    createdAt = com.google.firebase.Timestamp(nowMs / 1000L, ((nowMs % 1000L) * 1_000_000L).toInt())
                )
                _liveWsChatMessages.update { prev -> (listOf(wsMsg) + prev).take(40) }
                _uiState.update { state ->
                    state.copy(
                        emoteBubbles = state.emoteBubbles + (ev.uid to ActiveEmoteBubble(
                            uid = ev.uid,
                            text = ev.text.trim(),
                            expiresAtMs = nowMs + 4000L
                        ))
                    )
                }
            }
        }
        viewModelScope.launch {
            multiplayerClient.raidHitEvents.collect { hit ->
                if (hit.damage <= 0 || hit.raidId.isBlank()) return@collect
                _uiState.update { state ->
                    val baseBoard = if (state.trackedRaidId == hit.raidId) state.raidDamageBoard else emptyMap()
                    val prev = baseBoard[hit.uid]?.second ?: 0L
                    state.copy(
                        trackedRaidId = hit.raidId,
                        raidDamageBoard = baseBoard + (hit.uid to (hit.name to (prev + hit.damage.toLong())))
                    )
                }
            }
        }
        viewModelScope.launch {
            multiplayerClient.p2pNoticeEvents.collect { notice ->
                showBanner(notice)
            }
        }
        viewModelScope.launch {
            multiplayerClient.incomingPromptEvents.collect { prompt ->
                val cur = _incomingPrompt.value
                val isDup = (cur != null && cur.kind == prompt.kind && cur.fromUid == prompt.fromUid) ||
                    incomingPromptQueue.any { it.kind == prompt.kind && it.fromUid == prompt.fromUid }
                if (isDup) return@collect
                if (cur == null) {
                    _incomingPrompt.value = prompt
                } else {
                    incomingPromptQueue.addLast(prompt)
                }
                emitSfx(SfxType.UI_CLICK, volume = 0.78f)
            }
        }
        viewModelScope.launch {
            multiplayerClient.disconnectEvents.collect {
                if (_activeTrade.value != null) {
                    _activeTrade.value = null
                    showBanner("Koneksi terputus — sesi Trade dibatalkan.")
                }
            }
        }
        viewModelScope.launch {
            multiplayerClient.friendResponseEvents.collect { ev ->
                if (ev.accepted) {
                    val next = _friends.value + (ev.fromUid to ev.fromName)
                    _friends.value = next
                    repository.saveLocalFriends(currentUserId, next)
                    emitSfx(SfxType.COIN, volume = 0.65f)
                    showBanner("Kamu sekarang berteman dengan ${ev.fromName}!")
                } else {
                    showBanner("${ev.fromName} menolak permintaan teman.")
                }
            }
        }
        viewModelScope.launch {
            multiplayerClient.privateChatEvents.collect { dm ->
                val partnerUid = if (dm.fromUid == currentUserId) dm.toUid else dm.fromUid
                val currentList = _privateChats.value[partnerUid].orEmpty()
                _privateChats.value = _privateChats.value + (partnerUid to (currentList + dm).takeLast(60))
                if (dm.fromUid != currentUserId && _activePrivateChatPartner.value?.first != partnerUid) {
                    _unreadDmUids.value = _unreadDmUids.value + partnerUid
                    emitSfx(SfxType.UI_CLICK, volume = 0.60f)
                    showBanner("💬 ${dm.fromName}: ${dm.text.take(42)}")
                }
            }
        }
        viewModelScope.launch {
            multiplayerClient.tradeStartedEvents.collect { session ->
                _activeTrade.value = session
                emitSfx(SfxType.UI_CLICK, volume = 0.75f)
                showBanner("Trade dengan ${session.partnerName} dimulai!")
            }
        }
        viewModelScope.launch {
            multiplayerClient.tradeStateEvents.collect { upd ->
                _activeTrade.update { cur ->
                    if (cur != null && cur.tradeId == upd.tradeId) {
                        cur.copy(
                            myOffer = upd.myOffer,
                            partnerOffer = upd.partnerOffer,
                            myReady = upd.myReady,
                            partnerReady = upd.partnerReady
                        )
                    } else cur
                }
            }
        }
        viewModelScope.launch {
            multiplayerClient.tradeCompleteEvents.collect { ev ->
                _activeTrade.value = null
                val curSave = _uiState.value.save
                var nextSave = curSave
                val giveGold = ev.myOffer.gold.coerceIn(0L, nextSave.gold)
                nextSave = nextSave.copy(gold = (nextSave.gold - giveGold + ev.partnerOffer.gold).coerceIn(0L, 99999999L))
                for ((itemId, qty) in ev.myOffer.items) {
                    val takeQty = qty.coerceAtMost(nextSave.countOf(itemId))
                    if (takeQty > 0) nextSave = nextSave.removeItem(itemId, takeQty)
                }
                for ((itemId, qty) in ev.partnerOffer.items) {
                    if (qty > 0) nextSave = nextSave.addItem(itemId, qty)
                }
                nextSave = nextSave.withRecomputedPower()
                _uiState.update { st ->
                    st.copy(
                        save = nextSave,
                        equippedWeaponId = resolveEquippedWeapon(st.equippedWeaponId, nextSave),
                        popups = st.popups + createPopup("Trade Sukses!", st.playerX, st.playerY - 46f, 0xFF3CCB7F)
                    )
                }
                emitSfx(SfxType.COIN, volume = 0.85f)
                saveImmediately()
                showBanner("Trade dengan ${ev.partnerName} berhasil!")
            }
        }
        viewModelScope.launch {
            multiplayerClient.tradeCancelledEvents.collect { reason ->
                _activeTrade.value = null
                showBanner(reason)
            }
        }
        viewModelScope.launch {
            multiplayerClient.partyRewardEvents.collect { ev ->
                val cur = _uiState.value
                var updated = cur.save
                if (ev.xp > 0L) updated = updated.addXp(ev.xp)
                val gainedLabels = mutableListOf<String>()
                for ((itemId, qty) in ev.items) {
                    if (qty > 0) {
                        updated = updated.addItem(itemId, qty)
                        val iName = GameCatalog.itemById[itemId]?.name ?: itemId
                        gainedLabels += "+$qty $iName"
                    }
                }
                updated = updated.withRecomputedPower()
                val newPops = mutableListOf<FloatingPopup>()
                if (ev.xp > 0L) {
                    newPops += createPopup("Party +${ev.xp} XP", cur.playerX, cur.playerY - 56f, 0xFF4CC9F0)
                }
                ev.items.entries.firstOrNull()?.let { (id, qty) ->
                    val iName = GameCatalog.itemById[id]?.name ?: id
                    newPops += createPopup("Party +$qty $iName", cur.playerX + 12f, cur.playerY - 32f, 0xFFF2C14E, iconItemId = id)
                }
                _uiState.update { st ->
                    st.copy(
                        save = updated,
                        popups = st.popups + newPops
                    )
                }
                emitSfx(SfxType.COIN, volume = 0.55f)
                val summary = buildString {
                    append("Party (${ev.fromName}): ")
                    if (ev.xp > 0L) append("+${ev.xp} XP")
                    if (gainedLabels.isNotEmpty()) {
                        if (ev.xp > 0L) append(" • ")
                        append(gainedLabels.take(2).joinToString(", "))
                    }
                }
                showBanner(summary)
                scheduleCloudSave()
            }
        }
        viewModelScope.launch {
            var lastAnnouncedRaidId: String? = null
            bossRaidsState.collect { raidUi ->
                val active = (raidUi as? UiState.Success)?.data
                    ?.firstOrNull { it.status == "ACTIVE" && it.currentHp > 0L }
                if (active != null && active.id != lastAnnouncedRaidId) {
                    lastAnnouncedRaidId = active.id
                    val bossDef = CombatCatalog.raidBossById[active.bossId]
                    val arena = WorldBounds.raidArenaFor(active.bossId)
                    showBanner("EVENT WORLD BOSS: ${bossDef?.name ?: active.bossName} muncul di ${arena.arenaName}! Top 3 Damage dapat bonus peti!")
                    _uiState.update { state ->
                        if (state.trackedRaidId != active.id) {
                            state.copy(
                                trackedRaidId = active.id,
                                raidDamageBoard = emptyMap(),
                                bossX = arena.arenaX,
                                bossY = arena.arenaY,
                                bossFacing = AnimalFacing.DOWN,
                                bossIsMoving = false,
                                bossAttackAnimTimer = 0f,
                                bossTelegraphProgress = 0f
                            )
                        } else state
                    }
                }
            }
        }
    }

    private fun spawnActionParticles(
        kind: String,
        x: Float,
        y: Float,
        count: Int = 9
    ): List<WorldParticle> {
        val list = ArrayList<WorldParticle>(count)
        for (i in 0 until count) {
            val angle = Random.nextFloat() * 6.28318f
            val speed = when (kind) {
                "water" -> 42f + Random.nextFloat() * 68f
                "crit" -> 75f + Random.nextFloat() * 110f
                else -> 45f + Random.nextFloat() * 82f
            }
            val vx = kotlin.math.cos(angle) * speed
            val vy = kotlin.math.sin(angle) * speed - (if (kind == "water") 70f else 55f)
            val (color, shape, size, life) = when (kind) {
                "wood" -> listOf(
                    if (i % 3 == 0) 0xFF66BB6A else if (i % 2 == 0) 0xFF8D6E63 else 0xFFD7A86E,
                    1,
                    4.2f + Random.nextFloat() * 3.2f,
                    0.50f + Random.nextFloat() * 0.25f
                )
                "ore" -> listOf(
                    if (i % 3 == 0) 0xFFF2C14E else if (i % 2 == 0) 0xFFB0BEC5 else 0xFF80DEEA,
                    2,
                    3.8f + Random.nextFloat() * 3.0f,
                    0.45f + Random.nextFloat() * 0.22f
                )
                "water" -> listOf(
                    if (i % 2 == 0) 0xFF4FC3F7 else 0xFFE1F5FE,
                    3,
                    3.5f + Random.nextFloat() * 2.8f,
                    0.48f + Random.nextFloat() * 0.22f
                )
                "crit" -> listOf(
                    if (i % 2 == 0) 0xFFFFD54F else 0xFFFF7043,
                    2,
                    4.6f + Random.nextFloat() * 3.5f,
                    0.52f + Random.nextFloat() * 0.22f
                )
                "harvest" -> listOf(
                    if (i % 2 == 0) 0xFFA5D6A7 else 0xFFFFF176,
                    0,
                    4.0f + Random.nextFloat() * 2.8f,
                    0.55f + Random.nextFloat() * 0.20f
                )
                else -> listOf(
                    if (i % 2 == 0) 0xFFFF8A65 else 0xFFFFCC80,
                    0,
                    3.6f + Random.nextFloat() * 2.8f,
                    0.40f + Random.nextFloat() * 0.18f
                )
            }
            list += WorldParticle(
                x = x + Random.nextFloat() * 14f - 7f,
                y = y + Random.nextFloat() * 12f - 6f,
                vx = vx,
                vy = vy,
                size = size as Float,
                colorHex = color as Long,
                age = 0f,
                lifetime = life as Float,
                gravity = if (kind == "crit") 120f else 220f,
                shape = shape as Int
            )
        }
        return list
    }

    private fun currentParty(): PartyGroup? {
        return (myPartiesState.value as? UiState.Success)?.data?.firstOrNull()
    }

    private fun todayDateKey(): String =
        java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US).format(java.util.Date())

    private fun currentActiveRaid(): BossRaidSession? {
        val surrendered = _uiState.value.surrenderedRaidIds
        return (bossRaidsState.value as? UiState.Success)?.data?.firstOrNull {
            it.status == "ACTIVE" && it.currentHp > 0L && !surrendered.contains(it.id)
        }
    }

    private fun loadInitialSave() {
        viewModelScope.launch {
            _uiState.update { it.copy(loading = true, loadError = null) }
            val result = repository.loadOrCreateSave(currentUserId, initialDisplayName, slotId = slotId)
            result.fold(
                onSuccess = { loadedRaw ->
                    var loaded = ensureQuestPeriodsReset(loadedRaw, System.currentTimeMillis())
                    // Bersihkan drop item Kado Natal jika event sudah berakhir (>= 3 Januari 2027); hadiah permanen tetap aman!
                    if (!ChristmasEvent.isActive() && loaded.countOf(ChristmasEvent.GIFT_ITEM_ID) > 0) {
                        loaded = loaded.copy(inventory = loaded.inventory - ChristmasEvent.GIFT_ITEM_ID)
                        repository.persistLocalSave(loaded, sync = false, slotId = slotId)
                    }
                    // Pastikan karakter Mage wajib langsung punya tongkat dasar (staff_01)
                    if (loaded.appearance.isMage && loaded.inventory.keys.none { it.startsWith("staff_") && loaded.countOf(it) > 0 }) {
                        loaded = loaded.addItem("staff_01", 1).withRecomputedPower()
                        repository.persistLocalSave(loaded, sync = false, slotId = slotId)
                    }
                    val loadedFurn = repository.loadLocalFurniture(currentUserId, slotId = slotId)
                    val animalPos = buildAnimalWorldPositions(loaded.animals, loaded.pasturePens)
                    val maxHp = computeMaxHp(loaded)
                    val maxMp = computeMaxMp(loaded)
                    _uiState.update {
                        it.copy(
                            loading = false,
                            activePanel = ActivePanel.NONE,
                            activeNpc = null,
                            inEstate = false,
                            inHouseInterior = false,
                            inMiningCave = false,
                            heldItemId = null,
                            useMageClass = loaded.appearance.isMage,
                            mageProjectiles = emptyList(),
                            save = loaded,
                            houseFurniture = loadedFurn,
                            equippedWeaponId = resolveEquippedWeapon(null, loaded),
                            playerHp = maxHp,
                            maxPlayerHp = maxHp,
                            playerMp = maxMp,
                            maxPlayerMp = maxMp,
                            animalPositions = animalPos,
                            nearbyTarget = findNearestTarget(it.playerX, it.playerY, it.nodes, it.monsters, loaded, currentActiveRaid())
                        )
                    }
                    val snap = _uiState.value
                    multiplayerClient.start(
                        displayName = loaded.displayName,
                        level = loaded.level.toInt(),
                        heroClass = when {
                            loaded.appearance.isMage -> "MAGE"
                            loaded.appearance.isFemaleSword -> "FEMALE_SWORD"
                            else -> "WARRIOR"
                        },
                        weaponId = snap.equippedWeaponId.orEmpty(),
                        x = snap.playerX,
                        y = snap.playerY,
                        roomId = if (snap.inEstate) "estate:$currentUserId" else "valley",
                        title = loaded.activeDisplayTitle,
                        tier = loaded.appearance.equippedTier
                    )
                },
                onFailure = { err ->
                    _uiState.update {
                        it.copy(
                            loading = false,
                            loadError = err.localizedMessage ?: "Gagal memuat data kerajaan dari cloud."
                        )
                    }
                }
            )
        }
    }

    fun retryLoad() = loadInitialSave()

    fun setAnalogInput(x: Float, y: Float) {
        analogX = x.coerceIn(-1f, 1f)
        analogY = y.coerceIn(-1f, 1f)
    }

    fun setSprinting(active: Boolean) {
        _uiState.update { it.copy(sprinting = active) }
    }

    fun setFishingReeling(reeling: Boolean) {
        fishingReelHeld = reeling
    }

    fun openPanel(panel: ActivePanel) {
        _uiState.update {
            it.copy(
                activePanel = panel,
                fishing = if (panel != ActivePanel.NONE) FishingMinigameState() else it.fishing
            )
        }
    }

    fun closePanel() {
        _uiState.update { it.copy(activePanel = ActivePanel.NONE, activeNpc = null) }
    }

    fun cycleSelectedSeed() {
        val save = _uiState.value.save
        val ownedSeeds = GameCatalog.crops.map { it.seedId }.filter { save.countOf(it) > 0 }
        if (ownedSeeds.isEmpty()) {
            showBanner("Tidak ada benih di Tas! Beli benih di Pengurus Nara atau Kios Benih.")
            return
        }
        val cur = _uiState.value.selectedSeedId
        val curIdx = ownedSeeds.indexOf(cur)
        val nextSeed = ownedSeeds[(curIdx + 1) % ownedSeeds.size]
        val name = GameCatalog.itemById[nextSeed]?.name ?: nextSeed
        val count = save.countOf(nextSeed)
        _uiState.update {
            it.copy(
                selectedSeedId = nextSeed,
                heldItemId = if (it.heldItemId == null || GameCatalog.cropBySeedId.containsKey(it.heldItemId)) nextSeed else it.heldItemId
            )
        }
        showBanner("Benih aktif: $name ($count)")
    }

    fun quickEatBestFood() {
        val state = _uiState.value
        if (state.save.energy >= state.save.maxEnergy) {
            showBanner("STA (Tenaga) sudah penuh!")
            return
        }
        // Tombol Makan khusus untuk mengisi STA (Tenaga)!
        val foodPriority = listOf(
            "bread", "carrot", "egg", "tilapia", "milk", "wheat", "apple", "banana",
            "pumpkin", "salad_bowl", "pumpkin_soup", "watermelon_juice", "chili_skewer",
            "strawberry_cake", "mushroom_stew", "tropical_smoothie", "grape_wine",
            "royal_feast", "starfruit_elixir"
        )
        val found = foodPriority.firstOrNull { state.save.countOf(it) > 0 }
        if (found == null) {
            showBanner("Tidak ada makanan! Beli Roti di Kios Ramuan atau masak di Dapur.")
            return
        }
        eatItem(found)
    }

    fun quickUseHpPotion() {
        val state = _uiState.value
        if (state.playerHp >= state.maxPlayerHp) {
            showBanner("HP sudah penuh!")
            return
        }
        val missingHp = state.maxPlayerHp - state.playerHp
        val priority = when {
            missingHp >= 450 -> listOf("health_potion_high", "health_potion_mid", "health_potion", "hero_elixir")
            missingHp >= 200 -> listOf("health_potion_mid", "health_potion", "health_potion_high", "hero_elixir")
            else -> listOf("health_potion", "health_potion_mid", "health_potion_high", "hero_elixir")
        }
        val potionId = priority.firstOrNull { state.save.countOf(it) > 0 }
        if (potionId == null) {
            showBanner("Potion HP habis! Beli Potion HP di Kios Ramuan.")
            return
        }
        eatItem(potionId)
    }

    fun quickUseMpPotion() {
        val state = _uiState.value
        if (state.playerMp >= state.maxPlayerMp) {
            showBanner("MP sudah penuh!")
            return
        }
        val missingMp = state.maxPlayerMp - state.playerMp
        val priority = when {
            missingMp >= 110 -> listOf("mana_potion_high", "mana_potion_mid", "mana_potion", "hero_elixir")
            missingMp >= 55 -> listOf("mana_potion_mid", "mana_potion", "mana_potion_high", "hero_elixir")
            else -> listOf("mana_potion", "mana_potion_mid", "mana_potion_high", "hero_elixir")
        }
        val potionId = priority.firstOrNull { state.save.countOf(it) > 0 }
        if (potionId == null) {
            showBanner("Potion MP habis! Beli Potion MP di Kios Ramuan.")
            return
        }
        eatItem(potionId)
    }

    fun setWaypoint(landmark: com.example.data.MapLandmarkDef) {
        _uiState.update {
            it.copy(
                waypoint = WaypointTarget(landmark.name, landmark.worldX, landmark.worldY, landmark.colorHex),
                activePanel = ActivePanel.NONE
            )
        }
        showBanner("Penanda arah dipasang ke ${landmark.name}! Ikuti panah di sekitar karakter.")
    }

    fun clearWaypoint() {
        _uiState.update { it.copy(waypoint = null) }
    }

    fun guideToQuest(quest: com.example.data.QuestDef) {
        val state = _uiState.value
        val existingLabel = state.waypoint?.label
        if (existingLabel != null && existingLabel.contains(quest.title)) {
            clearWaypoint()
            showBanner("Penunjuk arah misi dimatikan.")
            return
        }

        fun landmarkOf(id: String) =
            CombatCatalog.landmarks.firstOrNull { it.id == id } ?: CombatCatalog.landmarks.first()

        val px = state.playerX
        val py = state.playerY
        val statKey = quest.statKey

        val target: WaypointTarget = if (state.inEstate) {
            when (statKey) {
                "d_crops_harvested", "w_crops_harvested" -> {
                    val plot = state.save.farmPlots.firstOrNull()
                    if (plot != null) {
                        WaypointTarget("Misi: ${quest.title}", plot.x, plot.y, 0xFF3CCB7F)
                    } else {
                        WaypointTarget("Misi: ${quest.title}", EstateBounds.NPC_X, EstateBounds.NPC_Y, 0xFF3CCB7F)
                    }
                }
                "d_animals_collected", "w_animals_collected" -> {
                    val pen = state.save.pasturePens.firstOrNull()
                    if (pen != null) {
                        WaypointTarget("Misi: ${quest.title}", pen.x, pen.y, 0xFFF2C14E)
                    } else {
                        WaypointTarget("Misi: ${quest.title}", EstateBounds.NPC_X, EstateBounds.NPC_Y, 0xFFF2C14E)
                    }
                }
                "house_level" -> {
                    WaypointTarget("Misi: ${quest.title}", EstateBounds.HOUSE_X, EstateBounds.HOUSE_Y, 0xFFF2C14E)
                }
                else -> {
                    WaypointTarget("Keluar → ${quest.title}", EstateBounds.EXIT_GATE_X, EstateBounds.exitGateY(state.save.houseLevel.toInt()), 0xFFF2C14E)
                }
            }
        } else {
            when (statKey) {
                "d_trees_chopped", "w_trees_chopped" -> {
                    val nearestTree = state.nodes
                        .filter { it.isTree && !it.isDepleted }
                        .minByOrNull { WorldLayout.distance(px, py, it.x, it.y) }
                    if (nearestTree != null) {
                        WaypointTarget("Misi: ${quest.title}", nearestTree.x, nearestTree.y, 0xFF2D8A52)
                    } else {
                        val lm = landmarkOf("forest")
                        WaypointTarget("Misi: ${quest.title}", lm.worldX, lm.worldY, lm.colorHex)
                    }
                }
                "d_rare_trees_chopped", "w_rare_trees_chopped" -> {
                    val nearestRare = state.nodes
                        .filter { it.isTree && !it.isDepleted && it.treeVariantIndex in setOf(3, 4, 5, 6, 7, 8, 9, 10, 11) }
                        .minByOrNull { WorldLayout.distance(px, py, it.x, it.y) }
                    if (nearestRare != null) {
                        WaypointTarget("Misi: ${quest.title}", nearestRare.x, nearestRare.y, 0xFFE88FB0)
                    } else {
                        val lm = landmarkOf("forest")
                        WaypointTarget("Misi: ${quest.title}", lm.worldX, lm.worldY, lm.colorHex)
                    }
                }
                "d_ores_mined", "w_ores_mined" -> {
                    val nearestOre = state.nodes
                        .filter { !it.isTree && !it.isDepleted }
                        .minByOrNull { WorldLayout.distance(px, py, it.x, it.y) }
                    if (nearestOre != null) {
                        WaypointTarget("Misi: ${quest.title}", nearestOre.x, nearestOre.y, 0xFF9EB4C8)
                    } else {
                        val lm = landmarkOf("quarry")
                        WaypointTarget("Misi: ${quest.title}", lm.worldX, lm.worldY, lm.colorHex)
                    }
                }
                "d_monsters_slain", "w_monsters_slain" -> {
                    val nearestMonster = state.monsters
                        .filter { it.isAlive }
                        .minByOrNull { WorldLayout.distance(px, py, it.x, it.y) }
                    if (nearestMonster != null) {
                        WaypointTarget("Misi: ${quest.title}", nearestMonster.x, nearestMonster.y, 0xFFE85D5D)
                    } else {
                        val lm = landmarkOf("goblin_wilds")
                        WaypointTarget("Misi: ${quest.title}", lm.worldX, lm.worldY, lm.colorHex)
                    }
                }
                "d_crops_harvested", "w_crops_harvested",
                "d_animals_collected", "w_animals_collected",
                "house_level" -> {
                    val lm = landmarkOf("house")
                    WaypointTarget("Misi: ${quest.title}", lm.worldX, lm.worldY, lm.colorHex)
                }
                "d_fish_caught", "w_fish_caught" -> {
                    val lm = landmarkOf("lake")
                    WaypointTarget("Misi: ${quest.title}", lm.worldX, lm.worldY, lm.colorHex)
                }
                "w_bosses_raided" -> {
                    val active = currentActiveRaid()
                    val raidLandmarkId = active?.let { CombatCatalog.raidBossById[it.bossId]?.landmarkId } ?: "raid_titan_sanctum"
                    val lm = landmarkOf(raidLandmarkId)
                    WaypointTarget("Misi: ${quest.title}", lm.worldX, lm.worldY, lm.colorHex)
                }
                else -> {
                    val lm = landmarkOf("plaza")
                    WaypointTarget("Misi: ${quest.title}", lm.worldX, lm.worldY, lm.colorHex)
                }
            }
        }

        _uiState.update { it.copy(waypoint = target) }
        emitSfx(SfxType.UI_CLICK, volume = 0.6f)
        showBanner("Penunjuk arah aktif: ${quest.title}! Ikuti panah di sekitar karakter.")
    }

    private fun resolveTeleportTier(save: PlayerSave): Int {
        val equipped = save.appearance.teleportEffectId
        if (!save.ownsCosmetic(equipped)) return 0
        return when (equipped) {
            "tp_dasar" -> 1 // Dasar (10.000G)
            "tp_elit" -> 2  // Elit (20.000G)
            "tp_master" -> 3 // Master (40.000G)
            else -> 0 // tp_none (belum beli / tanpa efek)
        }
    }

    fun fastTravelTo(landmark: com.example.data.MapLandmarkDef) {
        var targetX = landmark.worldX.coerceIn(90f, WorldBounds.WIDTH - 90f)
        var targetY = landmark.worldY.coerceIn(100f, WorldBounds.HEIGHT - 90f)
        if (WorldLayout.isBlockedByLake(targetX, targetY)) {
            targetX = WorldBounds.PIER_X - 40f
            targetY = WorldBounds.PIER_Y
        }
        lastPartySyncMs = 0L
        val tpTier = resolveTeleportTier(_uiState.value.save)
        if (tpTier > 0) {
            emitSfx(SfxType.MAGIC, volume = 0.78f, pitchJitter = 0.04f)
        } else {
            emitSfx(SfxType.UI_CLICK, volume = 0.68f)
        }
        _uiState.update { state ->
            val activeRaid = currentActiveRaid()
            state.copy(
                inEstate = false,
                inHouseInterior = false,
                inMiningCave = false,
                playerX = targetX,
                playerY = targetY,
                waypoint = null,
                activePanel = ActivePanel.NONE,
                currentZone = WorldLayout.zoneNameFor(targetX, targetY),
                inCombatZone = WorldLayout.isCombatZone(targetX, targetY),
                nearbyTarget = findNearestTarget(targetX, targetY, state.nodes, state.monsters, state.save, activeRaid),
                teleportFxTimer = if (tpTier > 0) 1.35f else 0f,
                teleportFxDuration = 1.35f,
                teleportFxX = targetX,
                teleportFxY = targetY,
                teleportFxTier = tpTier,
                popups = state.popups + createPopup("Teleport: ${landmark.name}", targetX, targetY - 46f, landmark.colorHex)
            )
        }
        showBanner("Tiba di ${landmark.name}!")
    }

    // --- WILAYAHKU (PRIVATE PLAYER ESTATE: BUY, ENTER, EXIT, FREE PLACEMENT) ---

    fun purchaseEstate() {
        val save = _uiState.value.save
        if (save.estateUnlocked) {
            enterEstate()
            return
        }
        if (save.level < GameCatalog.ESTATE_UNLOCK_LEVEL) {
            showBanner("Level belum cukup! Minimal Level ${GameCatalog.ESTATE_UNLOCK_LEVEL} untuk membeli Wilayahku.")
            return
        }
        if (save.gold < GameCatalog.ESTATE_UNLOCK_GOLD) {
            showBanner("Emas tidak cukup! Butuh ${GameCatalog.ESTATE_UNLOCK_GOLD} Emas untuk membeli Wilayahku.")
            return
        }
        val updated = save.copy(
            gold = save.gold - GameCatalog.ESTATE_UNLOCK_GOLD,
            estateUnlocked = true,
            houseLevel = 1L
        ).addXp(180L).withRecomputedPower()
        emitSfx(SfxType.LEVELUP, volume = 0.90f)
        _uiState.update { state ->
            val spawnY = EstateBounds.spawnY(updated.houseLevel.toInt())
            val animalPos = buildAnimalWorldPositions(updated.animals, updated.pasturePens)
            state.copy(
                save = updated,
                inEstate = true,
                playerX = EstateBounds.SPAWN_X,
                playerY = spawnY,
                facingX = 0f,
                facingY = -1f,
                waypoint = null,
                activePanel = ActivePanel.NONE,
                animalPositions = animalPos,
                currentZone = "Wilayahku (Rumah Lv.1)",
                inCombatZone = false,
                popups = state.popups + createPopup("Selamat Datang di Wilayahku!", EstateBounds.SPAWN_X, spawnY - 52f, 0xFFF2C14E)
            )
        }
        showBanner("Wilayahku berhasil dibeli! Temui Pengurus Nara untuk membeli Tanah, Kandang, Ternak & Bibit.")
        saveImmediately()
    }

    fun enterEstate() {
        val state = _uiState.value
        if (!state.save.estateUnlocked) {
            openPanel(ActivePanel.ESTATE_GATE)
            return
        }
        val tpTier = resolveTeleportTier(state.save)
        emitSfx(if (tpTier > 0) SfxType.MAGIC else SfxType.UI_CLICK, volume = 0.72f)
        _uiState.update { cur ->
            val spawnY = EstateBounds.spawnY(cur.save.houseLevel.toInt())
            val animalPos = buildAnimalWorldPositions(cur.save.animals, cur.save.pasturePens)
            cur.copy(
                inEstate = true,
                playerX = EstateBounds.SPAWN_X,
                playerY = spawnY,
                facingX = 0f,
                facingY = -1f,
                waypoint = null,
                activePanel = ActivePanel.NONE,
                animalPositions = animalPos,
                currentZone = "Wilayahku (Rumah Lv.${cur.save.houseLevel})",
                inCombatZone = false,
                teleportFxTimer = if (tpTier > 0) 1.35f else 0f,
                teleportFxDuration = 1.35f,
                teleportFxX = EstateBounds.SPAWN_X,
                teleportFxY = spawnY,
                teleportFxTier = tpTier,
                popups = cur.popups + createPopup("Masuk Wilayahku", EstateBounds.SPAWN_X, spawnY - 46f, 0xFFF2C14E)
            )
        }
        showBanner("Memasuki Wilayahku (Rumah Lv.${state.save.houseLevel})!")
    }

    fun exitEstate() {
        val tpTier = resolveTeleportTier(_uiState.value.save)
        emitSfx(if (tpTier > 0) SfxType.MAGIC else SfxType.UI_CLICK, volume = 0.70f)
        val outX = WorldBounds.HOUSE_X
        val outY = WorldBounds.HOUSE_Y + 125f
        _uiState.update { cur ->
            val nextHeld = if (GameCatalog.isPlaceableEstateItem(cur.heldItemId)) null else cur.heldItemId
            cur.copy(
                inEstate = false,
                inHouseInterior = false,
                playerX = outX,
                playerY = outY,
                facingX = 0f,
                facingY = 1f,
                heldItemId = nextHeld,
                activePanel = ActivePanel.NONE,
                currentZone = WorldLayout.zoneNameFor(outX, outY),
                inCombatZone = false,
                teleportFxTimer = if (tpTier > 0) 1.35f else 0f,
                teleportFxDuration = 1.35f,
                teleportFxX = outX,
                teleportFxY = outY,
                teleportFxTier = tpTier,
                popups = cur.popups + createPopup("Kembali ke Lembah Agung", outX, outY - 46f, 0xFF3CCB7F)
            )
        }
        showBanner("Kembali ke Lembah Agung.")
    }

    // --- HOUSE INTERIOR & GRID-SNAPPED FURNITURE PLACEMENT ---

    private var houseFarewellShownThisVisit: Boolean = false
    private var lastHouseFarewellMs: Long = 0L

    fun dismissHouseNpcDialog() {
        _uiState.update { it.copy(houseNpcDialog = null) }
    }

    private fun buildWelcomeHouseDialog(
        playerName: String,
        furniture: List<com.example.data.PlacedFurniture>
    ): HouseNpcDialogState {
        val name = playerName.ifBlank { "Tuan" }
        val hasStove = furniture.any { it.itemId == "furn_stove" }
        val hasSeat = furniture.any { it.itemId == "furn_chair" || it.itemId == "furn_sofa" }
        val pool = mutableListOf(
            HouseNpcExpression.HAPPY to "Selamat datang pulang, $name! Rumah sudah kubersihkan, silakan beristirahat sejenak.",
            HouseNpcExpression.SMILE to "Akhirnya $name pulang juga! Bagaimana petualanganmu di Lembah Agung hari ini?",
            HouseNpcExpression.SHY to "Eh, $name sudah kembali... Syukurlah kamu pulang dengan selamat. Ayo masuk!",
            HouseNpcExpression.SURPRISED to "Oh, $name! Aku baru saja merapikan ruangan. Selamat datang di rumah!"
        )
        if (hasStove) {
            pool.add(
                HouseNpcExpression.HAPPY to "Selamat datang, $name! Kompor tungkunya sudah siap, sebentar lagi aku buatkan masakan hangat ya!"
            )
        }
        if (hasSeat) {
            pool.add(
                HouseNpcExpression.SMILE to "Selamat pulang, $name! Duduk santai dulu di kursi atau sofa biar lelahmu hilang."
            )
        }
        val (expr, msg) = pool[Random.nextInt(pool.size)]
        return HouseNpcDialogState(
            speaker = "Luna",
            text = msg,
            expression = expr,
            remainingSec = 7.5f
        )
    }

    private fun buildFarewellHouseDialog(playerName: String, durationSec: Float = 6.0f): HouseNpcDialogState {
        val name = playerName.ifBlank { "Tuan" }
        val pool = listOf(
            HouseNpcExpression.SAD to "$name sudah mau keluar lagi ya...? Hati-hati di jalan, jangan lupa cepat pulang!",
            HouseNpcExpression.POUT to "Hmph, baru sebentar di rumah sudah mau pergi bertualang lagi... Jaga dirimu baik-baik ya, $name!",
            HouseNpcExpression.SHY to "Semoga petualangan hari ini lancar, $name! Rumah akan selalu kujaga tetap bersih dan hangat.",
            HouseNpcExpression.SMILE to "Jangan lupa periksa ramuan dan senjatamu sebelum pergi, $name. Aku tunggu kepulanganmu!"
        )
        val (expr, msg) = pool[Random.nextInt(pool.size)]
        return HouseNpcDialogState(
            speaker = "Luna",
            text = msg,
            expression = expr,
            remainingSec = durationSec
        )
    }

    fun enterHouseInterior() {
        val state = _uiState.value
        if (!state.save.estateUnlocked) {
            openPanel(ActivePanel.ESTATE_GATE)
            return
        }
        emitSfx(SfxType.UI_CLICK, volume = 0.72f)
        // Start armed as true so standing near the door at spawn does NOT overwrite the welcome dialog!
        houseFarewellShownThisVisit = true
        _uiState.update { cur ->
            val nextHeld = if (GameCatalog.isPlaceableEstateItem(cur.heldItemId)) null else cur.heldItemId
            val freshNpc = pickNextHouseNpcActivity(
                npc = cur.houseNpc,
                furniture = cur.houseFurniture,
                allowSame = true
            )
            val welcomeDlg = buildWelcomeHouseDialog(cur.save.displayName, cur.houseFurniture)
            cur.copy(
                inEstate = true,
                inHouseInterior = true,
                houseNpc = freshNpc,
                houseNpcDialog = welcomeDlg,
                playerX = HouseInteriorBounds.SPAWN_X,
                playerY = HouseInteriorBounds.SPAWN_Y,
                facingX = 0f,
                facingY = 1f,
                heldItemId = nextHeld,
                activePanel = ActivePanel.NONE,
                currentZone = "Dalam Rumah (Lv.${cur.save.houseLevel})",
                inCombatZone = false,
                popups = cur.popups + createPopup("Selamat Datang di Rumah!", HouseInteriorBounds.SPAWN_X, HouseInteriorBounds.SPAWN_Y - 46f, 0xFFF2C14E)
            )
        }
    }

    fun exitHouseInterior() {
        emitSfx(SfxType.UI_CLICK, volume = 0.70f)
        val outX = EstateBounds.HOUSE_X
        val outY = EstateBounds.HOUSE_Y + 115f
        lastHouseFarewellMs = System.currentTimeMillis()
        _uiState.update { cur ->
            val nextHeld = if (GameCatalog.isFurnitureItem(cur.heldItemId)) null else cur.heldItemId
            val farewellDlg = buildFarewellHouseDialog(cur.save.displayName, durationSec = 5.5f)
            cur.copy(
                inEstate = true,
                inHouseInterior = false,
                houseNpcDialog = farewellDlg,
                playerX = outX,
                playerY = outY,
                facingX = 0f,
                facingY = 1f,
                heldItemId = nextHeld,
                activePanel = ActivePanel.NONE,
                currentZone = "Wilayahku (Rumah Lv.${cur.save.houseLevel})",
                inCombatZone = false,
                popups = cur.popups + createPopup("Keluar ke Wilayahku", outX, outY - 46f, 0xFF3CCB7F)
            )
        }
    }

    fun enterMiningCave(entranceX: Float = WorldBounds.STARTER_MINE_CAVE_X, entranceY: Float = WorldBounds.STARTER_MINE_CAVE_Y) {
        emitSfx(SfxType.UI_CLICK, volume = 0.74f)
        autoGatherNodeId = null
        lastPartySyncMs = 0L
        _uiState.update { cur ->
            cur.copy(
                inEstate = false,
                inHouseInterior = false,
                inMiningCave = true,
                caveReturnX = entranceX,
                caveReturnY = entranceY + 68f,
                playerX = MiningCaveBounds.SPAWN_X,
                playerY = MiningCaveBounds.SPAWN_Y,
                facingX = 0f,
                facingY = -1f,
                fishing = FishingMinigameState(),
                activePanel = ActivePanel.NONE,
                currentZone = "Gua Tambang",
                inCombatZone = false,
                popups = cur.popups + createPopup("Memasuki Gua Tambang!", MiningCaveBounds.SPAWN_X, MiningCaveBounds.SPAWN_Y - 46f, 0xFF64E3FF)
            )
        }
    }

    fun exitMiningCave() {
        emitSfx(SfxType.UI_CLICK, volume = 0.70f)
        autoGatherNodeId = null
        lastPartySyncMs = 0L
        _uiState.update { cur ->
            val outX = cur.caveReturnX
            val outY = cur.caveReturnY
            cur.copy(
                inMiningCave = false,
                playerX = outX,
                playerY = outY,
                facingX = 0f,
                facingY = 1f,
                activePanel = ActivePanel.NONE,
                currentZone = WorldLayout.zoneNameFor(outX, outY),
                inCombatZone = WorldLayout.isCombatZone(outX, outY),
                popups = cur.popups + createPopup("Keluar dari Gua Tambang", outX, outY - 46f, 0xFFF2C14E)
            )
        }
    }

    fun rotateHeldFurniture() {
        _uiState.update { cur ->
            val nextRot = (cur.heldFurnitureRotation + 1) and 3
            cur.copy(heldFurnitureRotation = nextRot)
        }
        emitSfx(SfxType.UI_CLICK, volume = 0.55f)
    }

    private fun placeHeldFurniture(itemId: String, gx: Float, gy: Float, rotation: Int, canPlace: Boolean) {
        val state = _uiState.value
        if (!state.inHouseInterior) {
            showBanner("Masuk ke dalam Rumah terlebih dahulu untuk menaruh furnitur!")
            return
        }
        if (!canPlace) {
            showBanner("Kotak grid sudah terisi atau terlalu dekat pintu! Geser sedikit.")
            return
        }
        if (state.save.countOf(itemId) <= 0L) {
            _uiState.update { it.copy(heldItemId = null) }
            return
        }
        if (state.houseFurniture.size >= 64) {
            showBanner("Batas maksimal furnitur di dalam rumah tercapai (64/64)!")
            return
        }
        val itemDef = GameCatalog.itemById[itemId] ?: return
        val newFurn = com.example.data.PlacedFurniture(
            furnitureId = "f_${System.currentTimeMillis()}_${Random.nextInt(100, 999)}",
            itemId = itemId,
            x = gx,
            y = gy,
            rotation = rotation and 3
        )
        val updatedSave = state.save.removeItem(itemId, 1).withRecomputedPower()
        val updatedFurn = state.houseFurniture + newFurn
        val remaining = updatedSave.countOf(itemId)
        repository.persistLocalFurniture(currentUserId, updatedFurn, slotId = slotId)
        emitSfx(SfxType.BUILD, volume = 0.78f)
        val furnReactionDlg = when (itemId) {
            "furn_stove" -> HouseNpcDialogState(
                speaker = "Luna",
                text = "Wah, Kompor Tungku baru! Sekarang aku bisa memasak makanan hangat di rumah ini, ${state.save.displayName.ifBlank { "Tuan" }}!",
                expression = HouseNpcExpression.HAPPY,
                remainingSec = 6.0f
            )
            "furn_chair", "furn_sofa" -> HouseNpcDialogState(
                speaker = "Luna",
                text = "Yeay, ada tempat duduk baru yang nyaman! Rumah kita jadi makin hangat, terima kasih ${state.save.displayName.ifBlank { "Tuan" }}!",
                expression = HouseNpcExpression.HAPPY,
                remainingSec = 6.0f
            )
            else -> null
        }
        _uiState.update {
            it.copy(
                save = updatedSave,
                houseFurniture = updatedFurn,
                houseNpcDialog = furnReactionDlg ?: it.houseNpcDialog,
                heldItemId = if (remaining > 0L) itemId else null,
                popups = it.popups + createPopup("Taruh ${itemDef.name}!", gx, gy - 42f, 0xFF3CCB7F)
            )
        }
        showBanner("${itemDef.name} berhasil ditaruh rapi di grid! (Sisa di Tas: $remaining)")
        saveImmediately()
    }

    fun pickupHouseFurniture(furnitureId: String) {
        val state = _uiState.value
        if (!state.inHouseInterior) return
        val target = state.houseFurniture.firstOrNull { it.furnitureId == furnitureId } ?: return
        val itemDef = GameCatalog.itemById[target.itemId]
        val updatedFurn = state.houseFurniture.filterNot { it.furnitureId == furnitureId }
        val updatedSave = state.save.addItem(target.itemId, 1).withRecomputedPower()
        repository.persistLocalFurniture(currentUserId, updatedFurn, slotId = slotId)
        emitSfx(SfxType.COIN, volume = 0.72f)
        _uiState.update {
            it.copy(
                save = updatedSave,
                houseFurniture = updatedFurn,
                popups = it.popups + createPopup("+1 ${itemDef?.name ?: "Furnitur"}", target.x, target.y - 42f, 0xFFF2C14E)
            )
        }
        showBanner("${itemDef?.name ?: "Furnitur"} diangkat kembali ke Tas (+1)!")
        saveImmediately()
    }

    fun removeNearbyHouseFurniture() {
        val target = _uiState.value.nearbyTarget as? NearbyTarget.PlacedHouseFurniture ?: return
        pickupHouseFurniture(target.furnitureId)
    }

    private fun pickRandomHouseFloorSpot(
        furniture: List<com.example.data.PlacedFurniture>,
        fromX: Float,
        fromY: Float,
        minDist: Float = 150f
    ): Pair<Float, Float> {
        var bestX = 860f
        var bestY = 540f
        var bestScore = -1f
        for (attempt in 0 until 28) {
            val rx = 180f + Random.nextFloat() * 1240f
            val ry = 325f + Random.nextFloat() * 465f
            if (HouseInteriorBounds.isNearExitDoor(rx, ry)) continue
            var blocked = false
            for (f in furniture) {
                if (f.itemId == "furn_rug") continue
                if (abs(rx - f.x) < 58f && abs(ry - f.y) < 52f) {
                    blocked = true
                    break
                }
            }
            if (blocked) continue
            val d = hypot(rx - fromX, ry - fromY)
            if (d >= minDist) return rx to ry
            if (d > bestScore) {
                bestScore = d
                bestX = rx
                bestY = ry
            }
        }
        return bestX to bestY
    }

    private fun pickNextHouseNpcActivity(
        npc: HouseNpcState,
        furniture: List<com.example.data.PlacedFurniture>,
        allowSame: Boolean = false
    ): HouseNpcState {
        val stoves = furniture.filter { it.itemId == "furn_stove" }
        val seats = furniture.filter { it.itemId == "furn_chair" || it.itemId == "furn_sofa" }
        val eligible = ArrayList<HouseNpcActivity>(4).apply {
            add(HouseNpcActivity.MOPPING)
            add(HouseNpcActivity.DANCING)
            if (stoves.isNotEmpty()) add(HouseNpcActivity.COOKING)
            if (seats.isNotEmpty()) add(HouseNpcActivity.SITTING)
        }
        val pool = if (!allowSame && eligible.size > 1) {
            eligible.filterNot { it == npc.activity }
        } else {
            eligible
        }
        val nextAct = pool[Random.nextInt(pool.size)]
        // Minimum 60 seconds (1 minute) up to 95 seconds before switching to next random activity
        val durationSec = 60f + Random.nextFloat() * 35f

        return when (nextAct) {
            HouseNpcActivity.COOKING -> {
                val stove = stoves[Random.nextInt(stoves.size)]
                val tx = stove.x.coerceIn(40f, 1560f)
                val ty = (stove.y + 44f).coerceIn(270f, 860f)
                npc.copy(
                    activity = HouseNpcActivity.COOKING,
                    targetX = tx,
                    targetY = ty,
                    targetFurnitureId = stove.furnitureId,
                    activityTimerSec = durationSec,
                    subActionTimerSec = 14f,
                    isMoving = hypot(tx - npc.x, ty - npc.y) > 4f
                )
            }
            HouseNpcActivity.SITTING -> {
                val seat = seats[Random.nextInt(seats.size)]
                val tx = seat.x
                val ty = seat.y + 4f
                npc.copy(
                    activity = HouseNpcActivity.SITTING,
                    targetX = tx,
                    targetY = ty,
                    targetFurnitureId = seat.furnitureId,
                    activityTimerSec = durationSec,
                    subActionTimerSec = 16f,
                    isMoving = hypot(tx - npc.x, ty - npc.y) > 4f
                )
            }
            HouseNpcActivity.MOPPING -> {
                val (tx, ty) = pickRandomHouseFloorSpot(furniture, npc.x, npc.y, minDist = 170f)
                npc.copy(
                    activity = HouseNpcActivity.MOPPING,
                    targetX = tx,
                    targetY = ty,
                    targetFurnitureId = null,
                    activityTimerSec = durationSec,
                    subActionTimerSec = 10f + Random.nextFloat() * 7f,
                    isMoving = hypot(tx - npc.x, ty - npc.y) > 4f
                )
            }
            HouseNpcActivity.DANCING -> {
                val (tx, ty) = pickRandomHouseFloorSpot(furniture, npc.x, npc.y, minDist = 130f)
                npc.copy(
                    activity = HouseNpcActivity.DANCING,
                    targetX = tx,
                    targetY = ty,
                    targetFurnitureId = null,
                    activityTimerSec = durationSec,
                    subActionTimerSec = 7f + Random.nextFloat() * 6f,
                    isMoving = hypot(tx - npc.x, ty - npc.y) > 4f
                )
            }
        }
    }

    private fun tickHouseNpc(
        npc: HouseNpcState,
        dt: Float,
        furniture: List<com.example.data.PlacedFurniture>
    ): HouseNpcState {
        var cur = npc.copy(
            animTime = npc.animTime + dt,
            activityTimerSec = npc.activityTimerSec - dt
        )

        // If target stove or chair/sofa was picked up by the player, gracefully switch to another random activity
        val targetFurn = cur.targetFurnitureId?.let { tid -> furniture.firstOrNull { it.furnitureId == tid } }
        if ((cur.activity == HouseNpcActivity.COOKING || cur.activity == HouseNpcActivity.SITTING) && targetFurn == null) {
            return pickNextHouseNpcActivity(cur, furniture, allowSame = false)
        }

        // Switch to a new random eligible activity once the >= 60s timer completes
        if (cur.activityTimerSec <= 0f) {
            return pickNextHouseNpcActivity(cur, furniture, allowSame = false)
        }

        val dx = cur.targetX - cur.x
        val dy = cur.targetY - cur.y
        val dist = hypot(dx, dy)
        if (dist > 4f) {
            val speed = 108f
            val step = min(dist, speed * dt)
            val nx = (cur.x + (dx / dist) * step).coerceIn(36f, 1564f)
            val ny = (cur.y + (dy / dist) * step).coerceIn(228f, 868f)
            val face = if (abs(dx) > abs(dy)) {
                if (dx >= 0f) AnimalFacing.RIGHT else AnimalFacing.LEFT
            } else {
                if (dy >= 0f) AnimalFacing.DOWN else AnimalFacing.UP
            }
            return cur.copy(
                x = nx,
                y = ny,
                facing = face,
                isMoving = true
            )
        }

        // Arrived at activity destination — perform grounded activity!
        cur = cur.copy(x = cur.targetX, y = cur.targetY, isMoving = false)
        return when (cur.activity) {
            HouseNpcActivity.COOKING -> cur.copy(facing = AnimalFacing.UP)
            HouseNpcActivity.SITTING -> {
                val seatFace = when ((targetFurn?.rotation ?: 0) and 3) {
                    1 -> AnimalFacing.UP
                    2 -> AnimalFacing.LEFT
                    3 -> AnimalFacing.RIGHT
                    else -> AnimalFacing.DOWN
                }
                cur.copy(facing = seatFace)
            }
            HouseNpcActivity.MOPPING -> {
                val nextSub = cur.subActionTimerSec - dt
                if (nextSub <= 0f) {
                    // Move to a different floor area so she mops around the room, never stuck in one spot!
                    val (tx, ty) = pickRandomHouseFloorSpot(furniture, cur.x, cur.y, minDist = 180f)
                    cur.copy(
                        targetX = tx,
                        targetY = ty,
                        subActionTimerSec = 10f + Random.nextFloat() * 7f,
                        isMoving = true
                    )
                } else {
                    cur.copy(subActionTimerSec = nextSub)
                }
            }
            HouseNpcActivity.DANCING -> {
                val nextSub = cur.subActionTimerSec - dt
                if (nextSub <= 0f) {
                    if (Random.nextFloat() < 0.35f) {
                        val (tx, ty) = pickRandomHouseFloorSpot(furniture, cur.x, cur.y, minDist = 120f)
                        cur.copy(
                            targetX = tx,
                            targetY = ty,
                            subActionTimerSec = 7f + Random.nextFloat() * 6f,
                            isMoving = true
                        )
                    } else {
                        val dirs = AnimalFacing.values()
                        cur.copy(
                            facing = dirs[Random.nextInt(dirs.size)],
                            subActionTimerSec = 6f + Random.nextFloat() * 5f
                        )
                    }
                } else {
                    cur.copy(subActionTimerSec = nextSub)
                }
            }
        }
    }

    private fun isBlockedInHouse(x: Float, y: Float, furniture: List<com.example.data.PlacedFurniture>): Boolean {
        for (f in furniture) {
            if (f.itemId == "furn_rug") continue
            val dx = kotlin.math.abs(x - f.x)
            val dy = kotlin.math.abs(y - f.y)
            if (dx < 34f && dy < 26f) return true
        }
        return false
    }

    private fun placeHeldEstateItem(itemId: String, targetX: Float, targetY: Float, canPlace: Boolean) {
        val state = _uiState.value
        if (!state.inEstate) {
            showBanner("Masuk ke Wilayahku terlebih dahulu untuk menaruh bangunan!")
            return
        }
        if (state.save.countOf(itemId) <= 0) {
            _uiState.update { it.copy(heldItemId = null) }
            return
        }
        if (!canPlace) {
            showBanner("Area ini terhalang atau terlalu dekat dengan bangunan lain! Geser sedikit.")
            return
        }
        when (itemId) {
            "farm_plot_item" -> {
                if (state.save.farmPlots.size >= GameCatalog.MAX_FARM_PLOTS) {
                    showBanner("Jumlah petak tanah pertanian sudah maksimal (${GameCatalog.MAX_FARM_PLOTS})!")
                    return
                }
                val nextIdx = (state.save.farmPlots.maxOfOrNull { it.plotIndex } ?: -1) + 1
                val newPlot = FarmPlotState(plotIndex = nextIdx, x = targetX, y = targetY)
                val updated = state.save
                    .removeItem("farm_plot_item", 1)
                    .copy(farmPlots = state.save.farmPlots + newPlot)
                    .withRecomputedPower()
                val left = updated.countOf("farm_plot_item")
                emitSfx(SfxType.BUILD, volume = 0.82f)
                _uiState.update {
                    it.copy(
                        save = updated,
                        heldItemId = if (left > 0) "farm_plot_item" else null,
                        swingTimer = 0.28f,
                        heroAction = HeroActionKind.FARM_HOE,
                        popups = it.popups + createPopup("Tanah Pertanian Dipasang!", targetX, targetY - 36f, 0xFF3CCB7F)
                    )
                }
                showBanner(if (left > 0) "Tanah dipasang! Sisa $left di Tas — jalan & tekan A untuk taruh lagi." else "Tanah Pertanian berhasil dipasang!")
                saveImmediately()
            }
            "pasture_pen_item", "pen_sheep_item", "pen_rabbit_item", "pen_cow_item", "pen_pigeon_item" -> {
                if (state.save.pasturePens.size >= GameCatalog.MAX_PASTURE_PENS) {
                    showBanner("Jumlah Kandang Peternakan sudah maksimal (${GameCatalog.MAX_PASTURE_PENS})!")
                    return
                }
                val penType = GameCatalog.penTypeFromItemId(itemId) ?: "chicken"
                val penName = GameCatalog.penLabel(penType)
                val reusedPenId = movingPenId?.takeIf { movingPenType == penType }
                val newPen = PlacedPasturePen(
                    penId = reusedPenId ?: "pen_${penType}_${System.currentTimeMillis()}_${state.save.pasturePens.size}",
                    x = targetX,
                    y = targetY,
                    penType = penType
                )
                if (reusedPenId != null) {
                    movingPenId = null
                    movingPenType = null
                }
                val updated = state.save
                    .removeItem(itemId, 1)
                    .copy(pasturePens = state.save.pasturePens + newPen)
                    .withRecomputedPower()
                val newAnimPositions = buildAnimalWorldPositions(updated.animals, updated.pasturePens)
                val left = updated.countOf(itemId)
                emitSfx(SfxType.BUILD, volume = 0.86f)
                _uiState.update {
                    it.copy(
                        save = updated,
                        animalPositions = newAnimPositions,
                        heldItemId = if (left > 0) itemId else null,
                        swingTimer = 0.30f,
                        heroAction = HeroActionKind.NONE,
                        popups = it.popups + createPopup("$penName Dipasang!", targetX, targetY - 46f, 0xFFF2C14E)
                    )
                }
                showBanner(if (left > 0) "$penName dipasang rapi! Sisa $left di Tas." else "$penName berhasil dipasang! Dekati & tekan A untuk memindahkannya.")
                saveImmediately()
            }
            else -> {
                val structId = GameCatalog.structureIdFromItemId(itemId) ?: return
                val def = GameCatalog.structures.firstOrNull { it.id == structId } ?: return
                val newPlaced = PlacedStructure(structureId = structId, x = targetX, y = targetY)
                val updated = state.save
                    .removeItem(itemId, 1)
                    .copy(
                        structures = if (state.save.structures.contains(structId)) state.save.structures else state.save.structures + structId,
                        placedStructures = state.save.placedStructures.filterNot { it.structureId == structId } + newPlaced
                    )
                    .withRecomputedPower()
                emitSfx(SfxType.BUILD, volume = 0.88f)
                _uiState.update {
                    it.copy(
                        save = updated,
                        heldItemId = null,
                        swingTimer = 0.30f,
                        heroAction = HeroActionKind.NONE,
                        popups = it.popups + createPopup("${def.name} Dipasang!", targetX, targetY - 46f, def.colorHex)
                    )
                }
                showBanner("${def.name} berhasil dipasang di Wilayahku! Dekati & tekan A jika ingin memindahkannya.")
                saveImmediately()
            }
        }
    }

    private var movingPenId: String? = null
    private var movingPenType: String? = null

    fun pickupPasturePen(penId: String) {
        val state = _uiState.value
        if (!state.inEstate) return
        val pen = state.save.pasturePens.firstOrNull { it.penId == penId } ?: return
        val itemId = GameCatalog.penItemIdFromType(pen.penType)
        val penName = GameCatalog.penLabel(pen.penType)
        movingPenId = pen.penId
        movingPenType = pen.penType
        val updated = state.save
            .copy(pasturePens = state.save.pasturePens.filterNot { it.penId == penId })
            .addItem(itemId, 1)
            .withRecomputedPower()
        val newAnimPositions = buildAnimalWorldPositions(updated.animals, updated.pasturePens)
        emitSfx(SfxType.BUILD, volume = 0.78f)
        _uiState.update {
            it.copy(
                save = updated,
                animalPositions = newAnimPositions,
                heldItemId = itemId,
                swingTimer = 0.25f,
                heroAction = HeroActionKind.NONE,
                popups = it.popups + createPopup("$penName Diangkat!", pen.x, pen.y - 40f, 0xFFF2C14E)
            )
        }
        showBanner("$penName siap dipindahkan! Jalan ke kotak grid yang rapi lalu tekan A untuk menaruhnya.")
        saveImmediately()
    }

    fun pickupEstateStructure(structureId: String) {
        val state = _uiState.value
        if (!state.inEstate) return
        val placed = state.save.placedStructures.firstOrNull { it.structureId == structureId } ?: return
        val def = GameCatalog.structures.firstOrNull { it.id == structureId } ?: return
        val itemId = GameCatalog.structureItemId(structureId)
        val updated = state.save
            .copy(placedStructures = state.save.placedStructures.filterNot { it.structureId == structureId })
            .addItem(itemId, 1)
            .withRecomputedPower()
        emitSfx(SfxType.BUILD, volume = 0.78f)
        _uiState.update {
            it.copy(
                save = updated,
                heldItemId = itemId,
                swingTimer = 0.25f,
                heroAction = HeroActionKind.NONE,
                popups = it.popups + createPopup("${def.name} Diangkat!", placed.x, placed.y - 40f, def.colorHex)
            )
        }
        showBanner("${def.name} siap dipindahkan! Jalan ke posisi baru lalu tekan A, atau tekan X untuk simpan di Tas.")
        saveImmediately()
    }

    fun removeNearbyFarmPlot() {
        val state = _uiState.value
        if (!state.inEstate) return
        val target = state.nearbyTarget as? NearbyTarget.FarmPlot ?: return
        val plot = state.save.farmPlots.firstOrNull { it.plotIndex == target.plotIndex } ?: return
        val updated = state.save
            .copy(farmPlots = state.save.farmPlots.filterNot { it.plotIndex == plot.plotIndex })
            .addItem("farm_plot_item", 1)
            .withRecomputedPower()
        emitSfx(SfxType.BUILD, volume = 0.75f)
        _uiState.update {
            it.copy(
                save = updated,
                swingTimer = 0.25f,
                heroAction = HeroActionKind.FARM_HOE,
                popups = it.popups + createPopup("Tanah Dihapus (+1 Tas)", plot.x, plot.y - 36f, 0xFFFF8A65)
            )
        }
        showBanner("Tanah pertanian dihapus & dikembalikan ke Tas.")
        saveImmediately()
    }

    // --- 60FPS WORLD LOOP ---

    private var gameLoopJob: Job? = null

    private fun startGameLoop() {
        if (gameLoopJob?.isActive == true) return
        gameLoopJob = viewModelScope.launch {
            var lastTickMs = System.currentTimeMillis()
            while (isActive) {
                delay(24L) // ~42 FPS smooth low-overhead Compose loop
                val nowMs = System.currentTimeMillis()
                val dt = ((nowMs - lastTickMs) / 1000f).coerceIn(0.005f, 0.08f)
                lastTickMs = nowMs

                var wasDefeatedThisTick = false
                var rainWateredBanner = false
                var triggerAutoGatherId: String? = null
                var fishingAutoResolve: Boolean? = null
                var finishedCookingBanner: String? = null
                _uiState.update { state ->
                    if (state.loading) return@update state

                    val ax = analogX
                    val ay = analogY
                    val mag = hypot(ax, ay)
                    // Moving joystick while waiting for fish quietly cancels fishing so player can walk away freely
                    val cancelledFishByMove = state.fishing.isWaitingForBite && mag > 0.28f
                    val workingFishing = if (cancelledFishByMove) FishingMinigameState() else state.fishing
                    val canWalk = state.activePanel == ActivePanel.NONE && !workingFishing.active
                    val isMoving = canWalk && mag > 0.08f

                    var px = state.playerX
                    var py = state.playerY
                    var fx = state.facingX
                    var fy = state.facingY
                    var walkPhase = state.walkPhase

                    val nextBuff = if (state.activeBuff.remainingSec > 0f) {
                        val rem = max(0f, state.activeBuff.remainingSec - dt)
                        if (rem <= 0f) ActiveBuffState() else state.activeBuff.copy(remainingSec = rem)
                    } else state.activeBuff

                    var updatedSave = state.save
                    val isActuallySprinting = isMoving && state.sprinting && updatedSave.energy > 0L

                    if (isMoving) {
                        val baseSpeed = if (isActuallySprinting) 325f else 220f
                        val agiSpeedBonus = state.save.agiSpeedBonus
                        val speed = baseSpeed * (1f + nextBuff.speedBonusPercent / 100f + agiSpeedBonus)
                        if (state.inHouseInterior) {
                            val nextX = (px + ax * speed * dt).coerceIn(HouseInteriorBounds.FLOOR_LEFT, HouseInteriorBounds.FLOOR_RIGHT)
                            val nextY = (py + ay * speed * dt).coerceIn(HouseInteriorBounds.FLOOR_TOP, HouseInteriorBounds.FLOOR_BOTTOM)
                            val furn = state.houseFurniture
                            val currentlyStuck = isBlockedInHouse(px, py, furn)
                            if (currentlyStuck || !isBlockedInHouse(nextX, nextY, furn)) {
                                px = nextX
                                py = nextY
                            } else if (!isBlockedInHouse(nextX, py, furn)) {
                                px = nextX
                            } else if (!isBlockedInHouse(px, nextY, furn)) {
                                py = nextY
                            }
                        } else if (state.inMiningCave) {
                            val nextX = (px + ax * speed * dt).coerceIn(MiningCaveBounds.FLOOR_LEFT, MiningCaveBounds.FLOOR_RIGHT)
                            val nextY = (py + ay * speed * dt).coerceIn(MiningCaveBounds.FLOOR_TOP, MiningCaveBounds.FLOOR_BOTTOM)
                            val cNodes = state.caveNodes
                            val currentlyStuck = WorldLayout.isBlockedInMiningCave(px, py, cNodes)
                            if (currentlyStuck || !WorldLayout.isBlockedInMiningCave(nextX, nextY, cNodes)) {
                                px = nextX
                                py = nextY
                            } else if (!WorldLayout.isBlockedInMiningCave(nextX, py, cNodes)) {
                                px = nextX
                            } else if (!WorldLayout.isBlockedInMiningCave(px, nextY, cNodes)) {
                                py = nextY
                            }
                        } else if (state.inEstate) {
                            val houseLv = state.save.houseLevel.toInt()
                            val estW = EstateBounds.widthForHouseLevel(houseLv)
                            val estH = EstateBounds.heightForHouseLevel(houseLv)
                            val nextX = (px + ax * speed * dt).coerceIn(75f, estW - 75f)
                            val nextY = (py + ay * speed * dt).coerceIn(95f, estH - 75f)
                            val pens = state.save.pasturePens
                            val placedStructs = updatedSave.placedStructures
                            val currentlyStuck = WorldLayout.isBlockedInEstate(px, py, pens, placedStructs)
                            if (currentlyStuck || !WorldLayout.isBlockedInEstate(nextX, nextY, pens, placedStructs)) {
                                px = nextX
                                py = nextY
                            } else if (!WorldLayout.isBlockedInEstate(nextX, py, pens, placedStructs)) {
                                px = nextX
                            } else if (!WorldLayout.isBlockedInEstate(px, nextY, pens, placedStructs)) {
                                py = nextY
                            }
                        } else {
                            val nextX = (px + ax * speed * dt).coerceIn(70f, WorldBounds.WIDTH - 70f)
                            val nextY = (py + ay * speed * dt).coerceIn(90f, WorldBounds.HEIGHT - 70f)
                            val builtStructs = updatedSave.structures
                            val currentlyStuck = WorldLayout.isBlockedByWorld(px, py, state.nodes, builtStructs)
                            if (currentlyStuck || !WorldLayout.isBlockedByWorld(nextX, nextY, state.nodes, builtStructs)) {
                                px = nextX
                                py = nextY
                            } else if (!WorldLayout.isBlockedByWorld(nextX, py, state.nodes, builtStructs)) {
                                px = nextX
                            } else if (!WorldLayout.isBlockedByWorld(px, nextY, state.nodes, builtStructs)) {
                                py = nextY
                            }
                        }
                        fx = ax / mag
                        fy = ay / mag
                        walkPhase += dt * (if (isActuallySprinting) 13f else 9f)
                        if (isActuallySprinting) {
                            sprintStaAccum += dt * 1.4f
                            if (sprintStaAccum >= 1f) {
                                val drain = sprintStaAccum.toLong()
                                sprintStaAccum -= drain.toFloat()
                                updatedSave = updatedSave.copy(energy = (updatedSave.energy - drain).coerceAtLeast(0L))
                            }
                        }
                    }

                    // 3-Bar System: HP (Potion HP only), MP (slow regen), STA (optimized rest regen + food!)
                    val maxHp = computeMaxHp(updatedSave)
                    val maxMp = computeMaxMp(updatedSave)
                    val maxSta = updatedSave.maxEnergy
                    var curHp = state.playerHp.coerceAtMost(maxHp)
                    var curMp = state.playerMp.coerceAtMost(maxMp)
                    var hitFlash = max(0f, state.playerHitFlash - dt)
                    val newPopups = mutableListOf<FloatingPopup>()

                    val nearHome = if (state.inHouseInterior) {
                        true
                    } else if (state.inEstate) {
                        WorldLayout.distance(px, py, EstateBounds.HOUSE_X, EstateBounds.HOUSE_Y + 60f) < 280f
                    } else {
                        WorldLayout.distance(px, py, WorldBounds.HOUSE_X, WorldBounds.HOUSE_Y + 60f) < 240f
                    }
                    if (!isMoving && updatedSave.energy < maxSta) {
                        val regenInterval = if (nearHome) 2000L else 3500L
                        val regenAmount = if (nearHome) 3L else 1L
                        if (nowMs - lastStaRegenMs >= regenInterval) {
                            lastStaRegenMs = nowMs
                            updatedSave = updatedSave.copy(energy = (updatedSave.energy + regenAmount).coerceAtMost(maxSta))
                        }
                    }
                    if (curMp < maxMp && nowMs - lastMpRegenMs >= 2600L) {
                        lastMpRegenMs = nowMs
                        curMp = (curMp + 1).coerceAtMost(maxMp)
                    }

                    // Active Cooking Timer completion check
                    var nextCooking = state.activeCooking
                    if (state.activeCooking.isNotEmpty()) {
                        val stillCooking = mutableListOf<CookingJob>()
                        var cookedAny = false
                        for (job in state.activeCooking) {
                            if (nowMs >= job.finishAtMs) {
                                cookedAny = true
                                updatedSave = updatedSave
                                    .addItem(job.outputItemId, job.outputQty)
                                    .incrementQuest("dishes_cooked", 1)
                                    .addXp(job.xpReward.toLong())
                                    .withRecomputedPower()
                                val dishName = GameCatalog.itemById[job.outputItemId]?.name ?: job.outputItemId
                                newPopups += createPopup("Matang: ${job.outputQty}x $dishName!", px, py - 56f, 0xFFF2C14E)
                                finishedCookingBanner = "Masakan matang! +${job.outputQty}x $dishName masuk ke Tas."
                            } else {
                                stillCooking += job
                            }
                        }
                        if (cookedAny) {
                            nextCooking = stillCooking
                            emitSfx(SfxType.COIN, volume = 0.80f)
                        }
                    }

                    // Active Workshop Processing Timer completion check
                    var nextWorkshopJobs = state.activeWorkshopJobs
                    if (state.activeWorkshopJobs.isNotEmpty()) {
                        val stillWorking = mutableListOf<WorkshopJob>()
                        var finishedAnyWs = false
                        for (job in state.activeWorkshopJobs) {
                            if (nowMs >= job.finishAtMs) {
                                finishedAnyWs = true
                                updatedSave = updatedSave
                                    .addItem(job.outputItemId, job.outputQty)
                                    .incrementQuest("dishes_cooked", job.batchCount)
                                    .addXp(job.xpReward)
                                    .withRecomputedPower()
                                val itemDef = GameCatalog.itemById[job.outputItemId]
                                val itemName = itemDef?.name ?: job.outputItemId
                                newPopups += createPopup(
                                    "Selesai: +${job.outputQty}x $itemName!",
                                    px,
                                    py - 56f,
                                    itemDef?.accentHex ?: 0xFFF2C14E,
                                    iconItemId = job.outputItemId
                                )
                                finishedCookingBanner = "Olahan pondok selesai! +${job.outputQty}x $itemName masuk ke Tas."
                            } else {
                                stillWorking += job
                            }
                        }
                        if (finishedAnyWs) {
                            nextWorkshopJobs = stillWorking
                            emitSfx(SfxType.COIN, volume = 0.85f)
                        }
                    }

                    // Crop growth stage tick
                    val hasWindmill = updatedSave.structures.contains("windmill")
                    val speedMult = if (hasWindmill) 1.25f else 1.0f
                    var cropsChanged = false
                    val cropTick = ((state.worldTime + dt) * 4f).toInt() != (state.worldTime * 4f).toInt()
                    val newPlots = if (!cropTick) updatedSave.farmPlots else updatedSave.farmPlots.map { plot ->
                        if (plot.cropId.isNotBlank() && plot.stage in 1..2) {
                            val cropDef = GameCatalog.cropBySeedId[plot.cropId]
                            if (cropDef != null) {
                                val waterMult = if (plot.watered) 1.75f else 1.0f
                                val effectiveSec = (cropDef.growthSeconds / (speedMult * waterMult)).coerceAtLeast(5f)
                                val elapsedSec = (nowMs - plot.plantedAtMs) / 1000f
                                val nextStage = when {
                                    elapsedSec >= effectiveSec -> 3
                                    elapsedSec >= effectiveSec * 0.45f -> 2
                                    else -> 1
                                }
                                if (nextStage != plot.stage) {
                                    cropsChanged = true
                                    plot.copy(stage = nextStage)
                                } else plot
                            } else plot
                        } else plot
                    }
                    if (cropsChanged) {
                        updatedSave = updatedSave.copy(farmPlots = newPlots)
                    }

                    // Resource node respawn & shake decay (skip allocation when idle!)
                    var nodesDirty = false
                    for (i in state.nodes.indices) {
                        val n = state.nodes[i]
                        if (n.shakeTimer > 0f || (n.isDepleted && n.respawnAtMs > 0L && nowMs >= n.respawnAtMs)) {
                            nodesDirty = true
                            break
                        }
                    }
                    val updatedNodes = if (nodesDirty) {
                        state.nodes.map { node ->
                            val nextShake = max(0f, node.shakeTimer - dt)
                            if (node.isDepleted && node.respawnAtMs > 0L && nowMs >= node.respawnAtMs) {
                                node.copy(hp = node.maxHp, respawnAtMs = 0L, shakeTimer = 0f)
                            } else if (nextShake != node.shakeTimer) {
                                node.copy(shakeTimer = nextShake)
                            } else node
                        }
                    } else state.nodes

                    // Mining Cave resource node respawn & shake decay
                    var caveNodesDirty = false
                    for (i in state.caveNodes.indices) {
                        val n = state.caveNodes[i]
                        if (n.shakeTimer > 0f || (n.isDepleted && n.respawnAtMs > 0L && nowMs >= n.respawnAtMs)) {
                            caveNodesDirty = true
                            break
                        }
                    }
                    val updatedCaveNodes = if (caveNodesDirty) {
                        state.caveNodes.map { node ->
                            val nextShake = max(0f, node.shakeTimer - dt)
                            if (node.isDepleted && node.respawnAtMs > 0L && nowMs >= node.respawnAtMs) {
                                node.copy(hp = node.maxHp, respawnAtMs = 0L, shakeTimer = 0f)
                            } else if (nextShake != node.shakeTimer) {
                                node.copy(shakeTimer = nextShake)
                            } else node
                        }
                    } else state.caveNodes

                    // Event Natal: auto-clean unspent Kado Natal & Santa panel if event ended (>= 3 Jan 2027)
                    val christmasActiveNow = ChristmasEvent.isActive(nowMs)
                    if (!christmasActiveNow && updatedSave.countOf(ChristmasEvent.GIFT_ITEM_ID) > 0) {
                        updatedSave = updatedSave.copy(inventory = updatedSave.inventory - ChristmasEvent.GIFT_ITEM_ID)
                    }

                    // Monster AI: 4-way patrol, aggro chase with obstacle sliding, windup & lunge attack, respawn
                    // + Agile fleeing AI for Event Natal Gift-Thief Goblins (removed automatically on 3 Jan 2027!)
                    val updatedMonsters = state.monsters.mapNotNull { m ->
                        if (m.species == MonsterSpecies.GIFT_GOBLIN && !christmasActiveNow) {
                            return@mapNotNull null
                        }
                        if (!m.isAlive) {
                            if (m.respawnAtMs > 0L && nowMs >= m.respawnAtMs) {
                                m.copy(
                                    x = m.homeX,
                                    y = m.homeY,
                                    patrolTargetX = m.homeX,
                                    patrolTargetY = m.homeY,
                                    hp = m.maxHp,
                                    facingRight = true,
                                    facingDir = AnimalFacing.DOWN,
                                    isMoving = false,
                                    respawnAtMs = 0L,
                                    hitFlashTimer = 0f,
                                    attackCooldown = 0.8f,
                                    windupTimer = 0f,
                                    attackLungeTimer = 0f
                                )
                            } else m
                        } else if (
                            m.hitFlashTimer <= 0f && m.windupTimer <= 0f && m.attackLungeTimer <= 0f &&
                            (kotlin.math.abs(m.x - px) > FAR_AI_SKIP_DIST || kotlin.math.abs(m.y - py) > FAR_AI_SKIP_DIST)
                        ) {
                            // Far off-screen & idle: skip AI entirely this frame (no allocation)
                            if (m.isMoving) m.copy(isMoving = false) else m
                        } else {
                            var mx = m.x
                            var my = m.y
                            var ptx = m.patrolTargetX
                            var pty = m.patrolTargetY
                            var facingRight = m.facingRight
                            var facingDir = m.facingDir
                            var moving = false
                            val nextFlash = max(0f, m.hitFlashTimer - dt)
                            var atkCd = max(0f, m.attackCooldown - dt)
                            var windup = m.windupTimer
                            var lunge = max(0f, m.attackLungeTimer - dt)

                            fun faceVector(dx: Float, dy: Float) {
                                if (kotlin.math.abs(dx) < 0.5f && kotlin.math.abs(dy) < 0.5f) return
                                facingRight = dx >= 0f
                                facingDir = if (kotlin.math.abs(dx) >= kotlin.math.abs(dy)) {
                                    if (dx >= 0f) AnimalFacing.RIGHT else AnimalFacing.LEFT
                                } else {
                                    if (dy >= 0f) AnimalFacing.DOWN else AnimalFacing.UP
                                }
                            }

                            val distToPlayer = WorldLayout.distance(mx, my, px, py)
                            val distFromHome = WorldLayout.distance(mx, my, m.homeX, m.homeY)
                            val playerInCombatZone = WorldLayout.isCombatZone(px, py)
                            val atkRange = m.species.attackRange
                            val windupDuration = if (m.species.level >= 8) 0.50f else 0.42f

                            if (m.species.isFleeing) {
                                // === GOBLIN PENCURI KADO: Agile fleeing & zigzag evasion AI (all maps!) ===
                                windup = 0f
                                if (!state.inEstate && !state.inHouseInterior && !state.inMiningCave && state.activePanel == ActivePanel.NONE && distToPlayer < m.species.aggroRange) {
                                    val rawAwayX = mx - px
                                    val rawAwayY = my - py
                                    val awayLen = hypot(rawAwayX, rawAwayY).coerceAtLeast(1f)
                                    var dirX = rawAwayX / awayLen
                                    var dirY = rawAwayY / awayLen
                                    // Nimble zigzag weave so it is exciting & tricky to land hits!
                                    val weave = kotlin.math.sin(state.worldTime * 4.2f + m.homeX * 0.017f) * 0.52f
                                    val perpX = -dirY
                                    val perpY = dirX
                                    dirX += perpX * weave
                                    dirY += perpY * weave
                                    // Softly curve back toward territory if fleeing far from home
                                    if (distFromHome > 560f) {
                                        val homeDx = (m.homeX - mx) / distFromHome.coerceAtLeast(1f)
                                        val homeDy = (m.homeY - my) / distFromHome.coerceAtLeast(1f)
                                        dirX += homeDx * 0.65f
                                        dirY += homeDy * 0.65f
                                    }
                                    val norm = hypot(dirX, dirY).coerceAtLeast(0.01f)
                                    dirX /= norm
                                    dirY /= norm
                                    val panicMult = if (distToPlayer < 145f || m.hitFlashTimer > 0f) 1.24f else 1.02f
                                    val step = m.species.speed * panicMult * dt
                                    val candX = (mx + dirX * step).coerceIn(110f, WorldBounds.WIDTH - 110f)
                                    val candY = (my + dirY * step).coerceIn(110f, WorldBounds.HEIGHT - 110f)
                                    val blockedFull = WorldLayout.isBlockedByWorld(candX, candY, state.nodes, updatedSave.structures)
                                    if (!blockedFull) {
                                        mx = candX
                                        my = candY
                                        faceVector(dirX, dirY)
                                        moving = true
                                    } else if (!WorldLayout.isBlockedByWorld(candX, my, state.nodes, updatedSave.structures)) {
                                        mx = candX
                                        faceVector(dirX, 0f)
                                        moving = true
                                    } else if (!WorldLayout.isBlockedByWorld(mx, candY, state.nodes, updatedSave.structures)) {
                                        my = candY
                                        faceVector(0f, dirY)
                                        moving = true
                                    } else {
                                        // Cornered: dart sideways perpendicular to player
                                        val sideX = (mx + perpX * step).coerceIn(110f, WorldBounds.WIDTH - 110f)
                                        val sideY = (my + perpY * step).coerceIn(110f, WorldBounds.HEIGHT - 110f)
                                        if (!WorldLayout.isBlockedByWorld(sideX, sideY, state.nodes, updatedSave.structures)) {
                                            mx = sideX
                                            my = sideY
                                            faceVector(perpX, perpY)
                                            moving = true
                                        }
                                    }
                                    ptx = mx
                                    pty = my
                                } else if (distFromHome >= 460f) {
                                    val dx = m.homeX - mx
                                    val dy = m.homeY - my
                                    val step = m.species.speed * 0.68f * dt
                                    val candX = mx + (dx / distFromHome.coerceAtLeast(1f)) * step
                                    val candY = my + (dy / distFromHome.coerceAtLeast(1f)) * step
                                    if (!WorldLayout.isBlockedByWorld(candX, candY, state.nodes, updatedSave.structures)) {
                                        mx = candX
                                        my = candY
                                        faceVector(dx, dy)
                                        moving = true
                                    }
                                    ptx = m.homeX
                                    pty = m.homeY
                                } else {
                                    val distToPatrol = WorldLayout.distance(mx, my, ptx, pty)
                                    if (distToPatrol < 14f) {
                                        if (Random.nextFloat() < dt * 0.72f) {
                                            val nextX = (m.homeX + Random.nextFloat() * 340f - 170f).coerceIn(120f, WorldBounds.WIDTH - 120f)
                                            val nextY = (m.homeY + Random.nextFloat() * 300f - 150f).coerceIn(120f, WorldBounds.HEIGHT - 120f)
                                            if (!WorldLayout.isBlockedByWorld(nextX, nextY, state.nodes, updatedSave.structures)) {
                                                ptx = nextX
                                                pty = nextY
                                            }
                                        }
                                    } else {
                                        val dx = ptx - mx
                                        val dy = pty - my
                                        val step = m.species.speed * 0.48f * dt
                                        val candX = mx + (dx / distToPatrol) * step
                                        val candY = my + (dy / distToPatrol) * step
                                        if (!WorldLayout.isBlockedByWorld(candX, candY, state.nodes, updatedSave.structures)) {
                                            mx = candX
                                            my = candY
                                            faceVector(dx, dy)
                                            moving = true
                                        } else {
                                            ptx = m.homeX
                                            pty = m.homeY
                                        }
                                    }
                                }
                            } else if (
                                !state.inEstate &&
                                !state.inHouseInterior &&
                                !state.inMiningCave &&
                                state.activePanel == ActivePanel.NONE &&
                                playerInCombatZone &&
                                distToPlayer < m.species.aggroRange &&
                                distFromHome < 410f
                            ) {
                                // Aggro chase & melee/strike attack
                                val dx = px - mx
                                val dy = py - my
                                faceVector(dx, dy)
                                if (distToPlayer > atkRange) {
                                    val step = m.species.speed * dt
                                    val dirX = dx / distToPlayer.coerceAtLeast(1f)
                                    val dirY = dy / distToPlayer.coerceAtLeast(1f)
                                    val candX = (mx + dirX * step).coerceIn(80f, WorldBounds.WIDTH - 80f)
                                    val candY = (my + dirY * step).coerceIn(80f, WorldBounds.HEIGHT - 80f)
                                    if (!WorldLayout.isBlockedByLake(candX, candY)) {
                                        mx = candX
                                        my = candY
                                        moving = true
                                    } else if (!WorldLayout.isBlockedByLake(candX, my)) {
                                        mx = candX
                                        moving = true
                                    } else if (!WorldLayout.isBlockedByLake(mx, candY)) {
                                        my = candY
                                        moving = true
                                    }
                                    windup = 0f
                                } else {
                                    if (atkCd <= 0f) {
                                        windup += dt
                                        if (windup >= windupDuration) {
                                            windup = 0f
                                            atkCd = m.species.attackInterval
                                            lunge = 0.26f
                                            val vitDef = updatedSave.vitDefBonus
                                            val agiDodge = updatedSave.agiDodgeBonus
                                            val defMult = (1f - (nextBuff.defBonusPercent / 100f) - vitDef).coerceIn(0.40f, 1f)
                                            val variance = 0.92f + Random.nextFloat() * 0.16f
                                            val dodged = Random.nextFloat() < agiDodge
                                            val dmgTaken = if (dodged) {
                                                0
                                            } else {
                                                (m.species.attack * variance * defMult).toInt().coerceAtLeast(1)
                                            }
                                            curHp = (curHp - dmgTaken).coerceAtLeast(0)
                                            if (!dodged) hitFlash = 0.35f
                                            newPopups += createPopup(
                                                if (dodged) "HINDAR!" else "-$dmgTaken HP",
                                                px,
                                                py - 48f,
                                                if (dodged) 0xFF4FC3F7 else 0xFFFF5252
                                            )
                                        }
                                    }
                                }
                            } else if (distFromHome >= 360f) {
                                // Smooth leash return to home territory
                                windup = 0f
                                val dx = m.homeX - mx
                                val dy = m.homeY - my
                                faceVector(dx, dy)
                                val step = m.species.speed * 0.85f * dt
                                val candX = mx + (dx / distFromHome.coerceAtLeast(1f)) * step
                                val candY = my + (dy / distFromHome.coerceAtLeast(1f)) * step
                                if (!WorldLayout.isBlockedByLake(candX, candY)) {
                                    mx = candX
                                    my = candY
                                    moving = true
                                } else if (!WorldLayout.isBlockedByLake(candX, my)) {
                                    mx = candX
                                    moving = true
                                } else if (!WorldLayout.isBlockedByLake(mx, candY)) {
                                    my = candY
                                    moving = true
                                }
                                ptx = m.homeX
                                pty = m.homeY
                            } else {
                                // Gentle 4-directional patrol near home spawn (with lake avoidance)
                                windup = 0f
                                val distToPatrol = WorldLayout.distance(mx, my, ptx, pty)
                                if (distToPatrol < 12f) {
                                    if (Random.nextFloat() < dt * 0.48f) {
                                        val nextX = (m.homeX + Random.nextFloat() * 220f - 110f).coerceIn(110f, WorldBounds.WIDTH - 110f)
                                        val nextY = (m.homeY + Random.nextFloat() * 200f - 100f).coerceIn(110f, WorldBounds.HEIGHT - 110f)
                                        if (!WorldLayout.isBlockedByLake(nextX, nextY) && WorldLayout.isCombatZone(nextX, nextY)) {
                                            ptx = nextX
                                            pty = nextY
                                        }
                                    }
                                } else {
                                    val dx = ptx - mx
                                    val dy = pty - my
                                    val step = m.species.speed * 0.54f * dt
                                    val candX = mx + (dx / distToPatrol) * step
                                    val candY = my + (dy / distToPatrol) * step
                                    if (!WorldLayout.isBlockedByLake(candX, candY)) {
                                        mx = candX
                                        my = candY
                                        faceVector(dx, dy)
                                        moving = true
                                    } else {
                                        ptx = m.homeX
                                        pty = m.homeY
                                    }
                                }
                            }
                            m.copy(
                                x = mx,
                                y = my,
                                patrolTargetX = ptx,
                                patrolTargetY = pty,
                                facingRight = facingRight,
                                facingDir = facingDir,
                                isMoving = moving,
                                hitFlashTimer = nextFlash,
                                attackCooldown = atkCd,
                                windupTimer = windup,
                                attackLungeTimer = lunge
                            )
                        }
                    }

                    // Active Raid Boss AI: Patrol, 4-Directional Chase, & Elemental AoE Strike inside its own Arena
                    val activeRaid = currentActiveRaid()
                    var nextBossTelegraph = 0f
                    var nextBossX = state.bossX
                    var nextBossY = state.bossY
                    var nextBossFacing = state.bossFacing
                    var nextBossIsMoving = false
                    var nextBossAttackAnimTimer = max(0f, state.bossAttackAnimTimer - dt)
                    val bossAttackDuration = 0.72f

                    if (activeRaid != null) {
                        val arena = WorldBounds.raidArenaFor(activeRaid.bossId)
                        if (bossAiTrackedRaidId != activeRaid.id) {
                            bossAiTrackedRaidId = activeRaid.id
                            nextBossX = arena.arenaX
                            nextBossY = arena.arenaY
                            nextBossFacing = AnimalFacing.DOWN
                            nextBossAttackAnimTimer = 0f
                            bossPulseTimer = 0f
                            bossPatrolTargetX = arena.arenaX
                            bossPatrolTargetY = arena.arenaY
                            bossPatrolPause = 0.8f
                        }

                        if (!state.inEstate && !state.inHouseInterior && !state.inMiningCave && state.activePanel == ActivePanel.NONE) {
                            val bossSpeed = when (activeRaid.bossId) {
                                "golem_titan" -> 96f
                                "ignis_dragon" -> 118f
                                else -> 132f
                            }
                            val maxMoveRadius = (arena.arenaRadius - 75f).coerceAtLeast(160f)
                            val distToBoss = WorldLayout.distance(px, py, nextBossX, nextBossY)
                            val distPlayerToArena = WorldLayout.distance(px, py, arena.arenaX, arena.arenaY)

                            fun facingFromDelta(dx: Float, dy: Float, fallback: AnimalFacing): AnimalFacing =
                                if (abs(dx) < 1f && abs(dy) < 1f) fallback
                                else if (abs(dx) >= abs(dy)) {
                                    if (dx >= 0f) AnimalFacing.RIGHT else AnimalFacing.LEFT
                                } else {
                                    if (dy >= 0f) AnimalFacing.DOWN else AnimalFacing.UP
                                }

                            if (nextBossAttackAnimTimer > 0f) {
                                // Boss stays planted while performing its full directional fight animation
                                nextBossIsMoving = false
                            } else if (distPlayerToArena <= arena.arenaRadius + 190f) {
                                // Player is engaging in/near the arena -> Chase & Attack!
                                val dxP = px - nextBossX
                                val dyP = py - nextBossY
                                nextBossFacing = facingFromDelta(dxP, dyP, nextBossFacing)

                                if (distToBoss < 340f) {
                                    val pulseRate = if (distToBoss < 185f) 1.18f else 0.92f
                                    bossPulseTimer += dt * pulseRate
                                } else {
                                    bossPulseTimer = max(0f, bossPulseTimer - dt * 0.6f)
                                }

                                if (bossPulseTimer >= 2.8f && bossPulseTimer < 4.1f) {
                                    // Windup telegraph before heavy strike
                                    nextBossTelegraph = ((bossPulseTimer - 2.8f) / 1.3f).coerceIn(0f, 1f)
                                    nextBossIsMoving = false
                                } else if (bossPulseTimer >= 4.1f) {
                                    bossPulseTimer = 0f
                                    nextBossAttackAnimTimer = bossAttackDuration
                                    nextBossIsMoving = false
                                    if (distToBoss < 235f) {
                                        val bossDef = CombatCatalog.raidBossById[activeRaid.bossId]
                                        val vitDef = updatedSave.vitDefBonus
                                        val agiDodge = updatedSave.agiDodgeBonus
                                        val defMult = (1f - (nextBuff.defBonusPercent / 100f) - vitDef).coerceIn(0.40f, 1f)
                                        val dodged = Random.nextFloat() < agiDodge
                                        val bossDmg = if (dodged) {
                                            0
                                        } else {
                                            ((bossDef?.attackDamage ?: 65) * defMult).toInt().coerceAtLeast(1)
                                        }
                                        curHp = (curHp - bossDmg).coerceAtLeast(0)
                                        if (!dodged) hitFlash = 0.45f
                                        val strikeLabel = when (activeRaid.bossId) {
                                            "golem_titan" -> "HANTAMAN KRISTAL"
                                            "ignis_dragon" -> "SEMBURAN NAGA"
                                            else -> "TEBASAN ABYSSAL"
                                        }
                                        newPopups += createPopup(
                                            if (dodged) "HINDAR!" else "$strikeLabel -$bossDmg!",
                                            px,
                                            py - 54f,
                                            if (dodged) 0xFF4FC3F7 else 0xFFFF5252
                                        )
                                    }
                                } else if (distToBoss > 142f) {
                                    // Smoothly stride toward player within arena leash
                                    val step = bossSpeed * dt
                                    val invD = 1f / distToBoss.coerceAtLeast(1f)
                                    var candX = nextBossX + dxP * invD * step
                                    var candY = nextBossY + dyP * invD * step
                                    val offX = candX - arena.arenaX
                                    val offY = candY - arena.arenaY
                                    val offDist = kotlin.math.hypot(offX.toDouble(), offY.toDouble()).toFloat()
                                    if (offDist > maxMoveRadius) {
                                        val clampScale = maxMoveRadius / offDist
                                        candX = arena.arenaX + offX * clampScale
                                        candY = arena.arenaY + offY * clampScale
                                    }
                                    val movedDist = WorldLayout.distance(nextBossX, nextBossY, candX, candY)
                                    if (movedDist > 0.25f) {
                                        nextBossX = candX
                                        nextBossY = candY
                                        nextBossIsMoving = true
                                    }
                                }
                            } else {
                                // Calm Patrol inside its own Arena when no player is engaging
                                bossPulseTimer = 0f
                                if (bossPatrolPause > 0f) {
                                    bossPatrolPause -= dt
                                    nextBossIsMoving = false
                                } else {
                                    val pdx = bossPatrolTargetX - nextBossX
                                    val pdy = bossPatrolTargetY - nextBossY
                                    val pdist = kotlin.math.hypot(pdx.toDouble(), pdy.toDouble()).toFloat()
                                    if (pdist < 24f) {
                                        val ang = Random.nextFloat() * (kotlin.math.PI.toFloat() * 2f)
                                        val rad = Random.nextFloat() * (arena.arenaRadius * 0.56f)
                                        bossPatrolTargetX = arena.arenaX + kotlin.math.cos(ang) * rad
                                        bossPatrolTargetY = arena.arenaY + kotlin.math.sin(ang) * rad
                                        bossPatrolPause = 1.0f + Random.nextFloat() * 1.4f
                                        nextBossIsMoving = false
                                    } else {
                                        val step = (bossSpeed * 0.62f * dt).coerceAtMost(pdist)
                                        nextBossX += (pdx / pdist) * step
                                        nextBossY += (pdy / pdist) * step
                                        nextBossFacing = facingFromDelta(pdx, pdy, nextBossFacing)
                                        nextBossIsMoving = true
                                    }
                                }
                            }
                        }
                    } else {
                        bossPulseTimer = 0f
                        bossAiTrackedRaidId = null
                    }

                    // Safe rescue respawn at House if defeated
                    if (curHp <= 0) {
                        px = WorldBounds.HOUSE_X
                        py = WorldBounds.HOUSE_Y + 135f
                        curHp = maxHp
                        hitFlash = 0f
                        newPopups += createPopup("Pulih di Rumah!", px, py - 45f, 0xFF3CCB7F)
                        wasDefeatedThisTick = true
                    }

                    // Lively livestock wandering inside their assigned placed Kandang Peternakan in Wilayahku
                    // Special AI for Merpati (pigeon): roams freely across entire Wilayahku, flies & lands to forage,
                    // flees directly into its coop when player approaches, hides 3s, then flies back out!
                    val estWNow = EstateBounds.widthForHouseLevel(updatedSave.houseLevel.toInt())
                    val estHNow = EstateBounds.heightForHouseLevel(updatedSave.houseLevel.toInt())
                    val penById = updatedSave.pasturePens.associateBy { it.penId }
                    val fallbackPen = updatedSave.pasturePens.firstOrNull()
                    val updatedAnimals = state.animalPositions.map { pos ->
                        val animState = updatedSave.animals.firstOrNull { it.animalId == pos.animalId }
                        val pen = penById[animState?.penId] ?: fallbackPen
                        if (pen == null) {
                            pos
                        } else if (pos.animalType == "pigeon") {
                            val coopDoorX = pen.x
                            val coopDoorY = pen.y - 42f
                            when (pos.pigeonState) {
                                3 -> {
                                    // Inside coop waiting 3 seconds before flying back out
                                    val rem = pos.pigeonTimer - dt
                                    if (rem <= 0f) {
                                        val rx = 180f + Random.nextFloat() * (estWNow - 360f)
                                        val ry = 220f + Random.nextFloat() * (estHNow - 440f)
                                        pos.copy(
                                            x = coopDoorX,
                                            y = coopDoorY,
                                            targetX = rx,
                                            targetY = ry,
                                            facingRight = rx >= coopDoorX,
                                            facingDir = if (rx >= coopDoorX) AnimalFacing.RIGHT else AnimalFacing.LEFT,
                                            isMoving = true,
                                            pigeonState = 1,
                                            pigeonTimer = 0f,
                                            altitude = 24f
                                        )
                                    } else {
                                        pos.copy(x = coopDoorX, y = coopDoorY, pigeonTimer = rem, altitude = 0f, isMoving = false)
                                    }
                                }
                                2 -> {
                                    // Fleeing straight into the pigeon coop!
                                    val distCoop = WorldLayout.distance(pos.x, pos.y, coopDoorX, coopDoorY)
                                    if (distCoop < 18f) {
                                        pos.copy(
                                            x = coopDoorX,
                                            y = coopDoorY,
                                            targetX = coopDoorX,
                                            targetY = coopDoorY,
                                            isMoving = false,
                                            pigeonState = 3,
                                            pigeonTimer = 3.0f,
                                            altitude = 0f
                                        )
                                    } else {
                                        val step = 195f * dt
                                        val dx = coopDoorX - pos.x
                                        val dy = coopDoorY - pos.y
                                        val alt = (pos.altitude + (38f - pos.altitude) * (dt * 6f)).coerceIn(8f, 48f)
                                        pos.copy(
                                            x = pos.x + (dx / distCoop) * step,
                                            y = pos.y + (dy / distCoop) * step,
                                            targetX = coopDoorX,
                                            targetY = coopDoorY,
                                            facingRight = dx >= 0f,
                                            facingDir = if (dx >= 0f) AnimalFacing.RIGHT else AnimalFacing.LEFT,
                                            isMoving = true,
                                            pigeonState = 2,
                                            altitude = alt
                                        )
                                    }
                                }
                                else -> {
                                    // Ground foraging (0) or free flight (1) across Wilayahku
                                    val playerNear = state.inEstate && WorldLayout.distance(pos.x, pos.y, px, py) < 135f
                                    if (playerNear) {
                                        val dx = coopDoorX - pos.x
                                        pos.copy(
                                            targetX = coopDoorX,
                                            targetY = coopDoorY,
                                            facingRight = dx >= 0f,
                                            facingDir = if (dx >= 0f) AnimalFacing.RIGHT else AnimalFacing.LEFT,
                                            isMoving = true,
                                            pigeonState = 2,
                                            altitude = max(pos.altitude, 16f)
                                        )
                                    } else if (pos.pigeonState == 1) {
                                        // Flying to a new forage spot in Wilayahku
                                        val dist = WorldLayout.distance(pos.x, pos.y, pos.targetX, pos.targetY)
                                        if (dist < 18f) {
                                            pos.copy(isMoving = false, pigeonState = 0, altitude = 0f, pigeonTimer = 2.5f + Random.nextFloat() * 3.5f)
                                        } else {
                                            val step = 132f * dt
                                            val dx = pos.targetX - pos.x
                                            val dy = pos.targetY - pos.y
                                            val targetAlt = if (dist < 90f) (dist / 90f) * 44f else 44f
                                            val alt = pos.altitude + (targetAlt - pos.altitude) * (dt * 5f)
                                            pos.copy(
                                                x = pos.x + (dx / dist) * step,
                                                y = pos.y + (dy / dist) * step,
                                                facingRight = dx >= 0f,
                                                facingDir = if (dx >= 0f) AnimalFacing.RIGHT else AnimalFacing.LEFT,
                                                isMoving = true,
                                                altitude = alt.coerceIn(0f, 52f)
                                            )
                                        }
                                    } else {
                                        // On ground foraging / pecking
                                        val dist = WorldLayout.distance(pos.x, pos.y, pos.targetX, pos.targetY)
                                        if (dist < 10f) {
                                            val nextTimer = pos.pigeonTimer - dt
                                            if (nextTimer <= 0f) {
                                                if (Random.nextFloat() < 0.55f) {
                                                    // Take off and fly somewhere else in Wilayahku!
                                                    val rx = 180f + Random.nextFloat() * (estWNow - 360f)
                                                    val ry = 220f + Random.nextFloat() * (estHNow - 440f)
                                                    pos.copy(
                                                        targetX = rx,
                                                        targetY = ry,
                                                        facingRight = rx >= pos.x,
                                                        facingDir = if (rx >= pos.x) AnimalFacing.RIGHT else AnimalFacing.LEFT,
                                                        isMoving = true,
                                                        pigeonState = 1,
                                                        altitude = 10f
                                                    )
                                                } else {
                                                    // Short walk on ground to peck nearby
                                                    val rx = (pos.x + Random.nextFloat() * 160f - 80f).coerceIn(160f, estWNow - 160f)
                                                    val ry = (pos.y + Random.nextFloat() * 120f - 60f).coerceIn(200f, estHNow - 200f)
                                                    val dx = rx - pos.x
                                                    val dy = ry - pos.y
                                                    val dir = when {
                                                        kotlin.math.abs(dx) >= kotlin.math.abs(dy) -> if (dx >= 0f) AnimalFacing.RIGHT else AnimalFacing.LEFT
                                                        dy >= 0f -> AnimalFacing.DOWN
                                                        else -> AnimalFacing.UP
                                                    }
                                                    pos.copy(targetX = rx, targetY = ry, facingRight = dx >= 0f, facingDir = dir, isMoving = true, pigeonTimer = 2.0f + Random.nextFloat() * 2.5f)
                                                }
                                            } else {
                                                pos.copy(isMoving = false, pigeonTimer = nextTimer, altitude = 0f)
                                            }
                                        } else {
                                            val step = 42f * dt
                                            val dx = pos.targetX - pos.x
                                            val dy = pos.targetY - pos.y
                                            val dir = when {
                                                kotlin.math.abs(dx) >= kotlin.math.abs(dy) -> if (dx >= 0f) AnimalFacing.RIGHT else AnimalFacing.LEFT
                                                dy >= 0f -> AnimalFacing.DOWN
                                                else -> AnimalFacing.UP
                                            }
                                            pos.copy(x = pos.x + (dx / dist) * step, y = pos.y + (dy / dist) * step, facingRight = dx >= 0f, facingDir = dir, isMoving = true, altitude = 0f)
                                        }
                                    }
                                }
                            }
                        } else {
                            val hw = EstateBounds.penHalfW(pen.penType) - 36f
                            val hh = EstateBounds.penHalfH(pen.penType) - 32f
                            val dist = WorldLayout.distance(pos.x, pos.y, pos.targetX, pos.targetY)
                            if (dist < 10f) {
                                if (Random.nextFloat() < dt * 0.95f) {
                                    // Pick a free spot inside the pen (avoiding the coop building at upper-left)
                                    var tx = pen.x + (Random.nextFloat() * (hw * 2f) - hw)
                                    var ty = pen.y + (Random.nextFloat() * (hh * 2f) - hh)
                                    if (tx < pen.x - 18f && ty < pen.y + 14f) {
                                        tx = pen.x + (Random.nextFloat() * hw)
                                    }
                                    val dx = tx - pos.x
                                    val dy = ty - pos.y
                                    val dir = when {
                                        kotlin.math.abs(dx) >= kotlin.math.abs(dy) -> if (dx >= 0f) AnimalFacing.RIGHT else AnimalFacing.LEFT
                                        dy >= 0f -> AnimalFacing.DOWN
                                        else -> AnimalFacing.UP
                                    }
                                    pos.copy(targetX = tx, targetY = ty, facingRight = dx >= 0f, facingDir = dir, isMoving = true)
                                } else {
                                    pos.copy(isMoving = false)
                                }
                            } else {
                                val step = when (pos.animalType) {
                                    "rabbit" -> 58f * dt
                                    "cow" -> 34f * dt
                                    "sheep", "sheep_black" -> 42f * dt
                                    else -> 44f * dt
                                }
                                val moveDist = min(step, dist)
                                val dx = pos.targetX - pos.x
                                val dy = pos.targetY - pos.y
                                val nx = pos.x + (dx / dist) * moveDist
                                val ny = pos.y + (dy / dist) * moveDist
                                // Smooth direction hysteresis so diagonal walks don't flicker
                                val dir = when {
                                    kotlin.math.abs(dx) > kotlin.math.abs(dy) * 1.15f -> if (dx >= 0f) AnimalFacing.RIGHT else AnimalFacing.LEFT
                                    kotlin.math.abs(dy) > kotlin.math.abs(dx) * 1.15f -> if (dy >= 0f) AnimalFacing.DOWN else AnimalFacing.UP
                                    else -> pos.facingDir
                                }
                                pos.copy(x = nx, y = ny, facingRight = dx >= 0f, facingDir = dir, isMoving = true)
                            }
                        }
                    }

                    // Interrupt auto-chop/mine or fishing immediately if attacked by a monster/boss or player moves!
                    val tookDamageThisTick = hitFlash > state.playerHitFlash + 0.05f
                    if (tookDamageThisTick) {
                        if (autoGatherNodeId != null) {
                            autoGatherNodeId = null
                            showBanner("Menebang/menambang dibatalkan karena diserang monster!")
                        }
                    }
                    if (isMoving || state.activePanel != ActivePanel.NONE) {
                        autoGatherNodeId = null
                    }
                    val activeGatherId = autoGatherNodeId
                    if (activeGatherId != null) {
                        val activeNodePool = if (state.inMiningCave) updatedCaveNodes else updatedNodes
                        val targetNode = activeNodePool.firstOrNull { it.id == activeGatherId && !it.isDepleted }
                        if (targetNode == null || WorldLayout.distance(px, py, targetNode.x, targetNode.y) > 130f) {
                            autoGatherNodeId = null
                        } else {
                            autoGatherCooldown -= dt
                            if (autoGatherCooldown <= 0f) {
                                autoGatherCooldown = 0.56f
                                triggerAutoGatherId = activeGatherId
                            }
                        }
                    }

                    // Fishing minigame: 5s-14s wait phase based on fish tier/price, then hold-in-green-zone reel phase!
                    val nextFishing = if (workingFishing.active && !tookDamageThisTick) {
                        if (workingFishing.waitRemainingSec > 0f) {
                            val nextWait = max(0f, workingFishing.waitRemainingSec - dt)
                            if (nextWait <= 0f) {
                                emitSfx(SfxType.WATER, volume = 0.85f)
                                newPopups += createPopup("IKAN MENYAMBAR! TAHAN!", workingFishing.castX, workingFishing.castY - 40f, 0xFF3BB8D8)
                            }
                            workingFishing.copy(waitRemainingSec = nextWait, isReeling = false)
                        } else {
                            val reeling = fishingReelHeld
                            // Smooth tension physics: holding TARIK pulls cursor right, releasing lets it drift left
                            var vel = workingFishing.cursorVel + (if (reeling) 1.68f else -1.32f) * dt
                            vel *= (1f - 2.65f * dt).coerceIn(0.65f, 1f)
                            vel = vel.coerceIn(-0.92f, 0.92f)
                            var c = workingFishing.cursorPos + vel * dt
                            if (c <= 0.02f) {
                                c = 0.02f
                                if (vel < 0f) vel = -vel * 0.22f
                            } else if (c >= 0.98f) {
                                c = 0.98f
                                if (vel > 0f) vel = -vel * 0.22f
                            }

                            // Green safe zone glides smoothly like a struggling fish (rarer fish = livelier!)
                            var zTimer = workingFishing.zoneChangeTimer - dt
                            var zDir = workingFishing.zoneDir
                            if (zTimer <= 0f) {
                                zDir = if (Random.nextFloat() < 0.62f) -zDir else zDir
                                zTimer = when (workingFishing.targetFishId) {
                                    "aether_carp" -> 0.75f + Random.nextFloat() * 0.75f
                                    "spark_eel" -> 0.95f + Random.nextFloat() * 0.85f
                                    "golden_koi" -> 1.15f + Random.nextFloat() * 0.95f
                                    else -> 1.45f + Random.nextFloat() * 1.15f
                                }
                            }
                            var zStart = workingFishing.zoneStart + zDir * workingFishing.zoneSpeed * dt
                            val maxZStart = (0.94f - workingFishing.zoneWidth).coerceAtLeast(0.06f)
                            if (zStart <= 0.06f) {
                                zStart = 0.06f
                                zDir = 1f
                            } else if (zStart >= maxZStart) {
                                zStart = maxZStart
                                zDir = -1f
                            }

                            val nextGrace = max(0f, workingFishing.graceSec - dt)
                            val inGreen = c in zStart..(zStart + workingFishing.zoneWidth)
                            val nextHold = if (inGreen) {
                                (workingFishing.holdProgressSec + dt).coerceAtMost(workingFishing.requiredHoldSec)
                            } else if (nextGrace <= 0f) {
                                max(0f, workingFishing.holdProgressSec - dt * 0.30f)
                            } else {
                                workingFishing.holdProgressSec
                            }
                            val nextEscape = if (inGreen) {
                                max(0f, workingFishing.escapeSec - dt * 0.45f)
                            } else if (nextGrace <= 0f) {
                                workingFishing.escapeSec + dt
                            } else {
                                workingFishing.escapeSec
                            }

                            if (nextHold >= workingFishing.requiredHoldSec) {
                                fishingAutoResolve = true
                            } else if (nextEscape >= workingFishing.maxEscapeSec) {
                                fishingAutoResolve = false
                            }

                            workingFishing.copy(
                                cursorPos = c,
                                cursorVel = vel,
                                zoneStart = zStart,
                                zoneDir = zDir,
                                zoneChangeTimer = zTimer,
                                holdProgressSec = nextHold,
                                escapeSec = nextEscape,
                                graceSec = nextGrace,
                                isReeling = reeling
                            )
                        }
                    } else if (workingFishing.active && tookDamageThisTick) {
                        fishingReelHeld = false
                        showBanner("Memancing dibatalkan karena diserang monster!")
                        FishingMinigameState()
                    } else workingFishing

                    // Popups aging
                    val updatedPopups = if (state.popups.isEmpty() && newPopups.isEmpty()) state.popups else state.popups.mapNotNull { pop ->
                        val nextAge = pop.ageSeconds + dt
                        if (nextAge >= pop.lifetime) null else pop.copy(ageSeconds = nextAge)
                    } + newPopups

                    // Action particles physics & aging
                    val updatedParticles = if (state.particles.isEmpty()) state.particles else state.particles.mapNotNull { pt ->
                        val nextAge = pt.age + dt
                        if (nextAge >= pt.lifetime) null else pt.copy(
                            x = pt.x + pt.vx * dt,
                            y = pt.y + pt.vy * dt,
                            vy = pt.vy + pt.gravity * dt,
                            age = nextAge
                        )
                    }

                    // Day-Night Cycle (300s full cycle) & Light Rain Weather (auto-waters crops!)
                    val nextDayPhase = (state.dayTimePhase + dt / 660f) % 1f
                    var nextIsRaining = state.isRaining
                    var nextWeatherTimer = state.weatherTimerSec - dt
                    if (nextWeatherTimer <= 0f) {
                        nextIsRaining = !state.isRaining
                        nextWeatherTimer = if (nextIsRaining) 45f else 185f
                    }
                    if (nextIsRaining && updatedSave.farmPlots.any { it.stage in 1..2 && !it.watered }) {
                        val wateredPlots = updatedSave.farmPlots.map { p ->
                            if (p.stage in 1..2 && !p.watered) p.copy(watered = true) else p
                        }
                        updatedSave = updatedSave.copy(farmPlots = wateredPlots)
                        rainWateredBanner = true
                    }

                    // Expire old emote bubbles
                    val updatedEmotes = if (state.emoteBubbles.isEmpty()) {
                        state.emoteBubbles
                    } else {
                        state.emoteBubbles.filterValues { it.expiresAtMs > nowMs }
                    }

                    // Auto-clear waypoint when player arrives nearby
                    val nextWaypoint = state.waypoint?.let { wp ->
                        if (WorldLayout.distance(px, py, wp.worldX, wp.worldY) < 120f) null else wp
                    }

                    // Throttled live Party position sync
                    val myParty = currentParty()
                    if (myParty != null && nowMs - lastPartySyncMs >= 3200L &&
                        WorldLayout.distance(px, py, lastSyncedX, lastSyncedY) > 40f
                    ) {
                        lastPartySyncMs = nowMs
                        lastSyncedX = px
                        lastSyncedY = py
                        syncMyPartyLocationAsync(myParty.id, updatedSave, px, py, if (state.inMiningCave) "Gua Tambang" else WorldLayout.zoneNameFor(px, py))
                    }

                    // Companion VPS real-time multiplayer room & position sync (~12 Hz throttled)
                    val mpRoom = when {
                        state.inHouseInterior -> "house:$currentUserId"
                        state.inEstate -> "estate:$currentUserId"
                        state.inMiningCave -> "mining_cave"
                        else -> "valley"
                    }
                    val mpFacing = when {
                        kotlin.math.abs(fx) > kotlin.math.abs(fy) -> if (fx >= 0f) "right" else "left"
                        fy < 0f -> "up"
                        else -> "down"
                    }
                    val mpAction = when {
                        state.skill2.active && state.skill2.elapsed < state.skill2.castDuration ->
                            "s2:${state.skill2.targetX.toInt()},${state.skill2.targetY.toInt()}"
                        state.fishing.active -> "fish"
                        state.swingTimer > 0f -> when (state.heroAction) {
                            HeroActionKind.MINE -> "mine"
                            HeroActionKind.CHOP -> "chop"
                            HeroActionKind.FARM_HOE -> "hoe"
                            HeroActionKind.FARM_WATER -> "water"
                            HeroActionKind.FARM_HARVEST -> "harvest"
                            HeroActionKind.FISH_CATCH -> "fish_catch"
                            HeroActionKind.SKILL -> "skill"
                            HeroActionKind.SKILL2 -> "s2:${state.skill2.targetX.toInt()},${state.skill2.targetY.toInt()}"
                            else -> "sword"
                        }
                        isMoving -> "walk"
                        else -> "idle"
                    }
                    multiplayerClient.joinRoom(mpRoom)
                    multiplayerClient.sendMoveIfNeeded(
                        x = px,
                        y = py,
                        facing = mpFacing,
                        action = mpAction,
                        heroClass = when {
                            updatedSave.appearance.isMage -> "MAGE"
                            updatedSave.appearance.isFemaleSword -> "FEMALE_SWORD"
                            else -> "WARRIOR"
                        },
                        weaponId = state.equippedWeaponId.orEmpty(),
                        level = updatedSave.level.toInt(),
                        nowMs = nowMs,
                        title = updatedSave.activeDisplayTitle,
                        tier = updatedSave.appearance.equippedTier,
                        hp = curHp,
                        maxHp = maxHp
                    )

                    val target = when {
                        state.inHouseInterior -> findNearestTargetInHouseInterior(
                            px, py, fx, fy, state.heldItemId, state.heldFurnitureRotation, updatedSave, state.houseFurniture
                        )
                        state.inMiningCave -> findNearestTargetInMiningCave(px, py, updatedCaveNodes)
                        state.inEstate -> findNearestTargetInEstate(
                            px, py, fx, fy, state.heldItemId, updatedSave, updatedAnimals
                        )
                        else -> findNearestTarget(px, py, updatedNodes, updatedMonsters, updatedSave, activeRaid, nextBossX, nextBossY)
                    }

                    val zoneLabel = when {
                        state.inHouseInterior -> "Dalam Rumah (Lv.${updatedSave.houseLevel})"
                        state.inMiningCave -> "Gua Tambang"
                        state.inEstate -> "Wilayahku (Rumah Lv.${updatedSave.houseLevel})"
                        else -> WorldLayout.zoneNameFor(px, py)
                    }

                    val nextHouseNpc = if (state.inHouseInterior) {
                        tickHouseNpc(state.houseNpc, dt, state.houseFurniture)
                    } else {
                        state.houseNpc
                    }

                    // Decay active Luna dialog & trigger farewell when player approaches the exit door!
                    var nextHouseDialog = state.houseNpcDialog?.let { dlg ->
                        val rem = dlg.remainingSec - dt
                        if (rem <= 0f) null else dlg.copy(remainingSec = rem)
                    }
                    if (state.inHouseInterior) {
                        if (py > 395f) {
                            houseFarewellShownThisVisit = false
                        } else if (
                            target is NearbyTarget.HouseExitDoor &&
                            !houseFarewellShownThisVisit &&
                            nowMs - lastHouseFarewellMs >= 14_000L
                        ) {
                            houseFarewellShownThisVisit = true
                            lastHouseFarewellMs = nowMs
                            nextHouseDialog = buildFarewellHouseDialog(updatedSave.displayName, durationSec = 6.2f)
                        }
                    }

                    var nextSkill2 = state.skill2
                    var skill2ImpactNow = false
                    if (nextSkill2.active) {
                        val nextElapsed = nextSkill2.elapsed + dt
                        var tx = nextSkill2.targetX
                        var ty = nextSkill2.targetY
                        if (!nextSkill2.impacted) {
                            if (nextSkill2.targetRaidId != null) {
                                tx = nextBossX
                                ty = nextBossY
                            } else if (nextSkill2.targetMonsterId != null) {
                                val tm = updatedMonsters.firstOrNull { it.id == nextSkill2.targetMonsterId && it.isAlive }
                                if (tm != null) {
                                    tx = tm.x
                                    ty = tm.y
                                }
                            }
                        }
                        if (nextElapsed >= nextSkill2.castDuration && !nextSkill2.impacted) {
                            skill2ImpactNow = true
                            nextSkill2 = nextSkill2.copy(
                                elapsed = nextElapsed,
                                impacted = true,
                                targetX = tx,
                                targetY = ty
                            )
                        } else if (nextElapsed >= nextSkill2.totalDuration) {
                            nextSkill2 = ActiveSkill2State()
                        } else {
                            nextSkill2 = nextSkill2.copy(
                                elapsed = nextElapsed,
                                targetX = tx,
                                targetY = ty
                            )
                        }
                    }

                    val updatedProjectiles = if (state.mageProjectiles.isEmpty()) {
                        state.mageProjectiles
                    } else {
                        state.mageProjectiles.mapNotNull { proj ->
                            val nextE = proj.elapsed + dt
                            if (nextE >= proj.totalDuration) null else proj.copy(elapsed = nextE)
                        }
                    }

                    state.copy(
                        save = updatedSave,
                        houseNpc = nextHouseNpc,
                        houseNpcDialog = nextHouseDialog,
                        playerX = px,
                        playerY = py,
                        facingX = fx,
                        facingY = fy,
                        walkPhase = walkPhase,
                        moving = isMoving,
                        swingTimer = max(0f, state.swingTimer - dt),
                        mageProjectiles = updatedProjectiles,
                        skillFlashTimer = max(0f, state.skillFlashTimer - dt),
                        skillCooldown = max(0f, state.skillCooldown - dt),
                        skill2 = nextSkill2,
                        skill2Cooldown = max(0f, state.skill2Cooldown - dt),
                        playerHp = curHp,
                        maxPlayerHp = maxHp,
                        playerMp = curMp,
                        maxPlayerMp = maxMp,
                        playerHitFlash = hitFlash,
                        bossTelegraphProgress = nextBossTelegraph,
                        bossHitFlash = max(0f, state.bossHitFlash - dt),
                        bossX = nextBossX,
                        bossY = nextBossY,
                        bossFacing = nextBossFacing,
                        bossIsMoving = nextBossIsMoving,
                        bossAttackAnimTimer = nextBossAttackAnimTimer,
                        bossAttackAnimDuration = bossAttackDuration,
                        worldTime = state.worldTime + dt,
                        activePanel = if (!christmasActiveNow && state.activePanel == ActivePanel.SANTA_EXCHANGE) ActivePanel.NONE else state.activePanel,
                        nodes = updatedNodes,
                        caveNodes = updatedCaveNodes,
                        monsters = updatedMonsters,
                        animalPositions = updatedAnimals,
                        popups = updatedPopups,
                        nearbyTarget = target,
                        currentZone = zoneLabel,
                        inCombatZone = !state.inEstate && !state.inHouseInterior && !state.inMiningCave && WorldLayout.isCombatZone(px, py),
                        waypoint = nextWaypoint,
                        activeBuff = nextBuff,
                        activeCooking = nextCooking,
                        activeWorkshopJobs = nextWorkshopJobs,
                        fishing = nextFishing,
                        particles = updatedParticles,
                        screenShakeTimer = max(0f, state.screenShakeTimer - dt),
                        teleportFxTimer = if (wasDefeatedThisTick && resolveTeleportTier(updatedSave) > 0) 1.35f
                        else if (state.activePanel == ActivePanel.NONE) max(0f, state.teleportFxTimer - dt)
                        else state.teleportFxTimer,
                        teleportFxX = if (wasDefeatedThisTick) px else state.teleportFxX,
                        teleportFxY = if (wasDefeatedThisTick) py else state.teleportFxY,
                        teleportFxTier = if (wasDefeatedThisTick) resolveTeleportTier(updatedSave) else state.teleportFxTier,
                        dayTimePhase = nextDayPhase,
                        isRaining = nextIsRaining,
                        weatherTimerSec = nextWeatherTimer,
                        emoteBubbles = updatedEmotes
                    )
                }
                if (rainWateredBanner) {
                    showBanner("Hujan ringan turun! Tanaman ladangmu otomatis tersiram.")
                    scheduleCloudSave()
                }
                val s2 = _uiState.value.skill2
                if (s2.active && s2.impacted && s2.elapsed - dt < s2.castDuration) {
                    triggerSkill2Impact(s2)
                }
                if (wasDefeatedThisTick) {
                    showBanner("Kamu pingsan saat bertarung dan diselamatkan kembali ke Rumah dengan HP penuh!")
                }
                if (finishedCookingBanner != null) {
                    showBanner(finishedCookingBanner!!)
                    scheduleCloudSave()
                }
                if (triggerAutoGatherId != null) {
                    hitResourceNode(triggerAutoGatherId!!)
                }
                if (fishingAutoResolve != null) {
                    resolveFishingCatch(success = fishingAutoResolve!!)
                }
            }
        }
    }

    // --- PRIMARY CONTEXT ACTION BUTTON (A) & COMBAT ---

    fun performPrimaryAction() {
        val state = _uiState.value
        if (state.loading || state.activePanel != ActivePanel.NONE) return

        // If fishing minigame is running, holding TARIK controls the reel (no instant fail on tap)
        if (state.fishing.active) {
            return
        }

        val target = state.nearbyTarget
        if (target == null) {
            val isMage = state.save.appearance.isMage
            emitSfx(if (isMage) SfxType.MAGE_ATTACK else SfxType.SWORD, volume = 0.72f)
            if (isMage && !state.inEstate && !state.inHouseInterior && !state.inMiningCave) {
                val len = hypot(state.facingX, state.facingY).coerceAtLeast(0.01f)
                val dirX = state.facingX / len
                val dirY = state.facingY / len
                val proj = MageProjectile(
                    id = System.nanoTime(),
                    startX = state.playerX + dirX * 24f,
                    startY = state.playerY - 22f + dirY * 10f,
                    targetX = state.playerX + dirX * 245f,
                    targetY = state.playerY - 18f + dirY * 245f,
                    flightDuration = 0.28f,
                    impactDuration = 0.16f,
                    tier = state.save.appearance.equippedTier,
                    isSkill1 = false
                )
                _uiState.update {
                    it.copy(
                        swingTimer = 0.36f,
                        heroAction = HeroActionKind.SWORD,
                        mageProjectiles = (it.mageProjectiles + proj).takeLast(16)
                    )
                }
            } else {
                _uiState.update { it.copy(swingTimer = 0.28f, heroAction = HeroActionKind.SWORD) }
                showBanner("Dekati monster, pohon, tambang, lahan, ternak, dermaga, atau warga!")
            }
            return
        }

        when (target) {
            is NearbyTarget.Monster -> attackMonster(target.monster.id, isSkill = false)
            is NearbyTarget.RaidBoss -> attackRaidBoss(target.raidId, isSkill = false)
            is NearbyTarget.RaidAltar -> openPanel(ActivePanel.RAID)
            is NearbyTarget.TreeNode -> {
                autoGatherNodeId = target.node.id
                autoGatherCooldown = 0.56f
                hitResourceNode(target.node.id)
            }
            is NearbyTarget.MineNode -> {
                autoGatherNodeId = target.node.id
                autoGatherCooldown = 0.56f
                hitResourceNode(target.node.id)
            }
            is NearbyTarget.FarmPlot -> interactFarmPlot(target.plotIndex)
            is NearbyTarget.Animal -> interactAnimal(target.animalId)
            is NearbyTarget.PasturePen -> if (target.readyCount > 0) collectPen(target.penId) else pickupPasturePen(target.penId)
            is NearbyTarget.FishingPier -> startFishingMinigame(target.worldX, target.worldY)
            is NearbyTarget.HousePortal -> openPanel(ActivePanel.BUILD)
            is NearbyTarget.MiningCaveEntrance -> enterMiningCave(target.worldX, target.worldY)
            is NearbyTarget.MiningCaveExit -> exitMiningCave()
            is NearbyTarget.EstateGate -> if (target.unlocked) enterEstate() else openPanel(ActivePanel.ESTATE_GATE)
            is NearbyTarget.EstateExitGate -> exitEstate()
            is NearbyTarget.EstateHouse -> openPanel(ActivePanel.HOUSE_ACTION)
            is NearbyTarget.HouseExitDoor -> exitHouseInterior()
            is NearbyTarget.PlaceHouseFurniture -> placeHeldFurniture(target.itemId, target.worldX, target.worldY, target.rotation, target.canPlace)
            is NearbyTarget.PlacedHouseFurniture -> pickupHouseFurniture(target.furnitureId)
            is NearbyTarget.EstateSteward -> openPanel(ActivePanel.ESTATE_SHOP)
            is NearbyTarget.PlaceEstateItem -> placeHeldEstateItem(target.itemId, target.worldX, target.worldY, target.canPlace)
            is NearbyTarget.EstateStructure -> when (target.structureId) {
                "wood_workshop" -> openPanel(ActivePanel.WOOD_WORKSHOP)
                "stone_workshop" -> openPanel(ActivePanel.STONE_WORKSHOP)
                else -> pickupEstateStructure(target.structureId)
            }
            is NearbyTarget.Villager -> _uiState.update {
                it.copy(activePanel = ActivePanel.NPC_DIALOG, activeNpc = target.npc)
            }
            is NearbyTarget.SantaClaus -> if (ChristmasEvent.isActive()) {
                openPanel(ActivePanel.SANTA_EXCHANGE)
            }
            is NearbyTarget.TradeBoard -> openPanel(ActivePanel.TRADE)
            is NearbyTarget.WeaponStall -> openPanel(ActivePanel.SHOP_WEAPONS)
            is NearbyTarget.SeedStall -> openPanel(ActivePanel.SHOP_SEEDS)
            is NearbyTarget.MagicStall -> openPanel(ActivePanel.SHOP_MAGIC)
            is NearbyTarget.WoodWorkshop -> openPanel(ActivePanel.WOOD_WORKSHOP)
            is NearbyTarget.StoneWorkshop -> openPanel(ActivePanel.STONE_WORKSHOP)
            is NearbyTarget.QuestBoard -> openPanel(ActivePanel.QUESTS)
            is NearbyTarget.RankMonument -> openPanel(ActivePanel.LEADERBOARD)
        }
    }

    fun performSpecialSkill() {
        val state = _uiState.value
        if (state.loading || state.activePanel != ActivePanel.NONE) return
        if (state.inEstate) {
            showBanner("Wilayahku adalah zona damai — hewan ternak tidak bisa diserang!")
            return
        }
        if (state.skillCooldown > 0f) {
            showBanner("Jurus Aether sedang mengisi ulang (${state.skillCooldown.toInt() + 1} dtk)!")
            return
        }
        val mpCost = 18
        if (state.playerMp < mpCost) {
            showBanner("MP tidak cukup (butuh $mpCost MP) untuk Jurus Tebasan Aether!")
            return
        }

        val px = state.playerX
        val py = state.playerY
        val isMage = state.save.appearance.isMage
        val monsterSkillRange = if (isMage) 350f else 210f
        val bossSkillRange = if (isMage) 420f else 275f
        val hitMonsters = state.monsters
            .filter { it.isAlive && WorldLayout.distance(px, py, it.x, it.y) <= monsterSkillRange }
            .sortedBy { WorldLayout.distance(px, py, it.x, it.y) }
        val activeRaid = currentActiveRaid()
        val nearRaid = activeRaid != null && WorldLayout.distance(px, py, state.bossX, state.bossY) <= bossSkillRange

        var newFx = state.facingX
        var newFy = state.facingY
        val skillProjectiles = mutableListOf<MageProjectile>()
        if (isMage) {
            val tier = state.save.appearance.equippedTier
            val primaryTargetPos: Pair<Float, Float>? = when {
                nearRaid && (hitMonsters.isEmpty() || WorldLayout.distance(px, py, state.bossX, state.bossY) <= WorldLayout.distance(px, py, hitMonsters.first().x, hitMonsters.first().y)) ->
                    state.bossX to (state.bossY - 36f)
                hitMonsters.isNotEmpty() ->
                    hitMonsters.first().x to (hitMonsters.first().y - 18f)
                else -> null
            }
            if (primaryTargetPos != null) {
                val dx = primaryTargetPos.first - px
                val dy = primaryTargetPos.second - py
                val d = hypot(dx, dy).coerceAtLeast(1f)
                newFx = dx / d
                newFy = dy / d
            }
            val waveTargets = mutableListOf<Pair<Float, Float>>()
            if (nearRaid) waveTargets += state.bossX to (state.bossY - 36f)
            hitMonsters.take(3).forEach { m -> waveTargets += m.x to (m.y - 18f) }
            if (waveTargets.isEmpty()) {
                val len = hypot(newFx, newFy).coerceAtLeast(0.01f)
                waveTargets += (px + (newFx / len) * 280f) to (py - 18f + (newFy / len) * 280f)
            }
            for ((idx, tPos) in waveTargets.withIndex()) {
                val dx = tPos.first - px
                val dy = tPos.second - py
                val d = hypot(dx, dy).coerceAtLeast(1f)
                skillProjectiles += MageProjectile(
                    id = System.nanoTime() + idx,
                    startX = px + (dx / d) * 26f,
                    startY = py - 24f + (dy / d) * 10f,
                    targetX = tPos.first,
                    targetY = tPos.second,
                    flightDuration = 0.34f,
                    impactDuration = 0.22f,
                    tier = tier,
                    isSkill1 = true
                )
            }
        }

        emitSfx(SfxType.SKILL, volume = 0.88f, pitchJitter = 0.03f)
        _uiState.update {
            it.copy(
                playerMp = (it.playerMp - mpCost).coerceAtLeast(0),
                facingX = newFx,
                facingY = newFy,
                swingTimer = 0.44f,
                heroAction = HeroActionKind.SKILL,
                skillFlashTimer = 0.55f,
                skillCooldown = 4.5f,
                mageProjectiles = (it.mageProjectiles + skillProjectiles).takeLast(18),
                popups = it.popups + createPopup(
                    if (isMage) "GELOMBANG AETHER! (-$mpCost MP)" else "TEBASAN AETHER! (-$mpCost MP)",
                    px,
                    py - 58f,
                    0xFF4FC3F7
                )
            )
        }

        if (hitMonsters.isEmpty() && !nearRaid) {
            showBanner("Jurus Aether dilepaskan! Dekati monster atau Bos Raid agar terkena serangan area.")
            return
        }
        for (m in hitMonsters) {
            attackMonster(m.id, isSkill = true)
        }
        if (nearRaid) {
            activeRaid?.let { attackRaidBoss(it.id, isSkill = true) }
        }
    }

    fun performSkill2() {
        val state = _uiState.value
        if (state.loading || state.activePanel != ActivePanel.NONE) return
        if (state.inEstate || state.inHouseInterior || state.inMiningCave) {
            showBanner("Area ini adalah zona damai — jurus petir hanya untuk berburu monster & Bos Raid!")
            return
        }
        if (state.skill2.active) return
        if (state.skill2Cooldown > 0f) {
            showBanner("Petir Langit sedang mengisi ulang (${state.skill2Cooldown.toInt() + 1} dtk)!")
            return
        }
        val mpCost = 20
        if (state.playerMp < mpCost) {
            showBanner("MP tidak cukup (butuh $mpCost MP) untuk Jurus Petir Langit!")
            return
        }

        val px = state.playerX
        val py = state.playerY
        val activeRaid = currentActiveRaid()
        val raidDist = if (activeRaid != null) WorldLayout.distance(px, py, state.bossX, state.bossY) else Float.MAX_VALUE
        val nearestMon = state.monsters
            .filter { it.isAlive }
            .minByOrNull { WorldLayout.distance(px, py, it.x, it.y) }
        val monDist = nearestMon?.let { WorldLayout.distance(px, py, it.x, it.y) } ?: Float.MAX_VALUE

        val targetRaidId: String?
        val targetMonsterId: String?
        val tx: Float
        val ty: Float
        when {
            activeRaid != null && raidDist <= 480f && raidDist <= monDist -> {
                targetRaidId = activeRaid.id
                targetMonsterId = null
                tx = state.bossX
                ty = state.bossY
            }
            nearestMon != null && monDist <= 460f -> {
                targetRaidId = null
                targetMonsterId = nearestMon.id
                tx = nearestMon.x
                ty = nearestMon.y
            }
            else -> {
                targetRaidId = null
                targetMonsterId = null
                tx = (px + state.facingX * 155f).coerceIn(80f, WorldBounds.WIDTH - 80f)
                ty = (py + state.facingY * 155f).coerceIn(80f, WorldBounds.HEIGHT - 80f)
            }
        }

        val dx = tx - px
        val dy = ty - py
        val dist = kotlin.math.sqrt(dx * dx + dy * dy).coerceAtLeast(1f)
        val tier = state.save.appearance.equippedTier.coerceIn(1, 5)
        val tierColorHex = when (tier) {
            2 -> 0xFF4CE896L
            3 -> 0xFFFF6B4AL
            4 -> 0xFFFFDF6BL
            5 -> 0xFFD07BFFL
            else -> 0xFF5CE1FFL
        }

        emitSfx(SfxType.MAGIC, volume = 0.85f, pitchJitter = 0.03f)
        _uiState.update {
            it.copy(
                playerMp = (it.playerMp - mpCost).coerceAtLeast(0),
                facingX = dx / dist,
                facingY = dy / dist,
                swingTimer = 1.0f,
                heroAction = HeroActionKind.SKILL2,
                skill2Cooldown = 7.0f,
                skill2 = ActiveSkill2State(
                    active = true,
                    elapsed = 0f,
                    castDuration = 1.0f,
                    totalDuration = 1.66f,
                    impacted = false,
                    targetMonsterId = targetMonsterId,
                    targetRaidId = targetRaidId,
                    targetX = tx,
                    targetY = ty,
                    tier = tier
                ),
                popups = it.popups + createPopup("PETIR LANGIT! (-$mpCost MP)", px, py - 58f, tierColorHex)
            )
        }
    }

    private fun triggerSkill2Impact(s2: ActiveSkill2State) {
        val state = _uiState.value
        val tx = s2.targetX
        val ty = s2.targetY
        emitSfx(SfxType.SKILL, volume = 0.95f, pitchJitter = 0.02f)
        val sparks = spawnActionParticles("spark", tx, ty - 18f, 16)
        _uiState.update {
            it.copy(
                screenShakeTimer = 0.28f,
                screenShakeIntensity = 7.5f,
                particles = (it.particles + sparks).takeLast(72)
            )
        }

        var hitAny = false
        if (s2.targetRaidId != null) {
            val activeRaid = currentActiveRaid()
            if (activeRaid != null && activeRaid.id == s2.targetRaidId && WorldLayout.distance(tx, ty, state.bossX, state.bossY) <= 170f) {
                // Heavy sky lightning impact on Raid Boss (2x burst hits!)
                attackRaidBoss(activeRaid.id, isSkill = true)
                attackRaidBoss(activeRaid.id, isSkill = true)
                hitAny = true
            }
        }

        val hitMonsters = _uiState.value.monsters.filter {
            it.isAlive && (it.id == s2.targetMonsterId || WorldLayout.distance(tx, ty, it.x, it.y) <= 135f)
        }
        for (m in hitMonsters) {
            attackMonster(m.id, isSkill = true)
            // Extra burst hit on primary locked target for satisfying ultimate punch!
            if (m.id == s2.targetMonsterId && _uiState.value.monsters.any { it.id == m.id && it.isAlive }) {
                attackMonster(m.id, isSkill = true)
            }
            hitAny = true
        }
        if (!hitAny) {
            showBanner("Petir Langit menyambar! Dekati monster atau Bos Raid agar tepat sasaran.")
        }
    }

    /** Keeps the current weapon if still owned & matches class (staff for Mage, sword for Sword), otherwise auto-equips strongest matching weapon. */
    private fun resolveEquippedWeapon(current: String?, save: PlayerSave): String? {
        val isMage = save.appearance.isMage
        fun matchesClass(id: String): Boolean = if (isMage) id.startsWith("staff_") else id.startsWith("sword_")
        if (current != null && matchesClass(current) && save.countOf(current) > 0) return current
        return GameCatalog.itemById.values
            .filter { it.category == ItemCategory.WEAPON && matchesClass(it.id) && save.countOf(it.id) > 0 }
            .maxByOrNull { it.powerValue }
            ?.id
    }

    private fun computeCombatDamage(save: PlayerSave, isSkill: Boolean, isBoss: Boolean = false): Triple<Int, Boolean, com.example.data.WeaponEffectDef?> {
        val base = CombatCatalog.basePlayerAttack(save.level, save.swordLevel, save.powerScore)
        val eqId = _uiState.value.equippedWeaponId?.takeIf { save.countOf(it) > 0 }
        val eqWeaponBonus = (GameCatalog.itemById[eqId]?.powerValue ?: 0) / 4
        val wFx = GameCatalog.weaponEffectById[eqId]
        val weaponElemMult = 1f + ((wFx?.bonusDamagePercent ?: 0) / 100f)
        val bossMult = if (isBoss) 1f + ((wFx?.bossBonusPercent ?: 0) / 100f) else 1f
        val buffAtkMult = 1f + (_uiState.value.activeBuff.atkBonusPercent / 100f)
        val partyBonusMult = 1f + (effectivePartyDamageBonusPercent() / 100f)
        val strMult = save.strDamageMultiplier
        val intMult = save.intDamageMultiplier(isSkill)
        val lukCrit = save.lukCritBonus
        val skillMult = if (isSkill) 1.85f else 1.0f
        val critChance = (0.18f + save.swordLevel * 0.03f + (wFx?.critBonus ?: 0f) + lukCrit).coerceAtMost(0.85f)
        val isCrit = Random.nextFloat() < critChance
        val critMult = if (isCrit) 1.55f else 1.0f
        val variance = 0.90f + Random.nextFloat() * 0.22f
        val total = ((base + eqWeaponBonus) * strMult * intMult * weaponElemMult * bossMult * buffAtkMult * partyBonusMult * skillMult * critMult * variance).toInt().coerceAtLeast(12)
        return Triple(total, isCrit, wFx)
    }

    private fun attackMonster(monsterId: String, isSkill: Boolean) {
        val state = _uiState.value
        val mon = state.monsters.firstOrNull { it.id == monsterId } ?: return
        if (!mon.isAlive) return
        val isGiftGoblin = mon.species == MonsterSpecies.GIFT_GOBLIN
        if (isGiftGoblin && !ChristmasEvent.isActive()) return
        if (!isSkill && state.save.energy < 1L) {
            showBanner("STA (Tenaga) habis! Makan makanan (tombol Y) untuk mengisi STA.")
            return
        }

        // Goblin Pencuri Kado is nimble & fairly tricky to hit (25% evade on basic attack, 12% on skill)
        if (isGiftGoblin && Random.nextFloat() < (if (isSkill) 0.12f else 0.25f)) {
            val isMage = state.save.appearance.isMage
            if (!isSkill) emitSfx(if (isMage) SfxType.MAGE_ATTACK else SfxType.SWORD, volume = 0.72f)
            val awayDx = mon.x - state.playerX
            val awayDy = mon.y - state.playerY
            val awayDist = hypot(awayDx, awayDy).coerceAtLeast(1f)
            val sidestepX = (mon.x + (-awayDy / awayDist) * 28f).coerceIn(110f, WorldBounds.WIDTH - 110f)
            val sidestepY = (mon.y + (awayDx / awayDist) * 28f).coerceIn(110f, WorldBounds.HEIGHT - 110f)
            val canStep = !WorldLayout.isBlockedByWorld(sidestepX, sidestepY, state.nodes, state.save.structures)
            val dodgedMonsters = state.monsters.map {
                if (it.id == monsterId && canStep) it.copy(x = sidestepX, y = sidestepY, isMoving = true) else it
            }
            _uiState.update {
                it.copy(
                    monsters = dodgedMonsters,
                    swingTimer = if (isSkill) it.swingTimer else if (isMage) 0.36f else 0.30f,
                    heroAction = if (isSkill) HeroActionKind.SKILL else HeroActionKind.SWORD,
                    popups = it.popups + createPopup("GESIT! MELESET!", mon.x, mon.y - 42f, 0xFF80D8FF)
                )
            }
            return
        }

        val (dmg, isCrit, wFx) = computeCombatDamage(state.save, isSkill, isBoss = false)
        val newHp = (mon.hp - dmg).coerceAtLeast(0)
        val killed = newHp == 0
        val nowMs = System.currentTimeMillis()
        val newPopups = mutableListOf<FloatingPopup>()
        newPopups += createPopup(
            if (isCrit) "KRIT -$dmg!" else "-$dmg",
            mon.x,
            mon.y - 34f,
            if (isCrit) 0xFFF2C14E else (wFx?.effectType?.fxColorHex ?: 0xFFFF7A66)
        )
        if (wFx != null && (isCrit || Random.nextFloat() < 0.45f)) {
            newPopups += createPopup(wFx.effectType.procText, mon.x + 18f, mon.y - 54f, wFx.effectType.fxColorHex)
        }

        var updatedSave = if (!isSkill) {
            val huntSta = state.save.staminaCost(1L)
            state.save.copy(energy = (state.save.energy - huntSta).coerceAtLeast(0L))
        } else state.save
        if (killed) {
            val sp = mon.species
            val partyLootMult = 1f + (effectivePartyDamageBonusPercent() / 200f)
            val lukGoldMult = updatedSave.lukGoldMultiplier
            val goldGain = (Random.nextInt(sp.goldMin, sp.goldMax + 1) * partyLootMult * lukGoldMult).toLong()
            val scaledBaseXp = CombatCatalog.scaledMonsterXp(sp.xpReward, sp.level, updatedSave.level)
            val totalXpGain = (scaledBaseXp * partyLootMult).toLong()
            val droppedItems = LinkedHashMap<String, Int>()
            if (isGiftGoblin) {
                // Guaranteed exact 1 Kado Natal drop per Gift Goblin kill!
                droppedItems[ChristmasEvent.GIFT_ITEM_ID] = 1
            } else {
                droppedItems[sp.primaryDropId] = (droppedItems[sp.primaryDropId] ?: 0) + 1
                if (sp.bonusDropId != null && Random.nextFloat() < 0.45f) {
                    droppedItems[sp.bonusDropId] = (droppedItems[sp.bonusDropId] ?: 0) + 1
                }
            }
            var sigLootId: String? = null
            if (!isGiftGoblin && Random.nextFloat() < MonsterLoot.dropChance(updatedSave.statLuk)) {
                val lootId = MonsterLoot.rollSignature(sp)
                if (lootId != null) {
                    sigLootId = lootId
                    droppedItems[lootId] = (droppedItems[lootId] ?: 0) + 1
                }
            }
            val xpGain = sharePartyRewardIfActive("monster", totalXpGain, droppedItems)
            updatedSave = updatedSave
                .copy(gold = updatedSave.gold + goldGain)
                .incrementQuest("monsters_slain", 1)
                .addXp(xpGain)
            for ((itemId, qty) in droppedItems) {
                updatedSave = updatedSave.addItem(itemId, qty)
            }
            newPopups += createPopup("+$goldGain Emas • +$xpGain XP", mon.x, mon.y - 62f, sp.accentHex)
            if (isGiftGoblin) {
                newPopups += createPopup("DROP! Kado Natal ×1", mon.x, mon.y + 6f, 0xFFFFD54F, iconItemId = ChristmasEvent.GIFT_ITEM_ID)
            } else if (sigLootId != null) {
                val lootName = GameCatalog.itemById[sigLootId]?.name ?: sigLootId
                newPopups += createPopup("DROP! $lootName", mon.x, mon.y + 6f, 0xFFF2C14E, iconItemId = sigLootId)
            }
            updatedSave = updatedSave.withRecomputedPower()
        }

        val updatedMonsters = state.monsters.map {
            if (it.id == monsterId) {
                var nextX = it.x
                var nextY = it.y
                if (isGiftGoblin && !killed) {
                    // Panic burst away from player when hit!
                    val awayDx = it.x - state.playerX
                    val awayDy = it.y - state.playerY
                    val awayDist = hypot(awayDx, awayDy).coerceAtLeast(1f)
                    val dashX = (it.x + (awayDx / awayDist) * 28f).coerceIn(110f, WorldBounds.WIDTH - 110f)
                    val dashY = (it.y + (awayDy / awayDist) * 28f).coerceIn(110f, WorldBounds.HEIGHT - 110f)
                    if (!WorldLayout.isBlockedByWorld(dashX, dashY, state.nodes, updatedSave.structures)) {
                        nextX = dashX
                        nextY = dashY
                    }
                }
                it.copy(
                    x = nextX,
                    y = nextY,
                    hp = newHp,
                    respawnAtMs = if (killed) nowMs + (if (isGiftGoblin) 18_000L else 14_000L) else 0L,
                    hitFlashTimer = 0.22f
                )
            } else it
        }

        val isMage = state.save.appearance.isMage
        if (!isSkill) {
            emitSfx(if (isMage) SfxType.MAGE_ATTACK else SfxType.SWORD, volume = 0.78f)
        }
        emitSfx(SfxType.HIT, volume = if (isCrit) 0.88f else 0.72f)
        if (killed) {
            emitSfx(SfxType.DEFEAT, volume = 0.84f, pitchJitter = 0.04f)
        }

        val dxMon = mon.x - state.playerX
        val dyMon = mon.y - state.playerY
        val distMon = hypot(dxMon, dyMon).coerceAtLeast(1f)
        val newProj = if (isMage && !isSkill) {
            MageProjectile(
                id = System.nanoTime(),
                startX = state.playerX + (dxMon / distMon) * 24f,
                startY = state.playerY - 22f + (dyMon / distMon) * 10f,
                targetX = mon.x,
                targetY = mon.y - 18f,
                flightDuration = (distMon / 980f).coerceIn(0.18f, 0.34f),
                impactDuration = 0.18f,
                tier = state.save.appearance.equippedTier,
                isSkill1 = false
            )
        } else null

        val hitParticles = spawnActionParticles(if (isCrit) "crit" else "hit", mon.x, mon.y - 16f, if (isCrit) 12 else 7)
        _uiState.update {
            it.copy(
                save = updatedSave,
                monsters = updatedMonsters,
                facingX = if (isMage && !isSkill) dxMon / distMon else it.facingX,
                facingY = if (isMage && !isSkill) dyMon / distMon else it.facingY,
                swingTimer = if (isSkill) it.swingTimer else if (isMage) 0.36f else 0.30f,
                heroAction = if (isSkill) HeroActionKind.SKILL else HeroActionKind.SWORD,
                mageProjectiles = if (newProj != null) (it.mageProjectiles + newProj).takeLast(18) else it.mageProjectiles,
                popups = it.popups + newPopups,
                particles = (it.particles + hitParticles).takeLast(72),
                screenShakeTimer = if (isCrit || isSkill) 0.16f else it.screenShakeTimer,
                screenShakeIntensity = if (isCrit || isSkill) 7.5f else it.screenShakeIntensity
            )
        }
        if (killed) scheduleCloudSave()
    }

    private fun attackRaidBoss(raidId: String, isSkill: Boolean) {
        val nowMs = System.currentTimeMillis()
        if (!isSkill && nowMs - lastRaidAttackMs < 380L) return
        lastRaidAttackMs = nowMs

        val state = _uiState.value
        val activeRaid = currentActiveRaid()
        val today = todayDateKey()
        val isNewParticipant = activeRaid != null && activeRaid.id == raidId && !activeRaid.participantUids.contains(currentUserId)
        if (isNewParticipant && state.save.effectiveDailyRaidCount(today) >= 5L) {
            showBanner("Batas Raid Bos harian tercapai (5/5)! Coba lagi besok.")
            return
        }
        val raidStaCost = state.save.staminaCost(1L)
        if (!isSkill && state.save.energy < raidStaCost) {
            showBanner("STA (Tenaga) habis! Makan makanan (tombol Y) untuk mengisi STA.")
            return
        }
        val (dmg, isCrit, wFx) = computeCombatDamage(state.save, isSkill, isBoss = true)
        val bx = state.bossX
        val by = state.bossY
        val isMage = state.save.appearance.isMage
        if (!isSkill) {
            emitSfx(if (isMage) SfxType.MAGE_ATTACK else SfxType.SWORD, volume = 0.78f)
        }
        emitSfx(SfxType.HIT, volume = if (isCrit) 0.90f else 0.76f)
        val dxBoss = bx - state.playerX
        val dyBoss = by - state.playerY
        val distBoss = hypot(dxBoss, dyBoss).coerceAtLeast(1f)
        val bossProj = if (isMage && !isSkill) {
            MageProjectile(
                id = System.nanoTime(),
                startX = state.playerX + (dxBoss / distBoss) * 24f,
                startY = state.playerY - 22f + (dyBoss / distBoss) * 10f,
                targetX = bx,
                targetY = by - 42f,
                flightDuration = (distBoss / 980f).coerceIn(0.20f, 0.36f),
                impactDuration = 0.20f,
                tier = state.save.appearance.equippedTier,
                isSkill1 = false
            )
        } else null
        val raidPopups = mutableListOf(
            createPopup(
                if (isCrit) "RAID KRIT -$dmg!" else "RAID -$dmg",
                bx + Random.nextFloat() * 60f - 30f,
                by - 85f,
                if (isCrit) 0xFFF2C14E else (wFx?.effectType?.fxColorHex ?: 0xFFFF6E6E)
            )
        )
        if (wFx != null && (isCrit || Random.nextFloat() < 0.50f)) {
            raidPopups += createPopup(wFx.effectType.procText, bx + 26f, by - 110f, wFx.effectType.fxColorHex)
        }
        val bossParticles = spawnActionParticles(if (isCrit) "crit" else "hit", bx, by - 36f, if (isCrit) 14 else 9)
        multiplayerClient.sendRaidHit(raidId, dmg)
        _uiState.update {
            val baseBoard = if (it.trackedRaidId == raidId) it.raidDamageBoard else emptyMap()
            val prevDmg = baseBoard[currentUserId]?.second ?: 0L
            val nextSave = it.save
                .let { s -> if (!isSkill) s.copy(energy = (s.energy - raidStaCost).coerceAtLeast(0L)) else s }
                .let { s -> if (isNewParticipant) s.withDailyRaidIncrement(today) else s }
            it.copy(
                save = nextSave,
                facingX = if (isMage && !isSkill) dxBoss / distBoss else it.facingX,
                facingY = if (isMage && !isSkill) dyBoss / distBoss else it.facingY,
                swingTimer = if (isSkill) it.swingTimer else if (isMage) 0.36f else 0.32f,
                heroAction = if (isSkill) HeroActionKind.SKILL else HeroActionKind.SWORD,
                mageProjectiles = if (bossProj != null) (it.mageProjectiles + bossProj).takeLast(18) else it.mageProjectiles,
                bossHitFlash = 0.26f,
                popups = it.popups + raidPopups,
                particles = (it.particles + bossParticles).takeLast(72),
                screenShakeTimer = if (isCrit) 0.22f else 0.12f,
                screenShakeIntensity = if (isCrit) 11f else 6f,
                trackedRaidId = raidId,
                raidDamageBoard = baseBoard + (currentUserId to (it.save.displayName to (prevDmg + dmg.toLong())))
            )
        }
        viewModelScope.launch {
            val res = repository.dealRaidBossDamage(raidId, state.save.displayName, dmg.toLong())
            res.fold(
                onSuccess = { defeatedNow ->
                    if (defeatedNow) {
                        showBanner("BOS RAID DIKALAHKAN! Buka menu Raid untuk klaim hadiah legendaris!")
                    }
                },
                onFailure = { err ->
                    Log.w(TAG, "Raid attack retry/notice: ${err.message}")
                }
            )
        }
    }

    private fun hitResourceNode(nodeId: String) {
        val state = _uiState.value
        val inCave = state.inMiningCave
        val nodePool = if (inCave) state.caveNodes else state.nodes
        val node = nodePool.firstOrNull { it.id == nodeId } ?: return
        if (node.isDepleted) return
        val energyCost = 1L
        val actualEnergyCost = state.save.staminaCost(energyCost)
        if (state.save.energy < actualEnergyCost) {
            autoGatherNodeId = null
            showBanner("STA (Tenaga) habis! Makan makanan (tombol Y) untuk mengisi STA.")
            return
        }

        val toolPower = if (node.isTree) state.save.axeLevel.toInt() else state.save.pickaxeLevel.toInt()
        val effectiveHitDamage = if (inCave) {
            toolPower.coerceAtMost((node.maxHp / 3).coerceAtLeast(1))
        } else {
            toolPower
        }
        val newHp = (node.hp - effectiveHitDamage).coerceAtLeast(0)
        val nowMs = System.currentTimeMillis()
        val destroyed = newHp == 0
        if (destroyed) {
            autoGatherNodeId = null
        }
        val respawnMs = if (destroyed) nowMs + 28_000L else 0L

        var updatedSave = state.save.copy(energy = (state.save.energy - actualEnergyCost).coerceAtLeast(0L))
        val newPopups = mutableListOf<FloatingPopup>()
        if (destroyed) {
            newPopups += createPopup("-$actualEnergyCost STA", state.playerX, state.playerY - 46f, 0xFFF2C14E)
        }

        if (destroyed) {
            val hasForge = updatedSave.structures.contains("forge")
            val caveBonus = if (inCave) 1 else 0
            val bonusYield = (toolPower - 1) + (if (!node.isTree && hasForge) 1 else 0) + caveBonus
            val drop: Pair<String, Int> = when (node.kind) {
                ResourceNodeKind.PINE_TREE -> node.treeDropItemId to (3 + bonusYield)
                ResourceNodeKind.OAK_TREE -> node.treeDropItemId to (4 + bonusYield)
                ResourceNodeKind.IRONWOOD_TREE -> node.treeDropItemId to (3 + (bonusYield / 2))
                ResourceNodeKind.STONE_ROCK -> "stone" to (3 + bonusYield)
                ResourceNodeKind.IRON_VEIN -> "iron_ore" to (3 + (bonusYield / 2))
                ResourceNodeKind.GOLD_VEIN -> "gold_ore" to (3 + (bonusYield / 2))
                ResourceNodeKind.CRYSTAL_VEIN -> "crystal" to (3 + (bonusYield / 3))
            }
            val itemName = GameCatalog.itemById[drop.first]?.name ?: drop.first
            val statKey = if (node.isTree) "trees_chopped" else "ores_mined"
            val isRareTree = node.treeVariantIndex in setOf(3, 4, 5, 6, 7, 8, 9, 10, 11)
            val baseXpGain = when {
                node.kind == ResourceNodeKind.CRYSTAL_VEIN -> 26L
                node.treeVariantIndex in setOf(7, 10, 11) -> 24L
                node.kind == ResourceNodeKind.GOLD_VEIN || node.kind == ResourceNodeKind.IRONWOOD_TREE -> 18L
                node.treeVariantIndex in setOf(3, 4, 6, 8) -> 14L
                else -> 10L
            }
            val xpGain = sharePartyRewardIfActive(
                source = if (node.isTree) "chopping" else "mining",
                totalXp = baseXpGain,
                items = mapOf(drop.first to drop.second)
            )
            updatedSave = updatedSave
                .addItem(drop.first, drop.second)
                .incrementQuest(statKey, 1)
                .let { if (isRareTree) it.incrementQuest("rare_trees_chopped", 1) else it }
                .addXp(xpGain)
            val color = GameCatalog.itemById[drop.first]?.accentHex ?: 0xFFF2C14E
            newPopups += createPopup("+${drop.second} $itemName", node.x, node.y - 36f, color)
            newPopups += createPopup("+$xpGain XP", node.x + 18f, node.y - 62f, 0xFF3CCB7F)
        } else {
            newPopups += createPopup("-$effectiveHitDamage", node.x, node.y - 32f, 0xFFF7F2E4)
        }

        val updatedNodes = nodePool.map {
            if (it.id == nodeId) it.copy(hp = newHp, respawnAtMs = respawnMs, shakeTimer = 0.25f) else it
        }

        emitSfx(if (node.isTree) SfxType.CHOP else SfxType.MINE, volume = 0.84f)
        if (destroyed) {
            emitSfx(SfxType.COIN, volume = 0.65f, pitchJitter = 0.04f)
        }
        val dx = node.x - state.playerX
        val dy = node.y - state.playerY
        val dist = kotlin.math.sqrt(dx * dx + dy * dy).coerceAtLeast(1f)
        val gatherParticles = spawnActionParticles(
            if (node.isTree) "wood" else "ore",
            node.x,
            node.y - 20f,
            if (destroyed) 13 else 7
        )
        _uiState.update {
            it.copy(
                save = updatedSave.withRecomputedPower(),
                nodes = if (inCave) it.nodes else updatedNodes,
                caveNodes = if (inCave) updatedNodes else it.caveNodes,
                facingX = dx / dist,
                facingY = dy / dist,
                swingTimer = 0.44f,
                heroAction = if (node.isTree) HeroActionKind.CHOP else HeroActionKind.MINE,
                popups = it.popups + newPopups,
                particles = (it.particles + gatherParticles).takeLast(72)
            )
        }
        if (destroyed) scheduleCloudSave()
    }

    private fun interactFarmPlot(plotIndex: Int) {
        val state = _uiState.value
        val plot = state.save.farmPlots.firstOrNull { it.plotIndex == plotIndex } ?: return
        val px = plot.x
        val py = plot.y
        val nowMs = System.currentTimeMillis()

        when (plot.stage) {
            0 -> {
                // Strictly plant the held/selected seed — NEVER silently swap to another seed!
                val intendedSeedId = if (state.heldItemId != null && GameCatalog.cropBySeedId.containsKey(state.heldItemId)) {
                    state.heldItemId
                } else {
                    state.selectedSeedId
                }
                if (state.save.countOf(intendedSeedId) <= 0) {
                    val seedLabel = GameCatalog.itemById[intendedSeedId]?.name ?: intendedSeedId
                    showBanner("$seedLabel habis! Pilih benih lain atau beli di Pengurus Nara.")
                    return
                }
                if (state.save.energy < 1L) {
                    showBanner("STA (Tenaga) tidak cukup untuk menanam.")
                    return
                }
                val newPlots = state.save.farmPlots.map {
                    if (it.plotIndex == plotIndex) {
                        it.copy(cropId = intendedSeedId, stage = 1, watered = false, plantedAtMs = nowMs)
                    } else it
                }
                val updated = state.save
                    .removeItem(intendedSeedId, 1)
                    .copy(farmPlots = newPlots, energy = (state.save.energy - state.save.staminaCost(1L)).coerceAtLeast(0L))
                    .withRecomputedPower()
                val left = updated.countOf(intendedSeedId)
                val cropName = GameCatalog.cropBySeedId[intendedSeedId]?.name ?: "Tanaman"
                emitSfx(SfxType.CHOP, volume = 0.52f, pitchJitter = 0.08f)
                val dx = px - state.playerX
                val dy = py - state.playerY
                val dist = kotlin.math.sqrt(dx * dx + dy * dy).coerceAtLeast(1f)
                _uiState.update {
                    it.copy(
                        save = updated,
                        selectedSeedId = intendedSeedId,
                        heldItemId = if (left == 0 && it.heldItemId == intendedSeedId) null else it.heldItemId,
                        facingX = dx / dist,
                        facingY = dy / dist,
                        swingTimer = 0.44f,
                        heroAction = HeroActionKind.FARM_HOE,
                        popups = it.popups + createPopup("Tanam $cropName", px, py - 26f, 0xFF3CCB7F)
                    )
                }
                scheduleCloudSave()
            }
            1, 2 -> {
                if (plot.watered) {
                    showBanner("Tanaman sudah disiram dan tumbuh cepat!")
                    return
                }
                val newPlots = state.save.farmPlots.map {
                    if (it.plotIndex == plotIndex) it.copy(watered = true) else it
                }
                val updated = state.save.copy(
                    farmPlots = newPlots
                ).addXp(4L).withRecomputedPower()
                emitSfx(SfxType.WATER, volume = 0.78f)
                val dx = px - state.playerX
                val dy = py - state.playerY
                val dist = kotlin.math.sqrt(dx * dx + dy * dy).coerceAtLeast(1f)
                val waterParticles = spawnActionParticles("water", px, py - 10f, 10)
                _uiState.update {
                    it.copy(
                        save = updated,
                        facingX = dx / dist,
                        facingY = dy / dist,
                        swingTimer = 0.50f,
                        heroAction = HeroActionKind.FARM_WATER,
                        popups = it.popups + createPopup("Disiram! 1.75x", px, py - 28f, 0xFF3BB8D8),
                        particles = (it.particles + waterParticles).takeLast(72)
                    )
                }
                scheduleCloudSave()
            }
            3 -> {
                val cropDef = GameCatalog.cropBySeedId[plot.cropId] ?: return
                val qty = Random.nextInt(cropDef.yieldMin, cropDef.yieldMax + 1)
                val newPlots = state.save.farmPlots.map {
                    if (it.plotIndex == plotIndex) it.copy(cropId = "", stage = 0, watered = false, plantedAtMs = 0L) else it
                }
                val updated = state.save
                    .copy(farmPlots = newPlots)
                    .addItem(cropDef.harvestItemId, qty)
                    .incrementQuest("crops_harvested", 1)
                    .addXp(cropDef.xpReward.toLong())
                    .withRecomputedPower()
                emitSfx(SfxType.COIN, volume = 0.76f)
                val dx = px - state.playerX
                val dy = py - state.playerY
                val dist = kotlin.math.sqrt(dx * dx + dy * dy).coerceAtLeast(1f)
                val harvestParticles = spawnActionParticles("harvest", px, py - 14f, 10)
                _uiState.update {
                    it.copy(
                        save = updated,
                        facingX = dx / dist,
                        facingY = dy / dist,
                        swingTimer = 0.44f,
                        heroAction = HeroActionKind.FARM_HARVEST,
                        popups = it.popups + createPopup("+$qty ${cropDef.name}", px, py - 30f, cropDef.colorHex),
                        particles = (it.particles + harvestParticles).takeLast(72)
                    )
                }
                scheduleCloudSave()
            }
        }
    }

    fun collectPen(penId: String) {
        val state = _uiState.value
        val pen = state.save.pasturePens.firstOrNull { it.penId == penId } ?: return
        val nowMs = System.currentTimeMillis()
        val firstPenId = state.save.pasturePens.firstOrNull()?.penId
        val penAnimals = state.save.animals.filter {
            it.penId == penId || (it.penId.isBlank() && penId == firstPenId)
        }
        val (rx, ry) = EstateBounds.penRoofBadgePos(pen)
        if (penAnimals.isEmpty()) {
            _uiState.update {
                it.copy(popups = it.popups + createPopup("${GameCatalog.penLabel(pen.penType)} masih kosong", rx, ry, 0xFFB0BEC5))
            }
            return
        }
        val readyAnimals = penAnimals.filter { nowMs >= it.readyAtMs }
        if (readyAnimals.isEmpty()) {
            val minReadyAt = penAnimals.minOf { it.readyAtMs }
            val remSec = kotlin.math.ceil((minReadyAt - nowMs) / 1000.0).toInt().coerceAtLeast(1)
            val mins = remSec / 60
            val secs = remSec % 60
            val timerStr = "%02d:%02d".format(mins, secs)
            _uiState.update {
                it.copy(popups = it.popups + createPopup("Belum siap ($timerStr)", rx, ry, 0xFFF2C14E))
            }
            return
        }

        val readyIds = readyAnimals.map { it.animalId }.toSet()
        val gainedItems = linkedMapOf<String, Int>()
        var totalXp = 0L
        val newAnimals = state.save.animals.map { a ->
            if (a.animalId in readyIds) {
                val def = GameCatalog.animalByType[a.animalType]
                if (def != null) {
                    gainedItems[def.productItemId] = (gainedItems[def.productItemId] ?: 0) + 1
                    if (a.animalType == "pigeon") {
                        gainedItems["pigeon_feather"] = (gainedItems["pigeon_feather"] ?: 0) + 1
                    }
                    totalXp += def.xpReward.toLong()
                    a.copy(readyAtMs = nowMs + def.produceSeconds * 1000L)
                } else a
            } else a
        }

        var updated = state.save.copy(animals = newAnimals)
        for ((itemId, qty) in gainedItems) {
            updated = updated.addItem(itemId, qty)
        }
        updated = updated
            .incrementQuest("animals_collected", readyAnimals.size)
            .addXp(totalXp)
            .withRecomputedPower()

        val summaryText = gainedItems.entries.joinToString(", ") { (itemId, qty) ->
            val name = GameCatalog.itemById[itemId]?.name ?: itemId
            "+$qty $name"
        }
        emitSfx(SfxType.COIN, volume = 0.82f)
        _uiState.update {
            it.copy(
                save = updated,
                heroAction = HeroActionKind.NONE,
                popups = it.popups + createPopup(summaryText, rx, ry - 10f, 0xFF3CCB7F)
            )
        }
        showBanner("Panen ${GameCatalog.penLabel(pen.penType)}: $summaryText")
        scheduleCloudSave()
    }

    private fun interactAnimal(animalId: String) {
        val state = _uiState.value
        val animal = state.save.animals.firstOrNull { it.animalId == animalId } ?: return
        val pos = state.animalPositions.firstOrNull { it.animalId == animalId } ?: return
        val def = GameCatalog.animalByType[animal.animalType] ?: return
        val nowMs = System.currentTimeMillis()

        if (nowMs >= animal.readyAtMs) {
            val nextReady = nowMs + def.produceSeconds * 1000L
            val newAnimals = state.save.animals.map {
                if (it.animalId == animalId) it.copy(readyAtMs = nextReady) else it
            }
            val prodName = GameCatalog.itemById[def.productItemId]?.name ?: def.productItemId
            var updated = state.save
                .copy(animals = newAnimals)
                .addItem(def.productItemId, 1)
                .incrementQuest("animals_collected", 1)
                .addXp(def.xpReward.toLong())
            val bonusPopup = if (animal.animalType == "pigeon") {
                updated = updated.addItem("pigeon_feather", 1)
                " & +1 Bulu Merpati"
            } else ""
            updated = updated.withRecomputedPower()
            emitSfx(SfxType.COIN, volume = 0.74f)
            _uiState.update {
                it.copy(
                    save = updated,
                    heroAction = HeroActionKind.NONE,
                    popups = it.popups + createPopup("+1 $prodName$bonusPopup", pos.x, pos.y - 34f, def.colorHex)
                )
            }
            scheduleCloudSave()
        } else {
            val secLeft = ((animal.readyAtMs - nowMs) / 1000L).coerceAtLeast(1L)
            _uiState.update {
                it.copy(
                    popups = it.popups + createPopup("♥ ${animal.name} (${secLeft}d)", pos.x, pos.y - 34f, 0xFFE85D5D)
                )
            }
        }
    }

    private fun startFishingMinigame(castX: Float = WorldBounds.PIER_X, castY: Float = WorldBounds.PIER_Y) {
        val state = _uiState.value
        if (state.save.energy < 2L) {
            showBanner("STA (Tenaga) terlalu rendah untuk memancing! Makan terlebih dahulu.")
            return
        }
        fishingReelHeld = false
        val (deepX, deepY) = WorldLayout.findDeepCastPoint(state.playerX, state.playerY, castX, castY)
        val rodLv = state.save.rodLevel.toInt()
        val roll = Random.nextFloat() + (rodLv - 1) * 0.11f
        val fishId = when {
            roll > 1.05f -> "aether_carp"
            roll > 0.80f -> "spark_eel"
            roll > 0.45f -> "golden_koi"
            else -> "tilapia"
        }
        // Rarer fish have slightly tighter zone, livelier movement, and longer hold time (min 4.0s!)
        val baseZone = when (fishId) {
            "aether_carp" -> 0.24f
            "spark_eel" -> 0.27f
            "golden_koi" -> 0.30f
            else -> 0.34f
        }
        val zoneWidth = (baseZone + (rodLv - 1) * 0.025f).coerceAtMost(0.44f)
        val zoneStart = (0.5f - zoneWidth * 0.5f).coerceIn(0.14f, 0.86f - zoneWidth)
        val zoneSpeed = when (fishId) {
            "aether_carp" -> 0.25f
            "spark_eel" -> 0.20f
            "golden_koi" -> 0.15f
            else -> 0.10f
        }
        val requiredHoldSec = when (fishId) {
            "aether_carp" -> 9.0f   // Legendaris
            "spark_eel" -> 7.0f     // Epik
            "golden_koi" -> 5.5f    // Langka
            else -> 4.0f            // Biasa (minimal 4 detik!)
        }
        val waitSec = when (fishId) {
            "aether_carp" -> 11.5f
            "spark_eel" -> 9.0f
            "golden_koi" -> 6.8f
            else -> 4.8f
        }
        emitSfx(SfxType.FISH_CAST, volume = 0.80f)
        val dx = deepX - state.playerX
        val dy = deepY - state.playerY
        val dist = kotlin.math.sqrt(dx * dx + dy * dy).coerceAtLeast(1f)
        val splashParticles = spawnActionParticles("water", deepX, deepY, 10)
        _uiState.update {
            it.copy(
                facingX = dx / dist,
                facingY = dy / dist,
                particles = (it.particles + splashParticles).takeLast(72),
                fishing = FishingMinigameState(
                    active = true,
                    waitRemainingSec = waitSec,
                    totalWaitSec = waitSec,
                    cursorPos = zoneStart + zoneWidth * 0.5f,
                    cursorDir = 1f,
                    cursorVel = 0f,
                    zoneStart = zoneStart,
                    zoneWidth = zoneWidth,
                    zoneDir = if (Random.nextBoolean()) 1f else -1f,
                    zoneSpeed = zoneSpeed,
                    zoneChangeTimer = 1.2f,
                    speed = zoneSpeed,
                    holdProgressSec = 0.25f,
                    requiredHoldSec = requiredHoldSec,
                    escapeSec = 0f,
                    maxEscapeSec = 7.0f,
                    graceSec = 0.55f,
                    isReeling = false,
                    targetFishId = fishId,
                    castX = deepX,
                    castY = deepY
                )
            )
        }
    }

    fun cancelFishing() {
        fishingReelHeld = false
        _uiState.update { it.copy(fishing = FishingMinigameState()) }
    }

    private fun resolveFishingCatch(success: Boolean) {
        fishingReelHeld = false
        val state = _uiState.value
        val f = state.fishing
        if (!f.active) return
        if (success) {
            val fishDef = GameCatalog.itemById[f.targetFishId]
            val baseXp = when (f.targetFishId) {
                "aether_carp" -> 48L
                "spark_eel" -> 30L
                "golden_koi" -> 22L
                else -> 14L
            }
            val xp = sharePartyRewardIfActive("fishing", baseXp, mapOf(f.targetFishId to 1))
            val updated = state.save
                .copy(energy = (state.save.energy - state.save.staminaCost(2L)).coerceAtLeast(0L))
                .addItem(f.targetFishId, 1)
                .incrementQuest("fish_caught", 1)
                .addXp(xp)
                .withRecomputedPower()
            emitSfx(SfxType.FISH_CATCH, volume = 0.86f, pitchJitter = 0.03f)
            val catchSplash = spawnActionParticles("water", f.castX, f.castY, 16)
            _uiState.update {
                it.copy(
                    save = updated,
                    fishing = FishingMinigameState(
                        lastCaughtFishId = f.targetFishId,
                        lastCastX = f.castX,
                        lastCastY = f.castY
                    ),
                    swingTimer = 0.72f,
                    heroAction = HeroActionKind.FISH_CATCH,
                    popups = it.popups + createPopup("Dapat ${fishDef?.name ?: "Ikan"}!", f.castX, f.castY - 35f, fishDef?.accentHex ?: 0xFF3BB8D8),
                    particles = (it.particles + catchSplash).takeLast(72)
                )
            }
            scheduleCloudSave()
        } else {
            emitSfx(SfxType.WATER, volume = 0.65f)
            val updated = state.save.copy(energy = (state.save.energy - state.save.staminaCost(1L)).coerceAtLeast(0L))
            _uiState.update {
                it.copy(
                    save = updated,
                    fishing = FishingMinigameState(),
                    popups = it.popups + createPopup("Ikan Lepas!", f.castX, f.castY - 35f, 0xFFE85D5D)
                )
            }
        }
    }

    // --- BUILDING, UPGRADES, CRAFTING & SHOP ---

    fun upgradeHouse() {
        val state = _uiState.value
        val save = state.save
        if (!save.estateUnlocked) {
            showBanner("Beli Wilayahku dulu (Level ${GameCatalog.ESTATE_UNLOCK_LEVEL} & ${GameCatalog.ESTATE_UNLOCK_GOLD} Emas) di Gerbang Wilayahku!")
            return
        }
        val nextLevel = save.houseLevel.toInt() + 1
        val tier = GameCatalog.houseTiers.firstOrNull { it.level == nextLevel }
        if (tier == null) {
            showBanner("Istana Maharaja Agung (Lv.12) sudah mencapai level tertinggi!")
            return
        }
        if (save.level < tier.requiredPlayerLevel) {
            showBanner("Level pemain belum cukup! Butuh Level ${tier.requiredPlayerLevel} untuk Rumah Lv.${tier.level}.")
            return
        }
        if (save.gold < tier.goldCost) {
            showBanner("Emas tidak cukup! Butuh ${tier.goldCost} Emas.")
            return
        }
        for ((itemId, req) in tier.resourceCosts) {
            if (save.countOf(itemId) < req) {
                val name = GameCatalog.itemById[itemId]?.name ?: itemId
                showBanner("Bahan kurang: butuh $req $name.")
                return
            }
        }
        var updated = save.copy(gold = save.gold - tier.goldCost, houseLevel = nextLevel.toLong())
        for ((itemId, req) in tier.resourceCosts) {
            updated = updated.removeItem(itemId, req)
        }
        updated = updated.addXp(140L * nextLevel).withRecomputedPower()
        val popX = if (state.inEstate) EstateBounds.HOUSE_X else WorldBounds.HOUSE_X
        val popY = if (state.inEstate) EstateBounds.HOUSE_Y - 40f else WorldBounds.HOUSE_Y - 40f
        val newW = EstateBounds.widthForHouseLevel(tier.level).toInt()
        val newH = EstateBounds.heightForHouseLevel(tier.level).toInt()
        emitSfx(SfxType.BUILD, volume = 0.88f)
        _uiState.update {
            it.copy(
                save = updated,
                currentZone = if (it.inEstate) "Wilayahku (Rumah Lv.${tier.level})" else it.currentZone,
                popups = it.popups + createPopup("Rumah Lv.${tier.level}: Wilayah Meluas!", popX, popY, 0xFFF2C14E)
            )
        }
        showBanner("Selamat! Rumah naik ke ${tier.name} (Lv.${tier.level}) — Wilayahku meluas jadi ${newW}×${newH}!")
        saveImmediately()
    }

    fun buildStructure(structureId: String) {
        val state = _uiState.value
        val save = state.save
        val def = GameCatalog.structures.firstOrNull { it.id == structureId } ?: return
        val itemId = GameCatalog.structureItemId(structureId)
        if (!save.estateUnlocked) {
            showBanner("Beli Wilayahku terlebih dahulu (minimal Level ${GameCatalog.ESTATE_UNLOCK_LEVEL} & ${GameCatalog.ESTATE_UNLOCK_GOLD} Emas) di Gerbang Wilayahku!")
            return
        }
        if (save.structures.contains(structureId) || save.countOf(itemId) > 0) {
            showBanner("${def.name} sudah dimiliki!")
            return
        }
        if (save.gold < def.goldCost) {
            showBanner("Emas tidak cukup! Butuh ${def.goldCost} Emas.")
            return
        }
        for ((reqId, req) in def.resourceCosts) {
            if (save.countOf(reqId) < req) {
                val name = GameCatalog.itemById[reqId]?.name ?: reqId
                showBanner("Bahan kurang: butuh $req $name.")
                return
            }
        }
        var updated = save.copy(
            gold = save.gold - def.goldCost,
            structures = save.structures + structureId
        ).addItem(itemId, 1)
        for ((reqId, req) in def.resourceCosts) {
            updated = updated.removeItem(reqId, req)
        }
        updated = updated.addXp(110L).withRecomputedPower()
        if (state.inEstate) {
            _uiState.update {
                it.copy(
                    save = updated,
                    heldItemId = itemId,
                    activePanel = ActivePanel.NONE,
                    popups = it.popups + createPopup("${def.name} Siap Dipasang!", state.playerX, state.playerY - 46f, def.colorHex)
                )
            }
            showBanner("${def.name} siap dipasang! Jalan ke lokasi di Wilayahku lalu tekan A untuk menaruhnya.")
        } else {
            _uiState.update {
                it.copy(
                    save = updated,
                    popups = it.popups + createPopup("${def.name} Masuk Tas!", state.playerX, state.playerY - 46f, def.colorHex)
                )
            }
            showBanner("${def.name} masuk ke Tas! Masuk ke Wilayahku lalu pilih di Tas untuk menaruhnya.")
        }
        saveImmediately()
    }

    fun upgradeTool(toolKey: String) {
        val save = _uiState.value.save
        val currentLv = when (toolKey) {
            "axe" -> save.axeLevel.toInt()
            "pickaxe" -> save.pickaxeLevel.toInt()
            "rod" -> save.rodLevel.toInt()
            "sword" -> save.swordLevel.toInt()
            else -> return
        }
        val cost = GameCatalog.toolUpgradeCost(currentLv)
        if (cost == null) {
            showBanner("Alat/Senjata sudah level maksimal!")
            return
        }
        val (goldReq, resReq) = cost
        if (save.gold < goldReq) {
            showBanner("Butuh $goldReq Emas untuk upgrade.")
            return
        }
        for ((itemId, req) in resReq) {
            if (save.countOf(itemId) < req) {
                showBanner("Bahan kurang: butuh $req ${GameCatalog.itemById[itemId]?.name ?: itemId}.")
                return
            }
        }
        var updated = save.copy(gold = save.gold - goldReq)
        for ((itemId, req) in resReq) updated = updated.removeItem(itemId, req)
        updated = when (toolKey) {
            "axe" -> updated.copy(axeLevel = (currentLv + 1).toLong())
            "pickaxe" -> updated.copy(pickaxeLevel = (currentLv + 1).toLong())
            "rod" -> updated.copy(rodLevel = (currentLv + 1).toLong())
            else -> updated.copy(swordLevel = (currentLv + 1).toLong())
        }.addXp(55L).withRecomputedPower()
        val newMaxHp = computeMaxHp(updated)
        _uiState.update { it.copy(save = updated, maxPlayerHp = newMaxHp, playerHp = max(it.playerHp, newMaxHp)) }
        val label = if (toolKey == "sword") CombatCatalog.swordName(currentLv + 1) else "Alat Level ${currentLv + 1}"
        showBanner("Upgrade berhasil -> $label!")
        saveImmediately()
    }

    fun buyShopItem(itemId: String, qty: Int = 1) {
        val def = GameCatalog.itemById[itemId] ?: return
        if (def.category == ItemCategory.WEAPON) {
            showBanner("Senjata tidak dijual di toko! Tempa di Bengkel Senjata memakai bahan & koin.")
            return
        }
        val unitPrice = def.buyPrice ?: return
        val total = unitPrice.toLong() * qty
        val save = _uiState.value.save
        if (save.gold < total) {
            showBanner("Emas tidak cukup! Butuh $total Emas.")
            return
        }
        val updated = save.copy(gold = save.gold - total).addItem(itemId, qty).withRecomputedPower()
        val nextSeed = if (def.category == ItemCategory.SEED) itemId else _uiState.value.selectedSeedId
        val nextHeld = when (def.category) {
            ItemCategory.SEED, ItemCategory.ESTATE, ItemCategory.FURNITURE -> itemId
            else -> _uiState.value.heldItemId
        }
        val nextWeapon = if (def.category == ItemCategory.WEAPON) itemId else _uiState.value.equippedWeaponId
        emitSfx(if (def.category == ItemCategory.WEAPON) SfxType.SWORD else SfxType.COIN, volume = 0.75f)
        _uiState.update {
            it.copy(
                save = updated,
                selectedSeedId = nextSeed,
                heldItemId = if (def.category == ItemCategory.WEAPON) null else nextHeld,
                equippedWeaponId = nextWeapon
            )
        }
        val extraMsg = when (def.category) {
            ItemCategory.SEED -> " & langsung dibawa untuk ditanam!"
            ItemCategory.ESTATE -> " & siap ditaruh! Tutup toko, jalan ke area kosong Wilayahku lalu tekan A!"
            ItemCategory.WEAPON -> " & langsung dipakai karakter!"
            else -> " (Stok Toko: ∞)."
        }
        showBanner("Membeli $qty ${def.name}$extraMsg")
        saveImmediately()
    }

    fun selectItemFromBag(itemId: String) {
        val state = _uiState.value
        val def = GameCatalog.itemById[itemId] ?: return
        if (state.save.countOf(itemId) <= 0) return
        when (def.category) {
            ItemCategory.WEAPON -> {
                emitSfx(SfxType.SWORD, volume = 0.78f)
                _uiState.update { it.copy(equippedWeaponId = itemId, heldItemId = null) }
                showBanner("Senjata aktif: ${def.name} (+${def.powerValue / 4} Serangan)!")
            }
            ItemCategory.SEED -> {
                emitSfx(SfxType.UI_CLICK, volume = 0.72f)
                _uiState.update { it.copy(heldItemId = itemId, selectedSeedId = itemId) }
                showBanner("Membawa ${def.name} — tekan A di tanah pertanian untuk menanam!")
            }
            ItemCategory.ESTATE -> {
                emitSfx(SfxType.UI_CLICK, volume = 0.74f)
                _uiState.update {
                    it.copy(
                        heldItemId = itemId,
                        activePanel = if (it.inEstate) ActivePanel.NONE else it.activePanel
                    )
                }
                showBanner(
                    if (state.inEstate) "Mode Pasang: ${def.name} — jalan bebas di Wilayahku lalu tekan A untuk menaruh!"
                    else "Membawa ${def.name} — masuk ke Wilayahku lalu tekan A untuk menaruh!"
                )
            }
            else -> {
                emitSfx(SfxType.UI_CLICK, volume = 0.70f)
                _uiState.update { it.copy(heldItemId = itemId) }
                showBanner("Karakter membawa ${def.name}.")
            }
        }
    }

    fun clearHeldItem() {
        if (_uiState.value.heldItemId == null) return
        emitSfx(SfxType.UI_CLICK, volume = 0.65f)
        _uiState.update { it.copy(heldItemId = null) }
        showBanner("Barang disimpan kembali ke tas.")
    }

    fun discardItem(itemId: String, qty: Int = 1) {
        val state = _uiState.value
        val def = GameCatalog.itemById[itemId] ?: return
        val available = state.save.countOf(itemId)
        if (available <= 0) return
        val toRemove = qty.coerceIn(1, available)
        val updated = state.save.removeItem(itemId, toRemove).withRecomputedPower()
        val left = updated.countOf(itemId)
        emitSfx(SfxType.UI_CLICK, volume = 0.60f)
        _uiState.update {
            it.copy(
                save = updated,
                heldItemId = if (left == 0 && it.heldItemId == itemId) null else it.heldItemId,
                equippedWeaponId = if (left == 0 && it.equippedWeaponId == itemId) null else it.equippedWeaponId
            )
        }
        showBanner("Membuang $toRemove ${def.name} dari tas.")
        saveImmediately()
    }

    fun buyAnimal(animalType: String) {
        val def = GameCatalog.animalByType[animalType] ?: return
        val save = _uiState.value.save
        if (!save.estateUnlocked) {
            showBanner("Beli Wilayahku terlebih dahulu untuk berternak!")
            return
        }
        val reqPenType = GameCatalog.requiredPenTypeForAnimal(animalType)
        val matchingPens = save.pasturePens.filter { it.penType == reqPenType }
        if (matchingPens.isEmpty()) {
            showBanner("Beli & taruh ${GameCatalog.penLabel(reqPenType)} di Wilayahku dulu!")
            return
        }
        if (save.gold < def.buyPrice) {
            showBanner("Emas tidak cukup! Butuh ${def.buyPrice} Emas.")
            return
        }
        val penCap = GameCatalog.penCapacity(reqPenType)
        val chosenPen = matchingPens.firstOrNull { pen ->
            val inPen = save.animals.filter { it.penId == pen.penId }
            when (animalType) {
                "sheep" -> inPen.count { it.animalType == "sheep" } < 4 && inPen.size < penCap
                "sheep_black" -> inPen.count { it.animalType == "sheep_black" } < 4 && inPen.size < penCap
                else -> inPen.size < penCap
            }
        }
        if (chosenPen == null) {
            val msg = when (animalType) {
                "sheep" -> "Kandang Domba penuh untuk Domba Putih (maks 4 putih + 4 hitam per kandang)!"
                "sheep_black" -> "Kandang Domba penuh untuk Domba Hitam (maks 4 putih + 4 hitam per kandang)!"
                else -> "${GameCatalog.penLabel(reqPenType)} penuh (maks $penCap ekor per kandang)! Taruh kandang baru."
            }
            showBanner(msg)
            return
        }

        val names = listOf("Milo", "Bubu", "Sora", "Kiko", "Nala", "Lulu", "Toby", "Bima", "Ciko", "Momo")
        val newAnimal = LivestockState(
            animalId = "anim_${System.currentTimeMillis()}_${save.animals.size}",
            animalType = animalType,
            name = names[save.animals.size % names.size],
            readyAtMs = 0L,
            penId = chosenPen.penId
        )
        val updated = save.copy(
            gold = save.gold - def.buyPrice,
            animals = save.animals + newAnimal
        ).addXp(30L).withRecomputedPower()
        val newPos = buildAnimalWorldPositions(updated.animals, updated.pasturePens)
        emitSfx(SfxType.COIN, volume = 0.78f)
        _uiState.update { it.copy(save = updated, animalPositions = newPos) }
        showBanner("${def.name} (${newAnimal.name}) masuk ke ${GameCatalog.penLabel(reqPenType)}!")
        saveImmediately()
    }

    fun sellItemToNpc(itemId: String, qty: Int = 1) {
        val def = GameCatalog.itemById[itemId] ?: return
        val save = _uiState.value.save
        val available = save.countOf(itemId)
        val actualQty = min(available, qty)
        if (actualQty <= 0) return
        val earned = def.sellPrice.toLong() * actualQty
        val updated = save.removeItem(itemId, actualQty)
            .copy(gold = save.gold + earned)
            .withRecomputedPower()
        _uiState.update { it.copy(save = updated) }
        showBanner("Terjual $actualQty ${def.name} (+$earned Emas).")
        scheduleCloudSave()
    }

    fun eatItem(itemId: String) {
        val def = GameCatalog.itemById[itemId] ?: return
        val isHpPotion = itemId == "health_potion" || itemId == "health_potion_mid" || itemId == "health_potion_high"
        val isMpPotion = itemId == "mana_potion" || itemId == "mana_potion_mid" || itemId == "mana_potion_high"
        if (def.energyRestore <= 0 && !isHpPotion && !isMpPotion) return
        val state = _uiState.value
        val save = state.save
        if (save.countOf(itemId) <= 0) return

        // HP hanya dipulihkan oleh Potion HP (Dasar/Menengah/Tinggi) & Eliksir Pahlawan!
        // MP dipulihkan oleh Potion MP (Dasar/Menengah/Tinggi) & Eliksir/makanan tertentu!
        val isHeroElixir = itemId == "hero_elixir"
        val staRestore = if (isHpPotion || isMpPotion) 0 else def.energyRestore
        val hpRestore = when (itemId) {
            "health_potion" -> 120
            "health_potion_mid" -> 300
            "health_potion_high" -> 750
            "hero_elixir" -> state.maxPlayerHp
            else -> 0
        }
        val mpRestore = when (itemId) {
            "mana_potion" -> 35
            "mana_potion_mid" -> 80
            "mana_potion_high" -> 180
            "hero_elixir", "starfruit_elixir" -> state.maxPlayerMp
            "grape_wine" -> 50
            "royal_feast" -> 40
            "tropical_smoothie" -> 35
            "strawberry_cake" -> 25
            "mushroom_stew" -> 20
            else -> 0
        }

        val newEnergy = (save.energy + staRestore).coerceAtMost(save.maxEnergy)
        val nextHp = (state.playerHp + hpRestore).coerceAtMost(state.maxPlayerHp)
        val nextMp = (state.playerMp + mpRestore).coerceAtMost(state.maxPlayerMp)
        val buffDef = GameCatalog.foodBuffById[itemId]
        val nextBuff = if (buffDef != null) {
            emitSfx(SfxType.MAGIC, volume = 0.80f)
            ActiveBuffState(
                label = buffDef.label,
                atkBonusPercent = buffDef.atkBonusPercent,
                speedBonusPercent = buffDef.speedBonusPercent,
                defBonusPercent = buffDef.defBonusPercent,
                remainingSec = buffDef.durationSec.toFloat()
            )
        } else {
            emitSfx(SfxType.UI_CLICK, volume = 0.65f)
            state.activeBuff
        }
        val updated = save.removeItem(itemId, 1).copy(energy = newEnergy).withRecomputedPower()
        val popupParts = mutableListOf<String>()
        if (hpRestore > 0) popupParts += "+$hpRestore HP"
        if (mpRestore > 0) popupParts += "+$mpRestore MP"
        if (staRestore > 0) popupParts += "+$staRestore STA"
        val popupColor = when {
            hpRestore > 0 -> 0xFFFF6B6B
            mpRestore > 0 -> 0xFF4FC3F7
            else -> 0xFFFFD54F
        }
        val extraPopups = mutableListOf(
            createPopup(popupParts.joinToString(" • "), state.playerX, state.playerY - 40f, popupColor)
        )
        if (buffDef != null) {
            extraPopups += createPopup("BUFF: ${buffDef.label}!", state.playerX, state.playerY - 68f, 0xFFF2C14E)
            showBanner("Buff Aktif (${buffDef.durationSec / 60} mnt): ${buffDef.label}!")
        } else if (isHpPotion) {
            showBanner("${def.name} diminum! +$hpRestore HP.")
        } else if (isMpPotion) {
            showBanner("${def.name} diminum! +$mpRestore MP.")
        }
        _uiState.update {
            it.copy(
                save = updated,
                playerHp = nextHp,
                playerMp = nextMp,
                activeBuff = nextBuff,
                popups = it.popups + extraPopups
            )
        }
        scheduleCloudSave()
    }

    fun forgeWeapon(weaponId: String) {
        val recipe = GameCatalog.weaponForgeById[weaponId] ?: return
        val itemDef = GameCatalog.itemById[weaponId] ?: return
        val save = _uiState.value.save
        if (save.gold < recipe.goldCost) {
            showBanner("Emas tidak cukup! Butuh ${recipe.goldCost} Emas untuk menempa ${itemDef.name}.")
            return
        }
        for ((reqId, reqQty) in recipe.ingredients) {
            if (save.countOf(reqId) < reqQty) {
                val reqName = GameCatalog.itemById[reqId]?.name ?: reqId
                showBanner("Bahan kurang: butuh ${reqQty}x $reqName untuk menempa ${itemDef.name}.")
                return
            }
        }
        var updated = save.copy(gold = save.gold - recipe.goldCost)
        for ((reqId, reqQty) in recipe.ingredients) {
            updated = updated.removeItem(reqId, reqQty)
        }
        updated = updated
            .addItem(weaponId, 1)
            .addXp(recipe.xpReward)
            .withRecomputedPower()
        emitSfx(SfxType.SWORD, volume = 0.85f)
        emitSfx(SfxType.LEVELUP, volume = 0.78f)
        _uiState.update {
            it.copy(
                save = updated,
                heldItemId = null,
                equippedWeaponId = weaponId,
                popups = it.popups + createPopup("TEMPA: ${itemDef.name}!", it.playerX, it.playerY - 52f, itemDef.accentHex)
            )
        }
        showBanner("Berhasil menempa ${itemDef.name} & langsung dipakai! (+${recipe.xpReward} XP)")
        saveImmediately()
    }

    fun craftRecipe(recipeId: String) {
        val recipe = GameCatalog.craftRecipes.firstOrNull { it.id == recipeId } ?: return
        val state = _uiState.value
        val save = state.save
        if (state.activeCooking.size >= 3) {
            showBanner("Tungku dapur penuh (maks 3 masakan bersamaan)! Tunggu salah satu matang.")
            return
        }
        for ((reqId, reqQty) in recipe.ingredients) {
            if (save.countOf(reqId) < reqQty) {
                showBanner("Bahan kurang untuk memasak ${GameCatalog.itemById[recipe.outputItemId]?.name}.")
                return
            }
        }
        var updated = save
        for ((reqId, reqQty) in recipe.ingredients) {
            updated = updated.removeItem(reqId, reqQty)
        }
        updated = updated.withRecomputedPower()
        val nowMs = System.currentTimeMillis()
        val job = CookingJob(
            jobId = cookJobIdCounter++,
            recipeId = recipe.id,
            outputItemId = recipe.outputItemId,
            outputQty = recipe.outputQty,
            xpReward = recipe.xpReward,
            finishAtMs = nowMs + recipe.cookSeconds * 1000L,
            totalSec = recipe.cookSeconds
        )
        val mins = recipe.cookSeconds / 60
        val secs = recipe.cookSeconds % 60
        val timeText = if (secs == 0) "$mins mnt" else "$mins mnt $secs dtk"
        val dishName = GameCatalog.itemById[recipe.outputItemId]?.name ?: recipe.outputItemId
        emitSfx(SfxType.BUILD, volume = 0.72f)
        _uiState.update {
            it.copy(
                save = updated,
                activeCooking = it.activeCooking + job
            )
        }
        showBanner("Memasak ${recipe.outputQty}x $dishName... Matang dalam $timeText!")
        saveImmediately()
    }

    private var workshopJobIdCounter = 1L

    fun processWorkshopRecipe(recipeId: String, times: Int = 1) {
        val isStone = GameCatalog.stoneWorkshopRecipes.any { it.id == recipeId }
        val recipe = (GameCatalog.stoneWorkshopRecipes + GameCatalog.woodWorkshopRecipes)
            .firstOrNull { it.id == recipeId } ?: return
        val workshopId = if (isStone) "stone_workshop" else "wood_workshop"
        val state = _uiState.value
        val save = state.save
        val maxCraftable = recipe.ingredients.entries.minOfOrNull { (reqId, reqQty) ->
            if (reqQty <= 0) 0 else (save.countOf(reqId) / reqQty.toLong()).toInt()
        } ?: 0
        val outDef = GameCatalog.itemById[recipe.outputItemId]
        val outName = outDef?.name ?: recipe.outputItemId
        if (maxCraftable <= 0) {
            val missing = recipe.ingredients.entries.firstOrNull { (reqId, reqQty) ->
                save.countOf(reqId) < reqQty
            }
            val missingName = missing?.let { GameCatalog.itemById[it.key]?.name ?: it.key } ?: "bahan"
            showBanner("Bahan kurang! Butuh ${missing?.value ?: 1} $missingName untuk mengolah $outName.")
            return
        }
        val count = times.coerceIn(1, maxCraftable)
        var updated = save
        for ((reqId, reqQty) in recipe.ingredients) {
            updated = updated.removeItem(reqId, reqQty * count)
        }
        updated = updated.withRecomputedPower()
        val totalOut = recipe.outputQty * count
        val totalXp = recipe.xpReward.toLong() * count
        val perUnitSec = recipe.cookSeconds.coerceAtLeast(30)
        val totalSec = perUnitSec * count
        val nowMs = System.currentTimeMillis()
        val job = WorkshopJob(
            jobId = workshopJobIdCounter++,
            workshopId = workshopId,
            recipeId = recipe.id,
            outputItemId = recipe.outputItemId,
            outputQty = totalOut,
            batchCount = count,
            xpReward = totalXp,
            finishAtMs = nowMs + totalSec * 1000L,
            totalSec = totalSec
        )
        val mins = totalSec / 60
        val secs = totalSec % 60
        val timeText = when {
            mins <= 0 -> "$secs dtk"
            secs == 0 -> "$mins mnt"
            else -> "$mins mnt $secs dtk"
        }
        emitSfx(SfxType.BUILD, volume = 0.85f)
        _uiState.update {
            it.copy(
                save = updated,
                activeWorkshopJobs = it.activeWorkshopJobs + job,
                popups = it.popups + createPopup(
                    "Olah ${totalOut}x $outName ($timeText)",
                    state.playerX,
                    state.playerY - 46f,
                    outDef?.accentHex ?: 0xFFF2C14E,
                    iconItemId = recipe.outputItemId
                )
            )
        }
        showBanner("Tukang mulai mengolah ${totalOut}x $outName... Selesai dalam $timeText!")
        saveImmediately()
    }

    // --- QUESTS & NPC SOCIAL ---

    fun questCurrentProgress(questId: String): Int {
        val q = GameCatalog.quests.firstOrNull { it.id == questId } ?: return 0
        val save = _uiState.value.save
        return if (q.statKey == "house_level") save.houseLevel.toInt()
        else (save.questProgress[q.statKey] ?: 0L).toInt()
    }

    fun claimQuest(questId: String) {
        val q = GameCatalog.quests.firstOrNull { it.id == questId } ?: return
        val save = _uiState.value.save
        if (save.claimedQuests.contains(questId)) return
        if (questCurrentProgress(questId) < q.target) return

        var updated = save.copy(
            gold = save.gold + q.goldReward,
            claimedQuests = save.claimedQuests + questId
        ).addXp(q.xpReward.toLong())
        q.itemReward?.let { (itemId, qty) ->
            updated = updated.addItem(itemId, qty)
        }
        updated = updated.withRecomputedPower()
        _uiState.update { it.copy(save = updated) }
        showBanner("Misi selesai! +${q.goldReward} Emas & +${q.powerBonus} Kekuasaan!")
        saveImmediately()
    }

    fun claimDailyLoginReward() {
        val save = _uiState.value.save
        if (!com.example.data.RetentionCatalog.canClaimDailyLogin(save)) {
            showBanner("Hadiah login hari ini sudah kamu klaim! Kembali lagi besok.")
            return
        }
        val dayNum = com.example.data.RetentionCatalog.nextLoginDay(save)
        val reward = com.example.data.RetentionCatalog.loginRewards.firstOrNull { it.day == dayNum }
            ?: com.example.data.RetentionCatalog.loginRewards.first()
        val today = com.example.data.RetentionCatalog.todayKey()
        val newProgress = save.questProgress + mapOf(
            com.example.data.RetentionCatalog.KEY_LOGIN_STREAK to dayNum.toLong(),
            com.example.data.RetentionCatalog.KEY_LOGIN_CLAIMED_DAY to today
        )
        val updated = save.copy(
            gold = save.gold + reward.goldReward,
            questProgress = newProgress
        ).addItem(reward.itemId, reward.itemQty).addXp(reward.xpReward).withRecomputedPower()
        val itemName = GameCatalog.itemById[reward.itemId]?.name ?: reward.itemId
        emitSfx(SfxType.LEVELUP, volume = 0.85f)
        _uiState.update {
            it.copy(
                save = updated,
                popups = it.popups + createPopup("Login Hari $dayNum! +${reward.goldReward}G", it.playerX, it.playerY - 58f, 0xFFF2C14E)
            )
        }
        showBanner("Hadiah Login Hari $dayNum diklaim: +${reward.goldReward}G, +${reward.xpReward} XP, +${reward.itemQty} $itemName!")
        saveImmediately()
    }

    fun equipAchievementTitle(titleIndex: Int) {
        val save = _uiState.value.save
        val def = com.example.data.RetentionCatalog.achievementTitles.firstOrNull { it.index == titleIndex } ?: return
        if (!def.isUnlocked(save)) {
            showBanner("Gelar '${def.title}' belum terbuka! Syarat: ${def.requirementText}")
            return
        }
        val updated = save.copy(
            questProgress = save.questProgress + (com.example.data.RetentionCatalog.KEY_EQUIPPED_TITLE_IDX to titleIndex.toLong())
        )
        emitSfx(SfxType.UI_CLICK, volume = 0.75f)
        _uiState.update { it.copy(save = updated) }
        val activeName = updated.activeDisplayTitle
        showBanner("Gelar aktif diubah menjadi: $activeName")
        saveImmediately()
    }

    fun sendQuickEmote(emote: com.example.data.QuickEmoteDef) {
        val label = "${emote.badge} ${emote.text}"
        val nowMs = System.currentTimeMillis()
        multiplayerClient.sendEmote(label)
        emitSfx(SfxType.UI_CLICK, volume = 0.65f)
        _uiState.update { state ->
            state.copy(
                emoteBubbles = state.emoteBubbles + (currentUserId to ActiveEmoteBubble(
                    uid = currentUserId,
                    text = label,
                    expiresAtMs = nowMs + 4200L
                ))
            )
        }
    }

    fun greetPlayer(targetName: String) {
        val cleanTarget = targetName.trim().take(18)
        val label = "👋 Halo $cleanTarget!"
        val nowMs = System.currentTimeMillis()
        multiplayerClient.sendEmote(label)
        emitSfx(SfxType.UI_CLICK, volume = 0.65f)
        _uiState.update { state ->
            state.copy(
                emoteBubbles = state.emoteBubbles + (currentUserId to ActiveEmoteBubble(
                    uid = currentUserId,
                    text = label,
                    expiresAtMs = nowMs + 4200L
                ))
            )
        }
        showBanner("Menyapa $cleanTarget!")
    }

    // --- P2P INTERACTIONS: FRIEND, DIRECT TRADE, PRIVATE CHAT, LIVE PARTY & SHARED REWARDS ---

    private fun effectivePartyDamageBonusPercent(): Int =
        maxOf(currentParty()?.damageBonusPercent ?: 0, mpLiveParty.value.damageBonusPercent)

    private fun sharePartyRewardIfActive(source: String, totalXp: Long, items: Map<String, Int>): Long {
        val liveParty = mpLiveParty.value
        if (!liveParty.isActive) return totalXp
        val partySize = liveParty.members.size.coerceAtLeast(2)
        val sharedXp = (totalXp / partySize).coerceAtLeast(if (totalXp > 0L) 1L else 0L)
        multiplayerClient.sendPartyReward(source, sharedXp, items)
        return sharedXp
    }

    fun requestFriend(targetUid: String) {
        if (targetUid.isBlank() || targetUid == currentUserId) return
        if (_friends.value.containsKey(targetUid)) {
            showBanner("Pemain ini sudah ada di daftar temanmu.")
            return
        }
        multiplayerClient.sendFriendRequest(targetUid)
        emitSfx(SfxType.UI_CLICK, volume = 0.65f)
    }

    fun requestDirectTrade(targetUid: String) {
        if (targetUid.isBlank() || targetUid == currentUserId) return
        if (_activeTrade.value != null) {
            showBanner("Selesaikan sesi Trade yang sedang berjalan terlebih dahulu.")
            return
        }
        multiplayerClient.sendTradeRequest(targetUid)
        emitSfx(SfxType.UI_CLICK, volume = 0.65f)
    }

    fun inviteToLiveParty(targetUid: String) {
        if (targetUid.isBlank() || targetUid == currentUserId) return
        multiplayerClient.sendPartyInvite(targetUid)
        emitSfx(SfxType.UI_CLICK, volume = 0.65f)
    }

    fun leaveLiveParty() {
        multiplayerClient.sendPartyLeave()
        emitSfx(SfxType.UI_CLICK, volume = 0.6f)
        showBanner("Kamu keluar dari Party.")
    }

    fun respondToIncomingPrompt(accept: Boolean) {
        val prompt = _incomingPrompt.value ?: return
        _incomingPrompt.value = if (incomingPromptQueue.isNotEmpty()) incomingPromptQueue.removeFirst() else null
        emitSfx(SfxType.UI_CLICK, volume = 0.72f)
        when (prompt.kind) {
            com.example.data.P2pPromptKind.TRADE -> {
                multiplayerClient.sendTradeResponse(prompt.fromUid, accept)
                if (!accept) showBanner("Kamu menolak permintaan Trade dari ${prompt.fromName}.")
            }
            com.example.data.P2pPromptKind.PARTY -> {
                multiplayerClient.sendPartyResponse(prompt.fromUid, accept)
                if (accept) {
                    showBanner("Bergabung ke Party bersama ${prompt.fromName}!")
                } else {
                    showBanner("Kamu menolak undangan Party dari ${prompt.fromName}.")
                }
            }
            com.example.data.P2pPromptKind.FRIEND -> {
                multiplayerClient.sendFriendResponse(prompt.fromUid, prompt.fromName, accept)
                if (!accept) showBanner("Kamu menolak permintaan teman dari ${prompt.fromName}.")
            }
        }
    }

    fun openPrivateChat(partnerUid: String, partnerName: String) {
        if (partnerUid.isBlank() || partnerUid == currentUserId) return
        _activePrivateChatPartner.value = partnerUid to partnerName
        _unreadDmUids.value = _unreadDmUids.value - partnerUid
        emitSfx(SfxType.UI_CLICK, volume = 0.6f)
    }

    fun closePrivateChat() {
        _activePrivateChatPartner.value = null
    }

    fun sendPrivateMessage(rawText: String) {
        val partner = _activePrivateChatPartner.value ?: return
        sendPrivateMessageTo(partner.first, rawText)
    }

    fun sendPrivateMessageTo(partnerUid: String, rawText: String) {
        if (partnerUid.isBlank() || partnerUid == currentUserId) return
        val clean = rawText.trim().take(180)
        if (clean.isEmpty()) return
        multiplayerClient.sendPrivateChat(partnerUid, clean)
        emitSfx(SfxType.UI_CLICK, volume = 0.55f)
    }

    fun markPrivateChatRead(partnerUid: String) {
        if (partnerUid.isBlank()) return
        _unreadDmUids.value = _unreadDmUids.value - partnerUid
    }

    fun updateDirectTradeOffer(gold: Long, items: Map<String, Int>) {
        val trade = _activeTrade.value ?: return
        val save = _uiState.value.save
        val safeGold = gold.coerceIn(0L, save.gold)
        val safeItems = LinkedHashMap<String, Int>()
        items.forEach { (id, qty) ->
            val maxOwned = save.countOf(id)
            val clamped = qty.coerceIn(0, maxOwned)
            if (clamped > 0) safeItems[id] = clamped
        }
        multiplayerClient.sendTradeOffer(trade.tradeId, safeGold, safeItems)
    }

    fun toggleDirectTradeReady() {
        val trade = _activeTrade.value ?: return
        multiplayerClient.sendTradeReady(trade.tradeId, !trade.myReady)
        emitSfx(SfxType.UI_CLICK, volume = 0.7f)
    }

    fun cancelDirectTrade() {
        val trade = _activeTrade.value ?: return
        multiplayerClient.sendTradeCancel(trade.tradeId)
        _activeTrade.value = null
    }

    fun talkToNpc(npcId: String) {
        val npc = GameCatalog.npcs.firstOrNull { it.id == npcId } ?: return
        val save = _uiState.value.save
        val curAff = save.npcAffinity[npcId] ?: 0L
        val updated = save.copy(
            npcAffinity = save.npcAffinity + (npcId to (curAff + 5L).coerceAtMost(500L))
        ).incrementQuest("npc_chats", 1).addXp(8L).withRecomputedPower()
        _uiState.update { it.copy(save = updated) }
        showBanner("Berbincang akrab dengan ${npc.name} (+5 Persahabatan)!")
        scheduleCloudSave()
    }

    fun giftNpc(npcId: String) {
        val npc = GameCatalog.npcs.firstOrNull { it.id == npcId } ?: return
        val save = _uiState.value.save
        if (save.countOf(npc.favoriteItemId) <= 0) {
            val favName = GameCatalog.itemById[npc.favoriteItemId]?.name ?: npc.favoriteItemId
            showBanner("Kamu belum memiliki $favName untuk dihadiahkan ke ${npc.name}.")
            return
        }
        val curAff = save.npcAffinity[npcId] ?: 0L
        val updated = save.removeItem(npc.favoriteItemId, 1)
            .copy(npcAffinity = save.npcAffinity + (npcId to (curAff + 25L).coerceAtMost(500L)))
            .incrementQuest("npc_chats", 1)
            .addXp(30L)
            .withRecomputedPower()
        _uiState.update { it.copy(save = updated) }
        showBanner("${npc.name} sangat senang! +25 Persahabatan & +50 Kekuasaan!")
        saveImmediately()
    }

    fun exchangeChristmasGift(rewardItemId: String) {
        if (!ChristmasEvent.isActive()) {
            showBanner("Event Natal telah berakhir pada 3 Januari 2027. Hadiah yang sudah kamu miliki tetap permanen!")
            closePanel()
            return
        }
        val offer = ChristmasEvent.exchangeOffers.firstOrNull { it.rewardItemId == rewardItemId } ?: return
        val state = _uiState.value
        val curGifts = state.save.countOf(ChristmasEvent.GIFT_ITEM_ID)
        if (curGifts < offer.costGifts) {
            showBanner("Kado Natal belum cukup! Butuh ${offer.costGifts} Kado (kamu punya $curGifts).")
            return
        }
        val updated = state.save
            .removeItem(ChristmasEvent.GIFT_ITEM_ID, offer.costGifts)
            .addItem(offer.rewardItemId, 1)
            .withRecomputedPower()
        emitSfx(SfxType.LEVELUP, volume = 0.9f)
        _uiState.update {
            it.copy(
                save = updated,
                popups = it.popups + createPopup(
                    "HADIAH NATAL! ${offer.title}",
                    it.playerX,
                    it.playerY - 56f,
                    0xFFFFD54F,
                    iconItemId = offer.rewardItemId
                )
            )
        }
        showBanner("Selamat! Kamu menukar ${offer.costGifts} Kado Natal dan mendapatkan ${offer.title} (Permanen)!")
        saveImmediately()
    }

    // --- PLAYER-TO-PLAYER TRADE MARKETPLACE ---

    fun createPlayerTrade(itemId: String, quantity: Int, priceGold: Int) {
        val save = _uiState.value.save
        if (quantity !in 1..999 || priceGold !in 1..999999) {
            showBanner("Jumlah (1-999) atau harga emas tidak valid.")
            return
        }
        if (save.countOf(itemId) < quantity) {
            showBanner("Stok barang di tas tidak mencukupi.")
            return
        }
        if (!inFlightCloudActions.add("create_trade")) return
        viewModelScope.launch {
            try {
                val res = repository.createTradeListing(save.displayName, itemId, quantity, priceGold)
                res.fold(
                    onSuccess = {
                        val updated = _uiState.value.save
                            .removeItem(itemId, quantity)
                            .incrementQuest("trades_done", 1)
                            .withRecomputedPower()
                        _uiState.update { it.copy(save = updated) }
                        saveImmediately()
                        showBanner("Dagangan berhasil dipasang di Pasar Pemain!")
                    },
                    onFailure = { err ->
                        showBanner("Gagal memasang dagangan: ${err.localizedMessage ?: "Coba lagi"}")
                    }
                )
            } finally {
                inFlightCloudActions.remove("create_trade")
            }
        }
    }

    fun buyPlayerTrade(listing: TradeListing) {
        val save = _uiState.value.save
        if (listing.sellerId == currentUserId) {
            showBanner("Ini dagangan milikmu sendiri.")
            return
        }
        if (save.gold < listing.priceGold) {
            showBanner("Emas tidak cukup! Butuh ${listing.priceGold} Emas.")
            return
        }
        val key = "buy_trade_${listing.id}"
        if (!inFlightCloudActions.add(key)) return
        viewModelScope.launch {
            try {
                val res = repository.buyTradeListing(listing.id, save.displayName)
                res.fold(
                    onSuccess = { bought ->
                        val updated = _uiState.value.save
                            .copy(gold = (_uiState.value.save.gold - bought.priceGold).coerceAtLeast(0L))
                            .addItem(bought.itemId, bought.quantity.toInt())
                            .incrementQuest("trades_done", 1)
                            .addXp(25L)
                            .withRecomputedPower()
                        _uiState.update { it.copy(save = updated) }
                        saveImmediately()
                        val itemName = GameCatalog.itemById[bought.itemId]?.name ?: bought.itemId
                        showBanner("Trade sukses! Menerima ${bought.quantity} $itemName dari ${bought.sellerName}.")
                    },
                    onFailure = { err ->
                        showBanner(err.localizedMessage ?: "Gagal membeli dagangan.")
                    }
                )
            } finally {
                inFlightCloudActions.remove(key)
            }
        }
    }

    fun cancelPlayerTrade(listing: TradeListing) {
        if (listing.sellerId != currentUserId || listing.status != "OPEN") return
        val key = "cancel_trade_${listing.id}"
        if (!inFlightCloudActions.add(key)) return
        viewModelScope.launch {
            try {
                val res = repository.cancelTradeListing(listing.id)
                res.fold(
                    onSuccess = {
                        val updated = _uiState.value.save
                            .addItem(listing.itemId, listing.quantity.toInt())
                            .withRecomputedPower()
                        _uiState.update { it.copy(save = updated) }
                        saveImmediately()
                        showBanner("Dagangan dibatalkan, barang kembali ke tas.")
                    },
                    onFailure = { err ->
                        showBanner(err.localizedMessage ?: "Gagal membatalkan dagangan.")
                    }
                )
            } finally {
                inFlightCloudActions.remove(key)
            }
        }
    }

    fun claimPlayerTradeGold(listing: TradeListing) {
        if (listing.sellerId != currentUserId || listing.status != "SOLD" || listing.sellerClaimed) return
        val key = "claim_trade_${listing.id}"
        if (!inFlightCloudActions.add(key)) return
        viewModelScope.launch {
            try {
                val res = repository.claimTradeProceeds(listing.id)
                res.fold(
                    onSuccess = {
                        val updated = _uiState.value.save
                            .copy(gold = _uiState.value.save.gold + listing.priceGold)
                            .addXp(20L)
                            .withRecomputedPower()
                        _uiState.update { it.copy(save = updated) }
                        saveImmediately()
                        showBanner("Berhasil mengklaim +${listing.priceGold} Emas hasil trade!")
                    },
                    onFailure = { err ->
                        showBanner(err.localizedMessage ?: "Gagal klaim emas.")
                    }
                )
            } finally {
                inFlightCloudActions.remove(key)
            }
        }
    }

    // --- VILLAGE SOCIAL CHAT & RULER NAME ---

    fun sendChatMessage(rawText: String) {
        val text = rawText.trim()
        if (text.isEmpty()) return
        val save = _uiState.value.save
        val nowMs = System.currentTimeMillis()
        // Tampilkan chat di atas kepala player lokal selama 4 detik & siarkan ke pemain lain di peta
        multiplayerClient.sendChat(text)
        val localMsg = VillageMessage(
            id = "local_${currentUserId}_${nowMs}",
            senderId = currentUserId,
            senderName = save.displayName,
            senderTitle = save.sovereignTitle,
            channel = "valley_plaza",
            text = text,
            createdAt = com.google.firebase.Timestamp(nowMs / 1000L, ((nowMs % 1000L) * 1_000_000L).toInt())
        )
        _liveWsChatMessages.update { prev -> (listOf(localMsg) + prev).take(40) }
        _uiState.update { state ->
            state.copy(
                emoteBubbles = state.emoteBubbles + (currentUserId to ActiveEmoteBubble(
                    uid = currentUserId,
                    text = text,
                    expiresAtMs = nowMs + 4000L
                ))
            )
        }
        viewModelScope.launch {
            val res = repository.sendVillageMessage(save.displayName, save.sovereignTitle, text)
            res.fold(
                onSuccess = {
                    val updated = _uiState.value.save
                        .incrementQuest("npc_chats", 1)
                        .withRecomputedPower()
                    _uiState.update { it.copy(save = updated) }
                    scheduleCloudSave()
                },
                onFailure = { err ->
                    showBanner(err.localizedMessage ?: "Gagal mengirim pesan.")
                }
            )
        }
    }

    fun deleteChatMessage(messageId: String) {
        _liveWsChatMessages.update { prev -> prev.filterNot { it.id == messageId } }
        if (messageId.startsWith("local_") || messageId.startsWith("ws_")) return
        viewModelScope.launch {
            repository.deleteVillageMessage(messageId)
        }
    }

    fun updateDisplayName(newName: String) {
        val cleaned = newName.trim().take(30)
        if (cleaned.length < 2) {
            showBanner("Nama minimal 2 karakter.")
            return
        }
        val updated = _uiState.value.save.copy(displayName = cleaned)
        _uiState.update { it.copy(save = updated) }
        multiplayerClient.updateDisplayName(cleaned)
        saveImmediately()
        showBanner("Nama penguasa diperbarui menjadi $cleaned!")
    }

    // --- CHARACTER CREATION & TIER COSTUME STUDIO ---

    fun completeCharacterCreation(rawName: String) {
        val cleaned = rawName.trim().take(24)
        if (cleaned.length < 2) {
            showBanner("Nama karakter minimal 2 huruf!")
            return
        }
        val save = _uiState.value.save
        val updated = save.copy(
            displayName = cleaned,
            appearance = save.appearance.copy(
                equippedTier = 1,
                characterCreated = true
            )
        )
        _uiState.update {
            it.copy(
                save = updated,
                equippedWeaponId = resolveEquippedWeapon(it.equippedWeaponId, updated)
            )
        }
        multiplayerClient.updateDisplayName(cleaned)
        saveImmediately()
        showBanner("Selamat datang di Lembah Agung, $cleaned!")
    }

    fun selectCharacterTier(tier: Int) {
        val save = _uiState.value.save
        val tierDef = com.example.data.CharacterTiers.byTier(tier)
        if (!com.example.data.CharacterTiers.isUnlocked(tier, save.level)) {
            showBanner("Butuh Level ${tierDef.minLevel} untuk membuka ${tierDef.name}!")
            return
        }
        val updated = save.copy(
            appearance = save.appearance.copy(equippedTier = tierDef.tier)
        )
        val newMaxHp = computeMaxHp(updated)
        _uiState.update {
            it.copy(
                save = updated,
                maxPlayerHp = newMaxHp,
                playerHp = it.playerHp.coerceAtMost(newMaxHp),
                popups = it.popups + createPopup("Kostum: ${tierDef.name}", it.playerX, it.playerY - 46f, tierDef.accentHex)
            )
        }
        showBanner("Mengenakan ${tierDef.name}! (+${tierDef.bonusAtk} ATK, +${tierDef.bonusHp} HP)")
        scheduleCloudSave()
    }

    fun setSkinTone(skinId: String) {
        if (!com.example.data.CosmeticCatalog.skinById.containsKey(skinId)) return
        val save = _uiState.value.save
        val updated = save.copy(appearance = save.appearance.copy(skinId = skinId))
        _uiState.update { it.copy(save = updated) }
        scheduleCloudSave()
    }

    fun setHairStyle(styleId: String) {
        if (com.example.data.CosmeticCatalog.hairStyles.none { it.id == styleId }) return
        val save = _uiState.value.save
        val updated = save.copy(appearance = save.appearance.copy(hairStyle = styleId))
        _uiState.update { it.copy(save = updated) }
        scheduleCloudSave()
    }

    fun setHairColor(colorId: String) {
        if (!com.example.data.CosmeticCatalog.hairColorById.containsKey(colorId)) return
        val save = _uiState.value.save
        val updated = save.copy(appearance = save.appearance.copy(hairColor = colorId))
        _uiState.update { it.copy(save = updated) }
        scheduleCloudSave()
    }

    fun equipOrBuyCosmetic(cosmeticId: String) {
        val def = com.example.data.CosmeticCatalog.byId[cosmeticId] ?: return
        val save = _uiState.value.save
        val alreadyOwned = save.ownsCosmetic(cosmeticId)

        var workingSave = save
        if (!alreadyOwned) {
            if (save.gold < def.goldPrice) {
                showBanner("Emas tidak cukup! Butuh ${def.goldPrice} Emas untuk ${def.name}.")
                return
            }
            workingSave = save.copy(
                gold = save.gold - def.goldPrice,
                ownedCosmetics = (save.ownedCosmetics + cosmeticId).distinct()
            ).addXp(35L)
        }

        val nextApp = when (def.slot) {
            com.example.data.CosmeticSlot.OUTFIT -> workingSave.appearance.copy(outfitId = cosmeticId)
            com.example.data.CosmeticSlot.HAT -> workingSave.appearance.copy(hatId = cosmeticId)
            com.example.data.CosmeticSlot.CAPE -> workingSave.appearance.copy(capeId = cosmeticId)
            com.example.data.CosmeticSlot.AURA -> workingSave.appearance.copy(auraId = cosmeticId)
            com.example.data.CosmeticSlot.TELEPORT -> workingSave.appearance.copy(teleportEffectId = cosmeticId)
        }
        val finalized = workingSave.copy(appearance = nextApp).withRecomputedPower()
        val equippedTpTier = if (def.slot == com.example.data.CosmeticSlot.TELEPORT) resolveTeleportTier(finalized) else 0
        if (!alreadyOwned) {
            emitSfx(SfxType.LEVELUP, volume = 0.85f)
        } else if (equippedTpTier > 0) {
            emitSfx(SfxType.MAGIC, volume = 0.72f)
        }
        _uiState.update {
            it.copy(
                save = finalized,
                teleportFxTimer = if (equippedTpTier > 0) 1.35f else it.teleportFxTimer,
                teleportFxDuration = 1.35f,
                teleportFxX = if (equippedTpTier > 0) it.playerX else it.teleportFxX,
                teleportFxY = if (equippedTpTier > 0) it.playerY else it.teleportFxY,
                teleportFxTier = if (equippedTpTier > 0) equippedTpTier else it.teleportFxTier,
                popups = it.popups + createPopup(
                    if (def.slot == com.example.data.CosmeticSlot.TELEPORT) "Efek: ${def.name}" else "Kostum: ${def.name}",
                    it.playerX,
                    it.playerY - 46f,
                    def.accentHex
                )
            )
        }
        if (alreadyOwned) {
            showBanner("Mengenakan ${def.name}!")
            scheduleCloudSave()
        } else {
            showBanner("Membeli & mengenakan ${def.name}! (+${def.powerBonus} Kekuasaan)")
            saveImmediately()
        }
    }

    fun saveImmediately() {
        val cur = _uiState.value
        if (cur.loading || cur.save.userId.isBlank()) return
        // Synchronous disk write first so progress survives instant app kill
        repository.persistLocalSave(cur.save, slotId = slotId)
        saveJob?.cancel()
        saveJob = viewModelScope.launch {
            _uiState.update { it.copy(savingCloud = true) }
            try {
                val res = repository.savePlayerProgress(_uiState.value.save, slotId = slotId)
                lastCloudSaveMs = System.currentTimeMillis()
                res.onFailure { err ->
                    showBanner("Tersimpan lokal (Cloud: ${err.message?.take(45) ?: "gagal"})")
                }
            } finally {
                _uiState.update { it.copy(savingCloud = false) }
            }
        }
    }

    fun prepareExitSession() {
        _uiState.update { it.copy(activePanel = ActivePanel.NONE, activeNpc = null) }
        // Save current character slot cleanly BEFORE pausing background loops
        saveImmediately()
        gameLoopJob?.cancel()
        gameLoopJob = null
        autoSaveJob?.cancel()
        autoSaveJob = null
        multiplayerClient.stop()
        sessionExited = true
    }

    private var sessionExited = false

    fun resumeSessionIfNeeded(displayName: String) {
        if (sessionExited) {
            sessionExited = false
            initialDisplayName = displayName
            loadInitialSave()
            startGameLoop()
            ensurePeriodicAutoSave()
        }
    }

    private var autoSaveJob: Job? = null

    fun ensurePeriodicAutoSave() {
        if (autoSaveJob?.isActive == true) return
        autoSaveJob = viewModelScope.launch {
            while (true) {
                delay(CLOUD_SAVE_INTERVAL_MS)
                val cur = _uiState.value
                val now = System.currentTimeMillis()
                if (!cur.loading && cur.save.userId.isNotBlank() &&
                    saveJob?.isActive != true && now - lastCloudSaveMs >= CLOUD_SAVE_INTERVAL_MS
                ) {
                    repository.savePlayerProgress(cur.save, slotId = slotId)
                    lastCloudSaveMs = System.currentTimeMillis()
                }
            }
        }
    }

    private var lastCloudSaveMs = 0L

    /** Local save instantly; cloud writes batched to at most one every 25s (saves Firestore quota). */
    private fun scheduleCloudSave() {
        val cur = _uiState.value
        if (!cur.loading && cur.save.userId.isNotBlank()) repository.persistLocalSave(cur.save, sync = false, slotId = slotId)
        if (saveJob?.isActive == true) return
        val wait = (CLOUD_SAVE_INTERVAL_MS - (System.currentTimeMillis() - lastCloudSaveMs)).coerceAtLeast(1500L)
        saveJob = viewModelScope.launch {
            delay(wait)
            val latest = _uiState.value
            if (latest.loading || latest.save.userId.isBlank()) return@launch
            _uiState.update { it.copy(savingCloud = true) }
            try {
                repository.savePlayerProgress(latest.save, slotId = slotId)
                lastCloudSaveMs = System.currentTimeMillis()
            } finally {
                _uiState.update { it.copy(savingCloud = false) }
            }
        }
    }

    private fun showBanner(message: String) {
        bannerJob?.cancel()
        _uiState.update { it.copy(bannerMessage = message) }
        bannerJob = viewModelScope.launch {
            delay(2800L)
            _uiState.update { it.copy(bannerMessage = null) }
        }
    }

    private fun createPopup(text: String, x: Float, y: Float, colorHex: Long, iconItemId: String? = null): FloatingPopup {
        popupIdCounter += 1
        return FloatingPopup(popupIdCounter, text, x, y, colorHex, 0f, iconItemId)
    }

    private fun buildAnimalWorldPositions(
        animals: List<LivestockState>,
        pens: List<PlacedPasturePen>
    ): List<AnimalWorldPos> {
        if (pens.isEmpty()) return emptyList()
        val penById = pens.associateBy { it.penId }
        val existingMap = _uiState.value.animalPositions.associateBy { it.animalId }
        return animals.mapIndexed { idx, anim ->
            val pen = penById[anim.penId] ?: pens[idx % pens.size]
            val prev = existingMap[anim.animalId]
            if (prev != null && (anim.animalType == "pigeon" ||
                (kotlin.math.abs(prev.x - pen.x) <= EstateBounds.penHalfW(pen.penType) &&
                kotlin.math.abs(prev.y - pen.y) <= EstateBounds.penHalfH(pen.penType)))
            ) {
                prev
            } else if (anim.animalType == "pigeon") {
                val rx = 180f + Random.nextFloat() * (EstateBounds.WIDTH - 360f)
                val ry = 220f + Random.nextFloat() * (EstateBounds.HEIGHT - 440f)
                AnimalWorldPos(
                    animalId = anim.animalId,
                    animalType = anim.animalType,
                    name = anim.name,
                    x = pen.x + (Random.nextFloat() * 140f - 70f),
                    y = pen.y + (Random.nextFloat() * 100f - 50f),
                    targetX = rx,
                    targetY = ry,
                    facingRight = rx >= pen.x,
                    facingDir = if (rx >= pen.x) AnimalFacing.RIGHT else AnimalFacing.LEFT,
                    isMoving = true,
                    pigeonState = 1,
                    altitude = 20f
                )
            } else {
                val hw = EstateBounds.penHalfW(pen.penType) - 42f
                val hh = EstateBounds.penHalfH(pen.penType) - 36f
                val col = idx % 4
                val row = (idx / 4) % 2
                val x = (pen.x - hw * 0.6f + col * (hw * 0.45f)).coerceIn(pen.x - hw, pen.x + hw)
                val y = (pen.y + 12f + row * 52f).coerceIn(pen.y - hh, pen.y + hh)
                val tx = pen.x + (Random.nextFloat() * (hw * 1.8f) - hw * 0.9f)
                val ty = pen.y + (Random.nextFloat() * (hh * 1.6f) - hh * 0.8f)
                AnimalWorldPos(
                    animalId = anim.animalId,
                    animalType = anim.animalType,
                    name = anim.name,
                    x = x,
                    y = y,
                    targetX = tx,
                    targetY = ty,
                    facingRight = tx >= x,
                    facingDir = if (tx >= x) AnimalFacing.RIGHT else AnimalFacing.LEFT,
                    isMoving = true
                )
            }
        }
    }

    // --- MULTIPLAYER PARTY & CO-OP BOSS RAIDS ---

    private fun buildMyPartyMemberInfo(save: PlayerSave, px: Float, py: Float, zone: String): PartyMemberInfo {
        return PartyMemberInfo(
            uid = currentUserId,
            displayName = save.displayName,
            level = save.level.toInt(),
            powerScore = save.powerScore,
            outfitId = save.appearance.outfitId,
            hatId = save.appearance.hatId,
            zone = zone,
            posX = px,
            posY = py
        )
    }

    private fun syncMyPartyLocationAsync(partyId: String, save: PlayerSave, px: Float, py: Float, zone: String) {
        viewModelScope.launch {
            repository.syncPartyMemberPosition(partyId, buildMyPartyMemberInfo(save, px, py, zone))
        }
    }

    fun createParty(partyName: String, targetActivity: String) {
        val state = _uiState.value
        val existing = currentParty()
        if (existing != null) {
            showBanner("Kamu sudah berada dalam party '${existing.partyName}'. Keluar dulu untuk membuat baru.")
            return
        }
        if (!inFlightCloudActions.add("create_party")) return
        viewModelScope.launch {
            try {
                val info = buildMyPartyMemberInfo(state.save, state.playerX, state.playerY, state.currentZone)
                val res = repository.createParty(partyName, targetActivity, info)
                res.fold(
                    onSuccess = { showBanner("Party '$partyName' berhasil dibentuk! Bonus +ATK & Loot aktif!") },
                    onFailure = { err -> showBanner(err.localizedMessage ?: "Gagal membuat party.") }
                )
            } finally {
                inFlightCloudActions.remove("create_party")
            }
        }
    }

    fun joinParty(party: PartyGroup) {
        val state = _uiState.value
        val existing = currentParty()
        if (existing != null) {
            showBanner("Keluar dari party saat ini dulu sebelum bergabung ke party lain.")
            return
        }
        val key = "join_party_${party.id}"
        if (!inFlightCloudActions.add(key)) return
        viewModelScope.launch {
            try {
                val info = buildMyPartyMemberInfo(state.save, state.playerX, state.playerY, state.currentZone)
                val res = repository.joinParty(party.id, info)
                res.fold(
                    onSuccess = { showBanner("Bergabung ke party '${party.partyName}'! Bonus Party aktif!") },
                    onFailure = { err -> showBanner(err.localizedMessage ?: "Gagal bergabung ke party.") }
                )
            } finally {
                inFlightCloudActions.remove(key)
            }
        }
    }

    fun leaveCurrentParty() {
        val party = currentParty() ?: return
        if (!inFlightCloudActions.add("leave_party")) return
        viewModelScope.launch {
            try {
                val res = repository.leaveParty(party.id)
                res.fold(
                    onSuccess = {
                        val msg = if (party.leaderId == currentUserId) "Party dibubarkan." else "Keluar dari party '${party.partyName}'."
                        showBanner(msg)
                    },
                    onFailure = { err -> showBanner(err.localizedMessage ?: "Gagal keluar dari party.") }
                )
            } finally {
                inFlightCloudActions.remove("leave_party")
            }
        }
    }

    fun summonRaidBoss(bossDef: RaidBossDef) {
        val state = _uiState.value
        val existingActive = currentActiveRaid()
        if (existingActive != null) {
            val existingArena = WorldBounds.raidArenaFor(existingActive.bossId)
            showBanner("Bos Raid ${existingActive.bossName} sedang aktif di ${existingArena.arenaName}! Ayo lawan bersama!")
            return
        }
        val today = todayDateKey()
        if (state.save.effectiveDailyRaidCount(today) >= 5L) {
            showBanner("Batas Raid Bos harian tercapai (5/5)! Coba lagi besok.")
            return
        }
        if (!inFlightCloudActions.add("summon_raid")) return
        val spawnArena = WorldBounds.raidArenaFor(bossDef.id)
        viewModelScope.launch {
            try {
                val res = repository.summonBossRaid(bossDef, state.save.displayName, currentParty()?.id)
                res.fold(
                    onSuccess = {
                        _uiState.update { cur ->
                            cur.copy(
                                save = cur.save.withDailyRaidIncrement(today),
                                bossX = spawnArena.arenaX,
                                bossY = spawnArena.arenaY,
                                bossFacing = AnimalFacing.DOWN,
                                bossIsMoving = false,
                                bossAttackAnimTimer = 0f,
                                bossTelegraphProgress = 0f
                            )
                        }
                        saveImmediately()
                        val used = _uiState.value.save.effectiveDailyRaidCount(today)
                        showBanner("${bossDef.name} bangkit di ${spawnArena.arenaName}! (Raid hari ini: $used/5)")
                    },
                    onFailure = { err -> showBanner(err.localizedMessage ?: "Gagal memanggil Bos Raid.") }
                )
            } finally {
                inFlightCloudActions.remove("summon_raid")
            }
        }
    }

    fun surrenderBossRaid() {
        val activeRaid = currentActiveRaid() ?: return
        val party = currentParty()
        if (party != null && party.leaderId != currentUserId) {
            showBanner("Hanya Pemimpin Party yang bisa menekan Menyerah!")
            return
        }
        _uiState.update {
            it.copy(
                surrenderedRaidIds = it.surrenderedRaidIds + activeRaid.id,
                bossTelegraphProgress = 0f,
                bossHitFlash = 0f
            )
        }
        viewModelScope.launch {
            repository.surrenderBossRaid(activeRaid.id)
        }
        showBanner("Menyerah dari Raid ${activeRaid.bossName}. Bos Raid telah menghilang.")
    }

    fun claimRaidReward(raid: BossRaidSession) {
        if (raid.status != "DEFEATED") {
            showBanner("Bos Raid belum dikalahkan!")
            return
        }
        if (raid.claimedUids.contains(currentUserId)) {
            showBanner("Hadiah Raid ini sudah kamu klaim.")
            return
        }
        val key = "claim_raid_${raid.id}"
        if (!inFlightCloudActions.add(key)) return
        val bossDef = CombatCatalog.raidBossById[raid.bossId] ?: CombatCatalog.raidBosses.first()
        viewModelScope.launch {
            try {
                val res = repository.claimRaidBossReward(raid.id)
                res.fold(
                    onSuccess = {
                        val board = _uiState.value.raidDamageBoard
                        val sortedBoard = board.entries.sortedByDescending { it.value.second }
                        val myRank = sortedBoard.indexOfFirst { it.key == currentUserId } + 1
                        val rankBonusGold = when (myRank) {
                            1 -> 350L
                            2 -> 200L
                            3 -> 100L
                            else -> 0L
                        }
                        val sharedRaidXp = sharePartyRewardIfActive("raid", bossDef.rewardXp, bossDef.rewardItems)
                        var updated = _uiState.value.save
                            .copy(gold = _uiState.value.save.gold + bossDef.rewardGold + rankBonusGold)
                            .incrementQuest("bosses_raided", 1)
                            .addXp(sharedRaidXp)
                        for ((itemId, qty) in bossDef.rewardItems) {
                            updated = updated.addItem(itemId, qty)
                        }
                        if (myRank in 1..3) {
                            updated = updated.addItem("crystal", (4 - myRank).coerceAtLeast(1))
                        }
                        updated = updated.withRecomputedPower()
                        _uiState.update { it.copy(save = updated) }
                        saveImmediately()
                        val rankText = if (myRank in 1..3) " + Bonus Rank #$myRank (+${rankBonusGold}G & Kristal)!" else ""
                        showBanner("Hadiah Raid ${bossDef.name} diklaim! +${bossDef.rewardGold} Emas$rankText")
                    },
                    onFailure = { err -> showBanner(err.localizedMessage ?: "Gagal klaim hadiah Raid.") }
                )
            } finally {
                inFlightCloudActions.remove(key)
            }
        }
    }

    private fun findNearestTargetInEstate(
        px: Float,
        py: Float,
        fx: Float,
        fy: Float,
        heldItemId: String?,
        save: PlayerSave,
        animals: List<AnimalWorldPos>
    ): NearbyTarget? {
        // 0. If player is holding Tanah Pertanian, Kandang Peternakan, or Bangunan Wilayah -> Free Drop Preview right in front of character!
        if (heldItemId != null && GameCatalog.isPlaceableEstateItem(heldItemId) && save.countOf(heldItemId) > 0) {
            val len = hypot(fx, fy).coerceAtLeast(0.01f)
            val dirX = fx / len
            val dirY = fy / len
            val isStructure = GameCatalog.structureIdFromItemId(heldItemId) != null
            val penTypeForHold = GameCatalog.penTypeFromItemId(heldItemId)
            val offsetDist = when {
                penTypeForHold == "sheep" || penTypeForHold == "cow" -> 195f
                penTypeForHold == "pigeon" -> 115f
                penTypeForHold != null -> 160f
                isStructure -> 115f
                else -> 84f
            }
            val houseLv = save.houseLevel.toInt()
            val estW = EstateBounds.widthForHouseLevel(houseLv)
            val estH = EstateBounds.heightForHouseLevel(houseLv)
            val rawX = (px + dirX * offsetDist).coerceIn(120f, estW - 120f)
            val rawY = (py + dirY * offsetDist).coerceIn(140f, estH - 190f)
            val snapToGrid = heldItemId == "farm_plot_item" || penTypeForHold != null
            val tx = if (snapToGrid) {
                (kotlin.math.round(rawX / EstateBounds.FARM_GRID_SIZE) * EstateBounds.FARM_GRID_SIZE)
                    .coerceIn(160f, estW - 160f)
            } else rawX
            val ty = if (snapToGrid) {
                (kotlin.math.round(rawY / EstateBounds.FARM_GRID_SIZE) * EstateBounds.FARM_GRID_SIZE)
                    .coerceIn(160f, estH - 240f)
            } else rawY
            val ok = when {
                penTypeForHold != null -> WorldLayout.canPlacePasturePen(tx, ty, save.farmPlots, save.pasturePens, penTypeForHold, houseLv)
                isStructure -> WorldLayout.canPlaceStructure(tx, ty, save.farmPlots, save.pasturePens, save.placedStructures, houseLv)
                else -> WorldLayout.canPlaceFarmPlot(tx, ty, save.farmPlots, save.pasturePens, houseLv)
            }
            return NearbyTarget.PlaceEstateItem(
                itemId = heldItemId,
                canPlace = ok,
                worldX = tx,
                worldY = ty
            )
        }

        var bestDist = 135f
        var best: NearbyTarget? = null
        val nowMs = System.currentTimeMillis()

        // 1. Placed Farm Plots inside Wilayahku
        for (plot in save.farmPlots) {
            val d = WorldLayout.distance(px, py, plot.x, plot.y)
            if (d < 84f && d < bestDist) {
                bestDist = d
                best = NearbyTarget.FarmPlot(
                    plotIndex = plot.plotIndex,
                    stage = plot.stage,
                    watered = plot.watered,
                    worldX = plot.x,
                    worldY = plot.y
                )
            }
        }
        // 2. Placed Pasture Pens (Press A to Harvest if ready, or Pick Up & Move!)
        val firstPenId = save.pasturePens.firstOrNull()?.penId
        for (pen in save.pasturePens) {
            val (bx, by) = EstateBounds.penBuildingPos(pen)
            val d = WorldLayout.distance(px, py, bx, by - 24f)
            if (d < 155f && d < bestDist) {
                val penAnimals = save.animals.filter { it.penId == pen.penId || (it.penId.isBlank() && pen.penId == firstPenId) }
                val readyCnt = penAnimals.count { nowMs >= it.readyAtMs }
                bestDist = d
                best = NearbyTarget.PasturePen(
                    penId = pen.penId,
                    penName = GameCatalog.penLabel(pen.penType),
                    readyCount = readyCnt,
                    worldX = bx,
                    worldY = by - 24f
                )
            }
        }
        // 3. Estate Steward NPC (Pengurus Nara)
        val npcDist = WorldLayout.distance(px, py, EstateBounds.NPC_X, EstateBounds.NPC_Y)
        if (npcDist < 110f && npcDist < bestDist) {
            bestDist = npcDist
            best = NearbyTarget.EstateSteward()
        }
        // 4. Player House inside Wilayahku (Upgrade Lv.1..12)
        val houseDist = WorldLayout.distance(px, py, EstateBounds.HOUSE_X, EstateBounds.HOUSE_Y + 75f)
        if (houseDist < 145f && houseDist < bestDist) {
            bestDist = houseDist
            best = NearbyTarget.EstateHouse(save.houseLevel.toInt())
        }
        // 4b. Placed Estate Structures inside Wilayahku (press A to pick up & move!)
        for (placed in save.placedStructures) {
            val d = WorldLayout.distance(px, py, placed.x, placed.y + 10f)
            if (d < 115f && d < bestDist) {
                val def = GameCatalog.structures.firstOrNull { it.id == placed.structureId } ?: continue
                bestDist = d
                best = NearbyTarget.EstateStructure(placed.structureId, def.name, placed.x, placed.y)
            }
        }
        // 5. South Exit Gate back to Lembah Agung (tracks dynamic expanded estate height!)
        val gateY = EstateBounds.exitGateY(save.houseLevel.toInt())
        val exitDist = WorldLayout.distance(px, py, EstateBounds.EXIT_GATE_X, gateY)
        if (exitDist < 125f && exitDist < bestDist) {
            best = NearbyTarget.EstateExitGate(EstateBounds.EXIT_GATE_X, gateY)
        }
        return best
    }

    private fun findNearestTargetInHouseInterior(
        px: Float,
        py: Float,
        fx: Float,
        fy: Float,
        heldItemId: String?,
        heldRotation: Int,
        save: PlayerSave,
        furniture: List<com.example.data.PlacedFurniture>
    ): NearbyTarget? {
        // 0a. Standing directly on the Front Exit Door Mat -> always allow exiting cleanly!
        val doorDist = WorldLayout.distance(px, py, HouseInteriorBounds.EXIT_DOOR_X, HouseInteriorBounds.EXIT_DOOR_Y + 34f)
        if (doorDist < 74f) {
            return NearbyTarget.HouseExitDoor()
        }

        // 0b. Holding a Furniture item -> Snap-to-grid 80x80 placement preview (exact farming style!)
        if (heldItemId != null && GameCatalog.isFurnitureItem(heldItemId) && save.countOf(heldItemId) > 0L) {
            val rawX = px + fx * 86f
            val rawY = py + fy * 86f
            val (gx, gy) = HouseInteriorBounds.snapToGrid(rawX, rawY)
            val isRug = heldItemId == "furn_rug"
            val blockedDoor = HouseInteriorBounds.isNearExitDoor(gx, gy)
            val occupied = furniture.any { existing ->
                val sameCell = kotlin.math.abs(existing.x - gx) < 60f && kotlin.math.abs(existing.y - gy) < 60f
                if (!sameCell) false
                else if (isRug) existing.itemId == "furn_rug"
                else existing.itemId != "furn_rug"
            }
            val itemName = GameCatalog.itemById[heldItemId]?.name ?: "Furnitur"
            return NearbyTarget.PlaceHouseFurniture(
                itemId = heldItemId,
                itemName = itemName,
                rotation = heldRotation and 3,
                canPlace = !blockedDoor && !occupied,
                worldX = gx,
                worldY = gy
            )
        }

        // 1. Near Front Exit Door Mat back to Wilayahku
        if (doorDist < 115f) {
            return NearbyTarget.HouseExitDoor()
        }

        // 2. Nearest placed furniture to pick up / move
        var bestDist = 105f
        var best: NearbyTarget? = null
        for (f in furniture) {
            val d = WorldLayout.distance(px, py, f.x, f.y)
            if (d < bestDist) {
                bestDist = d
                val name = GameCatalog.itemById[f.itemId]?.name ?: "Furnitur"
                best = NearbyTarget.PlacedHouseFurniture(
                    furnitureId = f.furnitureId,
                    itemId = f.itemId,
                    itemName = name,
                    worldX = f.x,
                    worldY = f.y
                )
            }
        }
        return best
    }

    private fun findNearestTargetInMiningCave(
        px: Float,
        py: Float,
        caveNodes: List<ResourceNode>
    ): NearbyTarget? {
        var bestDist = 115f
        var best: NearbyTarget? = null

        val exitDist = WorldLayout.distance(px, py, MiningCaveBounds.EXIT_X, MiningCaveBounds.EXIT_Y)
        if (exitDist < 120f) {
            bestDist = exitDist
            best = NearbyTarget.MiningCaveExit()
        }

        for (node in caveNodes) {
            if (node.isDepleted) continue
            val d = WorldLayout.distance(px, py, node.x, node.y)
            if (d < bestDist) {
                bestDist = d
                best = NearbyTarget.MineNode(node)
            }
        }
        return best
    }

    private fun findNearestTarget(
        px: Float,
        py: Float,
        nodes: List<ResourceNode>,
        monsters: List<WorldMonster>,
        save: PlayerSave,
        activeRaid: BossRaidSession?,
        bossX: Float = _uiState.value.bossX,
        bossY: Float = _uiState.value.bossY
    ): NearbyTarget? {
        var bestDist = 115f
        var best: NearbyTarget? = null

        val isMage = save.appearance.isMage
        val bossRange = if (isMage) 390f else 235f
        val monsterRange = if (isMage) 310f else 128f

        // 0. Combat Auto-Target: Raid Boss vs Nearest Alive Monster (Mage locks on smoothly at mid-long range!)
        val bossDist = if (activeRaid != null && activeRaid.status == "ACTIVE" && activeRaid.currentHp > 0L) {
            WorldLayout.distance(px, py, bossX, bossY)
        } else Float.MAX_VALUE

        var bestMonsterDist = monsterRange
        var bestMonster: WorldMonster? = null
        val xmasActive = ChristmasEvent.isActive()
        for (m in monsters) {
            if (!m.isAlive) continue
            if (m.species == MonsterSpecies.GIFT_GOBLIN && !xmasActive) continue
            val d = WorldLayout.distance(px, py, m.x, m.y)
            if (d < bestMonsterDist) {
                bestMonsterDist = d
                bestMonster = m
            }
        }

        if (bossDist < bossRange && (bestMonster == null || bossDist <= bestMonsterDist + 65f)) {
            return NearbyTarget.RaidBoss(
                raidId = activeRaid!!.id,
                bossName = activeRaid.bossName,
                currentHp = activeRaid.currentHp,
                maxHp = activeRaid.maxHp,
                worldX = bossX,
                worldY = bossY
            )
        }
        if (bestMonster != null) {
            return NearbyTarget.Monster(bestMonster)
        }

        // 0c. Raid Boss Summoning Altars (all 3 distinct arenas across the continent!)
        for (arena in WorldBounds.raidArenas) {
            val altarDist = WorldLayout.distance(px, py, arena.altarX, arena.altarY)
            if (altarDist < 130f) {
                return NearbyTarget.RaidAltar(
                    altarName = arena.altarLabel,
                    bossId = arena.bossId,
                    worldX = arena.altarX,
                    worldY = arena.altarY
                )
            }
        }

        // 1. Resource nodes (Trees & Mines)
        for (node in nodes) {
            if (node.isDepleted) continue
            val d = WorldLayout.distance(px, py, node.x, node.y)
            if (d < bestDist) {
                bestDist = d
                best = if (node.isTree) NearbyTarget.TreeNode(node) else NearbyTarget.MineNode(node)
            }
        }
        // 2. Fishing pier (existing) & any nearby water tile (lakes, rivers, ponds, oasis, ocean)
        val pierDist = WorldLayout.distance(px, py, WorldBounds.PIER_X, WorldBounds.PIER_Y)
        if (pierDist < 120f && pierDist < bestDist) {
            bestDist = pierDist
            best = NearbyTarget.FishingPier()
        } else {
            val waterSpot = WorldLayout.findNearbyWaterPoint(px, py)
            if (waterSpot != null && waterSpot.third < bestDist) {
                bestDist = waterSpot.third
                best = NearbyTarget.FishingPier(
                    worldX = waterSpot.first,
                    worldY = waterSpot.second,
                    spotLabel = "Tepi Air"
                )
            }
        }
        // 3. Gerbang Wilayahku (House Building Entrance)
        val houseDist = WorldLayout.distance(px, py, WorldBounds.HOUSE_X, WorldBounds.HOUSE_Y + 75f)
        if (houseDist < 130f && houseDist < bestDist) {
            bestDist = houseDist
            best = NearbyTarget.EstateGate(save.estateUnlocked)
        }
        // 3b. Mining Cave Entrances (all 5 caves across the continent lead to shared Gua Tambang!)
        for ((mx, my) in WorldBounds.mineCaveEntrances) {
            val md = WorldLayout.distance(px, py, mx, my + 24f)
            if (md < 128f && md < bestDist) {
                bestDist = md
                best = NearbyTarget.MiningCaveEntrance(mx, my)
            }
        }
        // 6. Villagers & Event Natal Santa Claus
        if (xmasActive) {
            val santaDist = WorldLayout.distance(px, py, ChristmasEvent.SANTA_X, ChristmasEvent.SANTA_Y)
            if (santaDist < 110f && santaDist < bestDist) {
                bestDist = santaDist
                best = NearbyTarget.SantaClaus()
            }
        }
        for (npc in GameCatalog.npcs) {
            val d = WorldLayout.distance(px, py, npc.worldX, npc.worldY)
            if (d < 95f && d < bestDist) {
                bestDist = d
                best = NearbyTarget.Villager(npc)
            }
        }
        // 7. Interactive Village Plaza Kiosks & Landmarks
        val weaponDist = WorldLayout.distance(px, py, WorldBounds.WEAPON_STALL_X, WorldBounds.WEAPON_STALL_Y)
        if (weaponDist < 110f && weaponDist < bestDist) {
            bestDist = weaponDist
            best = NearbyTarget.WeaponStall()
        }
        val seedDist = WorldLayout.distance(px, py, WorldBounds.SEED_STALL_X, WorldBounds.SEED_STALL_Y)
        if (seedDist < 110f && seedDist < bestDist) {
            bestDist = seedDist
            best = NearbyTarget.SeedStall()
        }
        val magicDist = WorldLayout.distance(px, py, WorldBounds.MAGIC_STALL_X, WorldBounds.MAGIC_STALL_Y)
        if (magicDist < 110f && magicDist < bestDist) {
            bestDist = magicDist
            best = NearbyTarget.MagicStall()
        }
        val woodWsDist = WorldLayout.distance(px, py, WorldBounds.WOOD_WORKSHOP_X, WorldBounds.WOOD_WORKSHOP_Y + 12f)
        if (woodWsDist < 165f && woodWsDist < bestDist) {
            bestDist = woodWsDist
            best = NearbyTarget.WoodWorkshop()
        }
        val stoneWsDist = WorldLayout.distance(px, py, WorldBounds.STONE_WORKSHOP_X, WorldBounds.STONE_WORKSHOP_Y + 12f)
        if (stoneWsDist < 165f && stoneWsDist < bestDist) {
            bestDist = stoneWsDist
            best = NearbyTarget.StoneWorkshop()
        }
        val questDist = WorldLayout.distance(px, py, WorldBounds.QUEST_BOARD_X, WorldBounds.QUEST_BOARD_Y)
        if (questDist < 105f && questDist < bestDist) {
            bestDist = questDist
            best = NearbyTarget.QuestBoard()
        }
        val tradeDist = WorldLayout.distance(px, py, WorldBounds.TRADE_BOARD_X, WorldBounds.TRADE_BOARD_Y)
        if (tradeDist < 110f && tradeDist < bestDist) {
            bestDist = tradeDist
            best = NearbyTarget.TradeBoard()
        }
        // 8. Rank monument
        val rankDist = WorldLayout.distance(px, py, WorldBounds.RANK_MONUMENT_X, WorldBounds.RANK_MONUMENT_Y)
        if (rankDist < 105f && rankDist < bestDist) {
            best = NearbyTarget.RankMonument()
        }

        return best
    }

    // --- PURE SAVE MUTATION HELPERS ---

    private fun PlayerSave.addItem(itemId: String, qty: Int): PlayerSave {
        if (qty <= 0) return this
        val next = (inventory[itemId] ?: 0L) + qty.toLong()
        return copy(inventory = inventory + (itemId to next))
    }

    private fun PlayerSave.removeItem(itemId: String, qty: Int): PlayerSave {
        if (qty <= 0) return this
        val next = ((inventory[itemId] ?: 0L) - qty.toLong()).coerceAtLeast(0L)
        return copy(inventory = if (next == 0L) inventory - itemId else inventory + (itemId to next))
    }

    fun allocateStat(statKey: String) {
        val state = _uiState.value
        val save = state.save
        if (save.statPoints <= 0L) {
            showBanner("Poin Stat habis! Naik level untuk mendapatkan +5 Poin Stat.")
            return
        }
        val oldMaxHp = save.computeMaxHp()
        val oldMaxMp = save.computeMaxMp()
        val oldMaxSta = save.maxEnergy
        val incremented = when (statKey) {
            "STR" -> save.copy(statPoints = save.statPoints - 1L, statStr = save.statStr + 1L)
            "INT" -> save.copy(statPoints = save.statPoints - 1L, statInt = save.statInt + 1L)
            "VIT" -> save.copy(statPoints = save.statPoints - 1L, statVit = save.statVit + 1L)
            "AGI" -> save.copy(statPoints = save.statPoints - 1L, statAgi = save.statAgi + 1L)
            "LUK" -> save.copy(statPoints = save.statPoints - 1L, statLuk = save.statLuk + 1L)
            "STA" -> save.copy(statPoints = save.statPoints - 1L, statSta = save.statSta + 1L)
            else -> return
        }
        val newMaxHp = incremented.computeMaxHp()
        val newMaxMp = incremented.computeMaxMp()
        val newMaxSta = incremented.maxEnergy
        val hpGain = (newMaxHp - oldMaxHp).coerceAtLeast(0)
        val mpGain = (newMaxMp - oldMaxMp).coerceAtLeast(0)
        val staGain = (newMaxSta - oldMaxSta).coerceAtLeast(0L)
        val updated = incremented
            .copy(energy = (incremented.energy + staGain).coerceAtMost(newMaxSta))
            .withRecomputedPower()
        emitSfx(SfxType.COIN, volume = 0.7f)
        _uiState.update {
            it.copy(
                save = updated,
                maxPlayerHp = newMaxHp,
                maxPlayerMp = newMaxMp,
                playerHp = (it.playerHp + hpGain).coerceAtMost(newMaxHp),
                playerMp = (it.playerMp + mpGain).coerceAtMost(newMaxMp)
            )
        }
        saveImmediately()
    }

    private fun computeMaxHp(save: PlayerSave): Int = save.computeMaxHp()

    private fun computeMaxMp(save: PlayerSave): Int = save.computeMaxMp()

    private fun ensureQuestPeriodsReset(save: PlayerSave, nowMs: Long): PlayerSave {
        val dayKey = nowMs / 86_400_000L
        val weekKey = nowMs / (7L * 86_400_000L)
        var qp = save.questProgress
        var claimed = save.claimedQuests
        var changed = false

        if (qp["daily_day_key"] != dayKey) {
            qp = qp.filterKeys { !it.startsWith("d_") } + ("daily_day_key" to dayKey)
            claimed = claimed.filterNot { it.startsWith("qd_") }
            changed = true
        }
        if (qp["weekly_week_key"] != weekKey) {
            qp = qp.filterKeys { !it.startsWith("w_") } + ("weekly_week_key" to weekKey)
            claimed = claimed.filterNot { it.startsWith("qw_") && !it.startsWith("qw_house_") }
            changed = true
        }
        return if (changed) save.copy(questProgress = qp, claimedQuests = claimed) else save
    }

    private fun PlayerSave.incrementQuest(statKey: String, amount: Int): PlayerSave {
        val synced = ensureQuestPeriodsReset(this, System.currentTimeMillis())
        val dKey = "d_$statKey"
        val wKey = "w_$statKey"
        val nextMap = synced.questProgress.toMutableMap()
        nextMap[dKey] = (nextMap[dKey] ?: 0L) + amount.toLong()
        nextMap[wKey] = (nextMap[wKey] ?: 0L) + amount.toLong()
        if (statKey == "monsters_slain" || statKey == "bosses_raided") {
            nextMap[statKey] = (nextMap[statKey] ?: 0L) + amount.toLong()
        }
        return synced.copy(questProgress = nextMap)
    }

    private fun PlayerSave.addXp(gain: Long): PlayerSave {
        var newXp = xp + gain
        var newLv = level
        var newSp = statPoints
        while (newXp >= GameCatalog.xpForNextLevel(newLv)) {
            newXp -= GameCatalog.xpForNextLevel(newLv)
            newLv += 1L
            newSp += 5L
        }
        return copy(xp = newXp, level = newLv, statPoints = newSp)
    }

    private fun PlayerSave.withRecomputedPower(): PlayerSave = copy(powerScore = computePowerScore())

    override fun onCleared() {
        multiplayerClient.stop()
        super.onCleared()
    }

    private companion object {
        const val FAR_AI_SKIP_DIST = 1500f
        const val CLOUD_SAVE_INTERVAL_MS = 25_000L
        const val TAG = "GameViewModel"
    }
}
