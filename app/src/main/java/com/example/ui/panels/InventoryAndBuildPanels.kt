package com.example.ui.panels

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import com.example.data.ItemCategory
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBars
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.text.style.TextAlign
import com.example.ui.theme.LakeTurquoise
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Castle
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.MonetizationOn
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.ShoppingBag
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.GameCatalog
import com.example.data.PlayerSave
import com.example.ui.game.rememberGameSpriteAtlas
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.DeepForestBg
import com.example.ui.theme.ForestBorder
import com.example.ui.theme.ForestCardSurface
import com.example.ui.theme.ForestPanelSurface
import com.example.ui.theme.MeadowEmerald
import com.example.ui.theme.MutedSageText
import com.example.ui.theme.ParchmentText
import com.example.ui.theme.SovereignGold

@Composable
fun PanelModalFrame(
    title: String,
    subtitle: String,
    icon: ImageVector,
    gold: Long,
    onClose: () -> Unit,
    content: @Composable () -> Unit
) {
    BackHandler(onBack = onClose)
    val imeVisible = WindowInsets.ime.getBottom(LocalDensity.current) > 0
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF24160A).copy(alpha = 0.34f))
            .clickable(onClick = onClose)
            .windowInsetsPadding(WindowInsets.systemBars)
            .imePadding()
            .padding(horizontal = 14.dp, vertical = if (imeVisible) 4.dp else 10.dp),
        contentAlignment = if (imeVisible) Alignment.TopCenter else Alignment.Center
    ) {
        Surface(
            modifier = Modifier
                .fillMaxHeight(if (imeVisible) 1f else 0.86f)
                .fillMaxWidth(if (imeVisible) 0.78f else 0.58f)
                .widthIn(min = 340.dp, max = if (imeVisible) 620.dp else 500.dp)
                .clickable(enabled = false, onClick = {}),
            shape = RoundedCornerShape(if (imeVisible) 14.dp else 20.dp),
            color = ForestPanelSurface,
            border = BorderStroke(2.2.dp, SovereignGold),
            shadowElevation = 14.dp
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Royal Parchment & Burnished Gold Header Banner (hidden while typing so chat input stays 100% visible)
                if (!imeVisible) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(Color(0xFFEED59B), Color(0xFFFAF0D4), Color(0xFFEED59B))
                            )
                        )
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = DeepForestBg,
                            border = BorderStroke(1.6.dp, SovereignGold),
                            shadowElevation = 2.dp,
                            modifier = Modifier.size(34.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(icon, contentDescription = null, tint = SovereignGold, modifier = Modifier.size(18.dp))
                            }
                        }
                        Column {
                            Text(
                                text = title,
                                style = MaterialTheme.typography.titleMedium,
                                color = ParchmentText,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = subtitle,
                                style = MaterialTheme.typography.labelSmall,
                                color = MutedSageText,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = DeepForestBg,
                            border = BorderStroke(1.4.dp, SovereignGold),
                            shadowElevation = 2.dp
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(Icons.Filled.MonetizationOn, contentDescription = null, tint = SovereignGold, modifier = Modifier.size(14.dp))
                                Text("$gold", style = MaterialTheme.typography.labelMedium, color = ParchmentText, fontWeight = FontWeight.Bold)
                            }
                        }
                        Surface(
                            onClick = onClose,
                            shape = CircleShape,
                            color = CrimsonAlert,
                            border = BorderStroke(1.4.dp, Color(0xFFFFE4D6)),
                            modifier = Modifier
                                .size(34.dp)
                                .testTag("close_panel_button")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Filled.Close, contentDescription = "Tutup Panel", tint = Color.White, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }

                // Burnished Gold Hairline Divider
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(2.dp)
                        .background(SovereignGold.copy(alpha = 0.65f))
                )
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(horizontal = if (imeVisible) 8.dp else 12.dp, vertical = if (imeVisible) 6.dp else 8.dp)
                ) {
                    content()
                }
            }
        }
    }
}

