import type {
  AnimalSpecies,
  CraftRecipeDef,
  CropDef,
  FoodBuffDef,
  HouseTierDef,
  ItemDef,
  LivestockDef,
  NpcDef,
  PlayerSave,
  QuestDef,
  StructureDef,
  WeaponForgeRecipeDef,
} from './types';

// 32 Crops with authentic Indonesian names, growth times, and pricing
const CROP_SPECS: Array<{
  id: string;
  name: string;
  seedPrice: number;
  sellPrice: number;
  growSec: number;
  xp: number;
  accent: string;
}> = [
  { id: 'wheat', name: 'Gandum', seedPrice: 12, sellPrice: 28, growSec: 20, xp: 12, accent: '#E5B84B' },
  { id: 'carrot', name: 'Wortel', seedPrice: 18, sellPrice: 40, growSec: 25, xp: 15, accent: '#E67E22' },
  { id: 'potato', name: 'Kentang', seedPrice: 20, sellPrice: 45, growSec: 28, xp: 16, accent: '#C49A6C' },
  { id: 'radish', name: 'Lobak', seedPrice: 22, sellPrice: 48, growSec: 26, xp: 17, accent: '#D65A6D' },
  { id: 'lettuce', name: 'Selada', seedPrice: 24, sellPrice: 52, growSec: 28, xp: 18, accent: '#6AB04C' },
  { id: 'cabbage', name: 'Kubis', seedPrice: 26, sellPrice: 58, growSec: 32, xp: 20, accent: '#559E54' },
  { id: 'tomato', name: 'Tomat', seedPrice: 30, sellPrice: 68, growSec: 35, xp: 22, accent: '#E74C3C' },
  { id: 'onion', name: 'Bawang Merah', seedPrice: 32, sellPrice: 72, growSec: 36, xp: 23, accent: '#A85C84' },
  { id: 'garlic', name: 'Bawang Putih', seedPrice: 34, sellPrice: 76, growSec: 38, xp: 24, accent: '#E8DFD1' },
  { id: 'corn', name: 'Jagung', seedPrice: 38, sellPrice: 86, growSec: 40, xp: 26, accent: '#F1C40F' },
  { id: 'cucumber', name: 'Timun', seedPrice: 40, sellPrice: 90, growSec: 42, xp: 27, accent: '#2ECC71' },
  { id: 'broccoli', name: 'Brokoli', seedPrice: 44, sellPrice: 98, growSec: 44, xp: 29, accent: '#27AE60' },
  { id: 'eggplant', name: 'Terong', seedPrice: 48, sellPrice: 108, growSec: 46, xp: 31, accent: '#7D3C98' },
  { id: 'chili', name: 'Cabai Merah', seedPrice: 52, sellPrice: 118, growSec: 48, xp: 33, accent: '#C0392B' },
  { id: 'mushroom', name: 'Jamur Emas', seedPrice: 58, sellPrice: 132, growSec: 50, xp: 36, accent: '#D4A359' },
  { id: 'pumpkin', name: 'Labu Emas', seedPrice: 64, sellPrice: 148, growSec: 55, xp: 40, accent: '#D35400' },
  { id: 'strawberry', name: 'Stroberi', seedPrice: 72, sellPrice: 165, growSec: 56, xp: 44, accent: '#E84393' },
  { id: 'blueberry', name: 'Bluberi', seedPrice: 78, sellPrice: 178, growSec: 58, xp: 46, accent: '#3B6FD8' },
  { id: 'apple', name: 'Apel Lembah', seedPrice: 84, sellPrice: 192, growSec: 60, xp: 50, accent: '#D63031' },
  { id: 'orange', name: 'Jeruk Manis', seedPrice: 88, sellPrice: 202, growSec: 62, xp: 52, accent: '#F39C12' },
  { id: 'lemon', name: 'Lemon Segar', seedPrice: 92, sellPrice: 210, growSec: 64, xp: 54, accent: '#F7DC6F' },
  { id: 'pear', name: 'Pir Kristal', seedPrice: 96, sellPrice: 222, growSec: 66, xp: 56, accent: '#B8D44E' },
  { id: 'peach', name: 'Persik Sakura', seedPrice: 105, sellPrice: 245, growSec: 68, xp: 60, accent: '#F5A08B' },
  { id: 'cherry', name: 'Ceri Merah', seedPrice: 112, sellPrice: 260, growSec: 70, xp: 64, accent: '#B8293D' },
  { id: 'banana', name: 'Pisang Tropis', seedPrice: 120, sellPrice: 278, growSec: 72, xp: 68, accent: '#F4D03F' },
  { id: 'grape', name: 'Anggur Bangsawan', seedPrice: 135, sellPrice: 315, growSec: 76, xp: 74, accent: '#8E44AD' },
  { id: 'melon', name: 'Melon Madu', seedPrice: 150, sellPrice: 350, growSec: 80, xp: 82, accent: '#A8E063' },
  { id: 'watermelon', name: 'Semangka Agung', seedPrice: 168, sellPrice: 392, growSec: 84, xp: 90, accent: '#27AE60' },
  { id: 'mango', name: 'Mangga Surya', seedPrice: 185, sellPrice: 435, growSec: 88, xp: 98, accent: '#F39C12' },
  { id: 'pineapple', name: 'Nanas Emas', seedPrice: 210, sellPrice: 495, growSec: 92, xp: 108, accent: '#D4AC0D' },
  { id: 'coconut', name: 'Kelapa Pantai', seedPrice: 240, sellPrice: 560, growSec: 96, xp: 120, accent: '#8E623B' },
  { id: 'starfruit', name: 'Belimbing Aether', seedPrice: 320, sellPrice: 760, growSec: 110, xp: 160, accent: '#F7DC6F' },
];

export const CROPS: CropDef[] = CROP_SPECS.map((c) => ({
  id: c.id,
  seedId: `seed_${c.id}`,
  harvestId: c.id,
  name: c.name,
  growSeconds: c.growSec,
  minYield: 2,
  maxYield: 4,
  xpReward: c.xp,
  accentHex: c.accent,
}));

export const CROP_BY_ID: Record<string, CropDef> = Object.fromEntries(CROPS.map((c) => [c.id, c]));
export const CROP_BY_SEED: Record<string, CropDef> = Object.fromEntries(CROPS.map((c) => [c.seedId, c]));

