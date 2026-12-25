package com.example.ui.game

import android.content.res.Resources
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.ImageShader
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import com.example.R
import com.example.data.MonsterSpecies
import com.example.ui.panels.itemIconRes
import kotlin.math.roundToInt

data class DirectionalSpriteSheet(
    val down: List<ImageBitmap>,
    val up: List<ImageBitmap>,
    val left: List<ImageBitmap>,
    val right: List<ImageBitmap>
)

class GameSpriteAtlas(private val resources: Resources) {
    private fun load(id: Int): ImageBitmap =
        BitmapFactory.decodeResource(resources, id).asImageBitmap()

    private val iconCache = HashMap<String, ImageBitmap?>(32)

    fun getItemBitmap(itemId: String?): ImageBitmap? {
        if (itemId == null) return null
        if (iconCache.containsKey(itemId)) return iconCache[itemId]
        val resId = itemIconRes(itemId)
        val bmp = resId?.let { load(it) }
        iconCache[itemId] = bmp
        return bmp
    }

    private fun loadTerrainTile(id: Int, targetSize: Int): ImageBitmap {
        val opts = BitmapFactory.Options().apply { inScaled = false }
        val raw = BitmapFactory.decodeResource(resources, id, opts)
        val scaled = if (raw.width != targetSize || raw.height != targetSize) {
            android.graphics.Bitmap.createScaledBitmap(raw, targetSize, targetSize, true)
        } else {
            raw
        }
        return scaled.asImageBitmap()
    }

    // Seamless Terrain Textures
    val texGrass: ImageBitmap = load(R.drawable.tex_grass_meadow)
    val texCobble: ImageBitmap = load(R.drawable.tex_cobblestone_path)
    val texWater: ImageBitmap = load(R.drawable.tex_water_lake)
    val texVolcanic: ImageBitmap = load(R.drawable.tex_volcanic_ruin)

    private val tileRes: Int = texGrass.width.coerceIn(256, 512)
    val texForestMoss: ImageBitmap = loadTerrainTile(R.drawable.tex_forest_moss_1797636982722, tileRes)
    val texSnowTundra: ImageBitmap = loadTerrainTile(R.drawable.tex_snow_tundra_1797636982115, tileRes)
    val texSavannaSand: ImageBitmap = loadTerrainTile(R.drawable.tex_savanna_sand_1797636983057, tileRes)
    val texAncientRuins: ImageBitmap = loadTerrainTile(R.drawable.tex_ancient_ruins_1797636983700, tileRes)
    val texCrystalSlate: ImageBitmap = loadTerrainTile(R.drawable.tex_crystal_slate_1797636984801, tileRes)

    val grassBrush: ShaderBrush = ShaderBrush(ImageShader(texGrass, TileMode.Repeated, TileMode.Repeated))
    val cobbleBrush: ShaderBrush = ShaderBrush(ImageShader(texCobble, TileMode.Repeated, TileMode.Repeated))
    val waterBrush: ShaderBrush = ShaderBrush(ImageShader(texWater, TileMode.Repeated, TileMode.Repeated))
    val volcanicBrush: ShaderBrush = ShaderBrush(ImageShader(texVolcanic, TileMode.Repeated, TileMode.Repeated))
    val forestMossBrush: ShaderBrush = ShaderBrush(ImageShader(texForestMoss, TileMode.Repeated, TileMode.Repeated))
    val snowTundraBrush: ShaderBrush = ShaderBrush(ImageShader(texSnowTundra, TileMode.Repeated, TileMode.Repeated))
    val savannaSandBrush: ShaderBrush = ShaderBrush(ImageShader(texSavannaSand, TileMode.Repeated, TileMode.Repeated))
    val ancientRuinsBrush: ShaderBrush = ShaderBrush(ImageShader(texAncientRuins, TileMode.Repeated, TileMode.Repeated))
    val crystalSlateBrush: ShaderBrush = ShaderBrush(ImageShader(texCrystalSlate, TileMode.Repeated, TileMode.Repeated))

    // Nature & Resource Nodes
    val treePine: ImageBitmap = load(R.drawable.spr_tree_pine)
    val treeOak: ImageBitmap = load(R.drawable.spr_tree_oak)
    val treeBanyan: ImageBitmap = load(R.drawable.spr_tree_banyan)
    val rockStone: ImageBitmap = load(R.drawable.spr_rock_stone)
    val rockOre: ImageBitmap = load(R.drawable.spr_rock_ore)
    val rockGold: ImageBitmap = load(R.drawable.spr_rock_gold)
    val rockCrystal: ImageBitmap = load(R.drawable.spr_rock_crystal)
    val rockCrystalCyan: ImageBitmap = load(R.drawable.spr_rock_crystal_cyan)

    private val houseCache = HashMap<Int, ImageBitmap>(12)
    private val tierCharCache = HashMap<Int, TierCharacterFrames>(5)
    private val tierActionCache = HashMap<Pair<Int, TierActionKind>, DirectionalSpriteSheet>(25)

    fun getTierActionSheet(tier: Int, action: TierActionKind): DirectionalSpriteSheet {
        val t = tier.coerceIn(1, 5)
        val key = t to action
        tierActionCache[key]?.let { return it }
        val resId = when (action) {
            TierActionKind.FISH -> when (t) {
                1 -> R.drawable.spr_char_t1_fish
                2 -> R.drawable.spr_char_t2_fish
                3 -> R.drawable.spr_char_t3_fish
                4 -> R.drawable.spr_char_t4_fish
                else -> R.drawable.spr_char_t5_fish
            }
            TierActionKind.HOE -> when (t) {
                1 -> R.drawable.spr_char_t1_hoe
                2 -> R.drawable.spr_char_t2_hoe
                3 -> R.drawable.spr_char_t3_hoe
                4 -> R.drawable.spr_char_t4_hoe
                else -> R.drawable.spr_char_t5_hoe
            }
            TierActionKind.CHOP -> when (t) {
                1 -> R.drawable.spr_char_t1_chop
                2 -> R.drawable.spr_char_t2_chop
                3 -> R.drawable.spr_char_t3_chop
                4 -> R.drawable.spr_char_t4_chop
                else -> R.drawable.spr_char_t5_chop
            }
            TierActionKind.WATER -> when (t) {
                1 -> R.drawable.spr_char_t1_water
                2 -> R.drawable.spr_char_t2_water
                3 -> R.drawable.spr_char_t3_water
                4 -> R.drawable.spr_char_t4_water
                else -> R.drawable.spr_char_t5_water
            }
            TierActionKind.MINE -> when (t) {
                1 -> R.drawable.spr_char_t1_mine
                2 -> R.drawable.spr_char_t2_mine
                3 -> R.drawable.spr_char_t3_mine
                4 -> R.drawable.spr_char_t4_mine
                else -> R.drawable.spr_char_t5_mine
            }
        }
        val sheet = loadSpriteSheet4x4(resId)
        tierActionCache[key] = sheet
        return sheet
    }

