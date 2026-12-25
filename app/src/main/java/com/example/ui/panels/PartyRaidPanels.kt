package com.example.ui.panels

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.FlightTakeoff
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.BossRaidSession
import com.example.data.CombatCatalog
import com.example.data.GameCatalog
import com.example.data.MapLandmarkDef
import com.example.data.PartyGroup
import com.example.data.PlayerSave
import com.example.data.RaidBossDef
import com.example.data.UiState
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
fun PartyPanel(
    save: PlayerSave,
    currentUserId: String,
    myParty: PartyGroup?,
    openPartiesState: UiState<List<PartyGroup>>,
    onCreateParty: (String, String) -> Unit,
    onJoinParty: (PartyGroup) -> Unit,
    onLeaveParty: () -> Unit,
    onTeleportToLandmark: (MapLandmarkDef) -> Unit,
    onClose: () -> Unit
) {
    var tab by remember { mutableIntStateOf(0) }
    var partyNameInput by remember { mutableStateOf("Skuad ${save.displayName.take(14)}") }
    var selectedActivity by remember { mutableStateOf("RAID") }

    PanelModalFrame(
        title = "Party Petualang Co-op",
        subtitle = "Bergabung hingga 4 pemain untuk bonus +ATK, lokasi rekan langsung & Raid Bos bersama",
        icon = Icons.Filled.Group,
        gold = save.gold,
        onClose = onClose
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            PanelTabRow(
                tabs = listOf(
                    if (myParty != null) "Party Saya (${myParty.memberUids.size}/4)" else "Buat Party",
                    "Cari Party Terbuka"
                ),
                selectedIndex = tab,
                onSelect = { tab = it }
            )
            Spacer(modifier = Modifier.height(10.dp))

            if (tab == 0) {
                if (myParty != null) {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        item {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = ForestCardSurface,
                                border = BorderStroke(1.4.dp, LakeTurquoise.copy(alpha = 0.8f))
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = myParty.partyName,
                                                style = MaterialTheme.typography.headlineSmall,
                                                color = SovereignGold,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Text(
                                                text = "Tujuan: ${activityLabel(myParty.targetActivity)} • Pemimpin: ${myParty.leaderName}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MutedSageText
                                            )
                                        }
                                        Surface(
                                            shape = RoundedCornerShape(10.dp),
                                            color = MeadowEmerald.copy(alpha = 0.2f),
                                            border = BorderStroke(1.dp, MeadowEmerald)
                                        ) {
                                            Text(
                                                text = "+${myParty.damageBonusPercent}% ATK",
                                                style = MaterialTheme.typography.labelLarge,
                                                color = MeadowEmerald,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                            )
                                        }
                                    }

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Button(
                                            onClick = {
                                                val target = CombatCatalog.landmarks.firstOrNull {
                                                    it.id == if (myParty.targetActivity == "RAID") "dragon_crater" else "goblin_wilds"
                                                } ?: CombatCatalog.landmarks.last()
                                                onTeleportToLandmark(target)
                                            },
                                            colors = ButtonDefaults.buttonColors(containerColor = LakeTurquoise, contentColor = DeepForestBg),
                                            modifier = Modifier
                                                .weight(1f)
                                                .height(48.dp)
                                        ) {
                                            Icon(Icons.Filled.FlightTakeoff, contentDescription = null, modifier = Modifier.size(18.dp))
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text("Kumpul di Lokasi", fontWeight = FontWeight.Bold)
                                        }
                                        OutlinedButton(
                                            onClick = onLeaveParty,
                                            border = BorderStroke(1.dp, CrimsonAlert),
                                            modifier = Modifier
                                                .height(48.dp)
                                                .testTag("party_leave_button")
                                        ) {
                                            Icon(Icons.Filled.Logout, contentDescription = null, tint = CrimsonAlert, modifier = Modifier.size(18.dp))
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = if (myParty.leaderId == currentUserId) "Bubarkan" else "Keluar",
                                                color = CrimsonAlert
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        item {
                            Text(
                                text = "Anggota Party (${myParty.memberUids.size}/4) — Terlihat langsung di dunia & minimap",
                                style = MaterialTheme.typography.titleSmall,
                                color = MutedSageText
                            )
                        }

                        val memberList = myParty.memberUids.mapNotNull { uid -> myParty.members[uid] }
                        items(memberList, key = { it.uid }) { member ->
                            val isMe = member.uid == currentUserId
                            val isLeader = member.uid == myParty.leaderId
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = ForestCardSurface,
                                border = BorderStroke(1.dp, if (isMe) SovereignGold else ForestBorder)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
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
                                                .background(if (isLeader) SovereignGold else LakeTurquoise, CircleShape),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = "${member.level}",
                                                style = MaterialTheme.typography.labelLarge,
                                                fontWeight = FontWeight.Bold,
                                                color = DeepForestBg
                                            )
                                        }
                                        Column {
                                            Text(
                                                text = member.displayName +
                                                    (if (isLeader) " ★" else "") +
                                                    (if (isMe) " (Kamu)" else ""),
                                                style = MaterialTheme.typography.titleSmall,
                                                color = ParchmentText,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Text(
                                                text = "${member.zone} • Kekuasaan ${member.powerScore}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MutedSageText
                                            )
                                        }
                                    }
                                    if (!isMe) {
                                        Button(
                                            onClick = {
                                                onTeleportToLandmark(
                                                    MapLandmarkDef(
                                                        id = "mate_${member.uid}",
                                                        name = "Rekan ${member.displayName}",
                                                        subtitle = member.zone,
                                                        worldX = member.posX,
                                                        worldY = member.posY,
                                                        colorHex = 0xFF3BB8D8,
                                                        category = "HUNT"
                                                    )
                                                )
                                            },
                                            colors = ButtonDefaults.buttonColors(containerColor = MeadowEmerald, contentColor = DeepForestBg),
                                            modifier = Modifier.height(48.dp)
                                        ) {
                                            Text("Samperin")
                                        }
                                    }
                                }
                            }
                        }
                    }
                } else {
                    // Create new party form
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        item {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = ForestCardSurface,
                                border = BorderStroke(1.2.dp, SovereignGold.copy(alpha = 0.6f))
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Text(
                                        text = "Bentuk Party Baru",
                                        style = MaterialTheme.typography.titleLarge,
                                        color = SovereignGold,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "Dengan Party, kamu langsung mendapat +10% ATK (hingga +55% dengan 4 anggota) dan melihat posisi rekan di peta!",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MutedSageText
                                    )
                                    OutlinedTextField(
                                        value = partyNameInput,
                                        onValueChange = { if (it.length <= 28) partyNameInput = it },
                                        label = { Text("Nama Party") },
                                        singleLine = true,
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedBorderColor = SovereignGold,
                                            unfocusedBorderColor = ForestBorder,
                                            focusedTextColor = ParchmentText,
                                            unfocusedTextColor = ParchmentText,
                                            focusedLabelColor = SovereignGold,
                                            unfocusedLabelColor = MutedSageText
                                        ),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("party_name_input")
                                    )

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        listOf("HUNT" to "Berburu Monster", "RAID" to "Raid Bos", "EXPLORE" to "Jelajah Santai").forEach { (code, label) ->
                                            val active = selectedActivity == code
                                            Surface(
                                                onClick = { selectedActivity = code },
                                                shape = RoundedCornerShape(12.dp),
                                                color = if (active) SovereignGold.copy(alpha = 0.22f) else DeepForestBg,
                                                border = BorderStroke(1.dp, if (active) SovereignGold else ForestBorder),
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .height(48.dp)
                                            ) {
                                                Box(contentAlignment = Alignment.Center) {
                                                    Text(
                                                        text = label,
                                                        style = MaterialTheme.typography.labelMedium,
                                                        color = if (active) SovereignGold else MutedSageText,
                                                        fontWeight = if (active) FontWeight.Bold else FontWeight.Normal,
                                                        maxLines = 1
                                                    )
                                                }
                                            }
                                        }
                                    }

                                    Button(
                                        onClick = {
                                            val clean = partyNameInput.trim().ifBlank { "Skuad ${save.displayName.take(12)}" }
                                            onCreateParty(clean, selectedActivity)
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = SovereignGold, contentColor = DeepForestBg),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(50.dp)
                                            .testTag("party_create_button")
                                    ) {
                                        Icon(Icons.Filled.Add, contentDescription = null)
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Buat Party Sekarang", fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                // Open parties directory
                when (openPartiesState) {
                    is UiState.Loading -> {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(color = SovereignGold)
                        }
                    }
                    is UiState.Error -> {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text(openPartiesState.message, color = CrimsonAlert)
                        }
                    }
                    is UiState.Success -> {
                        val list = openPartiesState.data
                        if (list.isEmpty()) {
                            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text("Belum ada Party terbuka saat ini.", color = MutedSageText, style = MaterialTheme.typography.titleMedium)
                                    Button(
                                        onClick = { tab = 0 },
                                        colors = ButtonDefaults.buttonColors(containerColor = SovereignGold, contentColor = DeepForestBg),
                                        modifier = Modifier.height(48.dp)
                                    ) {
                                        Text("Buat Party Pertama")
                                    }
                                }
                            }
                        } else {
                            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(list, key = { it.id }) { party ->
                                    val isMember = party.memberUids.contains(currentUserId)
                                    val isFull = party.memberUids.size >= 4
                                    Surface(
                                        shape = RoundedCornerShape(14.dp),
                                        color = ForestCardSurface,
                                        border = BorderStroke(1.dp, if (isMember) LakeTurquoise else ForestBorder)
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
                                                    text = party.partyName,
                                                    style = MaterialTheme.typography.titleMedium,
                                                    color = ParchmentText,
                                                    fontWeight = FontWeight.Bold
                                                )
                                                Text(
                                                    text = "Pemimpin: ${party.leaderName} • ${activityLabel(party.targetActivity)} • ${party.memberUids.size}/4 Anggota (+${party.damageBonusPercent}% ATK)",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MutedSageText
                                                )
                                            }
                                            Spacer(modifier = Modifier.width(8.dp))
                                            when {
                                                isMember -> Text("Tergabung", color = LakeTurquoise, fontWeight = FontWeight.Bold)
                                                isFull -> Text("Penuh", color = MutedSageText)
                                                else -> Button(
                                                    onClick = { onJoinParty(party) },
                                                    enabled = myParty == null,
                                                    colors = ButtonDefaults.buttonColors(containerColor = MeadowEmerald, contentColor = DeepForestBg),
                                                    modifier = Modifier
                                                        .height(48.dp)
                                                        .testTag("party_join_${party.id}")
                                                ) {
                                                    Text("Gabung", fontWeight = FontWeight.Bold)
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
fun BossRaidPanel(
    save: PlayerSave,
    currentUserId: String,
    myParty: PartyGroup?,
    bossRaidsState: UiState<List<BossRaidSession>>,
    onSummonBoss: (RaidBossDef) -> Unit,
    onClaimRaidReward: (BossRaidSession) -> Unit,
    onTeleportToArena: (String) -> Unit,
    onClose: () -> Unit
) {
    var tab by remember { mutableIntStateOf(0) }

    val raids = (bossRaidsState as? UiState.Success)?.data ?: emptyList()
    val activeRaid = raids.firstOrNull { it.status == "ACTIVE" && it.currentHp > 0L }
    val defeatedRaids = raids.filter { it.status == "DEFEATED" && it.participantUids.contains(currentUserId) }

    PanelModalFrame(
        title = "Arena Raid Bos Co-op",
        subtitle = "Setiap Bos Raid muncul di lokasi Altar berbeda — tumbangkan bersama Party!",
        icon = Icons.Filled.LocalFireDepartment,
        gold = save.gold,
        onClose = onClose
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            PanelTabRow(
                tabs = listOf(
                    if (activeRaid != null) "Raid Aktif (LIVE)" else "Raid Aktif & Hadiah",
                    "Panggil Bos Raid"
                ),
                selectedIndex = tab,
                onSelect = { tab = it }
            )
            Spacer(modifier = Modifier.height(10.dp))

            if (tab == 0) {
                when (bossRaidsState) {
                    is UiState.Loading -> {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(color = SovereignGold)
                        }
                    }
                    is UiState.Error -> {
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text(bossRaidsState.message, color = CrimsonAlert)
                        }
                    }
                    is UiState.Success -> {
                        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            if (activeRaid != null) {
                                val bossDef = CombatCatalog.raidBossById[activeRaid.bossId]
                                item {
                                    Surface(
                                        shape = RoundedCornerShape(16.dp),
                                        color = ForestCardSurface,
                                        border = BorderStroke(1.6.dp, CrimsonAlert.copy(alpha = 0.85f))
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(14.dp),
                                            verticalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(
                                                        text = activeRaid.bossName,
                                                        style = MaterialTheme.typography.headlineSmall,
                                                        color = SovereignGold,
                                                        fontWeight = FontWeight.Bold
                                                    )
                                                    Text(
                                                        text = "Dipanggil oleh ${activeRaid.creatorName} • Tier ${activeRaid.tier} • ${activeRaid.participantUids.size} Pejuang",
                                                        style = MaterialTheme.typography.bodySmall,
                                                        color = MutedSageText
                                                    )
                                                    if (bossDef != null) {
                                                        Text(
                                                            text = "Lokasi Summon: ${bossDef.arenaName}",
                                                            style = MaterialTheme.typography.labelMedium,
                                                            color = Color(bossDef.glowHex),
                                                            fontWeight = FontWeight.Bold
                                                        )
                                                    }
                                                }
                                                if (myParty != null) {
                                                    Surface(
                                                        shape = RoundedCornerShape(8.dp),
                                                        color = LakeTurquoise.copy(alpha = 0.2f),
                                                        border = BorderStroke(1.dp, LakeTurquoise)
                                                    ) {
                                                        Text(
                                                            text = "Party +${myParty.damageBonusPercent}%",
                                                            style = MaterialTheme.typography.labelMedium,
                                                            color = LakeTurquoise,
                                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                                        )
                                                    }
                                                }
                                            }

                                            LinearProgressIndicator(
                                                progress = { activeRaid.hpFraction },
                                                color = CrimsonAlert,
                                                trackColor = DeepForestBg,
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(10.dp)
                                            )
                                            Text(
                                                text = "HP Bos: ${activeRaid.currentHp} / ${activeRaid.maxHp} (${(activeRaid.hpFraction * 100).toInt()}%)",
                                                style = MaterialTheme.typography.labelLarge,
                                                color = ParchmentText
                                            )

                                            if (bossDef != null) {
                                                val lootPreview = bossDef.rewardItems.entries.joinToString(", ") { (id, qty) ->
                                                    "${qty}x ${GameCatalog.itemById[id]?.name ?: id}"
                                                }
                                                Text(
                                                    text = "Hadiah: +${bossDef.rewardGold}G, +${bossDef.rewardXp} XP, $lootPreview",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MeadowEmerald
                                                )
                                            }

                                            Button(
                                                onClick = { onTeleportToArena(activeRaid.bossId) },
                                                colors = ButtonDefaults.buttonColors(containerColor = CrimsonAlert, contentColor = ParchmentText),
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(50.dp)
                                                    .testTag("raid_teleport_button")
                                            ) {
                                                Icon(Icons.Filled.FlightTakeoff, contentDescription = null)
                                                Spacer(modifier = Modifier.width(8.dp))
                                                Text("Teleport ke ${bossDef?.arenaName ?: "Arena Raid"} & Serang!", fontWeight = FontWeight.Bold)
                                            }
                                        }
                                    }
                                }

                                if (activeRaid.contributions.isNotEmpty()) {
                                    item {
                                        Text("Peringkat Damage Raid", style = MaterialTheme.typography.titleSmall, color = MutedSageText)
                                    }
                                    items(activeRaid.contributions.take(6), key = { it.uid }) { entry ->
                                        Surface(
                                            shape = RoundedCornerShape(10.dp),
                                            color = ForestCardSurface,
                                            border = BorderStroke(1.dp, if (entry.uid == currentUserId) SovereignGold else ForestBorder)
                                        ) {
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                                    Icon(Icons.Filled.Shield, contentDescription = null, tint = SovereignGold, modifier = Modifier.size(16.dp))
                                                    Text(entry.displayName, style = MaterialTheme.typography.titleSmall, color = ParchmentText)
                                                }
                                                Text("${entry.damage} DMG", style = MaterialTheme.typography.labelLarge, color = CrimsonAlert, fontWeight = FontWeight.Bold)
                                            }
                                        }
                                    }
                                }
                            } else {
                                item {
                                    Surface(
                                        shape = RoundedCornerShape(16.dp),
                                        color = ForestCardSurface,
                                        border = BorderStroke(1.dp, ForestBorder)
                                    ) {
                                        Column(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(16.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Text("Belum Ada Bos Raid Aktif", style = MaterialTheme.typography.titleMedium, color = SovereignGold)
                                            Text(
                                                text = "Panggil Bos Raid legendaris agar semua pemain & anggota Party bisa menumbangkannya bersama di Kawah Naga!",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MutedSageText
                                            )
                                            Button(
                                                onClick = { tab = 1 },
                                                colors = ButtonDefaults.buttonColors(containerColor = SovereignGold, contentColor = DeepForestBg),
                                                modifier = Modifier.height(48.dp)
                                            ) {
                                                Text("Pilih & Panggil Bos Raid", fontWeight = FontWeight.Bold)
                                            }
                                        }
                                    }
                                }
                            }

                            if (defeatedRaids.isNotEmpty()) {
                                item {
                                    Text("Riwayat Kemenangan & Klaim Hadiah", style = MaterialTheme.typography.titleSmall, color = SovereignGold)
                                }
                                items(defeatedRaids, key = { it.id }) { raid ->
                                    val claimed = raid.claimedUids.contains(currentUserId)
                                    val bossDef = CombatCatalog.raidBossById[raid.bossId]
                                    Surface(
                                        shape = RoundedCornerShape(14.dp),
                                        color = ForestCardSurface,
                                        border = BorderStroke(1.2.dp, if (!claimed) SovereignGold else ForestBorder)
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(12.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(raid.bossName, style = MaterialTheme.typography.titleSmall, color = ParchmentText, fontWeight = FontWeight.Bold)
                                                Text(
                                                    text = "Tumbang! Hadiah: +${bossDef?.rewardGold ?: 450}G & Relik Langka",
                                                    style = MaterialTheme.typography.bodySmall,
                                                    color = MeadowEmerald
                                                )
                                            }
                                            if (claimed) {
                                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                                    Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = MeadowEmerald, modifier = Modifier.size(18.dp))
                                                    Text("Diklaim", color = MeadowEmerald, style = MaterialTheme.typography.labelLarge)
                                                }
                                            } else {
                                                Button(
                                                    onClick = { onClaimRaidReward(raid) },
                                                    colors = ButtonDefaults.buttonColors(containerColor = SovereignGold, contentColor = DeepForestBg),
                                                    modifier = Modifier
                                                        .height(48.dp)
                                                        .testTag("raid_claim_${raid.id}")
                                                ) {
                                                    Icon(Icons.Filled.EmojiEvents, contentDescription = null, modifier = Modifier.size(16.dp))
                                                    Spacer(modifier = Modifier.width(4.dp))
                                                    Text("Klaim", fontWeight = FontWeight.Bold)
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                // Summon Boss tab
                LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(CombatCatalog.raidBosses, key = { it.id }) { boss ->
                        val lootText = boss.rewardItems.entries.joinToString(", ") { (id, qty) ->
                            "${qty}x ${GameCatalog.itemById[id]?.name ?: id}"
                        }
                        Surface(
                            shape = RoundedCornerShape(15.dp),
                            color = ForestCardSurface,
                            border = BorderStroke(1.3.dp, Color(boss.glowHex).copy(alpha = 0.75f))
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Icon(Icons.Filled.Star, contentDescription = null, tint = Color(boss.glowHex), modifier = Modifier.size(16.dp))
                                        Text(
                                            text = boss.name,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = ParchmentText,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Text(
                                        text = "${boss.subtitle} • Saran Lv.${boss.recommendedLevel}+ • HP ${boss.maxHp}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MutedSageText
                                    )
                                    Text(
                                        text = "Lokasi Summon: ${boss.arenaName}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = Color(boss.glowHex),
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "Hadiah: +${boss.rewardGold}G, +${boss.rewardXp} XP • $lootText",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MeadowEmerald
                                    )
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Button(
                                    onClick = {
                                        onSummonBoss(boss)
                                        tab = 0
                                    },
                                    enabled = activeRaid == null,
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(boss.glowHex), contentColor = DeepForestBg),
                                    modifier = Modifier
                                        .height(48.dp)
                                        .testTag("raid_summon_${boss.id}")
                                ) {
                                    Text(
                                        text = if (activeRaid == null) "Panggil" else "Aktif",
                                        fontWeight = FontWeight.Bold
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

private fun activityLabel(code: String): String = when (code) {
    "RAID" -> "Raid Bos"
    "HUNT" -> "Berburu Monster"
    else -> "Jelajah & Santai"
}