// 30 Swords + Christmas Sword & 30 Staves + Christmas Staff
const SWORD_NAMES = [
  'Pedang Kayu Latihan', 'Pedang Tembaga', 'Pedang Besi Rimba', 'Pedang Baja Lembah', 'Pedang Ksatria Desa',
  'Pedang Perak Bulan', 'Pedang Zamrud', 'Pedang Angin Timur', 'Pedang Api Kawah', 'Pedang Kristal Biru',
  'Pedang Bayangan Serigala', 'Pedang Pemburu Goblin', 'Pedang Golem Purba', 'Pedang Aether Murni', 'Pedang Sabana Surya',
  'Pedang Es Gletser', 'Pedang Badai Petir', 'Pedang Racun Kobra', 'Pedang Garuda Emas', 'Pedang Ksatria Suci',
  'Pedang Wyvern Merah', 'Pedang Obsidian Tajam', 'Pedang Bintang Utara', 'Pedang Raja Minotaur', 'Pedang Jiwa Kuno',
  'Pedang Aurora Kutub', 'Pedang Gerhana Malam', 'Pedang Naga Ignis', 'Pedang Kronos Abyssal', 'Excalibur Lembah Agung',
];

const STAFF_NAMES = [
  'Tongkat Ranting Pemula', 'Tongkat Kayu Pinus', 'Tongkat Kaca Hutan', 'Tongkat Batu Rune', 'Tongkat Zamrud Rimba',
  'Tongkat Bulan Perak', 'Tongkat Api Kecil', 'Tongkat Embun Danau', 'Tongkat Kristal Biru', 'Tongkat Aether Lembah',
  'Tongkat Badai Angin', 'Tongkat Sinar Surya', 'Tongkat Kabut Kuno', 'Tongkat Es Tundra', 'Tongkat Petir Langit',
  'Tongkat Racun Rawa', 'Tongkat Suci Kuil', 'Tongkat Jiwa Serigala', 'Tongkat Api Wyvern', 'Tongkat Obsidian Gelap',
  'Tongkat Bintang Sakura', 'Tongkat Titan Kristal', 'Tongkat Gerhana Ungu', 'Tongkat Aurora Utara', 'Tongkat Nekromanser',
  'Tongkat Komet Aether', 'Tongkat Singgasana Es', 'Tongkat Naga Ignis', 'Tongkat Kehampaan Kronos', 'Tongkat Agung Astral',
];

const ELEMENTS: Array<WeaponForgeRecipeDef['element']> = [
  undefined, undefined, undefined, 'FIRE', 'ICE', 'LIGHTNING', 'POISON', 'HOLY', 'VOID',
];

export const WEAPON_RECIPES: WeaponForgeRecipeDef[] = [
  ...SWORD_NAMES.map((name, i): WeaponForgeRecipeDef => {
    const tier = i + 1;
    const id = `sword_${String(tier).padStart(2, '0')}`;
    const ingredients: Record<string, number> =
      tier <= 5
        ? { wood_pine: 3 + tier * 2, stone: 2 + tier }
        : tier <= 12
        ? { iron_ingot: 2 + tier, wood_oak: 4 + tier, goblin_fang: Math.max(1, tier - 5) }
        : tier <= 20
        ? { gold_ingot: 2 + Math.floor(tier / 2), crystal_shard: 2 + (tier - 10), golem_core: Math.max(1, tier - 12) }
        : { gold_ingot: 6 + tier - 18, crystal_shard: 8 + (tier - 18) * 2, dragon_scale: Math.max(1, tier - 20) };
    return {
      weaponItemId: id,
      name,
      weaponType: 'sword',
      tier,
      goldCost: Math.round(120 * Math.pow(1.24, tier - 1)),
      ingredients,
      attackBonus: 8 + tier * 7 + Math.floor(tier * tier * 0.45),
      magicBonus: Math.floor(tier * 1.5),
      critBonus: Math.min(35, 4 + Math.floor(tier * 1.1)),
      element: tier >= 6 ? ELEMENTS[tier % ELEMENTS.length] : undefined,
      description: `Pedang Tier ${tier} ditempa di Bengkel Senjata Lembah Agung.`,
    };
  }),
  ...STAFF_NAMES.map((name, i): WeaponForgeRecipeDef => {
    const tier = i + 1;
    const id = `staff_${String(tier).padStart(2, '0')}`;
    const ingredients: Record<string, number> =
      tier <= 5
        ? { wood_pine: 4 + tier * 2, stone: 2 + tier }
        : tier <= 12
        ? { wood_oak: 5 + tier, iron_ingot: 2 + Math.floor(tier / 2), crystal_shard: Math.max(1, tier - 4) }
        : tier <= 20
        ? { wood_iron: 4 + Math.floor(tier / 2), crystal_shard: 4 + (tier - 10), gold_ingot: 2 + Math.floor(tier / 3) }
        : { crystal_shard: 10 + (tier - 18) * 2, gold_ingot: 6 + (tier - 18), dragon_scale: Math.max(1, tier - 20) };
    return {
      weaponItemId: id,
      name,
      weaponType: 'staff',
      tier,
      goldCost: Math.round(120 * Math.pow(1.24, tier - 1)),
      ingredients,
      attackBonus: 4 + tier * 3,
      magicBonus: 12 + tier * 8 + Math.floor(tier * tier * 0.5),
      critBonus: Math.min(35, 5 + Math.floor(tier * 1.1)),
      element: tier >= 4 ? ELEMENTS[(tier + 2) % ELEMENTS.length] : 'HOLY',
      description: `Tongkat Sihir Tier ${tier} dengan resonansi Aether tinggi.`,
    };
  }),
  {
    weaponItemId: 'sword_christmas',
    name: 'Pedang Kristal Natal Legendaris',
    weaponType: 'sword',
    tier: 25,
    goldCost: 0,
    ingredients: { christmas_gift: 500 },
    attackBonus: 420,
    magicBonus: 90,
    critBonus: 32,
    element: 'ICE',
    description: 'Senjata eksklusif Event Natal dengan tebasan badai salju emas.',
  },
  {
    weaponItemId: 'staff_christmas',
    name: 'Tongkat Bintang Natal Legendaris',
    weaponType: 'staff',
    tier: 25,
    goldCost: 0,
    ingredients: { christmas_gift: 500 },
    attackBonus: 110,
    magicBonus: 460,
    critBonus: 34,
    element: 'HOLY',
    description: 'Tongkat eksklusif Event Natal yang memanggil cahaya bintang musim dingin.',
  },
];

export const WEAPON_BY_ID: Record<string, WeaponForgeRecipeDef> = Object.fromEntries(
  WEAPON_RECIPES.map((w) => [w.weaponItemId, w])
);

