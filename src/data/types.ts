export type ItemCategory =
  | 'RESOURCE'
  | 'SEED'
  | 'CROP'
  | 'FOOD'
  | 'FISH'
  | 'ANIMAL_PRODUCT'
  | 'WEAPON'
  | 'ESTATE_ITEM'
  | 'FURNITURE'
  | 'LOOT';

export type AnimalSpecies =
  | 'CHICKEN'
  | 'SHEEP_WHITE'
  | 'SHEEP_BLACK'
  | 'RABBIT'
  | 'COW'
  | 'PIGEON';

export type PenKind = 'CHICKEN' | 'SHEEP' | 'RABBIT' | 'COW' | 'PIGEON';

export type Facing = 'DOWN' | 'UP' | 'LEFT' | 'RIGHT';

export type HeroActionAnim =
  | 'NONE'
  | 'ATTACK'
  | 'SPIN'
  | 'SKILL2'
  | 'CHOP'
  | 'MINE'
  | 'HOE'
  | 'WATER'
  | 'FISH'
  | 'EAT'
  | 'HURT'
  | 'VICTORY';

export type ResourceNodeKind =
  | 'PINE_TREE'
  | 'OAK_TREE'
  | 'IRONWOOD_TREE'
  | 'STONE_ROCK'
  | 'IRON_VEIN'
  | 'GOLD_VEIN'
  | 'CRYSTAL_VEIN';

export type WeatherKind = 'CLEAR' | 'RAIN' | 'SNOW';

export type StructureType =
  | 'windmill'
  | 'forge'
  | 'wood_workshop'
  | 'stone_workshop'
  | 'watchtower'
  | 'monument';

export type PanelId =
  | 'NONE'
  | 'INVENTORY'
  | 'BUILD'
  | 'WARDROBE'
  | 'QUESTS'
  | 'SOCIAL'
  | 'TRADE'
  | 'RANK'
  | 'PROFILE'
  | 'SETTINGS'
  | 'MAP'
  | 'BOSS_RAID'
  | 'PARTY'
  | 'KIOSK_WEAPON'
  | 'KIOSK_SEED'
  | 'KIOSK_MAGIC'
  | 'WORKSHOP_WOOD'
  | 'WORKSHOP_STONE'
  | 'ESTATE_GATE'
  | 'ESTATE_SHOP'
  | 'HOUSE_ACTION'
  | 'CHRISTMAS';

export interface ItemDef {
  id: string;
  name: string;
  category: ItemCategory;
  sellPrice: number;
  buyPrice?: number;
  energyRestore?: number;
  hpRestore?: number;
  mpRestore?: number;
  iconKey: string;
  description: string;
}

export interface CropDef {
  id: string;
  seedId: string;
  harvestId: string;
  name: string;
  growSeconds: number;
  minYield: number;
  maxYield: number;
  xpReward: number;
  accentHex: string;
}

export interface LivestockDef {
  species: AnimalSpecies;
  name: string;
  cost: number;
  productId: string;
  produceSeconds: number;
  penKind: PenKind;
  description: string;
}

export interface HouseTierDef {
  level: number;
  name: string;
  woodCost: number;
  stoneCost: number;
  ironCost: number;
  goldCost: number;
  powerBonus: number;
  maxPlots: number;
  maxAnimals: number;
  description: string;
}

export interface StructureDef {
  id: StructureType;
  name: string;
  woodCost: number;
  stoneCost: number;
  ironCost: number;
  goldCost: number;
  powerBonus: number;
  passiveGoldPerMin: number;
  description: string;
}

export interface CraftRecipeDef {
  id: string;
  name: string;
  outputItemId: string;
  outputQty: number;
  ingredients: Record<string, number>;
  xpReward: number;
  durationSeconds: number;
  description: string;
}

export interface WeaponForgeRecipeDef {
  weaponItemId: string;
  name: string;
  weaponType: 'sword' | 'staff';
  tier: number;
  goldCost: number;
  ingredients: Record<string, number>;
  attackBonus: number;
  magicBonus: number;
  critBonus: number;
  element?: 'FIRE' | 'ICE' | 'LIGHTNING' | 'POISON' | 'HOLY' | 'VOID';
  description: string;
}

export interface FoodBuffDef {
  itemId: string;
  label: string;
  atkBonus: number;
  defBonus: number;
  spdBonus: number;
  durationSec: number;
}

export interface QuestDef {
  id: string;
  title: string;
  description: string;
  targetKey: string;
  targetCount: number;
  goldReward: number;
  xpReward: number;
  rewardItemId?: string;
  rewardItemQty?: number;
  isWeekly: boolean;
}

export interface NpcDef {
  id: string;
  name: string;
  role: string;
  x: number;
  y: number;
  spriteKey: 'elder' | 'smith' | 'merchant' | 'santa';
  greeting: string;
  favoriteGiftId: string;
  inEstate?: boolean;
}

export interface CharacterAppearance {
  gender: 'male' | 'female_sword' | 'mage';
  characterTier: number; // 1..5
  skinTone: string;
  hairStyle: string;
  hairColor: string;
  outfitId: string;
  hatId: string;
  capeId: string;
  auraId: string;
  teleportFxTier: number; // 1..3
}

