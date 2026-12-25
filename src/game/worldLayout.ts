import { CHRISTMAS_EVENT, MONSTER_SPECIES } from '../data/combatCatalog';
import type {
  MonsterSpeciesId,
  PanelId,
  ResourceNodeKind,
  WorldMonster,
  WorldResourceNode,
} from '../data/types';

export const WORLD_BOUNDS = {
  WIDTH: 14000,
  HEIGHT: 9600,
  SPAWN_X: 4220,
  SPAWN_Y: 2960,
  ESTATE_GATE_X: 3560,
  ESTATE_GATE_Y: 3120,
  LAKE_CENTER_X: 4980,
  LAKE_CENTER_Y: 3920,
  LAKE_RX: 420,
  LAKE_RY: 290,
  DOCK_X: 4720,
  DOCK_Y: 3680,
};

export function getEstateBounds(houseLevel: number) {
  const step = Math.max(0, Math.min(11, houseLevel - 1));
  const width = 2200 + step * 240;
  const height = 1600 + step * 180;
  return {
    width,
    height,
    spawnX: Math.round(width * 0.5),
    spawnY: height - 180,
    exitX: Math.round(width * 0.5),
    exitY: height - 70,
    houseX: Math.round(width * 0.5),
    houseY: 420,
    houseDoorX: Math.round(width * 0.5),
    houseDoorY: 490,
  };
}

export const HOUSE_INTERIOR_BOUNDS = {
  WIDTH: 1600,
  HEIGHT: 900,
  GRID_COLS: 16,
  GRID_ROWS: 8,
  CELL_W: 88,
  CELL_H: 88,
  OFFSET_X: 96,
  OFFSET_Y: 136,
  SPAWN_X: 800,
  SPAWN_Y: 740,
  EXIT_X: 800,
  EXIT_Y: 825,
};

export const MINING_CAVE_BOUNDS = {
  WIDTH: 2400,
  HEIGHT: 1700,
  SPAWN_X: 1200,
  SPAWN_Y: 1480,
  EXIT_X: 1200,
  EXIT_Y: 1580,
};

export interface WorldKioskDef {
  id: string;
  label: string;
  panel: PanelId;
  x: number;
  y: number;
  sprite: string;
  width: number;
  height: number;
}

export const WORLD_KIOSKS: WorldKioskDef[] = [
  { id: 'kiosk_weapon', label: 'Bengkel Senjata', panel: 'KIOSK_WEAPON', x: 3860, y: 2660, sprite: 'spr_stall_weapon', width: 156, height: 156 },
  { id: 'kiosk_seed', label: 'Kios Benih ∞', panel: 'KIOSK_SEED', x: 4520, y: 2660, sprite: 'spr_stall_produce', width: 156, height: 156 },
  { id: 'kiosk_magic', label: 'Kios Ramuan & Portal', panel: 'KIOSK_MAGIC', x: 4720, y: 2880, sprite: 'spr_stall_magic', width: 156, height: 156 },
  { id: 'kiosk_wood_shop', label: 'Pondok Tukang Kayu', panel: 'WORKSHOP_WOOD', x: 3740, y: 3320, sprite: 'spr_bldg_wood_workshop', width: 210, height: 190 },
  { id: 'kiosk_stone_shop', label: 'Pondok Tukang Batu', panel: 'WORKSHOP_STONE', x: 4060, y: 3420, sprite: 'spr_bldg_stone_workshop', width: 210, height: 190 },
  { id: 'kiosk_quest', label: 'Papan Misi Desa', panel: 'QUESTS', x: 4040, y: 2840, sprite: 'spr_prop_notice_board', width: 88, height: 96 },
  { id: 'kiosk_trade', label: 'Pasar Dagang', panel: 'TRADE', x: 4440, y: 3120, sprite: 'spr_struct_market', width: 185, height: 175 },
  { id: 'kiosk_rank', label: 'Monumen Peringkat', panel: 'RANK', x: 4220, y: 2540, sprite: 'spr_struct_monument', width: 132, height: 172 },
];