    fun getTierCharacterFrames(tier: Int): TierCharacterFrames {
        val t = tier.coerceIn(1, 5)
        tierCharCache[t]?.let { return it }
        val (runRes, fightRes) = when (t) {
            1 -> R.drawable.spr_char_t1_run to R.drawable.spr_char_t1_fight
            2 -> R.drawable.spr_char_t2_run to R.drawable.spr_char_t2_fight
            3 -> R.drawable.spr_char_t3_run to R.drawable.spr_char_t3_fight
            4 -> R.drawable.spr_char_t4_run to R.drawable.spr_char_t4_fight
            else -> R.drawable.spr_char_t5_run to R.drawable.spr_char_t5_fight
        }
        val decodeOpts = BitmapFactory.Options().apply { inScaled = false }
        val runBmp = BitmapFactory.decodeResource(resources, runRes, decodeOpts)
        val fightBmp = BitmapFactory.decodeResource(resources, fightRes, decodeOpts)
        fun sliceRow(sheet: android.graphics.Bitmap, row: Int): List<ImageBitmap> {
            val cw = sheet.width / 4
            val ch = sheet.height / 4
            return List(4) { col ->
                android.graphics.Bitmap.createBitmap(sheet, col * cw, row * ch, cw, ch).asImageBitmap()
            }
        }
        val frames = TierCharacterFrames(
            down = sliceRow(runBmp, 0),
            up = sliceRow(runBmp, 1),
            left = sliceRow(runBmp, 2),
            right = sliceRow(runBmp, 3),
            attackDown = sliceRow(fightBmp, 0),
            attackRight = sliceRow(fightBmp, 1),
            attackLeft = sliceRow(fightBmp, 2),
            spin = sliceRow(fightBmp, 3)[0],
            hurt = sliceRow(fightBmp, 3)[2],
            victory = sliceRow(fightBmp, 3)[3]
        )
        tierCharCache[t] = frames
        return frames
    }

    fun getHouseBitmap(level: Int): ImageBitmap {
        val lv = level.coerceIn(1, 12)
        houseCache[lv]?.let { return it }
        val resId = when (lv) {
            1 -> R.drawable.spr_house_lv1
            2 -> R.drawable.spr_house_lv2
            3 -> R.drawable.spr_house_lv3
            4 -> R.drawable.spr_house_lv4
            5 -> R.drawable.spr_house_lv5
            6 -> R.drawable.spr_house_lv6
            7 -> R.drawable.spr_house_lv7
            8 -> R.drawable.spr_house_lv8
            9 -> R.drawable.spr_house_lv9
            10 -> R.drawable.spr_house_lv10
            11 -> R.drawable.spr_house_lv11
            else -> R.drawable.spr_house_lv12
        }
        val bmp = load(resId)
        houseCache[lv] = bmp
        return bmp
    }

    // Player Houses (Legacy fallback)
    val houseTent: ImageBitmap = load(R.drawable.spr_house_tent)
    val houseCottage: ImageBitmap = load(R.drawable.spr_house_cottage)
    val houseVilla: ImageBitmap = load(R.drawable.spr_house_villa)
    val housePalace: ImageBitmap = load(R.drawable.spr_house_palace)

    // Estate & Village Structures (Animated 8-frame spritesheets!)
    val windmillFrames: List<ImageBitmap> = listOf(
        load(R.drawable.spr_bldg_windmill_f0),
        load(R.drawable.spr_bldg_windmill_f1),
        load(R.drawable.spr_bldg_windmill_f2),
        load(R.drawable.spr_bldg_windmill_f3),
        load(R.drawable.spr_bldg_windmill_f4),
        load(R.drawable.spr_bldg_windmill_f5),
        load(R.drawable.spr_bldg_windmill_f6),
        load(R.drawable.spr_bldg_windmill_f7)
    )
    val forgeFrames: List<ImageBitmap> = listOf(
        load(R.drawable.spr_bldg_forge_f0),
        load(R.drawable.spr_bldg_forge_f1),
        load(R.drawable.spr_bldg_forge_f2),
        load(R.drawable.spr_bldg_forge_f3),
        load(R.drawable.spr_bldg_forge_f4),
        load(R.drawable.spr_bldg_forge_f5),
        load(R.drawable.spr_bldg_forge_f6),
        load(R.drawable.spr_bldg_forge_f7)
    )
    val watchtowerFrames: List<ImageBitmap> = listOf(
        load(R.drawable.spr_bldg_watchtower_f0),
        load(R.drawable.spr_bldg_watchtower_f1),
        load(R.drawable.spr_bldg_watchtower_f2),
        load(R.drawable.spr_bldg_watchtower_f3),
        load(R.drawable.spr_bldg_watchtower_f4),
        load(R.drawable.spr_bldg_watchtower_f5),
        load(R.drawable.spr_bldg_watchtower_f6),
        load(R.drawable.spr_bldg_watchtower_f7)
    )
    val birdIdleFrames: List<ImageBitmap> = listOf(
        load(R.drawable.spr_bird_idle_0),
        load(R.drawable.spr_bird_idle_1),
        load(R.drawable.spr_bird_idle_2),
        load(R.drawable.spr_bird_idle_3)
    )
    val birdHopFrames: List<ImageBitmap> = listOf(
        load(R.drawable.spr_bird_hop_0),
        load(R.drawable.spr_bird_hop_1),
        load(R.drawable.spr_bird_hop_2),
        load(R.drawable.spr_bird_hop_3)
    )
    val birdFlyFrames: List<ImageBitmap> = listOf(
        load(R.drawable.spr_bird_fly_0),
        load(R.drawable.spr_bird_fly_1),
        load(R.drawable.spr_bird_fly_2),
        load(R.drawable.spr_bird_fly_3)
    )
    val newBiomeTrees: List<ImageBitmap> = listOf(
        load(R.drawable.spr_tree_new_0),
        load(R.drawable.spr_tree_new_1),
        load(R.drawable.spr_tree_new_2),
        load(R.drawable.spr_tree_new_3),
        load(R.drawable.spr_tree_new_4),
        load(R.drawable.spr_tree_new_5),
        load(R.drawable.spr_tree_new_6),
        load(R.drawable.spr_tree_new_7),
        load(R.drawable.spr_tree_new_8),
        load(R.drawable.spr_tree_new_9),
        load(R.drawable.spr_tree_new_10),
        load(R.drawable.spr_tree_new_11)
    )
    val structWindmill: ImageBitmap = windmillFrames[0]
    val structForge: ImageBitmap = forgeFrames[0]
    val structWatchtower: ImageBitmap = watchtowerFrames[0]
    val structMonument: ImageBitmap = load(R.drawable.spr_struct_monument)
    val structWoodWorkshop: ImageBitmap = load(R.drawable.ico_wood_workshop)
    val structStoneWorkshop: ImageBitmap = load(R.drawable.ico_stone_workshop)
    val woodWorkshopFrames: List<ImageBitmap> by lazy {
        loadGridFrames(R.drawable.spr_bldg_wood_workshop, cols = 4, rows = 3)
    }
    val stoneWorkshopFrames: List<ImageBitmap> by lazy {
        loadGridFrames(R.drawable.spr_bldg_stone_workshop, cols = 4, rows = 3)
    }
    // Event Natal Assets (loaded lazily so zero RAM cost after event ends!)
    val npcSanta: ImageBitmap by lazy { load(R.drawable.spr_npc_santa) }
    val propSnowman: ImageBitmap by lazy { load(R.drawable.spr_prop_snowman) }
    val christmasTreeFrames: List<ImageBitmap> by lazy {
        loadGridFrames(R.drawable.spr_tree_christmas_sheet, cols = 4, rows = 2)
    }
    val structMarket: ImageBitmap = load(R.drawable.spr_struct_market)
    val stallWeapon: ImageBitmap = load(R.drawable.spr_stall_weapon)
    val stallMagic: ImageBitmap = load(R.drawable.spr_stall_magic)
    val stallProduce: ImageBitmap = load(R.drawable.spr_stall_produce)
    val propWagon: ImageBitmap = load(R.drawable.spr_prop_wagon)
    val propNoticeBoard: ImageBitmap = load(R.drawable.spr_prop_notice_board)
    val propProduceCrates: ImageBitmap = load(R.drawable.spr_prop_produce_crates)
    val candiAltar: ImageBitmap = load(R.drawable.spr_candi_altar)

