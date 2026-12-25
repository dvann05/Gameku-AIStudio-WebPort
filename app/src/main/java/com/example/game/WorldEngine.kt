package com.example.game

import com.example.data.ChristmasEvent
import com.example.data.GameCatalog
import com.example.data.MonsterSpecies
import com.example.data.NpcDef
import kotlin.math.abs
import kotlin.math.hypot
import kotlin.math.sin

object WorldBounds {
    // World origin shift placing Alun-Alun Desa in the spacious heart of the continent
    const val OX = 3200f
    const val OY = 2400f

    // Massive 14,000 x 9,600 Open-World Continent (expanded West, North, East & South!)
    const val WIDTH = 14000f
    const val HEIGHT = 9600f

    // Player Home Center (Safe Valley Heart — shifted by OX, OY)
    const val HOUSE_X = 1020f + OX
    const val HOUSE_Y = 345f + OY

    // Expanded Grand Village Plaza Landmarks & Interactive Kiosks (wide spacing, larger stalls!)
    const val RANK_MONUMENT_X = 700f + OX
    const val RANK_MONUMENT_Y = 900f + OY

    const val QUEST_BOARD_X = 720f + OX
    const val QUEST_BOARD_Y = 600f + OY

    const val WEAPON_STALL_X = 1090f + OX
    const val WEAPON_STALL_Y = 595f + OY

    const val SEED_STALL_X = 1470f + OX
    const val SEED_STALL_Y = 595f + OY

    const val TRADE_BOARD_X = 1060f + OX
    const val TRADE_BOARD_Y = 1215f + OY

    const val MAGIC_STALL_X = 1420f + OX
    const val MAGIC_STALL_Y = 1215f + OY

    // Craftsman Workshops on lush green grass just South of Alun-Alun (spacious & non-crowded!)
    const val WOOD_WORKSHOP_X = 940f + OX
    const val WOOD_WORKSHOP_Y = 1515f + OY

    const val STONE_WORKSHOP_X = 1380f + OX
    const val STONE_WORKSHOP_Y = 1515f + OY

    // Fishing Pier Tip
    const val PIER_X = 1715f + OX
    const val PIER_Y = 985f + OY

    // Pasture Fence Rectangle
    const val PASTURE_LEFT = 220f + OX
    const val PASTURE_TOP = 930f + OY
    const val PASTURE_RIGHT = 740f + OX
    const val PASTURE_BOTTOM = 1230f + OY

    // Primary Starter Lake Elliptical Area
    const val LAKE_CENTER_X = 1850f + OX
    const val LAKE_CENTER_Y = 1090f + OY
    const val LAKE_RADIUS_X = 320f
    const val LAKE_RADIUS_Y = 240f

    // Northern Expansion Lakes
    const val DEW_LAKE_X = 4220f
    const val DEW_LAKE_Y = 1420f
    const val DEW_LAKE_RX = 270f
    const val DEW_LAKE_RY = 175f

    const val GLACIER_LAKE_X = 11980f
    const val GLACIER_LAKE_Y = 1180f
    const val GLACIER_LAKE_RX = 340f
    const val GLACIER_LAKE_RY = 215f

    // Secondary Continent Lakes & Oasis
    const val LOTUS_POND_X = 680f + OX
    const val LOTUS_POND_Y = 2280f + OY
    const val LOTUS_POND_RX = 250f
    const val LOTUS_POND_RY = 175f

    const val AETHER_LAKE_X = 6380f + OX
    const val AETHER_LAKE_Y = 1080f + OY
    const val AETHER_LAKE_RX = 340f
    const val AETHER_LAKE_RY = 220f

    const val FROST_LAKE_X = 9450f + OX
    const val FROST_LAKE_Y = 1050f + OY
    const val FROST_LAKE_RX = 360f
    const val FROST_LAKE_RY = 230f

    const val OASIS_X = 6480f + OX
    const val OASIS_Y = 3520f + OY
    const val OASIS_RX = 285f
    const val OASIS_RY = 195f

    // Grand Dragon Caldera Raid Boss Arena (Tier II — Raja Naga Ignis)
    const val RAID_ARENA_X = 9150f + OX
    const val RAID_ARENA_Y = 5950f + OY
    const val RAID_ARENA_RADIUS = 460f
    const val RAID_ALTAR_X = 8620f + OX
    const val RAID_ALTAR_Y = 5950f + OY

    // Tier I — Dataran Tinggi Kristal (Titan Kristal Aether)
    const val RAID_T1_ARENA_X = 9580f
    const val RAID_T1_ARENA_Y = 4280f
    const val RAID_T1_ARENA_RADIUS = 410f
    const val RAID_T1_ALTAR_X = 9080f
    const val RAID_T1_ALTAR_Y = 4280f

    // Tier III — Ngarai Obsidian / Kuil Abyssal (Maharaja Abyssal Kronos)
    const val RAID_T3_ARENA_X = 12880f
    const val RAID_T3_ARENA_Y = 6280f
    const val RAID_T3_ARENA_RADIUS = 460f
    const val RAID_T3_ALTAR_X = 12360f
    const val RAID_T3_ALTAR_Y = 6280f

    val raidArenas: List<RaidArenaSpec> = listOf(
        RaidArenaSpec(
            bossId = "golem_titan",
            tier = 1,
            arenaName = "Dataran Tinggi Kristal",
            altarLabel = "Altar Titan Kristal (T1)",
            landmarkId = "raid_titan_sanctum",
            arenaX = RAID_T1_ARENA_X,
            arenaY = RAID_T1_ARENA_Y,
            arenaRadius = RAID_T1_ARENA_RADIUS,
            altarX = RAID_T1_ALTAR_X,
            altarY = RAID_T1_ALTAR_Y,
            primaryHex = 0xFF64E3FF,
            glowHex = 0xFF8BE9FF
        ),
        RaidArenaSpec(
            bossId = "ignis_dragon",
            tier = 2,
            arenaName = "Kawah Naga Agung",
            altarLabel = "Altar Naga Ignis (T2)",
            landmarkId = "dragon_crater",
            arenaX = RAID_ARENA_X,
            arenaY = RAID_ARENA_Y,
            arenaRadius = RAID_ARENA_RADIUS,
            altarX = RAID_ALTAR_X,
            altarY = RAID_ALTAR_Y,
            primaryHex = 0xFFFF6E40,
            glowHex = 0xFFFFCA28
        ),
        RaidArenaSpec(
            bossId = "abyssal_kronos",
            tier = 3,
            arenaName = "Ngarai Obsidian (Kuil Abyssal)",
            altarLabel = "Altar Abyssal Kronos (T3)",
            landmarkId = "raid_abyssal_shrine",
            arenaX = RAID_T3_ARENA_X,
            arenaY = RAID_T3_ARENA_Y,
            arenaRadius = RAID_T3_ARENA_RADIUS,
            altarX = RAID_T3_ALTAR_X,
            altarY = RAID_T3_ALTAR_Y,
            primaryHex = 0xFFD500F9,
            glowHex = 0xFFFF5CA8
        )
    )

    fun raidArenaFor(bossId: String?): RaidArenaSpec =
        raidArenas.firstOrNull { it.bossId == bossId } ?: raidArenas[1]

    // Shared Mining Cave Entrances across the continent (all enter the same multiplayer Gua Tambang!)
    const val STARTER_MINE_CAVE_X = 1760f + OX
    const val STARTER_MINE_CAVE_Y = 185f + OY

    val mineCaveEntrances: List<Pair<Float, Float>> = listOf(
        STARTER_MINE_CAVE_X to STARTER_MINE_CAVE_Y, // Starter Quarry (dekat Alun-Alun Desa)
        4480f to 340f,                              // Tambang Emas Purba (Timur)
        3960f to 390f,                              // Tambang Emas Purba (Barat)
        9560f to 2740f,                             // Dataran Kristal
        12240f to 5240f                             // Ngarai Obsidian
    )
}

data class RaidArenaSpec(
    val bossId: String,
    val tier: Int,
    val arenaName: String,
    val altarLabel: String,
    val landmarkId: String,
    val arenaX: Float,
    val arenaY: Float,
    val arenaRadius: Float,
    val altarX: Float,
    val altarY: Float,
    val primaryHex: Long,
    val glowHex: Long
)

object EstateBounds {
    const val WIDTH = 2200f
    const val HEIGHT = 1600f
    const val HOUSE_X = 1100f
    const val HOUSE_Y = 390f
    const val NPC_X = 1290f
    const val NPC_Y = 510f
    const val EXIT_GATE_X = 1100f
    const val EXIT_GATE_Y = 1485f
    const val SPAWN_X = 1100f
    const val SPAWN_Y = 1350f
    const val PEN_HALF_W = 200f
    const val PEN_HALF_H = 135f

    /** Dynamic Wilayahku size expanding smoothly with House Level (Lv.1 = 2200x1600 -> Lv.12 = 4840x3580). */
    fun widthForHouseLevel(houseLevel: Int): Float =
        WIDTH + ((houseLevel.coerceIn(1, 12) - 1) * 240f)

    fun heightForHouseLevel(houseLevel: Int): Float =
        HEIGHT + ((houseLevel.coerceIn(1, 12) - 1) * 180f)

    fun exitGateY(houseLevel: Int): Float =
        heightForHouseLevel(houseLevel) - 115f

    fun spawnY(houseLevel: Int): Float =
        exitGateY(houseLevel) - 135f

    fun penHalfW(penType: String): Float = when (penType) {
        "sheep" -> 245f
        "cow" -> 225f
        "pigeon" -> 86f
        else -> PEN_HALF_W
    }

    fun penHalfH(penType: String): Float = when (penType) {
        "sheep" -> 165f
        "cow" -> 150f
        "pigeon" -> 76f
        else -> PEN_HALF_H
    }

    fun penBuildingPos(pen: com.example.data.PlacedPasturePen): Pair<Float, Float> {
        if (pen.penType == "pigeon") return pen.x to (pen.y + 40f)
        val halfW = penHalfW(pen.penType)
        val halfH = penHalfH(pen.penType)
        val bx = when (pen.penType) {
            "sheep" -> pen.x - halfW + 126f
            "cow" -> pen.x - halfW + 120f
            "rabbit" -> pen.x - halfW + 114f
            else -> pen.x - halfW + 98f
        }
        val by = when (pen.penType) {
            "sheep" -> pen.y - halfH + 154f
            "cow" -> pen.y - halfH + 152f
            "rabbit" -> pen.y - halfH + 140f
            else -> pen.y - halfH + 116f
        }
        return bx to by
    }

    fun penBuildingHeight(penType: String): Float = when (penType) {
        "pigeon" -> 178f
        "cow" -> 174f
        "sheep" -> 168f
        "rabbit" -> 158f
        else -> 152f
    }

    /** World coordinates of the harvest icon / SIAP! / timer badge right above the coop roof. */
    fun penRoofBadgePos(pen: com.example.data.PlacedPasturePen): Pair<Float, Float> {
        val (bx, by) = penBuildingPos(pen)
        val h = penBuildingHeight(pen.penType)
        return bx to (by - h - 18f)
    }
    const val PLOT_HALF_SIZE = 40f
    const val FARM_GRID_SIZE = 80f
}

object HouseInteriorBounds {
    const val WIDTH = 1600f
    const val HEIGHT = 900f
    const val GRID_SIZE = 80f
    const val FLOOR_LEFT = 36f
    const val FLOOR_RIGHT = 1564f
    const val FLOOR_TOP = 228f
    const val FLOOR_BOTTOM = 868f
    const val EXIT_DOOR_X = 560f
    const val EXIT_DOOR_Y = 258f
    const val SPAWN_X = 560f
    const val SPAWN_Y = 340f

    fun snapToGrid(rawX: Float, rawY: Float): Pair<Float, Float> {
        // Flush to all 4 walls & corners (left=40, right=1560, top-wall=236, bottom=856)
        val gx = (kotlin.math.floor(rawX / GRID_SIZE) * GRID_SIZE + GRID_SIZE / 2f)
            .coerceIn(40f, 1560f)
        val row = kotlin.math.floor((rawY - 196f) / GRID_SIZE)
        val gy = (row * GRID_SIZE + 236f).coerceIn(236f, 856f)
        return gx to gy
    }

    fun isNearExitDoor(gx: Float, gy: Float): Boolean =
        kotlin.math.abs(gx - EXIT_DOOR_X) <= 75f && gy <= 300f

    fun furnitureTargetHeight(itemId: String): Float = when (itemId) {
        "furn_rug" -> 118f
        "furn_bed_royal" -> 132f
        "furn_bed_single" -> 122f
        "furn_fireplace" -> 134f
        "furn_clock" -> 134f
        "furn_bookshelf", "furn_wardrobe" -> 126f
        "furn_weapon_rack", "furn_alchemy" -> 114f
        "furn_sofa", "furn_stove" -> 108f
        "furn_dining_table", "furn_kitchen_table" -> 102f
        "furn_chest" -> 86f
        "furn_chair", "furn_nightstand" -> 84f
        else -> 96f
    }

    fun rotationLabel(rot: Int): String = when (rot and 3) {
        0 -> "Depan"
        1 -> "Belakang"
        2 -> "Kiri"
        else -> "Kanan"
    }
}

/**
 * Spacious shared multiplayer subterranean Mining Cave ("Gua Tambang").
 * Accessible by ALL players from any Mine Cave Entrance across the continent.
 */
object MiningCaveBounds {
    const val WIDTH = 2400f
    const val HEIGHT = 1700f
    const val FLOOR_LEFT = 155f
    const val FLOOR_RIGHT = 2245f
    const val FLOOR_TOP = 190f
    const val FLOOR_BOTTOM = 1565f
    const val EXIT_X = 1200f
    const val EXIT_Y = 1545f
    const val SPAWN_X = 1200f
    const val SPAWN_Y = 1415f

    val stoneLamps: List<Pair<Float, Float>> = listOf(
        1045f to 1470f,
        1355f to 1470f,
        920f to 1120f,
        1480f to 1120f,
        520f to 1050f,
        1880f to 1050f,
        620f to 640f,
        1780f to 640f,
        1020f to 760f,
        1380f to 760f
    )

    val crystalLamps: List<Pair<Float, Float>> = listOf(
        820f to 340f,
        1580f to 340f,
        1200f to 430f,
        1200f to 245f
    )

    val mineCrates: List<Pair<Float, Float>> = listOf(
        1010f to 1505f,
        1390f to 1505f,
        245f to 1360f,
        2155f to 1360f,
        260f to 480f,
        2140f to 480f
    )
}

enum class ResourceNodeKind {
    PINE_TREE,
    OAK_TREE,
    IRONWOOD_TREE,
    STONE_ROCK,
    IRON_VEIN,
    GOLD_VEIN,
    CRYSTAL_VEIN
}