export const MINE_ENTRANCES = [
  { id: 'mine_0', name: 'Gua Tambang Desa', x: 5260, y: 2380 },
  { id: 'mine_1', name: 'Gua Tambang Emas Utara', x: 4480, y: 740 },
  { id: 'mine_2', name: 'Gua Kristal Timur', x: 9380, y: 3060 },
  { id: 'mine_3', name: 'Gua Reruntuhan Barat', x: 2420, y: 6920 },
  { id: 'mine_4', name: 'Gua Gletser Utara', x: 11260, y: 1180 },
];

export interface BiomeZone {
  name: string;
  subtitle: string;
  color: string;
  key: 'meadow' | 'sakura' | 'forest' | 'crystal' | 'snow' | 'savanna' | 'ruins' | 'volcanic' | 'coast' | 'marsh';
}

export function getBiomeAt(x: number, y: number): BiomeZone {
  if (x >= 3350 && x <= 5350 && y >= 2250 && y <= 3950) {
    if (Math.hypot(x - WORLD_BOUNDS.LAKE_CENTER_X, y - WORLD_BOUNDS.LAKE_CENTER_Y) < 560) {
      return { name: 'Danau & Dermaga', subtitle: 'Zona Damai • Spot Pancing', color: '#167B9E', key: 'coast' };
    }
    return { name: 'Alun-Alun Desa', subtitle: 'Zona Damai • Pusat Lembah', color: '#B87B14', key: 'meadow' };
  }
  if (x >= 2000 && x < 3350 && y >= 2250 && y <= 3850) {
    return { name: 'Taman Sakura Barat', subtitle: 'Lv.1–3 • Hutan Sakura', color: '#D97296', key: 'sakura' };
  }
  if (y < 2050 && x < 3400) {
    return { name: 'Hutan Pinus Utara', subtitle: 'Lv.2–5 • Rimba Pinus', color: '#2E6A4F', key: 'forest' };
  }
  if (y < 2050 && x >= 3400 && x < 6200) {
    return { name: 'Tambang Emas Purba', subtitle: 'Lv.5–8 • Tambang Terbuka', color: '#C98A1A', key: 'ruins' };
  }
  if (y < 2400 && x >= 6200 && x < 9800) {
    return { name: 'Puncak Salju Abadi', subtitle: 'Lv.16–22 • Tundra Salju', color: '#5A9BD4', key: 'snow' };
  }
  if (y < 2600 && x >= 9800) {
    return { name: 'Gletser Utara Agung', subtitle: 'Lv.22–30 • Wilayah Kronos', color: '#4E7BB8', key: 'snow' };
  }
  if (x < 2400 && y >= 2050 && y < 5600) {
    return { name: 'Hutan Purba Barat', subtitle: 'Lv.1–5 • Rimba Liar', color: '#3B7A43', key: 'forest' };
  }
  if (x < 5000 && y >= 5600) {
    return { name: 'Reruntuhan Golem', subtitle: 'Lv.6–10 • Puing Purba', color: '#7D746B', key: 'ruins' };
  }
  if (x >= 5000 && x < 7600 && y >= 7200) {
    return { name: 'Pantai Zamrud', subtitle: 'Lv.4–7 • Pesisir Karang', color: '#1D9A9E', key: 'coast' };
  }
  if (x >= 7600 && x < 10400 && y >= 6800) {
    return { name: 'Rawa Aether', subtitle: 'Lv.8–14 • Kuil Tenggelam', color: '#5A4DA8', key: 'marsh' };
  }
  if (x >= 10400 && y >= 6200) {
    return { name: 'Kawah Naga Agung', subtitle: 'Lv.15–30 • Zona Vulkanik', color: '#C4452D', key: 'volcanic' };
  }
  if (x >= 10400 && y >= 3900 && y < 6200) {
    return { name: 'Ngarai Obsidian', subtitle: 'Lv.13–24 • Tebing Gelap', color: '#593F5E', key: 'volcanic' };
  }
  if (x >= 7800 && x < 10600 && y >= 2400 && y < 4400) {
    return { name: 'Dataran Kristal', subtitle: 'Lv.8–14 • Arena Titan', color: '#1E88B5', key: 'crystal' };
  }
  if (x >= 7800 && x < 10600 && y >= 4400 && y < 6800) {
    return { name: 'Sabana Oasis Surya', subtitle: 'Lv.9–14 • Gurun Emas', color: '#C48A34', key: 'savanna' };
  }
  if (x >= 5350 && x < 7800 && y >= 2050 && y < 4500) {
    return { name: 'Rimba Goblin', subtitle: 'Lv.1–5 • Hutan Timur', color: '#2F8A4B', key: 'forest' };
  }
  return { name: 'Hutan Kabut Kuno', subtitle: 'Lv.4–8 • Hutan Beringin', color: '#476A58', key: 'forest' };
}