    // Lake, Quarry & Village Atmospheric Props
    val lakeDock: ImageBitmap = load(R.drawable.spr_lake_dock)
    val lakeBoat: ImageBitmap = load(R.drawable.spr_lake_boat)
    val lakeLily: ImageBitmap = load(R.drawable.spr_lake_lily)
    val mineEntrance: ImageBitmap = load(R.drawable.spr_mine_entrance)
    val mineCrate: ImageBitmap = load(R.drawable.spr_mine_crate)
    val propWell: ImageBitmap = load(R.drawable.spr_prop_well)
    val propLantern: ImageBitmap = load(R.drawable.spr_prop_lantern)
    val lampWoodOff: ImageBitmap = load(R.drawable.spr_lamp_wood_off)
    val lampWoodOn: ImageBitmap = load(R.drawable.spr_lamp_wood_on)
    val lampStoneOff: ImageBitmap = load(R.drawable.spr_lamp_stone_off)
    val lampStoneOn: ImageBitmap = load(R.drawable.spr_lamp_stone_on)
    val lampRoyalOff: ImageBitmap = load(R.drawable.spr_lamp_royal_off)
    val lampRoyalOn: ImageBitmap = load(R.drawable.spr_lamp_royal_on)
    val lampCrystalOff: ImageBitmap = load(R.drawable.spr_lamp_crystal_off)
    val lampCrystalOn: ImageBitmap = load(R.drawable.spr_lamp_crystal_on)

    fun lampBitmap(style: Int, lit: Boolean): ImageBitmap = when (style) {
        1 -> if (lit) lampStoneOn else lampStoneOff
        2 -> if (lit) lampRoyalOn else lampRoyalOff
        3 -> if (lit) lampCrystalOn else lampCrystalOff
        else -> if (lit) lampWoodOn else lampWoodOff
    }
    val propSignpost: ImageBitmap = load(R.drawable.spr_prop_signpost)
    val propBerryBush: ImageBitmap = load(R.drawable.spr_prop_berry_bush)
    val propChest: ImageBitmap = load(R.drawable.spr_prop_chest)
    val propChestOpen: ImageBitmap = load(R.drawable.spr_prop_chest_open)
    val propBarrels: ImageBitmap = load(R.drawable.spr_prop_barrels)
    val propTrough: ImageBitmap = load(R.drawable.spr_prop_trough)

    // Livestock & Chicken Coop / Fences
    val animalChicken: ImageBitmap = load(R.drawable.spr_animal_chicken)
    val chickenDownFrames: List<ImageBitmap> = listOf(
        load(R.drawable.spr_chicken_down_0),
        load(R.drawable.spr_chicken_down_1),
        load(R.drawable.spr_chicken_down_2),
        load(R.drawable.spr_chicken_down_3)
    )
    val chickenUpFrames: List<ImageBitmap> = listOf(
        load(R.drawable.spr_chicken_up_0),
        load(R.drawable.spr_chicken_up_1),
        load(R.drawable.spr_chicken_up_2),
        load(R.drawable.spr_chicken_up_3)
    )
    val chickenRightFrames: List<ImageBitmap> = listOf(
        load(R.drawable.spr_chicken_right_0),
        load(R.drawable.spr_chicken_right_1),
        load(R.drawable.spr_chicken_right_2),
        load(R.drawable.spr_chicken_right_3)
    )
    val chickenPeckFrames: List<ImageBitmap> = listOf(
        load(R.drawable.spr_chicken_peck_0),
        load(R.drawable.spr_chicken_peck_1)
    )
    val chickenCoop: ImageBitmap = load(R.drawable.spr_chicken_coop)
    val penSheep: ImageBitmap = load(R.drawable.spr_pen_sheep)
    val penCow: ImageBitmap = load(R.drawable.spr_pen_cow)
    val penPigeon: ImageBitmap = load(R.drawable.spr_pen_pigeon)
    val penRabbit: ImageBitmap = load(R.drawable.spr_pen_rabbit)

    fun penBuildingFor(penType: String): ImageBitmap = when (penType) {
        "sheep" -> penSheep
        "cow" -> penCow
        "pigeon" -> penPigeon
        "rabbit" -> penRabbit
        else -> chickenCoop
    }

    data class AnimalSpriteSheet(
        val down: List<ImageBitmap>,
        val up: List<ImageBitmap>,
        val left: List<ImageBitmap>,
        val right: List<ImageBitmap>,
        val eat: List<ImageBitmap>,
        val fly: List<ImageBitmap> = emptyList()
    )

    private val animalSheetCache = mutableMapOf<String, AnimalSpriteSheet>()

    fun getAnimalSheet(animalType: String): AnimalSpriteSheet? {
        animalSheetCache[animalType]?.let { return it }
        val (resId, rows) = when (animalType) {
            "sheep" -> R.drawable.spr_sheep_white_sheet to 5
            "sheep_black" -> R.drawable.spr_sheep_black_sheet to 5
            "cow" -> R.drawable.spr_cow_sheet to 5
            "rabbit" -> R.drawable.spr_rabbit_sheet to 5
            "pigeon" -> R.drawable.spr_pigeon_sheet to 6
            else -> return null
        }
        val opts = BitmapFactory.Options().apply { inScaled = false }
        val full = BitmapFactory.decodeResource(resources, resId, opts) ?: return null
        val cols = 6
        val cw = full.width / cols
        val ch = full.height / rows
        fun sliceRow(r: Int): List<ImageBitmap> = List(cols) { c ->
            Bitmap.createBitmap(full, c * cw, r * ch, cw, ch).asImageBitmap()
        }
        val sheet = AnimalSpriteSheet(
            down = sliceRow(0),
            up = sliceRow(1),
            left = sliceRow(2),
            right = sliceRow(3),
            eat = sliceRow(4),
            fly = if (rows >= 6) sliceRow(5) else emptyList()
        )
        full.recycle()
        animalSheetCache[animalType] = sheet
        return sheet
    }
    val fencePost: ImageBitmap = load(R.drawable.spr_fence_post)
    val fenceStraight: ImageBitmap = load(R.drawable.spr_fence_straight)
    val fenceH: ImageBitmap = load(R.drawable.spr_fence_h)
    val fenceH2: ImageBitmap = load(R.drawable.spr_fence_h2)
    val fenceGate: ImageBitmap = load(R.drawable.spr_fence_gate)
    val fenceLantern: ImageBitmap = load(R.drawable.spr_fence_lantern)
    val animalSheep: ImageBitmap = load(R.drawable.spr_animal_sheep)
    val animalCow: ImageBitmap = load(R.drawable.spr_animal_cow)
    val animalStag: ImageBitmap = load(R.drawable.spr_animal_stag)

    // Farming Soil, Crops & Barn
    val soilDry: ImageBitmap = load(R.drawable.spr_soil_dry)
    val soilWet: ImageBitmap = load(R.drawable.spr_soil_wet)
    val cropWheat: ImageBitmap = load(R.drawable.spr_crop_wheat)
    val cropCarrot: ImageBitmap = load(R.drawable.spr_crop_carrot)
    val cropPumpkin: ImageBitmap = load(R.drawable.spr_crop_pumpkin)
    val cropTomato: ImageBitmap = load(R.drawable.spr_crop_tomato)
    val farmBarn: ImageBitmap = load(R.drawable.spr_farm_barn)