data class ResourceNode(
    val id: String,
    val kind: ResourceNodeKind,
    val x: Float,
    val y: Float,
    val hp: Int,
    val maxHp: Int,
    val respawnAtMs: Long = 0L,
    val shakeTimer: Float = 0f
) {
    val isTree: Boolean
        get() = kind == ResourceNodeKind.PINE_TREE ||
            kind == ResourceNodeKind.OAK_TREE ||
            kind == ResourceNodeKind.IRONWOOD_TREE

    val isDepleted: Boolean
        get() = hp <= 0

    /**
     * Deterministic 0..11 biome tree variant synchronized across WorldCanvas sprite,
     * tree display label, and chopping drop item. Returns -1 for non-tree nodes.
     */
    val treeVariantIndex: Int
        get() = when (kind) {
            ResourceNodeKind.PINE_TREE -> {
                if (x >= 7500f && y < 1800f) 6 else 2
            }
            ResourceNodeKind.OAK_TREE -> when {
                y >= 4200f -> 8
                x < 3400f && y in 1600f..4400f -> 3
                x >= 3400f && y < 3800f -> 4
                else -> if (((x + y).toInt() % 3) == 0) 1 else 0
            }
            ResourceNodeKind.IRONWOOD_TREE -> when {
                x >= 6000f && y in 2800f..4800f -> 11
                x >= 7200f && y < 2200f -> 7
                x in 3600f..7400f && y >= 4200f -> 10
                x < 3600f && y >= 2400f -> 9
                else -> 5
            }
            else -> -1
        }

    val treeDropItemId: String
        get() = when (treeVariantIndex) {
            0 -> "wood_oak"
            1 -> "wood_apple"
            2 -> "wood"
            3 -> "wood_sakura"
            4 -> "wood_maple"
            5 -> "hardwood"
            6 -> "wood_snow"
            7 -> "wood_ice"
            8 -> "wood_palm"
            9 -> "wood_dead"
            10 -> "wood_mushroom"
            11 -> "wood_ember"
            else -> "wood"
        }

    val label: String
        get() = when (kind) {
            ResourceNodeKind.PINE_TREE,
            ResourceNodeKind.OAK_TREE,
            ResourceNodeKind.IRONWOOD_TREE -> when (treeVariantIndex) {
                0 -> "Pohon Ek"
                1 -> "Pohon Apel"
                2 -> "Pohon Pinus"
                3 -> "Pohon Sakura"
                4 -> "Pohon Maple"
                5 -> "Pohon Lumut Rawa"
                6 -> "Pohon Pinus Salju"
                7 -> "Pohon Kristal Es"
                8 -> "Pohon Palem"
                9 -> "Pohon Kering"
                10 -> "Jamur Raksasa Ungu"
                11 -> "Pohon Bara Vulkanik"
                else -> "Pohon Rimba"
            }
            ResourceNodeKind.STONE_ROCK -> "Batu Granit"
            ResourceNodeKind.IRON_VEIN -> "Urat Bijih Besi"
            ResourceNodeKind.GOLD_VEIN -> "Urat Bijih Emas"
            ResourceNodeKind.CRYSTAL_VEIN -> "Bijih Kristal"
        }
}

data class WorldMonster(
    val id: String,
    val species: MonsterSpecies,
    val homeX: Float,
    val homeY: Float,
    val x: Float,
    val y: Float,
    val patrolTargetX: Float,
    val patrolTargetY: Float,
    val hp: Int,
    val maxHp: Int,
    val facingRight: Boolean = true,
    val facingDir: AnimalFacing = AnimalFacing.DOWN,
    val isMoving: Boolean = false,
    val respawnAtMs: Long = 0L,
    val hitFlashTimer: Float = 0f,
    val attackCooldown: Float = 0f,
    val windupTimer: Float = 0f,
    val attackLungeTimer: Float = 0f
) {
    val isAlive: Boolean get() = hp > 0
}

data class WaypointTarget(
    val label: String,
    val worldX: Float,
    val worldY: Float,
    val colorHex: Long
)

data class FarmPlotCoord(
    val plotIndex: Int,
    val x: Float,
    val y: Float
)

enum class AnimalFacing { UP, DOWN, LEFT, RIGHT }

data class AnimalWorldPos(
    val animalId: String,
    val animalType: String,
    val name: String,
    val x: Float,
    val y: Float,
    val targetX: Float,
    val targetY: Float,
    val facingRight: Boolean = true,
    val facingDir: AnimalFacing = AnimalFacing.RIGHT,
    val isMoving: Boolean = false,
    /** Pigeon state: 0=ground forage/peck, 1=flying roam, 2=fleeing into coop, 3=inside coop (3s timer) */
    val pigeonState: Int = 0,
    val pigeonTimer: Float = 0f,
    val altitude: Float = 0f
)

data class FloatingPopup(
    val id: Long,
    val text: String,
    val worldX: Float,
    val worldY: Float,
    val colorHex: Long,
    val ageSeconds: Float = 0f,
    /** When set, renders as a monster loot drop (item icon popping out on the ground). */
    val iconItemId: String? = null
) {
    val lifetime: Float get() = if (iconItemId != null) LOOT_POPUP_LIFETIME else 1.45f
    companion object { const val LOOT_POPUP_LIFETIME = 2.6f }
}

/**
 * Lightweight 2.5D action particle (wood chips, stone/crystal sparks, water splashes, hit bursts).
 * shape: 0=circle, 1=wood chip rect, 2=spark diamond, 3=water droplet
 */
data class WorldParticle(
    val x: Float,
    val y: Float,
    val vx: Float,
    val vy: Float,
    val size: Float,
    val colorHex: Long,
    val age: Float = 0f,
    val lifetime: Float = 0.55f,
    val gravity: Float = 190f,
    val shape: Int = 0
)

/**
 * Speech/emote bubble floating above local or remote character heads.
 */
data class ActiveEmoteBubble(
    val uid: String,
    val text: String,
    val expiresAtMs: Long
)

data class FishingMinigameState(
    val active: Boolean = false,
    val waitRemainingSec: Float = 0f,
    val totalWaitSec: Float = 5f,
    val cursorPos: Float = 0.5f,
    val cursorDir: Float = 1f,
    val cursorVel: Float = 0f,
    val zoneStart: Float = 0.36f,
    val zoneWidth: Float = 0.28f,
    val zoneDir: Float = 1f,
    val zoneSpeed: Float = 0.14f,
    val zoneChangeTimer: Float = 1.4f,
    val speed: Float = 1.05f,
    val holdProgressSec: Float = 0f,
    val requiredHoldSec: Float = 4.0f,
    val escapeSec: Float = 0f,
    val maxEscapeSec: Float = 7.0f,
    val graceSec: Float = 0.55f,
    val isReeling: Boolean = false,
    val targetFishId: String = "tilapia",
    val castX: Float = WorldBounds.PIER_X,
    val castY: Float = WorldBounds.PIER_Y,
    val lastCaughtFishId: String? = null,
    val lastCastX: Float = WorldBounds.PIER_X,
    val lastCastY: Float = WorldBounds.PIER_Y
) {
    val isWaitingForBite: Boolean get() = active && waitRemainingSec > 0f
    val isInGreenZone: Boolean get() = cursorPos in zoneStart..(zoneStart + zoneWidth)
    val catchProgressFraction: Float get() = (holdProgressSec / requiredHoldSec.coerceAtLeast(0.1f)).coerceIn(0f, 1f)
    val escapeFraction: Float get() = (escapeSec / maxEscapeSec.coerceAtLeast(0.1f)).coerceIn(0f, 1f)
}

sealed interface NearbyTarget {
    val label: String
    val actionVerb: String
    val worldX: Float
    val worldY: Float

    data class Monster(val monster: WorldMonster) : NearbyTarget {
        override val label = "${monster.species.displayName} Lv.${monster.species.level}"
        override val actionVerb = "Serang!"
        override val worldX = monster.x
        override val worldY = monster.y
    }

    data class RaidBoss(
        val raidId: String,
        val bossName: String,
        val currentHp: Long,
        val maxHp: Long,
        override val worldX: Float = WorldBounds.RAID_ARENA_X,
        override val worldY: Float = WorldBounds.RAID_ARENA_Y
    ) : NearbyTarget {
        override val label = "BOS RAID: $bossName"
        override val actionVerb = "SERANG!"
    }

    data class RaidAltar(
        val altarName: String = "Altar Raid Bos",
        val bossId: String? = null,
        override val worldX: Float = WorldBounds.RAID_ALTAR_X,
        override val worldY: Float = WorldBounds.RAID_ALTAR_Y
    ) : NearbyTarget {
        override val label = altarName
        override val actionVerb = "Raid Bos"
    }

    data class TreeNode(val node: ResourceNode) : NearbyTarget {
        override val label = node.label
        override val actionVerb = "Tebang"
        override val worldX = node.x
        override val worldY = node.y
    }

    data class MineNode(val node: ResourceNode) : NearbyTarget {
        override val label = node.label
        override val actionVerb = "Tambang"
        override val worldX = node.x
        override val worldY = node.y
    }

    data class FarmPlot(val plotIndex: Int, val stage: Int, val watered: Boolean, override val worldX: Float, override val worldY: Float) : NearbyTarget {
        override val label = when (stage) {
            0 -> "Lahan Kosong"
            3 -> "Panen Siap!"
            else -> if (watered) "Tumbuh Cepat" else "Tanaman"
        }
        override val actionVerb = when (stage) {
            0 -> "Tanam"
            3 -> "Panen"
            else -> if (watered) "Rawat" else "Siram"
        }
    }

    data class Animal(val animalId: String, val animalName: String, val ready: Boolean, override val worldX: Float, override val worldY: Float) : NearbyTarget {
        override val label = animalName
        override val actionVerb = if (ready) "Ambil Hasil" else "Elus Ternak"
    }

    data class PasturePen(
        val penId: String,
        val penName: String,
        val readyCount: Int,
        override val worldX: Float,
        override val worldY: Float
    ) : NearbyTarget {
        override val label = if (readyCount > 0) "$penName (SIAP ×$readyCount)" else "$penName (Pindah)"
        override val actionVerb = if (readyCount > 0) "Ambil Semua" else "Pindahkan"
    }

    data class FishingPier(
        override val worldX: Float = WorldBounds.PIER_X,
        override val worldY: Float = WorldBounds.PIER_Y,
        val spotLabel: String = "Dermaga Danau"
    ) : NearbyTarget {
        override val label = spotLabel
        override val actionVerb = "Pancing"
    }

    data class HousePortal(val currentLevel: Int, override val worldX: Float = WorldBounds.HOUSE_X, override val worldY: Float = WorldBounds.HOUSE_Y + 60f) : NearbyTarget {
        override val label = "Rumah Lv.$currentLevel"
        override val actionVerb = "Bangun"
    }

    data class MiningCaveEntrance(
        override val worldX: Float,
        override val worldY: Float
    ) : NearbyTarget {
        override val label = "Gua Tambang"
        override val actionVerb = "Masuk Gua"
    }

    data class MiningCaveExit(
        override val worldX: Float = MiningCaveBounds.EXIT_X,
        override val worldY: Float = MiningCaveBounds.EXIT_Y
    ) : NearbyTarget {
        override val label = "Pintu Keluar Gua"
        override val actionVerb = "Keluar Gua"
    }

    data class EstateGate(val unlocked: Boolean, override val worldX: Float = WorldBounds.HOUSE_X, override val worldY: Float = WorldBounds.HOUSE_Y + 60f) : NearbyTarget {
        override val label = if (unlocked) "Gerbang Wilayahku" else "Beli Wilayahku (Lv.10)"
        override val actionVerb = if (unlocked) "Masuk" else "Beli"
    }

    data class EstateExitGate(override val worldX: Float = EstateBounds.EXIT_GATE_X, override val worldY: Float = EstateBounds.EXIT_GATE_Y) : NearbyTarget {
        override val label = "Keluar ke Lembah Agung"
        override val actionVerb = "Keluar"
    }

    data class EstateHouse(val currentLevel: Int, override val worldX: Float = EstateBounds.HOUSE_X, override val worldY: Float = EstateBounds.HOUSE_Y + 60f) : NearbyTarget {
        override val label = "Rumah Lv.$currentLevel"
        override val actionVerb = "Rumah"
    }

    data class HouseExitDoor(
        override val worldX: Float = HouseInteriorBounds.EXIT_DOOR_X,
        override val worldY: Float = HouseInteriorBounds.EXIT_DOOR_Y
    ) : NearbyTarget {
        override val label = "Pintu Keluar ke Wilayahku"
        override val actionVerb = "Keluar"
    }

    data class PlaceHouseFurniture(
        val itemId: String,
        val itemName: String,
        val rotation: Int,
        val canPlace: Boolean,
        override val worldX: Float,
        override val worldY: Float
    ) : NearbyTarget {
        override val label = if (canPlace) {
            "Taruh $itemName (${HouseInteriorBounds.rotationLabel(rotation)})"
        } else {
            "Posisi terhalang / pintu!"
        }
        override val actionVerb = "Taruh"
    }

    data class PlacedHouseFurniture(
        val furnitureId: String,
        val itemId: String,
        val itemName: String,
        override val worldX: Float,
        override val worldY: Float
    ) : NearbyTarget {
        override val label = itemName
        override val actionVerb = "Angkat"
    }

    data class EstateSteward(val npc: NpcDef = GameCatalog.estateNpc) : NearbyTarget {
        override val label = npc.name
        override val actionVerb = "Toko Wilayah"
        override val worldX = npc.worldX
        override val worldY = npc.worldY
    }

    data class PlaceEstateItem(
        val itemId: String,
        val canPlace: Boolean,
        override val worldX: Float,
        override val worldY: Float
    ) : NearbyTarget {
        private val structName: String? = GameCatalog.structureIdFromItemId(itemId)?.let { sid ->
            GameCatalog.structures.firstOrNull { it.id == sid }?.name
        }
        override val label = when {
            !canPlace -> "Area Terhalang!"
            GameCatalog.isPenItem(itemId) -> "Taruh ${GameCatalog.penLabel(GameCatalog.penTypeFromItemId(itemId) ?: "chicken")}"
            structName != null -> "Taruh $structName"
            else -> "Taruh Tanah"
        }
        override val actionVerb = when {
            GameCatalog.isPenItem(itemId) -> "Taruh Kandang"
            structName != null -> "Taruh Bangunan"
            else -> "Taruh Tanah"
        }
    }

    data class EstateStructure(
        val structureId: String,
        val name: String,
        override val worldX: Float,
        override val worldY: Float
    ) : NearbyTarget {
        override val label = if (GameCatalog.isWorkshopStructure(structureId)) name else "$name (Pindah)"
        override val actionVerb = if (GameCatalog.isWorkshopStructure(structureId)) "Olah" else "Pindahkan"
    }

    data class Villager(val npc: NpcDef) : NearbyTarget {
        override val label = npc.name
        override val actionVerb = "Bicara"
        override val worldX = npc.worldX
        override val worldY = npc.worldY
    }

    data class SantaClaus(
        override val worldX: Float = ChristmasEvent.SANTA_X,
        override val worldY: Float = ChristmasEvent.SANTA_Y
    ) : NearbyTarget {
        override val label = "Sinterklas (Event Natal)"
        override val actionVerb = "Tukar Kado"
    }

    data class TradeBoard(override val worldX: Float = WorldBounds.TRADE_BOARD_X, override val worldY: Float = WorldBounds.TRADE_BOARD_Y) : NearbyTarget {
        override val label = "Pasar Trade"
        override val actionVerb = "Trade"
    }

    data class WeaponStall(override val worldX: Float = WorldBounds.WEAPON_STALL_X, override val worldY: Float = WorldBounds.WEAPON_STALL_Y) : NearbyTarget {
        override val label = "Bengkel Senjata"
        override val actionVerb = "Tempa"
    }

    data class SeedStall(override val worldX: Float = WorldBounds.SEED_STALL_X, override val worldY: Float = WorldBounds.SEED_STALL_Y) : NearbyTarget {
        override val label = "Kios Benih ∞"
        override val actionVerb = "Benih"
    }

    data class MagicStall(override val worldX: Float = WorldBounds.MAGIC_STALL_X, override val worldY: Float = WorldBounds.MAGIC_STALL_Y) : NearbyTarget {
        override val label = "Kios Ramuan ∞"
        override val actionVerb = "Ramuan"
    }

    data class WoodWorkshop(override val worldX: Float = WorldBounds.WOOD_WORKSHOP_X, override val worldY: Float = WorldBounds.WOOD_WORKSHOP_Y) : NearbyTarget {
        override val label = "Pondok Tukang Kayu"
        override val actionVerb = "Olah Kayu"
    }

