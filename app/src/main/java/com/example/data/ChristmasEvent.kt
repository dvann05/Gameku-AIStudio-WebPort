package com.example.data

import java.util.Calendar

data class ChristmasPropCoord(
    val id: String,
    val x: Float,
    val y: Float,
    val scale: Float = 1f
)

data class ChristmasGoblinSpawn(
    val id: String,
    val x: Float,
    val y: Float
)

data class ChristmasExchangeOffer(
    val rewardItemId: String,
    val title: String,
    val subtitle: String,
    val classTag: String,
    val costGifts: Int = ChristmasEvent.EXCHANGE_COST
)

/**
 * Seasonal Event Natal Lembah Agung.
 * Active from now until 2 Januari 2027 (23:59:59 local time).
 * Starting 3 Januari 2027 (00:00:00), all Christmas decorations (trees, snowmen),
 * Santa NPC, Gift Goblins, and unspent Kado Natal drop items disappear from the map & world,
 * while earned permanent rewards (staff_christmas & sword_christmas) are preserved forever.
 */
object ChristmasEvent {
    const val GIFT_ITEM_ID = "christmas_gift"
    const val REWARD_STAFF_ID = "staff_christmas"
    const val REWARD_SWORD_ID = "sword_christmas"
    const val EXCHANGE_COST = 500

    const val SANTA_NPC_ID = "santa_claus"
    // Alun-Alun Desa — spacious cobblestone plaza east of Village Well, clear of all stalls
    const val SANTA_X = 4480f
    const val SANTA_Y = 3310f

    val santaNpc: NpcDef = NpcDef(
        id = SANTA_NPC_ID,
        name = "Sinterklas",
        role = "Event Natal (s/d 2 Jan 2027)",
        worldX = SANTA_X,
        worldY = SANTA_Y,
        cloakHex = 0xFFD9383A,
        greeting = "Ho ho ho! Para Goblin Pencuri Kado berkeliaran di seluruh map! Kumpulkan 500 Kado Natal untuk ditukar senjata eksklusif permanen!",
        favoriteItemId = GIFT_ITEM_ID,
        tip = "Hadiah Tongkat & Pedang Natal bersifat permanen dan tidak akan hilang saat event berakhir pada 3 Januari 2027!"
    )

    val exchangeOffers: List<ChristmasExchangeOffer> = listOf(
        ChristmasExchangeOffer(
            rewardItemId = REWARD_STAFF_ID,
            title = "Tongkat Bintang Natal",
            subtitle = "Senjata Epik Terbatas • +120 MATK • Es Natal (+20% DMG, +12% Crit, +15% Bos) • Permanen!",
            classTag = "Khusus Mage"
        ),
        ChristmasExchangeOffer(
            rewardItemId = REWARD_SWORD_ID,
            title = "Pedang Kristal Natal",
            subtitle = "Senjata Epik Terbatas • +120 ATK • Es Natal (+20% DMG, +12% Crit, +15% Bos) • Permanen!",
            classTag = "Ksatria & Pedang Wanita"
        )
    )

    /**
     * Event is active until 2 Januari 2027 23:59:59 local time.
     * On/after 3 Januari 2027 00:00:00, returns false.
     */
    fun isActive(nowMs: Long = System.currentTimeMillis()): Boolean {
        val cal = Calendar.getInstance().apply { timeInMillis = nowMs }
        val year = cal.get(Calendar.YEAR)
        val month = cal.get(Calendar.MONTH) // Calendar.JANUARY == 0
        val day = cal.get(Calendar.DAY_OF_MONTH)
        return when {
            year < 2027 -> true
            year > 2027 -> false
            else -> month == Calendar.JANUARY && day <= 2
        }
    }

