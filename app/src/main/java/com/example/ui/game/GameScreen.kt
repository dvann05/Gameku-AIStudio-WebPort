package com.example.ui.game

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Assignment
import androidx.compose.material.icons.filled.Castle
import androidx.compose.material.icons.filled.Checkroom
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Navigation
import com.example.R
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.CombatCatalog
import com.example.data.GameCatalog
import com.example.data.UiState
import com.example.game.ActivePanel
import com.example.game.GameViewModel
import com.example.game.HouseNpcDialogState
import com.example.game.HouseNpcExpression
import com.example.game.NearbyTarget
import com.example.game.SfxType
import com.example.game.rememberGameAudioManager
import kotlinx.coroutines.delay
import com.example.ui.panels.BossRaidPanel
import com.example.ui.panels.BuildPanel
import com.example.ui.panels.EstateGatePanel
import com.example.ui.panels.EstateShopPanel
import com.example.ui.panels.InventoryPanel
import com.example.ui.panels.KioskKind
import com.example.ui.panels.KioskShopPanel
import com.example.ui.panels.LeaderboardPanel
import com.example.ui.panels.NpcDialogPanel
import com.example.ui.panels.PartyPanel
import com.example.ui.panels.ProfilePanel
import com.example.ui.panels.QuestsPanel
import com.example.ui.panels.SocialPanel
import com.example.ui.panels.TradeMarketPanel
import com.example.ui.panels.WardrobePanel
import com.example.ui.panels.WorkshopPanel
import com.example.ui.panels.WorldMapPanel
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.DeepForestBg
import com.example.ui.theme.ForestBorder
import com.example.ui.theme.ForestPanelSurface
import com.example.ui.theme.LakeTurquoise
import com.example.ui.theme.MeadowEmerald
import com.example.ui.theme.MutedSageText
import com.example.ui.theme.ParchmentText
import com.example.ui.theme.SovereignGold