    // Warrior Hero — Full 4-Directional Walk + Combat + Life Skills
    val hero: ImageBitmap = load(R.drawable.spr_hero_down_0)
    val heroDownFrames: List<ImageBitmap> = listOf(
        load(R.drawable.spr_hero_down_0),
        load(R.drawable.spr_hero_down_1),
        load(R.drawable.spr_hero_down_2),
        load(R.drawable.spr_hero_down_3)
    )
    val heroUpFrames: List<ImageBitmap> = listOf(
        load(R.drawable.spr_hero_up_0),
        load(R.drawable.spr_hero_up_1),
        load(R.drawable.spr_hero_up_2),
        load(R.drawable.spr_hero_up_3)
    )
    val heroLeftFrames: List<ImageBitmap> = listOf(
        load(R.drawable.spr_hero_left_0),
        load(R.drawable.spr_hero_left_1),
        load(R.drawable.spr_hero_left_2),
        load(R.drawable.spr_hero_left_3)
    )
    val heroRightFrames: List<ImageBitmap> = listOf(
        load(R.drawable.spr_hero_right_0),
        load(R.drawable.spr_hero_right_1),
        load(R.drawable.spr_hero_right_2),
        load(R.drawable.spr_hero_right_3)
    )
    val heroSlashDown: List<ImageBitmap> = listOf(
        load(R.drawable.spr_hero_slash_d_0),
        load(R.drawable.spr_hero_slash_d_1),
        load(R.drawable.spr_hero_slash_d_2),
        load(R.drawable.spr_hero_slash_d_3)
    )
    val heroSlashRight: List<ImageBitmap> = listOf(
        load(R.drawable.spr_hero_slash_r_0),
        load(R.drawable.spr_hero_slash_r_1),
        load(R.drawable.spr_hero_slash_r_2),
        load(R.drawable.spr_hero_slash_r_3)
    )
    val heroSlashLeft: List<ImageBitmap> = listOf(
        load(R.drawable.spr_hero_slash_l_0),
        load(R.drawable.spr_hero_slash_l_1),
        load(R.drawable.spr_hero_slash_l_2),
        load(R.drawable.spr_hero_slash_l_3)
    )
    val heroSpin: ImageBitmap = load(R.drawable.spr_hero_spin)
    val heroHurt: ImageBitmap = load(R.drawable.spr_hero_hurt)
    val heroVictory: ImageBitmap = load(R.drawable.spr_hero_victory)

    val heroMineFrames: List<ImageBitmap> = listOf(
        load(R.drawable.spr_hero_mine_0),
        load(R.drawable.spr_hero_mine_1),
        load(R.drawable.spr_hero_mine_2),
        load(R.drawable.spr_hero_mine_3)
    )
    val heroFishFrames: List<ImageBitmap> = listOf(
        load(R.drawable.spr_hero_fish_0),
        load(R.drawable.spr_hero_fish_1),
        load(R.drawable.spr_hero_fish_2),
        load(R.drawable.spr_hero_fish_3)
    )
    val heroHoeFrames: List<ImageBitmap> = listOf(
        load(R.drawable.spr_hero_hoe_0),
        load(R.drawable.spr_hero_hoe_1)
    )
    val heroWaterFrames: List<ImageBitmap> = listOf(
        load(R.drawable.spr_hero_water_0),
        load(R.drawable.spr_hero_water_1)
    )
    val heroChopFrames: List<ImageBitmap> = listOf(
        load(R.drawable.spr_hero_chop_0),
        load(R.drawable.spr_hero_chop_1)
    )

    // Mage Hero — Full 4-Directional Walk + Arcane Combat
    val mageDownFrames: List<ImageBitmap> = listOf(
        load(R.drawable.spr_mage_down_0),
        load(R.drawable.spr_mage_down_1),
        load(R.drawable.spr_mage_down_2),
        load(R.drawable.spr_mage_down_3)
    )
    val mageUpFrames: List<ImageBitmap> = listOf(
        load(R.drawable.spr_mage_up_0),
        load(R.drawable.spr_mage_up_1),
        load(R.drawable.spr_mage_up_2),
        load(R.drawable.spr_mage_up_3)
    )
    val mageLeftFrames: List<ImageBitmap> = listOf(
        load(R.drawable.spr_mage_left_0),
        load(R.drawable.spr_mage_left_1),
        load(R.drawable.spr_mage_left_2),
        load(R.drawable.spr_mage_left_3)
    )
    val mageRightFrames: List<ImageBitmap> = listOf(
        load(R.drawable.spr_mage_right_0),
        load(R.drawable.spr_mage_right_1),
        load(R.drawable.spr_mage_right_2),
        load(R.drawable.spr_mage_right_3)
    )
    val mageCastDown: List<ImageBitmap> = listOf(
        load(R.drawable.spr_mage_cast_d_0),
        load(R.drawable.spr_mage_cast_d_1),
        load(R.drawable.spr_mage_cast_d_2),
        load(R.drawable.spr_mage_cast_d_3)
    )
    val mageCastRight: List<ImageBitmap> = listOf(
        load(R.drawable.spr_mage_cast_r_0),
        load(R.drawable.spr_mage_cast_r_1),
        load(R.drawable.spr_mage_cast_r_2),
        load(R.drawable.spr_mage_cast_r_3)
    )
    val mageCastLeft: List<ImageBitmap> = listOf(
        load(R.drawable.spr_mage_cast_l_0),
        load(R.drawable.spr_mage_cast_l_1),
        load(R.drawable.spr_mage_cast_l_2),
        load(R.drawable.spr_mage_cast_l_3)
    )
    val mageUlt: ImageBitmap = load(R.drawable.spr_mage_ult)
    val mageShield: ImageBitmap = load(R.drawable.spr_mage_shield)
    val mageHurt: ImageBitmap = load(R.drawable.spr_mage_hurt)
    val mageVictory: ImageBitmap = load(R.drawable.spr_mage_victory)

    // NPCs
    val npcElder: ImageBitmap = load(R.drawable.spr_npc_elder)
    val npcSmith: ImageBitmap = load(R.drawable.spr_npc_smith)
    val npcMerchant: ImageBitmap = load(R.drawable.spr_npc_merchant)

    // Animated Monsters & Raid Bosses (Idle, Move, Attack, KO)
    val slimeFrames: List<ImageBitmap> = listOf(
        load(R.drawable.spr_mon_slime),
        load(R.drawable.spr_mon_slime_1),
        load(R.drawable.spr_mon_slime_atk),
        load(R.drawable.spr_mon_slime_ko)
    )
    val goblinFrames: List<ImageBitmap> = listOf(
        load(R.drawable.spr_mon_goblin),
        load(R.drawable.spr_mon_goblin_1),
        load(R.drawable.spr_mon_goblin_atk),
        load(R.drawable.spr_mon_goblin_ko)
    )
    val golemFrames: List<ImageBitmap> = listOf(
        load(R.drawable.spr_mon_golem),
        load(R.drawable.spr_mon_golem_1),
        load(R.drawable.spr_mon_golem_atk),
        load(R.drawable.spr_mon_golem_ko)
    )
    val bossTitanFrames: List<ImageBitmap> = listOf(
        load(R.drawable.spr_boss_titan),
        load(R.drawable.spr_boss_titan_1),
        load(R.drawable.spr_boss_titan_atk),
        load(R.drawable.spr_boss_titan_ko)
    )
    val monWolf: ImageBitmap = load(R.drawable.spr_mon_wolf)
    val monSkeleton: ImageBitmap = load(R.drawable.spr_mon_skeleton)
    val monWyvern: ImageBitmap = load(R.drawable.spr_mon_wyvern)
    val bossDragon: ImageBitmap = load(R.drawable.spr_boss_dragon)