const FURNITURE_SPECS: Array<{ id: string; name: string; price: number; desc: string }> = [
  { id: 'furn_chair', name: 'Kursi Kayu Ek', price: 240, desc: 'Kursi nyaman buatan pengrajin desa.' },
  { id: 'furn_chest', name: 'Peti Harta Kayu', price: 380, desc: 'Peti klasik untuk memperindah ruangan.' },
  { id: 'furn_bookshelf', name: 'Rak Buku Perpustakaan', price: 540, desc: 'Penuh gulungan sejarah Lembah Agung.' },
  { id: 'furn_wardrobe', name: 'Lemari Pakaian Ukiran', price: 620, desc: 'Lemari jati untuk koleksi kostummu.' },
  { id: 'furn_stove', name: 'Tungku Dapur Batu', price: 780, desc: 'Kompor batu hangat untuk memasak.' },
  { id: 'furn_kitchen_table', name: 'Meja Dapur', price: 460, desc: 'Meja persiapan bahan pangan segar.' },
  { id: 'furn_weapon_rack', name: 'Rak Pajangan Senjata', price: 860, desc: 'Memamerkan pedang dan tongkat koleksi.' },
  { id: 'furn_clock', name: 'Jam Dinding Pendulum', price: 720, desc: 'Jam antik berdetak tenang di ruang tamu.' },
  { id: 'furn_bed_single', name: 'Ranjang Kayu Hangat', price: 680, desc: 'Tempat istirahat petualang yang nyaman.' },
  { id: 'furn_bed_royal', name: 'Ranjang Kerajaan Emas', price: 2400, desc: 'Ranjang mewah berlapis sutra dan emas.' },
  { id: 'furn_dining_table', name: 'Meja Makan Keluarga', price: 820, desc: 'Meja besar untuk jamuan makan malam.' },
  { id: 'furn_sofa', name: 'Sofa Beludru Hangat', price: 960, desc: 'Sofa empuk di depan perapian.' },
  { id: 'furn_alchemy', name: 'Meja Alkimia Aether', price: 1450, desc: 'Perlengkapan meracik ramuan penyihir.' },
  { id: 'furn_fireplace', name: 'Perapian Batu Klasik', price: 1650, desc: 'Menghangatkan ruangan di malam bersalju.' },
  { id: 'furn_rug', name: 'Karpet Tenun Kerajaan', price: 520, desc: 'Karpet motif emas & zamrud.' },
  { id: 'furn_nightstand', name: 'Meja Nakas Lampu', price: 340, desc: 'Meja kecil di sisi tempat tidur.' },
];

export const FURNITURE_ITEMS = FURNITURE_SPECS;