export function isPointInWater(x: number, y: number): boolean {
  // Central Lake near Alun-Alun
  const dx = (x - WORLD_BOUNDS.LAKE_CENTER_X) / WORLD_BOUNDS.LAKE_RX;
  const dy = (y - WORLD_BOUNDS.LAKE_CENTER_Y) / WORLD_BOUNDS.LAKE_RY;
  if (dx * dx + dy * dy < 1.0) {
    // Exclude wooden dock
    if (x >= 4590 && x <= 4820 && y >= 3610 && y <= 3760) return false;
    return true;
  }
  // Southern Ocean / Pantai Zamrud shoreline
  if (y > 8850) return true;
  // Oasis pool in Savanna
  const odx = (x - 9520) / 220;
  const ody = (y - 5480) / 150;
  if (odx * odx + ody * ody < 1.0) return true;
  return false;
}

export function findNearbyFishingSpot(x: number, y: number): { castX: number; castY: number } | null {
  const dirs = [
    [1, 0], [-1, 0], [0, 1], [0, -1],
    [0.7, 0.7], [-0.7, 0.7], [0.7, -0.7], [-0.7, -0.7],
  ];
  for (const dist of [75, 115, 155]) {
    for (const [dx, dy] of dirs) {
      const cx = x + dx * dist;
      const cy = y + dy * dist;
      if (isPointInWater(cx, cy)) {
        return { castX: cx, castY: cy };
      }
    }
  }
  return null;
}

function pickTreeVariantForPos(x: number, y: number, idx: number): number {
  const biome = getBiomeAt(x, y);
  if (biome.key === 'sakura') return 4; // sakura
  if (biome.key === 'snow') return idx % 2 === 0 ? 5 : 8; // snow / ice
  if (biome.key === 'savanna' || biome.key === 'coast') return 3; // palm
  if (biome.key === 'volcanic') return idx % 2 === 0 ? 7 : 10; // ember / dead
  if (biome.key === 'marsh') return idx % 2 === 0 ? 6 : 11; // swamp / mushroom
  if (biome.key === 'meadow') return idx % 3 === 0 ? 9 : idx % 2; // apple / oak / pine
  return idx % 3 === 0 ? 2 : idx % 2; // maple / oak / pine
}