@Composable
fun PanelTabRow(
    tabs: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        tabs.forEachIndexed { index, label ->
            val selected = index == selectedIndex
            Surface(
                onClick = { onSelect(index) },
                shape = RoundedCornerShape(12.dp),
                color = if (selected) SovereignGold else ForestCardSurface,
                border = BorderStroke(1.dp, if (selected) SovereignGold else ForestBorder),
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp)
                    .testTag("panel_tab_$index")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelLarge,
                        color = if (selected) DeepForestBg else ParchmentText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
fun InventoryPanel(
    save: PlayerSave,
    heldItemId: String?,
    equippedWeaponId: String?,
    activeCooking: List<com.example.game.CookingJob>,
    onSelectItem: (String) -> Unit,
    onDiscardItem: (String, Int) -> Unit,
    onEatItem: (String) -> Unit,
    onSellItem: (String, Int) -> Unit,
    onCraftRecipe: (String) -> Unit,
    onBuyItem: (String, Int) -> Unit,
    onBuyAnimal: (String) -> Unit,
    onEquipOrBuyCosmetic: (String) -> Unit = {},
    onClose: () -> Unit
) {
    var tab by remember { mutableIntStateOf(0) }
    val atlas = rememberGameSpriteAtlas()
    PanelModalFrame(
        title = "Tas, Kerajinan & Toko",
        subtitle = "Pilih barang untuk dibawa/dipakai karakter, jual, buang, atau belanja ∞",
        icon = Icons.Filled.ShoppingBag,
        gold = save.gold,
        onClose = onClose
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            PanelTabRow(
                tabs = listOf("Isi Tas (Grid)", "Dapur & Masak", "Toko & Ternak"),
                selectedIndex = tab,
                onSelect = { tab = it }
            )
            Spacer(modifier = Modifier.height(10.dp))

            when (tab) {
                0 -> {
                    val owned = GameCatalog.items.filter { save.countOf(it.id) > 0 }
                    var inspectedId by remember { mutableStateOf<String?>(null) }
                    val selected = owned.firstOrNull { it.id == inspectedId }

                    if (owned.isEmpty()) {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Text("Tas masih kosong. Beli benih di Kios Alun-Alun, tempa senjata di Kios Senjata, atau panen!", color = MutedSageText)
                        }
                    } else {
                        Box(modifier = Modifier.fillMaxSize()) {
                            LazyVerticalGrid(
                                columns = GridCells.Adaptive(minSize = 76.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                contentPadding = PaddingValues(bottom = 8.dp),
                                modifier = Modifier.fillMaxSize()
                            ) {
                                items(owned, key = { it.id }) { item ->
                                    val qty = save.countOf(item.id)
                                    val isSelected = item.id == selected?.id
                                    val isActive = item.id == heldItemId || item.id == equippedWeaponId
                                    val iconRes = itemIconRes(item.id)

                                    Surface(
                                        onClick = { inspectedId = item.id },
                                        shape = RoundedCornerShape(14.dp),
                                        color = if (isSelected) DeepForestBg else Color(0xFFF6E9CC),
                                        border = BorderStroke(
                                            width = if (isSelected || isActive) 2.2.dp else 1.2.dp,
                                            color = when {
                                                isActive -> MeadowEmerald
                                                isSelected -> SovereignGold
                                                else -> ForestBorder
                                            }
                                        ),
                                        shadowElevation = if (isSelected) 4.dp else 1.dp
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(6.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.spacedBy(3.dp)
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(50.dp)
                                                    .background(item.color.copy(alpha = 0.22f), RoundedCornerShape(10.dp)),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                if (iconRes != null) {
                                                    Image(
                                                        painter = painterResource(id = iconRes),
                                                        contentDescription = item.name,
                                                        contentScale = ContentScale.Fit,
                                                        modifier = Modifier.size(40.dp)
                                                    )
                                                } else {
                                                    Text(
                                                        text = item.name.take(2),
                                                        style = MaterialTheme.typography.labelLarge,
                                                        color = item.color
                                                    )
                                                }
                                                if (isActive) {
                                                    Surface(
                                                        shape = RoundedCornerShape(6.dp),
                                                        color = MeadowEmerald,
                                                        modifier = Modifier
                                                            .align(Alignment.TopStart)
                                                            .padding(2.dp)
                                                    ) {
                                                        Text(
                                                            text = if (item.category == ItemCategory.WEAPON) "PAKAI" else "BAWA",
                                                            style = MaterialTheme.typography.labelSmall,
                                                            color = DeepForestBg,
                                                            fontWeight = FontWeight.Bold,
                                                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                                                        )
                                                    }
                                                }
                                                Surface(
                                                    shape = RoundedCornerShape(6.dp),
                                                    color = ParchmentText.copy(alpha = 0.88f),
                                                    modifier = Modifier
                                                        .align(Alignment.BottomEnd)
                                                        .padding(2.dp)
                                                ) {
                                                    Text(
                                                        text = "×$qty",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = Color(0xFFFFE599),
                                                        fontWeight = FontWeight.Bold,
                                                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                                                    )
                                                }
                                            }
                                            Text(
                                                text = item.name,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = ParchmentText,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                textAlign = TextAlign.Center
                                            )
                                        }
                                    }
                                }
                            }

                            if (selected != null) {
                                val qty = save.countOf(selected.id)
                                val iconRes = itemIconRes(selected.id)
                                val wFx = GameCatalog.weaponEffectById[selected.id]
                                Box(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .background(Color(0xFF1A1006).copy(alpha = 0.45f), RoundedCornerShape(14.dp))
                                        .clickable { inspectedId = null },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(16.dp),
                                        color = DeepForestBg,
                                        border = BorderStroke(2.dp, SovereignGold),
                                        shadowElevation = 10.dp,
                                        modifier = Modifier
                                            .fillMaxWidth(0.92f)
                                            .widthIn(max = 340.dp)
                                            .clickable(enabled = false, onClick = {})
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(12.dp),
                                            verticalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(48.dp)
                                                        .background(selected.color.copy(alpha = 0.24f), RoundedCornerShape(10.dp)),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    if (iconRes != null) {
                                                        Image(
                                                            painter = painterResource(id = iconRes),
                                                            contentDescription = selected.name,
                                                            contentScale = ContentScale.Fit,
                                                            modifier = Modifier.size(40.dp)
                                                        )
                                                    }
                                                }
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(
                                                        text = "${selected.name} (×$qty)",
                                                        style = MaterialTheme.typography.titleSmall,
                                                        color = ParchmentText,
                                                        fontWeight = FontWeight.Bold,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                    Text(
                                                        text = "${selected.category.label} • Harga Jual: ${selected.sellPrice}G",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = SovereignGold
                                                    )
                                                }
                                                Surface(
                                                    onClick = { inspectedId = null },
                                                    shape = CircleShape,
                                                    color = CrimsonAlert,
                                                    modifier = Modifier.size(28.dp)
                                                ) {
                                                    Box(contentAlignment = Alignment.Center) {
                                                        Icon(Icons.Filled.Close, contentDescription = "Tutup", tint = Color.White, modifier = Modifier.size(16.dp))
                                                    }
                                                }
                                            }
                                            Text(
                                                text = if (wFx != null) "${selected.description}\nEfek ${wFx.effectType.label}: ${wFx.summary} (+${selected.powerValue / 4} ATK)" else selected.description,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MutedSageText
                                            )
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                Button(
                                                    onClick = {
                                                        onSelectItem(selected.id)
                                                        inspectedId = null
                                                    },
                                                    colors = ButtonDefaults.buttonColors(containerColor = MeadowEmerald, contentColor = DeepForestBg),
                                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                                                    modifier = Modifier.weight(1f).height(38.dp)
                                                ) {
                                                    Text(if (selected.category == ItemCategory.WEAPON) "Pakai" else "Pilih", style = MaterialTheme.typography.labelMedium)
                                                }
                                                val isHpPot = selected.id == "health_potion" || selected.id == "health_potion_mid" || selected.id == "health_potion_high"
                                                val isMpPot = selected.id == "mana_potion" || selected.id == "mana_potion_mid" || selected.id == "mana_potion_high"
                                                if (selected.energyRestore > 0 || isHpPot || isMpPot) {
                                                    val isPotion = isHpPot || isMpPot || selected.id == "hero_elixir"
                                                    val btnCol = when {
                                                        isHpPot -> CrimsonAlert
                                                        isMpPot -> Color(0xFF4FC3F7)
                                                        selected.id == "hero_elixir" -> SovereignGold
                                                        else -> LakeTurquoise
                                                    }
                                                    OutlinedButton(
                                                        onClick = { onEatItem(selected.id) },
                                                        border = BorderStroke(1.dp, btnCol),
                                                        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 4.dp),
                                                        modifier = Modifier.height(38.dp)
                                                    ) {
                                                        Text(if (isPotion) "Minum" else "Makan", color = btnCol, style = MaterialTheme.typography.labelMedium)
                                                    }
                                                }
                                                Button(
                                                    onClick = { onSellItem(selected.id, 1) },
                                                    colors = ButtonDefaults.buttonColors(containerColor = SovereignGold, contentColor = DeepForestBg),
                                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                                                    modifier = Modifier.height(38.dp)
                                                ) {
                                                    Text("Jual", style = MaterialTheme.typography.labelMedium)
                                                }
                                                OutlinedButton(
                                                    onClick = { onDiscardItem(selected.id, 1) },
                                                    border = BorderStroke(1.dp, Color(0xFFE85D5D)),
                                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                                                    modifier = Modifier.height(38.dp)
                                                ) {
                                                    Text("Buang", color = Color(0xFFE85D5D), style = MaterialTheme.typography.labelMedium)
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
                    var selectedRecipeId by remember { mutableStateOf(GameCatalog.craftRecipes.firstOrNull()?.id) }
                    val selectedRecipe = GameCatalog.craftRecipes.firstOrNull { it.id == selectedRecipeId }
                        ?: GameCatalog.craftRecipes.first()
                    val nowMs = System.currentTimeMillis()

                    Column(modifier = Modifier.fillMaxSize()) {
                        // Active Cooking Pots Live Countdown Strip
                        if (activeCooking.isNotEmpty()) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = DeepForestBg,
                                border = BorderStroke(1.2.dp, MeadowEmerald),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "Sedang Dimasak (${activeCooking.size}/3):",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MeadowEmerald,
                                        fontWeight = FontWeight.Bold
                                    )
                                    activeCooking.forEach { job ->
                                        val dishName = GameCatalog.itemById[job.outputItemId]?.name ?: job.outputItemId
                                        val remSec = ((job.finishAtMs - nowMs) / 1000L).coerceAtLeast(0L)
                                        val m = remSec / 60L
                                        val s = remSec % 60L
                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = ForestCardSurface,
                                            border = BorderStroke(1.dp, SovereignGold.copy(alpha = 0.6f))
                                        ) {
                                            Text(
                                                text = "${dishName.take(12)} $m:${s.toString().padStart(2, '0')}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = ParchmentText,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                                            )
                                        }
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                        }

                        // Recipe Grid (Tap a dish to inspect required ingredients & cook!)
                        LazyVerticalGrid(
                            columns = GridCells.Adaptive(minSize = 88.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            contentPadding = PaddingValues(bottom = 8.dp),
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                        ) {
                            items(GameCatalog.craftRecipes, key = { it.id }) { recipe ->
                                val outItem = GameCatalog.itemById[recipe.outputItemId]
                                val iconRes = itemIconRes(recipe.outputItemId)
                                val canCraft = recipe.ingredients.all { (id, req) -> save.countOf(id) >= req }
                                val isSel = recipe.id == selectedRecipe.id
                                val cookMins = recipe.cookSeconds / 60
                                val cookRem = recipe.cookSeconds % 60
                                val cookBadge = if (cookRem == 0) "${cookMins}m" else "${cookMins}m${cookRem}d"

                                Surface(
                                    onClick = { selectedRecipeId = recipe.id },
                                    shape = RoundedCornerShape(14.dp),
                                    color = if (isSel) DeepForestBg else Color(0xFFF6E9CC),
                                    border = BorderStroke(
                                        width = if (isSel) 2.2.dp else if (canCraft) 1.6.dp else 1.2.dp,
                                        color = when {
                                            isSel -> SovereignGold
                                            canCraft -> MeadowEmerald
                                            else -> ForestBorder
                                        }
                                    ),
                                    shadowElevation = if (isSel) 4.dp else 1.dp
                                ) {
                                    Column(
                                        modifier = Modifier.padding(6.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(3.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(54.dp)
                                                .background((outItem?.color ?: SovereignGold).copy(alpha = 0.22f), RoundedCornerShape(10.dp)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            if (iconRes != null) {
                                                Image(
                                                    painter = painterResource(id = iconRes),
                                                    contentDescription = outItem?.name,
                                                    contentScale = ContentScale.Fit,
                                                    modifier = Modifier.size(44.dp)
                                                )
                                            }
                                            Surface(
                                                shape = RoundedCornerShape(6.dp),
                                                color = ParchmentText.copy(alpha = 0.88f),
                                                modifier = Modifier
                                                    .align(Alignment.BottomEnd)
                                                    .padding(2.dp)
                                            ) {
                                                Text(
                                                    text = cookBadge,
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = Color(0xFFFFE599),
                                                    fontWeight = FontWeight.Bold,
                                                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                                                )
                                            }
                                        }
                                        Text(
                                            text = outItem?.name ?: recipe.outputItemId,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = ParchmentText,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            textAlign = TextAlign.Center
                                        )
                                    }
                                }
                            }
                        }

                        // Selected Recipe Ingredient & Cook Detail Bar
                        val selOut = GameCatalog.itemById[selectedRecipe.outputItemId]
                        val selBuff = GameCatalog.foodBuffById[selectedRecipe.outputItemId]
                        val selIcon = itemIconRes(selectedRecipe.outputItemId)
                        val selCanCraft = selectedRecipe.ingredients.all { (id, req) -> save.countOf(id) >= req }
                        val selMins = selectedRecipe.cookSeconds / 60
                        val selRem = selectedRecipe.cookSeconds % 60
                        val selTimeText = if (selRem == 0) "$selMins mnt" else "$selMins mnt $selRem dtk"

                        Spacer(modifier = Modifier.height(6.dp))
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = DeepForestBg,
                            border = BorderStroke(1.8.dp, SovereignGold),
                            shadowElevation = 4.dp,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(50.dp)
                                        .background((selOut?.color ?: SovereignGold).copy(alpha = 0.24f), RoundedCornerShape(10.dp)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (selIcon != null) {
                                        Image(
                                            painter = painterResource(id = selIcon),
                                            contentDescription = selOut?.name,
                                            contentScale = ContentScale.Fit,
                                            modifier = Modifier.size(42.dp)
                                        )
                                    }
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "${selectedRecipe.outputQty}x ${selOut?.name ?: selectedRecipe.outputItemId}  •  Waktu: $selTimeText",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = ParchmentText,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = if (selBuff != null) "Buff ${selBuff.label} (${selBuff.durationSec / 60} mnt) • ${selOut?.description ?: ""}" else (selOut?.description ?: ""),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MeadowEmerald,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    val reqText = selectedRecipe.ingredients.entries.joinToString(" • ") { (id, req) ->
                                        val name = GameCatalog.itemById[id]?.name ?: id
                                        "$name ${save.countOf(id)}/$req"
                                    }
                                    Text(
                                        text = "Bahan: $reqText",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (selCanCraft) SovereignGold else CrimsonAlert,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Button(
                                    onClick = { onCraftRecipe(selectedRecipe.id) },
                                    enabled = selCanCraft && activeCooking.size < 3,
                                    colors = ButtonDefaults.buttonColors(containerColor = MeadowEmerald, contentColor = DeepForestBg),
                                    modifier = Modifier.height(44.dp)
                                ) {
                                    Text("Masak", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
                else -> {
                    var shopSubTab by remember { mutableIntStateOf(0) }
                    val seedItems = remember { GameCatalog.items.filter { it.category == ItemCategory.SEED && it.buyPrice != null } }
                    val supplyItems = remember {
                        GameCatalog.items.filter {
                            it.buyPrice != null &&
                                it.category != ItemCategory.SEED &&
                                it.category != ItemCategory.WEAPON &&
                                it.category != ItemCategory.ESTATE &&
                                it.category != ItemCategory.FURNITURE
                        }
                    }

                    Column(modifier = Modifier.fillMaxSize()) {
                        PanelTabRow(
                            tabs = listOf("Benih ∞ (${seedItems.size})", "Efek Teleportasi", "Umum & Ternak"),
                            selectedIndex = shopSubTab,
                            onSelect = { shopSubTab = it }
                        )
                        Spacer(modifier = Modifier.height(8.dp))

                        when (shopSubTab) {
                            0 -> ShopItemGridContent(
                                items = seedItems,
                                save = save,
                                isSeedShop = true,
                                onBuyItem = onBuyItem
                            )
                            1 -> TeleportEffectShopContent(
                                save = save,
                                atlas = atlas,
                                onEquipOrBuyCosmetic = onEquipOrBuyCosmetic,
                                modifier = Modifier.weight(1f).fillMaxWidth()
                            )
                            else -> {
                                LazyColumn(
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                    contentPadding = PaddingValues(bottom = 8.dp)
                                ) {
                                    item {
                                        Text("Perbekalan Petualang (Stok Toko: ∞ Unlimited)", style = MaterialTheme.typography.titleSmall, color = SovereignGold)
                                    }
                                    items(supplyItems, key = { it.id }) { item ->
                                        val price = item.buyPrice ?: 0
                                        val iconRes = itemIconRes(item.id)
                                        val ownedCount = save.countOf(item.id)
                                        Surface(
                                            shape = RoundedCornerShape(14.dp),
                                            color = ForestCardSurface,
                                            border = BorderStroke(1.dp, ForestBorder)
                                        ) {
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(10.dp),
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
                                                            .size(46.dp)
                                                            .background(item.color.copy(alpha = 0.22f), RoundedCornerShape(10.dp)),
                                                        contentAlignment = Alignment.Center
                                                    ) {
                                                        if (iconRes != null) {
                                                            Image(
                                                                painter = painterResource(id = iconRes),
                                                                contentDescription = item.name,
                                                                contentScale = ContentScale.Fit,
                                                                modifier = Modifier.size(38.dp)
                                                            )
                                                        }
                                                    }
                                                    Column {
                                                        Text("${item.name} • Di Tas: $ownedCount", style = MaterialTheme.typography.titleSmall, color = ParchmentText)
                                                        Text(item.description, style = MaterialTheme.typography.bodySmall, color = MutedSageText)
                                                    }
                                                }
                                                Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                                                    Button(
                                                        onClick = { onBuyItem(item.id, 1) },
                                                        enabled = save.gold >= price,
                                                        colors = ButtonDefaults.buttonColors(containerColor = SovereignGold, contentColor = DeepForestBg),
                                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                                        modifier = Modifier.height(44.dp)
                                                    ) {
                                                        Text("1x (${price}G)")
                                                    }
                                                    OutlinedButton(
                                                        onClick = { onBuyItem(item.id, 5) },
                                                        enabled = save.gold >= price * 5,
                                                        border = BorderStroke(1.dp, SovereignGold),
                                                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                                                        modifier = Modifier.height(44.dp)
                                                    ) {
                                                        Text("5x", color = SovereignGold)
                                                    }
                                                }
                                            }
                                        }
                                    }
                                    item {
                                        val maxAnimCap = (save.pasturePens.size * GameCatalog.ANIMALS_PER_PEN).coerceAtMost(100)
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = if (save.pasturePens.isEmpty()) "Ternak Wilayahku (Taruh Kandang di Wilayahku dulu)" else "Ternak Wilayahku (${save.animals.size}/$maxAnimCap)",
                                            style = MaterialTheme.typography.titleSmall,
                                            color = SovereignGold
                                        )
                                    }
                                    items(GameCatalog.animals, key = { it.type }) { anim ->
                                        val maxAnimCap = (save.pasturePens.size * GameCatalog.ANIMALS_PER_PEN).coerceAtMost(100)
                                        val prod = GameCatalog.itemById[anim.productItemId]?.name ?: anim.productItemId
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
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                                    modifier = Modifier.weight(1f)
                                                ) {
                                                    Icon(Icons.Filled.Pets, contentDescription = null, tint = Color(anim.colorHex))
                                                    Column {
                                                        Text(anim.name, style = MaterialTheme.typography.titleSmall, color = ParchmentText)
                                                        Text(
                                                            "Hasil: $prod tiap ${anim.produceSeconds} dtk • +${anim.powerBonus} Kekuasaan",
                                                            style = MaterialTheme.typography.bodySmall,
                                                            color = MutedSageText
                                                        )
                                                    }
                                                }
                                                Button(
                                                    onClick = { onBuyAnimal(anim.type) },
                                                    enabled = save.estateUnlocked && save.pasturePens.isNotEmpty() && save.gold >= anim.buyPrice && save.animals.size < maxAnimCap,
                                                    colors = ButtonDefaults.buttonColors(containerColor = MeadowEmerald, contentColor = DeepForestBg),
                                                    modifier = Modifier.height(48.dp)
                                                ) {
                                                    Text("${anim.buyPrice}G")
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
fun BuildPanel(
    save: PlayerSave,
    onUpgradeHouse: () -> Unit,
    onBuildStructure: (String) -> Unit,
    onUpgradeTool: (String) -> Unit,
    onClose: () -> Unit
) {
    var tab by remember { mutableIntStateOf(0) }
    PanelModalFrame(
        title = "Bangun Rumah & Kerajaan",
        subtitle = "Tingkatkan rumah menjadi Istana Agung & bangun monumen kekuasaan",
        icon = Icons.Filled.Castle,
        gold = save.gold,
        onClose = onClose
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            PanelTabRow(
                tabs = listOf("Rumah (Lv.${save.houseLevel}/12)", "Bangunan Wilayah", "Upgrade Alat"),
                selectedIndex = tab,
                onSelect = { tab = it }
            )
            Spacer(modifier = Modifier.height(10.dp))

            when (tab) {
                0 -> {
                    val curTier = GameCatalog.houseTiers.firstOrNull { it.level == save.houseLevel.toInt() }
                    val nextTier = GameCatalog.houseTiers.firstOrNull { it.level == save.houseLevel.toInt() + 1 }
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        item {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = ForestCardSurface,
                                border = BorderStroke(1.5.dp, SovereignGold.copy(alpha = 0.65f))
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    if (!save.estateUnlocked) {
                                        Text(
                                            text = "Wilayahku Belum Dibeli",
                                            style = MaterialTheme.typography.headlineSmall,
                                            color = CrimsonAlert,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = "Kunjungi Gerbang Wilayahku di utara Alun-Alun (minimal Level ${GameCatalog.ESTATE_UNLOCK_LEVEL} & ${GameCatalog.ESTATE_UNLOCK_GOLD} Emas) untuk membeli wilayah & memulai Rumah Lv.1!",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = ParchmentText
                                        )
                                    } else {
                                        Text(
                                            text = "Saat Ini: ${curTier?.name ?: "Rumah"} (Lv.${save.houseLevel}/12)",
                                            style = MaterialTheme.typography.headlineSmall,
                                            color = SovereignGold
                                        )
                                        Text(
                                            text = curTier?.subtitle ?: "",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MutedSageText
                                        )
                                        Spacer(modifier = Modifier.height(10.dp))

                                        if (nextTier == null) {
                                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                                Icon(Icons.Filled.Star, contentDescription = null, tint = SovereignGold)
                                                Text("Istana Maharaja Agung Maksimal (Lv.12)! Kamu telah mencapai takhta tertinggi!", color = MeadowEmerald, fontWeight = FontWeight.Bold)
                                            }
                                        } else {
                                            Text(
                                                text = "Berikutnya: ${nextTier.name} (Lv.${nextTier.level}) • +${nextTier.powerBonus - (curTier?.powerBonus ?: 0)} Kekuasaan",
                                                style = MaterialTheme.typography.titleMedium,
                                                color = ParchmentText,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Spacer(modifier = Modifier.height(8.dp))
                                            ResourceRequirementChips(
                                                save = save,
                                                goldCost = nextTier.goldCost,
                                                resourceCosts = nextTier.resourceCosts,
                                                requiredPlayerLevel = nextTier.requiredPlayerLevel
                                            )
                                            Spacer(modifier = Modifier.height(12.dp))
                                            val levelOk = save.level >= nextTier.requiredPlayerLevel
                                            val canUpgrade = levelOk && save.gold >= nextTier.goldCost &&
                                                nextTier.resourceCosts.all { (id, req) -> save.countOf(id) >= req }
                                            Button(
                                                onClick = onUpgradeHouse,
                                                enabled = canUpgrade,
                                                colors = ButtonDefaults.buttonColors(containerColor = SovereignGold, contentColor = DeepForestBg),
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(50.dp)
                                                    .testTag("upgrade_house_button")
                                            ) {
                                                Text(
                                                    if (!levelOk) "Butuh Player Lv.${nextTier.requiredPlayerLevel}" else "Tingkatkan ke ${nextTier.name} (Lv.${nextTier.level})",
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                        item {
                            Text("Tahap Evolusi Rumah (Lv.1 – Lv.12)", style = MaterialTheme.typography.titleSmall, color = MutedSageText)
                        }
                        items(GameCatalog.houseTiers, key = { it.level }) { tier ->
                            val reached = save.estateUnlocked && save.houseLevel >= tier.level
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (reached) MeadowEmerald.copy(alpha = 0.14f) else ForestCardSurface,
                                border = BorderStroke(1.dp, if (reached) MeadowEmerald else ForestBorder)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text("Lv.${tier.level} • ${tier.name}", color = ParchmentText, style = MaterialTheme.typography.titleSmall)
                                        Text("Syarat Player: Lv.${tier.requiredPlayerLevel}", color = MutedSageText, style = MaterialTheme.typography.labelSmall)
                                    }
                                    Text("+${tier.powerBonus} Kekuasaan", color = SovereignGold, style = MaterialTheme.typography.labelMedium)
                                }
                            }
                        }
                    }
                }
                1 -> {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(GameCatalog.structures, key = { it.id }) { struct ->
                            val built = save.structures.contains(struct.id)
                            val canBuild = save.estateUnlocked && !built && save.gold >= struct.goldCost &&
                                struct.resourceCosts.all { (id, req) -> save.countOf(id) >= req }
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = ForestCardSurface,
                                border = BorderStroke(1.dp, if (built) MeadowEmerald else ForestBorder)
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(struct.name, style = MaterialTheme.typography.titleMedium, color = ParchmentText)
                                            Text(struct.description, style = MaterialTheme.typography.bodySmall, color = MutedSageText)
                                        }
                                        if (built) {
                                            val isPlaced = save.placedStructures.any { it.structureId == struct.id }
                                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                                Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = if (isPlaced) MeadowEmerald else SovereignGold, modifier = Modifier.size(20.dp))
                                                Text(
                                                    if (isPlaced) "Berdiri" else "Di Tas",
                                                    color = if (isPlaced) MeadowEmerald else SovereignGold,
                                                    style = MaterialTheme.typography.labelLarge
                                                )
                                            }
                                        } else {
                                            Button(
                                                onClick = { onBuildStructure(struct.id) },
                                                enabled = canBuild,
                                                colors = ButtonDefaults.buttonColors(containerColor = SovereignGold, contentColor = DeepForestBg),
                                                modifier = Modifier.height(48.dp)
                                            ) {
                                                Text(if (!save.estateUnlocked) "Terkunci" else "Bangun")
                                            }
                                        }
                                    }
                                    if (!built) {
                                        Spacer(modifier = Modifier.height(8.dp))
                                        ResourceRequirementChips(save, struct.goldCost, struct.resourceCosts)
                                        if (!save.estateUnlocked) {
                                            Spacer(modifier = Modifier.height(6.dp))
                                            Text(
                                                text = "Syarat: Minimal memiliki/membeli Wilayahku pada Level ${GameCatalog.ESTATE_UNLOCK_LEVEL} (${GameCatalog.ESTATE_UNLOCK_GOLD} Emas)",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = CrimsonAlert,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                else -> {
                    val swordLv = save.swordLevel.toInt()
                    val atkNow = com.example.data.CombatCatalog.basePlayerAttack(save.level, save.swordLevel, save.powerScore)
                    val hpNow = save.computeMaxHp()
                    val tools = listOf(
                        ToolUpgradeEntry(
                            "sword",
                            com.example.data.CombatCatalog.swordName(swordLv),
                            "Senjata Hunt & Raid Bos • ATK $atkNow, Max HP $hpNow",
                            swordLv
                        ),
                        ToolUpgradeEntry("axe", "Kapak Rimba", "Meningkatkan kecepatan & hasil tebang kayu", save.axeLevel.toInt()),
                        ToolUpgradeEntry("pickaxe", "Beliung Kristal", "Meningkatkan kecepatan & hasil tambang bijih", save.pickaxeLevel.toInt()),
                        ToolUpgradeEntry("rod", "Pancing Danau", "Meningkatkan peluang ikan langka & kecepatan pancing", save.rodLevel.toInt())
                    )
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(tools, key = { it.key }) { tool ->
                            val cost = GameCatalog.toolUpgradeCost(tool.level)
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = ForestCardSurface,
                                border = BorderStroke(1.dp, if (tool.key == "sword") SovereignGold.copy(alpha = 0.7f) else ForestBorder)
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Icon(Icons.Filled.Build, contentDescription = null, tint = SovereignGold)
                                            Column {
                                                Text("${tool.name} (Lv.${tool.level} / 5)", style = MaterialTheme.typography.titleMedium, color = ParchmentText)
                                                Text(tool.desc, style = MaterialTheme.typography.bodySmall, color = MutedSageText)
                                            }
                                        }
                                        if (cost != null) {
                                            val canUp = save.gold >= cost.first && cost.second.all { (id, req) -> save.countOf(id) >= req }
                                            Button(
                                                onClick = { onUpgradeTool(tool.key) },
                                                enabled = canUp,
                                                colors = ButtonDefaults.buttonColors(containerColor = MeadowEmerald, contentColor = DeepForestBg),
                                                modifier = Modifier
                                                    .height(48.dp)
                                                    .testTag("upgrade_tool_${tool.key}")
                                            ) {
                                                Text("Upgrade")
                                            }
                                        } else {
                                            Text("MAX", color = SovereignGold, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                    if (cost != null) {
                                        Spacer(modifier = Modifier.height(8.dp))
                                        ResourceRequirementChips(save, cost.first, cost.second)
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ResourceRequirementChips(
    save: PlayerSave,
    goldCost: Int,
    resourceCosts: Map<String, Int>,
    requiredPlayerLevel: Int? = null
) {
    FlowRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        if (requiredPlayerLevel != null) {
            ReqChip("Player Lv.${save.level}/$requiredPlayerLevel", save.level >= requiredPlayerLevel)
        }
        val goldOk = save.gold >= goldCost
        ReqChip("Emas: ${save.gold}/$goldCost", goldOk)
        resourceCosts.entries.forEach { (id, req) ->
            val have = save.countOf(id)
            val fullName = GameCatalog.itemById[id]?.name ?: id
            ReqChip("$fullName: $have/$req", have >= req)
        }
    }
}

@Composable
private fun ReqChip(label: String, satisfied: Boolean) {
    Surface(
        shape = RoundedCornerShape(8.dp),
        color = if (satisfied) MeadowEmerald.copy(alpha = 0.16f) else CrimsonAlert.copy(alpha = 0.16f),
        border = BorderStroke(1.dp, if (satisfied) MeadowEmerald else CrimsonAlert)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = if (satisfied) MeadowEmerald else CrimsonAlert,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}

private data class ToolUpgradeEntry(
    val key: String,
    val name: String,
    val desc: String,
    val level: Int
)