const BASE_ITEMS: ItemDef[] = [
  // Woods & Planks
  { id: 'wood_pine', name: 'Kayu Pinus', category: 'RESOURCE', sellPrice: 8, iconKey: 'wood_pine', description: 'Kayu serbaguna dari hutan Lembah Agung.' },
  { id: 'wood_oak', name: 'Kayu Ek', category: 'RESOURCE', sellPrice: 14, iconKey: 'wood_oak', description: 'Kayu keras berkualitas untuk bangunan.' },
  { id: 'wood_iron', name: 'Kayu Besi', category: 'RESOURCE', sellPrice: 28, iconKey: 'wood_iron', description: 'Kayu purba sekeras logam.' },
  { id: 'wood_maple', name: 'Kayu Maple', category: 'RESOURCE', sellPrice: 18, iconKey: 'wood_maple', description: 'Kayu bernuansa musim gugur.' },
  { id: 'wood_sakura', name: 'Kayu Sakura', category: 'RESOURCE', sellPrice: 24, iconKey: 'wood_sakura', description: 'Kayu harum dari Taman Sakura Barat.' },
  { id: 'wood_palm', name: 'Kayu Palem', category: 'RESOURCE', sellPrice: 16, iconKey: 'wood_palm', description: 'Kayu lentur pesisir pantai.' },
  { id: 'wood_snow', name: 'Kayu Salju', category: 'RESOURCE', sellPrice: 32, iconKey: 'wood_snow', description: 'Kayu dingin dari puncak salju.' },
  { id: 'plank_pine', name: 'Papan Pinus', category: 'RESOURCE', sellPrice: 22, iconKey: 'plank_pine', description: 'Hasil olahan Pondok Tukang Kayu.' },
  { id: 'plank_oak', name: 'Papan Ek', category: 'RESOURCE', sellPrice: 38, iconKey: 'plank_oak', description: 'Papan kokoh untuk rumah tingkat lanjut.' },
  { id: 'plank_sakura', name: 'Papan Sakura', category: 'RESOURCE', sellPrice: 58, iconKey: 'plank_sakura', description: 'Papan elegan beraroma bunga sakura.' },

  // Stones & Ores
  { id: 'stone', name: 'Batu Granit', category: 'RESOURCE', sellPrice: 10, iconKey: 'stone', description: 'Batu fondasi dari tebing dan gua tambang.' },
  { id: 'stone_brick', name: 'Batu Bata Halus', category: 'RESOURCE', sellPrice: 28, iconKey: 'stone_brick', description: 'Hasil pahatan Pondok Tukang Batu.' },
  { id: 'iron_ore', name: 'Bijih Besi', category: 'RESOURCE', sellPrice: 20, iconKey: 'iron_ore', description: 'Dilebur menjadi Batang Besi.' },
  { id: 'iron_ingot', name: 'Batang Besi', category: 'RESOURCE', sellPrice: 52, iconKey: 'iron_ingot', description: 'Logam utama penempaan senjata dan bangunan.' },
  { id: 'gold_ore', name: 'Bijih Emas', category: 'RESOURCE', sellPrice: 45, iconKey: 'gold_ore', description: 'Bijih mulia dari tambang purba.' },
  { id: 'gold_ingot', name: 'Batang Emas', category: 'RESOURCE', sellPrice: 120, iconKey: 'gold_ingot', description: 'Logam mewah penempaan tier tinggi.' },
  { id: 'crystal_shard', name: 'Kristal Aether', category: 'RESOURCE', sellPrice: 95, iconKey: 'crystal_shard', description: 'Kristal bercahaya penuh energi sihir.' },

  // Animal products & Fish
  { id: 'egg', name: 'Telur Ayam Segar', category: 'ANIMAL_PRODUCT', sellPrice: 35, energyRestore: 14, iconKey: 'egg', description: 'Hasil ternak ayam kampung.' },
  { id: 'milk', name: 'Susu Sapi Murni', category: 'ANIMAL_PRODUCT', sellPrice: 75, energyRestore: 24, iconKey: 'milk', description: 'Susu segar kaya energi.' },
  { id: 'wool_white', name: 'Wol Domba Putih', category: 'ANIMAL_PRODUCT', sellPrice: 88, iconKey: 'wool_white', description: 'Benang wol lembut bernilai tinggi.' },
  { id: 'wool_black', name: 'Wol Domba Hitam', category: 'ANIMAL_PRODUCT', sellPrice: 118, iconKey: 'wool_black', description: 'Wol langka untuk jubah bangsawan.' },
  { id: 'rabbit_fur', name: 'Bulu Kelinci Lembut', category: 'ANIMAL_PRODUCT', sellPrice: 92, iconKey: 'rabbit_fur', description: 'Bulu halus dari kandang kelinci.' },
  { id: 'pigeon_egg', name: 'Telur Merpati', category: 'ANIMAL_PRODUCT', sellPrice: 64, iconKey: 'pigeon_egg', description: 'Telur kecil favorit koki desa.' },
  { id: 'pigeon_feather', name: 'Bulu Merpati Putih', category: 'ANIMAL_PRODUCT', sellPrice: 72, iconKey: 'pigeon_feather', description: 'Bulu ringan untuk panah & pena.' },
  { id: 'river_fish', name: 'Ikan Sungai', category: 'FISH', sellPrice: 48, energyRestore: 22, iconKey: 'river_fish', description: 'Tangkapan segar dari sungai dan danau.' },
  { id: 'golden_koi', name: 'Ikan Koi Emas', category: 'FISH', sellPrice: 260, energyRestore: 45, iconKey: 'golden_koi', description: 'Ikan legendaris berkilau emas.' },

  // Cooked Food & Potions
  { id: 'bread', name: 'Roti Gandum Hangat', category: 'FOOD', sellPrice: 65, buyPrice: 90, energyRestore: 38, hpRestore: 35, iconKey: 'bread', description: 'Memulihkan Stamina & sedikit HP.' },
  { id: 'carrot_soup', name: 'Sup Wortel Lembah', category: 'FOOD', sellPrice: 120, buyPrice: 170, energyRestore: 52, hpRestore: 65, iconKey: 'carrot_soup', description: 'Memberi buff +12 ATK selama 2 menit.' },
  { id: 'cheese', name: 'Keju Emas Desa', category: 'FOOD', sellPrice: 145, buyPrice: 210, energyRestore: 50, hpRestore: 60, iconKey: 'cheese', description: 'Olahan susu gurih penuh stamina.' },
  { id: 'grilled_fish', name: 'Ikan Bakar Rempah', category: 'FOOD', sellPrice: 135, buyPrice: 195, energyRestore: 60, hpRestore: 80, iconKey: 'grilled_fish', description: 'Memberi buff +18% kecepatan gerak.' },
  { id: 'royal_stew', name: 'Semur Kerajaan', category: 'FOOD', sellPrice: 310, buyPrice: 440, energyRestore: 85, hpRestore: 180, iconKey: 'royal_stew', description: 'Buff +28 ATK & +15 DEF selama 3 menit.' },
  { id: 'hero_elixir', name: 'Elixir Pahlawan', category: 'FOOD', sellPrice: 520, buyPrice: 750, energyRestore: 100, hpRestore: 320, mpRestore: 160, iconKey: 'hero_elixir', description: 'Memulihkan penuh HP, MP, Stamina + Buff Agung.' },
  { id: 'health_potion', name: 'Ramuan HP Dasar', category: 'FOOD', sellPrice: 45, buyPrice: 90, hpRestore: 110, iconKey: 'health_potion', description: 'Memulihkan 110 HP seketika.' },
  { id: 'health_potion_mid', name: 'Ramuan HP Sedang', category: 'FOOD', sellPrice: 110, buyPrice: 220, hpRestore: 280, iconKey: 'health_potion_mid', description: 'Memulihkan 280 HP seketika.' },
  { id: 'health_potion_high', name: 'Ramuan HP Agung', category: 'FOOD', sellPrice: 240, buyPrice: 480, hpRestore: 650, iconKey: 'health_potion_high', description: 'Memulihkan 650 HP seketika.' },
  { id: 'mana_potion', name: 'Ramuan MP Dasar', category: 'FOOD', sellPrice: 45, buyPrice: 90, mpRestore: 80, iconKey: 'mana_potion', description: 'Memulihkan 80 MP seketika.' },
  { id: 'mana_potion_mid', name: 'Ramuan MP Sedang', category: 'FOOD', sellPrice: 110, buyPrice: 220, mpRestore: 180, iconKey: 'mana_potion_mid', description: 'Memulihkan 180 MP seketika.' },
  { id: 'mana_potion_high', name: 'Ramuan MP Agung', category: 'FOOD', sellPrice: 240, buyPrice: 480, mpRestore: 420, iconKey: 'mana_potion_high', description: 'Memulihkan 420 MP seketika.' },
  { id: 'christmas_gift', name: 'Kado Natal', category: 'LOOT', sellPrice: 50, iconKey: 'christmas_gift', description: 'Tukarkan 500 Kado ke Santa Claus untuk Senjata Natal Legendaris!' },

  // Estate kits
  { id: 'farm_plot_kit', name: 'Petak Tanah Ladang', category: 'ESTATE_ITEM', sellPrice: 80, buyPrice: 200, iconKey: 'farm_plot_kit', description: 'Pasang di Wilayahku untuk bercocok tanam.' },
  { id: 'pen_chicken', name: 'Kandang Ayam', category: 'ESTATE_ITEM', sellPrice: 250, buyPrice: 600, iconKey: 'pen_chicken', description: 'Menampung hingga 4 Ayam Petelur.' },
  { id: 'pen_sheep', name: 'Kandang Domba', category: 'ESTATE_ITEM', sellPrice: 420, buyPrice: 1100, iconKey: 'pen_sheep', description: 'Menampung hingga 4 Domba Putih/Hitam.' },
  { id: 'pen_rabbit', name: 'Kandang Kelinci', category: 'ESTATE_ITEM', sellPrice: 360, buyPrice: 900, iconKey: 'pen_rabbit', description: 'Menampung hingga 4 Kelinci Padang.' },
  { id: 'pen_cow', name: 'Kandang Sapi Perah', category: 'ESTATE_ITEM', sellPrice: 640, buyPrice: 1600, iconKey: 'pen_cow', description: 'Menampung hingga 3 Sapi Perah.' },
  { id: 'pen_pigeon', name: 'Rumah Merpati', category: 'ESTATE_ITEM', sellPrice: 400, buyPrice: 1000, iconKey: 'pen_pigeon', description: 'Menampung hingga 4 Merpati Putih.' },

  // Monster Loot
  { id: 'slime_gel', name: 'Gel Slime', category: 'LOOT', sellPrice: 22, iconKey: 'slime_gel', description: 'Tetesan kenyal dari Slime Rimba.' },
  { id: 'goblin_fang', name: 'Taring Goblin', category: 'LOOT', sellPrice: 38, iconKey: 'goblin_fang', description: 'Bukti perburuan di Rimba Goblin.' },
  { id: 'shadow_pelt', name: 'Kulit Serigala Bayangan', category: 'LOOT', sellPrice: 68, iconKey: 'shadow_pelt', description: 'Bulu gelap bernilai tinggi.' },
  { id: 'ancient_bone', name: 'Tulang Kuno', category: 'LOOT', sellPrice: 82, iconKey: 'ancient_bone', description: 'Relik dari Reruntuhan Golem.' },
  { id: 'golem_core', name: 'Inti Golem', category: 'LOOT', sellPrice: 155, iconKey: 'golem_core', description: 'Batu inti bercahaya penggerak Golem.' },
  { id: 'dragon_scale', name: 'Sisik Naga Api', category: 'LOOT', sellPrice: 360, iconKey: 'dragon_scale', description: 'Sisik tahan panas untuk senjata legendaris.' },
  { id: 'boss_relic', name: 'Relik Raja Raid', category: 'LOOT', sellPrice: 850, iconKey: 'boss_relic', description: 'Trofi sakral dari mengalahkan Raid Boss.' },
  { id: 'loot_spore_cap', name: 'Tudung Spora', category: 'LOOT', sellPrice: 24, iconKey: 'loot_spore_cap', description: 'Spora dari Jamur Liar.' },
  { id: 'loot_thief_dagger', name: 'Belati Tikus Bandit', category: 'LOOT', sellPrice: 32, iconKey: 'loot_thief_dagger', description: 'Belati kecil rampasan Tikus Bandit.' },
  { id: 'loot_bat_wing', name: 'Sayap Kelelawar', category: 'LOOT', sellPrice: 34, iconKey: 'loot_bat_wing', description: 'Bahan ramuan malam hari.' },
  { id: 'loot_hornet_stinger', name: 'Sengat Tawon', category: 'LOOT', sellPrice: 44, iconKey: 'loot_hornet_stinger', description: 'Sengat tajam Tawon Raksasa.' },
  { id: 'loot_frog_spear', name: 'Tombak Katak', category: 'LOOT', sellPrice: 54, iconKey: 'loot_frog_spear', description: 'Senjata Prajurit Katak pesisir.' },
  { id: 'loot_boar_tusk', name: 'Gading Babi Hutan', category: 'LOOT', sellPrice: 58, iconKey: 'loot_boar_tusk', description: 'Gading kuat Babi Hutan Lumut.' },
  { id: 'loot_cobra_fang', name: 'Taring Kobra', category: 'LOOT', sellPrice: 72, iconKey: 'loot_cobra_fang', description: 'Taring berbisa Kobra Zamrud.' },
  { id: 'loot_spider_silk', name: 'Sutra Laba-Laba', category: 'LOOT', sellPrice: 88, iconKey: 'loot_spider_silk', description: 'Benang sangat kuat dari Hutan Kabut.' },
  { id: 'loot_tide_orb', name: 'Bola Pasang Surut', category: 'LOOT', sellPrice: 120, iconKey: 'loot_tide_orb', description: 'Inti air murni dari Elemental Air.' },
  { id: 'loot_treant_heartwood', name: 'Kayu Jantung Treant', category: 'LOOT', sellPrice: 145, iconKey: 'loot_treant_heartwood', description: 'Inti kayu abadi Treant Purba.' },
  { id: 'loot_orc_war_totem', name: 'Totem Perang Orc', category: 'LOOT', sellPrice: 178, iconKey: 'loot_orc_war_totem', description: 'Simbol kekuatan Panglima Orc.' },
  { id: 'loot_scorpion_tail', name: 'Ekor Kalajengking', category: 'LOOT', sellPrice: 196, iconKey: 'loot_scorpion_tail', description: 'Ekor berbisa dari Sabana Surya.' },
  { id: 'loot_cursed_scarab', name: 'Kumbang Terkutuk', category: 'LOOT', sellPrice: 225, iconKey: 'loot_cursed_scarab', description: 'Jimat kuno milik Mumi Terkutuk.' },
  { id: 'loot_griffin_feather', name: 'Bulu Griffin Emas', category: 'LOOT', sellPrice: 260, iconKey: 'loot_griffin_feather', description: 'Bulu sayap legendaris Griffin Langit.' },
  { id: 'loot_arcane_tablet', name: 'Prasasti Arkana', category: 'LOOT', sellPrice: 295, iconKey: 'loot_arcane_tablet', description: 'Ukiran sihir penjaga Gargoyle.' },
  { id: 'loot_minotaur_horn', name: 'Tanduk Minotaur', category: 'LOOT', sellPrice: 340, iconKey: 'loot_minotaur_horn', description: 'Tanduk perkasa Minotaur Pengamuk.' },
  { id: 'loot_yeti_horn', name: 'Tanduk Yeti Salju', category: 'LOOT', sellPrice: 440, iconKey: 'loot_yeti_horn', description: 'Bukti keberanian di Puncak Salju.' },
  { id: 'loot_frost_crystal', name: 'Kristal Embun Beku', category: 'LOOT', sellPrice: 510, iconKey: 'loot_frost_crystal', description: 'Kristal es abadi Elemental Es.' },
  { id: 'loot_polar_plate', name: 'Zirah Kutub', category: 'LOOT', sellPrice: 590, iconKey: 'loot_polar_plate', description: 'Pelat baja dingin Beruang Kutub.' },
  { id: 'loot_void_orb', name: 'Bola Kehampaan', category: 'LOOT', sellPrice: 720, iconKey: 'loot_void_orb', description: 'Energi gelap Nekromanser.' },
  { id: 'loot_dark_ingot', name: 'Batang Baja Gelap', category: 'LOOT', sellPrice: 880, iconKey: 'loot_dark_ingot', description: 'Logam terkuat Ksatria Kegelapan.' },
  { id: 'loot_demon_horn', name: 'Tanduk Iblis Kawah', category: 'LOOT', sellPrice: 1120, iconKey: 'loot_demon_horn', description: 'Trofi langka dari Iblis Kawah Neraka.' },
];