export interface FarmPlotState {
  id: string;
  x: number;
  y: number;
  cropId?: string | null;
  plantedAtMs?: number;
  watered?: boolean;
  growthProgress: number; // 0..1
}

export interface PlacedPasturePen {
  id: string;
  penKind: PenKind;
  x: number;
  y: number;
}

export interface LivestockState {
  id: string;
  species: AnimalSpecies;
  penId: string;
  name: string;
  x: number;
  y: number;
  facing: Facing;
  lastProducedAtMs: number;
  readyToCollect: boolean;
}

export interface PlacedStructure {
  id: string;
  type: StructureType;
  x: number;
  y: number;
}

export interface PlacedFurniture {
  id: string;
  itemId: string;
  gridX: number;
  gridY: number;
  rotation: number; // 0..3
}

export interface ActiveJob {
  id: string;
  recipeId: string;
  outputItemId: string;
  outputQty: number;
  startedAtMs: number;
  finishAtMs: number;
  xpReward: number;
}

export interface ActiveBuff {
  label: string;
  atkBonus: number;
  defBonus: number;
  spdBonus: number;
  expiresAtMs: number;
}

export interface PlayerSave {
  slotId: string;
  displayName: string;
  level: number;
  xp: number;
  gold: number;
  hp: number;
  maxHp: number;
  mp: number;
  maxMp: number;
  energy: number;
  maxEnergy: number;
  statPoints: number;
  strStat: number;
  intStat: number;
  vitStat: number;
  agiStat: number;
  lukStat: number;
  staStat: number;
  axeLevel: number;
  pickaxeLevel: number;
  rodLevel: number;
  swordLevel: number;
  equippedWeaponId: string;
  selectedSeedId: string;
  houseLevel: number;
  estateUnlocked: boolean;
  playerX: number;
  playerY: number;
  appearance: CharacterAppearance;
  ownedCosmetics: string[];
  ownedTeleportFxTiers: number[];
  inventory: Record<string, number>;
  farmPlots: FarmPlotState[];
  pasturePens: PlacedPasturePen[];
  livestock: LivestockState[];
  structures: PlacedStructure[];
  furniture: PlacedFurniture[];
  cookingJobs: ActiveJob[];
  woodWorkshopJobs: ActiveJob[];
  stoneWorkshopJobs: ActiveJob[];
  questProgress: Record<string, number>;
  claimedQuests: string[];
  npcAffinity: Record<string, number>;
  activeBuff?: ActiveBuff | null;
  loginStreak: number;
  lastLoginDay: string;
  claimedLoginDays: number[];
  monstersDefeated: number;
  bossesDefeated: number;
  totalHarvested: number;
  totalFishCaught: number;
  totalMined: number;
  totalChopped: number;
  createdAtMs: number;
  updatedAtMs: number;
}

export interface WorldResourceNode {
  id: string;
  kind: ResourceNodeKind;
  x: number;
  y: number;
  hp: number;
  maxHp: number;
  treeVariant: number; // 0..11
  respawnAtMs: number;
  hitFlashTimer: number;
}

export type MonsterSpeciesId =
  | 'FOREST_SLIME'
  | 'WILD_SHROOM'
  | 'BANDIT_RAT'
  | 'CAVE_BAT'
  | 'GOBLIN_RAIDER'
  | 'GIANT_HORNET'
  | 'FROG_WARRIOR'
  | 'MOSSY_BOAR'
  | 'EMERALD_COBRA'
  | 'SHADOW_WOLF'
  | 'VENOM_SPIDER'
  | 'ANCIENT_SKELETON'
  | 'WATER_ELEMENTAL'
  | 'ANCIENT_TREANT'
  | 'STONE_GOLEM'
  | 'ORC_WARLORD'
  | 'DESERT_SCORPION'
  | 'CURSED_MUMMY'
  | 'SKY_GRIFFIN'
  | 'STONE_GARGOYLE'
  | 'MINOTAUR_BERSERKER'
  | 'FLAME_WYVERN'
  | 'FROST_YETI'
  | 'ICE_ELEMENTAL'
  | 'ARMORED_POLAR_BEAR'
  | 'SHADOW_NECROMANCER'
  | 'DARK_KNIGHT'
  | 'INFERNAL_DEMON'
  | 'GIFT_GOBLIN';

export interface MonsterSpeciesDef {
  id: MonsterSpeciesId;
  displayName: string;
  level: number;
  maxHp: number;
  attack: number;
  moveSpeed: number;
  aggroRadius: number;
  attackRange: number;
  xpReward: number;
  goldReward: number;
  dropItemId: string;
  dropChance: number;
  secondaryDropId?: string;
  secondaryDropChance?: number;
  radius: number;
  accentHex: string;
  isFleeing?: boolean;
  spriteSheetKey?: string;
  spriteCols?: number;
  staticSpritePrefix?: string;
}