@Composable
fun GameScreen(
    viewModel: GameViewModel,
    onSwitchCharacter: () -> Unit = {},
    onSignOut: () -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val leaderboardState by viewModel.leaderboardState.collectAsStateWithLifecycle()
    val openTradesState by viewModel.openTradesState.collectAsStateWithLifecycle()
    val myTradesState by viewModel.myTradesState.collectAsStateWithLifecycle()
    val chatState by viewModel.chatState.collectAsStateWithLifecycle()
    val openPartiesState by viewModel.openPartiesState.collectAsStateWithLifecycle()
    val myPartiesState by viewModel.myPartiesState.collectAsStateWithLifecycle()
    val bossRaidsState by viewModel.bossRaidsState.collectAsStateWithLifecycle()
    val mpConnected by viewModel.mpConnected.collectAsStateWithLifecycle()
    val mpOnlineCount by viewModel.mpOnlineCount.collectAsStateWithLifecycle()
    val mpRemotePlayers by viewModel.mpRemotePlayers.collectAsStateWithLifecycle()
    val mpLiveParty by viewModel.mpLiveParty.collectAsStateWithLifecycle()
    val incomingPrompt by viewModel.incomingPrompt.collectAsStateWithLifecycle()
    val activeDirectTrade by viewModel.activeTrade.collectAsStateWithLifecycle()
    val privateChats by viewModel.privateChats.collectAsStateWithLifecycle()
    val activeDmPartner by viewModel.activePrivateChatPartner.collectAsStateWithLifecycle()
    val unreadDmUids by viewModel.unreadDmUids.collectAsStateWithLifecycle()
    val friendMap by viewModel.friends.collectAsStateWithLifecycle()
    val audio = rememberGameAudioManager()
    val lifecycleOwner = androidx.lifecycle.compose.LocalLifecycleOwner.current

    // Periodic 20s Cloud Auto-Save + immediate save when app goes to background (ON_PAUSE / ON_STOP)
    LaunchedEffect(viewModel) {
        viewModel.ensurePeriodicAutoSave()
    }
    androidx.compose.runtime.DisposableEffect(lifecycleOwner, viewModel) {
        val observer = androidx.lifecycle.LifecycleEventObserver { _, event ->
            if (event == androidx.lifecycle.Lifecycle.Event.ON_PAUSE ||
                event == androidx.lifecycle.Lifecycle.Event.ON_STOP
            ) {
                viewModel.saveImmediately()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            viewModel.saveImmediately()
        }
    }

    // Direct Event-Driven RPG SFX Collector (zero missed rapid taps, zero noisy footsteps)
    LaunchedEffect(viewModel, audio) {
        viewModel.sfxEvents.collect { ev ->
            audio.playSfx(ev.type, volume = ev.volume, pitchJitter = ev.pitchJitter)
        }
    }

    // Player Hurt sound trigger when struck by monster or boss
    var wasHurt by remember { mutableIntStateOf(0) }
    LaunchedEffect(state.playerHitFlash > 0.12f) {
        val nowHurt = if (state.playerHitFlash > 0.12f) 1 else 0
        if (nowHurt == 1 && wasHurt == 0) {
            audio.playSfx(SfxType.HURT, volume = 0.80f, pitchJitter = 0.05f)
        }
        wasHurt = nowHurt
    }

    // Coin, Level Up & Building Completed chimes
    var prevGold by remember { mutableLongStateOf(-1L) }
    var prevLevel by remember { mutableLongStateOf(-1L) }
    var prevBuildCount by remember { mutableIntStateOf(-1) }
    LaunchedEffect(state.save.gold, state.save.level, state.save.houseLevel, state.save.structures.size, state.loading) {
        if (state.loading) return@LaunchedEffect
        val buildTotal = state.save.houseLevel.toInt() + state.save.structures.size
        if (prevGold >= 0L && state.save.gold > prevGold) {
            audio.playSfx(SfxType.COIN, volume = 0.72f, pitchJitter = 0.04f)
        }
        if (prevLevel >= 0L && state.save.level > prevLevel) {
            audio.playSfx(SfxType.LEVELUP, volume = 0.88f, pitchJitter = 0.0f)
        } else if (prevBuildCount >= 0 && buildTotal > prevBuildCount) {
            audio.playSfx(SfxType.BUILD, volume = 0.84f, pitchJitter = 0.02f)
        }
        prevGold = state.save.gold
        prevLevel = state.save.level
        prevBuildCount = buildTotal
    }

    if (state.loading) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(DeepForestBg),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
                CircularProgressIndicator(color = SovereignGold)
                Text("Memasuki Lembah Agung...", style = MaterialTheme.typography.headlineSmall, color = SovereignGold)
            }
        }
        return
    }

    if (state.loadError != null) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(DeepForestBg)
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = ForestPanelSurface,
                border = BorderStroke(1.dp, CrimsonAlert)
            ) {
                Column(
                    modifier = Modifier.padding(22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text("Gagal Memuat Data Cloud", style = MaterialTheme.typography.headlineSmall, color = CrimsonAlert)
                    Text(state.loadError!!, style = MaterialTheme.typography.bodyMedium, color = ParchmentText)
                    Button(
                        onClick = viewModel::retryLoad,
                        colors = ButtonDefaults.buttonColors(containerColor = SovereignGold, contentColor = DeepForestBg)
                    ) {
                        Text("Coba Lagi")
                    }
                }
            }
        }
        return
    }

    val claimableQuestCount = GameCatalog.quests.count { q ->
        !state.save.claimedQuests.contains(q.id) && viewModel.questCurrentProgress(q.id) >= q.target
    } + if (com.example.data.RetentionCatalog.canClaimDailyLogin(state.save)) 1 else 0
    var missionTrackerHidden by remember { mutableStateOf(false) }
    var showEventAnnouncement by remember(viewModel) { mutableStateOf(com.example.data.ChristmasEvent.isActive()) }
    val claimableTradeCount = (myTradesState as? UiState.Success)?.data?.count {
        it.status == "SOLD" && !it.sellerClaimed
    } ?: 0

    val myParty = (myPartiesState as? UiState.Success)?.data?.firstOrNull()
    val partyMemberUidSet = remember(myParty, mpLiveParty) {
        buildSet {
            myParty?.memberUids?.forEach { add(it) }
            mpLiveParty.members.forEach { add(it.uid) }
        }
    }
    val partyTeammates = remember(myParty, partyMemberUidSet, mpRemotePlayers, viewModel.currentUserId, state.inEstate, state.inHouseInterior, state.inMiningCave) {
        val merged = LinkedHashMap<String, com.example.data.PartyMemberInfo>()
        // 1. Party members from Firestore (only show in same room: Lembah Agung vs Wilayahku vs Gua Tambang)
        myParty?.members?.values
            ?.filter { it.uid != viewModel.currentUserId }
            ?.filter { member ->
                val mateInEstate = member.zone.startsWith("Wilayahku", ignoreCase = true)
                val mateInCave = member.zone.startsWith("Gua Tambang", ignoreCase = true)
                mateInEstate == state.inEstate && mateInCave == state.inMiningCave
            }
            ?.forEach { member ->
                merged[member.uid] = member.copy(isPartyMember = true)
            }
        // 2. Live WebSocket multiplayer players (authoritative real-time position, facing, action, weapon & tier)
        val expectedRoom = when {
            state.inHouseInterior -> "house:${viewModel.currentUserId}"
            state.inEstate -> "estate:${viewModel.currentUserId}"
            state.inMiningCave -> "mining_cave"
            else -> "valley"
        }
        mpRemotePlayers
            .filter { it.uid != viewModel.currentUserId }
            .filter { remote -> remote.roomId == expectedRoom }
            .forEach { remote ->
                val existing = merged[remote.uid]
                val isMate = existing?.isPartyMember == true || partyMemberUidSet.contains(remote.uid)
                merged[remote.uid] = remote.toPartyMemberInfo().copy(
                    powerScore = existing?.powerScore ?: (remote.level * 100L),
                    isPartyMember = isMate
                )
            }
        merged.values.toList()
    }
    var selectedRemotePlayerUid by remember { mutableStateOf<String?>(null) }
    val selectedRemotePlayer = remember(selectedRemotePlayerUid, partyTeammates) {
        selectedRemotePlayerUid?.let { uid -> partyTeammates.firstOrNull { it.uid == uid } }
    }
    val allRaids = (bossRaidsState as? UiState.Success)?.data.orEmpty()
    val activeRaid = allRaids.firstOrNull {
        it.status == "ACTIVE" && it.currentHp > 0L && !state.surrenderedRaidIds.contains(it.id)
    }
    val claimableRaidCount = allRaids.count {
        it.status == "DEFEATED" &&
            it.participantUids.contains(viewModel.currentUserId) &&
            !it.claimedUids.contains(viewModel.currentUserId)
    }
    val raidBadge = activeRaid != null || claimableRaidCount > 0

    Box(modifier = Modifier.fillMaxSize()) {
        // 1. Live 2.5D Painted Landscape World Canvas (Expanded Biomes, Monsters, Boss Raid & Party)
        WorldCanvas(
            state = state,
            activeRaid = activeRaid,
            partyTeammates = partyTeammates,
            selectedRemotePlayerUid = selectedRemotePlayer?.uid,
            onTapPenRoof = { penId -> viewModel.collectPen(penId) },
            onTapPlayer = { mate ->
                selectedRemotePlayerUid = if (selectedRemotePlayerUid == mate.uid) null else mate.uid
            },
            modifier = Modifier.fillMaxSize()
        )

        // 2. Ergonomic Landscape HUD Layer (Respects Safe Drawing Insets)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 12.dp, vertical = 8.dp)
        ) {
            // Top-Left: Anchored independently so dynamic width changes never push Top-Right buttons
            Column(
                modifier = Modifier.align(Alignment.TopStart),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Surface(
                            onClick = { viewModel.openPanel(ActivePanel.PROFILE) },
                            shape = RoundedCornerShape(16.dp),
                            color = DeepForestBg.copy(alpha = 0.86f),
                            border = BorderStroke(
                                width = 1.2.dp,
                                color = if (state.playerHitFlash > 0f) CrimsonAlert else SovereignGold.copy(alpha = 0.65f)
                            ),
                            modifier = Modifier.testTag("hud_profile_card")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(9.dp)
                            ) {
                                // Level crest
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .background(SovereignGold, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "${state.save.level}",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = DeepForestBg
                                    )
                                }

                                Column(modifier = Modifier.width(148.dp)) {
                                    Text(
                                        text = state.save.displayName,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = ParchmentText,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = state.save.sovereignTitle,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = SovereignGold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    // 1. HP Bar (Merah — hanya diisi Potion HP!)
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Text("HP", style = MaterialTheme.typography.labelSmall, color = CrimsonAlert, fontWeight = FontWeight.Bold)
                                        LinearProgressIndicator(
                                            progress = {
                                                if (state.maxPlayerHp <= 0) 1f
                                                else (state.playerHp.toFloat() / state.maxPlayerHp.toFloat()).coerceIn(0f, 1f)
                                            },
                                            color = CrimsonAlert,
                                            trackColor = ForestPanelSurface,
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(5.dp)
                                        )
                                        Text("${state.playerHp}/${state.maxPlayerHp}", style = MaterialTheme.typography.labelSmall, color = ParchmentText, maxLines = 1)
                                    }
                                    Spacer(modifier = Modifier.height(2.dp))
                                    // 2. MP Bar (Biru — berkurang saat pakai Skill)
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Text("MP", style = MaterialTheme.typography.labelSmall, color = Color(0xFF1E88E5), fontWeight = FontWeight.Bold)
                                        LinearProgressIndicator(
                                            progress = {
                                                if (state.maxPlayerMp <= 0) 1f
                                                else (state.playerMp.toFloat() / state.maxPlayerMp.toFloat()).coerceIn(0f, 1f)
                                            },
                                            color = Color(0xFF29B6F6),
                                            trackColor = ForestPanelSurface,
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(5.dp)
                                        )
                                        Text("${state.playerMp}/${state.maxPlayerMp}", style = MaterialTheme.typography.labelSmall, color = ParchmentText, maxLines = 1)
                                    }
                                    Spacer(modifier = Modifier.height(2.dp))
                                    // 3. STA Bar (Kuning — Tenaga untuk aksi, diisi lewat Makan)
                                    val maxSta = state.save.maxEnergy.coerceAtLeast(1L)
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Text("STA", style = MaterialTheme.typography.labelSmall, color = Color(0xFFD49300), fontWeight = FontWeight.Bold)
                                        LinearProgressIndicator(
                                            progress = { (state.save.energy.toFloat() / maxSta.toFloat()).coerceIn(0f, 1f) },
                                            color = if (state.save.energy > (maxSta / 5L).coerceAtLeast(15L)) Color(0xFFF5B700) else CrimsonAlert,
                                            trackColor = ForestPanelSurface,
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(5.dp)
                                        )
                                        Text("${state.save.energy}/$maxSta", style = MaterialTheme.typography.labelSmall, color = ParchmentText, maxLines = 1)
                                    }
                                    Spacer(modifier = Modifier.height(2.dp))
                                    // 4. XP Bar (Hijau Zamrud — Progres XP ke level berikutnya: currentXp/neededXp)
                                    val xpNeeded = GameCatalog.xpForNextLevel(state.save.level).coerceAtLeast(1L)
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Text("XP", style = MaterialTheme.typography.labelSmall, color = MeadowEmerald, fontWeight = FontWeight.Bold)
                                        LinearProgressIndicator(
                                            progress = { (state.save.xp.toFloat() / xpNeeded.toFloat()).coerceIn(0f, 1f) },
                                            color = MeadowEmerald,
                                            trackColor = ForestPanelSurface,
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(5.dp)
                                        )
                                        Text("${state.save.xp}/$xpNeeded", style = MaterialTheme.typography.labelSmall, color = ParchmentText)
                                    }
                                }

                                // Gold & Realm Power pills
                                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Icon(Icons.Filled.MonetizationOn, contentDescription = "Emas", tint = SovereignGold, modifier = Modifier.size(14.dp))
                                        Text("${state.save.gold}", style = MaterialTheme.typography.labelLarge, color = SovereignGold)
                                    }
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Icon(Icons.Filled.Shield, contentDescription = "Kekuasaan", tint = LakeTurquoise, modifier = Modifier.size(14.dp))
                                        Text("${state.save.powerScore}", style = MaterialTheme.typography.labelLarge, color = LakeTurquoise)
                                    }
                                }
                            }
                        }

                        // Top-Left Side Column (beside Profile): Location -> Weather -> Emote stacked vertically
                        Column(
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                            horizontalAlignment = Alignment.Start
                        ) {
                            // 1. Current Zone Location Pill (Clickable -> World Map)
                            Surface(
                                onClick = { viewModel.openPanel(ActivePanel.WORLD_MAP) },
                                shape = RoundedCornerShape(10.dp),
                                color = DeepForestBg.copy(alpha = 0.78f),
                                border = BorderStroke(1.dp, if (state.inCombatZone) CrimsonAlert.copy(alpha = 0.75f) else ForestBorder),
                                modifier = Modifier
                                    .widthIn(max = 128.dp)
                                    .testTag("hud_zone_map_pill")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.Explore,
                                        contentDescription = "Buka Peta",
                                        tint = if (state.inCombatZone) CrimsonAlert else MeadowEmerald,
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Text(
                                        text = state.currentZone,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = ParchmentText,
                                        fontWeight = FontWeight.SemiBold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }

                            // 2. Compact Day-Night & Rain Weather Indicator Pill (5m Siang, 1m Sore, 5m Malam)
                            val timeLabel = when {
                                state.dayTimePhase < 0.4545f -> "☀️ Siang"
                                state.dayTimePhase < 0.5455f -> "🌇 Sore"
                                else -> "🌙 Malam"
                            }
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = DeepForestBg.copy(alpha = 0.78f),
                                border = BorderStroke(1.dp, if (state.isRaining) LakeTurquoise else SovereignGold.copy(alpha = 0.45f))
                            ) {
                                Text(
                                    text = if (state.isRaining) "$timeLabel • 🌧️ Hujan" else timeLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (state.isRaining) LakeTurquoise else ParchmentText,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }

                            // 3. Real-Time Server Online Players Pill
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = DeepForestBg.copy(alpha = 0.82f),
                                border = BorderStroke(
                                    1.dp,
                                    if (mpConnected) MeadowEmerald.copy(alpha = 0.75f) else MutedSageText.copy(alpha = 0.45f)
                                ),
                                modifier = Modifier.testTag("hud_online_pill")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(7.dp)
                                            .background(
                                                if (mpConnected) MeadowEmerald else SovereignGold,
                                                CircleShape
                                            )
                                    )
                                    Text(
                                        text = if (mpConnected) "Online: $mpOnlineCount" else "Menyambung...",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (mpConnected) MeadowEmerald else MutedSageText,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1
                                    )
                                }
                            }

                            if (state.inHouseInterior || state.inEstate || state.inMiningCave) {
                                Surface(
                                    onClick = {
                                        when {
                                            state.inHouseInterior -> viewModel.exitHouseInterior()
                                            state.inMiningCave -> viewModel.exitMiningCave()
                                            else -> viewModel.exitEstate()
                                        }
                                    },
                                    shape = RoundedCornerShape(10.dp),
                                    color = SovereignGold,
                                    border = BorderStroke(1.dp, DeepForestBg)
                                ) {
                                    Text(
                                        text = when {
                                            state.inHouseInterior -> "← Keluar Rumah"
                                            state.inMiningCave -> "← Keluar Gua"
                                            else -> "← Keluar"
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = DeepForestBg,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                    }

                    // Below Left Profile: Collapsible Transparent Rectangular Grid Mission Layer + Optional Active Status Chips beside it
                    if (state.activePanel == ActivePanel.NONE) {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            HudMissionGridLayer(
                                save = state.save,
                                claimableQuestCount = claimableQuestCount,
                                isHidden = missionTrackerHidden,
                                activeWaypointLabel = state.waypoint?.label,
                                progressFor = viewModel::questCurrentProgress,
                                onToggleHidden = { missionTrackerHidden = !missionTrackerHidden },
                                onGuideQuest = viewModel::guideToQuest,
                                onOpenQuests = { viewModel.openPanel(ActivePanel.QUESTS) }
                            )

                            val hasSideStatus = state.activeBuff.isActive ||
                                state.activeCooking.isNotEmpty() ||
                                state.activeWorkshopJobs.isNotEmpty() ||
                                myParty != null ||
                                (activeRaid != null && state.raidDamageBoard.isNotEmpty())
                            if (hasSideStatus) {
                                Column(
                                    verticalArrangement = Arrangement.spacedBy(4.dp),
                                    horizontalAlignment = Alignment.Start
                                ) {
                                    if (state.activeBuff.isActive) {
                                        val totalSec = state.activeBuff.remainingSec.toInt().coerceAtLeast(1)
                                        val mins = totalSec / 60
                                        val secs = totalSec % 60
                                        val timeStr = if (mins > 0) "$mins:${secs.toString().padStart(2, '0')}" else "${secs}d"
                                        Surface(
                                            shape = RoundedCornerShape(10.dp),
                                            color = DeepForestBg.copy(alpha = 0.85f),
                                            border = BorderStroke(1.dp, SovereignGold)
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                Icon(Icons.Filled.LocalFireDepartment, contentDescription = "Buff Aktif", tint = SovereignGold, modifier = Modifier.size(13.dp))
                                                Text(
                                                    text = "${state.activeBuff.label} ($timeStr)",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = ParchmentText,
                                                    fontWeight = FontWeight.Bold,
                                                    maxLines = 1
                                                )
                                            }
                                        }
                                    }

                                    if (state.activeCooking.isNotEmpty()) {
                                        val soonest = state.activeCooking.minByOrNull { it.finishAtMs }
                                        if (soonest != null) {
                                            val remSec = ((soonest.finishAtMs - System.currentTimeMillis()) / 1000L).coerceAtLeast(0L)
                                            val m = remSec / 60L
                                            val s = remSec % 60L
                                            val cTime = "$m:${s.toString().padStart(2, '0')}"
                                            Surface(
                                                onClick = { viewModel.openPanel(ActivePanel.INVENTORY) },
                                                shape = RoundedCornerShape(10.dp),
                                                color = DeepForestBg.copy(alpha = 0.85f),
                                                border = BorderStroke(1.dp, MeadowEmerald)
                                            ) {
                                                Text(
                                                    text = "Masak (${state.activeCooking.size}) $cTime",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MeadowEmerald,
                                                    fontWeight = FontWeight.Bold,
                                                    maxLines = 1,
                                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp)
                                                )
                                            }
                                        }
                                    }

                                    if (state.activeWorkshopJobs.isNotEmpty()) {
                                        val soonestWs = state.activeWorkshopJobs.minByOrNull { it.finishAtMs }
                                        if (soonestWs != null) {
                                            val remSec = ((soonestWs.finishAtMs - System.currentTimeMillis()) / 1000L).coerceAtLeast(0L)
                                            val m = remSec / 60L
                                            val s = remSec % 60L
                                            val wTime = "$m:${s.toString().padStart(2, '0')}"
                                            Surface(
                                                onClick = {
                                                    val p = if (soonestWs.workshopId == "stone_workshop") ActivePanel.STONE_WORKSHOP else ActivePanel.WOOD_WORKSHOP
                                                    viewModel.openPanel(p)
                                                },
                                                shape = RoundedCornerShape(10.dp),
                                                color = DeepForestBg.copy(alpha = 0.85f),
                                                border = BorderStroke(1.dp, SovereignGold)
                                            ) {
                                                Text(
                                                    text = "Olah (${state.activeWorkshopJobs.size}) $wTime",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = SovereignGold,
                                                    fontWeight = FontWeight.Bold,
                                                    maxLines = 1,
                                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp)
                                                )
                                            }
                                        }
                                    }

                                    if (mpLiveParty.isActive) {
                                        Surface(
                                            onClick = { viewModel.openPanel(ActivePanel.PARTY) },
                                            shape = RoundedCornerShape(10.dp),
                                            color = DeepForestBg.copy(alpha = 0.88f),
                                            border = BorderStroke(1.2.dp, LakeTurquoise.copy(alpha = 0.85f))
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                                            ) {
                                                Icon(Icons.Filled.Group, contentDescription = "Party", tint = LakeTurquoise, modifier = Modifier.size(13.dp))
                                                Text(
                                                    text = "Party ${mpLiveParty.members.size}/4",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = LakeTurquoise,
                                                    fontWeight = FontWeight.Bold
                                                )
                                                Surface(
                                                    onClick = { viewModel.leaveLiveParty() },
                                                    shape = RoundedCornerShape(6.dp),
                                                    color = CrimsonAlert.copy(alpha = 0.88f)
                                                ) {
                                                    Text(
                                                        text = "Keluar",
                                                        color = Color.White,
                                                        fontSize = 9.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                                                    )
                                                }
                                            }
                                        }
                                    } else if (myParty != null) {
                                        Surface(
                                            onClick = { viewModel.openPanel(ActivePanel.PARTY) },
                                            shape = RoundedCornerShape(10.dp),
                                            color = DeepForestBg.copy(alpha = 0.82f),
                                            border = BorderStroke(1.dp, LakeTurquoise.copy(alpha = 0.8f)),
                                            modifier = Modifier.testTag("hud_active_party_pill")
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                Icon(Icons.Filled.Group, contentDescription = "Party", tint = LakeTurquoise, modifier = Modifier.size(13.dp))
                                                Text(
                                                    text = "${myParty.memberUids.size}/4 +${myParty.damageBonusPercent}%",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = LakeTurquoise,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        }
                                    }

                                    // Live World Boss Damage Ranking Top 3 Mini-Card
                                    if (activeRaid != null && state.raidDamageBoard.isNotEmpty()) {
                                        val top3 = state.raidDamageBoard.entries
                                            .sortedByDescending { it.value.second }
                                            .take(3)
                                        Surface(
                                            onClick = { viewModel.openPanel(ActivePanel.RAID) },
                                            shape = RoundedCornerShape(10.dp),
                                            color = DeepForestBg.copy(alpha = 0.82f),
                                            border = BorderStroke(1.dp, CrimsonAlert.copy(alpha = 0.8f))
                                        ) {
                                            Column(modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)) {
                                                Text(
                                                    text = "🔥 Top Damage Boss",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = SovereignGold,
                                                    fontWeight = FontWeight.Bold
                                                )
                                                top3.forEachIndexed { idx, entry ->
                                                    Text(
                                                        text = "#${idx + 1} ${entry.value.first}: ${entry.value.second}",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = if (entry.key == viewModel.currentUserId) MeadowEmerald else ParchmentText
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

            // Top-Right: Anchored independently to TopEnd so buttons never shift
            Column(
                modifier = Modifier.align(Alignment.TopEnd),
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    HudMenuButton(Icons.Filled.Forum, "Sosial", "hud_btn_social", unreadDmUids.isNotEmpty(), drawableRes = R.drawable.ui_btn_sosial) {
                        viewModel.openPanel(ActivePanel.SOCIAL)
                    }
                    HudMenuButton(Icons.Filled.ShoppingBag, "Tas", "hud_btn_inventory", false, drawableRes = R.drawable.ui_btn_tas) {
                        viewModel.openPanel(ActivePanel.INVENTORY)
                    }
                    HudMenuButton(Icons.Filled.Castle, "Bangun", "hud_btn_build", false, drawableRes = R.drawable.ui_btn_bangun) {
                        viewModel.openPanel(ActivePanel.BUILD)
                    }
                    HudMenuButton(Icons.Filled.Checkroom, "Kostum", "hud_btn_wardrobe", false, drawableRes = R.drawable.ui_btn_kostum) {
                        viewModel.openPanel(ActivePanel.WARDROBE)
                    }
                    HudMenuButton(Icons.AutoMirrored.Filled.Assignment, "Misi", "hud_btn_quests", claimableQuestCount > 0, drawableRes = R.drawable.ui_btn_misi) {
                        viewModel.openPanel(ActivePanel.QUESTS)
                    }
                    HudMenuButton(Icons.Filled.Storefront, "Trade", "hud_btn_trade", claimableTradeCount > 0, drawableRes = R.drawable.ui_btn_trade) {
                        viewModel.openPanel(ActivePanel.TRADE)
                    }
                    HudMenuButton(Icons.Filled.EmojiEvents, "Rank", "hud_btn_rank", false, drawableRes = R.drawable.ui_btn_rank) {
                        viewModel.openPanel(ActivePanel.LEADERBOARD)
                    }
                    HudMenuButton(Icons.Filled.Person, "Akun", "hud_btn_profile", false, drawableRes = R.drawable.ui_btn_akun) {
                        viewModel.openPanel(ActivePanel.PROFILE)
                    }
                }

                if (state.activePanel == ActivePanel.NONE) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        HudMenuButton(
                            icon = Icons.Filled.Settings,
                            label = "Atur",
                            tag = "hud_btn_settings",
                            hasBadge = false,
                            accentTint = SovereignGold
                        ) {
                            viewModel.openPanel(ActivePanel.SETTINGS)
                        }
                        HudMenuButton(
                            icon = Icons.Filled.Group,
                            label = "Party",
                            tag = "hud_btn_party",
                            hasBadge = myParty != null,
                            accentTint = LakeTurquoise,
                            drawableRes = R.drawable.ui_btn_party
                        ) {
                            viewModel.openPanel(ActivePanel.PARTY)
                        }
                        HudMenuButton(
                            icon = Icons.Filled.LocalFireDepartment,
                            label = "Raid",
                            tag = "hud_btn_raid",
                            hasBadge = raidBadge,
                            accentTint = CrimsonAlert,
                            drawableRes = R.drawable.ui_btn_raid
                        ) {
                            viewModel.openPanel(ActivePanel.RAID)
                        }
                        HudMenuButton(
                            icon = Icons.Filled.Map,
                            label = "",
                            tag = "hud_btn_world_map",
                            hasBadge = false,
                            drawableRes = R.drawable.ui_btn_peta
                        ) {
                            viewModel.openPanel(ActivePanel.WORLD_MAP)
                        }
                        MinimapHud(
                            state = state,
                            activeRaid = activeRaid,
                            partyTeammates = partyTeammates,
                            onOpenWorldMap = { viewModel.openPanel(ActivePanel.WORLD_MAP) }
                        )
                    }
                }
            }

            // Top-Center: Transient Feedback Toast Banner (positioned cleanly below Top Dock)
            AnimatedVisibility(
                visible = state.bannerMessage != null,
                enter = fadeIn(),
                exit = fadeOut(),
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 56.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = DeepForestBg.copy(alpha = 0.92f),
                    border = BorderStroke(1.2.dp, SovereignGold)
                ) {
                    Text(
                        text = state.bannerMessage ?: "",
                        style = MaterialTheme.typography.labelLarge,
                        color = ParchmentText,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 7.dp)
                    )
                }
            }

            // Bottom-Center: Rectangular RPG Dialog Bubble for House NPC (Luna) on Enter / Exit
            AnimatedVisibility(
                visible = state.houseNpcDialog != null && state.activePanel == ActivePanel.NONE && !state.fishing.active,
                enter = fadeIn(),
                exit = fadeOut(),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 16.dp)
            ) {
                state.houseNpcDialog?.let { dlg ->
                    HouseNpcDialogBubble(
                        dialog = dlg,
                        onDismiss = viewModel::dismissHouseNpcDialog
                    )
                }
            }

            // Bottom-Center: Interactive Fishing Minigame Bar (ONLY when fish bites — hidden while waiting!)
            AnimatedVisibility(
                visible = state.fishing.active && !state.fishing.isWaitingForBite,
                enter = fadeIn(),
                exit = fadeOut(),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 16.dp)
            ) {
                FishingMinigameOverlay(
                    fishing = state.fishing,
                    onReelChanged = viewModel::setFishingReeling,
                    onCancel = viewModel::cancelFishing
                )
            }

            if (!state.fishing.active && activeRaid != null && state.activePanel == ActivePanel.NONE) {
                val canSurrenderRaid = myParty == null || myParty.leaderId == state.save.userId
                RaidBossHudBar(
                    raid = activeRaid,
                    telegraphProgress = state.bossTelegraphProgress,
                    canSurrender = canSurrenderRaid,
                    onSurrender = viewModel::surrenderBossRaid,
                    onOpenRaidPanel = { viewModel.openPanel(ActivePanel.RAID) },
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 8.dp)
                )
            }

            // Bottom-Left: Virtual Analog Joystick & Bottom-Right: Tactile Action Buttons
            if (state.activePanel == ActivePanel.NONE) {
                VirtualAnalogJoystick(
                    onDirectionChanged = viewModel::setAnalogInput,
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(start = 6.dp, bottom = 4.dp)
                )

                val hpPotTotal = state.save.countOf("health_potion") +
                    state.save.countOf("health_potion_mid") +
                    state.save.countOf("health_potion_high") +
                    state.save.countOf("hero_elixir")
                val hpPotIcon = when {
                    state.save.countOf("health_potion_high") > 0 -> R.drawable.ico_health_potion_high
                    state.save.countOf("health_potion_mid") > 0 -> R.drawable.ico_health_potion_mid
                    else -> R.drawable.ico_health_potion
                }
                val mpPotTotal = state.save.countOf("mana_potion") +
                    state.save.countOf("mana_potion_mid") +
                    state.save.countOf("mana_potion_high")
                val mpPotIcon = when {
                    state.save.countOf("mana_potion_high") > 0 -> R.drawable.ico_mana_potion_high
                    state.save.countOf("mana_potion_mid") > 0 -> R.drawable.ico_mana_potion_mid
                    else -> R.drawable.ico_mana_potion
                }

                ActionButtonsCluster(
                    nearbyTarget = state.nearbyTarget,
                    fishing = state.fishing,
                    selectedSeedId = state.selectedSeedId,
                    seedCount = state.save.countOf(state.selectedSeedId),
                    heldItemId = state.heldItemId,
                    hpPotionCount = hpPotTotal,
                    hpPotionIconRes = hpPotIcon,
                    mpPotionCount = mpPotTotal,
                    mpPotionIconRes = mpPotIcon,
                    sprinting = state.sprinting,
                    inCombatZone = state.inCombatZone,
                    inPeacefulEstate = state.inEstate || state.inHouseInterior || state.inMiningCave,
                    equippedTier = state.save.appearance.equippedTier,
                    skillCooldown = state.skillCooldown,
                    skill2Cooldown = state.skill2Cooldown,
                    onPrimaryAction = viewModel::performPrimaryAction,
                    onFishingReelChanged = viewModel::setFishingReeling,
                    onSpecialSkill = viewModel::performSpecialSkill,
                    onSkill2 = viewModel::performSkill2,
                    onSprintChanged = viewModel::setSprinting,
                    onCycleSeed = viewModel::cycleSelectedSeed,
                    onQuickEat = viewModel::quickEatBestFood,
                    onQuickHpPotion = viewModel::quickUseHpPotion,
                    onQuickMpPotion = viewModel::quickUseMpPotion,
                    onClearHeldItem = viewModel::clearHeldItem,
                    onRemoveFarmPlot = {
                        if (state.inHouseInterior) viewModel.removeNearbyHouseFurniture()
                        else viewModel.removeNearbyFarmPlot()
                    },
                    onRotateFurniture = viewModel::rotateHeldFurniture,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(end = 6.dp, bottom = 4.dp)
                )
            }
        }

        // 3. Modal Feature Panels
        when (state.activePanel) {
            ActivePanel.NONE -> Unit
            ActivePanel.INVENTORY -> InventoryPanel(
                save = state.save,
                heldItemId = state.heldItemId,
                equippedWeaponId = state.equippedWeaponId,
                activeCooking = state.activeCooking,
                onSelectItem = viewModel::selectItemFromBag,
                onDiscardItem = viewModel::discardItem,
                onEatItem = viewModel::eatItem,
                onSellItem = viewModel::sellItemToNpc,
                onCraftRecipe = viewModel::craftRecipe,
                onBuyItem = viewModel::buyShopItem,
                onBuyAnimal = viewModel::buyAnimal,
                onEquipOrBuyCosmetic = viewModel::equipOrBuyCosmetic,
                onClose = viewModel::closePanel
            )
            ActivePanel.SHOP_WEAPONS -> KioskShopPanel(
                kind = KioskKind.WEAPONS,
                save = state.save,
                onBuyItem = viewModel::buyShopItem,
                onForgeWeapon = viewModel::forgeWeapon,
                onClose = viewModel::closePanel
            )
            ActivePanel.SHOP_SEEDS -> KioskShopPanel(
                kind = KioskKind.SEEDS,
                save = state.save,
                onBuyItem = viewModel::buyShopItem,
                onClose = viewModel::closePanel
            )
            ActivePanel.SHOP_MAGIC -> KioskShopPanel(
                kind = KioskKind.MAGIC,
                save = state.save,
                onBuyItem = viewModel::buyShopItem,
                onEquipOrBuyCosmetic = viewModel::equipOrBuyCosmetic,
                onClose = viewModel::closePanel
            )
            ActivePanel.ESTATE_GATE -> EstateGatePanel(
                save = state.save,
                onPurchaseEstate = viewModel::purchaseEstate,
                onClose = viewModel::closePanel
            )
            ActivePanel.ESTATE_SHOP -> EstateShopPanel(
                save = state.save,
                onBuyItem = viewModel::buyShopItem,
                onSelectItem = viewModel::selectItemFromBag,
                onBuyAnimal = viewModel::buyAnimal,
                onClose = viewModel::closePanel
            )
            ActivePanel.HOUSE_ACTION -> {
                val houseTier = GameCatalog.houseTiers.firstOrNull { it.level == state.save.houseLevel.toInt() }
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color(0x99120B05)),
                    contentAlignment = Alignment.Center
                ) {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = ForestPanelSurface,
                        border = BorderStroke(2.dp, SovereignGold),
                        shadowElevation = 12.dp,
                        modifier = Modifier.width(320.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "Rumah Lv.${state.save.houseLevel}",
                                style = MaterialTheme.typography.titleLarge,
                                color = SovereignGold,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = houseTier?.name ?: "Rumah Pribadi",
                                style = MaterialTheme.typography.bodyMedium,
                                color = ParchmentText,
                                fontWeight = FontWeight.SemiBold
                            )
                            androidx.compose.material3.Button(
                                onClick = { viewModel.enterHouseInterior() },
                                colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                                    containerColor = MeadowEmerald,
                                    contentColor = DeepForestBg
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(44.dp)
                            ) {
                                Icon(Icons.Filled.Castle, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Masuk ke Dalam Rumah", fontWeight = FontWeight.Bold)
                            }
                            androidx.compose.material3.Button(
                                onClick = { viewModel.openPanel(ActivePanel.BUILD) },
                                colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                                    containerColor = SovereignGold,
                                    contentColor = DeepForestBg
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(44.dp)
                            ) {
                                Text("Upgrade Rumah & Bangunan", fontWeight = FontWeight.Bold)
                            }
                            androidx.compose.material3.OutlinedButton(
                                onClick = viewModel::closePanel,
                                border = BorderStroke(1.dp, ForestBorder),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(38.dp)
                            ) {
                                Text("Tutup", color = ParchmentText)
                            }
                        }
                    }
                }
            }
            ActivePanel.BUILD -> BuildPanel(
                save = state.save,
                onUpgradeHouse = viewModel::upgradeHouse,
                onBuildStructure = viewModel::buildStructure,
                onUpgradeTool = viewModel::upgradeTool,
                onClose = viewModel::closePanel
            )
            ActivePanel.WOOD_WORKSHOP -> WorkshopPanel(
                structureId = "wood_workshop",
                save = state.save,
                activeJobs = state.activeWorkshopJobs,
                canPickup = state.inEstate,
                onProcess = viewModel::processWorkshopRecipe,
                onPickupStructure = {
                    viewModel.closePanel()
                    viewModel.pickupEstateStructure("wood_workshop")
                },
                onClose = viewModel::closePanel
            )
            ActivePanel.STONE_WORKSHOP -> WorkshopPanel(
                structureId = "stone_workshop",
                save = state.save,
                activeJobs = state.activeWorkshopJobs,
                canPickup = state.inEstate,
                onProcess = viewModel::processWorkshopRecipe,
                onPickupStructure = {
                    viewModel.closePanel()
                    viewModel.pickupEstateStructure("stone_workshop")
                },
                onClose = viewModel::closePanel
            )
            ActivePanel.WARDROBE -> WardrobePanel(
                save = state.save,
                onSelectTier = viewModel::selectCharacterTier,
                onSelectSkin = viewModel::setSkinTone,
                onSelectHairStyle = viewModel::setHairStyle,
                onSelectHairColor = viewModel::setHairColor,
                onEquipOrBuyCosmetic = viewModel::equipOrBuyCosmetic,
                onClose = viewModel::closePanel
            )
            ActivePanel.QUESTS -> QuestsPanel(
                save = state.save,
                progressFor = viewModel::questCurrentProgress,
                onClaimQuest = viewModel::claimQuest,
                onClaimDailyLogin = viewModel::claimDailyLoginReward,
                onEquipTitle = viewModel::equipAchievementTitle,
                onClose = viewModel::closePanel
            )
            ActivePanel.SOCIAL -> SocialPanel(
                save = state.save,
                currentUserId = viewModel.currentUserId,
                chatState = chatState,
                onlinePlayers = partyTeammates,
                friends = friendMap,
                privateChats = privateChats,
                unreadDmUids = unreadDmUids,
                onSendChat = viewModel::sendChatMessage,
                onDeleteChat = viewModel::deleteChatMessage,
                onSendPrivateChat = viewModel::sendPrivateMessageTo,
                onMarkDmRead = viewModel::markPrivateChatRead,
                onTalkNpc = viewModel::talkToNpc,
                onGiftNpc = viewModel::giftNpc,
                onClose = viewModel::closePanel
            )
            ActivePanel.TRADE -> TradeMarketPanel(
                save = state.save,
                currentUserId = viewModel.currentUserId,
                openTradesState = openTradesState,
                myTradesState = myTradesState,
                onCreateTrade = viewModel::createPlayerTrade,
                onBuyTrade = viewModel::buyPlayerTrade,
                onCancelTrade = viewModel::cancelPlayerTrade,
                onClaimGold = viewModel::claimPlayerTradeGold,
                onClose = viewModel::closePanel
            )
            ActivePanel.LEADERBOARD -> LeaderboardPanel(
                save = state.save,
                currentUserId = viewModel.currentUserId,
                leaderboardState = leaderboardState,
                onClose = viewModel::closePanel
            )
            ActivePanel.WORLD_MAP -> WorldMapPanel(
                state = state,
                activeRaid = activeRaid,
                partyTeammates = partyTeammates,
                onSetWaypoint = viewModel::setWaypoint,
                onClearWaypoint = viewModel::clearWaypoint,
                onFastTravel = viewModel::fastTravelTo,
                onClose = viewModel::closePanel
            )
            ActivePanel.PARTY -> {
                val effectiveParty = myParty ?: if (mpLiveParty.isActive) {
                    val leaderName = mpLiveParty.members
                        .firstOrNull { it.uid == mpLiveParty.leaderUid }
                        ?.name
                        ?: state.save.displayName
                    val remoteByUid = mpRemotePlayers.associateBy { it.uid }
                    val memberMap = LinkedHashMap<String, com.example.data.PartyMemberInfo>()
                    mpLiveParty.members.forEach { m ->
                        val remote = remoteByUid[m.uid]
                        memberMap[m.uid] = if (m.uid == viewModel.currentUserId) {
                            com.example.data.PartyMemberInfo(
                                uid = m.uid,
                                displayName = state.save.displayName,
                                level = state.save.level.toInt(),
                                powerScore = state.save.powerScore,
                                zone = if (state.inEstate) "Wilayahku" else "Lembah Agung",
                                posX = state.playerX,
                                posY = state.playerY,
                                isPartyMember = true
                            )
                        } else if (remote != null) {
                            remote.toPartyMemberInfo().copy(isPartyMember = true)
                        } else {
                            com.example.data.PartyMemberInfo(
                                uid = m.uid,
                                displayName = m.name,
                                level = m.level,
                                powerScore = m.level * 100L,
                                zone = "Lembah Agung",
                                posX = state.playerX,
                                posY = state.playerY,
                                isPartyMember = true
                            )
                        }
                    }
                    com.example.data.PartyGroup(
                        id = mpLiveParty.partyId,
                        partyName = "Party Live $leaderName",
                        leaderId = mpLiveParty.leaderUid,
                        leaderName = leaderName,
                        targetActivity = "HUNT",
                        memberUids = mpLiveParty.members.map { it.uid },
                        members = memberMap
                    )
                } else null
                PartyPanel(
                    save = state.save,
                    currentUserId = viewModel.currentUserId,
                    myParty = effectiveParty,
                    openPartiesState = openPartiesState,
                    onCreateParty = viewModel::createParty,
                    onJoinParty = viewModel::joinParty,
                    onLeaveParty = {
                        if (myParty != null) viewModel.leaveCurrentParty()
                        if (mpLiveParty.isActive) viewModel.leaveLiveParty()
                    },
                    onTeleportToLandmark = viewModel::fastTravelTo,
                    onClose = viewModel::closePanel
                )
            }
            ActivePanel.RAID -> BossRaidPanel(
                save = state.save,
                currentUserId = viewModel.currentUserId,
                myParty = myParty,
                bossRaidsState = bossRaidsState,
                onSummonBoss = viewModel::summonRaidBoss,
                onClaimRaidReward = viewModel::claimRaidReward,
                onTeleportToArena = { bossId ->
                    val landmarkId = CombatCatalog.raidBossById[bossId]?.landmarkId ?: "dragon_crater"
                    val arenaLandmark = CombatCatalog.landmarks.firstOrNull { it.id == landmarkId }
                        ?: CombatCatalog.landmarks.last()
                    viewModel.fastTravelTo(arenaLandmark)
                },
                onClose = viewModel::closePanel
            )
            ActivePanel.NPC_DIALOG -> {
                val npc = state.activeNpc
                if (npc != null) {
                    NpcDialogPanel(
                        npc = npc,
                        save = state.save,
                        onTalk = { viewModel.talkToNpc(npc.id) },
                        onGift = { viewModel.giftNpc(npc.id) },
                        onOpenShortcut = {
                            when (npc.id) {
                                "smith_raka" -> viewModel.openPanel(ActivePanel.BUILD)
                                "merchant_sari" -> viewModel.openPanel(ActivePanel.INVENTORY)
                                "elder_arya" -> viewModel.openPanel(ActivePanel.QUESTS)
                                "commander_bima" -> viewModel.openPanel(ActivePanel.RAID)
                                else -> viewModel.closePanel()
                            }
                        },
                        onClose = viewModel::closePanel
                    )
                }
            }
            ActivePanel.SANTA_EXCHANGE -> {
                com.example.ui.panels.ChristmasExchangePanel(
                    save = state.save,
                    onExchange = viewModel::exchangeChristmasGift,
                    onClose = viewModel::closePanel
                )
            }
            ActivePanel.PROFILE -> ProfilePanel(
                save = state.save,
                equippedWeaponId = state.equippedWeaponId,
                savingCloud = state.savingCloud,
                onUpdateName = viewModel::updateDisplayName,
                onAllocateStat = viewModel::allocateStat,
                onManualSync = viewModel::saveImmediately,
                onSwitchCharacter = {
                    viewModel.prepareExitSession()
                    onSwitchCharacter()
                },
                onSignOut = {
                    viewModel.prepareExitSession()
                    onSignOut()
                },
                onClose = viewModel::closePanel
            )
            ActivePanel.SETTINGS -> com.example.ui.panels.SettingsPanel(
                gold = state.save.gold,
                musicVolume = audio.musicVolume,
                sfxVolume = audio.sfxVolume,
                onMusicVolumeChanged = audio::updateMusicVolume,
                onSfxVolumeChanged = audio::updateSfxVolume,
                onTestSfx = { audio.playSfx(SfxType.COIN, volume = 0.90f, pitchJitter = 0f) },
                onClose = viewModel::closePanel
            )
        }
        // Active Event Announcement Popup (shown every time player enters game after choosing character; auto-hides starting 3 Jan 2027!)
        if (showEventAnnouncement &&
            com.example.data.ChristmasEvent.isActive() &&
            state.activePanel == ActivePanel.NONE &&
            state.save.appearance.characterCreated
        ) {
            com.example.ui.panels.EventAnnouncementPopup(
                playerName = state.save.displayName,
                giftCount = state.save.countOf(com.example.data.ChristmasEvent.GIFT_ITEM_ID),
                onDismiss = { showEventAnnouncement = false }
            )
        }
        if (selectedRemotePlayer != null && state.activePanel == ActivePanel.NONE && activeDirectTrade == null && activeDmPartner == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.safeDrawing)
                    .padding(top = 64.dp, end = 14.dp),
                contentAlignment = Alignment.TopCenter
            ) {
                com.example.ui.panels.RemotePlayerProfileCard(
                    player = selectedRemotePlayer,
                    isFriend = friendMap.containsKey(selectedRemotePlayer.uid),
                    isInSameLiveParty = mpLiveParty.members.any { it.uid == selectedRemotePlayer.uid },
                    hasUnreadDm = unreadDmUids.contains(selectedRemotePlayer.uid),
                    onAddFriend = {
                        viewModel.requestFriend(selectedRemotePlayer.uid)
                        selectedRemotePlayerUid = null
                    },
                    onRequestTrade = {
                        viewModel.requestDirectTrade(selectedRemotePlayer.uid)
                        selectedRemotePlayerUid = null
                    },
                    onOpenPrivateChat = {
                        val target = selectedRemotePlayer
                        selectedRemotePlayerUid = null
                        viewModel.openPrivateChat(target.uid, target.displayName)
                    },
                    onInviteParty = {
                        viewModel.inviteToLiveParty(selectedRemotePlayer.uid)
                        selectedRemotePlayerUid = null
                    },
                    onClose = { selectedRemotePlayerUid = null }
                )
            }
        }

        // (Active Live Party pill moved to Top-Left HUD status row so it never overlaps the Sosial button!)

        // Private 1-on-1 Chat Dialog
        activeDmPartner?.let { (partnerUid, partnerName) ->
            com.example.ui.panels.PrivateChatDialog(
                selfUid = viewModel.currentUserId,
                partnerName = partnerName,
                messages = privateChats[partnerUid].orEmpty(),
                onSend = viewModel::sendPrivateMessage,
                onClose = viewModel::closePrivateChat
            )
        }

        // Direct P2P Trade Dialog
        activeDirectTrade?.let { tradeSession ->
            com.example.ui.panels.DirectTradeDialog(
                session = tradeSession,
                save = state.save,
                onUpdateOffer = viewModel::updateDirectTradeOffer,
                onToggleReady = viewModel::toggleDirectTradeReady,
                onCancel = viewModel::cancelDirectTrade
            )
        }

        // Incoming Trade / Party / Friend Popup (✓ Setuju / ✕ Tolak)
        incomingPrompt?.let { prompt ->
            com.example.ui.panels.IncomingP2pPromptPopup(
                prompt = prompt,
                onAccept = { viewModel.respondToIncomingPrompt(true) },
                onDecline = { viewModel.respondToIncomingPrompt(false) }
            )
        }
        if (state.save.userId.isNotBlank() && !state.save.appearance.characterCreated) {
            com.example.ui.panels.CharacterCreationOverlay(
                suggestedName = state.save.displayName,
                onConfirm = viewModel::completeCharacterCreation
            )
        }
    }
}