export const ITEMS: ItemDef[] = [
  ...BASE_ITEMS,
  ...CROP_SPECS.flatMap((c): ItemDef[] => [
    {
      id: `seed_${c.id}`,
      name: `Benih ${c.name}`,
      category: 'SEED',
      sellPrice: Math.max(4, Math.floor(c.seedPrice * 0.5)),
      buyPrice: c.seedPrice,
      iconKey: `seed_${c.id}`,
      description: `Tanam di Petak Ladang (${c.growSec} dtk tumbuh).`,
    },
    {
      id: c.id,
      name: c.name,
      category: 'CROP',
      sellPrice: c.sellPrice,
      energyRestore: 12,
      iconKey: c.id,
      description: `Hasil panen segar ${c.name} dari Wilayahku.`,
    },
  ]),
  ...WEAPON_RECIPES.map((w): ItemDef => ({
    id: w.weaponItemId,
    name: w.name,
    category: 'WEAPON',
    sellPrice: Math.max(60, Math.floor(w.goldCost * 0.45)),
    iconKey: w.weaponItemId,
    description: `${w.description} (+${w.attackBonus} ATK / +${w.magicBonus} MAG)`,
  })),
  ...FURNITURE_SPECS.map((f): ItemDef => ({
    id: f.id,
    name: f.name,
    category: 'FURNITURE',
    sellPrice: Math.floor(f.price * 0.5),
    buyPrice: f.price,
    iconKey: f.id,
    description: f.desc,
  })),
];

export const ITEM_BY_ID: Record<string, ItemDef> = Object.fromEntries(ITEMS.map((i) => [i.id, i]));