    /**
     * Giant twinkling Christmas trees (cannot be chopped, solid collision) placed across ALL regions/maps.
     */
    val christmasTrees: List<ChristmasPropCoord> = listOf(
        // 1. Alun-Alun Desa (Giant Hero Tree right beside Santa!)
        ChristmasPropCoord("xtree_plaza_main", 4595f, 3265f, 1.18f),
        ChristmasPropCoord("xtree_plaza_west", 4045f, 3255f, 1.05f),
        // 2. Hutan Rimba & Tambang Kristal Starter
        ChristmasPropCoord("xtree_starter_nw", 3560f, 2760f, 1.0f),
        ChristmasPropCoord("xtree_starter_ne", 4890f, 2860f, 1.0f),
        // 3. Rimba Goblin (East Woods)
        ChristmasPropCoord("xtree_rimba_1", 5960f, 3120f, 1.05f),
        ChristmasPropCoord("xtree_rimba_2", 7180f, 3680f, 1.0f),
        // 4. Padang Bunga Selatan
        ChristmasPropCoord("xtree_padang_1", 4360f, 4420f, 1.05f),
        ChristmasPropCoord("xtree_padang_2", 3680f, 4960f, 1.0f),
        // 5. Hutan Kabut Kuno
        ChristmasPropCoord("xtree_kabut_1", 6380f, 5460f, 1.05f),
        ChristmasPropCoord("xtree_kabut_2", 7320f, 6140f, 1.0f),
        // 6. Dataran Kristal
        ChristmasPropCoord("xtree_kristal_1", 9040f, 3160f, 1.05f),
        ChristmasPropCoord("xtree_kristal_2", 10220f, 3820f, 1.0f),
        // 7. Puncak Salju Abadi
        ChristmasPropCoord("xtree_salju_1", 11880f, 3180f, 1.12f),
        ChristmasPropCoord("xtree_salju_2", 13040f, 4120f, 1.08f),
        // 8. Sabana Oasis Surya
        ChristmasPropCoord("xtree_sabana_1", 9080f, 5580f, 1.05f),
        ChristmasPropCoord("xtree_sabana_2", 10360f, 6240f, 1.0f),
        // 9. Ngarai Obsidian
        ChristmasPropCoord("xtree_obsidian_1", 11920f, 5680f, 1.05f),
        ChristmasPropCoord("xtree_obsidian_2", 13160f, 5480f, 1.0f),
        // 10. Reruntuhan Golem
        ChristmasPropCoord("xtree_golem_1", 4480f, 6240f, 1.05f),
        ChristmasPropCoord("xtree_golem_2", 5640f, 6880f, 1.0f),
        // 11. Pantai Zamrud
        ChristmasPropCoord("xtree_pantai_1", 4640f, 8320f, 1.05f),
        ChristmasPropCoord("xtree_pantai_2", 6180f, 8260f, 1.0f),
        // 12. Rawa Aether
        ChristmasPropCoord("xtree_rawa_1", 8460f, 7920f, 1.05f),
        ChristmasPropCoord("xtree_rawa_2", 9740f, 8460f, 1.0f),
        // 13. Kawah Naga
        ChristmasPropCoord("xtree_kawah_1", 11380f, 7960f, 1.05f),
        ChristmasPropCoord("xtree_kawah_2", 13120f, 7820f, 1.0f),
        // 14. Taman Sakura Barat
        ChristmasPropCoord("xtree_sakura_1", 2480f, 3240f, 1.08f),
        ChristmasPropCoord("xtree_sakura_2", 2680f, 4120f, 1.0f),
        // 15. Hutan Purba Barat
        ChristmasPropCoord("xtree_purba_1", 920f, 3320f, 1.05f),
        ChristmasPropCoord("xtree_purba_2", 1160f, 4680f, 1.0f),
        // 16. Reruntuhan Barat & Teluk Senja
        ChristmasPropCoord("xtree_wruin_1", 1480f, 6420f, 1.05f),
        ChristmasPropCoord("xtree_senja_1", 1720f, 8360f, 1.05f),
        // 17. Hutan Pinus Utara
        ChristmasPropCoord("xtree_npine_1", 1220f, 1140f, 1.08f),
        ChristmasPropCoord("xtree_npine_2", 2620f, 1340f, 1.05f),
        // 18. Bukit Kincir Utara & Tambang Emas Purba
        ChristmasPropCoord("xtree_kincir_1", 4320f, 1860f, 1.08f),
        ChristmasPropCoord("xtree_tambang_1", 4460f, 760f, 1.0f),
        // 19. Hutan Salju Utara & Gletser Utara Agung
        ChristmasPropCoord("xtree_nsnow_1", 6880f, 1280f, 1.12f),
        ChristmasPropCoord("xtree_glacier_1", 10460f, 1180f, 1.12f),
        ChristmasPropCoord("xtree_glacier_2", 12680f, 1380f, 1.08f)
    )