export interface WorldMonster {
  id: string;
  speciesId: MonsterSpeciesId;
  homeX: number;
  homeY: number;
  x: number;
  y: number;
  patrolTargetX: number;
  patrolTargetY: number;
  hp: number;
  maxHp: number;
  facing: Facing;
  isMoving: boolean;
  isAggro: boolean;
  attackCooldown: number;
  windupTimer: number;
  hitFlashTimer: number;
  respawnAtMs: number;
  animTime: number;
}

export interface RaidBossDef {
  id: 'golem_titan' | 'ignis_dragon' | 'abyssal_kronos';
  name: string;
  tier: number;
  recommendedLevel: number;
  maxHp: number;
  attack: number;
  arenaX: number;
  arenaY: number;
  goldReward: number;
  xpReward: number;
  relicDropId: string;
  accentHex: string;
  description: string;
}

export interface ActiveRaidBoss {
  defId: RaidBossDef['id'];
  x: number;
  y: number;
  hp: number;
  maxHp: number;
  facing: Facing;
  isAttacking: boolean;
  attackCooldown: number;
  aoeWindupTimer: number;
  aoeTargetX: number;
  aoeTargetY: number;
  hitFlashTimer: number;
  animTime: number;
  defeated: boolean;
  rewardClaimed: boolean;
  damageDealtByPlayer: number;
  allies: { name: string; damage: number; classLabel: string }[];
}

export interface ProjectileVfx {
  id: string;
  x: number;
  y: number;
  vx: number;
  vy: number;
  damage: number;
  radius: number;
  kind: 'mage_basic' | 'mage_skill1' | 'mage_skill2';
  tier: number;
  life: number;
  maxLife: number;
  color: string;
  hitIds: string[];
}

export interface ParticleVfx {
  x: number;
  y: number;
  vx: number;
  vy: number;
  size: number;
  color: string;
  life: number;
  maxLife: number;
}

export interface FloatingPopup {
  id: string;
  x: number;
  y: number;
  text: string;
  color: string;
  life: number;
  maxLife: number;
  big?: boolean;
}

export interface ActiveTeleportFx {
  x: number;
  y: number;
  tier: number;
  elapsed: number;
  duration: number;
}

export interface ActiveSkill2Vfx {
  x: number;
  y: number;
  tier: number;
  elapsed: number;
  duration: number;
}

export interface FishingMinigame {
  active: boolean;
  castX: number;
  castY: number;
  cursor: number; // 0..1
  cursorDir: number;
  zoneStart: number;
  zoneWidth: number;
  progress: number; // 0..1
  timeLeft: number;
}

export interface HouseNpcState {
  x: number;
  y: number;
  targetX: number;
  targetY: number;
  facing: Facing;
  activity: 'walk' | 'mop' | 'cook' | 'sit' | 'dance';
  activityTimer: number;
  animTime: number;
  dialogText: string | null;
  dialogPortrait: 'happy' | 'blush' | 'thinking' | 'surprise';
  dialogTimer: number;
}

export type NearbyTarget =
  | { kind: 'MONSTER'; id: string; label: string }
  | { kind: 'RAID_BOSS'; id: string; label: string }
  | { kind: 'RESOURCE'; id: string; label: string; isTree: boolean }
  | { kind: 'NPC'; id: string; label: string }
  | { kind: 'KIOSK'; panel: PanelId; label: string }
  | { kind: 'WORKSHOP'; panel: PanelId; label: string }
  | { kind: 'MINE_ENTRANCE'; caveIndex: number; label: string }
  | { kind: 'MINE_EXIT'; label: string }
  | { kind: 'ESTATE_GATE'; label: string }
  | { kind: 'ESTATE_EXIT'; label: string }
  | { kind: 'HOUSE_DOOR'; label: string }
  | { kind: 'HOUSE_EXIT'; label: string }
  | { kind: 'HOUSE_NPC'; label: string }
  | { kind: 'FARM_PLOT'; plotId: string; label: string; action: 'PLANT' | 'WATER' | 'HARVEST' }
  | { kind: 'ANIMAL'; animalId: string; label: string }
  | { kind: 'WATER_FISH'; castX: number; castY: number; label: string }
  | { kind: 'NONE'; label: string };

export type RoomKind = 'WORLD' | 'ESTATE' | 'HOUSE_INTERIOR' | 'MINING_CAVE';

export interface MapLandmarkDef {
  id: string;
  name: string;
  subtitle: string;
  x: number;
  y: number;
  category: 'TOWN' | 'BIOME' | 'MINE' | 'BOSS' | 'ESTATE';
  recommendedLevel?: number;
  color: string;
}

export interface TradeListing {
  id: string;
  sellerName: string;
  itemId: string;
  qty: number;
  totalPrice: number;
  isPlayerOwned: boolean;
  createdAtMs: number;
}

export interface VillageMessage {
  id: string;
  sender: string;
  text: string;
  timestampMs: number;
  badge?: string;
}

export interface RankEntry {
  id: string;
  name: string;
  title: string;
  level: number;
  power: number;
  houseLevel: number;
  gender: CharacterAppearance['gender'];
  isPlayer?: boolean;
}

export interface GameSettings {
  sfxEnabled: boolean;
  sfxVolume: number;
  showDamageNumbers: boolean;
  showMinimap: boolean;
  highQualityParticles: boolean;
}