export const LIVESTOCK_CATALOG: Record<AnimalSpecies, LivestockDef> = {
  CHICKEN: {
    species: 'CHICKEN',
    name: 'Ayam Kampung',
    cost: 320,
    productId: 'egg',
    produceSeconds: 45,
    penKind: 'CHICKEN',
    description: 'Menghasilkan Telur Ayam Segar secara berkala.',
  },
  RABBIT: {
    species: 'RABBIT',
    name: 'Kelinci Padang',
    cost: 520,
    productId: 'rabbit_fur',
    produceSeconds: 55,
    penKind: 'RABBIT',
    description: 'Menghasilkan Bulu Kelinci Lembut bernilai tinggi.',
  },
  SHEEP_WHITE: {
    species: 'SHEEP_WHITE',
    name: 'Domba Putih',
    cost: 680,
    productId: 'wool_white',
    produceSeconds: 60,
    penKind: 'SHEEP',
    description: 'Menghasilkan Wol Domba Putih berkualitas.',
  },
  SHEEP_BLACK: {
    species: 'SHEEP_BLACK',
    name: 'Domba Hitam',
    cost: 920,
    productId: 'wool_black',
    produceSeconds: 65,
    penKind: 'SHEEP',
    description: 'Menghasilkan Wol Domba Hitam langka.',
  },
  COW: {
    species: 'COW',
    name: 'Sapi Perah',
    cost: 1200,
    productId: 'milk',
    produceSeconds: 70,
    penKind: 'COW',
    description: 'Menghasilkan Susu Sapi Murni untuk keju & semur.',
  },
  PIGEON: {
    species: 'PIGEON',
    name: 'Merpati Putih',
    cost: 600,
    productId: 'pigeon_feather',
    produceSeconds: 50,
    penKind: 'PIGEON',
    description: 'Menghasilkan Bulu Merpati Putih.',
  },
};

export const HOUSE_TIERS: HouseTierDef[] = [
  { level: 1, name: 'Pondok Tenda Pemula', woodCost: 0, stoneCost: 0, ironCost: 0, goldCost: 0, powerBonus: 120, maxPlots: 8, maxAnimals: 4, description: 'Tempat berteduh awal di Wilayahku.' },
  { level: 2, name: 'Pondok Kayu Hangat', woodCost: 20, stoneCost: 12, ironCost: 0, goldCost: 500, powerBonus: 260, maxPlots: 10, maxAnimals: 6, description: 'Pondok kayu rapi dengan ruang tamu nyaman.' },
  { level: 3, name: 'Rumah Petani Lembah', woodCost: 35, stoneCost: 24, ironCost: 4, goldCost: 1100, powerBonus: 440, maxPlots: 12, maxAnimals: 8, description: 'Rumah dua kamar dengan teras kebun.' },
  { level: 4, name: 'Rumah Batu Klasik', woodCost: 50, stoneCost: 40, ironCost: 8, goldCost: 2000, powerBonus: 680, maxPlots: 14, maxAnimals: 10, description: 'Fondasi batu kokoh dengan perapian hangat.' },
  { level: 5, name: 'Vila Bunga Sakura', woodCost: 70, stoneCost: 55, ironCost: 14, goldCost: 3400, powerBonus: 980, maxPlots: 16, maxAnimals: 12, description: 'Vila bertingkat dengan balkon menghadap ladang.' },
  { level: 6, name: 'Kediaman Saudagar', woodCost: 95, stoneCost: 75, ironCost: 20, goldCost: 5200, powerBonus: 1380, maxPlots: 18, maxAnimals: 14, description: 'Kediaman luas penuh hiasan kayu ukir.' },
  { level: 7, name: 'Wisma Ksatria Zamrud', woodCost: 120, stoneCost: 95, ironCost: 28, goldCost: 7800, powerBonus: 1860, maxPlots: 20, maxAnimals: 16, description: 'Wisma megah berlambang penjaga rimba.' },
  { level: 8, name: 'Puri Bangsawan Lembah', woodCost: 150, stoneCost: 120, ironCost: 38, goldCost: 11200, powerBonus: 2480, maxPlots: 22, maxAnimals: 18, description: 'Puri beratap menara dengan pilar marmer.' },
  { level: 9, name: 'Benteng Kristal Aether', woodCost: 190, stoneCost: 150, ironCost: 50, goldCost: 16000, powerBonus: 3250, maxPlots: 24, maxAnimals: 20, description: 'Kediaman berpendar kristal energi Aether.' },
  { level: 10, name: 'Istana Adipati Agung', woodCost: 240, stoneCost: 190, ironCost: 65, goldCost: 23000, powerBonus: 4200, maxPlots: 26, maxAnimals: 22, description: 'Istana emas berkubah dengan taman kerajaan.' },
  { level: 11, name: 'Kastil Langit Emas', woodCost: 300, stoneCost: 240, ironCost: 85, goldCost: 32000, powerBonus: 5400, maxPlots: 28, maxAnimals: 24, description: 'Kastil megah simbol kejayaan petualang.' },
  { level: 12, name: 'Istana Penguasa Lembah Agung', woodCost: 400, stoneCost: 320, ironCost: 110, goldCost: 48000, powerBonus: 7200, maxPlots: 30, maxAnimals: 28, description: 'Puncak kemegahan arsitektur seluruh benua!' },
];

export const STRUCTURES: StructureDef[] = [
  { id: 'windmill', name: 'Kincir Angin Ladang', woodCost: 28, stoneCost: 18, ironCost: 4, goldCost: 900, powerBonus: 260, passiveGoldPerMin: 24, description: 'Mempercepat kemakmuran ladang & menghasilkan emas pasif.' },
  { id: 'forge', name: 'Bengkel Tempa Pribadi', woodCost: 22, stoneCost: 32, ironCost: 10, goldCost: 1400, powerBonus: 380, passiveGoldPerMin: 36, description: 'Meningkatkan daya tempur & reputasi pengrajin.' },
  { id: 'wood_workshop', name: 'Pondok Tukang Kayu', woodCost: 36, stoneCost: 16, ironCost: 4, goldCost: 1200, powerBonus: 300, passiveGoldPerMin: 28, description: 'Mengolah balok kayu menjadi papan bermutu.' },
  { id: 'stone_workshop', name: 'Pondok Tukang Batu', woodCost: 18, stoneCost: 38, ironCost: 6, goldCost: 1300, powerBonus: 320, passiveGoldPerMin: 30, description: 'Memahat batu dan melebur bijih logam.' },
  { id: 'watchtower', name: 'Menara Pengawas', woodCost: 32, stoneCost: 42, ironCost: 12, goldCost: 2100, powerBonus: 520, passiveGoldPerMin: 45, description: 'Menjaga keamanan Wilayahku sepanjang malam.' },
  { id: 'monument', name: 'Monumen Kejayaan', woodCost: 40, stoneCost: 60, ironCost: 20, goldCost: 4200, powerBonus: 950, passiveGoldPerMin: 80, description: 'Tugu emas abadi kebanggaan Penguasa Lembah.' },
];

