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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Storefront
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.ChristmasEvent
import com.example.data.PlayerSave
import com.example.ui.theme.CrimsonAlert
import com.example.ui.theme.DeepForestBg
import com.example.ui.theme.ForestBorder
import com.example.ui.theme.ForestCardSurface
import com.example.ui.theme.LakeTurquoise
import com.example.ui.theme.MeadowEmerald
import com.example.ui.theme.MeadowEmeraldSoft
import com.example.ui.theme.MutedSageText
import com.example.ui.theme.ParchmentText
import com.example.ui.theme.SovereignGold
import com.example.ui.theme.SovereignGoldDark
import com.example.ui.theme.SovereignGoldSoft

@Composable
fun ChristmasExchangePanel(
    save: PlayerSave,
    onExchange: (String) -> Unit,
    onClose: () -> Unit
) {
    val giftCount = save.countOf(ChristmasEvent.GIFT_ITEM_ID)
    PanelModalFrame(
        title = "Tukar Kado Natal — Sinterklas",
        subtitle = "Event Natal s/d 2 Januari 2027 • Hadiah Permanen",
        icon = Icons.Filled.Storefront,
        gold = save.gold,
        onClose = onClose
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Bright festive Santa header + Kado balance (high contrast on cream parchment!)
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = DeepForestBg,
                border = BorderStroke(1.3.dp, CrimsonAlert.copy(alpha = 0.55f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.horizontalGradient(
                                listOf(Color(0xFFFFF2E2), Color(0xFFEAF7EE))
                            )
                        )
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.spr_npc_santa),
                        contentDescription = "Sinterklas",
                        modifier = Modifier.size(56.dp),
                        contentScale = ContentScale.Fit
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Ho ho ho! Selamat Natal, ${save.displayName}!",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.ExtraBold,
                            color = CrimsonAlert
                        )
                        Text(
                            text = "Buru Goblin Pencuri Kado di semua map (1 Kado/kill). Tukar 500 Kado sebelum 3 Jan 2027!",
                            style = MaterialTheme.typography.bodySmall,
                            color = ParchmentText
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = SovereignGoldSoft,
                        border = BorderStroke(1.dp, SovereignGold)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.ico_christmas_gift),
                                contentDescription = "Kado Natal",
                                modifier = Modifier.size(26.dp),
                                contentScale = ContentScale.Fit
                            )
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = "Kado Kamu",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MutedSageText
                                )
                                Text(
                                    text = "$giftCount",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = SovereignGoldDark
                                )
                            }
                        }
                    }
                }
            }

            // 2-Column Bright Grid of Christmas Rewards
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f, fill = false),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(vertical = 2.dp)
            ) {
                items(ChristmasEvent.exchangeOffers, key = { it.rewardItemId }) { offer ->
                    val ownedCount = save.countOf(offer.rewardItemId)
                    val canAfford = giftCount >= offer.costGifts
                    val progress = (giftCount.toFloat() / offer.costGifts.toFloat()).coerceIn(0f, 1f)
                    val iconRes = itemIconRes(offer.rewardItemId) ?: R.drawable.ico_christmas_gift

                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = DeepForestBg,
                        border = BorderStroke(
                            width = if (canAfford) 1.8.dp else 1.2.dp,
                            color = if (canAfford) MeadowEmerald else ForestBorder
                        ),
                        shadowElevation = 2.dp
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            // Bright Icon Tile
                            Box(
                                modifier = Modifier
                                    .size(74.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(ForestCardSurface)
                                    .padding(4.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Image(
                                    painter = painterResource(id = iconRes),
                                    contentDescription = offer.title,
                                    modifier = Modifier.size(60.dp),
                                    contentScale = ContentScale.Fit
                                )
                                Surface(
                                    shape = RoundedCornerShape(5.dp),
                                    color = Color(0xFF7042C4),
                                    modifier = Modifier.align(Alignment.TopStart)
                                ) {
                                    Text(
                                        text = "EPIK",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                                    )
                                }
                                if (ownedCount > 0) {
                                    Surface(
                                        shape = RoundedCornerShape(6.dp),
                                        color = MeadowEmerald,
                                        modifier = Modifier.align(Alignment.BottomEnd)
                                    ) {
                                        Text(
                                            text = "×$ownedCount",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                                        )
                                    }
                                }
                            }

                            Text(
                                text = offer.title,
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.ExtraBold,
                                color = ParchmentText,
                                textAlign = TextAlign.Center,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )

                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = MeadowEmeraldSoft
                            ) {
                                Text(
                                    text = offer.classTag,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = LakeTurquoise,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                )
                            }

                            Text(
                                text = offer.subtitle,
                                style = MaterialTheme.typography.labelSmall,
                                color = MutedSageText,
                                textAlign = TextAlign.Center,
                                maxLines = 3,
                                overflow = TextOverflow.Ellipsis
                            )

                            LinearProgressIndicator(
                                progress = { progress },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(7.dp)
                                    .clip(RoundedCornerShape(4.dp)),
                                color = if (canAfford) MeadowEmerald else SovereignGold,
                                trackColor = SovereignGoldSoft
                            )

                            Text(
                                text = "${giftCount.coerceAtMost(offer.costGifts)} / ${offer.costGifts} Kado",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (canAfford) MeadowEmerald else SovereignGoldDark
                            )

                            Button(
                                onClick = { onExchange(offer.rewardItemId) },
                                enabled = canAfford,
                                modifier = Modifier.fillMaxWidth(),
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = CrimsonAlert,
                                    contentColor = Color.White,
                                    disabledContainerColor = SovereignGoldSoft,
                                    disabledContentColor = MutedSageText
                                ),
                                shape = RoundedCornerShape(10.dp)
                            ) {
                                Image(
                                    painter = painterResource(id = R.drawable.ico_christmas_gift),
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(5.dp))
                                Text(
                                    text = "Tukar ${offer.costGifts}",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }

            // Bright readable event footer note
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = ForestCardSurface,
                border = BorderStroke(1.dp, ForestBorder)
            ) {
                Text(
                    text = "Mulai 3 Januari 2027: dekorasi Natal, Goblin, Sinterklas & sisa Kado hilang dari map. Hadiah senjata yang berhasil ditukar tetap PERMANEN!",
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                    style = MaterialTheme.typography.labelSmall,
                    color = ParchmentText,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}
