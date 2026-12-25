import { useCallback, useEffect, useRef, useState } from 'react';
import {
  CHARACTER_TIERS,
  CHRISTMAS_EVENT,
  COSMETIC_CATALOG,
  DAILY_LOGIN_REWARDS,
  MONSTER_SPECIES,
  RAID_BOSSES,
  TELEPORT_FX_TIERS,
} from '../data/combatCatalog';
import {
  COOKING_RECIPES,
  CROP_BY_ID,
  CROP_BY_SEED,
  FOOD_BUFFS,
  getToolUpgradeCost,
  HOUSE_TIERS,
  ITEM_BY_ID,
  LIVESTOCK_CATALOG,
  QUESTS,
  STONE_WORKSHOP_RECIPES,
  STRUCTURES,
  VILLAGE_NPCS,
  WEAPON_BY_ID,
  WOOD_WORKSHOP_RECIPES,
  xpRequiredForLevel,
  computePlayerStats,
} from '../data/gameCatalog';
import {
  loadSettings,
  loadTradeListings,
  loadVillageMessages,
  saveSettings,
  saveSlot,
  saveTradeListings,
  saveVillageMessages,
  todayDateString,
} from '../data/localStore';
import type {
  ActiveJob,
  ActiveRaidBoss,
  ActiveSkill2Vfx,
  ActiveTeleportFx,
  AnimalSpecies,
  Facing,
  FishingMinigame,
  FloatingPopup,
  GameSettings,
  HeroActionAnim,
  HouseNpcState,
  NearbyTarget,
  PanelId,
  ParticleVfx,
  PenKind,
  PlayerSave,
  ProjectileVfx,
  RaidBossDef,
  RoomKind,
  StructureType,
  TradeListing,
  VillageMessage,
  WeatherKind,
  WorldMonster,
  WorldResourceNode,
} from '../data/types';
import { audioManager } from './audioManager';
import {
  createInitialMonsters,
  createInitialWorldResources,
  createMiningCaveNodes,
  findNearbyFishingSpot,
  getBiomeAt,
  getEstateBounds,
  HOUSE_INTERIOR_BOUNDS,
  isPointInWater,
  MINE_ENTRANCES,
  MINING_CAVE_BOUNDS,
  WORLD_BOUNDS,
  WORLD_KIOSKS,
} from './worldLayout';

export interface SimRuntime {
  room: RoomKind;
  returnWorldX: number;
  returnWorldY: number;
  playerX: number;
  playerY: number;
  facing: Facing;
  isMoving: boolean;
  isSprinting: boolean;
  walkTime: number;
  actionAnim: HeroActionAnim;
  actionTimer: number;
  attackCooldown: number;
  skill1Cooldown: number;
  skill2Cooldown: number;
  hurtFlashTimer: number;
  camX: number;
  camY: number;
  shakeTimer: number;
  shakeMag: number;
  worldResources: WorldResourceNode[];
  caveResources: WorldResourceNode[];
  monsters: WorldMonster[];
  activeBoss: ActiveRaidBoss | null;
  projectiles: ProjectileVfx[];
  particles: ParticleVfx[];
  popups: FloatingPopup[];
  teleportFx: ActiveTeleportFx | null;
  skill2Vfx: ActiveSkill2Vfx | null;
  fishing: FishingMinigame | null;
  houseNpc: HouseNpcState;
  dayTimeSec: number; // 0..660
  weather: WeatherKind;
  weatherTimer: number;
  waypoint: { x: number; y: number; label: string } | null;
  nearbyTarget: NearbyTarget;
  placementMode: { kind: 'ESTATE_ITEM' | 'STRUCTURE' | 'FURNITURE'; itemId: string; rotation: number } | null;
  joystickVec: { x: number; y: number };
  keysHeld: Set<string>;
}

const LUNA_DIALOGS: Array<{ text: string; portrait: HouseNpcState['dialogPortrait'] }> = [
  { text: 'Selamat datang pulang! Rumah ini terasa semakin hangat dan nyaman.', portrait: 'happy' },
  { text: 'Aku baru selesai mengepel lantai dan merapikan rak buku untukmu!', portrait: 'happy' },
  { text: 'Apakah kamu ingin menata furnitur baru hari ini? Aku siap membantu!', portrait: 'thinking' },
  { text: 'Wah, petualanganmu di Lembah Agung pasti seru sekali ya!', portrait: 'surprise' },
  { text: 'Jangan lupa istirahat dan makan masakan hangat sebelum berburu lagi~', portrait: 'blush' },
];

export const ESTATE_UNLOCK_GOLD = 2500;
export const ESTATE_UNLOCK_LEVEL = 5;