export const COOKING_RECIPES: CraftRecipeDef[] = [
  { id: 'cook_bread', name: 'Roti Gandum Hangat', outputItemId: 'bread', outputQty: 2, ingredients: { wheat: 2 }, xpReward: 22, durationSeconds: 8, description: 'Roti harum pemulih stamina.' },
  { id: 'cook_carrot_soup', name: 'Sup Wortel Lembah', outputItemId: 'carrot_soup', outputQty: 1, ingredients: { carrot: 2, onion: 1 }, xpReward: 38, durationSeconds: 12, description: 'Sup hangat dengan buff serangan.' },
  { id: 'cook_cheese', name: 'Keju Emas Desa', outputItemId: 'cheese', outputQty: 1, ingredients: { milk: 2 }, xpReward: 42, durationSeconds: 14, description: 'Keju gurih bernutrisi tinggi.' },
  { id: 'cook_grilled_fish', name: 'Ikan Bakar Rempah', outputItemId: 'grilled_fish', outputQty: 1, ingredients: { river_fish: 1, chili: 1 }, xpReward: 45, durationSeconds: 12, description: 'Ikan bakar pedas penambah kecepatan.' },
  { id: 'cook_royal_stew', name: 'Semur Kerajaan', outputItemId: 'royal_stew', outputQty: 1, ingredients: { pumpkin: 1, tomato: 2, egg: 2 }, xpReward: 85, durationSeconds: 18, description: 'Hidangan bangsawan penambah ATK & DEF.' },
  { id: 'cook_hero_elixir', name: 'Elixir Pahlawan', outputItemId: 'hero_elixir', outputQty: 1, ingredients: { starfruit: 1, golden_koi: 1, crystal_shard: 1 }, xpReward: 180, durationSeconds: 25, description: 'Ramuan tertinggi pemulih penuh & buff besar.' },
];

export const WOOD_WORKSHOP_RECIPES: CraftRecipeDef[] = [
  { id: 'wood_plank_pine', name: 'Papan Pinus (x2)', outputItemId: 'plank_pine', outputQty: 2, ingredients: { wood_pine: 3 }, xpReward: 18, durationSeconds: 8, description: 'Olahan dasar kayu pinus.' },
  { id: 'wood_plank_oak', name: 'Papan Ek (x2)', outputItemId: 'plank_oak', outputQty: 2, ingredients: { wood_oak: 3 }, xpReward: 28, durationSeconds: 10, description: 'Papan kuat untuk bangunan tingkat lanjut.' },
  { id: 'wood_plank_sakura', name: 'Papan Sakura (x2)', outputItemId: 'plank_sakura', outputQty: 2, ingredients: { wood_sakura: 3 }, xpReward: 42, durationSeconds: 12, description: 'Papan eksklusif bernilai jual tinggi.' },
];

export const STONE_WORKSHOP_RECIPES: CraftRecipeDef[] = [
  { id: 'stone_brick_craft', name: 'Batu Bata Halus (x2)', outputItemId: 'stone_brick', outputQty: 2, ingredients: { stone: 3 }, xpReward: 20, durationSeconds: 8, description: 'Batu pahatan rapi untuk fondasi.' },
  { id: 'smelt_iron', name: 'Batang Besi (x1)', outputItemId: 'iron_ingot', outputQty: 1, ingredients: { iron_ore: 2, wood_pine: 1 }, xpReward: 30, durationSeconds: 10, description: 'Melebur bijih besi murni.' },
  { id: 'smelt_gold', name: 'Batang Emas (x1)', outputItemId: 'gold_ingot', outputQty: 1, ingredients: { gold_ore: 2, wood_oak: 1 }, xpReward: 55, durationSeconds: 14, description: 'Melebur bijih emas murni.' },
];

export const FOOD_BUFFS: Record<string, FoodBuffDef> = {
  carrot_soup: { itemId: 'carrot_soup', label: 'Sup Wortel (+12 ATK)', atkBonus: 12, defBonus: 4, spdBonus: 0, durationSec: 120 },
  grilled_fish: { itemId: 'grilled_fish', label: 'Ikan Bakar (+18% Lari)', atkBonus: 6, defBonus: 4, spdBonus: 0.18, durationSec: 120 },
  royal_stew: { itemId: 'royal_stew', label: 'Semur Kerajaan (+28 ATK, +15 DEF)', atkBonus: 28, defBonus: 15, spdBonus: 0.08, durationSec: 180 },
  hero_elixir: { itemId: 'hero_elixir', label: 'Elixir Pahlawan (+55 ATK, +28 DEF, +22% Lari)', atkBonus: 55, defBonus: 28, spdBonus: 0.22, durationSec: 240 },
};

export const QUESTS: QuestDef[] = [
  // Daily Quests
  { id: 'd_chop_1', title: 'Penebang Pagi', description: 'Tebang 5 pohon di hutan sekitar desa.', targetKey: 'chop', targetCount: 5, goldReward: 260, xpReward: 90, isWeekly: false },
  { id: 'd_mine_1', title: 'Penggali Mineral', description: 'Tambang 5 batu atau urat logam.', targetKey: 'mine', targetCount: 5, goldReward: 320, xpReward: 110, isWeekly: false },
  { id: 'd_hunt_1', title: 'Patroli Rimba', description: 'Kalahkan 5 monster di alam liar.', targetKey: 'kill', targetCount: 5, goldReward: 420, xpReward: 160, rewardItemId: 'health_potion', rewardItemQty: 2, isWeekly: false },
  { id: 'd_fish_1', title: 'Pemancing Tenang', description: 'Tangkap 3 ikan di danau atau sungai.', targetKey: 'fish', targetCount: 3, goldReward: 360, xpReward: 120, isWeekly: false },
  { id: 'd_harvest_1', title: 'Panen Segar', description: 'Panen 4 tanaman di Wilayahku.', targetKey: 'harvest', targetCount: 4, goldReward: 380, xpReward: 130, isWeekly: false },
  { id: 'd_cook_1', title: 'Aroma Dapur Desa', description: 'Masak 2 hidangan di dapur.', targetKey: 'cook', targetCount: 2, goldReward: 300, xpReward: 100, isWeekly: false },
  { id: 'd_craft_1', title: 'Pengrajin Rajin', description: 'Olah 2 bahan di Pondok Kayu/Batu.', targetKey: 'workshop', targetCount: 2, goldReward: 340, xpReward: 115, isWeekly: false },
  { id: 'd_gift_1', title: 'Tetangga Ramah', description: 'Berikan 1 hadiah ke warga desa.', targetKey: 'gift', targetCount: 1, goldReward: 240, xpReward: 85, isWeekly: false },

  // Weekly Quests
  { id: 'w_hunt_25', title: 'Pemburu Agung Benua', description: 'Kalahkan 25 monster di berbagai bioma.', targetKey: 'kill', targetCount: 25, goldReward: 1800, xpReward: 750, rewardItemId: 'crystal_shard', rewardItemQty: 3, isWeekly: true },
  { id: 'w_chop_30', title: 'Pasokan Kayu Kerajaan', description: 'Tebang 30 pohon untuk pembangunan.', targetKey: 'chop', targetCount: 30, goldReward: 1200, xpReward: 520, rewardItemId: 'plank_oak', rewardItemQty: 5, isWeekly: true },
  { id: 'w_mine_30', title: 'Ekspedisi Tambang Dalam', description: 'Tambang 30 batu, bijih, atau kristal.', targetKey: 'mine', targetCount: 30, goldReward: 1500, xpReward: 620, rewardItemId: 'iron_ingot', rewardItemQty: 5, isWeekly: true },
  { id: 'w_fish_15', title: 'Legenda Dermaga', description: 'Tangkap 15 ikan di perairan Lembah.', targetKey: 'fish', targetCount: 15, goldReward: 1400, xpReward: 580, rewardItemId: 'golden_koi', rewardItemQty: 1, isWeekly: true },
  { id: 'w_boss_1', title: 'Penakluk Boss Raid', description: 'Kalahkan 1 Boss Raid raksasa.', targetKey: 'boss', targetCount: 1, goldReward: 3200, xpReward: 1400, rewardItemId: 'hero_elixir', rewardItemQty: 2, isWeekly: true },
  { id: 'w_harvest_20', title: 'Lumbung Emas Wilayahku', description: 'Panen 20 hasil ladang pribadi.', targetKey: 'harvest', targetCount: 20, goldReward: 1600, xpReward: 640, rewardItemId: 'seed_starfruit', rewardItemQty: 3, isWeekly: true },
];

