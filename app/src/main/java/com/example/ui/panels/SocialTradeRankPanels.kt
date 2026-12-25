package com.example.ui.panels

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.ime
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material.icons.filled.SwitchAccount
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.foundation.Canvas
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.CharacterAppearance
import com.example.data.CosmeticCatalog
import com.example.data.GameCatalog
import com.example.data.NpcDef
import com.example.data.PartyMemberInfo
import com.example.data.PlayerSave
import com.example.data.PrivateChatMessage
import com.example.data.RealmProfile
import com.example.data.TradeListing
import com.example.data.UiState
import com.example.data.VillageMessage
import com.example.ui.game.drawHeroCharacter
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.DeepForestBg
import com.example.ui.theme.ForestBorder
import com.example.ui.theme.ForestCardSurface
import com.example.ui.theme.ForestPanelSurface
import com.example.ui.theme.LakeTurquoise
import com.example.ui.theme.MeadowEmerald
import com.example.ui.theme.MutedSageText
import com.example.ui.theme.ParchmentText
import com.example.ui.theme.SovereignGold

@Composable
fun QuestsPanel(
    save: PlayerSave,
    progressFor: (String) -> Int,
    onClaimQuest: (String) -> Unit,
    onClaimDailyLogin: () -> Unit = {},
    onEquipTitle: (Int) -> Unit = {},
    onClose: () -> Unit
) {
    var tab by remember { mutableIntStateOf(0) }
    val dailyQuests = remember { GameCatalog.quests.filter { it.period == com.example.data.QuestPeriod.DAILY } }
    val weeklyQuests = remember { GameCatalog.quests.filter { it.period == com.example.data.QuestPeriod.WEEKLY } }
    val dailyReady = dailyQuests.count { !save.claimedQuests.contains(it.id) && progressFor(it.id) >= it.target }
    val weeklyReady = weeklyQuests.count { !save.claimedQuests.contains(it.id) && progressFor(it.id) >= it.target }
    val canClaimLogin = com.example.data.RetentionCatalog.canClaimDailyLogin(save)
    val nextLoginDay = com.example.data.RetentionCatalog.nextLoginDay(save)
    val currentTitleIdx = (save.questProgress[com.example.data.RetentionCatalog.KEY_EQUIPPED_TITLE_IDX] ?: 0L).toInt()

    PanelModalFrame(
        title = "Misi, Login 7 Hari & Gelar",
        subtitle = "Gelar Aktif: «${save.activeDisplayTitle}» • Selesaikan misi & login harian",
        icon = Icons.Filled.Assignment,
        gold = save.gold,
        onClose = onClose
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            PanelTabRow(
                tabs = listOf(
                    if (dailyReady > 0) "Harian • $dailyReady!" else "Harian",
                    if (canClaimLogin) "Login 7H • 1!" else "Login 7H",
                    "Gelar",
                    if (weeklyReady > 0) "Mingguan • $weeklyReady!" else "Mingguan"
                ),
                selectedIndex = tab,
                onSelect = { tab = it }
            )
            Spacer(modifier = Modifier.height(10.dp))

            when (tab) {
                0, 3 -> {
                    val shownQuests = if (tab == 0) dailyQuests else weeklyQuests
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        items(shownQuests, key = { it.id }) { q ->
                            val cur = progressFor(q.id).coerceAtMost(q.target)
                            val claimed = save.claimedQuests.contains(q.id)
                            val ready = !claimed && cur >= q.target
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = ForestCardSurface,
                                border = BorderStroke(
                                    if (ready) 1.6.dp else 1.dp,
                                    if (ready) SovereignGold else if (claimed) MeadowEmerald.copy(alpha = 0.5f) else ForestBorder
                                )
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(q.title, style = MaterialTheme.typography.titleMedium, color = ParchmentText, fontWeight = FontWeight.Bold)
                                        Text(q.description, style = MaterialTheme.typography.bodySmall, color = MutedSageText)
                                        Spacer(modifier = Modifier.height(6.dp))
                                        LinearProgressIndicator(
                                            progress = { (cur.toFloat() / q.target.toFloat()).coerceIn(0f, 1f) },
                                            color = if (ready || claimed) MeadowEmerald else SovereignGold,
                                            trackColor = DeepForestBg,
                                            modifier = Modifier
                                                .fillMaxWidth(0.85f)
                                                .height(7.dp)
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        val itemText = q.itemReward?.let { " • +${it.second} ${GameCatalog.itemById[it.first]?.name}" } ?: ""
                                        Text(
                                            text = "Progres $cur/${q.target} • Hadiah: +${q.goldReward}G, +${q.powerBonus} Kekuasaan$itemText",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = SovereignGold
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(10.dp))
                                    when {
                                        claimed -> {
                                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                                Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = MeadowEmerald)
                                                Text("Selesai", color = MeadowEmerald, style = MaterialTheme.typography.labelLarge)
                                            }
                                        }
                                        ready -> {
                                            Button(
                                                onClick = { onClaimQuest(q.id) },
                                                colors = ButtonDefaults.buttonColors(containerColor = SovereignGold, contentColor = DeepForestBg),
                                                modifier = Modifier
                                                    .height(44.dp)
                                                    .testTag("claim_quest_${q.id}")
                                            ) {
                                                Text("Klaim", fontWeight = FontWeight.Bold)
                                            }
                                        }
                                        else -> {
                                            Text("$cur/${q.target}", color = MutedSageText, style = MaterialTheme.typography.labelLarge)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                1 -> {
                    // 7-Day Login Rewards Tab
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        items(com.example.data.RetentionCatalog.loginRewards, key = { it.day }) { reward ->
                            val isCurrent = reward.day == nextLoginDay
                            val isClaimed = if (canClaimLogin) reward.day < nextLoginDay else reward.day <= nextLoginDay
                            val itemName = GameCatalog.itemById[reward.itemId]?.name ?: reward.itemId
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = if (isCurrent && canClaimLogin) DeepForestBg else ForestCardSurface,
                                border = BorderStroke(
                                    if (isCurrent && canClaimLogin) 1.8.dp else 1.dp,
                                    when {
                                        isCurrent && canClaimLogin -> SovereignGold
                                        isClaimed -> MeadowEmerald.copy(alpha = 0.6f)
                                        else -> ForestBorder
                                    }
                                )
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "${reward.title}${if (reward.day == 7) " (Hadiah Utama!)" else ""}",
                                            style = MaterialTheme.typography.titleSmall,
                                            color = if (reward.day == 7) SovereignGold else ParchmentText,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = "+${reward.goldReward} Emas • +${reward.xpReward} XP • +${reward.itemQty} $itemName",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MutedSageText
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    when {
                                        isClaimed -> {
                                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                                Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = MeadowEmerald)
                                                Text("Diklaim", color = MeadowEmerald, style = MaterialTheme.typography.labelMedium)
                                            }
                                        }
                                        isCurrent && canClaimLogin -> {
                                            Button(
                                                onClick = onClaimDailyLogin,
                                                colors = ButtonDefaults.buttonColors(containerColor = SovereignGold, contentColor = DeepForestBg),
                                                modifier = Modifier.height(40.dp)
                                            ) {
                                                Text("Klaim", fontWeight = FontWeight.Bold)
                                            }
                                        }
                                        else -> {
                                            Text("Hari ${reward.day}", color = MutedSageText, style = MaterialTheme.typography.labelMedium)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                else -> {
                    // Achievement Titles Tab
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        items(com.example.data.RetentionCatalog.achievementTitles, key = { it.index }) { titleDef ->
                            val unlocked = titleDef.isUnlocked(save)
                            val equipped = currentTitleIdx == titleDef.index
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = if (equipped) DeepForestBg else ForestCardSurface,
                                border = BorderStroke(
                                    if (equipped) 1.8.dp else 1.dp,
                                    if (equipped) SovereignGold else if (unlocked) Color(titleDef.colorHex).copy(alpha = 0.6f) else ForestBorder
                                )
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "«${titleDef.title}»",
                                            style = MaterialTheme.typography.titleSmall,
                                            color = if (unlocked) Color(titleDef.colorHex) else MutedSageText,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            text = titleDef.requirementText,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MutedSageText
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    when {
                                        equipped -> {
                                            Text("Dipakai", color = MeadowEmerald, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                                        }
                                        unlocked -> {
                                            Button(
                                                onClick = { onEquipTitle(titleDef.index) },
                                                colors = ButtonDefaults.buttonColors(containerColor = SovereignGold, contentColor = DeepForestBg),
                                                modifier = Modifier.height(38.dp)
                                            ) {
                                                Text("Pakai", fontWeight = FontWeight.Bold)
                                            }
                                        }
                                        else -> {
                                            Text("Terkunci", color = MutedSageText, style = MaterialTheme.typography.labelMedium)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SocialPanel(
    save: PlayerSave,
    currentUserId: String,
    chatState: UiState<List<VillageMessage>>,
    onlinePlayers: List<PartyMemberInfo> = emptyList(),
    friends: Map<String, String> = emptyMap(),
    privateChats: Map<String, List<PrivateChatMessage>> = emptyMap(),
    unreadDmUids: Set<String> = emptySet(),
    onSendChat: (String) -> Unit,
    onDeleteChat: (String) -> Unit,
    onSendPrivateChat: (String, String) -> Unit = { _, _ -> },
    onMarkDmRead: (String) -> Unit = {},
    onTalkNpc: (String) -> Unit,
    onGiftNpc: (String) -> Unit,
    onClose: () -> Unit
) {
    var tab by remember { mutableIntStateOf(0) }
    var draft by remember { mutableStateOf("") }
    var selectedDmPartner by remember { mutableStateOf<Pair<String, String>?>(null) }
    var dmDraft by remember { mutableStateOf("") }
    val imeVisible = WindowInsets.ime.getBottom(LocalDensity.current) > 0

    PanelModalFrame(
        title = "Sosial & Alun-Alun",
        subtitle = "Obrolan umum, Chat Pribadi antar player & persahabatan warga desa",
        icon = Icons.Filled.Forum,
        gold = save.gold,
        onClose = onClose
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            if (!imeVisible) {
                val dmLabel = if (unreadDmUids.isNotEmpty()) "Chat Pribadi (${unreadDmUids.size})" else "Chat Pribadi"
                PanelTabRow(
                    tabs = listOf("Obrolan Live", dmLabel, "Warga Desa (${GameCatalog.npcs.size})"),
                    selectedIndex = tab,
                    onSelect = {
                        tab = it
                        if (it != 1) selectedDmPartner = null
                    }
                )
                Spacer(modifier = Modifier.height(10.dp))
            }

            if (tab == 0) {
                Column(modifier = Modifier.fillMaxSize()) {
                    Box(modifier = Modifier.weight(1f)) {
                        when (chatState) {
                            is UiState.Loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                CircularProgressIndicator(color = SovereignGold)
                            }
                            is UiState.Error -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                Text(chatState.message, color = CrimsonAlert)
                            }
                            is UiState.Success -> {
                                if (chatState.data.isEmpty()) {
                                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                        Text("Belum ada obrolan. Sapalah pemain lain di Lembah Agung!", color = MutedSageText)
                                    }
                                } else {
                                    LazyColumn(
                                        verticalArrangement = Arrangement.spacedBy(6.dp),
                                        reverseLayout = true,
                                        modifier = Modifier.fillMaxSize()
                                    ) {
                                        items(chatState.data, key = { it.id }) { msg ->
                                            val isMine = msg.senderId == currentUserId
                                            val bubbleBg = if (isMine) Color(0xFFE0F4E5) else Color(0xFFE3F2F8)
                                            val bubbleBorder = if (isMine) MeadowEmerald.copy(alpha = 0.78f) else LakeTurquoise.copy(alpha = 0.78f)
                                            val headerBg = if (isMine) MeadowEmerald.copy(alpha = 0.16f) else LakeTurquoise.copy(alpha = 0.15f)
                                            val dividerCol = if (isMine) MeadowEmerald.copy(alpha = 0.35f) else LakeTurquoise.copy(alpha = 0.35f)
                                            val nameCol = if (isMine) Color(0xFF146339) else LakeTurquoise

                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = if (isMine) Arrangement.End else Arrangement.Start
                                            ) {
                                                Surface(
                                                    shape = RoundedCornerShape(9.dp),
                                                    color = bubbleBg,
                                                    border = BorderStroke(1.2.dp, bubbleBorder),
                                                    modifier = Modifier.widthIn(min = 110.dp, max = 340.dp)
                                                ) {
                                                    Column(modifier = Modifier.width(IntrinsicSize.Max)) {
                                                        // Grid Header: Nama, Gelar & tombol hapus (jika milik sendiri)
                                                        Row(
                                                            modifier = Modifier
                                                                .fillMaxWidth()
                                                                .background(headerBg)
                                                                .padding(horizontal = 9.dp, vertical = 4.dp),
                                                            verticalAlignment = Alignment.CenterVertically,
                                                            horizontalArrangement = Arrangement.SpaceBetween
                                                        ) {
                                                            Row(
                                                                verticalAlignment = Alignment.CenterVertically,
                                                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                                                                modifier = Modifier.weight(1f, fill = false)
                                                            ) {
                                                                Text(
                                                                    text = msg.senderName,
                                                                    style = MaterialTheme.typography.labelLarge,
                                                                    color = nameCol,
                                                                    fontWeight = FontWeight.Bold,
                                                                    maxLines = 1,
                                                                    overflow = TextOverflow.Ellipsis
                                                                )
                                                                if (msg.senderTitle.isNotBlank()) {
                                                                    Text(
                                                                        text = "[${msg.senderTitle}]",
                                                                        style = MaterialTheme.typography.labelSmall,
                                                                        color = SovereignGold,
                                                                        maxLines = 1,
                                                                        overflow = TextOverflow.Ellipsis
                                                                    )
                                                                }
                                                            }
                                                            if (isMine) {
                                                                Spacer(modifier = Modifier.width(6.dp))
                                                                IconButton(
                                                                    onClick = { onDeleteChat(msg.id) },
                                                                    modifier = Modifier.size(20.dp)
                                                                ) {
                                                                    Icon(
                                                                        Icons.Filled.Delete,
                                                                        contentDescription = "Hapus Pesan",
                                                                        tint = MutedSageText,
                                                                        modifier = Modifier.size(14.dp)
                                                                    )
                                                                }
                                                            }
                                                        }

                                                        // Garis pemisah grid tipis
                                                        Box(
                                                            modifier = Modifier
                                                                .fillMaxWidth()
                                                                .height(0.8.dp)
                                                                .background(dividerCol)
                                                        )

                                                        // Isi chat menyesuaikan panjang pesan
                                                        Text(
                                                            text = msg.text,
                                                            style = MaterialTheme.typography.bodyMedium,
                                                            color = ParchmentText,
                                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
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

                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = draft,
                            onValueChange = { if (it.length <= 200) draft = it },
                            placeholder = { Text("Tulis pesan ke alun-alun...") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                            keyboardActions = KeyboardActions(
                                onSend = {
                                    if (draft.isNotBlank()) {
                                        onSendChat(draft)
                                        draft = ""
                                    }
                                }
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("village_chat_input")
                        )
                        Button(
                            onClick = {
                                if (draft.isNotBlank()) {
                                    onSendChat(draft)
                                    draft = ""
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = SovereignGold, contentColor = DeepForestBg),
                            modifier = Modifier
                                .height(54.dp)
                                .testTag("send_chat_button")
                        ) {
                            Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Kirim Pesan")
                        }
                    }
                }
            } else if (tab == 1) {
                // TAB CHAT PRIBADI: Pilih player dulu -> klik nama -> baru muncul pesan pribadi!
                val partner = selectedDmPartner
                if (partner == null) {
                    val onlineMap = onlinePlayers.associateBy { it.uid }
                    val candidateUids = linkedSetOf<String>()
                    unreadDmUids.forEach { if (it != currentUserId) candidateUids.add(it) }
                    onlinePlayers.forEach { if (it.uid != currentUserId) candidateUids.add(it.uid) }
                    privateChats.keys.forEach { if (it != currentUserId) candidateUids.add(it) }
                    friends.keys.forEach { if (it != currentUserId) candidateUids.add(it) }

                    val sortedCandidates = candidateUids.toList().sortedWith(
                        compareByDescending<String> { unreadDmUids.contains(it) }
                            .thenByDescending { onlineMap.containsKey(it) }
                            .thenByDescending { privateChats[it]?.lastOrNull()?.ts ?: 0L }
                    )

                    if (sortedCandidates.isEmpty()) {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text(
                                text = "Belum ada pemain lain online atau daftar teman.\nKetuk pemain di peta untuk Tambah Teman atau mulai Chat Pribadi!",
                                color = MutedSageText,
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    } else {
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            items(sortedCandidates, key = { it }) { uid ->
                                val onlineInfo = onlineMap[uid]
                                val lastMsg = privateChats[uid]?.lastOrNull()
                                val name = onlineInfo?.displayName
                                    ?: friends[uid]
                                    ?: lastMsg?.let { if (it.fromUid == uid) it.fromName else null }
                                    ?: "Petualang"
                                val isOnline = onlineInfo != null
                                val isUnread = unreadDmUids.contains(uid)
                                val isFriend = friends.containsKey(uid)
                                Surface(
                                    onClick = {
                                        selectedDmPartner = uid to name
                                        onMarkDmRead(uid)
                                    },
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (isUnread) Color(0xFFEAF7EE) else ForestCardSurface,
                                    border = BorderStroke(
                                        if (isUnread) 1.6.dp else 1.dp,
                                        if (isUnread) MeadowEmerald else if (isOnline) LakeTurquoise.copy(alpha = 0.7f) else ForestBorder
                                    )
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 12.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(11.dp)
                                                    .background(
                                                        if (isOnline) MeadowEmerald else MutedSageText.copy(alpha = 0.5f),
                                                        CircleShape
                                                    )
                                            )
                                            Column(modifier = Modifier.weight(1f)) {
                                                val badge = buildString {
                                                    if (isOnline) append("Online")
                                                    if (isFriend) {
                                                        if (isNotEmpty()) append(" • ")
                                                        append("Teman")
                                                    }
                                                }
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                                ) {
                                                    Text(
                                                        text = name,
                                                        style = MaterialTheme.typography.titleSmall,
                                                        color = ParchmentText,
                                                        fontWeight = FontWeight.Bold,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                    if (badge.isNotBlank()) {
                                                        Text(
                                                            text = badge,
                                                            style = MaterialTheme.typography.labelSmall,
                                                            color = if (isOnline) MeadowEmerald else SovereignGold
                                                        )
                                                    }
                                                }
                                                Text(
                                                    text = lastMsg?.text ?: "Ketuk untuk membuka pesan pribadi...",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = if (isUnread) ParchmentText else MutedSageText,
                                                    fontWeight = if (isUnread) FontWeight.SemiBold else FontWeight.Normal,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                        }
                                        if (isUnread) {
                                            Surface(
                                                shape = RoundedCornerShape(8.dp),
                                                color = CrimsonAlert
                                            ) {
                                                Text(
                                                    text = "BARU",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = Color.White,
                                                    fontWeight = FontWeight.Bold,
                                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                )
                                            }
                                        } else {
                                            Text(
                                                text = "Buka ›",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = LakeTurquoise,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                } else {
                    // Thread pesan pribadi bersama player yang diklik (ala WhatsApp: kita kanan, lawan kiri)
                    val dmList = privateChats[partner.first].orEmpty().asReversed()
                    LaunchedEffect(partner.first, dmList.size) {
                        onMarkDmRead(partner.first)
                    }
                    Column(modifier = Modifier.fillMaxSize()) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = ForestCardSurface,
                            border = BorderStroke(1.dp, LakeTurquoise.copy(alpha = 0.7f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                OutlinedButton(
                                    onClick = { selectedDmPartner = null },
                                    border = BorderStroke(1.dp, ForestBorder),
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                                    modifier = Modifier.height(30.dp)
                                ) {
                                    Text("← Daftar Player", style = MaterialTheme.typography.labelSmall, color = ParchmentText)
                                }
                                Text(
                                    text = "💬 ${partner.second}",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = LakeTurquoise,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Box(modifier = Modifier.weight(1f)) {
                            if (dmList.isEmpty()) {
                                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                    Text("Belum ada pesan dengan ${partner.second}. Mulailah menyapa!", color = MutedSageText)
                                }
                            } else {
                                LazyColumn(
                                    verticalArrangement = Arrangement.spacedBy(6.dp),
                                    reverseLayout = true,
                                    modifier = Modifier.fillMaxSize()
                                ) {
                                    itemsIndexed(dmList, key = { idx, m -> "${m.ts}_${m.fromUid}_$idx" }) { _, m ->
                                        val isMine = m.fromUid == currentUserId
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = if (isMine) Arrangement.End else Arrangement.Start
                                        ) {
                                            Surface(
                                                shape = RoundedCornerShape(10.dp),
                                                color = if (isMine) Color(0xFFE0F4E5) else Color(0xFFE3F2F8),
                                                border = BorderStroke(1.dp, if (isMine) MeadowEmerald else LakeTurquoise),
                                                modifier = Modifier.widthIn(min = 90.dp, max = 320.dp)
                                            ) {
                                                Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)) {
                                                    Text(
                                                        text = if (isMine) "Kamu" else m.fromName.ifBlank { partner.second },
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = if (isMine) Color(0xFF146339) else LakeTurquoise,
                                                        fontWeight = FontWeight.Bold
                                                    )
                                                    Text(
                                                        text = m.text,
                                                        style = MaterialTheme.typography.bodyMedium,
                                                        color = ParchmentText
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = dmDraft,
                                onValueChange = { if (it.length <= 180) dmDraft = it },
                                placeholder = { Text("Tulis pesan ke ${partner.second}...") },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                                keyboardActions = KeyboardActions(
                                    onSend = {
                                        if (dmDraft.isNotBlank()) {
                                            onSendPrivateChat(partner.first, dmDraft)
                                            dmDraft = ""
                                        }
                                    }
                                ),
                                modifier = Modifier.weight(1f)
                            )
                            Button(
                                onClick = {
                                    if (dmDraft.isNotBlank()) {
                                        onSendPrivateChat(partner.first, dmDraft)
                                        dmDraft = ""
                                    }
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = LakeTurquoise, contentColor = DeepForestBg),
                                modifier = Modifier.height(54.dp)
                            ) {
                                Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Kirim Pesan Pribadi")
                            }
                        }
                    }
                }
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(GameCatalog.npcs, key = { it.id }) { npc ->
                        val affinity = save.npcAffinity[npc.id] ?: 0L
                        val favName = GameCatalog.itemById[npc.favoriteItemId]?.name ?: npc.favoriteItemId
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = ForestCardSurface,
                            border = BorderStroke(1.dp, ForestBorder)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Text("${npc.name} (${npc.role})", style = MaterialTheme.typography.titleMedium, color = ParchmentText)
                                        Icon(Icons.Filled.Favorite, contentDescription = null, tint = CrimsonAlert, modifier = Modifier.size(16.dp))
                                        Text("$affinity", color = SovereignGold, style = MaterialTheme.typography.labelLarge)
                                    }
                                    Text(npc.tip, style = MaterialTheme.typography.bodySmall, color = MutedSageText)
                                    Text("Favorit: $favName (Stok: ${save.countOf(npc.favoriteItemId)})", style = MaterialTheme.typography.labelSmall, color = LakeTurquoise)
                                }
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    OutlinedButton(
                                        onClick = { onTalkNpc(npc.id) },
                                        border = BorderStroke(1.dp, MeadowEmerald),
                                        modifier = Modifier.height(48.dp)
                                    ) {
                                        Text("Sapa", color = MeadowEmerald)
                                    }
                                    Button(
                                        onClick = { onGiftNpc(npc.id) },
                                        enabled = save.countOf(npc.favoriteItemId) > 0,
                                        colors = ButtonDefaults.buttonColors(containerColor = SovereignGold, contentColor = DeepForestBg),
                                        modifier = Modifier.height(48.dp)
                                    ) {
                                        Icon(Icons.Filled.CardGiftcard, contentDescription = "Hadiah", modifier = Modifier.size(18.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun NpcDialogPanel(
    npc: NpcDef,
    save: PlayerSave,
    onTalk: () -> Unit,
    onGift: () -> Unit,
    onOpenShortcut: () -> Unit,
    onClose: () -> Unit
) {
    val affinity = save.npcAffinity[npc.id] ?: 0L
    val favName = GameCatalog.itemById[npc.favoriteItemId]?.name ?: npc.favoriteItemId
    val shortcutLabel = when (npc.id) {
        "smith_raka" -> "Buka Upgrade Alat"
        "merchant_sari" -> "Buka Toko Benih & Ternak"
        "elder_arya" -> "Lihat Papan Misi"
        "commander_bima" -> "Buka Arena Raid Bos"
        else -> "Tutup"
    }

    PanelModalFrame(
        title = npc.name,
        subtitle = "${npc.role} • Persahabatan ♥ $affinity",
        icon = Icons.Filled.Forum,
        gold = save.gold,
        onClose = onClose
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = ForestCardSurface,
                border = BorderStroke(1.dp, SovereignGold.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("\"${npc.greeting}\"", style = MaterialTheme.typography.bodyLarge, color = ParchmentText)
                    Spacer(modifier = Modifier.height(10.dp))
                    Text("Tips: ${npc.tip}", style = MaterialTheme.typography.bodyMedium, color = SovereignGold)
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onTalk,
                    border = BorderStroke(1.dp, MeadowEmerald),
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                ) {
                    Text("Berbincang (+5 ♥)", color = MeadowEmerald)
                }
                Button(
                    onClick = onGift,
                    enabled = save.countOf(npc.favoriteItemId) > 0,
                    colors = ButtonDefaults.buttonColors(containerColor = SovereignGold, contentColor = DeepForestBg),
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                ) {
                    Text("Beri $favName (+25 ♥)")
                }
                if (npc.id != "angler_laras") {
                    Button(
                        onClick = onOpenShortcut,
                        colors = ButtonDefaults.buttonColors(containerColor = LakeTurquoise, contentColor = DeepForestBg),
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                    ) {
                        Text(shortcutLabel, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
        }
    }
}

@Composable
fun TradeMarketPanel(
    save: PlayerSave,
    currentUserId: String,
    openTradesState: UiState<List<TradeListing>>,
    myTradesState: UiState<List<TradeListing>>,
    onCreateTrade: (String, Int, Int) -> Unit,
    onBuyTrade: (TradeListing) -> Unit,
    onCancelTrade: (TradeListing) -> Unit,
    onClaimGold: (TradeListing) -> Unit,
    onClose: () -> Unit
) {
    var tab by remember { mutableIntStateOf(0) }
    val ownedItems = remember(save.inventory) { GameCatalog.items.filter { save.countOf(it.id) > 0 } }
    var selectedItemId by remember(ownedItems) { mutableStateOf(ownedItems.firstOrNull()?.id ?: "") }
    var qtyText by remember { mutableStateOf("1") }
    var priceText by remember { mutableStateOf("50") }

    PanelModalFrame(
        title = "Pasar Trade Antar Pemain",
        subtitle = "Jual beli sumber daya secara real-time dengan penguasa lain",
        icon = Icons.Filled.Storefront,
        gold = save.gold,
        onClose = onClose
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            PanelTabRow(
                tabs = listOf("Pasar Terbuka", "Jual Barang", "Daganganku"),
                selectedIndex = tab,
                onSelect = { tab = it }
            )
            Spacer(modifier = Modifier.height(10.dp))

            when (tab) {
                0 -> {
                    when (openTradesState) {
                        is UiState.Loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(color = SovereignGold)
                        }
                        is UiState.Error -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text(openTradesState.message, color = CrimsonAlert)
                        }
                        is UiState.Success -> {
                            val listings = openTradesState.data
                            if (listings.isEmpty()) {
                                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                    Text("Belum ada barang dijual pemain. Jadilah yang pertama di tab Jual Barang!", color = MutedSageText)
                                }
                            } else {
                                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    items(listings, key = { it.id }) { listing ->
                                        val itemDef = GameCatalog.itemById[listing.itemId]
                                        val isMine = listing.sellerId == currentUserId
                                        Surface(
                                            shape = RoundedCornerShape(14.dp),
                                            color = ForestCardSurface,
                                            border = BorderStroke(1.dp, if (isMine) LakeTurquoise else ForestBorder)
                                        ) {
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(12.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(
                                                        text = "${listing.quantity}x ${itemDef?.name ?: listing.itemId}",
                                                        style = MaterialTheme.typography.titleMedium,
                                                        color = ParchmentText
                                                    )
                                                    Text(
                                                        text = "Penjual: ${listing.sellerName}${if (isMine) " (Kamu)" else ""}",
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = MutedSageText
                                                    )
                                                }
                                                if (isMine) {
                                                    OutlinedButton(
                                                        onClick = { onCancelTrade(listing) },
                                                        border = BorderStroke(1.dp, CrimsonAlert),
                                                        modifier = Modifier.height(48.dp)
                                                    ) {
                                                        Text("Batal", color = CrimsonAlert)
                                                    }
                                                } else {
                                                    Button(
                                                        onClick = { onBuyTrade(listing) },
                                                        enabled = save.gold >= listing.priceGold,
                                                        colors = ButtonDefaults.buttonColors(containerColor = SovereignGold, contentColor = DeepForestBg),
                                                        modifier = Modifier
                                                            .height(48.dp)
                                                            .testTag("buy_trade_${listing.id}")
                                                    ) {
                                                        Text("Beli ${listing.priceGold}G", fontWeight = FontWeight.Bold)
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                1 -> {
                    if (ownedItems.isEmpty()) {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text("Tasmu kosong. Kumpulkan kayu, bijih, hasil panen, atau ikan dulu!", color = MutedSageText)
                        }
                    } else {
                        Row(
                            modifier = Modifier.fillMaxSize(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            // Left: Select item from inventory
                            LazyColumn(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                items(ownedItems, key = { it.id }) { item ->
                                    val selected = item.id == selectedItemId
                                    Surface(
                                        onClick = {
                                            selectedItemId = item.id
                                            val suggested = (item.sellPrice * 1.4).toInt().coerceAtLeast(5)
                                            priceText = suggested.toString()
                                            qtyText = "1"
                                        },
                                        shape = RoundedCornerShape(12.dp),
                                        color = if (selected) SovereignGold.copy(alpha = 0.22f) else ForestCardSurface,
                                        border = BorderStroke(1.dp, if (selected) SovereignGold else ForestBorder),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(item.name, color = ParchmentText, style = MaterialTheme.typography.titleSmall)
                                            Text("Stok: ${save.countOf(item.id)}", color = SovereignGold, style = MaterialTheme.typography.labelMedium)
                                        }
                                    }
                                }
                            }

                            // Right: Form to list item
                            val chosen = GameCatalog.itemById[selectedItemId]
                            val maxStock = save.countOf(selectedItemId)
                            Surface(
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(14.dp),
                                color = ForestCardSurface,
                                border = BorderStroke(1.dp, ForestBorder)
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Text(
                                        text = "Jual: ${chosen?.name ?: "-"}",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = SovereignGold
                                    )
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        OutlinedTextField(
                                            value = qtyText,
                                            onValueChange = { s -> qtyText = s.filter { it.isDigit() }.take(3) },
                                            label = { Text("Jumlah (maks $maxStock)") },
                                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                            singleLine = true,
                                            modifier = Modifier.weight(1f)
                                        )
                                        OutlinedTextField(
                                            value = priceText,
                                            onValueChange = { s -> priceText = s.filter { it.isDigit() }.take(6) },
                                            label = { Text("Harga Total (G)") },
                                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                            singleLine = true,
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                    Button(
                                        onClick = {
                                            val q = qtyText.toIntOrNull() ?: 0
                                            val p = priceText.toIntOrNull() ?: 0
                                            if (selectedItemId.isNotBlank() && q in 1..maxStock && p >= 1) {
                                                onCreateTrade(selectedItemId, q, p)
                                                tab = 2
                                            }
                                        },
                                        enabled = selectedItemId.isNotBlank() && (qtyText.toIntOrNull() ?: 0) in 1..maxStock && (priceText.toIntOrNull() ?: 0) >= 1,
                                        colors = ButtonDefaults.buttonColors(containerColor = MeadowEmerald, contentColor = DeepForestBg),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(50.dp)
                                            .testTag("publish_trade_button")
                                    ) {
                                        Text("Pasang di Pasar Pemain", fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }
                else -> {
                    when (myTradesState) {
                        is UiState.Loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(color = SovereignGold)
                        }
                        is UiState.Error -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text(myTradesState.message, color = CrimsonAlert)
                        }
                        is UiState.Success -> {
                            val mine = myTradesState.data
                            if (mine.isEmpty()) {
                                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                    Text("Belum ada riwayat daganganmu.", color = MutedSageText)
                                }
                            } else {
                                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    items(mine, key = { it.id }) { listing ->
                                        val itemName = GameCatalog.itemById[listing.itemId]?.name ?: listing.itemId
                                        val claimable = listing.status == "SOLD" && !listing.sellerClaimed
                                        Surface(
                                            shape = RoundedCornerShape(14.dp),
                                            color = ForestCardSurface,
                                            border = BorderStroke(1.dp, if (claimable) SovereignGold else ForestBorder)
                                        ) {
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(12.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text("${listing.quantity}x $itemName • ${listing.priceGold}G", style = MaterialTheme.typography.titleSmall, color = ParchmentText)
                                                    val statusLabel = when {
                                                        listing.status == "OPEN" -> "Aktif di Pasar"
                                                        listing.status == "SOLD" && !listing.sellerClaimed -> "Terjual ke ${listing.buyerName ?: "Pemain"}! Klaim emasmu!"
                                                        listing.status == "SOLD" -> "Selesai (Dibeli ${listing.buyerName ?: "Pemain"})"
                                                        else -> "Dibatalkan"
                                                    }
                                                    Text(statusLabel, style = MaterialTheme.typography.bodySmall, color = if (claimable) SovereignGold else MutedSageText)
                                                }
                                                when {
                                                    claimable -> {
                                                        Button(
                                                            onClick = { onClaimGold(listing) },
                                                            colors = ButtonDefaults.buttonColors(containerColor = SovereignGold, contentColor = DeepForestBg),
                                                            modifier = Modifier.height(48.dp)
                                                        ) {
                                                            Text("Klaim +${listing.priceGold}G", fontWeight = FontWeight.Bold)
                                                        }
                                                    }
                                                    listing.status == "OPEN" -> {
                                                        OutlinedButton(
                                                            onClick = { onCancelTrade(listing) },
                                                            border = BorderStroke(1.dp, CrimsonAlert),
                                                            modifier = Modifier.height(48.dp)
                                                        ) {
                                                            Text("Batalkan", color = CrimsonAlert)
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun LeaderboardPanel(
    save: PlayerSave,
    currentUserId: String,
    leaderboardState: UiState<List<RealmProfile>>,
    onClose: () -> Unit
) {
    PanelModalFrame(
        title = "Peringkat Penguasa Terkuat",
        subtitle = "Bangun Istana Agung, struktur kerajaan & kekayaan untuk merebut takhta #1",
        icon = Icons.Filled.EmojiEvents,
        gold = save.gold,
        onClose = onClose
    ) {
        when (leaderboardState) {
            is UiState.Loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = SovereignGold)
            }
            is UiState.Error -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(leaderboardState.message, color = CrimsonAlert)
            }
            is UiState.Success -> {
                val profiles = leaderboardState.data
                if (profiles.isEmpty()) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("Belum ada penguasa tercatat.", color = MutedSageText)
                    }
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        contentPadding = PaddingValues(bottom = 8.dp)
                    ) {
                        itemsIndexed(profiles, key = { _, p -> p.userId }) { idx, profile ->
                            val rank = idx + 1
                            val isMe = profile.userId == currentUserId
                            val rankColor = when (rank) {
                                1 -> SovereignGold
                                2 -> Color(0xFFD5DDE5)
                                3 -> Color(0xFFE09F67)
                                else -> MutedSageText
                            }
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = if (isMe) SovereignGold.copy(alpha = 0.16f) else ForestCardSurface,
                                border = BorderStroke(1.5.dp, if (rank == 1 || isMe) SovereignGold else ForestBorder)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(36.dp)
                                                .background(rankColor.copy(alpha = 0.22f), CircleShape),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text("#$rank", color = rankColor, fontWeight = FontWeight.Bold)
                                        }
                                        // Mini dressed character portrait reflecting public outfit & hat
                                        Box(
                                            modifier = Modifier
                                                .size(44.dp)
                                                .background(DeepForestBg, CircleShape),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Canvas(modifier = Modifier.fillMaxSize()) {
                                                drawHeroCharacter(
                                                    cx = size.width / 2f,
                                                    cy = size.height * 0.68f,
                                                    appearance = CharacterAppearance(
                                                        outfitId = profile.outfitId,
                                                        hatId = profile.hatId
                                                    ),
                                                    facingX = 0f,
                                                    facingY = 1f,
                                                    walkPhase = 0f,
                                                    moving = false,
                                                    swingTimer = 0f,
                                                    worldTime = 0f,
                                                    scale = 0.62f,
                                                    showShadow = false
                                                )
                                            }
                                        }
                                        Column {
                                            Text(
                                                text = "${profile.displayName}${if (isMe) " (Kamu)" else ""}",
                                                style = MaterialTheme.typography.titleMedium,
                                                color = ParchmentText
                                            )
                                            val outfitLabel = CosmeticCatalog.byId[profile.outfitId]?.name ?: "Tunik Perintis"
                                            Text(
                                                text = "${profile.title} • Rumah Lv.${profile.houseLevel} • $outfitLabel",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MutedSageText,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                    Column(horizontalAlignment = Alignment.End) {
                                        Text(
                                            text = "${profile.powerScore}",
                                            style = MaterialTheme.typography.headlineSmall,
                                            color = SovereignGold
                                        )
                                        Text("Kekuasaan", style = MaterialTheme.typography.labelSmall, color = MutedSageText)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ProfilePanel(
    save: PlayerSave,
    equippedWeaponId: String? = null,
    savingCloud: Boolean,
    onUpdateName: (String) -> Unit,
    onAllocateStat: (String) -> Unit,
    onManualSync: () -> Unit,
    onSwitchCharacter: () -> Unit,
    onSignOut: () -> Unit,
    onClose: () -> Unit
) {
    var nameInput by remember(save.displayName) { mutableStateOf(save.displayName) }

    PanelModalFrame(
        title = "Profil Penguasa",
        subtitle = "Gelar: ${save.sovereignTitle} • Skor Kekuasaan: ${save.powerScore}",
        icon = Icons.Filled.Person,
        gold = save.gold,
        onClose = onClose
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = nameInput,
                        onValueChange = { if (it.length <= 30) nameInput = it },
                        label = { Text("Nama Penguasa di Leaderboard & Trade") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    Button(
                        onClick = { onUpdateName(nameInput) },
                        colors = ButtonDefaults.buttonColors(containerColor = SovereignGold, contentColor = DeepForestBg),
                        modifier = Modifier.height(54.dp)
                    ) {
                        Text("Simpan", fontWeight = FontWeight.Bold)
                    }
                }

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = ForestCardSurface,
                    border = BorderStroke(1.dp, ForestBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceAround
                    ) {
                        StatColumn("Level", "${save.level}")
                        StatColumn("Rumah", "Lv.${save.houseLevel}/12")
                        StatColumn("Bangunan", "${save.structures.size}/4")
                        StatColumn("Ternak", "${save.animals.size}")
                        StatColumn("Misi", "${save.claimedQuests.size}/${GameCatalog.quests.size}")
                    }
                }

                // Character Stat Allocation Card (STR / INT / VIT / AGI / LUK — +5 points per level up)
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = ForestCardSurface,
                    border = BorderStroke(1.5.dp, SovereignGold.copy(alpha = 0.7f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "Atribut Karakter",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = ParchmentText
                                )
                                Text(
                                    text = "+5 poin setiap naik level",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MutedSageText
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = if (save.statPoints > 0) SovereignGold else ForestPanelSurface,
                                border = BorderStroke(1.dp, SovereignGold)
                            ) {
                                Text(
                                    text = "Poin Stat: ${save.statPoints}",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (save.statPoints > 0) DeepForestBg else MutedSageText,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }

                        val isMage = save.appearance.isMage
                        val liveAtk = save.estimateDisplayAttack(equippedWeaponId)
                        val liveMaxHp = save.computeMaxHp()
                        val liveMaxMp = save.computeMaxMp()
                        val liveMaxSta = save.maxEnergy
                        val liveDefPct = (save.vitDefBonus * 100f).toInt()
                        val liveCritPct = (save.lukCritBonus * 100f).toInt()
                        val liveSpdPct = (save.agiSpeedBonus * 100f).toInt()
                        val liveDodgePct = (save.agiDodgeBonus * 100f).toInt()

                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = ForestPanelSurface.copy(alpha = 0.8f),
                            border = BorderStroke(1.dp, ForestBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceAround
                                ) {
                                    StatColumn(if (isMage) "DMG Sihir" else "DMG Pedang", "$liveAtk")
                                    StatColumn("Max HP", "$liveMaxHp")
                                    StatColumn("Max MP", "$liveMaxMp")
                                    StatColumn("Max STA", "$liveMaxSta")
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceAround
                                ) {
                                    Text("DEF +$liveDefPct%", style = MaterialTheme.typography.labelSmall, color = MutedSageText)
                                    Text("Kritis +$liveCritPct%", style = MaterialTheme.typography.labelSmall, color = MutedSageText)
                                    Text("Gerak +$liveSpdPct%", style = MaterialTheme.typography.labelSmall, color = MutedSageText)
                                    Text("Hindar +$liveDodgePct%", style = MaterialTheme.typography.labelSmall, color = MutedSageText)
                                }
                            }
                        }

                        val statRows = listOf(
                            Triple(
                                "STR",
                                if (isMage) "STR (Kekuatan)" else "STR (Kekuatan • Utama Pedang)",
                                (if (isMage) "Max HP +2 • Max STA +1/poin"
                                else "DMG Pedang & Skill +1,2% • Max HP +4 • Max STA +2/poin") to save.statStr
                            ),
                            Triple(
                                "INT",
                                if (isMage) "INT (Kecerdasan • Utama Mage)" else "INT (Kecerdasan)",
                                (if (isMage) "DMG Sihir & Skill +1,5% • Max MP +8/poin"
                                else "DMG Skill +1,0% • Max MP +4/poin") to save.statInt
                            ),
                            Triple("VIT", "VIT (Vitalitas)", "Max HP +8 • DEF +0,4%/poin" to save.statVit),
                            Triple("AGI", "AGI / DEX (Kelincahan)", "Max STA +2 • Gerak +0,4% • Hindar +0,35%/poin" to save.statAgi),
                            Triple("LUK", "LUK (Keberuntungan)", "Kritis +0,4% • Emas +0,6% • Drop +0,1%/poin" to save.statLuk),
                            Triple("STA", "STA (Stamina)", "Max STA +8 • Hemat STA 3%/poin" to save.statSta)
                        )
                        for ((key, title, infoAndVal) in statRows) {
                            val (desc, value) = infoAndVal
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(ForestPanelSurface.copy(alpha = 0.65f), RoundedCornerShape(10.dp))
                                    .padding(horizontal = 10.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = title,
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        color = ParchmentText
                                    )
                                    Text(
                                        text = desc,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MutedSageText
                                    )
                                }
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Text(
                                        text = "$value",
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = SovereignGold
                                    )
                                    Button(
                                        onClick = { onAllocateStat(key) },
                                        enabled = save.statPoints > 0L,
                                        contentPadding = PaddingValues(0.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = MeadowEmerald,
                                            contentColor = Color.White,
                                            disabledContainerColor = ForestBorder.copy(alpha = 0.45f)
                                        ),
                                        shape = RoundedCornerShape(8.dp),
                                        modifier = Modifier.size(34.dp)
                                    ) {
                                        Text("+", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold)
                                    }
                                }
                            }
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onManualSync,
                    enabled = !savingCloud,
                    border = BorderStroke(1.dp, MeadowEmerald),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                ) {
                    Icon(Icons.Filled.Sync, contentDescription = null, tint = MeadowEmerald, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = if (savingCloud) "Menyimpan..." else "Simpan Cloud",
                        color = MeadowEmerald,
                        maxLines = 1
                    )
                }

                OutlinedButton(
                    onClick = onSwitchCharacter,
                    border = BorderStroke(1.dp, SovereignGold),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .testTag("switch_account_button")
                ) {
                    Icon(Icons.Filled.SwitchAccount, contentDescription = null, tint = SovereignGold, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = "Ganti Akun",
                        color = SovereignGold,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1
                    )
                }

                Button(
                    onClick = onSignOut,
                    colors = ButtonDefaults.buttonColors(containerColor = CrimsonAlert, contentColor = ParchmentText),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .testTag("sign_out_button")
                ) {
                    Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(5.dp))
                    Text("Keluar Google", maxLines = 1)
                }
            }
        }
    }
}

@Composable
private fun StatColumn(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value, style = MaterialTheme.typography.titleMedium, color = SovereignGold)
        Text(label, style = MaterialTheme.typography.bodySmall, color = MutedSageText)
    }
}