    data class StoneWorkshop(override val worldX: Float = WorldBounds.STONE_WORKSHOP_X, override val worldY: Float = WorldBounds.STONE_WORKSHOP_Y) : NearbyTarget {
        override val label = "Pondok Tukang Batu"
        override val actionVerb = "Olah Batu"
    }

    data class QuestBoard(override val worldX: Float = WorldBounds.QUEST_BOARD_X, override val worldY: Float = WorldBounds.QUEST_BOARD_Y) : NearbyTarget {
        override val label = "Papan Misi"
        override val actionVerb = "Misi"
    }

    data class RankMonument(override val worldX: Float = WorldBounds.RANK_MONUMENT_X, override val worldY: Float = WorldBounds.RANK_MONUMENT_Y) : NearbyTarget {
        override val label = "Tugu Penguasa"
        override val actionVerb = "Peringkat"
    }
}

object WorldLayout {
    val farmPlotCoords: List<FarmPlotCoord> = listOf(
        FarmPlotCoord(0, 310f + WorldBounds.OX, 560f + WorldBounds.OY),
        FarmPlotCoord(1, 415f + WorldBounds.OX, 560f + WorldBounds.OY),
        FarmPlotCoord(2, 520f + WorldBounds.OX, 560f + WorldBounds.OY),
        FarmPlotCoord(3, 625f + WorldBounds.OX, 560f + WorldBounds.OY),
        FarmPlotCoord(4, 310f + WorldBounds.OX, 680f + WorldBounds.OY),
        FarmPlotCoord(5, 415f + WorldBounds.OX, 680f + WorldBounds.OY),
        FarmPlotCoord(6, 520f + WorldBounds.OX, 680f + WorldBounds.OY),
        FarmPlotCoord(7, 625f + WorldBounds.OX, 680f + WorldBounds.OY)
    )

