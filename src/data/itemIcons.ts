const ITEM_ICON_MAP: Record<string, string> = {
  // Base resources
  wood_pine: 'ico_wood_pine.webp',
  wood_oak: 'ico_wood_oak.webp',
  wood_iron: 'ico_wood_iron.webp',
  wood_maple: 'ico_wood_maple.webp',
  wood_palm: 'ico_wood_palm.webp',
  wood_sakura: 'ico_wood_sakura.webp',
  wood_snow: 'ico_wood_snow.webp',
  wood_swamp: 'ico_wood_swamp.webp',
  wood_ember: 'ico_wood_ember.webp',
  wood_ice: 'ico_wood_ice.webp',
  wood_apple: 'ico_wood_apple.webp',
  wood_dead: 'ico_wood_dead.webp',
  wood_mushroom: 'ico_wood_mushroom.webp',

  // Planks
  plank_pine: 'ico_plank_pine.webp',
  plank_oak: 'ico_plank_oak.webp',
  plank_maple: 'ico_plank_maple.webp',
  plank_palm: 'ico_plank_palm.webp',
  plank_sakura: 'ico_plank_sakura.webp',
  plank_snow: 'ico_plank_snow.webp',
  plank_swamp: 'ico_plank_swamp.webp',
  plank_ember: 'ico_plank_ember.webp',
  plank_ice: 'ico_plank_ice.webp',
  plank_apple: 'ico_plank_apple.webp',
  plank_dead: 'ico_plank_dead.webp',
  plank_mushroom: 'ico_plank_mushroom.webp',

  // Ores & Stones
  stone: 'ico_stone.webp',
  stone_brick: 'ico_stone_brick.webp',
  iron_ore: 'ico_iron_ore.webp',
  iron_ingot: 'ico_iron_ingot.webp',
  gold_ore: 'ico_gold_ore.webp',
  gold_ingot: 'ico_gold_ingot.webp',
  crystal_shard: 'ico_crystal.webp',

  // Animal products & food
  egg: 'ico_milk_egg.webp',
  milk: 'ico_milk_bottle.webp',
  wool_white: 'ico_wool_white.webp',
  wool_black: 'ico_wool_black.webp',
  rabbit_fur: 'ico_rabbit_fur.webp',
  pigeon_egg: 'ico_pigeon_egg.webp',
  pigeon_feather: 'ico_pigeon_feather.webp',
  river_fish: 'ico_river_fish.webp',
  golden_koi: 'ico_golden_koi.webp',
  bread: 'ico_bread.webp',
  carrot_soup: 'ico_soup.webp',
  royal_stew: 'ico_stew.webp',
  grilled_fish: 'ico_river_fish.webp',
  cheese: 'ico_cheese.webp',
  hero_elixir: 'ico_hero_elixir.webp',
  health_potion: 'ico_health_potion.webp',
  health_potion_mid: 'ico_health_potion_mid.webp',
  health_potion_high: 'ico_health_potion_high.webp',
  mana_potion: 'ico_mana_potion.webp',
  mana_potion_mid: 'ico_mana_potion_mid.webp',
  mana_potion_high: 'ico_mana_potion_high.webp',
  christmas_gift: 'ico_christmas_gift.webp',

  // Estate items
  farm_plot_kit: 'spr_soil_wet.webp',
  pen_chicken: 'spr_chicken_coop.webp',
  pen_sheep: 'spr_pen_sheep.webp',
  pen_rabbit: 'spr_pen_rabbit.webp',
  pen_cow: 'spr_pen_cow.webp',
  pen_pigeon: 'spr_pen_pigeon.webp',

  // Furniture
  furn_chair: 'ico_furn_chair.webp',
  furn_chest: 'ico_furn_chest.webp',
  furn_bookshelf: 'ico_furn_bookshelf.webp',
  furn_wardrobe: 'ico_furn_wardrobe.webp',
  furn_stove: 'ico_furn_stove.webp',
  furn_kitchen_table: 'ico_furn_kitchen_table.webp',
  furn_weapon_rack: 'ico_furn_weapon_rack.webp',
  furn_clock: 'ico_furn_clock.webp',
  furn_bed_single: 'ico_furn_bed_single.webp',
  furn_bed_royal: 'ico_furn_bed_royal.webp',
  furn_dining_table: 'ico_furn_dining_table.webp',
  furn_sofa: 'ico_furn_sofa.webp',
  furn_alchemy: 'ico_furn_alchemy.webp',
  furn_fireplace: 'ico_furn_fireplace.webp',
  furn_rug: 'ico_furn_rug.webp',
  furn_nightstand: 'ico_furn_nightstand.webp',

  // Monster drops
  slime_gel: 'ico_drop_slime_gel.webp',
  goblin_fang: 'ico_drop_goblin_fang.webp',
  shadow_pelt: 'ico_drop_shadow_pelt.webp',
  ancient_bone: 'ico_drop_ancient_bone.webp',
  golem_core: 'ico_drop_golem_core.webp',
  dragon_scale: 'ico_drop_dragon_scale.webp',
  boss_relic: 'ico_drop_boss_relic.webp',
  loot_spore_cap: 'ico_loot_spore_cap.webp',
  loot_thief_dagger: 'ico_loot_thief_dagger.webp',
  loot_bat_wing: 'ico_loot_bat_wing.webp',
  loot_hornet_stinger: 'ico_loot_hornet_stinger.webp',
  loot_frog_spear: 'ico_loot_frog_spear.webp',
  loot_boar_tusk: 'ico_loot_boar_tusk.webp',
  loot_cobra_fang: 'ico_loot_cobra_fang.webp',
  loot_spider_silk: 'ico_loot_spider_silk.webp',
  loot_tide_orb: 'ico_loot_tide_orb.webp',
  loot_treant_heartwood: 'ico_loot_treant_heartwood.webp',
  loot_orc_war_totem: 'ico_loot_orc_war_totem.webp',
  loot_scorpion_tail: 'ico_loot_scorpion_tail.webp',
  loot_cursed_scarab: 'ico_loot_cursed_scarab.webp',
  loot_griffin_feather: 'ico_loot_griffin_feather.webp',
  loot_arcane_tablet: 'ico_loot_arcane_tablet.webp',
  loot_minotaur_horn: 'ico_loot_minotaur_horn.webp',
  loot_yeti_horn: 'ico_loot_yeti_horn.webp',
  loot_frost_crystal: 'ico_loot_frost_crystal.webp',
  loot_polar_plate: 'ico_loot_polar_plate.webp',
  loot_void_orb: 'ico_loot_void_orb.webp',
  loot_dark_ingot: 'ico_loot_dark_ingot.webp',
  loot_demon_horn: 'ico_loot_demon_horn.webp',
};