export function createInitialWorldResources(): WorldResourceNode[] {
  const nodes: WorldResourceNode[] = [];
  let seq = 1;
  const addNode = (kind: ResourceNodeKind, x: number, y: number, maxHp: number) => {
    if (isPointInWater(x, y)) return;
    // Keep village central plaza clear
    if (x > 3620 && x < 4840 && y > 2460 && y < 3520) return;
    nodes.push({
      id: `res_${seq++}`,
      kind,
      x,
      y,
      hp: maxHp,
      maxHp,
      treeVariant: pickTreeVariantForPos(x, y, seq),
      respawnAtMs: 0,
      hitFlashTimer: 0,
    });
  };

  // Deterministic pseudo-random helper so world layout is consistent
  let seed = 42197;
  const rand = () => {
    seed = (seed * 1664525 + 1013904223) >>> 0;
    return seed / 4294967296;
  };

  // Starter groves right around Alun-Alun Desa so players can gather immediately
  const starterTrees: Array<[ResourceNodeKind, number, number, number]> = [
    ['PINE_TREE', 3320, 2660, 4],
    ['PINE_TREE', 3220, 2820, 4],
    ['OAK_TREE', 3180, 3040, 6],
    ['OAK_TREE', 3340, 3360, 6],
    ['PINE_TREE', 5060, 2580, 4],
    ['OAK_TREE', 5240, 2760, 6],
    ['PINE_TREE', 5140, 3060, 4],
    ['OAK_TREE', 4940, 2420, 6],
    ['PINE_TREE', 3960, 2240, 4],
    ['OAK_TREE', 4320, 2180, 6],
    ['PINE_TREE', 4640, 2220, 4],
    ['OAK_TREE', 3820, 3780, 6],
    ['PINE_TREE', 4180, 3860, 4],
  ];
  for (const [k, x, y, hp] of starterTrees) addNode(k, x, y, hp);

  // Starter stone & iron veins close to village
  const starterOres: Array<[ResourceNodeKind, number, number, number]> = [
    ['STONE_ROCK', 5080, 2320, 5],
    ['STONE_ROCK', 5220, 2240, 5],
    ['IRON_VEIN', 5380, 2440, 8],
    ['STONE_ROCK', 3480, 2340, 5],
    ['IRON_VEIN', 3380, 2180, 8],
    ['STONE_ROCK', 4380, 3960, 5],
  ];
  for (const [k, x, y, hp] of starterOres) addNode(k, x, y, hp);

  // Clustered groves across the entire 14000x9600 continent
  const groveCenters: Array<[number, number, ResourceNodeKind, number]> = [
    [2560, 2960, 'OAK_TREE', 10], // Sakura
    [1300, 1550, 'PINE_TREE', 12], // North Pine
    [1720, 4180, 'OAK_TREE', 12], // West Forest
    [6040, 2860, 'PINE_TREE', 12], // Rimba Goblin
    [6620, 5200, 'IRONWOOD_TREE', 12], // Hutan Kabut
    [5750, 5880, 'IRONWOOD_TREE', 10], // South Forest
    [9550, 1480, 'PINE_TREE', 10], // Snow Pine
    [7560, 4580, 'OAK_TREE', 10], // Savanna Edge
    [8800, 7700, 'IRONWOOD_TREE', 10], // Marsh
    [11400, 5300, 'IRONWOOD_TREE', 8], // Obsidian
  ];
  for (const [cx, cy, kind, count] of groveCenters) {
    const hp = kind === 'PINE_TREE' ? 4 : kind === 'OAK_TREE' ? 6 : 9;
    for (let i = 0; i < count; i++) {
      const ang = rand() * Math.PI * 2;
      const dist = 70 + rand() * 520;
      addNode(kind, Math.round(cx + Math.cos(ang) * dist), Math.round(cy + Math.sin(ang) * dist), hp);
    }
  }

  // Ore & crystal clusters across mining zones
  const oreCenters: Array<[number, number, ResourceNodeKind, number]> = [
    [4480, 620, 'GOLD_VEIN', 9],
    [3900, 740, 'IRON_VEIN', 8],
    [1360, 3780, 'STONE_ROCK', 8],
    [5780, 1280, 'IRON_VEIN', 8],
    [9400, 3260, 'CRYSTAL_VEIN', 10],
    [11800, 1200, 'CRYSTAL_VEIN', 10],
    [2820, 7480, 'GOLD_VEIN', 8],
    [4200, 6400, 'IRON_VEIN', 8],
    [11800, 7500, 'CRYSTAL_VEIN', 9],
    [9700, 5600, 'GOLD_VEIN', 7],
  ];
  for (const [cx, cy, kind, count] of oreCenters) {
    const hp = kind === 'STONE_ROCK' ? 5 : kind === 'IRON_VEIN' ? 8 : kind === 'GOLD_VEIN' ? 11 : 14;
    for (let i = 0; i < count; i++) {
      const ang = rand() * Math.PI * 2;
      const dist = 60 + rand() * 440;
      addNode(kind, Math.round(cx + Math.cos(ang) * dist), Math.round(cy + Math.sin(ang) * dist), hp);
    }
  }

  return nodes;
}