    fun createInitialNodes(): List<ResourceNode> {
        val ox = WorldBounds.OX
        val oy = WorldBounds.OY
        fun sNode(id: String, kind: ResourceNodeKind, x: Float, y: Float, hp: Int) =
            ResourceNode(id, kind, x + ox, y + oy, hp, hp)
        fun wNode(id: String, kind: ResourceNodeKind, x: Float, y: Float, hp: Int) =
            ResourceNode(id, kind, x, y, hp, hp)

        return listOf(
            // === STARTER VALLEY & SHIFTED EAST/SOUTH CONTINENT (shifted by +OX, +OY) ===
            // 1. Hutan Rimba (Starter North-West)
            sNode("t1", ResourceNodeKind.PINE_TREE, 165f, 165f, 8),
            sNode("t2", ResourceNodeKind.PINE_TREE, 340f, 145f, 8),
            sNode("t3", ResourceNodeKind.OAK_TREE, 520f, 175f, 12),
            sNode("t4", ResourceNodeKind.PINE_TREE, 195f, 325f, 8),
            sNode("t5", ResourceNodeKind.OAK_TREE, 410f, 295f, 12),
            sNode("t6", ResourceNodeKind.IRONWOOD_TREE, 610f, 265f, 16),
            sNode("t7", ResourceNodeKind.PINE_TREE, 145f, 460f, 8),
            sNode("t8", ResourceNodeKind.IRONWOOD_TREE, 695f, 155f, 16),
            sNode("t9", ResourceNodeKind.OAK_TREE, 765f, 250f, 12),
            // 2. Pinggiran Barat & Selatan Desa
            sNode("t10", ResourceNodeKind.PINE_TREE, 130f, 640f, 8),
            sNode("t11", ResourceNodeKind.OAK_TREE, 140f, 845f, 12),
            sNode("t12", ResourceNodeKind.PINE_TREE, 145f, 1080f, 8),
            sNode("t13", ResourceNodeKind.OAK_TREE, 180f, 1345f, 12),
            sNode("t14", ResourceNodeKind.PINE_TREE, 465f, 1365f, 8),
            sNode("t15", ResourceNodeKind.OAK_TREE, 710f, 1520f, 12),
            sNode("t16", ResourceNodeKind.PINE_TREE, 1160f, 1665f, 8),
            sNode("t17", ResourceNodeKind.OAK_TREE, 1620f, 1525f, 12),
            // 3. Perbukitan Utara & Sekitar Danau Desa
            sNode("t18", ResourceNodeKind.PINE_TREE, 865f, 150f, 8),
            sNode("t19", ResourceNodeKind.OAK_TREE, 1245f, 155f, 12),
            sNode("t20", ResourceNodeKind.PINE_TREE, 1365f, 440f, 8),
            sNode("t21", ResourceNodeKind.OAK_TREE, 1685f, 645f, 12),
            sNode("t22", ResourceNodeKind.PINE_TREE, 1985f, 675f, 8),
            sNode("t23", ResourceNodeKind.OAK_TREE, 2195f, 945f, 12),

            // 4. Rimba Goblin (East Emerald Woods)
            sNode("ft1", ResourceNodeKind.IRONWOOD_TREE, 2340f, 220f, 16),
            sNode("ft2", ResourceNodeKind.OAK_TREE, 2610f, 195f, 12),
            sNode("ft3", ResourceNodeKind.PINE_TREE, 2940f, 240f, 8),
            sNode("ft4", ResourceNodeKind.IRONWOOD_TREE, 3260f, 250f, 16),
            sNode("ft5", ResourceNodeKind.OAK_TREE, 3780f, 230f, 12),
            sNode("ft6", ResourceNodeKind.PINE_TREE, 4190f, 260f, 8),
            sNode("ft7", ResourceNodeKind.IRONWOOD_TREE, 4560f, 340f, 16),
            sNode("ft8", ResourceNodeKind.OAK_TREE, 2360f, 580f, 12),
            sNode("ft9", ResourceNodeKind.PINE_TREE, 2760f, 540f, 8),
            sNode("ft10", ResourceNodeKind.IRONWOOD_TREE, 3180f, 560f, 16),
            sNode("ft11", ResourceNodeKind.OAK_TREE, 3860f, 550f, 12),
            sNode("ft12", ResourceNodeKind.PINE_TREE, 4390f, 580f, 8),
            sNode("ft13", ResourceNodeKind.IRONWOOD_TREE, 2640f, 1140f, 16),
            sNode("ft14", ResourceNodeKind.OAK_TREE, 3120f, 1260f, 12),
            sNode("ft15", ResourceNodeKind.IRONWOOD_TREE, 3920f, 1180f, 16),
            sNode("ft16", ResourceNodeKind.PINE_TREE, 4440f, 1340f, 8),
            sNode("ft17", ResourceNodeKind.OAK_TREE, 2520f, 1640f, 12),
            sNode("ft18", ResourceNodeKind.IRONWOOD_TREE, 2980f, 1790f, 16),
            sNode("ft19", ResourceNodeKind.OAK_TREE, 4120f, 1760f, 12),
            sNode("ft20", ResourceNodeKind.IRONWOOD_TREE, 4580f, 1890f, 16),

            // 5. Padang Bunga Selatan
            sNode("bt1", ResourceNodeKind.OAK_TREE, 260f, 1620f, 12),
            sNode("bt2", ResourceNodeKind.PINE_TREE, 580f, 1590f, 8),
            sNode("bt3", ResourceNodeKind.OAK_TREE, 940f, 1680f, 12),
            sNode("bt4", ResourceNodeKind.IRONWOOD_TREE, 1520f, 1640f, 16),
            sNode("bt5", ResourceNodeKind.OAK_TREE, 1960f, 1740f, 12),
            sNode("bt6", ResourceNodeKind.PINE_TREE, 240f, 2060f, 8),
            sNode("bt7", ResourceNodeKind.OAK_TREE, 260f, 2680f, 12),
            sNode("bt8", ResourceNodeKind.IRONWOOD_TREE, 690f, 2740f, 16),
            sNode("bt9", ResourceNodeKind.OAK_TREE, 1580f, 2460f, 12),
            sNode("bt10", ResourceNodeKind.PINE_TREE, 1980f, 2620f, 8),
            sNode("bt11", ResourceNodeKind.IRONWOOD_TREE, 1820f, 2920f, 16),

            // 6. Hutan Kabut Kuno
            sNode("mt1", ResourceNodeKind.IRONWOOD_TREE, 2480f, 2420f, 16),
            sNode("mt2", ResourceNodeKind.IRONWOOD_TREE, 2920f, 2360f, 16),
            sNode("mt3", ResourceNodeKind.OAK_TREE, 3840f, 2440f, 12),
            sNode("mt4", ResourceNodeKind.IRONWOOD_TREE, 4380f, 2520f, 16),
            sNode("mt5", ResourceNodeKind.IRONWOOD_TREE, 2620f, 2860f, 16),
            sNode("mt6", ResourceNodeKind.OAK_TREE, 3140f, 2890f, 12),
            sNode("mt7", ResourceNodeKind.IRONWOOD_TREE, 4080f, 2910f, 16),
            sNode("mt8", ResourceNodeKind.IRONWOOD_TREE, 2540f, 3620f, 16),
            sNode("mt9", ResourceNodeKind.OAK_TREE, 3040f, 3780f, 12),
            sNode("mt10", ResourceNodeKind.IRONWOOD_TREE, 3960f, 3680f, 16),
            sNode("mt11", ResourceNodeKind.IRONWOOD_TREE, 4460f, 3840f, 16),
            sNode("mt12", ResourceNodeKind.OAK_TREE, 2760f, 4180f, 12),
            sNode("mt13", ResourceNodeKind.IRONWOOD_TREE, 3840f, 4240f, 16),
            sNode("mt14", ResourceNodeKind.IRONWOOD_TREE, 4420f, 4320f, 16),

            // 7. Dataran Tinggi Kristal & Puncak Salju Abadi
            sNode("nt1", ResourceNodeKind.PINE_TREE, 5380f, 320f, 8),
            sNode("nt2", ResourceNodeKind.PINE_TREE, 5880f, 260f, 8),
            sNode("nt3", ResourceNodeKind.OAK_TREE, 6840f, 340f, 12),
            sNode("nt4", ResourceNodeKind.PINE_TREE, 7620f, 460f, 8),
            sNode("nt5", ResourceNodeKind.PINE_TREE, 8240f, 340f, 8),
            sNode("nt6", ResourceNodeKind.PINE_TREE, 8680f, 280f, 8),
            sNode("nt7", ResourceNodeKind.IRONWOOD_TREE, 9320f, 320f, 16),
            sNode("nt8", ResourceNodeKind.PINE_TREE, 10240f, 420f, 8),
            sNode("nt9", ResourceNodeKind.PINE_TREE, 8320f, 1180f, 8),
            sNode("nt10", ResourceNodeKind.PINE_TREE, 10260f, 1260f, 8),
            sNode("nt11", ResourceNodeKind.IRONWOOD_TREE, 8460f, 1920f, 16),
            sNode("nt12", ResourceNodeKind.PINE_TREE, 9620f, 1960f, 8),
            sNode("nt13", ResourceNodeKind.PINE_TREE, 10340f, 2060f, 8),

            // 8. Sabana Emas & Oasis Surya
            sNode("st1", ResourceNodeKind.OAK_TREE, 5420f, 2640f, 12),
            sNode("st2", ResourceNodeKind.IRONWOOD_TREE, 6140f, 3360f, 16),
            sNode("st3", ResourceNodeKind.IRONWOOD_TREE, 6840f, 3380f, 16),
            sNode("st4", ResourceNodeKind.OAK_TREE, 6220f, 3780f, 12),
            sNode("st5", ResourceNodeKind.IRONWOOD_TREE, 6780f, 3820f, 16),
            sNode("st6", ResourceNodeKind.OAK_TREE, 5580f, 4120f, 12),
            sNode("st7", ResourceNodeKind.OAK_TREE, 7120f, 4180f, 12),

            // 9. Reruntuhan Golem, Pantai Zamrud & Rawa Aether
            sNode("zt1", ResourceNodeKind.OAK_TREE, 340f, 3620f, 12),
            sNode("zt2", ResourceNodeKind.IRONWOOD_TREE, 780f, 4880f, 16),
            sNode("zt3", ResourceNodeKind.OAK_TREE, 2480f, 4860f, 12),
            sNode("zt4", ResourceNodeKind.IRONWOOD_TREE, 480f, 5620f, 16),
            sNode("zt5", ResourceNodeKind.OAK_TREE, 1020f, 5780f, 12),
            sNode("zt6", ResourceNodeKind.IRONWOOD_TREE, 1380f, 6220f, 16),
            sNode("zt7", ResourceNodeKind.OAK_TREE, 2360f, 6160f, 12),
            sNode("zt8", ResourceNodeKind.IRONWOOD_TREE, 2940f, 6120f, 16),
            sNode("zt9", ResourceNodeKind.OAK_TREE, 3540f, 5780f, 12),
            sNode("zt10", ResourceNodeKind.IRONWOOD_TREE, 4420f, 5360f, 16),
            sNode("zt11", ResourceNodeKind.IRONWOOD_TREE, 5140f, 6460f, 16),
            sNode("zt12", ResourceNodeKind.IRONWOOD_TREE, 6360f, 6540f, 16),
            sNode("zt13", ResourceNodeKind.OAK_TREE, 6940f, 5340f, 12),

            // === NEW WEST EXPANSION TREES (Taman Sakura Barat, Hutan Purba Barat, Teluk Senja) ===
            wNode("wt1", ResourceNodeKind.OAK_TREE, 2920f, 2660f, 12),
            wNode("wt2", ResourceNodeKind.OAK_TREE, 2560f, 2720f, 12),
            wNode("wt3", ResourceNodeKind.IRONWOOD_TREE, 2140f, 2680f, 16),
            wNode("wt4", ResourceNodeKind.OAK_TREE, 2860f, 3680f, 12),
            wNode("wt5", ResourceNodeKind.OAK_TREE, 2340f, 3840f, 12),
            wNode("wt6", ResourceNodeKind.PINE_TREE, 2060f, 4220f, 8),
            wNode("wt7", ResourceNodeKind.IRONWOOD_TREE, 1380f, 2740f, 16),
            wNode("wt8", ResourceNodeKind.PINE_TREE, 960f, 2680f, 8),
            wNode("wt9", ResourceNodeKind.IRONWOOD_TREE, 520f, 2920f, 16),
            wNode("wt10", ResourceNodeKind.OAK_TREE, 1280f, 3560f, 12),
            wNode("wt11", ResourceNodeKind.IRONWOOD_TREE, 480f, 3780f, 16),
            wNode("wt12", ResourceNodeKind.PINE_TREE, 1180f, 4340f, 8),
            wNode("wt13", ResourceNodeKind.IRONWOOD_TREE, 640f, 4640f, 16),
            wNode("wt14", ResourceNodeKind.OAK_TREE, 1460f, 5040f, 12),
            wNode("wt15", ResourceNodeKind.IRONWOOD_TREE, 860f, 5280f, 16),
            wNode("wt16", ResourceNodeKind.OAK_TREE, 2420f, 5120f, 12),
            wNode("wt17", ResourceNodeKind.IRONWOOD_TREE, 540f, 8180f, 16),
            wNode("wt18", ResourceNodeKind.OAK_TREE, 1120f, 8240f, 12),
            wNode("wt19", ResourceNodeKind.IRONWOOD_TREE, 1980f, 8420f, 16),
            wNode("wt20", ResourceNodeKind.OAK_TREE, 2780f, 8220f, 12),

            // === NEW NORTH EXPANSION TREES (Hutan Pinus Utara, Bukit Kincir, Hutan Salju, Gletser) ===
            wNode("ntx1", ResourceNodeKind.PINE_TREE, 480f, 460f, 8),
            wNode("ntx2", ResourceNodeKind.PINE_TREE, 980f, 520f, 8),
            wNode("ntx3", ResourceNodeKind.IRONWOOD_TREE, 1520f, 480f, 16),
            wNode("ntx4", ResourceNodeKind.PINE_TREE, 2420f, 560f, 8),
            wNode("ntx5", ResourceNodeKind.OAK_TREE, 2860f, 760f, 12),
            wNode("ntx6", ResourceNodeKind.PINE_TREE, 540f, 1480f, 8),
            wNode("ntx7", ResourceNodeKind.IRONWOOD_TREE, 1120f, 1680f, 16),
            wNode("ntx8", ResourceNodeKind.PINE_TREE, 2280f, 1780f, 8),
            wNode("ntx9", ResourceNodeKind.OAK_TREE, 2880f, 1960f, 12),
            wNode("ntx10", ResourceNodeKind.OAK_TREE, 3520f, 1720f, 12),
            wNode("ntx11", ResourceNodeKind.OAK_TREE, 3720f, 2080f, 12),
            wNode("ntx12", ResourceNodeKind.OAK_TREE, 4880f, 1760f, 12),
            wNode("ntx13", ResourceNodeKind.PINE_TREE, 5320f, 1460f, 8),
            wNode("ntx14", ResourceNodeKind.PINE_TREE, 6120f, 640f, 8),
            wNode("ntx15", ResourceNodeKind.IRONWOOD_TREE, 6780f, 880f, 16),
            wNode("ntx16", ResourceNodeKind.PINE_TREE, 7420f, 580f, 8),
            wNode("ntx17", ResourceNodeKind.PINE_TREE, 6460f, 1820f, 8),
            wNode("ntx18", ResourceNodeKind.IRONWOOD_TREE, 7360f, 1780f, 16),
            wNode("ntx19", ResourceNodeKind.PINE_TREE, 8860f, 680f, 8),
            wNode("ntx20", ResourceNodeKind.PINE_TREE, 9840f, 580f, 8),
            wNode("ntx21", ResourceNodeKind.PINE_TREE, 10860f, 740f, 8),
            wNode("ntx22", ResourceNodeKind.PINE_TREE, 13180f, 780f, 8),
            wNode("ntx23", ResourceNodeKind.PINE_TREE, 12960f, 1840f, 8),

            // === BATU & URAT TAMBANG (Starter + Shifted East/South + New West/North) ===
            // 1. Tebing Kristal Starter
            sNode("m1", ResourceNodeKind.STONE_ROCK, 1465f, 195f, 8),
            sNode("m2", ResourceNodeKind.STONE_ROCK, 1615f, 165f, 8),
            sNode("m3", ResourceNodeKind.IRON_VEIN, 1920f, 180f, 12),
            sNode("m4", ResourceNodeKind.STONE_ROCK, 1525f, 345f, 8),
            sNode("m5", ResourceNodeKind.IRON_VEIN, 1715f, 330f, 12),
            sNode("m6", ResourceNodeKind.GOLD_VEIN, 1945f, 320f, 16),
            sNode("m7", ResourceNodeKind.GOLD_VEIN, 2120f, 225f, 16),
            sNode("m8", ResourceNodeKind.CRYSTAL_VEIN, 2065f, 435f, 22),
            sNode("m9", ResourceNodeKind.CRYSTAL_VEIN, 1795f, 485f, 22),
            // 2. Batu Pinggiran Desa
            sNode("m10", ResourceNodeKind.STONE_ROCK, 280f, 430f, 8),
            sNode("m11", ResourceNodeKind.IRON_VEIN, 515f, 385f, 12),
            sNode("m12", ResourceNodeKind.STONE_ROCK, 140f, 1220f, 8),
            sNode("m13", ResourceNodeKind.IRON_VEIN, 690f, 1470f, 12),
            sNode("m14", ResourceNodeKind.STONE_ROCK, 1345f, 1690f, 8),
            sNode("m15", ResourceNodeKind.IRON_VEIN, 1640f, 1365f, 12),
            // 3. Rimba Goblin & Padang Bunga Selatan
            sNode("fm1", ResourceNodeKind.STONE_ROCK, 2280f, 415f, 8),
            sNode("fm2", ResourceNodeKind.IRON_VEIN, 2680f, 365f, 12),
            sNode("fm3", ResourceNodeKind.GOLD_VEIN, 3620f, 380f, 16),
            sNode("fm4", ResourceNodeKind.IRON_VEIN, 4380f, 440f, 12),
            sNode("fm5", ResourceNodeKind.GOLD_VEIN, 2760f, 1420f, 16),
            sNode("fm6", ResourceNodeKind.IRON_VEIN, 3860f, 1520f, 12),
            sNode("fm7", ResourceNodeKind.STONE_ROCK, 420f, 1880f, 8),
            sNode("fm8", ResourceNodeKind.IRON_VEIN, 1660f, 1980f, 12),
            sNode("fm9", ResourceNodeKind.GOLD_VEIN, 980f, 2780f, 16),
            // 4. Dataran Tinggi Kristal
            sNode("cm1", ResourceNodeKind.IRON_VEIN, 5480f, 520f, 12),
            sNode("cm2", ResourceNodeKind.GOLD_VEIN, 5940f, 460f, 16),
            sNode("cm3", ResourceNodeKind.CRYSTAL_VEIN, 6420f, 380f, 22),
            sNode("cm4", ResourceNodeKind.CRYSTAL_VEIN, 6960f, 540f, 22),
            sNode("cm5", ResourceNodeKind.GOLD_VEIN, 7560f, 620f, 16),
            sNode("cm6", ResourceNodeKind.CRYSTAL_VEIN, 5620f, 1180f, 22),
            sNode("cm7", ResourceNodeKind.CRYSTAL_VEIN, 7020f, 1180f, 22),
            sNode("cm8", ResourceNodeKind.GOLD_VEIN, 5540f, 1780f, 16),
            sNode("cm9", ResourceNodeKind.CRYSTAL_VEIN, 5680f, 1960f, 22),
            sNode("cm10", ResourceNodeKind.CRYSTAL_VEIN, 6860f, 1880f, 22),
            sNode("cm11", ResourceNodeKind.GOLD_VEIN, 7620f, 1720f, 16),
            // 5. Puncak Salju Abadi
            sNode("sm1", ResourceNodeKind.STONE_ROCK, 8260f, 580f, 8),
            sNode("sm2", ResourceNodeKind.GOLD_VEIN, 8940f, 480f, 16),
            sNode("sm3", ResourceNodeKind.CRYSTAL_VEIN, 9760f, 440f, 22),
            sNode("sm4", ResourceNodeKind.CRYSTAL_VEIN, 10420f, 780f, 22),
            sNode("sm5", ResourceNodeKind.GOLD_VEIN, 8420f, 1540f, 16),
            sNode("sm6", ResourceNodeKind.CRYSTAL_VEIN, 9380f, 1680f, 22),
            sNode("sm7", ResourceNodeKind.CRYSTAL_VEIN, 10180f, 1620f, 22),
            sNode("sm8", ResourceNodeKind.GOLD_VEIN, 9880f, 2240f, 16),
            // 6. Sabana Emas & Ngarai Obsidian
            sNode("om1", ResourceNodeKind.GOLD_VEIN, 5480f, 2940f, 16),
            sNode("om2", ResourceNodeKind.IRON_VEIN, 6080f, 2660f, 12),
            sNode("om3", ResourceNodeKind.GOLD_VEIN, 7060f, 2680f, 16),
            sNode("om4", ResourceNodeKind.GOLD_VEIN, 5680f, 3760f, 16),
            sNode("om5", ResourceNodeKind.CRYSTAL_VEIN, 7180f, 3840f, 22),
            sNode("om6", ResourceNodeKind.IRON_VEIN, 8240f, 2860f, 12),
            sNode("om7", ResourceNodeKind.GOLD_VEIN, 8680f, 2760f, 16),
            sNode("om8", ResourceNodeKind.CRYSTAL_VEIN, 9860f, 2880f, 22),
            sNode("om9", ResourceNodeKind.GOLD_VEIN, 10320f, 3440f, 16),
            sNode("om10", ResourceNodeKind.CRYSTAL_VEIN, 8420f, 4180f, 22),
            sNode("om11", ResourceNodeKind.CRYSTAL_VEIN, 9840f, 4620f, 22),
            // 7. Reruntuhan Golem, Pantai Zamrud, Rawa Aether & Kawah Naga
            sNode("rm1", ResourceNodeKind.STONE_ROCK, 460f, 3420f, 8),
            sNode("rm2", ResourceNodeKind.IRON_VEIN, 880f, 3680f, 12),
            sNode("rm3", ResourceNodeKind.GOLD_VEIN, 1520f, 3560f, 16),
            sNode("rm4", ResourceNodeKind.CRYSTAL_VEIN, 2280f, 3820f, 22),
            sNode("rm5", ResourceNodeKind.GOLD_VEIN, 620f, 4460f, 16),
            sNode("rm6", ResourceNodeKind.CRYSTAL_VEIN, 1460f, 4940f, 22),
            sNode("rm7", ResourceNodeKind.GOLD_VEIN, 2820f, 4680f, 16),
            sNode("rm8", ResourceNodeKind.STONE_ROCK, 640f, 6180f, 8),
            sNode("rm9", ResourceNodeKind.GOLD_VEIN, 3340f, 6260f, 16),
            sNode("rm10", ResourceNodeKind.CRYSTAL_VEIN, 4680f, 5240f, 22),
            sNode("rm11", ResourceNodeKind.CRYSTAL_VEIN, 5620f, 5180f, 22),
            sNode("rm12", ResourceNodeKind.GOLD_VEIN, 6580f, 5160f, 16),
            sNode("rm13", ResourceNodeKind.CRYSTAL_VEIN, 4560f, 6520f, 22),
            sNode("rm14", ResourceNodeKind.CRYSTAL_VEIN, 5940f, 6680f, 22),
            sNode("rm15", ResourceNodeKind.GOLD_VEIN, 7820f, 5140f, 16),
            sNode("rm16", ResourceNodeKind.CRYSTAL_VEIN, 8320f, 5240f, 22),
            sNode("rm17", ResourceNodeKind.CRYSTAL_VEIN, 10220f, 5280f, 22),
            sNode("rm18", ResourceNodeKind.GOLD_VEIN, 7960f, 6680f, 16),
            sNode("rm19", ResourceNodeKind.CRYSTAL_VEIN, 9160f, 6820f, 22),
            sNode("rm20", ResourceNodeKind.CRYSTAL_VEIN, 10340f, 6540f, 22),

            // === NEW WEST & NORTH ORE VEINS (Tambang Emas Purba, Hutan Barat, Reruntuhan Barat, Gletser Utara) ===
            wNode("wm1", ResourceNodeKind.STONE_ROCK, 1080f, 3080f, 8),
            wNode("wm2", ResourceNodeKind.IRON_VEIN, 680f, 3420f, 12),
            wNode("wm3", ResourceNodeKind.GOLD_VEIN, 440f, 4340f, 16),
            wNode("wm4", ResourceNodeKind.IRON_VEIN, 960f, 6080f, 12),
            wNode("wm5", ResourceNodeKind.GOLD_VEIN, 1680f, 6460f, 16),
            wNode("wm6", ResourceNodeKind.CRYSTAL_VEIN, 2420f, 6920f, 22),
            wNode("wm7", ResourceNodeKind.GOLD_VEIN, 740f, 7040f, 16),
            wNode("wm8", ResourceNodeKind.STONE_ROCK, 880f, 8580f, 8),
            // Tambang Emas Purba (Far North Quarry)
            wNode("nm1", ResourceNodeKind.IRON_VEIN, 3640f, 440f, 12),
            wNode("nm2", ResourceNodeKind.GOLD_VEIN, 3980f, 360f, 16),
            wNode("nm3", ResourceNodeKind.GOLD_VEIN, 4420f, 320f, 16),
            wNode("nm4", ResourceNodeKind.CRYSTAL_VEIN, 4880f, 420f, 22),
            wNode("nm5", ResourceNodeKind.GOLD_VEIN, 5320f, 540f, 16),
            wNode("nm6", ResourceNodeKind.CRYSTAL_VEIN, 4120f, 820f, 22),
            wNode("nm7", ResourceNodeKind.GOLD_VEIN, 4960f, 860f, 16),
            wNode("nm8", ResourceNodeKind.IRON_VEIN, 3480f, 840f, 12),
            // Hutan Pinus Utara & Gletser Utara Agung
            wNode("nm9", ResourceNodeKind.IRON_VEIN, 820f, 940f, 12),
            wNode("nm10", ResourceNodeKind.GOLD_VEIN, 2360f, 980f, 16),
            wNode("nm11", ResourceNodeKind.CRYSTAL_VEIN, 9380f, 880f, 22),
            wNode("nm12", ResourceNodeKind.CRYSTAL_VEIN, 10680f, 540f, 22),
            wNode("nm13", ResourceNodeKind.GOLD_VEIN, 11380f, 480f, 16),
            wNode("nm14", ResourceNodeKind.CRYSTAL_VEIN, 12820f, 620f, 22),
            wNode("nm15", ResourceNodeKind.CRYSTAL_VEIN, 12640f, 1820f, 22),

            // === CLUSTERED TREE GROVES (Off-road wilderness groves, existing nodes untouched) ===
            // Cluster T1: Rumpun Pinus Barat Laut
            wNode("ct1_1", ResourceNodeKind.PINE_TREE, 1180f, 1540f, 8),
            wNode("ct1_2", ResourceNodeKind.PINE_TREE, 1300f, 1510f, 8),
            wNode("ct1_3", ResourceNodeKind.PINE_TREE, 1420f, 1560f, 8),
            wNode("ct1_4", ResourceNodeKind.PINE_TREE, 1240f, 1660f, 8),
            wNode("ct1_5", ResourceNodeKind.PINE_TREE, 1370f, 1690f, 8),
            // Cluster T2: Rumpun Ek Hutan Barat
            wNode("ct2_1", ResourceNodeKind.OAK_TREE, 1640f, 4140f, 12),
            wNode("ct2_2", ResourceNodeKind.OAK_TREE, 1760f, 4110f, 12),
            wNode("ct2_3", ResourceNodeKind.OAK_TREE, 1880f, 4160f, 12),
            wNode("ct2_4", ResourceNodeKind.OAK_TREE, 1700f, 4260f, 12),
            wNode("ct2_5", ResourceNodeKind.OAK_TREE, 1830f, 4290f, 12),
            // Cluster T3: Rumpun Kayu Besi Selatan
            wNode("ct3_1", ResourceNodeKind.IRONWOOD_TREE, 5640f, 5840f, 16),
            wNode("ct3_2", ResourceNodeKind.IRONWOOD_TREE, 5760f, 5810f, 16),
            wNode("ct3_3", ResourceNodeKind.IRONWOOD_TREE, 5880f, 5860f, 16),
            wNode("ct3_4", ResourceNodeKind.IRONWOOD_TREE, 5700f, 5960f, 16),
            wNode("ct3_5", ResourceNodeKind.IRONWOOD_TREE, 5830f, 5990f, 16),
            // Cluster T4: Rumpun Pinus Timur Laut
            wNode("ct4_1", ResourceNodeKind.PINE_TREE, 9440f, 1440f, 8),
            wNode("ct4_2", ResourceNodeKind.PINE_TREE, 9560f, 1410f, 8),
            wNode("ct4_3", ResourceNodeKind.PINE_TREE, 9680f, 1450f, 8),
            wNode("ct4_4", ResourceNodeKind.PINE_TREE, 9480f, 1560f, 8),
            wNode("ct4_5", ResourceNodeKind.PINE_TREE, 9600f, 1580f, 8),
            wNode("ct4_6", ResourceNodeKind.PINE_TREE, 9720f, 1560f, 8),
            // Cluster T5: Rumpun Ek Sabana Tenggara
            wNode("ct5_1", ResourceNodeKind.OAK_TREE, 7440f, 4540f, 12),
            wNode("ct5_2", ResourceNodeKind.OAK_TREE, 7560f, 4510f, 12),
            wNode("ct5_3", ResourceNodeKind.OAK_TREE, 7680f, 4560f, 12),
            wNode("ct5_4", ResourceNodeKind.OAK_TREE, 7500f, 4660f, 12),
            wNode("ct5_5", ResourceNodeKind.OAK_TREE, 7630f, 4690f, 12),

            // === CLUSTERED MINING ROCK & ORE VEINS (Off-road mineral fields, existing nodes untouched) ===
            // Cluster M1: Klaster Batu & Besi Bukit Barat
            wNode("cm1_1", ResourceNodeKind.STONE_ROCK, 1240f, 3740f, 8),
            wNode("cm1_2", ResourceNodeKind.STONE_ROCK, 1360f, 3710f, 8),
            wNode("cm1_3", ResourceNodeKind.IRON_VEIN, 1480f, 3760f, 12),
            wNode("cm1_4", ResourceNodeKind.STONE_ROCK, 1300f, 3860f, 8),
            wNode("cm1_5", ResourceNodeKind.IRON_VEIN, 1430f, 3880f, 12),
            // Cluster M2: Klaster Tambang Batu & Besi Utara
            wNode("cm2_1", ResourceNodeKind.STONE_ROCK, 5660f, 1240f, 8),
            wNode("cm2_2", ResourceNodeKind.IRON_VEIN, 5780f, 1210f, 12),
            wNode("cm2_3", ResourceNodeKind.STONE_ROCK, 5900f, 1260f, 8),
            wNode("cm2_4", ResourceNodeKind.IRON_VEIN, 5720f, 1360f, 12),
            wNode("cm2_5", ResourceNodeKind.IRON_VEIN, 5850f, 1380f, 12),
            // Cluster M3: Klaster Bijih Emas Tambang Purba
            wNode("cm3_1", ResourceNodeKind.IRON_VEIN, 4560f, 580f, 12),
            wNode("cm3_2", ResourceNodeKind.GOLD_VEIN, 4680f, 550f, 16),
            wNode("cm3_3", ResourceNodeKind.GOLD_VEIN, 4800f, 600f, 16),
            wNode("cm3_4", ResourceNodeKind.GOLD_VEIN, 4620f, 700f, 16),
            wNode("cm3_5", ResourceNodeKind.IRON_VEIN, 4750f, 720f, 12),
            // Cluster M4: Klaster Kristal & Emas Gletser Timur
            wNode("cm4_1", ResourceNodeKind.GOLD_VEIN, 11660f, 1140f, 16),
            wNode("cm4_2", ResourceNodeKind.CRYSTAL_VEIN, 11780f, 1110f, 22),
            wNode("cm4_3", ResourceNodeKind.CRYSTAL_VEIN, 11900f, 1150f, 22),
            wNode("cm4_4", ResourceNodeKind.GOLD_VEIN, 11700f, 1260f, 16),
            wNode("cm4_5", ResourceNodeKind.CRYSTAL_VEIN, 11820f, 1280f, 22),
            wNode("cm4_6", ResourceNodeKind.CRYSTAL_VEIN, 11940f, 1260f, 22),
            // Cluster M5: Klaster Batu, Emas & Kristal Reruntuhan Selatan
            wNode("cm5_1", ResourceNodeKind.STONE_ROCK, 2700f, 7440f, 8),
            wNode("cm5_2", ResourceNodeKind.GOLD_VEIN, 2820f, 7410f, 16),
            wNode("cm5_3", ResourceNodeKind.CRYSTAL_VEIN, 2940f, 7460f, 22),
            wNode("cm5_4", ResourceNodeKind.STONE_ROCK, 2760f, 7560f, 8),
            wNode("cm5_5", ResourceNodeKind.GOLD_VEIN, 2890f, 7590f, 16)
        )
    }

