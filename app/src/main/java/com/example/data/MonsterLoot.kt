package com.example.data

import kotlin.random.Random

/** Signature loot per monster species. Each kill has a 20% chance to drop loot (80% nothing). */
object MonsterLoot {
    const val DROP_CHANCE = 0.20f
    const val MAX_LUK_BONUS = 0.10f

    /** 20% base; every LUK point adds 0.1% up to +10% (max 30%). */
    fun dropChance(statLuk: Number): Float =
        DROP_CHANCE + (statLuk.toFloat() * 0.001f).coerceIn(0f, MAX_LUK_BONUS)

    /** First = common signature (75% of drops), second = rare signature (25% of drops). */
    private val table: Map<MonsterSpecies, Pair<String, String?>> = mapOf(
        MonsterSpecies.FOREST_SLIME to ("loot_slime_glob" to "loot_venom_vial"),
        MonsterSpecies.WILD_SHROOM to ("loot_spore_cap" to "loot_fairy_dust"),
        MonsterSpecies.BANDIT_RAT to ("loot_thief_dagger" to "loot_coin_pouch"),
        MonsterSpecies.CAVE_BAT to ("loot_bat_wing" to "loot_phantom_fang"),
        MonsterSpecies.GOBLIN_RAIDER to ("loot_patched_hide" to "loot_spiked_club"),
        MonsterSpecies.GIANT_HORNET to ("loot_hornet_stinger" to "loot_honey_drop"),
        MonsterSpecies.FROG_WARRIOR to ("loot_frog_spear" to "loot_toxic_emerald"),
        MonsterSpecies.MOSSY_BOAR to ("loot_boar_tusk" to "loot_moss_rune"),
        MonsterSpecies.SHADOW_WOLF to ("loot_wolf_pelt" to "loot_shadow_claw"),
        MonsterSpecies.EMERALD_COBRA to ("loot_cobra_fang" to "loot_toxic_emerald"),
        MonsterSpecies.ANCIENT_SKELETON to ("loot_cracked_bone" to "loot_skull_helm"),
        MonsterSpecies.VENOM_SPIDER to ("loot_spider_silk" to "loot_cobra_fang"),
        MonsterSpecies.WATER_ELEMENTAL to ("loot_tide_orb" to "loot_spirit_flame"),
        MonsterSpecies.STONE_GOLEM to ("loot_golem_heart" to "loot_rusted_shield"),
        MonsterSpecies.ANCIENT_TREANT to ("loot_treant_heartwood" to "loot_moss_rune"),
        MonsterSpecies.FLAME_WYVERN to ("loot_wyvern_wing" to "loot_wyvern_scale"),
        MonsterSpecies.ORC_WARLORD to ("loot_orc_war_totem" to "loot_fang_necklace"),
        MonsterSpecies.DESERT_SCORPION to ("loot_scorpion_tail" to "loot_scorpion_pincer"),
        MonsterSpecies.CURSED_MUMMY to ("loot_cursed_scarab" to "loot_tomb_key"),
        MonsterSpecies.SKY_GRIFFIN to ("loot_griffin_feather" to null),
        MonsterSpecies.STONE_GARGOYLE to ("loot_arcane_tablet" to "loot_rusted_shield"),
        MonsterSpecies.MINOTAUR_BERSERKER to ("loot_minotaur_horn" to null),
        MonsterSpecies.FROST_YETI to ("loot_yeti_horn" to null),
        MonsterSpecies.ICE_ELEMENTAL to ("loot_frost_crystal" to "loot_amethyst_cluster"),
        MonsterSpecies.ARMORED_POLAR_BEAR to ("loot_polar_plate" to null),
        MonsterSpecies.SHADOW_NECROMANCER to ("loot_void_orb" to "loot_dusk_orb"),
        MonsterSpecies.DARK_KNIGHT to ("loot_dark_ingot" to null),
        MonsterSpecies.INFERNAL_DEMON to ("loot_demon_horn" to "loot_ember_heart"),
    )

    /** Called only after the 20% drop roll succeeded. */
    fun rollSignature(species: MonsterSpecies): String? {
        val (common, rare) = table[species] ?: return null
        if (species == MonsterSpecies.INFERNAL_DEMON && Random.nextFloat() < 0.15f) return "loot_magma_claw"
        return if (rare != null && Random.nextFloat() < 0.25f) rare else common
    }

    fun lootFor(species: MonsterSpecies): List<String> =
        table[species]?.let { listOfNotNull(it.first, it.second) } ?: emptyList()
}