export const VILLAGE_NPCS: NpcDef[] = [
  {
    id: 'npc_elder',
    name: 'Tetua Bima',
    role: 'Kepala Desa Lembah Agung',
    x: 4160,
    y: 2820,
    spriteKey: 'elder',
    greeting: 'Selamat datang di Alun-Alun Lembah Agung! Jelajahi hutan, tambang, dan raih kejayaan.',
    favoriteGiftId: 'royal_stew',
  },
  {
    id: 'npc_smith',
    name: 'Pandai Besi Raka',
    role: 'Ahli Tempa Senjata',
    x: 3890,
    y: 2740,
    spriteKey: 'smith',
    greeting: 'Bawa bijih besi, emas, dan kristal Aether untuk menempa pedang dan tongkat legendaris!',
    favoriteGiftId: 'iron_ingot',
  },
  {
    id: 'npc_merchant',
    name: 'Saudagar Maya',
    role: 'Pedagang Benih & Ramuan',
    x: 4540,
    y: 2770,
    spriteKey: 'merchant',
    greeting: 'Benih segar tak terbatas dan ramuan pemulih selalu tersedia di kios kami!',
    favoriteGiftId: 'golden_koi',
  },
  {
    id: 'npc_santa',
    name: 'Santa Claus',
    role: 'Duta Festival Natal',
    x: 4320,
    y: 2680,
    spriteKey: 'santa',
    greeting: 'Ho Ho Ho! Kalahkan monster dan Goblin Pembawa Kado untuk mengumpulkan 500 Kado Natal!',
    favoriteGiftId: 'christmas_gift',
  },
  {
    id: 'npc_nara',
    name: 'Pengurus Nara',
    role: 'Pengurus Lahan & Furnitur',
    x: 820,
    y: 620,
    spriteKey: 'merchant',
    greeting: 'Selamat datang di Wilayahku! Aku menyediakan Petak Ladang, Kandang, Ternak, dan Furnitur rumah.',
    favoriteGiftId: 'strawberry',
    inEstate: true,
  },
];

export function xpRequiredForLevel(level: number): number {
  return Math.round(100 * Math.pow(level, 1.48));
}

export function getSovereignTitle(level: number): string {
  if (level >= 30) return 'Maharaja Lembah Agung';
  if (level >= 24) return 'Legenda Aether';
  if (level >= 18) return 'Panglima Kerajaan';
  if (level >= 12) return 'Ksatria Zamrud';
  if (level >= 7) return 'Penjelajah Rimba';
  if (level >= 4) return 'Petualang Lembah';
  return 'Warga Baru';
}

export function computePlayerStats(save: PlayerSave) {
  const weapon = WEAPON_BY_ID[save.equippedWeaponId];
  const buff = save.activeBuff && save.activeBuff.expiresAtMs > Date.now() ? save.activeBuff : null;
  const isMage = save.appearance.gender === 'mage';
  const baseAtk = 14 + save.level * 3 + save.strStat * 3 + save.swordLevel * 5 + (weapon?.attackBonus ?? 8);
  const baseMag = 14 + save.level * 3 + save.intStat * 4 + save.swordLevel * 4 + (weapon?.magicBonus ?? 8);
  const effectiveAtk = (isMage ? Math.round(baseMag * 0.92 + baseAtk * 0.25) : Math.round(baseAtk + baseMag * 0.15)) + (buff?.atkBonus ?? 0);
  const defense = 6 + save.level * 2 + save.vitStat * 2 + (buff?.defBonus ?? 0);
  const critChance = Math.min(0.65, 0.08 + save.lukStat * 0.012 + (weapon?.critBonus ?? 4) / 100);
  const maxHp = 120 + save.level * 22 + save.vitStat * 18;
  const maxMp = 70 + save.level * 12 + save.intStat * 14;
  const maxEnergy = 100 + save.staStat * 10 + save.level * 2;
  const moveSpeed = (218 + save.agiStat * 4) * (1 + (buff?.spdBonus ?? 0));
  const houseBonus = HOUSE_TIERS[Math.min(HOUSE_TIERS.length - 1, Math.max(0, save.houseLevel - 1))]?.powerBonus ?? 120;
  const structBonus = save.structures.reduce((acc, s) => {
    const def = STRUCTURES.find((d) => d.id === s.type);
    return acc + (def?.powerBonus ?? 0);
  }, 0);
  const power = Math.round(
    effectiveAtk * 4.5 +
      defense * 3.2 +
      maxHp * 0.35 +
      save.level * 45 +
      houseBonus +
      structBonus +
      save.furniture.length * 40
  );

  return {
    attack: effectiveAtk,
    magic: baseMag,
    defense,
    critChance,
    maxHp,
    maxMp,
    maxEnergy,
    moveSpeed,
    power,
    weapon,
  };
}

export function getToolUpgradeCost(currentLevel: number) {
  return {
    gold: 250 * currentLevel * currentLevel,
    wood: 8 * currentLevel,
    stone: 6 * currentLevel,
    iron: currentLevel >= 2 ? 3 * currentLevel : 0,
  };
}