    fun createInitialMonsters(): List<WorldMonster> {
        val ox = WorldBounds.OX
        val oy = WorldBounds.OY
        fun spawnAbs(id: String, sp: MonsterSpecies, x: Float, y: Float) = WorldMonster(
            id = id,
            species = sp,
            homeX = x,
            homeY = y,
            x = x,
            y = y,
            patrolTargetX = x,
            patrolTargetY = y,
            hp = sp.maxHp,
            maxHp = sp.maxHp
        )
        fun spawn(id: String, sp: MonsterSpecies, x: Float, y: Float) =
            spawnAbs(id, sp, x + ox, y + oy)

        return listOf(
            // === NEW WEST EXPANSION MONSTERS (Hutan Purba Barat & Reruntuhan Barat) ===
            spawnAbs("mon_west_slime_1", MonsterSpecies.FOREST_SLIME, 1240f, 2980f),
            spawnAbs("mon_west_slime_2", MonsterSpecies.FOREST_SLIME, 820f, 3360f),
            spawnAbs("mon_west_gob_1", MonsterSpecies.GOBLIN_RAIDER, 1080f, 3920f),
            spawnAbs("mon_west_gob_2", MonsterSpecies.GOBLIN_RAIDER, 580f, 4180f),
            spawnAbs("mon_west_wolf_1", MonsterSpecies.SHADOW_WOLF, 1280f, 4760f),
            spawnAbs("mon_west_wolf_2", MonsterSpecies.SHADOW_WOLF, 680f, 5020f),
            spawnAbs("mon_wruin_skel_1", MonsterSpecies.ANCIENT_SKELETON, 1120f, 6280f),
            spawnAbs("mon_wruin_skel_2", MonsterSpecies.ANCIENT_SKELETON, 2240f, 6460f),
            spawnAbs("mon_wruin_golem_1", MonsterSpecies.STONE_GOLEM, 1620f, 7020f),
            spawnAbs("mon_wruin_golem_2", MonsterSpecies.STONE_GOLEM, 2680f, 7180f),

            // === NEW NORTH EXPANSION MONSTERS (Hutan Pinus, Tambang Emas, Hutan Salju, Gletser Utara) ===
            spawnAbs("mon_npine_gob_1", MonsterSpecies.GOBLIN_RAIDER, 940f, 920f),
            spawnAbs("mon_npine_gob_2", MonsterSpecies.GOBLIN_RAIDER, 2240f, 880f),
            spawnAbs("mon_npine_wolf_1", MonsterSpecies.SHADOW_WOLF, 1160f, 1540f),
            spawnAbs("mon_npine_wolf_2", MonsterSpecies.SHADOW_WOLF, 2480f, 1520f),
            spawnAbs("mon_ngold_skel_1", MonsterSpecies.ANCIENT_SKELETON, 3860f, 640f),
            spawnAbs("mon_ngold_skel_2", MonsterSpecies.ANCIENT_SKELETON, 5140f, 620f),
            spawnAbs("mon_ngold_golem_1", MonsterSpecies.STONE_GOLEM, 4480f, 420f),
            spawnAbs("mon_nsnow_wolf_1", MonsterSpecies.SHADOW_WOLF, 6480f, 940f),
            spawnAbs("mon_nsnow_skel_1", MonsterSpecies.ANCIENT_SKELETON, 7280f, 1460f),
            spawnAbs("mon_nglac_golem_1", MonsterSpecies.STONE_GOLEM, 9820f, 1080f),
            spawnAbs("mon_nglac_golem_2", MonsterSpecies.STONE_GOLEM, 11180f, 880f),
            spawnAbs("mon_nglac_wyv_1", MonsterSpecies.FLAME_WYVERN, 12840f, 1120f),
            spawnAbs("mon_nglac_wyv_2", MonsterSpecies.FLAME_WYVERN, 10680f, 1780f),

            // === EXISTING CONTINENT MONSTERS (shifted by +OX, +OY) ===
            // 1. Rimba Goblin (East Emerald Woods — Lv.1 to Lv.5)
            spawn("mon_slime_1", MonsterSpecies.FOREST_SLIME, 2520f, 460f),
            spawn("mon_slime_2", MonsterSpecies.FOREST_SLIME, 2680f, 960f),
            spawn("mon_slime_3", MonsterSpecies.FOREST_SLIME, 2940f, 380f),
            spawn("mon_slime_4", MonsterSpecies.FOREST_SLIME, 3180f, 1480f),
            spawn("mon_goblin_1", MonsterSpecies.GOBLIN_RAIDER, 3140f, 640f),
            spawn("mon_goblin_2", MonsterSpecies.GOBLIN_RAIDER, 3680f, 480f),
            spawn("mon_goblin_3", MonsterSpecies.GOBLIN_RAIDER, 3820f, 1060f),
            spawn("mon_goblin_4", MonsterSpecies.GOBLIN_RAIDER, 4260f, 1480f),
            spawn("mon_wolf_1", MonsterSpecies.SHADOW_WOLF, 4280f, 520f),
            spawn("mon_wolf_2", MonsterSpecies.SHADOW_WOLF, 4520f, 1120f),
            spawn("mon_wolf_3", MonsterSpecies.SHADOW_WOLF, 3660f, 1840f),

            // 2. Hutan Kabut Kuno (Ancient Misty Banyan Woods — Lv.3 to Lv.6)
            spawn("mon_mist_slime_1", MonsterSpecies.FOREST_SLIME, 2620f, 2560f),
            spawn("mon_mist_gob_1", MonsterSpecies.GOBLIN_RAIDER, 3040f, 2680f),
            spawn("mon_mist_gob_2", MonsterSpecies.GOBLIN_RAIDER, 4080f, 2640f),
            spawn("mon_mist_wolf_1", MonsterSpecies.SHADOW_WOLF, 2740f, 3520f),
            spawn("mon_mist_wolf_2", MonsterSpecies.SHADOW_WOLF, 3780f, 3580f),
            spawn("mon_mist_wolf_3", MonsterSpecies.SHADOW_WOLF, 4340f, 3460f),
            spawn("mon_mist_skel_1", MonsterSpecies.ANCIENT_SKELETON, 3120f, 4120f),
            spawn("mon_mist_skel_2", MonsterSpecies.ANCIENT_SKELETON, 4160f, 4140f),

            // 3. Dataran Tinggi Kristal (Crystal Highlands — Lv.5 to Lv.8)
            spawn("mon_crys_wolf_1", MonsterSpecies.SHADOW_WOLF, 5580f, 560f),
            spawn("mon_crys_wolf_2", MonsterSpecies.SHADOW_WOLF, 7180f, 540f),
            spawn("mon_crys_skel_1", MonsterSpecies.ANCIENT_SKELETON, 5740f, 1520f),
            spawn("mon_crys_skel_2", MonsterSpecies.ANCIENT_SKELETON, 6980f, 1580f),
            spawn("mon_crys_skel_3", MonsterSpecies.ANCIENT_SKELETON, 7020f, 2240f),
            spawn("mon_crys_golem_1", MonsterSpecies.STONE_GOLEM, 5640f, 2040f),
            spawn("mon_crys_golem_2", MonsterSpecies.STONE_GOLEM, 7380f, 1980f),

            // 4. Puncak Salju Abadi (Frostpeak Tundra — Lv.8 to Lv.10)
            spawn("mon_frost_wolf_1", MonsterSpecies.SHADOW_WOLF, 8460f, 640f),
            spawn("mon_frost_wolf_2", MonsterSpecies.SHADOW_WOLF, 8640f, 1860f),
            spawn("mon_frost_golem_1", MonsterSpecies.STONE_GOLEM, 9160f, 520f),
            spawn("mon_frost_golem_2", MonsterSpecies.STONE_GOLEM, 9880f, 560f),
            spawn("mon_frost_golem_3", MonsterSpecies.STONE_GOLEM, 9540f, 1760f),
            spawn("mon_frost_wyv_1", MonsterSpecies.FLAME_WYVERN, 10240f, 940f),
            spawn("mon_frost_wyv_2", MonsterSpecies.FLAME_WYVERN, 10180f, 1860f),

            // 5. Sabana Emas & Oasis Surya (Golden Savanna — Lv.6 to Lv.8)
            spawn("mon_sav_gob_1", MonsterSpecies.GOBLIN_RAIDER, 5620f, 2760f),
            spawn("mon_sav_gob_2", MonsterSpecies.GOBLIN_RAIDER, 7140f, 2860f),
            spawn("mon_sav_skel_1", MonsterSpecies.ANCIENT_SKELETON, 5760f, 3680f),
            spawn("mon_sav_skel_2", MonsterSpecies.ANCIENT_SKELETON, 7220f, 3640f),
            spawn("mon_sav_golem_1", MonsterSpecies.STONE_GOLEM, 6080f, 4260f),
            spawn("mon_sav_golem_2", MonsterSpecies.STONE_GOLEM, 6960f, 4280f),

            // 6. Reruntuhan Golem Kuno (Ancient Golem Ruins — Lv.6 to Lv.8)
            spawn("mon_skel_1", MonsterSpecies.ANCIENT_SKELETON, 680f, 3560f),
            spawn("mon_skel_2", MonsterSpecies.ANCIENT_SKELETON, 1460f, 3640f),
            spawn("mon_skel_3", MonsterSpecies.ANCIENT_SKELETON, 2140f, 3980f),
            spawn("mon_skel_4", MonsterSpecies.ANCIENT_SKELETON, 980f, 4720f),
            spawn("mon_golem_1", MonsterSpecies.STONE_GOLEM, 820f, 4160f),
            spawn("mon_golem_2", MonsterSpecies.STONE_GOLEM, 1860f, 4640f),
            spawn("mon_golem_3", MonsterSpecies.STONE_GOLEM, 2560f, 4560f),

            // 7. Pantai Zamrud Timur (East Coral Bay — Lv.3 to Lv.5)
            spawn("mon_coast_slime_1", MonsterSpecies.FOREST_SLIME, 2740f, 5680f),
            spawn("mon_coast_gob_1", MonsterSpecies.GOBLIN_RAIDER, 3180f, 5940f),
            spawn("mon_coast_wolf_1", MonsterSpecies.SHADOW_WOLF, 3580f, 6160f),

            // 8. Rawa Aether & Kuil Tenggelam (Aether Marsh — Lv.7 to Lv.10)
            spawn("mon_marsh_skel_1", MonsterSpecies.ANCIENT_SKELETON, 4680f, 5460f),
            spawn("mon_marsh_skel_2", MonsterSpecies.ANCIENT_SKELETON, 6280f, 5420f),
            spawn("mon_marsh_golem_1", MonsterSpecies.STONE_GOLEM, 5140f, 6280f),
            spawn("mon_marsh_golem_2", MonsterSpecies.STONE_GOLEM, 6460f, 6340f),
            spawn("mon_marsh_wyv_1", MonsterSpecies.FLAME_WYVERN, 5780f, 6520f),
            spawn("mon_marsh_wyv_2", MonsterSpecies.FLAME_WYVERN, 6940f, 5980f),

            // 9. Ngarai Obsidian (Obsidian Canyon — Lv.8 to Lv.10)
            spawn("mon_obs_skel_1", MonsterSpecies.ANCIENT_SKELETON, 8380f, 3040f),
            spawn("mon_obs_golem_1", MonsterSpecies.STONE_GOLEM, 8680f, 3860f),
            spawn("mon_obs_golem_2", MonsterSpecies.STONE_GOLEM, 9740f, 3160f),
            spawn("mon_obs_wyv_1", MonsterSpecies.FLAME_WYVERN, 8920f, 3220f),
            spawn("mon_obs_wyv_2", MonsterSpecies.FLAME_WYVERN, 9160f, 4340f),

            // 10. Kawah Naga Agung Outskirts (South-East Volcanic Caldera — Lv.10)
            spawn("mon_wyvern_1", MonsterSpecies.FLAME_WYVERN, 7920f, 5480f),
            spawn("mon_wyvern_2", MonsterSpecies.FLAME_WYVERN, 8620f, 5180f),
            spawn("mon_wyvern_3", MonsterSpecies.FLAME_WYVERN, 9880f, 5260f),
            spawn("mon_wyvern_4", MonsterSpecies.FLAME_WYVERN, 10040f, 6480f),
            spawn("mon_wyvern_5", MonsterSpecies.FLAME_WYVERN, 8180f, 6560f),

            // === 10 NEW BIOME MONSTERS (Lv.1 to Lv.9 — 4-Directional Animated & Level-Scaled) ===
            // Jamur Liar (Lv.1) — Hutan Purba Barat, Rimba Goblin, Hutan Pinus Utara
            spawnAbs("mon_shroom_w1", MonsterSpecies.WILD_SHROOM, 1280f, 2680f),
            spawnAbs("mon_shroom_w2", MonsterSpecies.WILD_SHROOM, 880f, 3120f),
            spawnAbs("mon_shroom_w3", MonsterSpecies.WILD_SHROOM, 1360f, 3680f),
            spawn("mon_shroom_e1", MonsterSpecies.WILD_SHROOM, 2460f, 720f),
            spawn("mon_shroom_e2", MonsterSpecies.WILD_SHROOM, 2840f, 1220f),
            spawnAbs("mon_shroom_n1", MonsterSpecies.WILD_SHROOM, 1140f, 1980f),
            spawnAbs("mon_shroom_n2", MonsterSpecies.WILD_SHROOM, 2460f, 1940f),

            // Tikus Bandit (Lv.2) — Hutan Purba Barat, Rimba Goblin, Tambang Emas Purba
            spawnAbs("mon_rat_w1", MonsterSpecies.BANDIT_RAT, 980f, 3620f),
            spawnAbs("mon_rat_w2", MonsterSpecies.BANDIT_RAT, 560f, 3840f),
            spawnAbs("mon_rat_w3", MonsterSpecies.BANDIT_RAT, 1340f, 4240f),
            spawn("mon_rat_e1", MonsterSpecies.BANDIT_RAT, 2920f, 820f),
            spawn("mon_rat_e2", MonsterSpecies.BANDIT_RAT, 3460f, 1320f),
            spawnAbs("mon_rat_n1", MonsterSpecies.BANDIT_RAT, 3580f, 740f),
            spawnAbs("mon_rat_n2", MonsterSpecies.BANDIT_RAT, 4840f, 780f),

            // Kelelawar Gua (Lv.2) — Hutan Pinus Utara, Tambang Emas Purba, Rimba Goblin
            spawnAbs("mon_bat_n1", MonsterSpecies.CAVE_BAT, 720f, 1180f),
            spawnAbs("mon_bat_n2", MonsterSpecies.CAVE_BAT, 2220f, 1280f),
            spawnAbs("mon_bat_n3", MonsterSpecies.CAVE_BAT, 2820f, 860f),
            spawnAbs("mon_bat_g1", MonsterSpecies.CAVE_BAT, 4180f, 520f),
            spawnAbs("mon_bat_g2", MonsterSpecies.CAVE_BAT, 5320f, 740f),
            spawn("mon_bat_e1", MonsterSpecies.CAVE_BAT, 3380f, 460f),
            spawn("mon_bat_e2", MonsterSpecies.CAVE_BAT, 4120f, 860f),

            // Tawon Raksasa (Lv.3) — Hutan Purba Barat, Hutan Pinus Utara, Rimba Goblin, Hutan Kabut
            spawnAbs("mon_hornet_w1", MonsterSpecies.GIANT_HORNET, 760f, 4420f),
            spawnAbs("mon_hornet_w2", MonsterSpecies.GIANT_HORNET, 1220f, 4520f),
            spawnAbs("mon_hornet_n1", MonsterSpecies.GIANT_HORNET, 1420f, 760f),
            spawnAbs("mon_hornet_n2", MonsterSpecies.GIANT_HORNET, 2640f, 1740f),
            spawn("mon_hornet_e1", MonsterSpecies.GIANT_HORNET, 3520f, 1680f),
            spawn("mon_hornet_e2", MonsterSpecies.GIANT_HORNET, 4440f, 780f),
            spawn("mon_hornet_m1", MonsterSpecies.GIANT_HORNET, 2820f, 2940f),

            // Prajurit Katak (Lv.4) — Pantai Zamrud Timur, Tepi Sungai Barat, Hutan Kabut Kuno
            spawnAbs("mon_frog_c1", MonsterSpecies.FROG_WARRIOR, 6080f, 8080f),
            spawnAbs("mon_frog_c2", MonsterSpecies.FROG_WARRIOR, 6540f, 8380f),
            spawnAbs("mon_frog_c3", MonsterSpecies.FROG_WARRIOR, 6920f, 8160f),
            spawnAbs("mon_frog_w1", MonsterSpecies.FROG_WARRIOR, 1340f, 5840f),
            spawnAbs("mon_frog_w2", MonsterSpecies.FROG_WARRIOR, 2160f, 5880f),
            spawn("mon_frog_m1", MonsterSpecies.FROG_WARRIOR, 4320f, 2980f),

            // Babi Hutan Lumut (Lv.4) — Hutan Pinus Utara, Hutan Purba Barat, Hutan Kabut Kuno
            spawnAbs("mon_boar_n1", MonsterSpecies.MOSSY_BOAR, 820f, 1760f),
            spawnAbs("mon_boar_n2", MonsterSpecies.MOSSY_BOAR, 2320f, 1780f),
            spawnAbs("mon_boar_w1", MonsterSpecies.MOSSY_BOAR, 640f, 4760f),
            spawnAbs("mon_boar_w2", MonsterSpecies.MOSSY_BOAR, 1140f, 5140f),
            spawn("mon_boar_m1", MonsterSpecies.MOSSY_BOAR, 3360f, 3080f),
            spawn("mon_boar_m2", MonsterSpecies.MOSSY_BOAR, 3980f, 3860f),

            // Kobra Zamrud (Lv.5) — Sabana Oasis Surya, Hutan Kabut Kuno, Pantai Zamrud Timur
            spawn("mon_cobra_s1", MonsterSpecies.EMERALD_COBRA, 5880f, 3120f),
            spawn("mon_cobra_s2", MonsterSpecies.EMERALD_COBRA, 6980f, 3180f),
            spawn("mon_cobra_s3", MonsterSpecies.EMERALD_COBRA, 6460f, 4040f),
            spawn("mon_cobra_m1", MonsterSpecies.EMERALD_COBRA, 3520f, 3880f),
            spawnAbs("mon_cobra_c1", MonsterSpecies.EMERALD_COBRA, 6280f, 8580f),

            // Laba-Laba Racun (Lv.6) — Hutan Kabut Kuno, Reruntuhan Golem, Tambang Emas Purba
            spawn("mon_spider_m1", MonsterSpecies.VENOM_SPIDER, 2860f, 3880f),
            spawn("mon_spider_m2", MonsterSpecies.VENOM_SPIDER, 4280f, 3880f),
            spawnAbs("mon_spider_wr1", MonsterSpecies.VENOM_SPIDER, 1420f, 6680f),
            spawnAbs("mon_spider_wr2", MonsterSpecies.VENOM_SPIDER, 2520f, 6780f),
            spawn("mon_spider_r1", MonsterSpecies.VENOM_SPIDER, 1180f, 4120f),
            spawn("mon_spider_r2", MonsterSpecies.VENOM_SPIDER, 2160f, 4340f),
            spawnAbs("mon_spider_g1", MonsterSpecies.VENOM_SPIDER, 4620f, 660f),

            // Roh Air (Lv.7) — Dataran Kristal, Rawa Aether, Danau Gletser Utara
            spawn("mon_water_cr1", MonsterSpecies.WATER_ELEMENTAL, 5920f, 980f),
            spawn("mon_water_cr2", MonsterSpecies.WATER_ELEMENTAL, 6860f, 1080f),
            spawn("mon_water_cr3", MonsterSpecies.WATER_ELEMENTAL, 7020f, 1520f),
            spawn("mon_water_ma1", MonsterSpecies.WATER_ELEMENTAL, 5040f, 5780f),
            spawn("mon_water_ma2", MonsterSpecies.WATER_ELEMENTAL, 6120f, 5920f),
            spawnAbs("mon_water_gl1", MonsterSpecies.WATER_ELEMENTAL, 11420f, 1260f),
            spawnAbs("mon_water_gl2", MonsterSpecies.WATER_ELEMENTAL, 12480f, 1480f),

            // Treant Kuno (Lv.9) — Hutan Salju Utara, Rawa Aether, Ngarai Obsidian & Hutan Kabut Dalam
            spawnAbs("mon_treant_sn1", MonsterSpecies.ANCIENT_TREANT, 6780f, 1180f),
            spawnAbs("mon_treant_sn2", MonsterSpecies.ANCIENT_TREANT, 7460f, 980f),
            spawn("mon_treant_ma1", MonsterSpecies.ANCIENT_TREANT, 5540f, 6160f),
            spawn("mon_treant_ma2", MonsterSpecies.ANCIENT_TREANT, 6740f, 5580f),
            spawn("mon_treant_obs1", MonsterSpecies.ANCIENT_TREANT, 8620f, 3420f),
            spawn("mon_treant_m1", MonsterSpecies.ANCIENT_TREANT, 3680f, 4340f),

            // === 12 ENDGAME HIGH-LEVEL MONSTERS (Lv.15 to Lv.30) ===
            // 1. Orc Panglima (Lv.15) — Hutan Kabut Dalam, Sabana Barat, Ngarai Obsidian
            spawn("mon_orc_1", MonsterSpecies.ORC_WARLORD, 4420f, 3960f),
            spawn("mon_orc_2", MonsterSpecies.ORC_WARLORD, 5480f, 3260f),
            spawn("mon_orc_3", MonsterSpecies.ORC_WARLORD, 8340f, 3620f),
            spawnAbs("mon_orc_4", MonsterSpecies.ORC_WARLORD, 1520f, 5280f),

            // 2. Kalajengking Emas (Lv.16) — Sabana Oasis Surya (clear of Oasis 9680,5920)
            spawn("mon_scorp_1", MonsterSpecies.DESERT_SCORPION, 5560f, 4080f),
            spawn("mon_scorp_2", MonsterSpecies.DESERT_SCORPION, 6520f, 2660f),
            spawn("mon_scorp_3", MonsterSpecies.DESERT_SCORPION, 7380f, 4120f),
            spawn("mon_scorp_4", MonsterSpecies.DESERT_SCORPION, 7560f, 3240f),

            // 3. Mumi Firaun (Lv.17) — Reruntuhan Golem & Sabana Selatan
            spawn("mon_mummy_1", MonsterSpecies.CURSED_MUMMY, 1020f, 4460f),
            spawn("mon_mummy_2", MonsterSpecies.CURSED_MUMMY, 1840f, 4240f),
            spawn("mon_mummy_3", MonsterSpecies.CURSED_MUMMY, 2720f, 4880f),
            spawnAbs("mon_mummy_4", MonsterSpecies.CURSED_MUMMY, 1920f, 6940f),
            spawn("mon_mummy_5", MonsterSpecies.CURSED_MUMMY, 6360f, 4480f),

            // 4. Griffin Langit (Lv.18) — Dataran Tinggi Kristal, Tambang Emas Purba, Hutan Salju
            spawn("mon_grif_1", MonsterSpecies.SKY_GRIFFIN, 5420f, 1140f),
            spawn("mon_grif_2", MonsterSpecies.SKY_GRIFFIN, 7420f, 1240f),
            spawnAbs("mon_grif_3", MonsterSpecies.SKY_GRIFFIN, 4920f, 420f),
            spawnAbs("mon_grif_4", MonsterSpecies.SKY_GRIFFIN, 6220f, 620f),
            spawn("mon_grif_5", MonsterSpecies.SKY_GRIFFIN, 8920f, 1340f),

            // 5. Gargoyle Batu (Lv.20) — Reruntuhan Golem & Tebing Ngarai Obsidian
            spawn("mon_garg_1", MonsterSpecies.STONE_GARGOYLE, 660f, 4780f),
            spawn("mon_garg_2", MonsterSpecies.STONE_GARGOYLE, 2360f, 4960f),
            spawnAbs("mon_garg_3", MonsterSpecies.STONE_GARGOYLE, 920f, 6920f),
            spawn("mon_garg_4", MonsterSpecies.STONE_GARGOYLE, 8960f, 2940f),
            spawn("mon_garg_5", MonsterSpecies.STONE_GARGOYLE, 9480f, 3040f),

            // 6. Minotaur Pembinasa (Lv.21) — Ngarai Obsidian & Reruntuhan Barat Dalam
            spawn("mon_mino_1", MonsterSpecies.MINOTAUR_BERSERKER, 8440f, 4340f),
            spawn("mon_mino_2", MonsterSpecies.MINOTAUR_BERSERKER, 8780f, 4280f),
            spawn("mon_mino_3", MonsterSpecies.MINOTAUR_BERSERKER, 10180f, 3440f),
            spawnAbs("mon_mino_4", MonsterSpecies.MINOTAUR_BERSERKER, 1840f, 7380f),

            // 7. Yeti Gletser (Lv.22) — Hutan Salju Utara & Puncak Salju Abadi (clear of Frost Lake 12650,3450)
            spawnAbs("mon_yeti_1", MonsterSpecies.FROST_YETI, 6980f, 1680f),
            spawnAbs("mon_yeti_2", MonsterSpecies.FROST_YETI, 7640f, 1460f),
            spawn("mon_yeti_3", MonsterSpecies.FROST_YETI, 8680f, 1080f),
            spawn("mon_yeti_4", MonsterSpecies.FROST_YETI, 9080f, 2060f),
            spawn("mon_yeti_5", MonsterSpecies.FROST_YETI, 10120f, 1360f),

            // 8. Golem Kristal Es (Lv.24) — Gletser Utara Agung & Puncak Salju (clear of Glacier Lake 11980,1180)
            spawnAbs("mon_ice_1", MonsterSpecies.ICE_ELEMENTAL, 9420f, 760f),
            spawnAbs("mon_ice_2", MonsterSpecies.ICE_ELEMENTAL, 10680f, 1260f),
            spawnAbs("mon_ice_3", MonsterSpecies.ICE_ELEMENTAL, 12780f, 760f),
            spawnAbs("mon_ice_4", MonsterSpecies.ICE_ELEMENTAL, 13240f, 1680f),
            spawn("mon_ice_5", MonsterSpecies.ICE_ELEMENTAL, 9680f, 2140f),

            // 9. Beruang Baja Es (Lv.25) — Gletser Utara Agung & Puncak Salju Abadi
            spawnAbs("mon_bear_1", MonsterSpecies.ARMORED_POLAR_BEAR, 9980f, 1740f),
            spawnAbs("mon_bear_2", MonsterSpecies.ARMORED_POLAR_BEAR, 11460f, 640f),
            spawnAbs("mon_bear_3", MonsterSpecies.ARMORED_POLAR_BEAR, 12960f, 1980f),
            spawn("mon_bear_4", MonsterSpecies.ARMORED_POLAR_BEAR, 8860f, 440f),
            spawn("mon_bear_5", MonsterSpecies.ARMORED_POLAR_BEAR, 10320f, 2160f),

            // 10. Penyihir Bayangan (Lv.27) — Rawa Aether & Perbatasan Kawah Naga
            spawn("mon_necro_1", MonsterSpecies.SHADOW_NECROMANCER, 4920f, 6540f),
            spawn("mon_necro_2", MonsterSpecies.SHADOW_NECROMANCER, 6080f, 6680f),
            spawn("mon_necro_3", MonsterSpecies.SHADOW_NECROMANCER, 7120f, 6420f),
            spawn("mon_necro_4", MonsterSpecies.SHADOW_NECROMANCER, 7560f, 5240f),

            // 11. Ksatria Kegelapan (Lv.28) — Benteng Ngarai Obsidian & Gerbang Kawah Naga
            spawn("mon_dknight_1", MonsterSpecies.DARK_KNIGHT, 9640f, 4560f),
            spawn("mon_dknight_2", MonsterSpecies.DARK_KNIGHT, 10240f, 4280f),
            spawn("mon_dknight_3", MonsterSpecies.DARK_KNIGHT, 7960f, 6040f),
            spawn("mon_dknight_4", MonsterSpecies.DARK_KNIGHT, 8880f, 4880f),

            // 12. Iblis Neraka (Lv.30) — Kawah Naga Agung & Inti Vulkanik Tenggara
            spawn("mon_demon_1", MonsterSpecies.INFERNAL_DEMON, 8280f, 5020f),
            spawn("mon_demon_2", MonsterSpecies.INFERNAL_DEMON, 9620f, 5060f),
            spawn("mon_demon_3", MonsterSpecies.INFERNAL_DEMON, 10320f, 5860f),
            spawn("mon_demon_4", MonsterSpecies.INFERNAL_DEMON, 9380f, 6720f),
            spawn("mon_demon_5", MonsterSpecies.INFERNAL_DEMON, 8540f, 6780f)
        ) + if (ChristmasEvent.isActive()) {
            ChristmasEvent.goblinSpawns.map { sp ->
                spawnAbs(sp.id, MonsterSpecies.GIFT_GOBLIN, sp.x, sp.y)
            }
        } else {
            emptyList()
        }
    }