const CROP_ICON_IDS = new Set([
  'wheat', 'carrot', 'tomato', 'pumpkin', 'potato', 'corn', 'cabbage', 'lettuce',
  'onion', 'garlic', 'radish', 'broccoli', 'cucumber', 'eggplant', 'chili', 'mushroom',
  'strawberry', 'blueberry', 'watermelon', 'melon', 'apple', 'banana', 'cherry', 'grape',
  'lemon', 'orange', 'peach', 'pear', 'mango', 'pineapple', 'coconut', 'starfruit',
]);

export function getItemIconUrl(itemId: string): string {
  if (ITEM_ICON_MAP[itemId]) {
    return `/assets/${ITEM_ICON_MAP[itemId]}`;
  }
  if (itemId.startsWith('seed_')) {
    const cropKey = itemId.slice(5);
    if (CROP_ICON_IDS.has(cropKey)) {
      return `/assets/ico_seed_${cropKey}.webp`;
    }
    return '/assets/ico_seed_wheat.webp';
  }
  if (CROP_ICON_IDS.has(itemId)) {
    return `/assets/ico_crop_${itemId}.webp`;
  }
  if (itemId === 'sword_christmas') {
    return '/assets/ico_sword_christmas.webp';
  }
  if (itemId === 'staff_christmas') {
    return '/assets/ico_staff_christmas.webp';
  }
  if (itemId.startsWith('sword_')) {
    const idx = parseInt(itemId.slice(6), 10);
    if (!Number.isNaN(idx) && idx >= 1 && idx <= 30) {
      return `/assets/ico_sword_${String(idx).padStart(2, '0')}.webp`;
    }
    return '/assets/ico_sword_01.webp';
  }
  if (itemId.startsWith('staff_')) {
    const idx = parseInt(itemId.slice(6), 10);
    if (!Number.isNaN(idx) && idx >= 1 && idx <= 30) {
      return `/assets/ico_staff_${String(idx).padStart(2, '0')}.webp`;
    }
    return '/assets/ico_staff_01.webp';
  }
  return '/assets/ico_gold_pouch.webp';
}