    // 4-Directional 4-Frame Monster Sprite Sheets (Row 0=Down, 1=Up, 2=Left, 3=Right)
    private val directionalMonsterCache = HashMap<MonsterSpecies, DirectionalSpriteSheet>(24)
    private val raidBossCache = HashMap<String, RaidBossSpriteSet>(3)
    private val teleportFxCache = HashMap<Int, List<ImageBitmap>>(3)
    private var houseInteriorBgCache: ImageBitmap? = null
    private val furnitureSheetCache = HashMap<Int, List<List<ImageBitmap>>>(4)
    private var houseNpcCache: HouseNpcSpriteSet? = null
    private val skill2CharCache = HashMap<Int, DirectionalSpriteSheet>(5)
    private val skill2VfxCache = HashMap<Int, List<ImageBitmap>>(5)
    private val femaleSwordCache = HashMap<Int, FemaleSwordSpriteSet>(5)
    private val mageSpriteCache = HashMap<Int, FemaleSwordSpriteSet>(5)
    private val mageBasicVfxCache = HashMap<Int, List<ImageBitmap>>(5)
    private val mageSkill1VfxCache = HashMap<Int, List<ImageBitmap>>(5)

    fun getMageBasicVfxFrames(tier: Int): List<ImageBitmap> {
        val t = tier.coerceIn(1, 5)
        return mageBasicVfxCache.getOrPut(t) {
            val resId = when (t) {
                2 -> R.drawable.spr_vfx_mage_basic_t2
                3 -> R.drawable.spr_vfx_mage_basic_t3
                4 -> R.drawable.spr_vfx_mage_basic_t4
                5 -> R.drawable.spr_vfx_mage_basic_t5
                else -> R.drawable.spr_vfx_mage_basic_t1
            }
            loadGridFrames(resId, cols = 5, rows = 1)
        }
    }

    fun getMageSkill1VfxFrames(tier: Int): List<ImageBitmap> {
        val t = tier.coerceIn(1, 5)
        return mageSkill1VfxCache.getOrPut(t) {
            val resId = when (t) {
                2 -> R.drawable.spr_vfx_mage_skill1_t2
                3 -> R.drawable.spr_vfx_mage_skill1_t3
                4 -> R.drawable.spr_vfx_mage_skill1_t4
                5 -> R.drawable.spr_vfx_mage_skill1_t5
                else -> R.drawable.spr_vfx_mage_skill1_t1
            }
            loadGridFrames(resId, cols = 5, rows = 1)
        }
    }

    fun getMageSprites(tier: Int = 1): FemaleSwordSpriteSet {
        val resolvedTier = tier.coerceIn(1, 5)
        mageSpriteCache[resolvedTier]?.let { return it }
        val set = when (resolvedTier) {
            2 -> FemaleSwordSpriteSet(
                run = loadSpriteSheetGrid(R.drawable.spr_char_m_t2_run, cols = 6, rows = 4),
                fight = loadSpriteSheetGrid(R.drawable.spr_char_m_t2_fight, cols = 6, rows = 4),
                skill = loadSpriteSheetGrid(R.drawable.spr_char_m_t2_skill, cols = 6, rows = 4),
                mine = loadSpriteSheetGrid(R.drawable.spr_char_m_t2_mine, cols = 6, rows = 4),
                chop = loadSpriteSheetGrid(R.drawable.spr_char_m_t2_chop, cols = 6, rows = 4),
                hoe = loadSpriteSheetGrid(R.drawable.spr_char_m_t2_hoe, cols = 6, rows = 4),
                harvest = loadSpriteSheetGrid(R.drawable.spr_char_m_t2_harvest, cols = 6, rows = 4),
                fish = loadSpriteSheetGrid(R.drawable.spr_char_m_t2_fish, cols = 8, rows = 4)
            )
            3 -> FemaleSwordSpriteSet(
                run = loadSpriteSheetGrid(R.drawable.spr_char_m_t3_run, cols = 6, rows = 4),
                fight = loadSpriteSheetGrid(R.drawable.spr_char_m_t3_fight, cols = 6, rows = 4),
                skill = loadSpriteSheetGrid(R.drawable.spr_char_m_t3_skill, cols = 6, rows = 4),
                mine = loadSpriteSheetGrid(R.drawable.spr_char_m_t3_mine, cols = 6, rows = 4),
                chop = loadSpriteSheetGrid(R.drawable.spr_char_m_t3_chop, cols = 6, rows = 4),
                hoe = loadSpriteSheetGrid(R.drawable.spr_char_m_t3_hoe, cols = 6, rows = 4),
                harvest = loadSpriteSheetGrid(R.drawable.spr_char_m_t3_harvest, cols = 6, rows = 4),
                fish = loadSpriteSheetGrid(R.drawable.spr_char_m_t3_fish, cols = 8, rows = 4)
            )
            4 -> FemaleSwordSpriteSet(
                run = loadSpriteSheetGrid(R.drawable.spr_char_m_t4_run, cols = 6, rows = 4),
                fight = loadSpriteSheetGrid(R.drawable.spr_char_m_t4_fight, cols = 6, rows = 4),
                skill = loadSpriteSheetGrid(R.drawable.spr_char_m_t4_skill, cols = 6, rows = 4),
                mine = loadSpriteSheetGrid(R.drawable.spr_char_m_t4_mine, cols = 6, rows = 4),
                chop = loadSpriteSheetGrid(R.drawable.spr_char_m_t4_chop, cols = 6, rows = 4),
                hoe = loadSpriteSheetGrid(R.drawable.spr_char_m_t4_hoe, cols = 6, rows = 4),
                harvest = loadSpriteSheetGrid(R.drawable.spr_char_m_t4_harvest, cols = 6, rows = 4),
                fish = loadSpriteSheetGrid(R.drawable.spr_char_m_t4_fish, cols = 8, rows = 4)
            )
            5 -> FemaleSwordSpriteSet(
                run = loadSpriteSheetGrid(R.drawable.spr_char_m_t5_run, cols = 6, rows = 4),
                fight = loadSpriteSheetGrid(R.drawable.spr_char_m_t5_fight, cols = 6, rows = 4),
                skill = loadSpriteSheetGrid(R.drawable.spr_char_m_t5_skill, cols = 6, rows = 4),
                mine = loadSpriteSheetGrid(R.drawable.spr_char_m_t5_mine, cols = 6, rows = 4),
                chop = loadSpriteSheetGrid(R.drawable.spr_char_m_t5_chop, cols = 6, rows = 4),
                hoe = loadSpriteSheetGrid(R.drawable.spr_char_m_t5_hoe, cols = 6, rows = 4),
                harvest = loadSpriteSheetGrid(R.drawable.spr_char_m_t5_harvest, cols = 6, rows = 4),
                fish = loadSpriteSheetGrid(R.drawable.spr_char_m_t5_fish, cols = 8, rows = 4)
            )
            else -> FemaleSwordSpriteSet(
                run = loadSpriteSheetGrid(R.drawable.spr_char_m_t1_run, cols = 6, rows = 4),
                fight = loadSpriteSheetGrid(R.drawable.spr_char_m_t1_fight, cols = 6, rows = 4),
                skill = loadSpriteSheetGrid(R.drawable.spr_char_m_t1_skill, cols = 6, rows = 4),
                mine = loadSpriteSheetGrid(R.drawable.spr_char_m_t1_mine, cols = 6, rows = 4),
                chop = loadSpriteSheetGrid(R.drawable.spr_char_m_t1_chop, cols = 6, rows = 4),
                hoe = loadSpriteSheetGrid(R.drawable.spr_char_m_t1_hoe, cols = 6, rows = 4),
                harvest = loadSpriteSheetGrid(R.drawable.spr_char_m_t1_harvest, cols = 6, rows = 4),
                fish = loadSpriteSheetGrid(R.drawable.spr_char_m_t1_fish, cols = 8, rows = 4)
            )
        }
        mageSpriteCache[resolvedTier] = set
        return set
    }