export function useGameEngine(initialSave: PlayerSave) {
  const [save, setSave] = useState<PlayerSave>(() => {
    const today = todayDateString();
    const next = { ...initialSave };
    if (next.lastLoginDay !== today) {
      next.loginStreak = Math.min(7, (next.loginStreak || 0) + 1);
      next.lastLoginDay = today;
    }
    return next;
  });
  const saveRef = useRef<PlayerSave>(save);
  saveRef.current = save;

  const [settings, setSettingsState] = useState<GameSettings>(() => {
    const s = loadSettings();
    audioManager.enabled = s.sfxEnabled;
    audioManager.volume = s.sfxVolume;
    return s;
  });
  const settingsRef = useRef(settings);
  settingsRef.current = settings;

  const [activePanel, setActivePanel] = useState<PanelId>('NONE');
  const [selectedNpcId, setSelectedNpcId] = useState<string | null>(null);
  const [toast, setToast] = useState<{ text: string; tone: 'gold' | 'emerald' | 'crimson' } | null>(null);
  const [showEventBanner, setShowEventBanner] = useState<boolean>(() => CHRISTMAS_EVENT.isActive());
  const [trades, setTrades] = useState<TradeListing[]>(() => loadTradeListings());
  const [messages, setMessages] = useState<VillageMessage[]>(() => loadVillageMessages());
  const [hudTick, setHudTick] = useState(0);

  const simRef = useRef<SimRuntime>({
    room: 'WORLD',
    returnWorldX: initialSave.playerX || WORLD_BOUNDS.SPAWN_X,
    returnWorldY: initialSave.playerY || WORLD_BOUNDS.SPAWN_Y,
    playerX: initialSave.playerX || WORLD_BOUNDS.SPAWN_X,
    playerY: initialSave.playerY || WORLD_BOUNDS.SPAWN_Y,
    facing: 'DOWN',
    isMoving: false,
    isSprinting: false,
    walkTime: 0,
    actionAnim: 'NONE',
    actionTimer: 0,
    attackCooldown: 0,
    skill1Cooldown: 0,
    skill2Cooldown: 0,
    hurtFlashTimer: 0,
    camX: initialSave.playerX || WORLD_BOUNDS.SPAWN_X,
    camY: initialSave.playerY || WORLD_BOUNDS.SPAWN_Y,
    shakeTimer: 0,
    shakeMag: 0,
    worldResources: createInitialWorldResources(),
    caveResources: createMiningCaveNodes(),
    monsters: createInitialMonsters(),
    activeBoss: null,
    projectiles: [],
    particles: [],
    popups: [],
    teleportFx: null,
    skill2Vfx: null,
    fishing: null,
    houseNpc: {
      x: 680,
      y: 440,
      targetX: 920,
      targetY: 480,
      facing: 'DOWN',
      activity: 'mop',
      activityTimer: 6,
      animTime: 0,
      dialogText: null,
      dialogPortrait: 'happy',
      dialogTimer: 0,
    },
    dayTimeSec: 120,
    weather: CHRISTMAS_EVENT.isActive() ? 'SNOW' : 'CLEAR',
    weatherTimer: 120,
    waypoint: null,
    nearbyTarget: { kind: 'NONE', label: 'Aksi' },
    placementMode: null,
    joystickVec: { x: 0, y: 0 },
    keysHeld: new Set<string>(),
  });

  const toastTimerRef = useRef<number | null>(null);
  const showToast = useCallback((text: string, tone: 'gold' | 'emerald' | 'crimson' = 'gold') => {
    setToast({ text, tone });
    if (toastTimerRef.current) window.clearTimeout(toastTimerRef.current);
    toastTimerRef.current = window.setTimeout(() => setToast(null), 2800);
  }, []);

  const addPopup = useCallback((x: number, y: number, text: string, color = '#FFF5D6', big = false) => {
    if (!settingsRef.current.showDamageNumbers && !big) return;
    simRef.current.popups.push({
      id: `pop_${Math.random().toString(36).slice(2, 8)}`,
      x,
      y,
      text,
      color,
      life: 1.05,
      maxLife: 1.05,
      big,
    });
  }, []);

  const spawnParticles = useCallback((x: number, y: number, color: string, count = 8, speed = 110) => {
    const cap = settingsRef.current.highQualityParticles ? count : Math.ceil(count * 0.5);
    for (let i = 0; i < cap; i++) {
      const ang = Math.random() * Math.PI * 2;
      const spd = (0.4 + Math.random() * 0.8) * speed;
      simRef.current.particles.push({
        x,
        y,
        vx: Math.cos(ang) * spd,
        vy: Math.sin(ang) * spd - 30,
        size: 3 + Math.random() * 4,
        color,
        life: 0.45 + Math.random() * 0.35,
        maxLife: 0.8,
      });
    }
  }, []);

  const mutateSave = useCallback((updater: (prev: PlayerSave) => PlayerSave, immediatePersist = false) => {
    setSave((prev) => {
      const next = updater(prev);
      saveRef.current = next;
      if (immediatePersist) {
        saveSlot(next);
      }
      return next;
    });
  }, []);

  const grantXpAndProgress = useCallback(
    (
      xpGain: number,
      goldGain = 0,
      itemsToAdd?: Record<string, number>,
      questKey?: string,
      questInc = 1,
      extraUpdater?: (s: PlayerSave) => Partial<PlayerSave>
    ) => {
      let leveledUpTo = 0;
      mutateSave((prev) => {
        const inv = { ...prev.inventory };
        if (itemsToAdd) {
          for (const [k, qty] of Object.entries(itemsToAdd)) {
            if (qty > 0) inv[k] = (inv[k] ?? 0) + qty;
          }
        }
        let level = prev.level;
        let xp = prev.xp + xpGain;
        let statPoints = prev.statPoints;
        while (xp >= xpRequiredForLevel(level)) {
          xp -= xpRequiredForLevel(level);
          level += 1;
          statPoints += 3;
          leveledUpTo = level;
        }
        const qp = { ...prev.questProgress };
        if (questKey) {
          qp[questKey] = (qp[questKey] ?? 0) + questInc;
        }
        const draft: PlayerSave = {
          ...prev,
          level,
          xp,
          gold: prev.gold + goldGain,
          statPoints,
          inventory: inv,
          questProgress: qp,
          ...(extraUpdater ? extraUpdater(prev) : {}),
        };
        const stats = computePlayerStats(draft);
        draft.maxHp = stats.maxHp;
        draft.maxMp = stats.maxMp;
        draft.maxEnergy = stats.maxEnergy;
        if (leveledUpTo > 0) {
          draft.hp = stats.maxHp;
          draft.mp = stats.maxMp;
          draft.energy = stats.maxEnergy;
        }
        return draft;
      });
      if (leveledUpTo > 0) {
        audioManager.play('levelup');
        addPopup(simRef.current.playerX, simRef.current.playerY - 70, `NAIK LEVEL ${leveledUpTo}!`, '#FFD85A', true);
        spawnParticles(simRef.current.playerX, simRef.current.playerY - 24, '#FFD85A', 22, 165);
        showToast(`Selamat! Naik ke Level ${leveledUpTo} (+3 Poin Stat)`, 'gold');
      }
    },
    [addPopup, mutateSave, showToast, spawnParticles]
  );

  // Trigger Teleport with animated sprite FX
  const teleportTo = useCallback(
    (x: number, y: number, room: RoomKind = 'WORLD', label?: string) => {
      const sim = simRef.current;
      sim.room = room;
      sim.playerX = x;
      sim.playerY = y;
      sim.camX = x;
      sim.camY = y;
      sim.fishing = null;
      sim.placementMode = null;
      sim.teleportFx = {
        x,
        y,
        tier: saveRef.current.appearance.teleportFxTier || 1,
        elapsed: 0,
        duration: 1.05,
      };
      audioManager.play('teleport');
      spawnParticles(x, y - 20, '#8AD8FF', 16, 130);
      if (room === 'WORLD') {
        mutateSave((s) => ({ ...s, playerX: Math.round(x), playerY: Math.round(y) }), true);
      }
      if (label) {
        showToast(`Teleportasi ke ${label}`, 'emerald');
      }
      setHudTick((t) => t + 1);
    },
    [mutateSave, showToast, spawnParticles]
  );

  // Enter Estate
  const enterEstate = useCallback(() => {
    const cur = saveRef.current;
    if (!cur.estateUnlocked) {
      setActivePanel('ESTATE_GATE');
      return;
    }
    const sim = simRef.current;
    if (sim.room === 'WORLD') {
      sim.returnWorldX = sim.playerX;
      sim.returnWorldY = sim.playerY;
    }
    const bounds = getEstateBounds(cur.houseLevel);
    teleportTo(bounds.spawnX, bounds.spawnY, 'ESTATE', 'Wilayahku');
  }, [teleportTo]);

  const unlockEstate = useCallback(() => {
    const cur = saveRef.current;
    if (cur.estateUnlocked) {
      setActivePanel('NONE');
      enterEstate();
      return;
    }
    if (cur.level < ESTATE_UNLOCK_LEVEL && cur.gold < ESTATE_UNLOCK_GOLD) {
      showToast(`Butuh ${ESTATE_UNLOCK_GOLD.toLocaleString('id-ID')}G atau Level ${ESTATE_UNLOCK_LEVEL} untuk membuka Wilayahku!`, 'crimson');
      return;
    }
    const cost = cur.level >= ESTATE_UNLOCK_LEVEL ? Math.min(cur.gold, 1000) : ESTATE_UNLOCK_GOLD;
    if (cur.gold < cost) {
      showToast(`Emas tidak cukup (butuh ${cost.toLocaleString('id-ID')}G).`, 'crimson');
      return;
    }
    mutateSave((s) => ({ ...s, estateUnlocked: true, gold: s.gold - cost }), true);
    audioManager.play('levelup');
    setActivePanel('NONE');
    const bounds = getEstateBounds(cur.houseLevel);
    teleportTo(bounds.spawnX, bounds.spawnY, 'ESTATE', 'Wilayahku Terbuka!');
  }, [enterEstate, mutateSave, showToast, teleportTo]);

  const enterHouseInterior = useCallback(() => {
    setActivePanel('NONE');
    teleportTo(HOUSE_INTERIOR_BOUNDS.SPAWN_X, HOUSE_INTERIOR_BOUNDS.SPAWN_Y, 'HOUSE_INTERIOR', 'Dalam Rumah');
  }, [teleportTo]);

  const exitToEstate = useCallback(() => {
    const bounds = getEstateBounds(saveRef.current.houseLevel);
    teleportTo(bounds.houseDoorX, bounds.houseDoorY + 40, 'ESTATE', 'Halaman Wilayahku');
  }, [teleportTo]);

  const exitToWorld = useCallback(() => {
    const sim = simRef.current;
    teleportTo(sim.returnWorldX || WORLD_BOUNDS.ESTATE_GATE_X, sim.returnWorldY || WORLD_BOUNDS.ESTATE_GATE_Y + 70, 'WORLD', 'Lembah Agung');
  }, [teleportTo]);

  const enterMiningCave = useCallback(() => {
    const sim = simRef.current;
    if (sim.room === 'WORLD') {
      sim.returnWorldX = sim.playerX;
      sim.returnWorldY = sim.playerY + 55;
    }
    teleportTo(MINING_CAVE_BOUNDS.SPAWN_X, MINING_CAVE_BOUNDS.SPAWN_Y, 'MINING_CAVE', 'Gua Tambang Dalam');
  }, [teleportTo]);

  // Damage a monster or raid boss
  const applyDamageToMonster = useCallback(
    (mon: WorldMonster, rawDmg: number, isCrit: boolean) => {
      if (mon.hp <= 0) return;
      mon.hp = Math.max(0, mon.hp - rawDmg);
      mon.hitFlashTimer = 0.16;
      mon.isAggro = true;
      addPopup(
        mon.x,
        mon.y - 42,
        isCrit ? `CRIT ${rawDmg}!` : `-${rawDmg}`,
        isCrit ? '#FFD85A' : '#FFFFFF',
        isCrit
      );
      const spec = MONSTER_SPECIES[mon.speciesId];
      spawnParticles(mon.x, mon.y - 18, isCrit ? '#FFD85A' : spec.accentHex, isCrit ? 12 : 6, 130);

      if (mon.hp <= 0) {
        mon.respawnAtMs = Date.now() + (mon.speciesId === 'GIFT_GOBLIN' ? 45000 : 18000);
        const drops: Record<string, number> = {};
        if (Math.random() <= spec.dropChance) {
          drops[spec.dropItemId] = (drops[spec.dropItemId] ?? 0) + (mon.speciesId === 'GIFT_GOBLIN' ? 12 : 1);
        }
        // Christmas event bonus gift drop from any monster!
        if (CHRISTMAS_EVENT.isActive() && mon.speciesId !== 'GIFT_GOBLIN' && Math.random() < 0.45) {
          drops.christmas_gift = (drops.christmas_gift ?? 0) + 2;
        }
        grantXpAndProgress(
          spec.xpReward,
          spec.goldReward,
          drops,
          'kill',
          1,
          (s) => ({ monstersDefeated: s.monstersDefeated + 1 })
        );
        const dropText = Object.entries(drops)
          .map(([id, q]) => `+${q} ${ITEM_BY_ID[id]?.name ?? id}`)
          .join(', ');
        addPopup(mon.x, mon.y - 68, `+${spec.goldReward}G +${spec.xpReward}XP`, '#7CF29C', false);
        if (dropText) {
          showToast(`${spec.displayName} kalah! ${dropText}`, 'emerald');
        }
      }
    },
    [addPopup, grantXpAndProgress, showToast, spawnParticles]
  );

  const applyDamageToBoss = useCallback(
    (rawDmg: number, isCrit: boolean) => {
      const boss = simRef.current.activeBoss;
      if (!boss || boss.defeated) return;
      boss.hp = Math.max(0, boss.hp - rawDmg);
      boss.damageDealtByPlayer += rawDmg;
      boss.hitFlashTimer = 0.16;
      addPopup(
        boss.x,
        boss.y - 78,
        isCrit ? `CRIT ${rawDmg}!` : `-${rawDmg}`,
        isCrit ? '#FFD85A' : '#FFDFBA',
        isCrit
      );
      spawnParticles(boss.x, boss.y - 34, isCrit ? '#FFD85A' : '#FF7B54', 10, 150);

      if (boss.hp <= 0) {
        boss.defeated = true;
        audioManager.play('levelup');
        const def = RAID_BOSSES.find((b) => b.id === boss.defId);
        showToast(`${def?.name ?? 'Raid Boss'} berhasil ditaklukkan! Klaim hadiah di Panel Raid!`, 'gold');
        setHudTick((t) => t + 1);
      }
    },
    [addPopup, showToast, spawnParticles]
  );

  // Combat Attack (Basic, Skill 1, Skill 2)
  const performCombatAttack = useCallback(
    (kind: 'basic' | 'skill1' | 'skill2') => {
      const sim = simRef.current;
      const cur = saveRef.current;
      const stats = computePlayerStats(cur);
      const isMage = cur.appearance.gender === 'mage';

      if (kind === 'basic' && sim.attackCooldown > 0) return;
      if (kind === 'skill1') {
        if (sim.skill1Cooldown > 0) return;
        if (cur.mp < 16) {
          showToast('MP tidak cukup untuk Skill 1 (butuh 16 MP)!', 'crimson');
          return;
        }
      }
      if (kind === 'skill2') {
        if (sim.skill2Cooldown > 0) return;
        if (cur.mp < 32) {
          showToast('MP tidak cukup untuk Skill 2 (butuh 32 MP)!', 'crimson');
          return;
        }
      }

      const mpCost = kind === 'skill1' ? 16 : kind === 'skill2' ? 32 : 0;
      if (mpCost > 0) {
        mutateSave((s) => ({ ...s, mp: Math.max(0, s.mp - mpCost) }));
      }

      sim.attackCooldown = kind === 'basic' ? 0.34 : 0.42;
      if (kind === 'skill1') sim.skill1Cooldown = 3.2;
      if (kind === 'skill2') sim.skill2Cooldown = 7.0;
      sim.actionAnim = kind === 'basic' ? 'ATTACK' : kind === 'skill1' ? 'SPIN' : 'SKILL2';
      sim.actionTimer = kind === 'skill2' ? 0.52 : 0.34;

      const mult = kind === 'basic' ? 1.0 : kind === 'skill1' ? 1.65 : 2.6;
      const isCrit = Math.random() < stats.critChance + (kind === 'skill2' ? 0.15 : 0);
      const calcDmg = Math.max(5, Math.round(stats.attack * mult * (0.92 + Math.random() * 0.18) * (isCrit ? 1.65 : 1)));

      // Determine aim direction toward nearest enemy or facing
      let dirX = sim.facing === 'RIGHT' ? 1 : sim.facing === 'LEFT' ? -1 : 0;
      let dirY = sim.facing === 'DOWN' ? 1 : sim.facing === 'UP' ? -1 : 0;
      let nearestEnemyDist = isMage ? 420 : 180;
      let targetX = sim.playerX + dirX * 90;
      let targetY = sim.playerY + dirY * 90;

      if (sim.room === 'WORLD') {
        for (const m of sim.monsters) {
          if (m.hp <= 0) continue;
          const d = Math.hypot(m.x - sim.playerX, m.y - sim.playerY);
          if (d < nearestEnemyDist) {
            nearestEnemyDist = d;
            targetX = m.x;
            targetY = m.y;
          }
        }
        if (sim.activeBoss && !sim.activeBoss.defeated) {
          const d = Math.hypot(sim.activeBoss.x - sim.playerX, sim.activeBoss.y - sim.playerY);
          if (d < nearestEnemyDist + 80) {
            nearestEnemyDist = d;
            targetX = sim.activeBoss.x;
            targetY = sim.activeBoss.y;
          }
        }
        const dx = targetX - sim.playerX;
        const dy = targetY - sim.playerY;
        const len = Math.hypot(dx, dy);
        if (len > 4) {
          dirX = dx / len;
          dirY = dy / len;
          if (Math.abs(dirX) > Math.abs(dirY)) {
            sim.facing = dirX > 0 ? 'RIGHT' : 'LEFT';
          } else {
            sim.facing = dirY > 0 ? 'DOWN' : 'UP';
          }
        }
      }

      if (kind === 'skill2') {
        audioManager.play('skill');
        sim.shakeTimer = 0.28;
        sim.shakeMag = 7;
        sim.skill2Vfx = {
          x: isMage ? targetX : sim.playerX,
          y: isMage ? targetY : sim.playerY,
          tier: cur.appearance.characterTier || 1,
          elapsed: 0,
          duration: 0.72,
        };
        const cx = sim.skill2Vfx.x;
        const cy = sim.skill2Vfx.y;
        spawnParticles(cx, cy - 20, '#F5B041', 18, 180);
        if (sim.room === 'WORLD') {
          for (const m of sim.monsters) {
            if (m.hp > 0 && Math.hypot(m.x - cx, m.y - cy) <= 195) {
              applyDamageToMonster(m, calcDmg, isCrit);
            }
          }
          if (sim.activeBoss && !sim.activeBoss.defeated && Math.hypot(sim.activeBoss.x - cx, sim.activeBoss.y - cy) <= 235) {
            applyDamageToBoss(calcDmg, isCrit);
          }
        }
        return;
      }

      if (isMage) {
        audioManager.play(kind === 'skill1' ? 'skill' : 'magic');
        const speed = kind === 'skill1' ? 560 : 500;
        const count = kind === 'skill1' ? 3 : 1;
        for (let i = 0; i < count; i++) {
          const spread = count === 1 ? 0 : (i - 1) * 0.24;
          const baseAng = Math.atan2(dirY, dirX) + spread;
          sim.projectiles.push({
            id: `proj_${Math.random().toString(36).slice(2, 8)}`,
            x: sim.playerX + Math.cos(baseAng) * 26,
            y: sim.playerY - 24 + Math.sin(baseAng) * 26,
            vx: Math.cos(baseAng) * speed,
            vy: Math.sin(baseAng) * speed,
            damage: calcDmg,
            radius: kind === 'skill1' ? 36 : 24,
            kind: kind === 'skill1' ? 'mage_skill1' : 'mage_basic',
            tier: cur.appearance.characterTier || 1,
            life: 0.85,
            maxLife: 0.85,
            color: kind === 'skill1' ? '#9B6BFF' : '#4FC3F7',
            hitIds: [],
          });
        }
        return;
      }

      // Melee strike / spin
      audioManager.play(kind === 'skill1' ? 'skill' : 'slash');
      const range = kind === 'skill1' ? 148 : 112;
      const hitCx = kind === 'skill1' ? sim.playerX : sim.playerX + dirX * 42;
      const hitCy = kind === 'skill1' ? sim.playerY : sim.playerY + dirY * 42;
      spawnParticles(hitCx, hitCy - 20, kind === 'skill1' ? '#FFD85A' : '#FFF3D1', kind === 'skill1' ? 14 : 6, 130);
      if (sim.room === 'WORLD') {
        for (const m of sim.monsters) {
          if (m.hp > 0 && Math.hypot(m.x - hitCx, m.y - hitCy) <= range) {
            applyDamageToMonster(m, calcDmg, isCrit);
          }
        }
        if (sim.activeBoss && !sim.activeBoss.defeated && Math.hypot(sim.activeBoss.x - hitCx, sim.activeBoss.y - hitCy) <= range + 52) {
          applyDamageToBoss(calcDmg, isCrit);
        }
      }
    },
    [applyDamageToBoss, applyDamageToMonster, mutateSave, showToast, spawnParticles]
  );

  // Gather Resource Node (Tree or Rock/Ore)
  const hitResourceNode = useCallback(
    (node: WorldResourceNode) => {
      const sim = simRef.current;
      const cur = saveRef.current;
      const isTree = node.kind === 'PINE_TREE' || node.kind === 'OAK_TREE' || node.kind === 'IRONWOOD_TREE';
      if (cur.energy < 3) {
        showToast('Stamina habis! Makan roti atau istirahat sebentar.', 'crimson');
        return;
      }
      const toolPower = isTree ? cur.axeLevel : cur.pickaxeLevel;
      sim.actionAnim = isTree ? 'CHOP' : 'MINE';
      sim.actionTimer = 0.32;
      sim.attackCooldown = 0.36;
      node.hitFlashTimer = 0.14;
      node.hp = Math.max(0, node.hp - toolPower);
      audioManager.play(isTree ? 'chop' : 'mine');
      mutateSave((s) => ({ ...s, energy: Math.max(0, s.energy - 3) }));
      spawnParticles(node.x, node.y - 26, isTree ? '#94C973' : '#C8C2B8', 7, 100);
      addPopup(node.x, node.y - 44, `-${toolPower}`, '#FFF0C2', false);

      if (node.hp <= 0) {
        node.respawnAtMs = Date.now() + 26000;
        let dropId = 'wood_pine';
        let qty = 2 + Math.floor(toolPower * 0.6);
        let xp = 16;
        if (node.kind === 'PINE_TREE') {
          dropId = node.treeVariant === 4 ? 'wood_sakura' : node.treeVariant === 5 ? 'wood_snow' : 'wood_pine';
          xp = 16;
        } else if (node.kind === 'OAK_TREE') {
          dropId = node.treeVariant === 4 ? 'wood_sakura' : node.treeVariant === 3 ? 'wood_palm' : 'wood_oak';
          xp = 24;
        } else if (node.kind === 'IRONWOOD_TREE') {
          dropId = 'wood_iron';
          xp = 36;
        } else if (node.kind === 'STONE_ROCK') {
          dropId = 'stone';
          xp = 18;
        } else if (node.kind === 'IRON_VEIN') {
          dropId = 'iron_ore';
          xp = 28;
        } else if (node.kind === 'GOLD_VEIN') {
          dropId = 'gold_ore';
          xp = 42;
        } else if (node.kind === 'CRYSTAL_VEIN') {
          dropId = 'crystal_shard';
          qty = 1 + Math.floor(toolPower * 0.4);
          xp = 58;
        }
        grantXpAndProgress(xp, 8, { [dropId]: qty }, isTree ? 'chop' : 'mine', 1, (s) => ({
          totalChopped: isTree ? s.totalChopped + 1 : s.totalChopped,
          totalMined: !isTree ? s.totalMined + 1 : s.totalMined,
        }));
        const itemName = ITEM_BY_ID[dropId]?.name ?? dropId;
        addPopup(node.x, node.y - 68, `+${qty} ${itemName}`, '#A8F5A2', true);
      }
    },
    [addPopup, grantXpAndProgress, mutateSave, showToast, spawnParticles]
  );

  // Fishing Reel / Start
  const handleFishingAction = useCallback(
    (castX?: number, castY?: number) => {
      const sim = simRef.current;
      const cur = saveRef.current;
      if (sim.fishing?.active) {
        const f = sim.fishing;
        const inZone = f.cursor >= f.zoneStart && f.cursor <= f.zoneStart + f.zoneWidth;
        if (inZone) {
          f.progress = Math.min(1, f.progress + 0.36);
          audioManager.play('ui');
          spawnParticles(f.castX, f.castY, '#7CE0FF', 6, 80);
          if (f.progress >= 1) {
            const isKoi = Math.random() < 0.18 + cur.rodLevel * 0.05;
            const fishId = isKoi ? 'golden_koi' : 'river_fish';
            const fishName = ITEM_BY_ID[fishId]?.name ?? fishId;
            sim.fishing = null;
            audioManager.play('fish_catch');
            grantXpAndProgress(isKoi ? 68 : 26, isKoi ? 45 : 12, { [fishId]: 1 }, 'fish', 1, (s) => ({
              totalFishCaught: s.totalFishCaught + 1,
            }));
            addPopup(sim.playerX, sim.playerY - 64, `Dapat ${fishName}!`, isKoi ? '#FFD85A' : '#7CE0FF', true);
            showToast(`Berhasil menangkap ${fishName}!`, 'emerald');
          }
        } else {
          f.progress = Math.max(0, f.progress - 0.14);
          audioManager.play('hurt');
        }
        setHudTick((t) => t + 1);
        return;
      }

      if (castX === undefined || castY === undefined) return;
      if (cur.energy < 4) {
        showToast('Stamina terlalu rendah untuk memancing!', 'crimson');
        return;
      }
      mutateSave((s) => ({ ...s, energy: Math.max(0, s.energy - 4) }));
      sim.actionAnim = 'FISH';
      sim.actionTimer = 0.6;
      audioManager.play('fish_cast');
      sim.fishing = {
        active: true,
        castX,
        castY,
        cursor: 0.1,
        cursorDir: 1,
        zoneStart: 0.32 + Math.random() * 0.25,
        zoneWidth: Math.min(0.36, 0.2 + cur.rodLevel * 0.03),
        progress: 0.25,
        timeLeft: 10,
      };
      setHudTick((t) => t + 1);
    },
    [addPopup, grantXpAndProgress, mutateSave, showToast, spawnParticles]
  );

  // Place Estate Item / Structure / Furniture at current position
  const confirmPlacement = useCallback(() => {
    const sim = simRef.current;
    const mode = sim.placementMode;
    if (!mode) return;
    const cur = saveRef.current;

    if (mode.kind === 'FURNITURE' && sim.room === 'HOUSE_INTERIOR') {
      const gx = Math.max(0, Math.min(HOUSE_INTERIOR_BOUNDS.GRID_COLS - 1, Math.floor((sim.playerX - HOUSE_INTERIOR_BOUNDS.OFFSET_X) / HOUSE_INTERIOR_BOUNDS.CELL_W)));
      const gy = Math.max(0, Math.min(HOUSE_INTERIOR_BOUNDS.GRID_ROWS - 1, Math.floor((sim.playerY - HOUSE_INTERIOR_BOUNDS.OFFSET_Y) / HOUSE_INTERIOR_BOUNDS.CELL_H)));
      const qty = cur.inventory[mode.itemId] ?? 0;
      if (qty <= 0) {
        sim.placementMode = null;
        return;
      }
      mutateSave((s) => {
        const inv = { ...s.inventory, [mode.itemId]: Math.max(0, (s.inventory[mode.itemId] ?? 0) - 1) };
        if (inv[mode.itemId] <= 0) delete inv[mode.itemId];
        return {
          ...s,
          inventory: inv,
          furniture: [
            ...s.furniture,
            { id: `furn_${Date.now()}`, itemId: mode.itemId, gridX: gx, gridY: gy, rotation: mode.rotation },
          ],
        };
      }, true);
      audioManager.play('build');
      showToast(`${ITEM_BY_ID[mode.itemId]?.name ?? 'Furnitur'} berhasil dipasang!`, 'emerald');
      if (qty <= 1) sim.placementMode = null;
      setHudTick((t) => t + 1);
      return;
    }

    if (sim.room !== 'ESTATE') {
      showToast('Masuk ke Wilayahku terlebih dahulu untuk memasang objek ini!', 'crimson');
      return;
    }

    const px = Math.round(sim.playerX);
    const py = Math.round(sim.playerY + 24);
    if (mode.kind === 'ESTATE_ITEM') {
      const qty = cur.inventory[mode.itemId] ?? 0;
      if (qty <= 0) {
        sim.placementMode = null;
        return;
      }
      if (mode.itemId === 'farm_plot_kit') {
        const houseTier = HOUSE_TIERS[Math.min(HOUSE_TIERS.length - 1, cur.houseLevel - 1)];
        if (cur.farmPlots.length >= houseTier.maxPlots) {
          showToast(`Maksimal ${houseTier.maxPlots} petak ladang pada Rumah Lv.${cur.houseLevel}!`, 'crimson');
          return;
        }
        mutateSave((s) => {
          const inv: Record<string, number> = { ...s.inventory, farm_plot_kit: (s.inventory.farm_plot_kit ?? 1) - 1 };
          if (inv.farm_plot_kit <= 0) delete inv.farm_plot_kit;
          return {
            ...s,
            inventory: inv,
            farmPlots: [...s.farmPlots, { id: `plot_${Date.now()}`, x: px, y: py, cropId: null, growthProgress: 0 }],
          };
        }, true);
        audioManager.play('build');
        showToast('Petak ladang berhasil dipasang!', 'emerald');
        if (qty <= 1) sim.placementMode = null;
      } else if (mode.itemId.startsWith('pen_')) {
        const penKindMap: Record<string, PenKind> = {
          pen_chicken: 'CHICKEN',
          pen_sheep: 'SHEEP',
          pen_rabbit: 'RABBIT',
          pen_cow: 'COW',
          pen_pigeon: 'PIGEON',
        };
        const penKind = penKindMap[mode.itemId] ?? 'CHICKEN';
        mutateSave((s) => {
          const inv = { ...s.inventory, [mode.itemId]: (s.inventory[mode.itemId] ?? 1) - 1 };
          if (inv[mode.itemId] <= 0) delete inv[mode.itemId];
          return {
            ...s,
            inventory: inv,
            pasturePens: [...s.pasturePens, { id: `pen_${Date.now()}`, penKind, x: px, y: py }],
          };
        }, true);
        audioManager.play('build');
        showToast(`${ITEM_BY_ID[mode.itemId]?.name ?? 'Kandang'} berhasil dipasang!`, 'emerald');
        if (qty <= 1) sim.placementMode = null;
      }
      setHudTick((t) => t + 1);
      return;
    }

    if (mode.kind === 'STRUCTURE') {
      const def = STRUCTURES.find((d) => d.id === mode.itemId);
      if (!def) return;
      const wood = (cur.inventory.wood_pine ?? 0) + (cur.inventory.wood_oak ?? 0) + (cur.inventory.plank_pine ?? 0) * 2;
      if (
        cur.gold < def.goldCost ||
        wood < def.woodCost ||
        (cur.inventory.stone ?? 0) < def.stoneCost ||
        (cur.inventory.iron_ingot ?? 0) < def.ironCost
      ) {
        showToast('Bahan atau emas tidak mencukupi untuk membangun struktur!', 'crimson');
        return;
      }
      mutateSave((s) => {
        const inv = { ...s.inventory };
        let needWood = def.woodCost;
        for (const wk of ['wood_pine', 'wood_oak']) {
          const take = Math.min(needWood, inv[wk] ?? 0);
          if (take > 0) {
            inv[wk] -= take;
            needWood -= take;
            if (inv[wk] <= 0) delete inv[wk];
          }
        }
        if (needWood > 0 && inv.plank_pine) {
          const takePlank = Math.min(Math.ceil(needWood / 2), inv.plank_pine);
          inv.plank_pine -= takePlank;
          if (inv.plank_pine <= 0) delete inv.plank_pine;
        }
        if (def.stoneCost > 0) {
          inv.stone = Math.max(0, (inv.stone ?? 0) - def.stoneCost);
          if (inv.stone <= 0) delete inv.stone;
        }
        if (def.ironCost > 0) {
          inv.iron_ingot = Math.max(0, (inv.iron_ingot ?? 0) - def.ironCost);
          if (inv.iron_ingot <= 0) delete inv.iron_ingot;
        }
        return {
          ...s,
          gold: s.gold - def.goldCost,
          inventory: inv,
          structures: [...s.structures, { id: `str_${Date.now()}`, type: def.id, x: px, y: py }],
        };
      }, true);
      audioManager.play('build');
      spawnParticles(px, py - 24, '#FFD85A', 16, 120);
      showToast(`${def.name} selesai dibangun! (+${def.powerBonus} Power)`, 'gold');
      sim.placementMode = null;
      setHudTick((t) => t + 1);
    }
  }, [mutateSave, showToast, spawnParticles]);

  // Primary Smart Action Button
  const triggerPrimaryAction = useCallback(() => {
    const sim = simRef.current;
    if (sim.placementMode) {
      confirmPlacement();
      return;
    }
    if (sim.fishing?.active) {
      handleFishingAction();
      return;
    }

    const t = sim.nearbyTarget;
    switch (t.kind) {
      case 'MONSTER':
      case 'RAID_BOSS':
        performCombatAttack('basic');
        return;
      case 'RESOURCE': {
        const list = sim.room === 'MINING_CAVE' ? sim.caveResources : sim.worldResources;
        const node = list.find((n) => n.id === t.id && n.hp > 0);
        if (node) hitResourceNode(node);
        return;
      }
      case 'NPC':
        audioManager.play('ui');
        if (t.id === 'npc_santa') {
          setActivePanel('CHRISTMAS');
        } else if (t.id === 'npc_nara') {
          setActivePanel('ESTATE_SHOP');
        } else if (t.id === 'npc_smith') {
          setActivePanel('KIOSK_WEAPON');
        } else if (t.id === 'npc_merchant') {
          setActivePanel('KIOSK_SEED');
        } else {
          setSelectedNpcId(t.id);
          setActivePanel('SOCIAL');
        }
        return;
      case 'KIOSK':
      case 'WORKSHOP':
        audioManager.play('ui');
        setActivePanel(t.panel);
        return;
      case 'MINE_ENTRANCE':
        enterMiningCave();
        return;
      case 'MINE_EXIT':
        exitToWorld();
        return;
      case 'ESTATE_GATE':
        enterEstate();
        return;
      case 'ESTATE_EXIT':
        exitToWorld();
        return;
      case 'HOUSE_DOOR':
        audioManager.play('ui');
        setActivePanel('HOUSE_ACTION');
        return;
      case 'HOUSE_EXIT':
        exitToEstate();
        return;
      case 'HOUSE_NPC': {
        const pick = LUNA_DIALOGS[Math.floor(Math.random() * LUNA_DIALOGS.length)];
        sim.houseNpc.dialogText = pick.text;
        sim.houseNpc.dialogPortrait = pick.portrait;
        sim.houseNpc.dialogTimer = 5.5;
        audioManager.play('ui');
        setHudTick((x) => x + 1);
        return;
      }
      case 'FARM_PLOT': {
        const cur = saveRef.current;
        const plot = cur.farmPlots.find((p) => p.id === t.plotId);
        if (!plot) return;
        if (t.action === 'PLANT') {
          const seedId = cur.selectedSeedId;
          const crop = CROP_BY_SEED[seedId];
          if (!crop || (cur.inventory[seedId] ?? 0) <= 0) {
            showToast('Benih habis! Beli benih di Kios Benih atau ganti benih.', 'crimson');
            return;
          }
          sim.actionAnim = 'HOE';
          sim.actionTimer = 0.35;
          audioManager.play('harvest');
          mutateSave((s) => {
            const inv = { ...s.inventory, [seedId]: (s.inventory[seedId] ?? 1) - 1 };
            if (inv[seedId] <= 0) delete inv[seedId];
            return {
              ...s,
              inventory: inv,
              farmPlots: s.farmPlots.map((p) =>
                p.id === plot.id
                  ? { ...p, cropId: crop.id, plantedAtMs: Date.now(), watered: false, growthProgress: 0 }
                  : p
              ),
            };
          });
          showToast(`Menanam ${crop.name}! Siram agar tumbuh lebih cepat.`, 'emerald');
        } else if (t.action === 'WATER') {
          sim.actionAnim = 'WATER';
          sim.actionTimer = 0.38;
          audioManager.play('fish_cast');
          spawnParticles(plot.x, plot.y - 12, '#63C5FF', 10, 80);
          mutateSave((s) => ({
            ...s,
            farmPlots: s.farmPlots.map((p) => (p.id === plot.id ? { ...p, watered: true } : p)),
          }));
          addPopup(plot.x, plot.y - 36, 'Disiram! (2x Cepat)', '#63C5FF', false);
        } else if (t.action === 'HARVEST' && plot.cropId) {
          const crop = CROP_BY_ID[plot.cropId];
          if (!crop) return;
          const qty = crop.minYield + Math.floor(Math.random() * (crop.maxYield - crop.minYield + 1));
          sim.actionAnim = 'HOE';
          sim.actionTimer = 0.32;
          audioManager.play('harvest');
          spawnParticles(plot.x, plot.y - 14, crop.accentHex, 12, 100);
          grantXpAndProgress(crop.xpReward, 0, { [crop.harvestId]: qty }, 'harvest', 1, (s) => ({
            totalHarvested: s.totalHarvested + qty,
            farmPlots: s.farmPlots.map((p) =>
              p.id === plot.id ? { ...p, cropId: null, plantedAtMs: undefined, watered: false, growthProgress: 0 } : p
            ),
          }));
          addPopup(plot.x, plot.y - 44, `+${qty} ${crop.name}`, '#A8F5A2', true);
        }
        return;
      }
      case 'ANIMAL': {
        const cur = saveRef.current;
        const animal = cur.livestock.find((a) => a.id === t.animalId);
        if (!animal) return;
        const def = LIVESTOCK_CATALOG[animal.species];
        if (!animal.readyToCollect) {
          showToast(`${animal.name} masih beristirahat sebelum menghasilkan ${ITEM_BY_ID[def.productId]?.name}.`, 'gold');
          return;
        }
        audioManager.play('harvest');
        spawnParticles(animal.x, animal.y - 20, '#FFF0A0', 10, 90);
        grantXpAndProgress(22, 0, { [def.productId]: 1 }, 'harvest', 1, (s) => ({
          livestock: s.livestock.map((a) =>
            a.id === animal.id ? { ...a, readyToCollect: false, lastProducedAtMs: Date.now() } : a
          ),
        }));
        addPopup(animal.x, animal.y - 44, `+1 ${ITEM_BY_ID[def.productId]?.name}`, '#FFD85A', true);
        return;
      }
      case 'WATER_FISH':
        handleFishingAction(t.castX, t.castY);
        return;
      default:
        performCombatAttack('basic');
    }
  }, [
    addPopup,
    confirmPlacement,
    enterEstate,
    enterMiningCave,
    exitToEstate,
    exitToWorld,
    grantXpAndProgress,
    handleFishingAction,
    hitResourceNode,
    mutateSave,
    performCombatAttack,
    showToast,
    spawnParticles,
  ]);

  // Consume food or potion
  const consumeItem = useCallback(
    (itemId: string) => {
      const cur = saveRef.current;
      if ((cur.inventory[itemId] ?? 0) <= 0) {
        showToast(`${ITEM_BY_ID[itemId]?.name ?? itemId} kosong di tas!`, 'crimson');
        return;
      }
      const def = ITEM_BY_ID[itemId];
      if (!def) return;
      const stats = computePlayerStats(cur);
      const buffDef = FOOD_BUFFS[itemId];
      audioManager.play('harvest');
      simRef.current.actionAnim = 'EAT';
      simRef.current.actionTimer = 0.4;
      mutateSave((s) => {
        const inv = { ...s.inventory, [itemId]: (s.inventory[itemId] ?? 1) - 1 };
        if (inv[itemId] <= 0) delete inv[itemId];
        return {
          ...s,
          inventory: inv,
          hp: Math.min(stats.maxHp, s.hp + (def.hpRestore ?? 0)),
          mp: Math.min(stats.maxMp, s.mp + (def.mpRestore ?? 0)),
          energy: Math.min(stats.maxEnergy, s.energy + (def.energyRestore ?? 0)),
          activeBuff: buffDef
            ? {
                label: buffDef.label,
                atkBonus: buffDef.atkBonus,
                defBonus: buffDef.defBonus,
                spdBonus: buffDef.spdBonus,
                expiresAtMs: Date.now() + buffDef.durationSec * 1000,
              }
            : s.activeBuff,
        };
      });
      addPopup(simRef.current.playerX, simRef.current.playerY - 56, `Pakai ${def.name}`, '#7CF29C', false);
    },
    [addPopup, mutateSave, showToast]
  );

  const quickConsumeKind = useCallback(
    (kind: 'food' | 'hp' | 'mp') => {
      const inv = saveRef.current.inventory;
      const order =
        kind === 'hp'
          ? ['health_potion_high', 'health_potion_mid', 'health_potion', 'hero_elixir']
          : kind === 'mp'
          ? ['mana_potion_high', 'mana_potion_mid', 'mana_potion', 'hero_elixir']
          : ['hero_elixir', 'royal_stew', 'grilled_fish', 'carrot_soup', 'cheese', 'bread', 'apple', 'carrot'];
      const found = order.find((id) => (inv[id] ?? 0) > 0);
      if (!found) {
        showToast(
          kind === 'hp' ? 'Tidak ada Ramuan HP di tas!' : kind === 'mp' ? 'Tidak ada Ramuan MP di tas!' : 'Tidak ada makanan di tas!',
          'crimson'
        );
        return;
      }
      consumeItem(found);
    },
    [consumeItem, showToast]
  );

  const cycleSeed = useCallback(() => {
    const cur = saveRef.current;
    const ownedSeeds = Object.keys(cur.inventory).filter((k) => k.startsWith('seed_') && (cur.inventory[k] ?? 0) > 0);
    if (ownedSeeds.length === 0) {
      showToast('Belum punya benih di tas. Beli di Kios Benih!', 'crimson');
      return;
    }
    const idx = ownedSeeds.indexOf(cur.selectedSeedId);
    const nextSeed = ownedSeeds[(idx + 1) % ownedSeeds.length];
    mutateSave((s) => ({ ...s, selectedSeedId: nextSeed }));
    audioManager.play('ui');
    showToast(`Benih dipilih: ${ITEM_BY_ID[nextSeed]?.name ?? nextSeed}`, 'emerald');
  }, [mutateSave, showToast]);

  // Buy / Sell / Craft / Forge / Upgrade / Quest / Raid / Social / Settings Actions
  const buyItem = useCallback(
    (itemId: string, qty = 1, overridePrice?: number) => {
      const def = ITEM_BY_ID[itemId];
      const unitPrice = overridePrice ?? def?.buyPrice ?? 0;
      if (!def || unitPrice <= 0) return;
      const total = unitPrice * qty;
      if (saveRef.current.gold < total) {
        showToast('Emas tidak cukup!', 'crimson');
        return;
      }
      audioManager.play('coin');
      mutateSave((s) => ({
        ...s,
        gold: s.gold - total,
        inventory: { ...s.inventory, [itemId]: (s.inventory[itemId] ?? 0) + qty },
      }), true);
      showToast(`Membeli ${qty}x ${def.name}`, 'emerald');
    },
    [mutateSave, showToast]
  );

  const sellItem = useCallback(
    (itemId: string, qty = 1) => {
      const cur = saveRef.current;
      const owned = cur.inventory[itemId] ?? 0;
      if (owned <= 0) return;
      if (itemId === cur.equippedWeaponId && owned <= 1) {
        showToast('Tidak bisa menjual senjata yang sedang dipakai!', 'crimson');
        return;
      }
      const sellQty = Math.min(owned, qty);
      const def = ITEM_BY_ID[itemId];
      const gain = (def?.sellPrice ?? 5) * sellQty;
      audioManager.play('coin');
      mutateSave((s) => {
        const inv = { ...s.inventory, [itemId]: (s.inventory[itemId] ?? 0) - sellQty };
        if (inv[itemId] <= 0) delete inv[itemId];
        return { ...s, gold: s.gold + gain, inventory: inv };
      }, true);
      showToast(`Terjual ${sellQty}x ${def?.name ?? itemId} (+${gain.toLocaleString('id-ID')}G)`, 'gold');
    },
    [mutateSave, showToast]
  );

  const equipWeapon = useCallback(
    (weaponId: string) => {
      if ((saveRef.current.inventory[weaponId] ?? 0) <= 0) return;
      audioManager.play('ui');
      mutateSave((s) => ({ ...s, equippedWeaponId: weaponId }), true);
      showToast(`Memakai ${ITEM_BY_ID[weaponId]?.name ?? weaponId}`, 'gold');
    },
    [mutateSave, showToast]
  );

  const forgeWeapon = useCallback(
    (weaponId: string) => {
      const recipe = WEAPON_BY_ID[weaponId];
      if (!recipe) return;
      const cur = saveRef.current;
      if (cur.gold < recipe.goldCost) {
        showToast('Emas tidak cukup untuk menempa senjata ini!', 'crimson');
        return;
      }
      for (const [ingId, need] of Object.entries(recipe.ingredients)) {
        if ((cur.inventory[ingId] ?? 0) < need) {
          showToast(`Kurang ${ITEM_BY_ID[ingId]?.name ?? ingId} (${cur.inventory[ingId] ?? 0}/${need})`, 'crimson');
          return;
        }
      }
      audioManager.play('build');
      mutateSave((s) => {
        const inv = { ...s.inventory };
        for (const [ingId, need] of Object.entries(recipe.ingredients)) {
          inv[ingId] = (inv[ingId] ?? 0) - need;
          if (inv[ingId] <= 0) delete inv[ingId];
        }
        inv[weaponId] = (inv[weaponId] ?? 0) + 1;
        return { ...s, gold: s.gold - recipe.goldCost, inventory: inv, equippedWeaponId: weaponId };
      }, true);
      showToast(`Berhasil menempa & memakai ${recipe.name}!`, 'gold');
    },
    [mutateSave, showToast]
  );

  const startCraftJob = useCallback(
    (station: 'cooking' | 'wood' | 'stone', recipeId: string) => {
      const list =
        station === 'cooking' ? COOKING_RECIPES : station === 'wood' ? WOOD_WORKSHOP_RECIPES : STONE_WORKSHOP_RECIPES;
      const rec = list.find((r) => r.id === recipeId);
      if (!rec) return;
      const cur = saveRef.current;
      for (const [ingId, need] of Object.entries(rec.ingredients)) {
        if ((cur.inventory[ingId] ?? 0) < need) {
          showToast(`Kurang ${ITEM_BY_ID[ingId]?.name ?? ingId}!`, 'crimson');
          return;
        }
      }
      const now = Date.now();
      const job: ActiveJob = {
        id: `job_${now}_${Math.random().toString(36).slice(2, 6)}`,
        recipeId: rec.id,
        outputItemId: rec.outputItemId,
        outputQty: rec.outputQty,
        startedAtMs: now,
        finishAtMs: now + rec.durationSeconds * 1000,
        xpReward: rec.xpReward,
      };
      audioManager.play('build');
      mutateSave((s) => {
        const inv = { ...s.inventory };
        for (const [ingId, need] of Object.entries(rec.ingredients)) {
          inv[ingId] = (inv[ingId] ?? 0) - need;
          if (inv[ingId] <= 0) delete inv[ingId];
        }
        return {
          ...s,
          inventory: inv,
          cookingJobs: station === 'cooking' ? [...s.cookingJobs, job] : s.cookingJobs,
          woodWorkshopJobs: station === 'wood' ? [...s.woodWorkshopJobs, job] : s.woodWorkshopJobs,
          stoneWorkshopJobs: station === 'stone' ? [...s.stoneWorkshopJobs, job] : s.stoneWorkshopJobs,
        };
      }, true);
      showToast(`Memproses ${rec.name} (${rec.durationSeconds} dtk)`, 'emerald');
    },
    [mutateSave, showToast]
  );

  const collectCraftJob = useCallback(
    (station: 'cooking' | 'wood' | 'stone', jobId: string) => {
      const cur = saveRef.current;
      const list =
        station === 'cooking' ? cur.cookingJobs : station === 'wood' ? cur.woodWorkshopJobs : cur.stoneWorkshopJobs;
      const job = list.find((j) => j.id === jobId);
      if (!job || Date.now() < job.finishAtMs) return;
      audioManager.play('harvest');
      grantXpAndProgress(
        job.xpReward,
        0,
        { [job.outputItemId]: job.outputQty },
        station === 'cooking' ? 'cook' : 'workshop',
        1,
        (s) => ({
          cookingJobs: station === 'cooking' ? s.cookingJobs.filter((j) => j.id !== jobId) : s.cookingJobs,
          woodWorkshopJobs: station === 'wood' ? s.woodWorkshopJobs.filter((j) => j.id !== jobId) : s.woodWorkshopJobs,
          stoneWorkshopJobs: station === 'stone' ? s.stoneWorkshopJobs.filter((j) => j.id !== jobId) : s.stoneWorkshopJobs,
        })
      );
      showToast(`Mengambil ${job.outputQty}x ${ITEM_BY_ID[job.outputItemId]?.name ?? job.outputItemId}!`, 'emerald');
    },
    [grantXpAndProgress, showToast]
  );

  const upgradeHouse = useCallback(() => {
    const cur = saveRef.current;
    if (cur.houseLevel >= HOUSE_TIERS.length) return;
    const nextTier = HOUSE_TIERS[cur.houseLevel];
    const wood = (cur.inventory.wood_pine ?? 0) + (cur.inventory.wood_oak ?? 0) + (cur.inventory.plank_pine ?? 0) * 2;
    if (
      cur.gold < nextTier.goldCost ||
      wood < nextTier.woodCost ||
      (cur.inventory.stone ?? 0) < nextTier.stoneCost ||
      (cur.inventory.iron_ingot ?? 0) < nextTier.ironCost
    ) {
      showToast('Bahan atau emas belum cukup untuk upgrade rumah!', 'crimson');
      return;
    }
    audioManager.play('levelup');
    mutateSave((s) => {
      const inv = { ...s.inventory };
      let needW = nextTier.woodCost;
      for (const wk of ['wood_pine', 'wood_oak']) {
        const take = Math.min(needW, inv[wk] ?? 0);
        if (take > 0) {
          inv[wk] -= take;
          needW -= take;
          if (inv[wk] <= 0) delete inv[wk];
        }
      }
      if (needW > 0 && inv.plank_pine) {
        inv.plank_pine = Math.max(0, inv.plank_pine - Math.ceil(needW / 2));
        if (inv.plank_pine <= 0) delete inv.plank_pine;
      }
      if (nextTier.stoneCost > 0) {
        inv.stone = Math.max(0, (inv.stone ?? 0) - nextTier.stoneCost);
        if (inv.stone <= 0) delete inv.stone;
      }
      if (nextTier.ironCost > 0) {
        inv.iron_ingot = Math.max(0, (inv.iron_ingot ?? 0) - nextTier.ironCost);
        if (inv.iron_ingot <= 0) delete inv.iron_ingot;
      }
      return { ...s, gold: s.gold - nextTier.goldCost, houseLevel: s.houseLevel + 1, inventory: inv };
    }, true);
    showToast(`Rumah ditingkatkan menjadi ${nextTier.name} (Lv.${nextTier.level})!`, 'gold');
  }, [mutateSave, showToast]);

  const upgradeTool = useCallback(
    (tool: 'axeLevel' | 'pickaxeLevel' | 'rodLevel' | 'swordLevel') => {
      const cur = saveRef.current;
      const lvl = cur[tool];
      if (lvl >= 10) return;
      const cost = getToolUpgradeCost(lvl);
      const wood = (cur.inventory.wood_pine ?? 0) + (cur.inventory.wood_oak ?? 0);
      if (
        cur.gold < cost.gold ||
        wood < cost.wood ||
        (cur.inventory.stone ?? 0) < cost.stone ||
        (cur.inventory.iron_ingot ?? 0) < cost.iron
      ) {
        showToast('Bahan atau emas belum cukup untuk upgrade alat!', 'crimson');
        return;
      }
      audioManager.play('build');
      mutateSave((s) => {
        const inv = { ...s.inventory };
        let needW = cost.wood;
        for (const wk of ['wood_pine', 'wood_oak']) {
          const take = Math.min(needW, inv[wk] ?? 0);
          if (take > 0) {
            inv[wk] -= take;
            needW -= take;
            if (inv[wk] <= 0) delete inv[wk];
          }
        }
        if (cost.stone > 0) {
          inv.stone = Math.max(0, (inv.stone ?? 0) - cost.stone);
          if (inv.stone <= 0) delete inv.stone;
        }
        if (cost.iron > 0) {
          inv.iron_ingot = Math.max(0, (inv.iron_ingot ?? 0) - cost.iron);
          if (inv.iron_ingot <= 0) delete inv.iron_ingot;
        }
        return { ...s, gold: s.gold - cost.gold, [tool]: lvl + 1, inventory: inv };
      }, true);
      showToast(`Alat berhasil ditingkatkan ke Lv.${lvl + 1}!`, 'gold');
    },
    [mutateSave, showToast]
  );

  const buyLivestock = useCallback(
    (species: AnimalSpecies) => {
      const def = LIVESTOCK_CATALOG[species];
      const cur = saveRef.current;
      const houseTier = HOUSE_TIERS[Math.min(HOUSE_TIERS.length - 1, cur.houseLevel - 1)];
      if (cur.livestock.length >= houseTier.maxAnimals) {
        showToast(`Maksimal ${houseTier.maxAnimals} ternak di Rumah Lv.${cur.houseLevel}!`, 'crimson');
        return;
      }
      const pen = cur.pasturePens.find((p) => p.penKind === def.penKind);
      if (!pen) {
        showToast(`Pasang Kandang ${def.penKind} terlebih dahulu di Wilayahku!`, 'crimson');
        return;
      }
      if (cur.gold < def.cost) {
        showToast('Emas tidak cukup!', 'crimson');
        return;
      }
      audioManager.play('coin');
      mutateSave((s) => ({
        ...s,
        gold: s.gold - def.cost,
        livestock: [
          ...s.livestock,
          {
            id: `ani_${Date.now()}`,
            species,
            penId: pen.id,
            name: `${def.name} #${s.livestock.length + 1}`,
            x: pen.x + (Math.random() - 0.5) * 60,
            y: pen.y + (Math.random() - 0.5) * 40,
            facing: 'DOWN',
            lastProducedAtMs: Date.now(),
            readyToCollect: false,
          },
        ],
      }), true);
      showToast(`${def.name} bergabung di Wilayahku!`, 'emerald');
    },
    [mutateSave, showToast]
  );

  const startPlacementMode = useCallback(
    (kind: 'ESTATE_ITEM' | 'STRUCTURE' | 'FURNITURE', itemId: string) => {
      simRef.current.placementMode = { kind, itemId, rotation: 0 };
      setActivePanel('NONE');
      audioManager.play('ui');
      showToast('Arahkan posisi lalu tekan tombol Pasang (Space / E)!', 'gold');
      setHudTick((t) => t + 1);
    },
    [showToast]
  );

  const rotatePlacement = useCallback(() => {
    if (!simRef.current.placementMode) return;
    simRef.current.placementMode.rotation = (simRef.current.placementMode.rotation + 1) & 3;
    audioManager.play('ui');
    setHudTick((t) => t + 1);
  }, []);

  const cancelPlacement = useCallback(() => {
    simRef.current.placementMode = null;
    setHudTick((t) => t + 1);
  }, []);

  const removeNearestFurniture = useCallback(() => {
    const sim = simRef.current;
    if (sim.room !== 'HOUSE_INTERIOR') return;
    const cur = saveRef.current;
    let bestId: string | null = null;
    let bestDist = 110;
    for (const f of cur.furniture) {
      const fx = HOUSE_INTERIOR_BOUNDS.OFFSET_X + (f.gridX + 0.5) * HOUSE_INTERIOR_BOUNDS.CELL_W;
      const fy = HOUSE_INTERIOR_BOUNDS.OFFSET_Y + (f.gridY + 0.5) * HOUSE_INTERIOR_BOUNDS.CELL_H;
      const d = Math.hypot(fx - sim.playerX, fy - sim.playerY);
      if (d < bestDist) {
        bestDist = d;
        bestId = f.id;
      }
    }
    if (!bestId) {
      showToast('Dekati furnitur yang ingin disimpan kembali ke tas.', 'gold');
      return;
    }
    const target = cur.furniture.find((f) => f.id === bestId);
    if (!target) return;
    audioManager.play('ui');
    mutateSave((s) => ({
      ...s,
      furniture: s.furniture.filter((f) => f.id !== bestId),
      inventory: { ...s.inventory, [target.itemId]: (s.inventory[target.itemId] ?? 0) + 1 },
    }), true);
    showToast(`${ITEM_BY_ID[target.itemId]?.name ?? 'Furnitur'} dikembalikan ke tas.`, 'emerald');
  }, [mutateSave, showToast]);

  // Cosmetics & Character Tier
  const buyOrEquipCosmetic = useCallback(
    (cosmeticId: string) => {
      const item = COSMETIC_CATALOG.find((c) => c.id === cosmeticId);
      if (!item) return;
      const cur = saveRef.current;
      const owned = cur.ownedCosmetics.includes(cosmeticId);
      if (!owned) {
        if (cur.gold < item.cost) {
          showToast('Emas tidak cukup untuk membeli kostum ini!', 'crimson');
          return;
        }
        audioManager.play('coin');
      } else {
        audioManager.play('ui');
      }
      const fieldMap = {
        outfit: 'outfitId',
        hat: 'hatId',
        cape: 'capeId',
        aura: 'auraId',
      } as const;
      mutateSave((s) => ({
        ...s,
        gold: owned ? s.gold : s.gold - item.cost,
        ownedCosmetics: owned ? s.ownedCosmetics : [...s.ownedCosmetics, cosmeticId],
        appearance: { ...s.appearance, [fieldMap[item.slot]]: cosmeticId },
      }), true);
      showToast(`${owned ? 'Memakai' : 'Membeli & memakai'} ${item.name}!`, 'gold');
    },
    [mutateSave, showToast]
  );

  const selectCharacterTier = useCallback(
    (tier: number) => {
      const def = CHARACTER_TIERS.find((t) => t.tier === tier);
      if (!def) return;
      const cur = saveRef.current;
      if (cur.level < def.unlockLevel) {
        showToast(`Butuh Level ${def.unlockLevel} untuk membuka ${def.name}!`, 'crimson');
        return;
      }
      if (cur.appearance.characterTier >= tier) {
        mutateSave((s) => ({ ...s, appearance: { ...s.appearance, characterTier: tier } }), true);
        audioManager.play('ui');
        return;
      }
      if (cur.gold < def.goldCost) {
        showToast(`Butuh ${def.goldCost.toLocaleString('id-ID')}G untuk evolusi kostum Tier ${tier}!`, 'crimson');
        return;
      }
      audioManager.play('levelup');
      mutateSave((s) => ({
        ...s,
        gold: s.gold - def.goldCost,
        appearance: { ...s.appearance, characterTier: tier },
      }), true);
      showToast(`Evolusi berhasil ke ${def.name}!`, 'gold');
    },
    [mutateSave, showToast]
  );

  const buyOrSelectTeleportFx = useCallback(
    (tier: number) => {
      const def = TELEPORT_FX_TIERS.find((t) => t.tier === tier);
      if (!def) return;
      const cur = saveRef.current;
      const owned = cur.ownedTeleportFxTiers.includes(tier);
      if (!owned && cur.gold < def.cost) {
        showToast('Emas tidak cukup!', 'crimson');
        return;
      }
      audioManager.play(owned ? 'ui' : 'coin');
      mutateSave((s) => ({
        ...s,
        gold: owned ? s.gold : s.gold - def.cost,
        ownedTeleportFxTiers: owned ? s.ownedTeleportFxTiers : [...s.ownedTeleportFxTiers, tier],
        appearance: { ...s.appearance, teleportFxTier: tier },
      }), true);
      showToast(`${def.name} aktif!`, 'emerald');
    },
    [mutateSave, showToast]
  );

  // Quests & Daily Login
  const claimQuest = useCallback(
    (questId: string) => {
      const q = QUESTS.find((item) => item.id === questId);
      const cur = saveRef.current;
      if (!q || cur.claimedQuests.includes(questId)) return;
      if ((cur.questProgress[q.targetKey] ?? 0) < q.targetCount) return;
      audioManager.play('levelup');
      const items = q.rewardItemId ? { [q.rewardItemId]: q.rewardItemQty ?? 1 } : undefined;
      grantXpAndProgress(q.xpReward, q.goldReward, items, undefined, 0, (s) => ({
        claimedQuests: [...s.claimedQuests, questId],
      }));
      showToast(`Hadiah misi "${q.title}" diklaim!`, 'gold');
    },
    [grantXpAndProgress, showToast]
  );

  const claimDailyLogin = useCallback(
    (day: number) => {
      const cur = saveRef.current;
      if (day > cur.loginStreak || cur.claimedLoginDays.includes(day)) return;
      const rew = DAILY_LOGIN_REWARDS.find((r) => r.day === day);
      if (!rew) return;
      audioManager.play('levelup');
      grantXpAndProgress(50 * day, rew.gold, { [rew.itemId]: rew.qty }, undefined, 0, (s) => ({
        claimedLoginDays: [...s.claimedLoginDays, day],
      }));
      showToast(`Bonus Login Hari ${day} diklaim!`, 'gold');
    },
    [grantXpAndProgress, showToast]
  );

  // Christmas Exchange
  const exchangeChristmasWeapon = useCallback(
    (weaponId: 'sword_christmas' | 'staff_christmas') => {
      const cur = saveRef.current;
      const gifts = cur.inventory.christmas_gift ?? 0;
      if (gifts < CHRISTMAS_EVENT.exchangeCost) {
        showToast(`Butuh ${CHRISTMAS_EVENT.exchangeCost} Kado Natal (kamu punya ${gifts}).`, 'crimson');
        return;
      }
      audioManager.play('levelup');
      mutateSave((s) => {
        const inv: Record<string, number> = { ...s.inventory, christmas_gift: (s.inventory.christmas_gift ?? 0) - CHRISTMAS_EVENT.exchangeCost };
        if (inv.christmas_gift <= 0) delete inv.christmas_gift;
        inv[weaponId] = (inv[weaponId] ?? 0) + 1;
        return { ...s, inventory: inv, equippedWeaponId: weaponId };
      }, true);
      showToast(`Selamat! Mendapatkan ${ITEM_BY_ID[weaponId]?.name}!`, 'gold');
    },
    [mutateSave, showToast]
  );

  // Raid Boss
  const summonRaidBoss = useCallback(
    (bossId: RaidBossDef['id']) => {
      const def = RAID_BOSSES.find((b) => b.id === bossId);
      if (!def) return;
      simRef.current.activeBoss = {
        defId: def.id,
        x: def.arenaX,
        y: def.arenaY,
        hp: def.maxHp,
        maxHp: def.maxHp,
        facing: 'DOWN',
        isAttacking: false,
        attackCooldown: 1.8,
        aoeWindupTimer: 0,
        aoeTargetX: def.arenaX,
        aoeTargetY: def.arenaY + 80,
        hitFlashTimer: 0,
        animTime: 0,
        defeated: false,
        rewardClaimed: false,
        damageDealtByPlayer: 0,
        allies: [
          { name: 'Ksatria Arya', damage: 0, classLabel: 'Pedang' },
          { name: 'Penyihir Selene', damage: 0, classLabel: 'Mage' },
        ],
      };
      setActivePanel('NONE');
      teleportTo(def.arenaX, def.arenaY + 220, 'WORLD', `Arena ${def.name}`);
    },
    [teleportTo]
  );

  const claimBossReward = useCallback(() => {
    const boss = simRef.current.activeBoss;
    if (!boss || !boss.defeated || boss.rewardClaimed) return;
    const def = RAID_BOSSES.find((b) => b.id === boss.defId);
    if (!def) return;
    boss.rewardClaimed = true;
    audioManager.play('levelup');
    grantXpAndProgress(
      def.xpReward,
      def.goldReward,
      { [def.relicDropId]: 2, crystal_shard: 4 },
      'boss',
      1,
      (s) => ({ bossesDefeated: s.bossesDefeated + 1 })
    );
    showToast(`Hadiah Raid ${def.name}: +${def.goldReward.toLocaleString('id-ID')}G & Relik!`, 'gold');
    setHudTick((t) => t + 1);
  }, [grantXpAndProgress, showToast]);

  // Stats allocation, Rename, Settings, Social, Trade
  const allocateStat = useCallback(
    (stat: 'strStat' | 'intStat' | 'vitStat' | 'agiStat' | 'lukStat' | 'staStat') => {
      if (saveRef.current.statPoints <= 0) return;
      audioManager.play('ui');
      mutateSave((s) => {
        const next: PlayerSave = { ...s, statPoints: s.statPoints - 1, [stat]: s[stat] + 1 };
        const st = computePlayerStats(next);
        next.maxHp = st.maxHp;
        next.maxMp = st.maxMp;
        next.maxEnergy = st.maxEnergy;
        return next;
      }, true);
    },
    [mutateSave]
  );

  const renameCharacter = useCallback(
    (newName: string) => {
      const trimmed = newName.trim().slice(0, 20);
      if (!trimmed) return;
      mutateSave((s) => ({ ...s, displayName: trimmed }), true);
      showToast(`Nama diubah menjadi ${trimmed}`, 'emerald');
    },
    [mutateSave, showToast]
  );

  const updateSettings = useCallback((patch: Partial<GameSettings>) => {
    setSettingsState((prev) => {
      const next = { ...prev, ...patch };
      audioManager.enabled = next.sfxEnabled;
      audioManager.volume = next.sfxVolume;
      saveSettings(next);
      return next;
    });
  }, []);

  const giftNpc = useCallback(
    (npcId: string, itemId: string) => {
      const cur = saveRef.current;
      if ((cur.inventory[itemId] ?? 0) <= 0) {
        showToast('Item hadiah tidak ada di tas!', 'crimson');
        return;
      }
      const npc = VILLAGE_NPCS.find((n) => n.id === npcId);
      const isFav = npc?.favoriteGiftId === itemId;
      const gain = isFav ? 25 : 10;
      audioManager.play('harvest');
      grantXpAndProgress(isFav ? 40 : 18, 0, undefined, 'gift', 1, (s) => {
        const inv = { ...s.inventory, [itemId]: (s.inventory[itemId] ?? 1) - 1 };
        if (inv[itemId] <= 0) delete inv[itemId];
        return {
          inventory: inv,
          npcAffinity: { ...s.npcAffinity, [npcId]: (s.npcAffinity[npcId] ?? 0) + gain },
        };
      });
      showToast(`${npc?.name ?? 'Warga'} menyukai hadiahmu! (+${gain} Keakraban)`, 'emerald');
    },
    [grantXpAndProgress, showToast]
  );

  const sendVillageMessage = useCallback(
    (text: string) => {
      const trimmed = text.trim();
      if (!trimmed) return;
      const msg: VillageMessage = {
        id: `msg_${Date.now()}`,
        sender: saveRef.current.displayName,
        text: trimmed.slice(0, 140),
        timestampMs: Date.now(),
        badge: `Lv.${saveRef.current.level}`,
      };
      setMessages((prev) => {
        const next = [...prev, msg];
        saveVillageMessages(next);
        return next;
      });
      audioManager.play('ui');
    },
    []
  );

  const buyTradeListing = useCallback(
    (listingId: string) => {
      const listing = trades.find((t) => t.id === listingId);
      if (!listing) return;
      if (saveRef.current.gold < listing.totalPrice) {
        showToast('Emas tidak cukup!', 'crimson');
        return;
      }
      audioManager.play('coin');
      mutateSave((s) => ({
        ...s,
        gold: s.gold - listing.totalPrice,
        inventory: { ...s.inventory, [listing.itemId]: (s.inventory[listing.itemId] ?? 0) + listing.qty },
      }), true);
      setTrades((prev) => {
        const next = prev.filter((t) => t.id !== listingId);
        saveTradeListings(next);
        return next;
      });
      showToast(`Membeli ${listing.qty}x ${ITEM_BY_ID[listing.itemId]?.name} dari ${listing.sellerName}!`, 'emerald');
    },
    [mutateSave, showToast, trades]
  );

  const postTradeListing = useCallback(
    (itemId: string, qty: number, price: number) => {
      const cur = saveRef.current;
      if ((cur.inventory[itemId] ?? 0) < qty || qty <= 0 || price <= 0) {
        showToast('Jumlah item atau harga tidak valid!', 'crimson');
        return;
      }
      audioManager.play('coin');
      mutateSave((s) => {
        const inv = { ...s.inventory, [itemId]: (s.inventory[itemId] ?? 0) - qty };
        if (inv[itemId] <= 0) delete inv[itemId];
        return { ...s, inventory: inv };
      }, true);
      const listing: TradeListing = {
        id: `tr_${Date.now()}`,
        sellerName: cur.displayName,
        itemId,
        qty,
        totalPrice: price,
        isPlayerOwned: true,
        createdAtMs: Date.now(),
      };
      setTrades((prev) => {
        const next = [listing, ...prev];
        saveTradeListings(next);
        return next;
      });
      showToast('Barang berhasil dipasang di Pasar Dagang!', 'gold');
    },
    [mutateSave, showToast]
  );

  const setWaypoint = useCallback((x: number, y: number, label: string) => {
    simRef.current.waypoint = { x, y, label };
    showToast(`Penanda arah dipasang ke ${label}`, 'emerald');
    setHudTick((t) => t + 1);
  }, [showToast]);

  // Keyboard bindings
  useEffect(() => {
    const onKeyDown = (e: KeyboardEvent) => {
      if (e.target instanceof HTMLInputElement || e.target instanceof HTMLTextAreaElement) return;
      const key = e.key.toLowerCase();
      simRef.current.keysHeld.add(key);

      if (key === 'escape') {
        if (simRef.current.placementMode) {
          simRef.current.placementMode = null;
          setHudTick((t) => t + 1);
        } else if (simRef.current.fishing?.active) {
          simRef.current.fishing = null;
          setHudTick((t) => t + 1);
        } else {
          setActivePanel('NONE');
        }
        return;
      }
      if (activePanel !== 'NONE') return;

      if (key === ' ' || key === 'e') {
        e.preventDefault();
        triggerPrimaryAction();
      } else if (key === 'q' || key === '1') {
        performCombatAttack('skill1');
      } else if (key === 'r' || key === '2') {
        performCombatAttack('skill2');
      } else if (key === 'f') {
        quickConsumeKind('food');
      } else if (key === 'h') {
        quickConsumeKind('hp');
      } else if (key === 'm') {
        quickConsumeKind('mp');
      } else if (key === 'b' || key === 'i') {
        setActivePanel('INVENTORY');
      } else if (key === 'p') {
        setActivePanel('MAP');
      }
    };
    const onKeyUp = (e: KeyboardEvent) => {
      simRef.current.keysHeld.delete(e.key.toLowerCase());
    };
    window.addEventListener('keydown', onKeyDown);
    window.addEventListener('keyup', onKeyUp);
    return () => {
      window.removeEventListener('keydown', onKeyDown);
      window.removeEventListener('keyup', onKeyUp);
    };
  }, [activePanel, performCombatAttack, quickConsumeKind, triggerPrimaryAction]);

  // Main 60fps simulation loop + periodic persistence & crop/animal growth
  useEffect(() => {
    let rafId = 0;
    let lastTime = performance.now();
    let hudSyncAccum = 0;
    let regenAccum = 0;
    let autosaveAccum = 0;

    const TARGET_STEP_MS = 1000 / 30;
    const step = (now: number) => {
      if (now - lastTime < TARGET_STEP_MS - 1) {
        rafId = requestAnimationFrame(step);
        return;
      }
      const dt = Math.min(0.06, (now - lastTime) / 1000);
      lastTime = now;
      const sim = simRef.current;
      const cur = saveRef.current;
      const stats = computePlayerStats(cur);
      const nowMs = Date.now();

      // Day/night cycle & weather
      sim.dayTimeSec = (sim.dayTimeSec + dt) % 660;
      sim.weatherTimer -= dt;
      if (sim.weatherTimer <= 0) {
        sim.weatherTimer = 95 + Math.random() * 85;
        if (CHRISTMAS_EVENT.isActive()) {
          sim.weather = Math.random() < 0.65 ? 'SNOW' : 'CLEAR';
        } else {
          sim.weather = Math.random() < 0.28 ? 'RAIN' : 'CLEAR';
        }
      }

      // Cooldowns & timers
      sim.attackCooldown = Math.max(0, sim.attackCooldown - dt);
      sim.skill1Cooldown = Math.max(0, sim.skill1Cooldown - dt);
      sim.skill2Cooldown = Math.max(0, sim.skill2Cooldown - dt);
      sim.hurtFlashTimer = Math.max(0, sim.hurtFlashTimer - dt);
      if (sim.actionTimer > 0) {
        sim.actionTimer = Math.max(0, sim.actionTimer - dt);
        if (sim.actionTimer <= 0) sim.actionAnim = 'NONE';
      }
      if (sim.shakeTimer > 0) sim.shakeTimer = Math.max(0, sim.shakeTimer - dt);
      if (sim.teleportFx) {
        sim.teleportFx.elapsed += dt;
        if (sim.teleportFx.elapsed >= sim.teleportFx.duration) sim.teleportFx = null;
      }
      if (sim.skill2Vfx) {
        sim.skill2Vfx.elapsed += dt;
        if (sim.skill2Vfx.elapsed >= sim.skill2Vfx.duration) sim.skill2Vfx = null;
      }

      // Movement vector from keyboard + virtual joystick
      let mx = sim.joystickVec.x;
      let my = sim.joystickVec.y;
      if (sim.keysHeld.has('w') || sim.keysHeld.has('arrowup')) my -= 1;
      if (sim.keysHeld.has('s') || sim.keysHeld.has('arrowdown')) my += 1;
      if (sim.keysHeld.has('a') || sim.keysHeld.has('arrowleft')) mx -= 1;
      if (sim.keysHeld.has('d') || sim.keysHeld.has('arrowright')) mx += 1;
      const mlen = Math.hypot(mx, my);
      const wantSprint = (sim.keysHeld.has('shift') || sim.isSprinting) && cur.energy > 2;

      if (mlen > 0.08 && !sim.fishing?.active) {
        const nx = mx / Math.max(1, mlen);
        const ny = my / Math.max(1, mlen);
        const spd = stats.moveSpeed * (wantSprint ? 1.48 : 1.0);
        const candX = sim.playerX + nx * spd * dt;
        const candY = sim.playerY + ny * spd * dt;

        if (sim.room === 'WORLD') {
          const clampedX = Math.max(120, Math.min(WORLD_BOUNDS.WIDTH - 120, candX));
          const clampedY = Math.max(120, Math.min(WORLD_BOUNDS.HEIGHT - 120, candY));
          if (!isPointInWater(clampedX, sim.playerY)) sim.playerX = clampedX;
          if (!isPointInWater(sim.playerX, clampedY)) sim.playerY = clampedY;
        } else if (sim.room === 'ESTATE') {
          const b = getEstateBounds(cur.houseLevel);
          sim.playerX = Math.max(90, Math.min(b.width - 90, candX));
          sim.playerY = Math.max(240, Math.min(b.height - 60, candY));
        } else if (sim.room === 'HOUSE_INTERIOR') {
          sim.playerX = Math.max(115, Math.min(HOUSE_INTERIOR_BOUNDS.WIDTH - 115, candX));
          sim.playerY = Math.max(175, Math.min(HOUSE_INTERIOR_BOUNDS.HEIGHT - 65, candY));
        } else if (sim.room === 'MINING_CAVE') {
          sim.playerX = Math.max(140, Math.min(MINING_CAVE_BOUNDS.WIDTH - 140, candX));
          sim.playerY = Math.max(180, Math.min(MINING_CAVE_BOUNDS.HEIGHT - 95, candY));
        }

        if (Math.abs(nx) > Math.abs(ny)) {
          sim.facing = nx > 0 ? 'RIGHT' : 'LEFT';
        } else {
          sim.facing = ny > 0 ? 'DOWN' : 'UP';
        }
        sim.isMoving = true;
        sim.walkTime += dt * (wantSprint ? 1.45 : 1.0);
      } else {
        sim.isMoving = false;
      }

      // Smooth camera follow
      const lerp = 1 - Math.exp(-8.5 * dt);
      sim.camX += (sim.playerX - sim.camX) * lerp;
      sim.camY += (sim.playerY - sim.camY) * lerp;

      // Fishing minigame tick
      if (sim.fishing?.active) {
        const f = sim.fishing;
        f.cursor += f.cursorDir * dt * 1.15;
        if (f.cursor >= 1) {
          f.cursor = 1;
          f.cursorDir = -1;
        } else if (f.cursor <= 0) {
          f.cursor = 0;
          f.cursorDir = 1;
        }
        f.timeLeft -= dt;
        if (f.timeLeft <= 0) {
          sim.fishing = null;
          showToast('Ikan lepas! Coba pancing lagi.', 'crimson');
        }
      }

      // Respawn resources
      const activeNodes = sim.room === 'MINING_CAVE' ? sim.caveResources : sim.worldResources;
      for (const n of activeNodes) {
        if (n.hitFlashTimer > 0) n.hitFlashTimer = Math.max(0, n.hitFlashTimer - dt);
        if (n.hp <= 0 && n.respawnAtMs > 0 && nowMs >= n.respawnAtMs) {
          n.hp = n.maxHp;
          n.respawnAtMs = 0;
        }
      }

      // Projectiles update
      for (let i = sim.projectiles.length - 1; i >= 0; i--) {
        const p = sim.projectiles[i];
        p.x += p.vx * dt;
        p.y += p.vy * dt;
        p.life -= dt;
        let hit = false;
        if (sim.room === 'WORLD') {
          for (const m of sim.monsters) {
            if (m.hp <= 0 || p.hitIds.includes(m.id)) continue;
            if (Math.hypot(m.x - p.x, m.y - 16 - p.y) <= p.radius + 26) {
              p.hitIds.push(m.id);
              applyDamageToMonster(m, p.damage, Math.random() < stats.critChance);
              if (p.kind === 'mage_basic') {
                hit = true;
                break;
              }
            }
          }
          if (!hit && sim.activeBoss && !sim.activeBoss.defeated && !p.hitIds.includes('boss')) {
            if (Math.hypot(sim.activeBoss.x - p.x, sim.activeBoss.y - 30 - p.y) <= p.radius + 54) {
              p.hitIds.push('boss');
              applyDamageToBoss(p.damage, Math.random() < stats.critChance);
              if (p.kind === 'mage_basic') hit = true;
            }
          }
        }
        if (hit || p.life <= 0) {
          sim.projectiles.splice(i, 1);
        }
      }

      // Monsters AI (only simulate within 1300px of player for silky 60fps)
      if (sim.room === 'WORLD') {
        for (const m of sim.monsters) {
          if (m.hitFlashTimer > 0) m.hitFlashTimer = Math.max(0, m.hitFlashTimer - dt);
          if (m.hp <= 0) {
            if (m.respawnAtMs > 0 && nowMs >= m.respawnAtMs) {
              m.hp = m.maxHp;
              m.x = m.homeX;
              m.y = m.homeY;
              m.isAggro = false;
              m.respawnAtMs = 0;
            }
            continue;
          }
          const distPlayer = Math.hypot(sim.playerX - m.x, sim.playerY - m.y);
          if (distPlayer > 1250) continue;

          const spec = MONSTER_SPECIES[m.speciesId];
          m.animTime += dt;
          m.attackCooldown = Math.max(0, m.attackCooldown - dt);

          const distHome = Math.hypot(m.x - m.homeX, m.y - m.homeY);
          if (distPlayer < spec.aggroRadius && distHome < 540) {
            m.isAggro = true;
          } else if (distHome > 620 || distPlayer > spec.aggroRadius * 1.9) {
            m.isAggro = false;
          }

          if (m.isAggro) {
            if (spec.isFleeing) {
              // Gift Goblin runs away!
              const awayX = m.x - sim.playerX;
              const awayY = m.y - sim.playerY;
              const len = Math.max(1, Math.hypot(awayX, awayY));
              const nx = m.x + (awayX / len) * spec.moveSpeed * dt;
              const ny = m.y + (awayY / len) * spec.moveSpeed * dt;
              if (!isPointInWater(nx, ny) && Math.hypot(nx - m.homeX, ny - m.homeY) < 480) {
                m.x = nx;
                m.y = ny;
                m.isMoving = true;
                m.facing = Math.abs(awayX) > Math.abs(awayY) ? (awayX > 0 ? 'RIGHT' : 'LEFT') : (awayY > 0 ? 'DOWN' : 'UP');
              }
            } else if (distPlayer > spec.attackRange) {
              const dx = (sim.playerX - m.x) / Math.max(1, distPlayer);
              const dy = (sim.playerY - m.y) / Math.max(1, distPlayer);
              const nx = m.x + dx * spec.moveSpeed * dt;
              const ny = m.y + dy * spec.moveSpeed * dt;
              if (!isPointInWater(nx, ny)) {
                m.x = nx;
                m.y = ny;
              }
              m.isMoving = true;
              m.facing = Math.abs(dx) > Math.abs(dy) ? (dx > 0 ? 'RIGHT' : 'LEFT') : (dy > 0 ? 'DOWN' : 'UP');
            } else {
              m.isMoving = false;
              if (m.attackCooldown <= 0) {
                m.attackCooldown = 1.55;
                const dmg = Math.max(2, spec.attack - Math.floor(stats.defense * 0.45));
                sim.hurtFlashTimer = 0.22;
                sim.shakeTimer = 0.14;
                sim.shakeMag = 4;
                audioManager.play('hurt');
                addPopup(sim.playerX, sim.playerY - 48, `-${dmg}`, '#FF6B6B', false);
                mutateSave((s) => {
                  const nextHp = s.hp - dmg;
                  if (nextHp <= 0) {
                    // Respawn safely at Alun-Alun Desa
                    sim.playerX = WORLD_BOUNDS.SPAWN_X;
                    sim.playerY = WORLD_BOUNDS.SPAWN_Y;
                    showToast('Pingsan! Kamu diselamatkan kembali ke Alun-Alun Desa.', 'crimson');
                    return { ...s, hp: Math.round(stats.maxHp * 0.7), mp: Math.round(stats.maxMp * 0.7) };
                  }
                  return { ...s, hp: nextHp };
                });
              }
            }
          } else {
            // Gentle patrol near home
            const dp = Math.hypot(m.patrolTargetX - m.x, m.patrolTargetY - m.y);
            if (dp < 12) {
              if (Math.random() < dt * 0.45) {
                m.patrolTargetX = m.homeX + (Math.random() - 0.5) * 180;
                m.patrolTargetY = m.homeY + (Math.random() - 0.5) * 180;
              }
              m.isMoving = false;
            } else {
              const dx = (m.patrolTargetX - m.x) / dp;
              const dy = (m.patrolTargetY - m.y) / dp;
              m.x += dx * spec.moveSpeed * 0.42 * dt;
              m.y += dy * spec.moveSpeed * 0.42 * dt;
              m.isMoving = true;
              m.facing = Math.abs(dx) > Math.abs(dy) ? (dx > 0 ? 'RIGHT' : 'LEFT') : (dy > 0 ? 'DOWN' : 'UP');
            }
          }
        }

        // Active Raid Boss AI
        const boss = sim.activeBoss;
        if (boss && !boss.defeated) {
          const def = RAID_BOSSES.find((b) => b.id === boss.defId);
          boss.animTime += dt;
          if (boss.hitFlashTimer > 0) boss.hitFlashTimer = Math.max(0, boss.hitFlashTimer - dt);
          const distP = Math.hypot(sim.playerX - boss.x, sim.playerY - boss.y);
          if (def && distP < 900) {
            if (distP > 118) {
              const dx = (sim.playerX - boss.x) / distP;
              const dy = (sim.playerY - boss.y) / distP;
              boss.x += dx * 86 * dt;
              boss.y += dy * 86 * dt;
              boss.facing = Math.abs(dx) > Math.abs(dy) ? (dx > 0 ? 'RIGHT' : 'LEFT') : (dy > 0 ? 'DOWN' : 'UP');
            }
            boss.attackCooldown -= dt;
            if (boss.aoeWindupTimer > 0) {
              boss.aoeWindupTimer -= dt;
              if (boss.aoeWindupTimer <= 0) {
                boss.isAttacking = true;
                spawnParticles(boss.aoeTargetX, boss.aoeTargetY, def.accentHex, 24, 180);
                sim.shakeTimer = 0.3;
                sim.shakeMag = 8;
                if (Math.hypot(sim.playerX - boss.aoeTargetX, sim.playerY - boss.aoeTargetY) <= 135) {
                  const dmg = Math.max(8, def.attack - Math.floor(stats.defense * 0.5));
                  sim.hurtFlashTimer = 0.25;
                  audioManager.play('hurt');
                  addPopup(sim.playerX, sim.playerY - 52, `BOSS -${dmg}!`, '#FF5252', true);
                  mutateSave((s) => ({ ...s, hp: Math.max(10, s.hp - dmg) }));
                }
              }
            } else if (boss.attackCooldown <= 0) {
              boss.attackCooldown = 4.2;
              boss.aoeWindupTimer = 1.25;
              boss.aoeTargetX = sim.playerX;
              boss.aoeTargetY = sim.playerY;
              boss.isAttacking = false;
            }
            // NPC Raid Party allies assist gently when player fights boss
            if (boss.damageDealtByPlayer > 0 && Math.random() < dt * 1.4) {
              const ally = boss.allies[Math.floor(Math.random() * boss.allies.length)];
              const allyDmg = Math.round(18 + def.tier * 22 + Math.random() * 18);
              ally.damage += allyDmg;
              boss.hp = Math.max(1, boss.hp - allyDmg);
              addPopup(boss.x + (Math.random() - 0.5) * 60, boss.y - 60, `${ally.name} -${allyDmg}`, '#A5D8FF', false);
            }
          }
        }
      }

      // House NPC Luna AI
      if (sim.room === 'HOUSE_INTERIOR') {
        const luna = sim.houseNpc;
        luna.animTime += dt;
        if (luna.dialogTimer > 0) {
          luna.dialogTimer -= dt;
          if (luna.dialogTimer <= 0) luna.dialogText = null;
        }
        luna.activityTimer -= dt;
        if (luna.activity === 'walk') {
          const d = Math.hypot(luna.targetX - luna.x, luna.targetY - luna.y);
          if (d < 10) {
            const acts: HouseNpcState['activity'][] = ['mop', 'cook', 'sit', 'dance'];
            luna.activity = acts[Math.floor(Math.random() * acts.length)];
            luna.activityTimer = 5 + Math.random() * 5;
          } else {
            const dx = (luna.targetX - luna.x) / d;
            const dy = (luna.targetY - luna.y) / d;
            luna.x += dx * 75 * dt;
            luna.y += dy * 75 * dt;
            luna.facing = Math.abs(dx) > Math.abs(dy) ? (dx > 0 ? 'RIGHT' : 'LEFT') : (dy > 0 ? 'DOWN' : 'UP');
          }
        } else if (luna.activityTimer <= 0) {
          luna.activity = 'walk';
          luna.targetX = 320 + Math.random() * 960;
          luna.targetY = 300 + Math.random() * 380;
        }
      }

      // Particles & Floating Popups
      for (let i = sim.particles.length - 1; i >= 0; i--) {
        const pt = sim.particles[i];
        pt.x += pt.vx * dt;
        pt.y += pt.vy * dt;
        pt.vy += 180 * dt;
        pt.life -= dt;
        if (pt.life <= 0) sim.particles.splice(i, 1);
      }
      for (let i = sim.popups.length - 1; i >= 0; i--) {
        const pop = sim.popups[i];
        pop.y -= 38 * dt;
        pop.life -= dt;
        if (pop.life <= 0) sim.popups.splice(i, 1);
      }

      // Compute Nearby Target
      sim.nearbyTarget = computeNearbyTarget(sim, cur);

      // Periodic regeneration, crop/livestock growth, passive gold
      regenAccum += dt;
      if (regenAccum >= 1.0) {
        regenAccum = 0;
        const passiveGoldPerSec = cur.structures.reduce((acc, st) => {
          const def = STRUCTURES.find((d) => d.id === st.type);
          return acc + (def?.passiveGoldPerMin ?? 0) / 60;
        }, 0);
        const sprintDrain = sim.isMoving && wantSprint ? 2.6 : 0;
        const needHpRegen = cur.hp < stats.maxHp;
        const needMpRegen = cur.mp < stats.maxMp;
        const needStaChange = sprintDrain > 0 || cur.energy < stats.maxEnergy;

        let cropsChanged = false;
        const updatedPlots = cur.farmPlots.map((p) => {
          if (!p.cropId || !p.plantedAtMs) return p;
          const crop = CROP_BY_ID[p.cropId];
          if (!crop) return p;
          const speed = p.watered ? 2.0 : 1.0;
          const nextProg = Math.min(1, ((nowMs - p.plantedAtMs) / 1000) * speed / crop.growSeconds);
          if (Math.abs(nextProg - p.growthProgress) > 0.02) cropsChanged = true;
          return { ...p, growthProgress: nextProg };
        });

        let animalsChanged = false;
        const updatedAnimals = cur.livestock.map((a) => {
          const def = LIVESTOCK_CATALOG[a.species];
          const ready = a.readyToCollect || nowMs - a.lastProducedAtMs >= def.produceSeconds * 1000;
          if (ready !== a.readyToCollect) animalsChanged = true;
          return { ...a, readyToCollect: ready };
        });

        if (needHpRegen || needMpRegen || needStaChange || cropsChanged || animalsChanged || passiveGoldPerSec >= 0.4) {
          mutateSave((s) => ({
            ...s,
            hp: Math.min(stats.maxHp, s.hp + (sim.room === 'HOUSE_INTERIOR' ? 8 : 2)),
            mp: Math.min(stats.maxMp, s.mp + 3),
            energy: Math.max(0, Math.min(stats.maxEnergy, s.energy + (sprintDrain > 0 ? -sprintDrain : 2.5))),
            gold: s.gold + (Math.random() < passiveGoldPerSec ? Math.max(1, Math.round(passiveGoldPerSec)) : 0),
            farmPlots: cropsChanged ? updatedPlots : s.farmPlots,
            livestock: animalsChanged ? updatedAnimals : s.livestock,
          }));
        }
      }

      // Periodic HUD sync (~5fps to keep UI smooth and lightweight)
      hudSyncAccum += dt;
      if (hudSyncAccum >= 0.20) {
        hudSyncAccum = 0;
        setHudTick((t) => (t + 1) % 100000);
      }

      // Auto-save every 6s
      autosaveAccum += dt;
      if (autosaveAccum >= 6) {
        autosaveAccum = 0;
        const snapshot: PlayerSave = {
          ...saveRef.current,
          playerX: sim.room === 'WORLD' ? Math.round(sim.playerX) : saveRef.current.playerX,
          playerY: sim.room === 'WORLD' ? Math.round(sim.playerY) : saveRef.current.playerY,
        };
        saveSlot(snapshot);
      }

      rafId = requestAnimationFrame(step);
    };

    rafId = requestAnimationFrame(step);
    return () => cancelAnimationFrame(rafId);
  }, [addPopup, applyDamageToBoss, applyDamageToMonster, mutateSave, showToast, spawnParticles]);

  return {
    save,
    settings,
    simRef,
    activePanel,
    setActivePanel,
    selectedNpcId,
    setSelectedNpcId,
    toast,
    showToast,
    showEventBanner,
    setShowEventBanner,
    trades,
    messages,
    hudTick,
    // Actions
    triggerPrimaryAction,
    performCombatAttack,
    quickConsumeKind,
    consumeItem,
    cycleSeed,
    buyItem,
    sellItem,
    equipWeapon,
    forgeWeapon,
    startCraftJob,
    collectCraftJob,
    upgradeHouse,
    upgradeTool,
    buyLivestock,
    startPlacementMode,
    rotatePlacement,
    cancelPlacement,
    removeNearestFurniture,
    buyOrEquipCosmetic,
    selectCharacterTier,
    buyOrSelectTeleportFx,
    claimQuest,
    claimDailyLogin,
    exchangeChristmasWeapon,
    summonRaidBoss,
    claimBossReward,
    allocateStat,
    renameCharacter,
    updateSettings,
    giftNpc,
    sendVillageMessage,
    buyTradeListing,
    postTradeListing,
    teleportTo,
    setWaypoint,
    enterEstate,
    unlockEstate,
    enterHouseInterior,
    exitToEstate,
    exitToWorld,
    enterMiningCave,
    biome: getBiomeAt(simRef.current.playerX, simRef.current.playerY),
  };
}

