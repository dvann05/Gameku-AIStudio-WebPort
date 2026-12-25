package com.example.ui.panels

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.GameCatalog
import com.example.data.GameItemDef
import com.example.data.ItemCategory
import com.example.data.PlayerSave
import com.example.ui.game.rememberGameSpriteAtlas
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

enum class KioskKind(val title: String, val subtitle: String, val category: ItemCategory) {
    WEAPONS(
        title = "Bengkel Tempa Senjata",
        subtitle = "Tempa 29 Pedang dengan Bahan + Koin (mulai 10.000G, kelipatan 2) • Pedang Kayu gratis pemula!",
        category = ItemCategory.WEAPON
    ),
    SEEDS(
        title = "Kios Benih Sayur & Buah ∞",
        subtitle = "32 Jenis Benih Segar • Stok Unlimited • Otomatis dibawa ke ladang!",
        category = ItemCategory.SEED
    ),
    MAGIC(
        title = "Kios Ramuan & Sihir ∞",
        subtitle = "Ramuan Pemulih HP & Energi • Stok Unlimited untuk berburu & Raid!",
        category = ItemCategory.CONSUMABLE
    )
}

@Composable
fun KioskShopPanel(
    kind: KioskKind,
    save: PlayerSave,
    onBuyItem: (String, Int) -> Unit,
    onForgeWeapon: (String) -> Unit = {},
    onEquipOrBuyCosmetic: (String) -> Unit = {},
    onClose: () -> Unit
) {
    val shopItems = remember(kind) {
        GameCatalog.items.filter { it.category == kind.category && it.buyPrice != null }
    }
    var magicTab by remember(kind) { mutableIntStateOf(0) }
    val atlas = rememberGameSpriteAtlas()
    PanelModalFrame(
        title = kind.title,
        subtitle = if (kind == KioskKind.MAGIC) "Ramuan, Makanan & Toko Efek Teleportasi (Dasar 10rb • Elit 20rb • Master 40rb)" else kind.subtitle,
        icon = Icons.Filled.Storefront,
        gold = save.gold,
        onClose = onClose
    ) {
        if (kind == KioskKind.WEAPONS) {
            WeaponForgeContent(
                save = save,
                onForgeWeapon = onForgeWeapon
            )
        } else if (kind == KioskKind.MAGIC) {
            Column(modifier = Modifier.fillMaxSize()) {
                PanelTabRow(
                    tabs = listOf("Ramuan & Sihir", "Efek Teleportasi"),
                    selectedIndex = magicTab,
                    onSelect = { magicTab = it }
                )
                Spacer(modifier = Modifier.height(8.dp))
                if (magicTab == 1) {
                    TeleportEffectShopContent(
                        save = save,
                        atlas = atlas,
                        onEquipOrBuyCosmetic = onEquipOrBuyCosmetic,
                        modifier = Modifier.weight(1f).fillMaxWidth()
                    )
                } else {
                    Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                        ShopItemGridContent(
                            items = shopItems,
                            save = save,
                            isSeedShop = false,
                            onBuyItem = onBuyItem
                        )
                    }
                }
            }
        } else {
            ShopItemGridContent(
                items = shopItems,
                save = save,
                isSeedShop = kind == KioskKind.SEEDS,
                onBuyItem = onBuyItem
            )
        }
    }
}

