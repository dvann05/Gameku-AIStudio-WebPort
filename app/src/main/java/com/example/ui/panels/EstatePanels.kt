package com.example.ui.panels

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Castle
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.GameCatalog
import com.example.data.ItemCategory
import com.example.data.PlayerSave
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.DeepForestBg
import com.example.ui.theme.ForestBorder
import com.example.ui.theme.ForestCardSurface
import com.example.ui.theme.LakeTurquoise
import com.example.ui.theme.MeadowEmerald
import com.example.ui.theme.MutedSageText
import com.example.ui.theme.ParchmentText
import com.example.ui.theme.SovereignGold

@Composable
fun EstateGatePanel(
    save: PlayerSave,
    onPurchaseEstate: () -> Unit,
    onClose: () -> Unit
) {
    val levelOk = save.level >= GameCatalog.ESTATE_UNLOCK_LEVEL
    val goldOk = save.gold >= GameCatalog.ESTATE_UNLOCK_GOLD
    val canBuy = levelOk && goldOk

    PanelModalFrame(
        title = "Gerbang Wilayahku",
        subtitle = "Beli hamparan wilayah pribadimu untuk rumah Lv.1–12, pertanian & peternakan bebas!",
        icon = Icons.Filled.Castle,
        gold = save.gold,
        onClose = onClose
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(bottom = 8.dp)
        ) {
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = ForestCardSurface,
                    border = BorderStroke(1.6.dp, SovereignGold.copy(alpha = 0.75f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(104.dp)
                                .background(MeadowEmerald.copy(alpha = 0.14f), RoundedCornerShape(14.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.spr_house_lv1),
                                contentDescription = "Rumah Lv.1",
                                contentScale = ContentScale.Fit,
                                modifier = Modifier.size(92.dp)
                            )
                        }
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Text(
                                text = "Hamparan Wilayah Pribadi",
                                style = MaterialTheme.typography.titleMedium,
                                color = SovereignGold,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Saat membeli Wilayahku, kamu langsung mendapatkan Rumah Lv.1 (Gubuk Perintis) dan 1 NPC Pengurus Wilayah (Pengurus Nara).",
                                style = MaterialTheme.typography.bodySmall,
                                color = ParchmentText
                            )
                            Text(
                                text = "Di dalam Wilayahku, kamu bebas membeli & menaruh Tanah Pertanian serta Kandang Peternakan di mana saja!",
                                style = MaterialTheme.typography.bodySmall,
                                color = MutedSageText
                            )
                        }
                    }
                }
            }

            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = DeepForestBg,
                    border = BorderStroke(1.2.dp, ForestBorder)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "Syarat Pembelian Wilayahku",
                            style = MaterialTheme.typography.titleSmall,
                            color = SovereignGold,
                            fontWeight = FontWeight.Bold
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = if (levelOk) MeadowEmerald.copy(alpha = 0.16f) else CrimsonAlert.copy(alpha = 0.16f),
                                border = BorderStroke(1.dp, if (levelOk) MeadowEmerald else CrimsonAlert)
                            ) {
                                Text(
                                    text = "Level Pemain: Lv.${save.level} / Lv.${GameCatalog.ESTATE_UNLOCK_LEVEL}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (levelOk) MeadowEmerald else CrimsonAlert,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = if (goldOk) MeadowEmerald.copy(alpha = 0.16f) else CrimsonAlert.copy(alpha = 0.16f),
                                border = BorderStroke(1.dp, if (goldOk) MeadowEmerald else CrimsonAlert)
                            ) {
                                Text(
                                    text = "Emas: ${save.gold} / ${GameCatalog.ESTATE_UNLOCK_GOLD}G",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (goldOk) MeadowEmerald else CrimsonAlert,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }

                        Button(
                            onClick = onPurchaseEstate,
                            enabled = canBuy,
                            colors = ButtonDefaults.buttonColors(containerColor = SovereignGold, contentColor = DeepForestBg),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                        ) {
                            Text(
                                text = if (canBuy) "Beli Wilayahku (10.000 Emas)" else "Syarat Belum Terpenuhi",
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun EstateShopPanel(
    save: PlayerSave,
    onBuyItem: (String, Int) -> Unit,
    onSelectItem: (String) -> Unit,
    onBuyAnimal: (String) -> Unit,
    onClose: () -> Unit
) {
    var tab by remember { mutableIntStateOf(0) }
    val seedItems = remember { GameCatalog.items.filter { it.category == ItemCategory.SEED && it.buyPrice != null } }
    val estateItems = remember { GameCatalog.items.filter { it.category == ItemCategory.ESTATE && it.buyPrice != null } }
    val furnitureItems = remember { GameCatalog.items.filter { it.category == ItemCategory.FURNITURE && it.buyPrice != null } }
    val maxAnimals = (save.pasturePens.size * GameCatalog.ANIMALS_PER_PEN).coerceAtMost(100)

    PanelModalFrame(
        title = "Pengurus Nara — Toko Wilayahku",
        subtitle = "Beli Tanah Pertanian, Kandang, Ternak, Bibit ∞ & 16 Furnitur Rumah!",
        icon = Icons.Filled.Storefront,
        gold = save.gold,
        onClose = onClose
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            PanelTabRow(
                tabs = listOf("Tanah & Kandang", "Ternak (${save.animals.size}/$maxAnimals)", "Bibit ∞", "Furnitur (${furnitureItems.size})"),
                selectedIndex = tab,
                onSelect = { tab = it }
            )
            Spacer(modifier = Modifier.height(10.dp))

            when (tab) {
                0 -> {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        contentPadding = PaddingValues(bottom = 8.dp)
                    ) {
                        item {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = DeepForestBg,
                                border = BorderStroke(1.dp, MeadowEmerald.copy(alpha = 0.65f))
                            ) {
                                Text(
                                    text = "Tips Bebas Taruh: Beli Tanah Pertanian atau Kandang, tekan 'Pasang Sekarang', lalu jalan ke area rumput kosong mana saja di Wilayahku dan tekan tombol A!",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ParchmentText,
                                    modifier = Modifier.padding(10.dp)
                                )
                            }
                        }
                        items(estateItems, key = { it.id }) { item ->
                            val price = item.buyPrice ?: 0
                            val inBag = save.countOf(item.id)
                            val iconRes = itemIconRes(item.id)
                            val placedInfo = if (item.id == "farm_plot_item") {
                                "Terpasang: ${save.farmPlots.size}/${GameCatalog.MAX_FARM_PLOTS} petak • Di Tas: $inBag"
                            } else {
                                val pType = GameCatalog.penTypeFromItemId(item.id) ?: "chicken"
                                val countThisType = save.pasturePens.count { it.penType == pType }
                                "Terpasang: $countThisType (Total ${save.pasturePens.size}/${GameCatalog.MAX_PASTURE_PENS}) • Di Tas: $inBag"
                            }
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = ForestCardSurface,
                                border = BorderStroke(1.2.dp, SovereignGold.copy(alpha = 0.65f))
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(54.dp)
                                            .background(item.color.copy(alpha = 0.22f), RoundedCornerShape(12.dp)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (iconRes != null) {
                                            Image(
                                                painter = painterResource(id = iconRes),
                                                contentDescription = item.name,
                                                contentScale = ContentScale.Fit,
                                                modifier = Modifier.size(44.dp)
                                            )
                                        }
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(item.name, style = MaterialTheme.typography.titleSmall, color = ParchmentText, fontWeight = FontWeight.Bold)
                                        Text(placedInfo, style = MaterialTheme.typography.labelSmall, color = LakeTurquoise, fontWeight = FontWeight.Bold)
                                        Text(item.description, style = MaterialTheme.typography.bodySmall, color = MutedSageText)
                                    }
                                    Column(
                                        verticalArrangement = Arrangement.spacedBy(5.dp),
                                        horizontalAlignment = Alignment.End
                                    ) {
                                        Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                                            Button(
                                                onClick = { onBuyItem(item.id, 1) },
                                                enabled = save.gold >= price,
                                                colors = ButtonDefaults.buttonColors(containerColor = SovereignGold, contentColor = DeepForestBg),
                                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                                modifier = Modifier.height(40.dp)
                                            ) {
                                                Text("Beli ${price}G")
                                            }
                                            if (item.id == "farm_plot_item") {
                                                OutlinedButton(
                                                    onClick = { onBuyItem(item.id, 4) },
                                                    enabled = save.gold >= price * 4,
                                                    border = BorderStroke(1.dp, SovereignGold),
                                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                                                    modifier = Modifier.height(40.dp)
                                                ) {
                                                    Text("4x", color = SovereignGold)
                                                }
                                            }
                                        }
                                        if (inBag > 0) {
                                            Button(
                                                onClick = { onSelectItem(item.id) },
                                                colors = ButtonDefaults.buttonColors(containerColor = MeadowEmerald, contentColor = DeepForestBg),
                                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                                modifier = Modifier.height(38.dp)
                                            ) {
                                                Text("Pasang Sekarang", fontWeight = FontWeight.Bold)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                1 -> {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        contentPadding = PaddingValues(bottom = 8.dp)
                    ) {
                        if (save.pasturePens.isEmpty()) {
                            item {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = CrimsonAlert.copy(alpha = 0.14f),
                                    border = BorderStroke(1.dp, CrimsonAlert)
                                ) {
                                    Text(
                                        text = "Belum ada Kandang Peternakan! Beli & taruh minimal 1 Kandang di tab 'Tanah & Kandang' dulu agar hewan ternak bisa ditempatkan.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = CrimsonAlert,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(12.dp)
                                    )
                                }
                            }
                        }
                        items(GameCatalog.animals, key = { it.type }) { anim ->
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
                                            Text(anim.name, style = MaterialTheme.typography.titleSmall, color = ParchmentText, fontWeight = FontWeight.Bold)
                                            Text(
                                                "Hasil: $prod tiap ${anim.produceSeconds} dtk • +${anim.powerBonus} Kekuasaan",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MutedSageText
                                            )
                                        }
                                    }
                                    val reqPenType = GameCatalog.requiredPenTypeForAnimal(anim.type)
                                    val hasMatchingPen = save.pasturePens.any { it.penType == reqPenType }
                                    Button(
                                        onClick = { onBuyAnimal(anim.type) },
                                        enabled = save.gold >= anim.buyPrice && hasMatchingPen,
                                        colors = ButtonDefaults.buttonColors(containerColor = MeadowEmerald, contentColor = DeepForestBg),
                                        modifier = Modifier.height(46.dp)
                                    ) {
                                        Text("${anim.buyPrice}G", fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }
                2 -> {
                    ShopItemGridContent(
                        items = seedItems,
                        save = save,
                        isSeedShop = true,
                        onBuyItem = onBuyItem
                    )
                }
                else -> {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        contentPadding = PaddingValues(bottom = 8.dp)
                    ) {
                        item {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = DeepForestBg,
                                border = BorderStroke(1.dp, SovereignGold.copy(alpha = 0.65f))
                            ) {
                                Text(
                                    text = "Tips Dekorasi Rumah: Beli furnitur di sini, lalu dekati Rumahmu di Wilayahku & tekan A untuk Masuk. Pilih furnitur dari Tas, putar arahnya dengan ↻, lalu tekan A untuk menaruh rapi di kotak grid!",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ParchmentText,
                                    modifier = Modifier.padding(10.dp)
                                )
                            }
                        }
                        items(furnitureItems, key = { it.id }) { item ->
                            val price = item.buyPrice ?: 0
                            val inBag = save.countOf(item.id)
                            val iconRes = itemIconRes(item.id)
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = ForestCardSurface,
                                border = BorderStroke(1.2.dp, SovereignGold.copy(alpha = 0.55f))
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(54.dp)
                                            .background(item.color.copy(alpha = 0.20f), RoundedCornerShape(12.dp)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (iconRes != null) {
                                            Image(
                                                painter = painterResource(id = iconRes),
                                                contentDescription = item.name,
                                                contentScale = ContentScale.Fit,
                                                modifier = Modifier.size(46.dp)
                                            )
                                        }
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(item.name, style = MaterialTheme.typography.titleSmall, color = ParchmentText, fontWeight = FontWeight.Bold)
                                        Text(
                                            text = "Di Tas: $inBag • +${item.powerValue} Kekuasaan",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = LakeTurquoise,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(item.description, style = MaterialTheme.typography.bodySmall, color = MutedSageText)
                                    }
                                    Column(
                                        verticalArrangement = Arrangement.spacedBy(5.dp),
                                        horizontalAlignment = Alignment.End
                                    ) {
                                        Button(
                                            onClick = { onBuyItem(item.id, 1) },
                                            enabled = save.gold >= price,
                                            colors = ButtonDefaults.buttonColors(containerColor = SovereignGold, contentColor = DeepForestBg),
                                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                            modifier = Modifier.height(38.dp)
                                        ) {
                                            Text("Beli ${price}G", fontWeight = FontWeight.Bold)
                                        }
                                        if (inBag > 0L) {
                                            Button(
                                                onClick = { onSelectItem(item.id) },
                                                colors = ButtonDefaults.buttonColors(containerColor = MeadowEmerald, contentColor = DeepForestBg),
                                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                                modifier = Modifier.height(34.dp)
                                            ) {
                                                Text("Bawa", fontWeight = FontWeight.Bold)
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