    /** Shared centerline X for Sungai Barat (Western River, y: 0..6200) so rendering & collision match 1:1. */
    fun westRiverCenterX(y: Float): Float = 1760f + sin(y * 0.0016f) * 165f

    /** Shared centerline X for Sungai Zamrud (Eastern Emerald River, y: 0..7450). */
    fun riverCenterX(y: Float): Float = 8120f + sin((y - WorldBounds.OY) * 0.0014f) * 210f

    /** Shared southern ocean shoreline Y for Teluk Senja & Pantai Zamrud (x < 7250). */
    fun oceanShoreY(x: Float): Float = 9080f + sin(x * 0.0018f) * 105f

    fun zoneNameFor(x: Float, y: Float): String {
        val lx = x - WorldBounds.OX
        val ly = y - WorldBounds.OY
        return when {
            // === NEW NORTH EXPANSION (y < 2400) ===
            y < 2400f && x < 3200f -> "Hutan Pinus Utara (Hunt)"
            y < 1050f && x < 5600f -> "Tambang Emas Purba (Hunt)"
            y < 2400f && x < 5600f -> "Bukit Kincir Utara"
            y < 2400f && x < 8200f -> "Hutan Salju Utara (Hunt)"
            y < 2400f -> "Gletser Utara Agung (Hunt)"

            // === SOUTHERN FRONTIERS ===
            x >= 10550f && y >= 7100f -> "Kawah Naga (Raid Bos)"
            x >= 7100f && y >= 7050f -> "Rawa Aether (Hunt)"
            x < 3200f && y >= 7700f -> "Teluk Senja Barat"
            x < 7100f && y >= 7700f -> "Pantai Zamrud"
            x < 6650f && y >= 5500f -> "Reruntuhan Golem (Hunt)"

            // === NEW WEST EXPANSION (x < 3200, y: 2400..5500) ===
            x < 1760f -> "Hutan Purba Barat (Hunt)"
            x < 3200f && y < 4450f -> "Taman Sakura Barat"
            x < 3200f -> "Padang Bunga Selatan"

            // === CENTRAL & EASTERN HEARTLANDS ===
            x >= 11100f && y >= 4900f -> "Ngarai Obsidian (Hunt)"
            x >= 8100f && y >= 4750f -> "Sabana Oasis Surya (Hunt)"
            x >= 5450f && y >= 4550f -> "Hutan Kabut Kuno (Hunt)"
            x < 5450f && y >= 3780f -> "Padang Bunga Selatan"

            // === UPPER-CENTRAL EAST ===
            x >= 11100f -> "Puncak Salju Abadi (Hunt)"
            x >= 8100f -> "Dataran Kristal (Hunt)"
            x >= 5380f -> "Rimba Goblin (Hunt)"

            // === STARTER VALLEY HEART (Alun-Alun Desa — Safe Zone) ===
            lx < 760f && ly < 480f -> "Hutan Rimba"
            lx >= 1400f && ly < 560f -> "Tambang Kristal"
            lx < 820f && ly in 480f..1380f -> "Padang Barat"
            lx > 1470f && ly > 820f -> "Danau & Dermaga"
            lx in 760f..1400f && ly < 560f -> "Gerbang Wilayahku"
            else -> "Alun-Alun Desa"
        }
    }

