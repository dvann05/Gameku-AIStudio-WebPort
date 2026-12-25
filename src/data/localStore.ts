import type {
  CharacterAppearance,
  GameSettings,
  PlayerSave,
  RankEntry,
  TradeListing,
  VillageMessage,
} from './types';
import { computePlayerStats, getSovereignTitle } from './gameCatalog';

const SLOTS_KEY = 'lembah_agung_slots_v1';
const SETTINGS_KEY = 'lembah_agung_settings_v1';
const TRADES_KEY = 'lembah_agung_trades_v1';
const CHAT_KEY = 'lembah_agung_chat_v1';

export const SLOT_IDS = ['slot_1', 'slot_2', 'slot_3', 'slot_4'] as const;

export const DEFAULT_SETTINGS: GameSettings = {
  sfxEnabled: true,
  sfxVolume: 0.55,
  showDamageNumbers: true,
  showMinimap: true,
  highQualityParticles: true,
};

export function todayDateString(): string {
  const d = new Date();
  return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}-${String(d.getDate()).padStart(2, '0')}`;
}

export function createNewCharacter(
  slotId: string,
  displayName: string,
  gender: CharacterAppearance['gender']
): PlayerSave {
  const now = Date.now();
  const isMage = gender === 'mage';
  const starterWeapon = isMage ? 'staff_01' : 'sword_01';
  const save: PlayerSave = {
    slotId,
    displayName: displayName.trim() || 'Petualang',
    level: 1,
    xp: 0,
    gold: 650,
    hp: 160,
    maxHp: 160,
    mp: 96,
    maxMp: 96,
    energy: 112,
    maxEnergy: 112,
    statPoints: 3,
    strStat: isMage ? 2 : 5,
    intStat: isMage ? 6 : 2,
    vitStat: 3,
    agiStat: 3,
    lukStat: 2,
    staStat: 2,
    axeLevel: 1,
    pickaxeLevel: 1,
    rodLevel: 1,
    swordLevel: 1,
    equippedWeaponId: starterWeapon,
    selectedSeedId: 'seed_wheat',
    houseLevel: 1,
    estateUnlocked: false,
    playerX: 4220,
    playerY: 2960,
    appearance: {
      gender,
      characterTier: 1,
      skinTone: '#F2C9A0',
      hairStyle: 'classic',
      hairColor: '#3E2723',
      outfitId: 'outfit_meadow',
      hatId: 'hat_none',
      capeId: 'cape_none',
      auraId: 'aura_none',
      teleportFxTier: 1,
    },
    ownedCosmetics: ['outfit_meadow', 'hat_none', 'cape_none', 'aura_none'],
    ownedTeleportFxTiers: [1],
    inventory: {
      [starterWeapon]: 1,
      bread: 4,
      health_potion: 4,
      mana_potion: 3,
      seed_wheat: 6,
      seed_carrot: 4,
      wood_pine: 12,
      stone: 8,
      farm_plot_kit: 2,
    },
    farmPlots: [
      { id: 'plot_init_1', x: 1020, y: 820, cropId: 'wheat', plantedAtMs: now - 15000, watered: true, growthProgress: 0.75 },
      { id: 'plot_init_2', x: 1120, y: 820, cropId: 'carrot', plantedAtMs: now - 10000, watered: true, growthProgress: 0.4 },
      { id: 'plot_init_3', x: 1220, y: 820, cropId: null, growthProgress: 0 },
      { id: 'plot_init_4', x: 1020, y: 920, cropId: null, growthProgress: 0 },
    ],
    pasturePens: [
      { id: 'pen_init_1', penKind: 'CHICKEN', x: 1460, y: 780 },
    ],
    livestock: [
      {
        id: 'animal_init_1',
        species: 'CHICKEN',
        penId: 'pen_init_1',
        name: 'Pipit',
        x: 1460,
        y: 800,
        facing: 'DOWN',
        lastProducedAtMs: now - 30000,
        readyToCollect: false,
      },
    ],
    structures: [],
    furniture: [
      { id: 'furn_init_1', itemId: 'furn_bed_single', gridX: 3, gridY: 3, rotation: 0 },
      { id: 'furn_init_2', itemId: 'furn_rug', gridX: 8, gridY: 5, rotation: 0 },
      { id: 'furn_init_3', itemId: 'furn_bookshelf', gridX: 11, gridY: 2, rotation: 0 },
    ],
    cookingJobs: [],
    woodWorkshopJobs: [],
    stoneWorkshopJobs: [],
    questProgress: {},
    claimedQuests: [],
    npcAffinity: {
      npc_elder: 15,
      npc_smith: 10,
      npc_merchant: 10,
      npc_santa: 5,
      npc_nara: 20,
    },
    activeBuff: null,
    loginStreak: 1,
    lastLoginDay: todayDateString(),
    claimedLoginDays: [],
    monstersDefeated: 0,
    bossesDefeated: 0,
    totalHarvested: 0,
    totalFishCaught: 0,
    totalMined: 0,
    totalChopped: 0,
    createdAtMs: now,
    updatedAtMs: now,
  };
  const computed = computePlayerStats(save);
  save.maxHp = computed.maxHp;
  save.hp = computed.maxHp;
  save.maxMp = computed.maxMp;
  save.mp = computed.maxMp;
  save.maxEnergy = computed.maxEnergy;
  save.energy = computed.maxEnergy;
  return save;
}

export function loadAllSlots(): Record<string, PlayerSave | null> {
  const empty: Record<string, PlayerSave | null> = {
    slot_1: null,
    slot_2: null,
    slot_3: null,
    slot_4: null,
  };
  try {
    const raw = localStorage.getItem(SLOTS_KEY);
    if (!raw) return empty;
    const parsed = JSON.parse(raw) as Record<string, PlayerSave | null>;
    return { ...empty, ...parsed };
  } catch {
    return empty;
  }
}

export function saveSlot(save: PlayerSave): void {
  const slots = loadAllSlots();
  slots[save.slotId] = { ...save, updatedAtMs: Date.now() };
  try {
    localStorage.setItem(SLOTS_KEY, JSON.stringify(slots));
  } catch {
    // ignore storage quota errors gracefully
  }
}

export function deleteSlot(slotId: string): void {
  const slots = loadAllSlots();
  slots[slotId] = null;
  try {
    localStorage.setItem(SLOTS_KEY, JSON.stringify(slots));
  } catch {
    // ignore
  }
}

export function loadSettings(): GameSettings {
  try {
    const raw = localStorage.getItem(SETTINGS_KEY);
    if (!raw) return DEFAULT_SETTINGS;
    return { ...DEFAULT_SETTINGS, ...(JSON.parse(raw) as Partial<GameSettings>) };
  } catch {
    return DEFAULT_SETTINGS;
  }
}

export function saveSettings(settings: GameSettings): void {
  try {
    localStorage.setItem(SETTINGS_KEY, JSON.stringify(settings));
  } catch {
    // ignore
  }
}

const DEFAULT_TRADES: TradeListing[] = [
  { id: 'tr_npc_1', sellerName: 'Saudagar Maya', itemId: 'iron_ingot', qty: 5, totalPrice: 320, isPlayerOwned: false, createdAtMs: Date.now() - 3600000 },
  { id: 'tr_npc_2', sellerName: 'Ksatria Arya', itemId: 'crystal_shard', qty: 3, totalPrice: 360, isPlayerOwned: false, createdAtMs: Date.now() - 2800000 },
  { id: 'tr_npc_3', sellerName: 'Petani Lestari', itemId: 'pumpkin', qty: 6, totalPrice: 920, isPlayerOwned: false, createdAtMs: Date.now() - 2200000 },
  { id: 'tr_npc_4', sellerName: 'Penyihir Selene', itemId: 'health_potion_mid', qty: 4, totalPrice: 780, isPlayerOwned: false, createdAtMs: Date.now() - 1600000 },
  { id: 'tr_npc_5', sellerName: 'Pemburu Bara', itemId: 'golem_core', qty: 2, totalPrice: 420, isPlayerOwned: false, createdAtMs: Date.now() - 900000 },
  { id: 'tr_npc_6', sellerName: 'Nelayan Damar', itemId: 'golden_koi', qty: 2, totalPrice: 640, isPlayerOwned: false, createdAtMs: Date.now() - 400000 },
];

export function loadTradeListings(): TradeListing[] {
  try {
    const raw = localStorage.getItem(TRADES_KEY);
    if (!raw) return DEFAULT_TRADES;
    const parsed = JSON.parse(raw) as TradeListing[];
    return parsed.length > 0 ? parsed : DEFAULT_TRADES;
  } catch {
    return DEFAULT_TRADES;
  }
}

export function saveTradeListings(listings: TradeListing[]): void {
  try {
    localStorage.setItem(TRADES_KEY, JSON.stringify(listings));
  } catch {
    // ignore
  }
}

const DEFAULT_MESSAGES: VillageMessage[] = [
  { id: 'msg_1', sender: 'Tetua Bima', text: 'Selamat datang di Lembah Agung! Kunjungi kios di Alun-Alun dan kumpulkan Kado Natal bersama Santa.', timestampMs: Date.now() - 600000, badge: 'Tetua' },
  { id: 'msg_2', sender: 'Ksatria Arya', text: 'Baru saja menaklukkan Titan Kristal Aether di Dataran Kristal. Relik bosnya luar biasa!', timestampMs: Date.now() - 320000, badge: 'Lv.18' },
  { id: 'msg_3', sender: 'Penyihir Selene', text: 'Tips: Bawa Ramuan MP saat berburu di Gletser Utara atau Kawah Naga Agung.', timestampMs: Date.now() - 120000, badge: 'Lv.22' },
];

export function loadVillageMessages(): VillageMessage[] {
  try {
    const raw = localStorage.getItem(CHAT_KEY);
    if (!raw) return DEFAULT_MESSAGES;
    const parsed = JSON.parse(raw) as VillageMessage[];
    return parsed.length > 0 ? parsed : DEFAULT_MESSAGES;
  } catch {
    return DEFAULT_MESSAGES;
  }
}

export function saveVillageMessages(messages: VillageMessage[]): void {
  try {
    localStorage.setItem(CHAT_KEY, JSON.stringify(messages.slice(-40)));
  } catch {
    // ignore
  }
}

export function buildLeaderboard(playerSave: PlayerSave): RankEntry[] {
  const stats = computePlayerStats(playerSave);
  const rivals: RankEntry[] = [
    { id: 'npc_r1', name: 'Maharaja Arjuna', title: 'Maharaja Lembah Agung', level: 30, power: 14850, houseLevel: 12, gender: 'male' },
    { id: 'npc_r2', name: 'Archmage Selene', title: 'Legenda Aether', level: 26, power: 11240, houseLevel: 10, gender: 'mage' },
    { id: 'npc_r3', name: 'Srikandi Kirana', title: 'Panglima Kerajaan', level: 21, power: 7980, houseLevel: 9, gender: 'female_sword' },
    { id: 'npc_r4', name: 'Ksatria Arya', title: 'Panglima Kerajaan', level: 18, power: 6150, houseLevel: 7, gender: 'male' },
    { id: 'npc_r5', name: 'Saudagar Damar', title: 'Ksatria Zamrud', level: 14, power: 4120, houseLevel: 6, gender: 'male' },
    { id: 'npc_r6', name: 'Penyihir Nala', title: 'Penjelajah Rimba', level: 9, power: 2240, houseLevel: 4, gender: 'mage' },
    { id: 'npc_r7', name: 'Petani Lestari', title: 'Petualang Lembah', level: 5, power: 1180, houseLevel: 2, gender: 'female_sword' },
  ];
  const playerEntry: RankEntry = {
    id: playerSave.slotId,
    name: playerSave.displayName,
    title: getSovereignTitle(playerSave.level),
    level: playerSave.level,
    power: stats.power,
    houseLevel: playerSave.houseLevel,
    gender: playerSave.appearance.gender,
    isPlayer: true,
  };
  return [...rivals, playerEntry].sort((a, b) => b.power - a.power);
}