@Composable
private fun HudMissionGridLayer(
    save: com.example.data.PlayerSave,
    claimableQuestCount: Int,
    isHidden: Boolean,
    activeWaypointLabel: String?,
    progressFor: (String) -> Int,
    onToggleHidden: () -> Unit,
    onGuideQuest: (com.example.data.QuestDef) -> Unit,
    onOpenQuests: () -> Unit
) {
    if (isHidden) {
        Surface(
            onClick = onToggleHidden,
            shape = RoundedCornerShape(8.dp),
            color = DeepForestBg.copy(alpha = 0.85f),
            border = BorderStroke(
                width = 1.6.dp,
                color = SovereignGold
            ),
            modifier = Modifier.testTag("hud_mission_expand_btn")
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Assignment,
                    contentDescription = "Tampilkan Misi",
                    tint = SovereignGold,
                    modifier = Modifier.size(14.dp)
                )
                Text(
                    text = ">",
                    style = MaterialTheme.typography.titleSmall,
                    fontSize = 15.sp,
                    color = SovereignGold,
                    fontWeight = FontWeight.Black
                )
                if (claimableQuestCount > 0) {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .background(MeadowEmerald, CircleShape)
                    )
                }
            }
        }
        return
    }

    val activeQuests = remember(save.claimedQuests, save.questProgress, save.houseLevel) {
        GameCatalog.quests
            .filter { !save.claimedQuests.contains(it.id) }
            .sortedWith(
                compareByDescending<com.example.data.QuestDef> { q ->
                    progressFor(q.id) >= q.target
                }.thenByDescending { q ->
                    progressFor(q.id) > 0
                }.thenBy { q ->
                    if (q.period == com.example.data.QuestPeriod.DAILY) 0 else 1
                }
            )
            .take(2)
    }

    Row(
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Surface(
            onClick = onOpenQuests,
            shape = RoundedCornerShape(8.dp),
            color = DeepForestBg.copy(alpha = 0.60f),
            border = BorderStroke(
                width = 1.dp,
                color = if (claimableQuestCount > 0) SovereignGold.copy(alpha = 0.85f) else ForestBorder.copy(alpha = 0.75f)
            ),
            modifier = Modifier
                .width(246.dp)
                .testTag("hud_mission_grid_layer")
        ) {
            Column {
                // Grid Header Bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(SovereignGold.copy(alpha = 0.16f))
                        .padding(horizontal = 7.dp, vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Assignment,
                            contentDescription = "Misi",
                            tint = SovereignGold,
                            modifier = Modifier.size(11.dp)
                        )
                        Text(
                            text = "MISI AKTIF",
                            style = MaterialTheme.typography.labelSmall,
                            fontSize = 9.5.sp,
                            color = SovereignGold,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    if (claimableQuestCount > 0) {
                        Text(
                            text = "$claimableQuestCount Klaim",
                            style = MaterialTheme.typography.labelSmall,
                            fontSize = 8.5.sp,
                            color = MeadowEmerald,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

            // Horizontal Grid Line
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(0.8.dp)
                    .background(ForestBorder.copy(alpha = 0.55f))
            )

            // Grid Cells for Active Missions
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp, vertical = 3.dp),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                if (activeQuests.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(ForestPanelSurface.copy(alpha = 0.52f), RoundedCornerShape(5.dp))
                            .padding(horizontal = 7.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "✓ Semua misi saat ini selesai!",
                            style = MaterialTheme.typography.labelSmall,
                            fontSize = 9.5.sp,
                            color = MeadowEmerald,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                } else {
                    activeQuests.forEach { q ->
                        val cur = progressFor(q.id).coerceAtMost(q.target)
                        val done = cur >= q.target
                        val ratio = if (q.target <= 0) 1f else (cur.toFloat() / q.target.toFloat()).coerceIn(0f, 1f)
                        val isGuided = activeWaypointLabel?.contains(q.title) == true

                        Surface(
                            shape = RoundedCornerShape(5.dp),
                            color = ForestPanelSurface.copy(alpha = 0.54f),
                            border = BorderStroke(
                                width = 0.8.dp,
                                color = when {
                                    isGuided -> LakeTurquoise.copy(alpha = 0.9f)
                                    done -> MeadowEmerald.copy(alpha = 0.78f)
                                    else -> ForestBorder.copy(alpha = 0.65f)
                                }
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 6.dp, vertical = 2.5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(1.5.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = q.title,
                                            style = MaterialTheme.typography.labelSmall,
                                            fontSize = 9.5.sp,
                                            color = if (done) MeadowEmerald else ParchmentText,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = if (done) "✓ Klaim" else "$cur/${q.target}",
                                            style = MaterialTheme.typography.labelSmall,
                                            fontSize = 9.sp,
                                            color = if (done) SovereignGold else LakeTurquoise,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    Text(
                                        text = q.description,
                                        style = MaterialTheme.typography.labelSmall,
                                        fontSize = 8.5.sp,
                                        color = MutedSageText,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    LinearProgressIndicator(
                                        progress = { ratio },
                                        color = if (done) MeadowEmerald else SovereignGold,
                                        trackColor = ForestBorder.copy(alpha = 0.35f),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(2.dp)
                                    )
                                }

                                // Tombol penunjuk arah kecil menuju lokasi misi
                                Surface(
                                    onClick = { onGuideQuest(q) },
                                    shape = RoundedCornerShape(5.dp),
                                    color = if (isGuided) LakeTurquoise else DeepForestBg.copy(alpha = 0.78f),
                                    border = BorderStroke(
                                        width = 0.8.dp,
                                        color = if (isGuided) DeepForestBg else SovereignGold.copy(alpha = 0.75f)
                                    ),
                                    modifier = Modifier
                                        .size(22.dp)
                                        .testTag("hud_quest_guide_${q.id}")
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Filled.Navigation,
                                            contentDescription = "Arahkan ke ${q.title}",
                                            tint = if (isGuided) DeepForestBg else SovereignGold,
                                            modifier = Modifier.size(13.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
        }

        // Tombol < hide misi aktif di luar sebelah kanan, lebih tebal & jelas
        Surface(
            onClick = onToggleHidden,
            shape = RoundedCornerShape(8.dp),
            color = DeepForestBg.copy(alpha = 0.88f),
            border = BorderStroke(1.6.dp, SovereignGold),
            modifier = Modifier
                .width(24.dp)
                .height(34.dp)
                .testTag("hud_mission_hide_btn")
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(
                    text = "<",
                    style = MaterialTheme.typography.titleSmall,
                    fontSize = 15.sp,
                    color = SovereignGold,
                    fontWeight = FontWeight.Black
                )
            }
        }
    }
}

@Composable
private fun HudMenuButton(
    icon: ImageVector,
    label: String,
    tag: String,
    hasBadge: Boolean,
    accentTint: Color = SovereignGold,
    drawableRes: Int? = null,
    onClick: () -> Unit
) {
    if (drawableRes != null) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .alpha(if (hasBadge) 0.94f else 0.84f)
                .testTag(tag)
        ) {
            Box(
                modifier = Modifier.size(44.dp),
                contentAlignment = Alignment.Center
            ) {
                Surface(
                    onClick = onClick,
                    shape = RoundedCornerShape(10.dp),
                    color = Color.Transparent,
                    modifier = Modifier.size(44.dp)
                ) {
                    androidx.compose.foundation.Image(
                        painter = androidx.compose.ui.res.painterResource(id = drawableRes),
                        contentDescription = label.ifBlank { "Peta" },
                        contentScale = androidx.compose.ui.layout.ContentScale.Fit,
                        modifier = Modifier.fillMaxSize()
                    )
                }
                if (hasBadge) {
                    Surface(
                        shape = CircleShape,
                        color = CrimsonAlert,
                        border = BorderStroke(1.dp, Color(0xFFFFF3C4)),
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(2.dp)
                            .size(10.dp)
                    ) {}
                }
            }
            if (label.isNotBlank()) {
                Surface(
                    shape = RoundedCornerShape(5.dp),
                    color = Color(0xC81A1007),
                    border = BorderStroke(0.6.dp, Color(0x66E8C36A))
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFFFFF8E7),
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        modifier = Modifier.padding(horizontal = 4.dp)
                    )
                }
            }
        }
        return
    }

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = Color.Transparent,
        border = BorderStroke(1.2.dp, if (hasBadge) accentTint else ForestBorder),
        modifier = Modifier
            .size(48.dp)
            .testTag(tag)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            ForestPanelSurface.copy(alpha = 0.92f),
                            DeepForestBg.copy(alpha = 0.90f)
                        )
                    )
                )
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = if (hasBadge) accentTint else ParchmentText,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (hasBadge) accentTint else MutedSageText,
                    maxLines = 1
                )
            }
            if (hasBadge) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(5.dp)
                        .size(8.dp)
                        .background(CrimsonAlert, CircleShape)
                )
            }
        }
    }
}