export function createMiningCaveNodes(): WorldResourceNode[] {
  const nodes: WorldResourceNode[] = [];
  const layout: Array<[ResourceNodeKind, number, number]> = [
    ['STONE_ROCK', 560, 440], ['STONE_ROCK', 780, 380], ['IRON_VEIN', 1040, 340],
    ['IRON_VEIN', 1360, 360], ['GOLD_VEIN', 1680, 400], ['CRYSTAL_VEIN', 1940, 460],
    ['STONE_ROCK', 440, 740], ['IRON_VEIN', 720, 680], ['GOLD_VEIN', 1020, 640],
    ['CRYSTAL_VEIN', 1320, 660], ['GOLD_VEIN', 1640, 700], ['CRYSTAL_VEIN', 1960, 760],
    ['IRON_VEIN', 520, 1020], ['GOLD_VEIN', 860, 980], ['CRYSTAL_VEIN', 1200, 940],
    ['CRYSTAL_VEIN', 1540, 980], ['GOLD_VEIN', 1880, 1040],
    ['STONE_ROCK', 640, 1280], ['IRON_VEIN', 940, 1260], ['IRON_VEIN', 1480, 1260],
    ['GOLD_VEIN', 1780, 1300],
  ];
  layout.forEach(([kind, x, y], idx) => {
    const hp = kind === 'STONE_ROCK' ? 5 : kind === 'IRON_VEIN' ? 8 : kind === 'GOLD_VEIN' ? 11 : 14;
    nodes.push({
      id: `cave_node_${idx + 1}`,
      kind,
      x,
      y,
      hp,
      maxHp: hp,
      treeVariant: 0,
      respawnAtMs: 0,
      hitFlashTimer: 0,
    });
  });
  return nodes;
}