    fun isCombatZone(x: Float, y: Float): Boolean {
        // Safe Zones: Starter Valley, Bukit Kincir Utara, Taman Sakura Barat, Padang Bunga Selatan, and West Coast
        if (x in 3200f..5380f && y in 1050f..5500f) return false
        if (x in 1760f..3200f && y in 2400f..4450f) return false
        if (x < 5700f && y >= 7700f) return false
        return true
    }

    private fun insideEllipse(x: Float, y: Float, cx: Float, cy: Float, rx: Float, ry: Float, factor: Float = 0.88f): Boolean {
        val dx = (x - cx) / rx
        val dy = (y - cy) / ry
        return (dx * dx + dy * dy) < factor
    }

    fun isBlockedByLake(x: Float, y: Float): Boolean {
        val ox = WorldBounds.OX
        val oy = WorldBounds.OY

        // 1. Starter Lake (allow walking cleanly onto the wooden fishing pier)
        if (x in (1560f + ox)..(1755f + ox) && y in (945f + oy)..(1025f + oy)) return false
        if (insideEllipse(x, y, WorldBounds.LAKE_CENTER_X, WorldBounds.LAKE_CENTER_Y, WorldBounds.LAKE_RADIUS_X, WorldBounds.LAKE_RADIUS_Y)) return true

        // 2. Telaga Embun Utara (North Highlands — allow south wooden viewing deck)
        if (x in 4155f..4285f && y in 1545f..1670f) return false
        if (insideEllipse(x, y, WorldBounds.DEW_LAKE_X, WorldBounds.DEW_LAKE_Y, WorldBounds.DEW_LAKE_RX, WorldBounds.DEW_LAKE_RY)) return true

        // 3. Danau Gletser Utara (Far North-East Glacier)
        if (insideEllipse(x, y, WorldBounds.GLACIER_LAKE_X, WorldBounds.GLACIER_LAKE_Y, WorldBounds.GLACIER_LAKE_RX, WorldBounds.GLACIER_LAKE_RY)) return true

        // 4. Lotus Pond in Padang Bunga Selatan (allow east viewing deck)
        if (x in (860f + ox)..(975f + ox) && y in (2235f + oy)..(2325f + oy)) return false
        if (insideEllipse(x, y, WorldBounds.LOTUS_POND_X, WorldBounds.LOTUS_POND_Y, WorldBounds.LOTUS_POND_RX, WorldBounds.LOTUS_POND_RY)) return true

        // 5. Telaga Aether in Crystal Highlands (allow south viewing deck)
        if (x in (6310f + ox)..(6450f + ox) && y in (1220f + oy)..(1345f + oy)) return false
        if (insideEllipse(x, y, WorldBounds.AETHER_LAKE_X, WorldBounds.AETHER_LAKE_Y, WorldBounds.AETHER_LAKE_RX, WorldBounds.AETHER_LAKE_RY)) return true

        // 6. Danau Es Beku in Frostpeak Tundra
        if (insideEllipse(x, y, WorldBounds.FROST_LAKE_X, WorldBounds.FROST_LAKE_Y, WorldBounds.FROST_LAKE_RX, WorldBounds.FROST_LAKE_RY)) return true

        // 7. Oasis Surya in Golden Savanna
        if (insideEllipse(x, y, WorldBounds.OASIS_X, WorldBounds.OASIS_Y, WorldBounds.OASIS_RX, WorldBounds.OASIS_RY)) return true

        // 8. Sungai Barat (Western River, y: 0..6200) — passable across 3 grand wooden bridges!
        if (y in 0f..6200f) {
            val onWestNorthBridge = y in 1145f..1335f
            val onWestSakuraBridge = y in 3105f..3295f
            val onWestSouthBridge = y in 5505f..5695f
            if (!onWestNorthBridge && !onWestSakuraBridge && !onWestSouthBridge) {
                if (abs(x - westRiverCenterX(y)) < 68f) return true
            }
        }

        // 9. Sungai Zamrud (Eastern Emerald River, y: 0..7450) — passable across 4 grand bridges!
        if (y in 0f..7450f) {
            val onFarNorthBridge = y in 1145f..1335f
            val onNorthBridge = y in (695f + oy)..(885f + oy)
            val onCentralBridge = y in (3105f + oy)..(3295f + oy)
            val onSouthBridge = y in (4505f + oy)..(4695f + oy)
            if (!onFarNorthBridge && !onNorthBridge && !onCentralBridge && !onSouthBridge) {
                if (abs(x - riverCenterX(y)) < 74f) return true
            }
        }

        // 10. Southern Ocean shoreline (x < 7250) — passable on 2 Coastal Wooden Piers
        if (x in 1350f..1490f && y in 8940f..9280f) return false
        if (x in 4965f..5115f && y in 8950f..9290f) return false
        if (x < 7250f && y > oceanShoreY(x)) return true

        return false
    }

    /**
     * Checks if there is any water body (lake, pond, river, oasis, or ocean) within fishing range
     * around (px, py), without needing a bridge or pier. Returns Triple(waterX, waterY, dist) or null.
     */
    fun findNearbyWaterPoint(px: Float, py: Float): Triple<Float, Float, Float>? {
        val radii = floatArrayOf(46f, 76f, 108f)
        for (r in radii) {
            for (i in 0 until 12) {
                val angle = (i * 30.0) * Math.PI / 180.0
                val wx = px + (kotlin.math.cos(angle) * r).toFloat()
                val wy = py + (kotlin.math.sin(angle) * r).toFloat()
                if (isBlockedByLake(wx, wy)) {
                    return Triple(wx, wy, r)
                }
            }
        }
        return null
    }

    /**
     * Finds a deep cast point comfortably toward the middle of the water body (not hugging the shore edge!).
     * Works for lakes, ponds, oases, ocean, fishing pier, and narrower rivers (lands near river center).
     */
    fun findDeepCastPoint(px: Float, py: Float, hintX: Float, hintY: Float): Pair<Float, Float> {
        var dirX = hintX - px
        var dirY = hintY - py
        // If casting from the wooden fishing pier, aim cleanly out toward the center of the starter lake
        val distToPier = hypot(hintX - WorldBounds.PIER_X, hintY - WorldBounds.PIER_Y)
        if (distToPier < 45f) {
            dirX = WorldBounds.LAKE_CENTER_X - px
            dirY = WorldBounds.LAKE_CENTER_Y - py
        }
        val len = hypot(dirX, dirY).coerceAtLeast(1f)
        val ux = dirX / len
        val uy = dirY / len

        var dEnter = -1f
        var dExit = -1f
        var r = 36f
        while (r <= 252f) {
            val wx = px + ux * r
            val wy = py + uy * r
            val inWater = isBlockedByLake(wx, wy)
            if (inWater && dEnter < 0f) {
                dEnter = r
            } else if (!inWater && dEnter >= 0f) {
                dExit = r - 12f
                break
            }
            r += 12f
        }

        val targetDist = when {
            dEnter < 0f -> 150f
            dExit > 0f && dExit < 225f -> {
                // Narrower water body (e.g. river): aim right for the center of the channel
                ((dEnter + dExit) * 0.5f).coerceIn(dEnter + 20f, 195f)
            }
            else -> {
                // Wide lake, pond, oasis, or ocean: cast well into the middle of the water!
                (dEnter + 110f).coerceIn(140f, 205f)
            }
        }

        // Verify final point is guaranteed in water; step back slightly if needed
        var checkDist = targetDist
        while (checkDist >= 48f) {
            val cx = px + ux * checkDist
            val cy = py + uy * checkDist
            if (isBlockedByLake(cx, cy)) return cx to cy
            checkDist -= 12f
        }
        return hintX to hintY
    }

    private fun hitBox(x: Float, y: Float, cx: Float, minY: Float, halfW: Float, maxY: Float): Boolean =
        x >= cx - halfW && x <= cx + halfW && y >= minY && y <= maxY

    private fun hitCircle(x: Float, y: Float, cx: Float, cy: Float, r: Float): Boolean {
        val dx = x - cx
        val dy = y - cy
        return (dx * dx + dy * dy) < (r * r)
    }