@Composable
private fun HouseNpcDialogBubble(
    dialog: HouseNpcDialogState,
    onDismiss: () -> Unit
) {
    val portraitRes = when (dialog.expression) {
        HouseNpcExpression.SMILE -> R.drawable.portrait_luna_smile
        HouseNpcExpression.HAPPY -> R.drawable.portrait_luna_happy
        HouseNpcExpression.SHY -> R.drawable.portrait_luna_shy
        HouseNpcExpression.SURPRISED -> R.drawable.portrait_luna_surprised
        HouseNpcExpression.SAD -> R.drawable.portrait_luna_sad
        HouseNpcExpression.POUT -> R.drawable.portrait_luna_pout
    }

    Surface(
        shape = RoundedCornerShape(12.dp),
        color = Color.Transparent,
        border = BorderStroke(1.8.dp, Color(0xFFC99B3B)),
        shadowElevation = 10.dp,
        modifier = Modifier
            .fillMaxWidth(0.46f)
            .widthIn(min = 240.dp, max = 380.dp)
            .clickable(onClick = onDismiss)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(
                            Color(0xFAFFF9EC),
                            Color(0xFAFDF3DE),
                            Color(0xFAF8EBD0)
                        )
                    )
                )
                .padding(horizontal = 10.dp, vertical = 8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = Color.Transparent,
                    border = BorderStroke(1.2.dp, Color(0xFFC99B3B).copy(alpha = 0.8f)),
                    modifier = Modifier.size(62.dp)
                ) {
                    Box(
                        contentAlignment = Alignment.BottomCenter,
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.radialGradient(
                                    colors = listOf(
                                        Color(0xFFFFFDF7),
                                        Color(0xFFEEDDC0)
                                    )
                                )
                            )
                    ) {
                        Image(
                            painter = painterResource(id = portraitRes),
                            contentDescription = dialog.speaker,
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = dialog.speaker,
                            color = Color(0xFF1A1410),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1
                        )
                        Text(
                            text = "Tutup ✕",
                            color = Color(0xFF4A3D2F),
                            fontSize = 9.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1
                        )
                    }
                    Text(
                        text = dialog.text,
                        color = Color(0xFF111111),
                        fontSize = 12.sp,
                        lineHeight = 16.sp,
                        softWrap = true,
                        maxLines = 4,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
    }
}