    /**
     * Decorative Snowmen (decoration only, solid collision) placed across ALL regions/maps.
     */
    val snowmen: List<ChristmasPropCoord> = listOf(
        // 1. Alun-Alun Desa
        ChristmasPropCoord("xsnow_plaza_1", 4385f, 3365f),
        ChristmasPropCoord("xsnow_plaza_2", 4645f, 3360f),
        ChristmasPropCoord("xsnow_plaza_3", 4085f, 3045f),
        // 2. Hutan Rimba & Tambang Kristal Starter
        ChristmasPropCoord("xsnow_starter_1", 3655f, 2820f),
        ChristmasPropCoord("xsnow_starter_2", 4820f, 2915f),
        // 3. Rimba Goblin
        ChristmasPropCoord("xsnow_rimba_1", 6055f, 3175f),
        ChristmasPropCoord("xsnow_rimba_2", 7265f, 3730f),
        // 4. Padang Bunga Selatan
        ChristmasPropCoord("xsnow_padang_1", 4455f, 4475f),
        ChristmasPropCoord("xsnow_padang_2", 3770f, 5015f),
        // 5. Hutan Kabut Kuno
        ChristmasPropCoord("xsnow_kabut_1", 6475f, 5510f),
        ChristmasPropCoord("xsnow_kabut_2", 7415f, 6190f),
        // 6. Dataran Kristal
        ChristmasPropCoord("xsnow_kristal_1", 9135f, 3215f),
        ChristmasPropCoord("xsnow_kristal_2", 10315f, 3875f),
        // 7. Puncak Salju Abadi
        ChristmasPropCoord("xsnow_salju_1", 11975f, 3235f),
        ChristmasPropCoord("xsnow_salju_2", 13135f, 4175f),
        // 8. Sabana Oasis Surya
        ChristmasPropCoord("xsnow_sabana_1", 9175f, 5635f),
        ChristmasPropCoord("xsnow_sabana_2", 10455f, 6295f),
        // 9. Ngarai Obsidian
        ChristmasPropCoord("xsnow_obsidian_1", 12015f, 5735f),
        ChristmasPropCoord("xsnow_obsidian_2", 13255f, 5535f),
        // 10. Reruntuhan Golem
        ChristmasPropCoord("xsnow_golem_1", 4575f, 6295f),
        ChristmasPropCoord("xsnow_golem_2", 5735f, 6935f),
        // 11. Pantai Zamrud
        ChristmasPropCoord("xsnow_pantai_1", 4735f, 8375f),
        ChristmasPropCoord("xsnow_pantai_2", 6275f, 8315f),
        // 12. Rawa Aether
        ChristmasPropCoord("xsnow_rawa_1", 8555f, 7975f),
        ChristmasPropCoord("xsnow_rawa_2", 9835f, 8515f),
        // 13. Kawah Naga
        ChristmasPropCoord("xsnow_kawah_1", 11475f, 8015f),
        ChristmasPropCoord("xsnow_kawah_2", 13215f, 7875f),
        // 14. Taman Sakura Barat
        ChristmasPropCoord("xsnow_sakura_1", 2575f, 3295f),
        ChristmasPropCoord("xsnow_sakura_2", 2775f, 4175f),
        // 15. Hutan Purba Barat
        ChristmasPropCoord("xsnow_purba_1", 1015f, 3375f),
        ChristmasPropCoord("xsnow_purba_2", 1255f, 4735f),
        // 16. Reruntuhan Barat & Teluk Senja
        ChristmasPropCoord("xsnow_wruin_1", 1575f, 6475f),
        ChristmasPropCoord("xsnow_senja_1", 1815f, 8415f),
        // 17. Hutan Pinus Utara
        ChristmasPropCoord("xsnow_npine_1", 1315f, 1195f),
        ChristmasPropCoord("xsnow_npine_2", 2715f, 1395f),
        // 18. Bukit Kincir Utara & Tambang Emas Purba
        ChristmasPropCoord("xsnow_kincir_1", 4415f, 1915f),
        ChristmasPropCoord("xsnow_tambang_1", 4555f, 815f),
        // 19. Hutan Salju Utara & Gletser Utara Agung
        ChristmasPropCoord("xsnow_nsnow_1", 6975f, 1335f),
        ChristmasPropCoord("xsnow_glacier_1", 10555f, 1235f),
        ChristmasPropCoord("xsnow_glacier_2", 12775f, 1435f)
    )

    /**
     * Estate (Wilayahku) decorative Christmas tree & snowman placed in the safe courtyard
     * beside the player's house (clear of farm/pen placement zones, solid collision).
     */
    val estateChristmasTree = ChristmasPropCoord("xtree_estate", 940f, 415f, 1.08f)
    val estateSnowman = ChristmasPropCoord("xsnow_estate", 1265f, 415f, 1.0f)