@Composable
fun ShopItemGridContent(
    items: List<GameItemDef>,
    save: PlayerSave,
    isSeedShop: Boolean,
    onBuyItem: (String, Int) -> Unit
) {
    var inspectedId by remember(items) { mutableStateOf<String?>(null) }
    val selected = items.firstOrNull { it.id == inspectedId }

    Box(modifier = Modifier.fillMaxSize()) {
        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 78.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(bottom = 8.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(items, key = { it.id }) { item ->
                val price = item.buyPrice ?: 0
                val isSelected = item.id == selected?.id
                val owned = save.countOf(item.id)
                val iconRes = itemIconRes(item.id)
                val wFx = GameCatalog.weaponEffectById[item.id]

                Surface(
                    onClick = { inspectedId = item.id },
                    shape = RoundedCornerShape(14.dp),
                    color = if (isSelected) DeepForestBg else Color(0xFFF6E9CC),
                    border = BorderStroke(
                        width = if (isSelected) 2.2.dp else 1.2.dp,
                        color = if (isSelected) SovereignGold else if (wFx != null) Color(wFx.quality.colorHex) else ForestBorder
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
                                .background(item.color.copy(alpha = 0.20f), RoundedCornerShape(10.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            if (iconRes != null) {
                                Image(
                                    painter = painterResource(id = iconRes),
                                    contentDescription = item.name,
                                    contentScale = ContentScale.Fit,
                                    modifier = Modifier.size(40.dp)
                                )
                            }
                            if (wFx != null) {
                                Surface(
                                    shape = RoundedCornerShape(5.dp),
                                    color = Color(wFx.quality.colorHex),
                                    modifier = Modifier
                                        .align(Alignment.TopStart)
                                        .padding(2.dp)
                                ) {
                                    Text(
                                        text = wFx.quality.label.take(3).uppercase(),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 3.dp, vertical = 1.dp)
                                    )
                                }
                            }
                            Text(
                                text = "∞",
                                style = MaterialTheme.typography.labelSmall,
                                color = MeadowEmerald,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(end = 3.dp, top = 1.dp)
                            )
                            if (owned > 0) {
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = ParchmentText.copy(alpha = 0.88f),
                                    modifier = Modifier
                                        .align(Alignment.BottomEnd)
                                        .padding(2.dp)
                                ) {
                                    Text(
                                        text = "×$owned",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color(0xFFFFE599),
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                                    )
                                }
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
                        Text(
                            text = "${price}G",
                            style = MaterialTheme.typography.labelSmall,
                            color = SovereignGold,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        if (selected != null) {
            val price = selected.buyPrice ?: 0
            val owned = save.countOf(selected.id)
            val iconRes = itemIconRes(selected.id)
            val selWfx = GameCatalog.weaponEffectById[selected.id]
            val bulkQty = if (isSeedShop) 10 else 5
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
                                    text = if (selWfx != null) "${selected.name} [${selWfx.quality.label}]" else selected.name,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = ParchmentText,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "Harga: ${price}G  •  Di Tas: ×$owned",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = SovereignGold
                                )
                            }
                            Surface(
                                onClick = { inspectedId = null },
                                shape = CircleShape,
                                color = Color(0xFFC83E3E),
                                modifier = Modifier.size(28.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text("×", color = Color.White, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                        Text(
                            text = if (selWfx != null) "Efek ${selWfx.effectType.label}: ${selWfx.summary} • +${selected.powerValue / 4} ATK\n${selected.description}" else selected.description,
                            style = MaterialTheme.typography.bodySmall,
                            color = if (selWfx != null) Color(selWfx.quality.colorHex) else MutedSageText
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = { onBuyItem(selected.id, 1) },
                                enabled = save.gold >= price,
                                colors = ButtonDefaults.buttonColors(containerColor = SovereignGold, contentColor = DeepForestBg),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                modifier = Modifier.weight(1f).height(38.dp)
                            ) {
                                Text("Beli 1 (${price}G)", style = MaterialTheme.typography.labelMedium)
                            }
                            OutlinedButton(
                                onClick = { onBuyItem(selected.id, bulkQty) },
                                enabled = save.gold >= price * bulkQty,
                                border = BorderStroke(1.dp, SovereignGold),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                modifier = Modifier.height(38.dp)
                            ) {
                                Text("Beli ${bulkQty}x", color = SovereignGold, style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun WeaponForgeContent(
    save: PlayerSave,
    onForgeWeapon: (String) -> Unit
) {
    var weaponTab by remember(save.appearance.isMage) { mutableIntStateOf(if (save.appearance.isMage) 1 else 0) }
    val recipes = if (weaponTab == 1) GameCatalog.staffForgeRecipes else GameCatalog.weaponForgeRecipes
    var selectedWeaponId by remember(weaponTab) { mutableStateOf(recipes.first().weaponId) }
    val selectedRecipe = GameCatalog.weaponForgeById[selectedWeaponId] ?: recipes.first()
    val selectedItem = GameCatalog.itemById[selectedRecipe.weaponId]
    val selectedFx = GameCatalog.weaponEffectById[selectedRecipe.weaponId]
    val hasGold = save.gold >= selectedRecipe.goldCost
    val hasAllIngredients = selectedRecipe.ingredients.all { (id, qty) -> save.countOf(id) >= qty }
    val canForge = hasGold && hasAllIngredients

    Column(modifier = Modifier.fillMaxSize()) {
        PanelTabRow(
            tabs = listOf("Pedang (29)", "Tongkat Mage (29)"),
            selectedIndex = weaponTab,
            onSelect = { weaponTab = it }
        )
        Spacer(modifier = Modifier.height(8.dp))

    Row(
        modifier = Modifier.weight(1f).fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Left: Grid of all 29 Forgeable Swords (sword_02..sword_30)
        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 78.dp),
            verticalArrangement = Arrangement.spacedBy(7.dp),
            horizontalArrangement = Arrangement.spacedBy(7.dp),
            contentPadding = PaddingValues(bottom = 8.dp),
            modifier = Modifier
                .weight(0.56f)
                .fillMaxHeight()
        ) {
            items(recipes, key = { it.weaponId }) { rec ->
                val item = GameCatalog.itemById[rec.weaponId] ?: return@items
                val wfx = GameCatalog.weaponEffectById[rec.weaponId]
                val owned = save.countOf(rec.weaponId)
                val isSel = selectedWeaponId == rec.weaponId
                val ready = save.gold >= rec.goldCost && rec.ingredients.all { (id, qty) -> save.countOf(id) >= qty }
                val borderCol = when {
                    isSel -> SovereignGold
                    ready -> MeadowEmerald
                    wfx != null -> Color(wfx.quality.colorHex).copy(alpha = 0.65f)
                    else -> ForestBorder
                }
                val iconRes = itemIconRes(rec.weaponId)
                Surface(
                    onClick = { selectedWeaponId = rec.weaponId },
                    shape = RoundedCornerShape(12.dp),
                    color = if (isSel) DeepForestBg else ForestCardSurface,
                    border = BorderStroke(if (isSel || ready) 1.8.dp else 1.dp, borderCol)
                ) {
                    Column(
                        modifier = Modifier.padding(6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .background(Color(item.accentHex).copy(alpha = 0.16f), RoundedCornerShape(9.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            if (iconRes != null) {
                                Image(
                                    painter = painterResource(iconRes),
                                    contentDescription = item.name,
                                    contentScale = ContentScale.Fit,
                                    modifier = Modifier.size(40.dp)
                                )
                            }
                            if (owned > 0L) {
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = MeadowEmerald,
                                    modifier = Modifier.align(Alignment.TopEnd)
                                ) {
                                    Text(
                                        text = "×$owned",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = DeepForestBg,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                                    )
                                }
                            }
                        }
                        Text(
                            text = item.name,
                            style = MaterialTheme.typography.labelSmall,
                            color = ParchmentText,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = "${rec.goldCost / 1000}rb G",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (ready) MeadowEmerald else SovereignGold,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }

        // Right: Selected Weapon Forge Details + Ingredients + Gold + Tempa Button
        Surface(
            modifier = Modifier
                .weight(0.44f)
                .fillMaxHeight(),
            shape = RoundedCornerShape(14.dp),
            color = ForestPanelSurface,
            border = BorderStroke(1.5.dp, if (selectedFx != null) Color(selectedFx.quality.colorHex) else SovereignGold)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(10.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(5.dp), modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val selIcon = itemIconRes(selectedRecipe.weaponId)
                        if (selIcon != null) {
                            Image(
                                painter = painterResource(selIcon),
                                contentDescription = selectedItem?.name,
                                contentScale = ContentScale.Fit,
                                modifier = Modifier.size(44.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = selectedItem?.name ?: selectedRecipe.weaponId,
                                style = MaterialTheme.typography.titleSmall,
                                color = ParchmentText,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            if (selectedFx != null) {
                                Text(
                                    text = "${selectedFx.quality.label} • +${(selectedItem?.powerValue ?: 0) / 4} ATK • ${selectedFx.summary}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color(selectedFx.quality.colorHex),
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 2
                                )
                            }
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = DeepForestBg.copy(alpha = 0.72f),
                        border = BorderStroke(1.dp, if (hasGold) SovereignGold else CrimsonAlert)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 8.dp, vertical = 5.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Biaya Tempa:", style = MaterialTheme.typography.labelSmall, color = MutedSageText)
                            Text(
                                text = "${selectedRecipe.goldCost} Emas",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (hasGold) SovereignGold else CrimsonAlert,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Text(
                        text = "Bahan Diperlukan:",
                        style = MaterialTheme.typography.labelSmall,
                        color = MutedSageText,
                        fontWeight = FontWeight.Bold
                    )

                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        items(selectedRecipe.ingredients.entries.toList(), key = { it.key }) { (ingId, reqQty) ->
                            val have = save.countOf(ingId)
                            val ok = have >= reqQty
                            val ingName = GameCatalog.itemById[ingId]?.name ?: ingId
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "• $ingName",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ParchmentText,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                Text(
                                    text = "$have/$reqQty",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (ok) MeadowEmerald else CrimsonAlert,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))
                Button(
                    onClick = { onForgeWeapon(selectedRecipe.weaponId) },
                    enabled = canForge,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (canForge) SovereignGold else ForestCardSurface,
                        contentColor = DeepForestBg,
                        disabledContainerColor = ForestCardSurface,
                        disabledContentColor = MutedSageText
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(40.dp)
                ) {
                    Text(
                        text = if (canForge) "TEMPA SENJATA" else "BAHAN / EMAS KURANG",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
    }
}