    fun getFemaleSwordSprites(tier: Int = 1): FemaleSwordSpriteSet {
        val resolvedTier = tier.coerceIn(1, 5)
        femaleSwordCache[resolvedTier]?.let { return it }
        val set = when (resolvedTier) {
            2 -> FemaleSwordSpriteSet(
                run = loadSpriteSheetGrid(R.drawable.spr_char_f_t2_run, cols = 6, rows = 4),
                fight = loadSpriteSheetGrid(R.drawable.spr_char_f_t2_fight, cols = 6, rows = 4),
                skill = loadSpriteSheetGrid(R.drawable.spr_char_f_t2_skill, cols = 6, rows = 4),
                mine = loadSpriteSheetGrid(R.drawable.spr_char_f_t2_mine, cols = 6, rows = 4),
                chop = loadSpriteSheetGrid(R.drawable.spr_char_f_t2_chop, cols = 6, rows = 4),
                hoe = loadSpriteSheetGrid(R.drawable.spr_char_f_t2_hoe, cols = 6, rows = 4),
                harvest = loadSpriteSheetGrid(R.drawable.spr_char_f_t2_harvest, cols = 6, rows = 4),
                fish = loadSpriteSheetGrid(R.drawable.spr_char_f_t2_fish, cols = 8, rows = 4)
            )
            3 -> FemaleSwordSpriteSet(
                run = loadSpriteSheetGrid(R.drawable.spr_char_f_t3_run, cols = 6, rows = 4),
                fight = loadSpriteSheetGrid(R.drawable.spr_char_f_t3_fight, cols = 6, rows = 4),
                skill = loadSpriteSheetGrid(R.drawable.spr_char_f_t3_skill, cols = 6, rows = 4),
                mine = loadSpriteSheetGrid(R.drawable.spr_char_f_t3_mine, cols = 6, rows = 4),
                chop = loadSpriteSheetGrid(R.drawable.spr_char_f_t3_chop, cols = 6, rows = 4),
                hoe = loadSpriteSheetGrid(R.drawable.spr_char_f_t3_hoe, cols = 6, rows = 4),
                harvest = loadSpriteSheetGrid(R.drawable.spr_char_f_t3_harvest, cols = 6, rows = 4),
                fish = loadSpriteSheetGrid(R.drawable.spr_char_f_t3_fish, cols = 8, rows = 4)
            )
            4 -> FemaleSwordSpriteSet(
                run = loadSpriteSheetGrid(R.drawable.spr_char_f_t4_run, cols = 6, rows = 4),
                fight = loadSpriteSheetGrid(R.drawable.spr_char_f_t4_fight, cols = 6, rows = 4),
                skill = loadSpriteSheetGrid(R.drawable.spr_char_f_t4_skill, cols = 6, rows = 4),
                mine = loadSpriteSheetGrid(R.drawable.spr_char_f_t4_mine, cols = 6, rows = 4),
                chop = loadSpriteSheetGrid(R.drawable.spr_char_f_t4_chop, cols = 6, rows = 4),
                hoe = loadSpriteSheetGrid(R.drawable.spr_char_f_t4_hoe, cols = 6, rows = 4),
                harvest = loadSpriteSheetGrid(R.drawable.spr_char_f_t4_harvest, cols = 6, rows = 4),
                fish = loadSpriteSheetGrid(R.drawable.spr_char_f_t4_fish, cols = 8, rows = 4)
            )
            5 -> FemaleSwordSpriteSet(
                run = loadSpriteSheetGrid(R.drawable.spr_char_f_t5_run, cols = 6, rows = 4),
                fight = loadSpriteSheetGrid(R.drawable.spr_char_f_t5_fight, cols = 6, rows = 4),
                skill = loadSpriteSheetGrid(R.drawable.spr_char_f_t5_skill, cols = 6, rows = 4),
                mine = loadSpriteSheetGrid(R.drawable.spr_char_f_t5_mine, cols = 6, rows = 4),
                chop = loadSpriteSheetGrid(R.drawable.spr_char_f_t5_chop, cols = 6, rows = 4),
                hoe = loadSpriteSheetGrid(R.drawable.spr_char_f_t5_hoe, cols = 6, rows = 4),
                harvest = loadSpriteSheetGrid(R.drawable.spr_char_f_t5_harvest, cols = 6, rows = 4),
                fish = loadSpriteSheetGrid(R.drawable.spr_char_f_t5_fish, cols = 8, rows = 4)
            )
            else -> FemaleSwordSpriteSet(
                run = loadSpriteSheetGrid(R.drawable.spr_char_f_sword_run, cols = 6, rows = 4),
                fight = loadSpriteSheetGrid(R.drawable.spr_char_f_sword_fight, cols = 6, rows = 4),
                skill = loadSpriteSheetGrid(R.drawable.spr_char_f_sword_skill, cols = 6, rows = 4),
                mine = loadSpriteSheetGrid(R.drawable.spr_char_f_sword_mine, cols = 6, rows = 4),
                chop = loadSpriteSheetGrid(R.drawable.spr_char_f_sword_chop, cols = 6, rows = 4),
                hoe = loadSpriteSheetGrid(R.drawable.spr_char_f_sword_hoe, cols = 6, rows = 4),
                harvest = loadSpriteSheetGrid(R.drawable.spr_char_f_sword_harvest, cols = 6, rows = 4),
                fish = loadSpriteSheetGrid(R.drawable.spr_char_f_sword_fish, cols = 8, rows = 4)
            )
        }
        femaleSwordCache[resolvedTier] = set
        return set
    }

    fun getTierSkill2CharSheet(tier: Int): DirectionalSpriteSheet {
        val t = tier.coerceIn(1, 5)
        return skill2CharCache.getOrPut(t) {
            val resId = when (t) {
                2 -> R.drawable.spr_char_t2_skill2
                3 -> R.drawable.spr_char_t3_skill2
                4 -> R.drawable.spr_char_t4_skill2
                5 -> R.drawable.spr_char_t5_skill2
                else -> R.drawable.spr_char_t1_skill2
            }
            loadSpriteSheetGrid(resId, cols = 5, rows = 4)
        }
    }

    fun getTierSkill2VfxFrames(tier: Int): List<ImageBitmap> {
        val t = tier.coerceIn(1, 5)
        return skill2VfxCache.getOrPut(t) {
            val resId = when (t) {
                2 -> R.drawable.spr_vfx_skill2_t2
                3 -> R.drawable.spr_vfx_skill2_t3
                4 -> R.drawable.spr_vfx_skill2_t4
                5 -> R.drawable.spr_vfx_skill2_t5
                else -> R.drawable.spr_vfx_skill2_t1
            }
            loadGridFrames(resId, cols = 6, rows = 2)
        }
    }

    fun getHouseNpcSprites(): HouseNpcSpriteSet {
        houseNpcCache?.let { return it }
        val set = HouseNpcSpriteSet(
            walk = loadSpriteSheetGrid(R.drawable.spr_house_npc_walk, cols = 6, rows = 4),
            mop = loadSpriteSheetGrid(R.drawable.spr_house_npc_mop, cols = 6, rows = 4),
            cook = loadSpriteSheetGrid(R.drawable.spr_house_npc_cook, cols = 6, rows = 4),
            sit = loadSpriteSheetGrid(R.drawable.spr_house_npc_sit, cols = 6, rows = 4),
            dance = loadSpriteSheetGrid(R.drawable.spr_house_npc_dance, cols = 6, rows = 4)
        )
        houseNpcCache = set
        return set
    }