    /**
     * 44 Gift-Thief Goblins ("Goblin Pencuri Kado") spread abundantly across ALL maps & regions!
     */
    val goblinSpawns: List<ChristmasGoblinSpawn> = listOf(
        // Alun-Alun outskirts & Starter Valley (3)
        ChristmasGoblinSpawn("xmas_gob_plaza_1", 3740f, 3420f),
        ChristmasGoblinSpawn("xmas_gob_plaza_2", 4940f, 3020f),
        ChristmasGoblinSpawn("xmas_gob_plaza_3", 4180f, 3760f),
        // Rimba Goblin (4)
        ChristmasGoblinSpawn("xmas_gob_rimba_1", 5760f, 2940f),
        ChristmasGoblinSpawn("xmas_gob_rimba_2", 6480f, 3380f),
        ChristmasGoblinSpawn("xmas_gob_rimba_3", 7120f, 2980f),
        ChristmasGoblinSpawn("xmas_gob_rimba_4", 7560f, 4040f),
        // Padang Bunga Selatan (3)
        ChristmasGoblinSpawn("xmas_gob_padang_1", 3860f, 4340f),
        ChristmasGoblinSpawn("xmas_gob_padang_2", 4720f, 4680f),
        ChristmasGoblinSpawn("xmas_gob_padang_3", 4120f, 5180f),
        // Hutan Kabut Kuno (3)
        ChristmasGoblinSpawn("xmas_gob_kabut_1", 6020f, 5140f),
        ChristmasGoblinSpawn("xmas_gob_kabut_2", 6880f, 5780f),
        ChristmasGoblinSpawn("xmas_gob_kabut_3", 7480f, 6460f),
        // Dataran Kristal (3)
        ChristmasGoblinSpawn("xmas_gob_kristal_1", 8780f, 2960f),
        ChristmasGoblinSpawn("xmas_gob_kristal_2", 9160f, 3860f),
        ChristmasGoblinSpawn("xmas_gob_kristal_3", 10460f, 4320f),
        // Puncak Salju Abadi (3)
        ChristmasGoblinSpawn("xmas_gob_salju_1", 11640f, 2980f),
        ChristmasGoblinSpawn("xmas_gob_salju_2", 12320f, 4240f),
        ChristmasGoblinSpawn("xmas_gob_salju_3", 13260f, 3520f),
        // Sabana Oasis Surya (3)
        ChristmasGoblinSpawn("xmas_gob_sabana_1", 8840f, 5260f),
        ChristmasGoblinSpawn("xmas_gob_sabana_2", 9680f, 5240f),
        ChristmasGoblinSpawn("xmas_gob_sabana_3", 10540f, 6540f),
        // Ngarai Obsidian (2)
        ChristmasGoblinSpawn("xmas_gob_obs_1", 11680f, 5360f),
        ChristmasGoblinSpawn("xmas_gob_obs_2", 12640f, 6720f),
        // Reruntuhan Golem (3)
        ChristmasGoblinSpawn("xmas_gob_golem_1", 4080f, 6080f),
        ChristmasGoblinSpawn("xmas_gob_golem_2", 5140f, 6520f),
        ChristmasGoblinSpawn("xmas_gob_golem_3", 6020f, 7180f),
        // Pantai Zamrud (2)
        ChristmasGoblinSpawn("xmas_gob_pantai_1", 4220f, 8180f),
        ChristmasGoblinSpawn("xmas_gob_pantai_2", 5740f, 8460f),
        // Rawa Aether (2)
        ChristmasGoblinSpawn("xmas_gob_rawa_1", 8120f, 7680f),
        ChristmasGoblinSpawn("xmas_gob_rawa_2", 9420f, 8220f),
        // Kawah Naga (2)
        ChristmasGoblinSpawn("xmas_gob_kawah_1", 11180f, 7640f),
        ChristmasGoblinSpawn("xmas_gob_kawah_2", 12940f, 8580f),
        // Taman Sakura Barat (2)
        ChristmasGoblinSpawn("xmas_gob_sakura_1", 2240f, 2980f),
        ChristmasGoblinSpawn("xmas_gob_sakura_2", 2820f, 3860f),
        // Hutan Purba Barat (2)
        ChristmasGoblinSpawn("xmas_gob_purba_1", 720f, 3140f),
        ChristmasGoblinSpawn("xmas_gob_purba_2", 1240f, 4420f),
        // Reruntuhan Barat & Teluk Senja (2)
        ChristmasGoblinSpawn("xmas_gob_wruin_1", 1280f, 6160f),
        ChristmasGoblinSpawn("xmas_gob_senja_1", 2260f, 8240f),
        // Hutan Pinus Utara (2)
        ChristmasGoblinSpawn("xmas_gob_npine_1", 980f, 1340f),
        ChristmasGoblinSpawn("xmas_gob_npine_2", 2420f, 1140f),
        // Bukit Kincir Utara & Tambang Emas Purba (2)
        ChristmasGoblinSpawn("xmas_gob_kincir_1", 4040f, 1980f),
        ChristmasGoblinSpawn("xmas_gob_tambang_1", 4780f, 680f),
        // Hutan Salju Utara & Gletser Utara Agung (3)
        ChristmasGoblinSpawn("xmas_gob_nsnow_1", 6540f, 1160f),
        ChristmasGoblinSpawn("xmas_gob_glacier_1", 10120f, 1020f),
        ChristmasGoblinSpawn("xmas_gob_glacier_2", 12880f, 1520f)
    )
}