export function createInitialMonsters(): WorldMonster[] {
  const list: WorldMonster[] = [];
  let idx = 1;
  const spawn = (speciesId: MonsterSpeciesId, x: number, y: number) => {
    const def = MONSTER_SPECIES[speciesId];
    list.push({
      id: `mon_${idx++}`,
      speciesId,
      homeX: x,
      homeY: y,
      x,
      y,
      patrolTargetX: x,
      patrolTargetY: y,
      hp: def.maxHp,
      maxHp: def.maxHp,
      facing: 'DOWN',
      isMoving: false,
      isAggro: false,
      attackCooldown: 0,
      windupTimer: 0,
      hitFlashTimer: 0,
      respawnAtMs: 0,
      animTime: idx * 0.4,
    });
  };

  // Near Alun-Alun Outskirts (Lv.1-3 — easy to find right away!)
  spawn('FOREST_SLIME', 5460, 2860);
  spawn('FOREST_SLIME', 5680, 3120);
  spawn('WILD_SHROOM', 5540, 3420);
  spawn('WILD_SHROOM', 3120, 2920);
  spawn('FOREST_SLIME', 3020, 3360);
  spawn('BANDIT_RAT', 5880, 2680);
  spawn('GOBLIN_RAIDER', 6120, 2940);
  spawn('GOBLIN_RAIDER', 6360, 2720);
  spawn('GIANT_HORNET', 6280, 3320);

  // Hutan Purba Barat (Lv.1-5)
  spawn('FOREST_SLIME', 1420, 2980);
  spawn('WILD_SHROOM', 1180, 3360);
  spawn('BANDIT_RAT', 1040, 3760);
  spawn('GOBLIN_RAIDER', 1320, 4120);
  spawn('MOSSY_BOAR', 980, 4580);
  spawn('SHADOW_WOLF', 1480, 4920);

  // Hutan Pinus Utara (Lv.2-5)
  spawn('CAVE_BAT', 1240, 1180);
  spawn('CAVE_BAT', 2180, 1280);
  spawn('GIANT_HORNET', 1680, 1480);
  spawn('MOSSY_BOAR', 1940, 1740);
  spawn('SHADOW_WOLF', 2460, 1420);

  // Tambang Emas Purba (Lv.5-8)
  spawn('BANDIT_RAT', 3820, 820);
  spawn('ANCIENT_SKELETON', 4280, 920);
  spawn('ANCIENT_SKELETON', 4880, 860);
  spawn('STONE_GOLEM', 4520, 520);

  // Hutan Kabut Kuno (Lv.4-8)
  spawn('FROG_WARRIOR', 5880, 4920);
  spawn('MOSSY_BOAR', 6340, 5140);
  spawn('EMERALD_COBRA', 6740, 5420);
  spawn('VENOM_SPIDER', 6120, 5780);
  spawn('SHADOW_WOLF', 6920, 5880);
  spawn('ANCIENT_TREANT', 6540, 6240);

  // Pantai Zamrud (Lv.4-7)
  spawn('FROG_WARRIOR', 6080, 7880);
  spawn('FROG_WARRIOR', 6580, 8180);
  spawn('WATER_ELEMENTAL', 6940, 7960);

  // Reruntuhan Golem (Lv.6-9)
  spawn('ANCIENT_SKELETON', 3860, 6120);
  spawn('VENOM_SPIDER', 4420, 6260);
  spawn('STONE_GOLEM', 4160, 6680);
  spawn('STONE_GOLEM', 3480, 6920);
  spawn('ORC_WARLORD', 4680, 6940);

  // Dataran Kristal (Lv.9-13)
  spawn('STONE_GOLEM', 8620, 3240);
  spawn('SKY_GRIFFIN', 9120, 2940);
  spawn('STONE_GARGOYLE', 9440, 3680);
  spawn('ORC_WARLORD', 8840, 3860);

  // Sabana Oasis Surya (Lv.9-14)
  spawn('EMERALD_COBRA', 8820, 5140);
  spawn('DESERT_SCORPION', 9240, 5320);
  spawn('CURSED_MUMMY', 9860, 5580);
  spawn('SKY_GRIFFIN', 9540, 6080);

  // Rawa Aether (Lv.8-14)
  spawn('WATER_ELEMENTAL', 8420, 7480);
  spawn('ANCIENT_TREANT', 8860, 7820);
  spawn('SHADOW_NECROMANCER', 9420, 8120);

  // Ngarai Obsidian (Lv.14-24)
  spawn('MINOTAUR_BERSERKER', 11260, 4980);
  spawn('STONE_GARGOYLE', 11840, 5240);
  spawn('DARK_KNIGHT', 12280, 5680);

  // Kawah Naga Agung (Lv.15-30)
  spawn('FLAME_WYVERN', 11340, 7180);
  spawn('FLAME_WYVERN', 12460, 7420);
  spawn('MINOTAUR_BERSERKER', 11680, 7920);
  spawn('INFERNAL_DEMON', 12680, 8240);

  // Puncak Salju & Gletser Utara (Lv.17-27)
  spawn('FROST_YETI', 7840, 1520);
  spawn('ICE_ELEMENTAL', 8740, 1340);
  spawn('ARMORED_POLAR_BEAR', 10540, 1460);
  spawn('ICE_ELEMENTAL', 11240, 1740);
  spawn('DARK_KNIGHT', 11880, 1080);

  // Seasonal Event Natal Gift Goblins!
  if (CHRISTMAS_EVENT.isActive()) {
    spawn('GIFT_GOBLIN', 4940, 2940);
    spawn('GIFT_GOBLIN', 3420, 2860);
    spawn('GIFT_GOBLIN', 5580, 2620);
    spawn('GIFT_GOBLIN', 4320, 3680);
  }

  return list;
}

export const CHRISTMAS_DECOR_TREES = [
  { x: 4040, y: 2680 },
  { x: 4400, y: 2680 },
  { x: 4220, y: 3180 },
  { x: 3740, y: 2920 },
];

export const CHRISTMAS_SNOWMEN = [
  { x: 4140, y: 2740 },
  { x: 4320, y: 2780 },
  { x: 4480, y: 2960 },
];