    fun getHouseInteriorBg(): ImageBitmap {
        houseInteriorBgCache?.let { return it }
        val opts = BitmapFactory.Options().apply { inScaled = false }
        val bmp = BitmapFactory.decodeResource(resources, R.drawable.bg_house_interior, opts).asImageBitmap()
        houseInteriorBgCache = bmp
        return bmp
    }

    fun getFurnitureSprite(itemId: String, rotation: Int): ImageBitmap? {
        val (sheetIdx, rowIdx) = when (itemId) {
            "furn_chair" -> 1 to 0
            "furn_chest" -> 1 to 1
            "furn_bookshelf" -> 1 to 2
            "furn_wardrobe" -> 1 to 3
            "furn_stove" -> 2 to 0
            "furn_kitchen_table" -> 2 to 1
            "furn_weapon_rack" -> 2 to 2
            "furn_clock" -> 2 to 3
            "furn_bed_single" -> 3 to 0
            "furn_bed_royal" -> 3 to 1
            "furn_dining_table" -> 3 to 2
            "furn_sofa" -> 3 to 3
            "furn_alchemy" -> 4 to 0
            "furn_fireplace" -> 4 to 1
            "furn_rug" -> 4 to 2
            "furn_nightstand" -> 4 to 3
            else -> return null
        }
        val rows = furnitureSheetCache.getOrPut(sheetIdx) {
            val resId = when (sheetIdx) {
                1 -> R.drawable.spr_furn_sheet_1
                2 -> R.drawable.spr_furn_sheet_2
                3 -> R.drawable.spr_furn_sheet_3
                else -> R.drawable.spr_furn_sheet_4
            }
            val opts = BitmapFactory.Options().apply { inScaled = false }
            val raw = BitmapFactory.decodeResource(resources, resId, opts)
            val cw = (raw.width / 4).coerceAtLeast(1)
            val ch = (raw.height / 4).coerceAtLeast(1)
            val grid = List(4) { r ->
                List(4) { c ->
                    Bitmap.createBitmap(raw, c * cw, r * ch, cw, ch).asImageBitmap()
                }
            }
            raw.recycle()
            grid
        }
        return rows.getOrNull(rowIdx)?.getOrNull(rotation and 3)
    }

    fun getTeleportFxFrames(tier: Int): List<ImageBitmap> {
        val t = tier.coerceIn(1, 3)
        teleportFxCache[t]?.let { return it }
        val resId = when (t) {
            1 -> R.drawable.spr_fx_teleport_dasar
            2 -> R.drawable.spr_fx_teleport_elit
            else -> R.drawable.spr_fx_teleport_master
        }
        val opts = BitmapFactory.Options().apply { inScaled = false }
        val raw = BitmapFactory.decodeResource(resources, resId, opts)
        val cols = 6
        val rows = 5
        val cellW = (raw.width / cols).coerceAtLeast(1)
        val cellH = (raw.height / rows).coerceAtLeast(1)
        val frames = ArrayList<ImageBitmap>(28)
        for (r in 0 until rows) {
            for (c in 0 until cols) {
                if (frames.size >= 28) break
                frames.add(Bitmap.createBitmap(raw, c * cellW, r * cellH, cellW, cellH).asImageBitmap())
            }
        }
        raw.recycle()
        teleportFxCache[t] = frames
        return frames
    }

    private fun loadGridFrames(id: Int, cols: Int, rows: Int): List<ImageBitmap> {
        val opts = BitmapFactory.Options().apply { inScaled = false }
        val raw = BitmapFactory.decodeResource(resources, id, opts)
        val cellW = (raw.width / cols).coerceAtLeast(1)
        val cellH = (raw.height / rows).coerceAtLeast(1)
        val frames = ArrayList<ImageBitmap>(cols * rows)
        for (r in 0 until rows) {
            for (c in 0 until cols) {
                frames.add(Bitmap.createBitmap(raw, c * cellW, r * cellH, cellW, cellH).asImageBitmap())
            }
        }
        raw.recycle()
        return frames
    }

    private fun loadSpriteSheetGrid(id: Int, cols: Int, rows: Int = 4): DirectionalSpriteSheet {
        val opts = BitmapFactory.Options().apply { inScaled = false }
        val raw = BitmapFactory.decodeResource(resources, id, opts)
        val cellW = (raw.width / cols).coerceAtLeast(1)
        val cellH = (raw.height / rows).coerceAtLeast(1)
        fun sliceRow(row: Int): List<ImageBitmap> = List(cols) { col ->
            Bitmap.createBitmap(raw, col * cellW, row * cellH, cellW, cellH).asImageBitmap()
        }
        val sheet = DirectionalSpriteSheet(
            down = sliceRow(0),
            up = sliceRow(1),
            left = sliceRow(2),
            right = sliceRow(3)
        )
        raw.recycle()
        return sheet
    }

    private fun loadSpriteSheet4x4(id: Int): DirectionalSpriteSheet =
        loadSpriteSheetGrid(id, cols = 4, rows = 4)

    fun getRaidBossSheet(bossId: String): RaidBossSpriteSet {
        val key = when (bossId) {
            "golem_titan", "ignis_dragon", "abyssal_kronos" -> bossId
            else -> "ignis_dragon"
        }
        raidBossCache[key]?.let { return it }
        val set = when (key) {
            "golem_titan" -> RaidBossSpriteSet(
                run = loadSpriteSheetGrid(R.drawable.spr_boss_t1_run, cols = 6, rows = 4),
                fight = loadSpriteSheetGrid(R.drawable.spr_boss_t1_fight, cols = 6, rows = 4)
            )
            "abyssal_kronos" -> RaidBossSpriteSet(
                run = loadSpriteSheetGrid(R.drawable.spr_boss_t3_run, cols = 6, rows = 4),
                fight = loadSpriteSheetGrid(R.drawable.spr_boss_t3_fight, cols = 6, rows = 4)
            )
            else -> RaidBossSpriteSet(
                run = loadSpriteSheetGrid(R.drawable.spr_boss_t2_run, cols = 6, rows = 4),
                fight = loadSpriteSheetGrid(R.drawable.spr_boss_t2_fight, cols = 5, rows = 4)
            )
        }
        raidBossCache[key] = set
        return set
    }

    fun getDirectionalMonsterSheet(species: MonsterSpecies): DirectionalSpriteSheet? {
        directionalMonsterCache[species]?.let { return it }
        if (species == MonsterSpecies.GIFT_GOBLIN) {
            val sheet = loadSpriteSheetGrid(R.drawable.spr_sheet_gift_goblin, cols = 6, rows = 4)
            directionalMonsterCache[species] = sheet
            return sheet
        }
        val resId = when (species) {
            MonsterSpecies.WILD_SHROOM -> R.drawable.spr_sheet_shroom
            MonsterSpecies.BANDIT_RAT -> R.drawable.spr_sheet_rat
            MonsterSpecies.CAVE_BAT -> R.drawable.spr_sheet_bat
            MonsterSpecies.GIANT_HORNET -> R.drawable.spr_sheet_hornet
            MonsterSpecies.FROG_WARRIOR -> R.drawable.spr_sheet_frog
            MonsterSpecies.MOSSY_BOAR -> R.drawable.spr_sheet_boar
            MonsterSpecies.EMERALD_COBRA -> R.drawable.spr_sheet_cobra
            MonsterSpecies.VENOM_SPIDER -> R.drawable.spr_sheet_spider
            MonsterSpecies.WATER_ELEMENTAL -> R.drawable.spr_sheet_water_elem
            MonsterSpecies.ANCIENT_TREANT -> R.drawable.spr_sheet_treant
            MonsterSpecies.ORC_WARLORD -> R.drawable.spr_sheet_orc
            MonsterSpecies.DESERT_SCORPION -> R.drawable.spr_sheet_scorpion
            MonsterSpecies.CURSED_MUMMY -> R.drawable.spr_sheet_mummy
            MonsterSpecies.SKY_GRIFFIN -> R.drawable.spr_sheet_griffin
            MonsterSpecies.STONE_GARGOYLE -> R.drawable.spr_sheet_gargoyle
            MonsterSpecies.MINOTAUR_BERSERKER -> R.drawable.spr_sheet_minotaur
            MonsterSpecies.FROST_YETI -> R.drawable.spr_sheet_yeti
            MonsterSpecies.ICE_ELEMENTAL -> R.drawable.spr_sheet_ice_elem
            MonsterSpecies.ARMORED_POLAR_BEAR -> R.drawable.spr_sheet_polar_bear
            MonsterSpecies.SHADOW_NECROMANCER -> R.drawable.spr_sheet_necromancer
            MonsterSpecies.DARK_KNIGHT -> R.drawable.spr_sheet_dark_knight
            MonsterSpecies.INFERNAL_DEMON -> R.drawable.spr_sheet_demon
            else -> return null
        }
        val sheet = loadSpriteSheet4x4(resId)
        directionalMonsterCache[species] = sheet
        return sheet
    }
}