function computeNearbyTarget(sim: SimRuntime, cur: PlayerSave): NearbyTarget {
  const px = sim.playerX;
  const py = sim.playerY;

  if (sim.room === 'HOUSE_INTERIOR') {
    if (Math.hypot(px - HOUSE_INTERIOR_BOUNDS.EXIT_X, py - HOUSE_INTERIOR_BOUNDS.EXIT_Y) < 95) {
      return { kind: 'HOUSE_EXIT', label: 'Keluar Rumah' };
    }
    if (Math.hypot(px - sim.houseNpc.x, py - sim.houseNpc.y) < 105) {
      return { kind: 'HOUSE_NPC', label: 'Sapa Luna' };
    }
    return { kind: 'NONE', label: 'Aksi' };
  }

  if (sim.room === 'MINING_CAVE') {
    if (Math.hypot(px - MINING_CAVE_BOUNDS.EXIT_X, py - MINING_CAVE_BOUNDS.EXIT_Y) < 105) {
      return { kind: 'MINE_EXIT', label: 'Keluar Gua' };
    }
    let bestNode: WorldResourceNode | null = null;
    let bestD = 115;
    for (const n of sim.caveResources) {
      if (n.hp <= 0) continue;
      const d = Math.hypot(n.x - px, n.y - py);
      if (d < bestD) {
        bestD = d;
        bestNode = n;
      }
    }
    if (bestNode) {
      return { kind: 'RESOURCE', id: bestNode.id, label: 'Tambang', isTree: false };
    }
    return { kind: 'NONE', label: 'Aksi' };
  }

  if (sim.room === 'ESTATE') {
    const b = getEstateBounds(cur.houseLevel);
    if (Math.hypot(px - b.exitX, py - b.exitY) < 110) {
      return { kind: 'ESTATE_EXIT', label: 'Ke Desa' };
    }
    if (Math.hypot(px - b.houseDoorX, py - b.houseDoorY) < 120) {
      return { kind: 'HOUSE_DOOR', label: 'Rumah' };
    }
    const nara = VILLAGE_NPCS.find((n) => n.inEstate);
    if (nara && Math.hypot(px - nara.x, py - nara.y) < 115) {
      return { kind: 'NPC', id: nara.id, label: 'Toko Nara' };
    }
    for (const a of cur.livestock) {
      if (Math.hypot(px - a.x, py - a.y) < 88) {
        return { kind: 'ANIMAL', animalId: a.id, label: a.readyToCollect ? 'Ambil Hasil' : a.name };
      }
    }
    for (const p of cur.farmPlots) {
      if (Math.hypot(px - p.x, py - p.y) < 76) {
        if (!p.cropId) return { kind: 'FARM_PLOT', plotId: p.id, label: 'Tanam', action: 'PLANT' };
        if (p.growthProgress >= 1) return { kind: 'FARM_PLOT', plotId: p.id, label: 'Panen', action: 'HARVEST' };
        if (!p.watered) return { kind: 'FARM_PLOT', plotId: p.id, label: 'Siram', action: 'WATER' };
      }
    }
    return { kind: 'NONE', label: 'Aksi' };
  }

  // WORLD room checks
  if (sim.activeBoss && !sim.activeBoss.defeated && Math.hypot(px - sim.activeBoss.x, py - sim.activeBoss.y) < 220) {
    return { kind: 'RAID_BOSS', id: sim.activeBoss.defId, label: 'Serang Boss' };
  }
  for (const m of sim.monsters) {
    if (m.hp <= 0) continue;
    const range = cur.appearance.gender === 'mage' ? 280 : 145;
    if (Math.hypot(px - m.x, py - m.y) < range) {
      return { kind: 'MONSTER', id: m.id, label: 'Serang' };
    }
  }
  if (Math.hypot(px - WORLD_BOUNDS.ESTATE_GATE_X, py - WORLD_BOUNDS.ESTATE_GATE_Y) < 125) {
    return { kind: 'ESTATE_GATE', label: 'Wilayahku' };
  }
  for (let i = 0; i < MINE_ENTRANCES.length; i++) {
    const me = MINE_ENTRANCES[i];
    if (Math.hypot(px - me.x, py - me.y) < 120) {
      return { kind: 'MINE_ENTRANCE', caveIndex: i, label: 'Masuk Gua' };
    }
  }
  for (const npc of VILLAGE_NPCS) {
    if (npc.inEstate) continue;
    if (npc.id === 'npc_santa' && !CHRISTMAS_EVENT.isActive()) continue;
    if (Math.hypot(px - npc.x, py - npc.y) < 110) {
      return { kind: 'NPC', id: npc.id, label: npc.name };
    }
  }
  for (const k of WORLD_KIOSKS) {
    if (Math.hypot(px - k.x, py - k.y) < 135) {
      return { kind: 'KIOSK', panel: k.panel, label: k.label };
    }
  }
  let bestNode: WorldResourceNode | null = null;
  let bestD = 110;
  for (const n of sim.worldResources) {
    if (n.hp <= 0) continue;
    const d = Math.hypot(n.x - px, n.y - py);
    if (d < bestD) {
      bestD = d;
      bestNode = n;
    }
  }
  if (bestNode) {
    const isTree = bestNode.kind === 'PINE_TREE' || bestNode.kind === 'OAK_TREE' || bestNode.kind === 'IRONWOOD_TREE';
    return { kind: 'RESOURCE', id: bestNode.id, label: isTree ? 'Tebang' : 'Tambang', isTree };
  }
  const fishSpot = findNearbyFishingSpot(px, py);
  if (fishSpot) {
    return { kind: 'WATER_FISH', castX: fishSpot.castX, castY: fishSpot.castY, label: 'Pancing' };
  }
  return { kind: 'NONE', label: 'Serang' };
}