    /**
     * Zero-allocation solid collision check for Lake, Buildings, Kiosks, Landmarks,
     * Built Estate Structures, and Non-Depleted Trees/Rocks.
     */
    fun isBlockedByWorld(
        x: Float,
        y: Float,
        nodes: List<ResourceNode>,
        builtStructures: List<String>
    ): Boolean {
        if (isBlockedByLake(x, y)) return true

        val ox = WorldBounds.OX
        val oy = WorldBounds.OY

        // 1. Estate Gate Building (Main World Entrance to Wilayahku)
        if (hitBox(x, y, WorldBounds.HOUSE_X, WorldBounds.HOUSE_Y - 12f, 62f, WorldBounds.HOUSE_Y + 52f)) return true

        // 2. Expanded Village Plaza Kiosks & Landmarks (larger stalls with spacious separation)
        if (hitBox(x, y, WorldBounds.WEAPON_STALL_X, WorldBounds.WEAPON_STALL_Y - 26f, 66f, WorldBounds.WEAPON_STALL_Y + 36f)) return true
        if (hitBox(x, y, WorldBounds.SEED_STALL_X, WorldBounds.SEED_STALL_Y - 26f, 66f, WorldBounds.SEED_STALL_Y + 36f)) return true
        if (hitBox(x, y, WorldBounds.MAGIC_STALL_X, WorldBounds.MAGIC_STALL_Y - 26f, 66f, WorldBounds.MAGIC_STALL_Y + 36f)) return true
        if (hitBox(x, y, WorldBounds.TRADE_BOARD_X, WorldBounds.TRADE_BOARD_Y - 26f, 66f, WorldBounds.TRADE_BOARD_Y + 36f)) return true
        // Solid Craftsman Workshops on South Alun-Alun grass (large footprint, cannot walk through!)
        if (hitBox(x, y, WorldBounds.WOOD_WORKSHOP_X, WorldBounds.WOOD_WORKSHOP_Y - 72f, 118f, WorldBounds.WOOD_WORKSHOP_Y + 42f)) return true
        if (hitBox(x, y, WorldBounds.STONE_WORKSHOP_X, WorldBounds.STONE_WORKSHOP_Y - 72f, 118f, WorldBounds.STONE_WORKSHOP_Y + 42f)) return true
        if (hitBox(x, y, WorldBounds.QUEST_BOARD_X, WorldBounds.QUEST_BOARD_Y - 14f, 44f, WorldBounds.QUEST_BOARD_Y + 28f)) return true
        if (hitBox(x, y, WorldBounds.RANK_MONUMENT_X, WorldBounds.RANK_MONUMENT_Y - 18f, 44f, WorldBounds.RANK_MONUMENT_Y + 30f)) return true
        if (hitCircle(x, y, 1100f + ox, 896f + oy, 40f)) return true // Village Stone Well
        if (hitBox(x, y, 715f + ox, 1188f + oy, 60f, 1236f + oy)) return true // Caravan Wagon
        if (hitBox(x, y, 1245f + ox, 1212f + oy, 36f, 1248f + oy)) return true // Produce Crates

        // 3. Crystal Quarry Mine Entrance & Crate + All 3 Raid Candi Altars
        if (hitBox(x, y, 1760f + ox, 122f + oy, 64f, 182f + oy)) return true
        if (hitBox(x, y, 1655f + ox, 200f + oy, 26f, 228f + oy)) return true
        for (arena in WorldBounds.raidArenas) {
            if (hitBox(x, y, arena.altarX, arena.altarY - 22f, 52f, arena.altarY + 26f)) return true
        }

        // 4b. World Animated Windmills & Watchtowers (solid, cannot walk through!)
        if (hitBox(x, y, 3620f, 1680f, 52f, 1744f)) return true
        if (hitBox(x, y, 4860f, 1660f, 52f, 1724f)) return true
        if (hitBox(x, y, 2440f, 4600f, 52f, 4664f)) return true
        if (hitBox(x, y, 1560f, 3004f, 46f, 3064f)) return true
        if (hitBox(x, y, 1520f, 1044f, 46f, 1104f)) return true
        if (hitBox(x, y, 6650f, 3004f, 46f, 3064f)) return true
        if (hitBox(x, y, 7920f, 2984f, 46f, 3044f)) return true
        if (hitBox(x, y, 7940f, 5384f, 46f, 5444f)) return true
        if (hitBox(x, y, 11820f, 5424f, 46f, 5484f)) return true
        if (hitBox(x, y, 11260f, 1064f, 46f, 1124f)) return true

        // 5. Non-depleted Resource Nodes (Trees & Ore Rocks — walkable once chopped/mined!)
        for (i in nodes.indices) {
            val n = nodes[i]
            if (n.isDepleted) continue
            val r = if (n.isTree) 25f else 28f
            if (hitCircle(x, y, n.x, n.y + 8f, r)) return true
        }

        // 6. Event Natal Decorations & Santa NPC (solid collision until 2 Jan 2027; disappears 3 Jan 2027)
        if (ChristmasEvent.isActive()) {
            if (hitCircle(x, y, ChristmasEvent.SANTA_X, ChristmasEvent.SANTA_Y + 8f, 28f)) return true
            val trees = ChristmasEvent.christmasTrees
            for (i in trees.indices) {
                val t = trees[i]
                if (hitCircle(x, y, t.x, t.y + 10f, 38f * t.scale)) return true
            }
            val snowmen = ChristmasEvent.snowmen
            for (i in snowmen.indices) {
                val s = snowmen[i]
                if (hitCircle(x, y, s.x, s.y + 8f, 26f)) return true
            }
        }

        return false
    }

    fun isBlockedInEstate(
        x: Float,
        y: Float,
        pens: List<com.example.data.PlacedPasturePen> = emptyList(),
        placedStructures: List<com.example.data.PlacedStructure> = emptyList()
    ): Boolean {
        // Player House solid base inside Wilayahku
        if (hitBox(x, y, EstateBounds.HOUSE_X, EstateBounds.HOUSE_Y - 20f, 92f, EstateBounds.HOUSE_Y + 54f)) return true

        // Event Natal Decorations inside Wilayahku courtyard (solid collision until 2 Jan 2027)
        if (ChristmasEvent.isActive()) {
            val et = ChristmasEvent.estateChristmasTree
            if (hitCircle(x, y, et.x, et.y + 10f, 38f * et.scale)) return true
            val es = ChristmasEvent.estateSnowman
            if (hitCircle(x, y, es.x, es.y + 8f, 26f)) return true
        }

        // Built Estate Structures inside Wilayahku (solid at their placed coordinates)
        for (i in placedStructures.indices) {
            val st = placedStructures[i]
            val isWs = GameCatalog.isWorkshopStructure(st.structureId)
            val halfW = if (isWs) 114f else 48f
            val topOff = if (isWs) 70f else 22f
            val botOff = if (isWs) 40f else 32f
            if (hitBox(x, y, st.x, st.y - topOff, halfW, st.y + botOff)) return true
        }

        // Solid Coops & Wooden Fences for each placed Pasture Pen (Pigeon pen has NO fence!)
        for (pen in pens) {
            if (pen.penType == "pigeon") {
                // Pigeon dovecote tower footprint only — NO FENCE
                if (hitBox(x, y, pen.x, pen.y - 44f, 52f, pen.y + 18f)) return true
                continue
            }
            val halfW = EstateBounds.penHalfW(pen.penType)
            val halfH = EstateBounds.penHalfH(pen.penType)
            val left = pen.x - halfW
            val right = pen.x + halfW
            val top = pen.y - halfH
            val bottom = pen.y + halfH

            // Coop / Barn building solid footprint at upper-left of pen (grounded flush)
            val bx = when (pen.penType) {
                "sheep" -> pen.x - halfW + 126f
                "cow" -> pen.x - halfW + 120f
                "rabbit" -> pen.x - halfW + 114f
                else -> pen.x - halfW + 98f
            }
            val by = when (pen.penType) {
                "sheep" -> pen.y - halfH + 154f
                "cow" -> pen.y - halfH + 152f
                "rabbit" -> pen.y - halfH + 140f
                else -> pen.y - halfH + 116f
            }
            if (hitBox(x, y, bx, by - 78f, 66f, by - 16f)) return true

            // Back fence (top edge)
            if (hitBox(x, y, pen.x, top - 8f, halfW + 4f, top + 16f)) return true
            // Left fence
            if (hitBox(x, y, left + 8f, top, 14f, bottom)) return true
            // Right fence
            if (hitBox(x, y, right - 8f, top, 14f, bottom)) return true
            // Front fence (left & right of the open center gate: pen.x - 42..pen.x + 42)
            val gateHalfW = 42f
            val sideW = (halfW - gateHalfW) / 2f
            if (hitBox(x, y, left + sideW, bottom - 10f, sideW + 2f, bottom + 12f)) return true
            if (hitBox(x, y, right - sideW, bottom - 10f, sideW + 2f, bottom + 12f)) return true
        }
        return false
    }

    fun canPlaceFarmPlot(
        tx: Float,
        ty: Float,
        plots: List<com.example.data.FarmPlotState>,
        pens: List<com.example.data.PlacedPasturePen>,
        houseLevel: Int = 1
    ): Boolean {
        val estW = EstateBounds.widthForHouseLevel(houseLevel)
        val estH = EstateBounds.heightForHouseLevel(houseLevel)
        val gateY = EstateBounds.exitGateY(houseLevel)
        if (tx < 120f || tx > estW - 120f || ty < 140f || ty > estH - 190f) return false
        // Keep clear of House courtyard, Steward NPC, and Exit Gate
        if (tx in 910f..1290f && ty in 210f..565f) return false
        if (distance(tx, ty, EstateBounds.NPC_X, EstateBounds.NPC_Y) < 90f) return false
        if (distance(tx, ty, EstateBounds.EXIT_GATE_X, gateY) < 130f) return false
        // Prevent overlap with existing farm plots
        for (p in plots) {
            if (kotlin.math.abs(tx - p.x) < 72f && kotlin.math.abs(ty - p.y) < 72f) return false
        }
        // Prevent overlap with existing pasture pens
        for (pen in pens) {
            if (kotlin.math.abs(tx - pen.x) < EstateBounds.penHalfW(pen.penType) + 46f &&
                kotlin.math.abs(ty - pen.y) < EstateBounds.penHalfH(pen.penType) + 46f
            ) return false
        }
        return true
    }

    fun canPlacePasturePen(
        tx: Float,
        ty: Float,
        plots: List<com.example.data.FarmPlotState>,
        pens: List<com.example.data.PlacedPasturePen>,
        penType: String = "chicken",
        houseLevel: Int = 1
    ): Boolean {
        val estW = EstateBounds.widthForHouseLevel(houseLevel)
        val estH = EstateBounds.heightForHouseLevel(houseLevel)
        val gateY = EstateBounds.exitGateY(houseLevel)
        val hw = EstateBounds.penHalfW(penType)
        val hh = EstateBounds.penHalfH(penType)
        if (tx < hw + 35f || tx > estW - hw - 35f || ty < hh + 75f || ty > estH - hh - 115f) return false
        // Keep clear of House courtyard, Steward NPC, and Exit Gate
        if (tx in (1020f - hw)..(1180f + hw) && ty in (295f - hh)..(480f + hh)) return false
        if (distance(tx, ty, EstateBounds.NPC_X, EstateBounds.NPC_Y) < hw * 0.72f + 45f) return false
        if (distance(tx, ty, EstateBounds.EXIT_GATE_X, gateY) < hh + 75f) return false
        // Prevent overlap with existing farm plots
        for (p in plots) {
            if (kotlin.math.abs(tx - p.x) < hw + 46f &&
                kotlin.math.abs(ty - p.y) < hh + 46f
            ) return false
        }
        // Prevent overlap with existing pasture pens
        for (pen in pens) {
            if (kotlin.math.abs(tx - pen.x) < hw + EstateBounds.penHalfW(pen.penType) + 20f &&
                kotlin.math.abs(ty - pen.y) < hh + EstateBounds.penHalfH(pen.penType) + 20f
            ) return false
        }
        return true
    }

    fun canPlaceStructure(
        tx: Float,
        ty: Float,
        plots: List<com.example.data.FarmPlotState>,
        pens: List<com.example.data.PlacedPasturePen>,
        placedStructures: List<com.example.data.PlacedStructure>,
        houseLevel: Int = 1
    ): Boolean {
        val estW = EstateBounds.widthForHouseLevel(houseLevel)
        val estH = EstateBounds.heightForHouseLevel(houseLevel)
        val gateY = EstateBounds.exitGateY(houseLevel)
        if (tx < 150f || tx > estW - 150f || ty < 170f || ty > estH - 220f) return false
        if (tx in 900f..1300f && ty in 200f..575f) return false
        if (distance(tx, ty, EstateBounds.NPC_X, EstateBounds.NPC_Y) < 110f) return false
        if (distance(tx, ty, EstateBounds.EXIT_GATE_X, gateY) < 150f) return false
        for (p in plots) {
            if (kotlin.math.abs(tx - p.x) < 92f && kotlin.math.abs(ty - p.y) < 92f) return false
        }
        for (pen in pens) {
            if (kotlin.math.abs(tx - pen.x) < EstateBounds.penHalfW(pen.penType) + 64f &&
                kotlin.math.abs(ty - pen.y) < EstateBounds.penHalfH(pen.penType) + 64f
            ) return false
        }
        for (st in placedStructures) {
            if (kotlin.math.abs(tx - st.x) < 120f && kotlin.math.abs(ty - st.y) < 110f) return false
        }
        return true
    }

    fun distance(x1: Float, y1: Float, x2: Float, y2: Float): Float = hypot(x2 - x1, y2 - y1)

    /**
     * Balanced 26 mining nodes inside the shared subterranean Gua Tambang (rich but not overcrowded).
     */
    fun createMiningCaveNodes(): List<ResourceNode> {
        fun cNode(id: String, kind: ResourceNodeKind, x: Float, y: Float, hp: Int) =
            ResourceNode(id, kind, x, y, hp, hp)
        return listOf(
            // South-West & South-East Entry Galleries (Batu & Besi)
            cNode("cave_stone_1", ResourceNodeKind.STONE_ROCK, 740f, 1380f, 12),
            cNode("cave_stone_2", ResourceNodeKind.STONE_ROCK, 480f, 1340f, 12),
            cNode("cave_stone_3", ResourceNodeKind.STONE_ROCK, 1660f, 1380f, 12),
            cNode("cave_stone_4", ResourceNodeKind.STONE_ROCK, 1920f, 1340f, 12),
            cNode("cave_stone_5", ResourceNodeKind.STONE_ROCK, 330f, 1140f, 12),
            cNode("cave_stone_6", ResourceNodeKind.STONE_ROCK, 2070f, 1140f, 12),
            cNode("cave_stone_7", ResourceNodeKind.STONE_ROCK, 1200f, 1150f, 12),
            // West & East Ore Galleries (Bijih Besi)
            cNode("cave_iron_1", ResourceNodeKind.IRON_VEIN, 360f, 890f, 16),
            cNode("cave_iron_2", ResourceNodeKind.IRON_VEIN, 620f, 940f, 16),
            cNode("cave_iron_3", ResourceNodeKind.IRON_VEIN, 810f, 820f, 16),
            cNode("cave_iron_4", ResourceNodeKind.IRON_VEIN, 410f, 660f, 16),
            cNode("cave_iron_5", ResourceNodeKind.IRON_VEIN, 2040f, 890f, 16),
            cNode("cave_iron_6", ResourceNodeKind.IRON_VEIN, 1780f, 940f, 16),
            cNode("cave_iron_7", ResourceNodeKind.IRON_VEIN, 1590f, 820f, 16),
            cNode("cave_iron_8", ResourceNodeKind.IRON_VEIN, 1990f, 660f, 16),
            // Central-North Gold Veins (Bijih Emas)
            cNode("cave_gold_1", ResourceNodeKind.GOLD_VEIN, 970f, 950f, 22),
            cNode("cave_gold_2", ResourceNodeKind.GOLD_VEIN, 1430f, 950f, 22),
            cNode("cave_gold_3", ResourceNodeKind.GOLD_VEIN, 860f, 590f, 22),
            cNode("cave_gold_4", ResourceNodeKind.GOLD_VEIN, 1540f, 590f, 22),
            cNode("cave_gold_5", ResourceNodeKind.GOLD_VEIN, 470f, 420f, 22),
            cNode("cave_gold_6", ResourceNodeKind.GOLD_VEIN, 1930f, 420f, 22),
            // Deep North Crystal Vault (Kristal Murni)
            cNode("cave_crys_1", ResourceNodeKind.CRYSTAL_VEIN, 1200f, 610f, 30),
            cNode("cave_crys_2", ResourceNodeKind.CRYSTAL_VEIN, 990f, 380f, 30),
            cNode("cave_crys_3", ResourceNodeKind.CRYSTAL_VEIN, 1410f, 380f, 30),
            cNode("cave_crys_4", ResourceNodeKind.CRYSTAL_VEIN, 690f, 300f, 30),
            cNode("cave_crys_5", ResourceNodeKind.CRYSTAL_VEIN, 1710f, 300f, 30)
        )
    }

    fun isBlockedInMiningCave(x: Float, y: Float, caveNodes: List<ResourceNode>): Boolean {
        if (x < MiningCaveBounds.FLOOR_LEFT || x > MiningCaveBounds.FLOOR_RIGHT ||
            y < MiningCaveBounds.FLOOR_TOP || y > MiningCaveBounds.FLOOR_BOTTOM
        ) return true
        for (n in caveNodes) {
            if (n.isDepleted) continue
            if (hitCircle(x, y, n.x, n.y - 10f, 34f)) return true
        }
        for ((cx, cy) in MiningCaveBounds.mineCrates) {
            if (hitBox(x, y, cx, cy - 38f, 30f, cy + 8f)) return true
        }
        return false
    }
}