data class RaidBossSpriteSet(
    val run: DirectionalSpriteSheet,
    val fight: DirectionalSpriteSheet
)

data class HouseNpcSpriteSet(
    val walk: DirectionalSpriteSheet,
    val mop: DirectionalSpriteSheet,
    val cook: DirectionalSpriteSheet,
    val sit: DirectionalSpriteSheet,
    val dance: DirectionalSpriteSheet
)

data class FemaleSwordSpriteSet(
    val run: DirectionalSpriteSheet,
    val fight: DirectionalSpriteSheet,
    val skill: DirectionalSpriteSheet,
    val mine: DirectionalSpriteSheet,
    val chop: DirectionalSpriteSheet,
    val hoe: DirectionalSpriteSheet,
    val harvest: DirectionalSpriteSheet,
    val fish: DirectionalSpriteSheet
)

enum class TierActionKind {
    FISH,
    HOE,
    CHOP,
    WATER,
    MINE
}

data class TierCharacterFrames(
    val down: List<ImageBitmap>,
    val up: List<ImageBitmap>,
    val left: List<ImageBitmap>,
    val right: List<ImageBitmap>,
    val attackDown: List<ImageBitmap>,
    val attackRight: List<ImageBitmap>,
    val attackLeft: List<ImageBitmap>,
    val spin: ImageBitmap,
    val hurt: ImageBitmap,
    val victory: ImageBitmap
)

@Composable
fun rememberGameSpriteAtlas(): GameSpriteAtlas {
    val context = LocalContext.current
    return remember(context) { GameSpriteAtlas(context.resources) }
}

fun DrawScope.drawGroundedShadow(
    cx: Float,
    footY: Float,
    width: Float,
    height: Float,
    alpha: Float = 0.42f
) {
    // 1. Soft directional ambient penumbra (gently cast toward lower-right from upper-left sun)
    val penW = width * 1.12f
    val penH = height * 1.12f
    val penCx = cx + width * 0.05f
    val penCy = footY + height * 0.08f
    drawOval(
        brush = Brush.radialGradient(
            colors = listOf(
                Color(0xFF0B1C12).copy(alpha = alpha * 0.62f),
                Color(0xFF0A170E).copy(alpha = alpha * 0.24f),
                Color.Transparent
            ),
            center = Offset(penCx, penCy),
            radius = (penW * 0.56f).coerceAtLeast(10f)
        ),
        topLeft = Offset(penCx - penW / 2f, penCy - penH / 2f),
        size = Size(penW, penH)
    )
    // 2. Crisp contact occlusion core right beneath feet/base so sprites never look pasted on
    val coreW = width * 0.72f
    val coreH = height * 0.68f
    drawOval(
        brush = Brush.radialGradient(
            colors = listOf(
                Color(0xFF050E09).copy(alpha = (alpha * 0.88f).coerceAtMost(0.75f)),
                Color(0xFF08140C).copy(alpha = alpha * 0.34f),
                Color.Transparent
            ),
            center = Offset(cx, footY),
            radius = (coreW * 0.54f).coerceAtLeast(8f)
        ),
        topLeft = Offset(cx - coreW / 2f, footY - coreH / 2f),
        size = Size(coreW, coreH)
    )
}

fun DrawScope.drawBuildingFoundation(
    cx: Float,
    footY: Float,
    width: Float,
    height: Float
) {
    // Tightly tucked 3-layer architectural ground shadow:
    // soft sunlight cast shadow + warm earth rim + crisp contact occlusion under walls
    val clampedH = height.coerceAtMost(36f)
    // Soft directional drop shadow toward lower-right
    drawOval(
        brush = Brush.radialGradient(
            colors = listOf(
                Color(0xFF07130B).copy(alpha = 0.24f),
                Color(0xFF07130B).copy(alpha = 0.10f),
                Color.Transparent
            ),
            center = Offset(cx + width * 0.08f, footY + clampedH * 0.08f),
            radius = (width * 0.58f).coerceAtLeast(16f)
        ),
        topLeft = Offset(cx + width * 0.08f - width * 0.52f, footY - clampedH * 0.34f),
        size = Size(width * 1.04f, clampedH * 0.96f)
    )
    // Tucked under-footprint ambient occlusion
    drawGroundedShadow(cx, footY - clampedH * 0.16f, width * 0.88f, clampedH * 0.82f, alpha = 0.30f)
    drawGroundedShadow(cx, footY - clampedH * 0.04f, width * 0.76f, clampedH * 0.42f, alpha = 0.24f)
}

fun DrawScope.drawSprite(
    bitmap: ImageBitmap,
    cx: Float,
    bottomY: Float,
    targetHeight: Float,
    flipX: Boolean = false,
    alpha: Float = 1f,
    hitFlash: Boolean = false,
    tintOverlay: Color? = null,
    rotationDegrees: Float = 0f,
    scaleX: Float = 1f,
    scaleY: Float = 1f
) {
    val aspect = bitmap.width.toFloat() / bitmap.height.toFloat().coerceAtLeast(1f)
    val drawH = targetHeight.roundToInt().coerceAtLeast(1)
    val drawW = (targetHeight * aspect).roundToInt().coerceAtLeast(1)
    val colorFilter = when {
        hitFlash -> ColorFilter.tint(Color.White.copy(alpha = 0.78f), BlendMode.SrcAtop)
        tintOverlay != null -> ColorFilter.tint(tintOverlay, BlendMode.SrcAtop)
        else -> null
    }

    val effectiveScaleX = if (flipX) -scaleX else scaleX
    val needsTransform = flipX || rotationDegrees != 0f || scaleX != 1f || scaleY != 1f

    if (needsTransform) {
        withTransform({
            rotate(degrees = rotationDegrees, pivot = Offset(cx, bottomY))
            scale(scaleX = effectiveScaleX, scaleY = scaleY, pivot = Offset(cx, bottomY))
        }) {
            drawImage(
                image = bitmap,
                dstOffset = IntOffset((cx - drawW / 2f).roundToInt(), (bottomY - drawH).roundToInt()),
                dstSize = IntSize(drawW, drawH),
                alpha = alpha,
                colorFilter = colorFilter,
                filterQuality = FilterQuality.High
            )
        }
    } else {
        drawImage(
            image = bitmap,
            dstOffset = IntOffset((cx - drawW / 2f).roundToInt(), (bottomY - drawH).roundToInt()),
            dstSize = IntSize(drawW, drawH),
            alpha = alpha,
            colorFilter = colorFilter,
            filterQuality = FilterQuality.High
        )
    }
}
