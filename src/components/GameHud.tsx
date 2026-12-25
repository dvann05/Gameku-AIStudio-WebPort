import React, { useRef, useState } from 'react';
import {
  CloudRain,
  Coins,
  Compass,
  Flame,
  Gift,
  Heart,
  Home,
  RotateCw,
  Settings,
  Snowflake,
  Sparkles,
  Sun,
  Swords,
  Trash2,
  X,
  Zap,
} from 'lucide-react';
import { CHRISTMAS_EVENT, MAP_LANDMARKS, RAID_BOSSES } from '../data/combatCatalog';
import { computePlayerStats, ITEM_BY_ID, xpRequiredForLevel } from '../data/gameCatalog';
import { getItemIconUrl } from '../data/itemIcons';
import type { GameSettings, PanelId, PlayerSave } from '../data/types';
import { audioManager } from '../game/audioManager';
import type { SimRuntime } from '../game/useGameEngine';
import { getBiomeAt, WORLD_BOUNDS } from '../game/worldLayout';

interface GameHudProps {
  save: PlayerSave;
  settings: GameSettings;
  simRef: React.MutableRefObject<SimRuntime>;
  hudTick: number;
  toast: { text: string; tone: 'gold' | 'emerald' | 'crimson' } | null;
  showEventBanner: boolean;
  onDismissEventBanner: () => void;
  onOpenPanel: (panel: PanelId) => void;
  onPrimaryAction: () => void;
  onSkill1: () => void;
  onSkill2: () => void;
  onQuickConsume: (kind: 'food' | 'hp' | 'mp') => void;
  onCycleSeed: () => void;
  onRotatePlacement: () => void;
  onCancelPlacement: () => void;
  onRemoveFurniture: () => void;
  onExitRoom: () => void;
}

const DOCK_BUTTONS: Array<{ panel: PanelId; label: string; icon: string }> = [
  { panel: 'INVENTORY', label: 'Tas', icon: '/assets/ui_btn_tas.webp' },
  { panel: 'BUILD', label: 'Bangun', icon: '/assets/ui_btn_bangun.webp' },
  { panel: 'WARDROBE', label: 'Kostum', icon: '/assets/ui_btn_kostum.webp' },
  { panel: 'QUESTS', label: 'Misi', icon: '/assets/ui_btn_misi.webp' },
  { panel: 'MAP', label: 'Peta', icon: '/assets/ui_btn_peta.webp' },
  { panel: 'BOSS_RAID', label: 'Raid', icon: '/assets/ui_btn_raid.webp' },
  { panel: 'SOCIAL', label: 'Sosial', icon: '/assets/ui_btn_sosial.webp' },
  { panel: 'TRADE', label: 'Trade', icon: '/assets/ui_btn_trade.webp' },
  { panel: 'RANK', label: 'Rank', icon: '/assets/ui_btn_rank.webp' },
  { panel: 'PROFILE', label: 'Akun', icon: '/assets/ui_btn_akun.webp' },
];

export const GameHud: React.FC<GameHudProps> = ({
  save,
  settings,
  simRef,
  toast,
  showEventBanner,
  onDismissEventBanner,
  onOpenPanel,
  onPrimaryAction,
  onSkill1,
  onSkill2,
  onQuickConsume,
  onCycleSeed,
  onRotatePlacement,
  onCancelPlacement,
  onRemoveFurniture,
  onExitRoom,
}) => {
  const sim = simRef.current;
  const stats = computePlayerStats(save);
  const xpReq = xpRequiredForLevel(save.level);
  const biome = getBiomeAt(sim.playerX, sim.playerY);
  const roomLabel =
    sim.room === 'ESTATE'
      ? 'Wilayahku (Lahan Pribadi)'
      : sim.room === 'HOUSE_INTERIOR'
      ? `Dalam Rumah Lv.${save.houseLevel}`
      : sim.room === 'MINING_CAVE'
      ? 'Gua Tambang Dalam'
      : biome.name;

  // Virtual Joystick state
  const joyBaseRef = useRef<HTMLDivElement | null>(null);
  const [knobOffset, setKnobOffset] = useState({ x: 0, y: 0 });
  const activePointerId = useRef<number | null>(null);

  const updateJoystick = (clientX: number, clientY: number) => {
    const el = joyBaseRef.current;
    if (!el) return;
    const rect = el.getBoundingClientRect();
    const cx = rect.left + rect.width / 2;
    const cy = rect.top + rect.height / 2;
    const maxR = rect.width * 0.38;
    const dx = clientX - cx;
    const dy = clientY - cy;
    const dist = Math.hypot(dx, dy);
    const clamped = Math.min(maxR, dist);
    const nx = dist > 0.5 ? (dx / dist) * (clamped / maxR) : 0;
    const ny = dist > 0.5 ? (dy / dist) * (clamped / maxR) : 0;
    setKnobOffset({ x: nx * maxR, y: ny * maxR });
    sim.joystickVec.x = nx;
    sim.joystickVec.y = ny;
  };

  const resetJoystick = () => {
    activePointerId.current = null;
    setKnobOffset({ x: 0, y: 0 });
    sim.joystickVec.x = 0;
    sim.joystickVec.y = 0;
  };

  const timePhase =
    sim.dayTimeSec < 360 ? 'Siang' : sim.dayTimeSec < 480 ? 'Sore' : 'Malam';

  const activeBoss = sim.activeBoss;
  const bossDef = activeBoss ? RAID_BOSSES.find((b) => b.id === activeBoss.defId) : null;
  const readyJobsCount =
    save.cookingJobs.filter((j) => Date.now() >= j.finishAtMs).length +
    save.woodWorkshopJobs.filter((j) => Date.now() >= j.finishAtMs).length +
    save.stoneWorkshopJobs.filter((j) => Date.now() >= j.finishAtMs).length;

  const hpPotions =
    (save.inventory.health_potion ?? 0) +
    (save.inventory.health_potion_mid ?? 0) +
    (save.inventory.health_potion_high ?? 0);
  const mpPotions =
    (save.inventory.mana_potion ?? 0) +
    (save.inventory.mana_potion_mid ?? 0) +
    (save.inventory.mana_potion_high ?? 0);

  return (
    <div className="fixed inset-0 z-20 pointer-events-none select-none">
      {/* TOP LEFT: Profile Card + Zone & Active Buffs */}
      <div className="absolute top-3 left-3 flex flex-col gap-2 max-w-[270px] sm:max-w-[300px] pointer-events-auto">
        <div
          onClick={() => {
            audioManager.play('ui');
            onOpenPanel('PROFILE');
          }}
          className="rounded-2xl bg-[#FBF2DC]/94 border-2 border-[#C9A063] shadow-lg p-2.5 cursor-pointer hover:border-[#B87B14] transition-colors"
        >
          <div className="flex items-center gap-2.5">
            <div className="relative w-11 h-11 rounded-xl bg-gradient-to-br from-[#B87B14] to-[#8C5808] border border-[#EED9A4] flex flex-col items-center justify-center text-[#FFFAF0] shrink-0 shadow">
              <span className="text-[9px] font-bold leading-none opacity-85">LV</span>
              <span className="font-display text-lg font-extrabold leading-none">{save.level}</span>
              {save.statPoints > 0 && (
                <span className="absolute -top-1.5 -right-1.5 w-4 h-4 rounded-full bg-[#C93838] text-white text-[10px] font-extrabold flex items-center justify-center shadow">
                  {save.statPoints}
                </span>
              )}
            </div>
            <div className="flex-1 min-w-0">
              <div className="flex items-center justify-between gap-1">
                <span className="font-display font-extrabold text-sm text-[#3A2414] truncate">
                  {save.displayName}
                </span>
                <span className="text-[11px] font-extrabold text-[#8C5808] inline-flex items-center gap-0.5 shrink-0">
                  <Coins className="w-3.5 h-3.5 text-[#B87B14]" />
                  {save.gold.toLocaleString('id-ID')}G
                </span>
              </div>
              {/* HP Bar */}
              <div className="mt-1 space-y-1">
                <div className="relative h-2.5 rounded-full bg-[#3A2414]/20 overflow-hidden">
                  <div
                    className="h-full bg-gradient-to-r from-[#D94040] to-[#E86464] transition-all"
                    style={{ width: `${Math.min(100, (save.hp / Math.max(1, stats.maxHp)) * 100)}%` }}
                  />
                  <span className="absolute inset-0 text-[9px] font-extrabold text-white drop-shadow flex items-center justify-center">
                    HP {Math.round(save.hp)}/{stats.maxHp}
                  </span>
                </div>
                {/* MP + STA split row */}
                <div className="grid grid-cols-2 gap-1">
                  <div className="relative h-2 rounded-full bg-[#3A2414]/20 overflow-hidden">
                    <div
                      className="h-full bg-gradient-to-r from-[#167B9E] to-[#39A9DB]"
                      style={{ width: `${Math.min(100, (save.mp / Math.max(1, stats.maxMp)) * 100)}%` }}
                    />
                  </div>
                  <div className="relative h-2 rounded-full bg-[#3A2414]/20 overflow-hidden">
                    <div
                      className="h-full bg-gradient-to-r from-[#1F8A52] to-[#43B875]"
                      style={{ width: `${Math.min(100, (save.energy / Math.max(1, stats.maxEnergy)) * 100)}%` }}
                    />
                  </div>
                </div>
                {/* XP micro bar */}
                <div className="h-1 rounded-full bg-[#3A2414]/15 overflow-hidden">
                  <div
                    className="h-full bg-[#B87B14]"
                    style={{ width: `${Math.min(100, (save.xp / Math.max(1, xpReq)) * 100)}%` }}
                  />
                </div>
              </div>
            </div>
          </div>
          <div className="mt-1.5 pt-1 border-t border-[#C9A063]/50 flex items-center justify-between text-[10px] font-bold text-[#6B4D33]">
            <span>Power: <b className="text-[#8C5808]">{stats.power.toLocaleString('id-ID')}</b></span>
            <span>ATK {stats.attack} • DEF {stats.defense}</span>
          </div>
        </div>

        {/* Zone, Weather & Quick Return */}
        <div className="flex flex-wrap items-center gap-1.5">
          <div className="inline-flex items-center gap-1.5 px-2.5 py-1 rounded-xl bg-[#FBF2DC]/92 border border-[#C9A063] text-[11px] font-bold text-[#3A2414] shadow">
            <Compass className="w-3.5 h-3.5 text-[#B87B14]" />
            <span>{roomLabel}</span>
            <span className="text-[#8F6F50]">•</span>
            {sim.weather === 'RAIN' ? (
              <CloudRain className="w-3.5 h-3.5 text-[#167B9E]" />
            ) : sim.weather === 'SNOW' ? (
              <Snowflake className="w-3.5 h-3.5 text-[#4A90D9]" />
            ) : (
              <Sun className="w-3.5 h-3.5 text-[#D4911C]" />
            )}
            <span className="text-[#6B4D33]">{timePhase}</span>
          </div>

          {sim.room !== 'WORLD' && (
            <button
              onClick={onExitRoom}
              className="inline-flex items-center gap-1 px-2.5 py-1 rounded-xl bg-[#1F8A52] hover:bg-[#146339] text-white text-[11px] font-bold shadow cursor-pointer"
            >
              <Home className="w-3.5 h-3.5" />
              {sim.room === 'HOUSE_INTERIOR' ? 'Ke Halaman' : 'Kembali ke Desa'}
            </button>
          )}

          {CHRISTMAS_EVENT.isActive() && (
            <button
              onClick={() => onOpenPanel('CHRISTMAS')}
              className="inline-flex items-center gap-1 px-2.5 py-1 rounded-xl bg-[#C93838] hover:brightness-110 text-white text-[11px] font-bold shadow cursor-pointer"
            >
              <Gift className="w-3.5 h-3.5" />
              Kado: {save.inventory.christmas_gift ?? 0}/500
            </button>
          )}
        </div>

        {save.activeBuff && save.activeBuff.expiresAtMs > Date.now() && (
          <div className="inline-flex items-center gap-1.5 px-2.5 py-1 rounded-xl bg-[#1F8A52]/92 text-[#FFFAF0] text-[11px] font-bold shadow self-start">
            <Sparkles className="w-3.5 h-3.5 text-[#FFD85A]" />
            {save.activeBuff.label}
          </div>
        )}

        {readyJobsCount > 0 && (
          <button
            onClick={() => onOpenPanel('INVENTORY')}
            className="inline-flex items-center gap-1.5 px-2.5 py-1 rounded-xl bg-[#B87B14] text-[#FFFAF0] text-[11px] font-bold shadow self-start animate-pulse cursor-pointer"
          >
            <Flame className="w-3.5 h-3.5" />
            {readyJobsCount} Hasil Masak/Bengkel Siap Diambil!
          </button>
        )}
      </div>

      {/* TOP CENTER: Boss Raid HP Bar & Toast */}
      <div className="absolute top-3 left-1/2 -translate-x-1/2 flex flex-col items-center gap-2 w-full max-w-md px-3 pointer-events-none">
        {activeBoss && bossDef && (
          <div className="w-full rounded-2xl bg-[#3A2414]/92 border-2 border-[#C93838] p-2.5 shadow-xl pointer-events-auto">
            <div className="flex items-center justify-between text-xs font-extrabold text-[#FCEBBF] mb-1">
              <span className="font-display flex items-center gap-1.5">
                <Swords className="w-4 h-4 text-[#FF6B6B]" />
                {bossDef.name}
              </span>
              <span>
                {activeBoss.defeated
                  ? 'TERKALAHKAN!'
                  : `${activeBoss.hp.toLocaleString('id-ID')} / ${activeBoss.maxHp.toLocaleString('id-ID')}`}
              </span>
            </div>
            <div className="h-3 rounded-full bg-black/50 overflow-hidden">
              <div
                className="h-full bg-gradient-to-r from-[#C93838] via-[#E65C39] to-[#F5B041] transition-all"
                style={{ width: `${Math.max(0, (activeBoss.hp / activeBoss.maxHp) * 100)}%` }}
              />
            </div>
            {activeBoss.defeated && !activeBoss.rewardClaimed && (
              <button
                onClick={() => onOpenPanel('BOSS_RAID')}
                className="mt-2 w-full py-1.5 rounded-lg bg-[#B87B14] text-white text-xs font-extrabold cursor-pointer"
              >
                Klaim Hadiah Boss Raid!
              </button>
            )}
          </div>
        )}

        {toast && (
          <div
            className={`px-4 py-2 rounded-xl border-2 shadow-xl text-xs sm:text-sm font-bold text-[#FFFAF0] transition-all ${
              toast.tone === 'crimson'
                ? 'bg-[#C93838]/95 border-[#FFB3B3]'
                : toast.tone === 'emerald'
                ? 'bg-[#1F8A52]/95 border-[#A8F5C4]'
                : 'bg-[#8C5808]/95 border-[#EED9A4]'
            }`}
          >
            {toast.text}
          </div>
        )}
      </div>

      {/* TOP RIGHT: Dock Icons + Minimap */}
      <div className="absolute top-3 right-3 flex flex-col items-end gap-2 pointer-events-auto">
        <div className="flex flex-wrap justify-end gap-1.5 max-w-[290px] sm:max-w-[370px]">
          {DOCK_BUTTONS.map((btn) => (
            <button
              key={btn.panel}
              onClick={() => {
                audioManager.play('ui');
                onOpenPanel(btn.panel);
              }}
              className="group flex flex-col items-center gap-0.5 p-1 rounded-xl bg-[#FBF2DC]/92 hover:bg-[#FFFAF0] border border-[#C9A063] hover:border-[#B87B14] shadow transition-transform hover:-translate-y-0.5 cursor-pointer"
              title={btn.label}
            >
              <img src={btn.icon} alt={btn.label} className="w-7 h-7 sm:w-8 sm:h-8 object-contain" />
              <span className="text-[9px] font-extrabold text-[#3A2414] leading-none">{btn.label}</span>
            </button>
          ))}
          <button
            onClick={() => {
              audioManager.play('ui');
              onOpenPanel('SETTINGS');
            }}
            className="flex flex-col items-center justify-center gap-0.5 px-2 py-1 rounded-xl bg-[#FBF2DC]/92 hover:bg-[#FFFAF0] border border-[#C9A063] shadow cursor-pointer"
            title="Pengaturan"
          >
            <Settings className="w-6 h-6 text-[#6B4D33]" />
            <span className="text-[9px] font-extrabold text-[#3A2414] leading-none">Atur</span>
          </button>
        </div>

        {/* Interactive Minimap (World room only) */}
        {settings.showMinimap && sim.room === 'WORLD' && (
          <button
            onClick={() => onOpenPanel('MAP')}
            className="relative w-32 h-22 sm:w-40 sm:h-28 rounded-2xl bg-[#273E2B]/90 border-2 border-[#C9A063] shadow-xl overflow-hidden cursor-pointer group"
            title="Buka Peta Dunia (P)"
          >
            {/* Biome color washes */}
            <div className="absolute inset-0 opacity-65">
              <div className="absolute left-[44%] top-0 w-[56%] h-[26%] bg-[#CFE3F2]" />
              <div className="absolute left-[56%] top-[46%] w-[20%] h-[26%] bg-[#D4B06A]" />
              <div className="absolute left-[74%] top-[40%] w-[26%] h-[60%] bg-[#5B3D3E]" />
              <div className="absolute left-[56%] top-[25%] w-[20%] h-[20%] bg-[#4782A6]" />
              <div className="absolute left-[26%] top-[26%] w-[10%] h-[11%] rounded-full bg-[#E6C78A]" />
              <div className="absolute left-[32%] top-[37%] w-[7%] h-[7%] rounded-full bg-[#2B93B8]" />
            </div>
            {/* Key landmarks dots */}
            {MAP_LANDMARKS.filter((l) => l.category === 'BOSS' || l.category === 'TOWN').map((lm) => (
              <span
                key={lm.id}
                className="absolute w-1.5 h-1.5 rounded-full -translate-x-1/2 -translate-y-1/2"
                style={{
                  left: `${(lm.x / WORLD_BOUNDS.WIDTH) * 100}%`,
                  top: `${(lm.y / WORLD_BOUNDS.HEIGHT) * 100}%`,
                  backgroundColor: lm.category === 'BOSS' ? '#FF5252' : '#FFD85A',
                }}
              />
            ))}
            {/* Player dot */}
            <span
              className="absolute w-2.5 h-2.5 rounded-full bg-[#FFFAF0] border-2 border-[#1F8A52] shadow -translate-x-1/2 -translate-y-1/2"
              style={{
                left: `${(sim.playerX / WORLD_BOUNDS.WIDTH) * 100}%`,
                top: `${(sim.playerY / WORLD_BOUNDS.HEIGHT) * 100}%`,
              }}
            />
            <span className="absolute bottom-1 right-1.5 text-[9px] font-extrabold text-[#FCEBBF] bg-[#3A2414]/75 px-1.5 py-0.5 rounded">
              Peta [P]
            </span>
          </button>
        )}
      </div>

      {/* FISHING MINIGAME BAR */}
      {sim.fishing?.active && (
        <div className="absolute bottom-36 left-1/2 -translate-x-1/2 w-72 sm:w-80 rounded-2xl bg-[#FBF2DC]/96 border-2 border-[#167B9E] p-3.5 shadow-2xl pointer-events-auto">
          <div className="flex items-center justify-between text-xs font-extrabold text-[#3A2414] mb-1.5">
            <span>Memancing! Tekan SPACE / TARIK saat di zona hijau</span>
            <span className="text-[#167B9E]">{sim.fishing.timeLeft.toFixed(1)}s</span>
          </div>
          <div className="relative h-6 rounded-full bg-[#3A2414]/20 border border-[#C9A063] overflow-hidden">
            <div
              className="absolute top-0 bottom-0 bg-[#1F8A52]/75"
              style={{
                left: `${sim.fishing.zoneStart * 100}%`,
                width: `${sim.fishing.zoneWidth * 100}%`,
              }}
            />
            <div
              className="absolute top-0 bottom-0 w-2 bg-[#FFD85A] border border-[#3A2414] rounded-full -translate-x-1/2"
              style={{ left: `${sim.fishing.cursor * 100}%` }}
            />
          </div>
          <div className="mt-2 h-2 rounded-full bg-[#3A2414]/15 overflow-hidden">
            <div
              className="h-full bg-[#167B9E] transition-all"
              style={{ width: `${sim.fishing.progress * 100}%` }}
            />
          </div>
          <button
            onClick={onPrimaryAction}
            className="mt-2.5 w-full py-2 rounded-xl bg-[#167B9E] text-white font-extrabold text-xs shadow cursor-pointer"
          >
            TARIK PANCING!
          </button>
        </div>
      )}

      {/* LUNA HOUSE NPC DIALOG BUBBLE */}
      {sim.room === 'HOUSE_INTERIOR' && sim.houseNpc.dialogText && (
        <div className="absolute bottom-32 left-1/2 -translate-x-1/2 max-w-md w-[90%] rounded-2xl bg-[#FBF2DC]/96 border-2 border-[#7042C4] p-3.5 shadow-2xl flex items-center gap-3 pointer-events-auto">
          <img
            src={`/assets/portrait_luna_${sim.houseNpc.dialogPortrait}.webp`}
            alt="Luna"
            className="w-16 h-16 rounded-xl border-2 border-[#C9A063] object-cover shrink-0"
          />
          <div>
            <div className="font-display font-bold text-sm text-[#7042C4]">Luna • Pengurus Rumah</div>
            <p className="text-xs text-[#3A2414] mt-0.5 leading-relaxed">{sim.houseNpc.dialogText}</p>
          </div>
        </div>
      )}

      {/* PLACEMENT MODE BANNER */}
      {sim.placementMode && (
        <div className="absolute bottom-36 left-1/2 -translate-x-1/2 rounded-2xl bg-[#FBF2DC]/96 border-2 border-[#1F8A52] px-4 py-2.5 shadow-xl flex items-center gap-3 pointer-events-auto">
          <span className="text-xs font-extrabold text-[#3A2414]">
            Mode Pasang: {ITEM_BY_ID[sim.placementMode.itemId]?.name ?? sim.placementMode.itemId}
          </span>
          {sim.placementMode.kind === 'FURNITURE' && (
            <button
              onClick={onRotatePlacement}
              className="px-2.5 py-1 rounded-lg bg-[#EED9A4] border border-[#C9A063] text-xs font-bold text-[#3A2414] inline-flex items-center gap-1 cursor-pointer"
            >
              <RotateCw className="w-3.5 h-3.5" /> Putar
            </button>
          )}
          <button
            onClick={onPrimaryAction}
            className="px-3 py-1 rounded-lg bg-[#1F8A52] text-white text-xs font-extrabold cursor-pointer"
          >
            Pasang [Space]
          </button>
          <button
            onClick={onCancelPlacement}
            className="p-1 rounded-lg bg-[#C93838]/15 text-[#C93838] cursor-pointer"
          >
            <X className="w-4 h-4" />
          </button>
        </div>
      )}

      {/* BOTTOM LEFT: Virtual Analog Joystick */}
      <div className="absolute bottom-4 left-4 flex flex-col items-start gap-2 pointer-events-auto">
        <div
          ref={joyBaseRef}
          onPointerDown={(e) => {
            e.currentTarget.setPointerCapture(e.pointerId);
            activePointerId.current = e.pointerId;
            updateJoystick(e.clientX, e.clientY);
          }}
          onPointerMove={(e) => {
            if (activePointerId.current === e.pointerId) {
              updateJoystick(e.clientX, e.clientY);
            }
          }}
          onPointerUp={resetJoystick}
          onPointerCancel={resetJoystick}
          className="relative w-28 h-28 sm:w-32 sm:h-32 flex items-center justify-center touch-none cursor-grab active:cursor-grabbing opacity-85 hover:opacity-100 transition-opacity"
        >
          <img
            src="/assets/ui_joy_base.webp"
            alt="Joystick"
            className="w-full h-full object-contain pointer-events-none"
          />
          <img
            src="/assets/ui_joy_knob.webp"
            alt="Knob"
            className="absolute w-12 h-12 sm:w-14 sm:h-14 object-contain pointer-events-none"
            style={{ transform: `translate(${knobOffset.x}px, ${knobOffset.y}px)` }}
          />
        </div>
        <div className="hidden sm:inline-flex items-center gap-2 px-2.5 py-1 rounded-lg bg-[#3A2414]/75 text-[#FCEBBF] text-[10px] font-semibold">
          <span>WASD Gerak</span>
          <span>•</span>
          <span>Space Aksi</span>
          <span>•</span>
          <span>Q/R Skill</span>
          <span>•</span>
          <span>Shift Lari</span>
        </div>
      </div>

      {/* BOTTOM RIGHT: Tactile Combat & Action Cluster */}
      <div className="absolute bottom-4 right-4 flex flex-col items-end gap-2 pointer-events-auto">
        {/* Quick Potion / Food / Estate Seed / House Remove Row */}
        <div className="flex items-center gap-1.5">
          {sim.room === 'HOUSE_INTERIOR' && (
            <button
              onClick={onRemoveFurniture}
              className="px-2.5 py-1.5 rounded-xl bg-[#FBF2DC]/94 border border-[#C93838] text-[#C93838] text-[11px] font-extrabold inline-flex items-center gap-1 shadow cursor-pointer"
            >
              <Trash2 className="w-3.5 h-3.5" /> Simpan Furnitur
            </button>
          )}
          {sim.room === 'ESTATE' && (
            <button
              onClick={onCycleSeed}
              className="px-2.5 py-1.5 rounded-xl bg-[#FBF2DC]/94 border-2 border-[#1F8A52] text-[#3A2414] text-[11px] font-extrabold inline-flex items-center gap-1.5 shadow cursor-pointer"
              title="Ganti Benih"
            >
              <img src={getItemIconUrl(save.selectedSeedId)} alt="Benih" className="w-5 h-5 object-contain" />
              <span>{save.inventory[save.selectedSeedId] ?? 0}</span>
            </button>
          )}
          <button
            onClick={() => onQuickConsume('hp')}
            className="px-2.5 py-1.5 rounded-xl bg-[#FBF2DC]/94 border border-[#C93838] text-[#C93838] text-[11px] font-extrabold inline-flex items-center gap-1 shadow cursor-pointer"
            title="Minum Ramuan HP (H)"
          >
            <Heart className="w-3.5 h-3.5 fill-current" /> {hpPotions}
          </button>
          <button
            onClick={() => onQuickConsume('mp')}
            className="px-2.5 py-1.5 rounded-xl bg-[#FBF2DC]/94 border border-[#167B9E] text-[#167B9E] text-[11px] font-extrabold inline-flex items-center gap-1 shadow cursor-pointer"
            title="Minum Ramuan MP (M)"
          >
            <Zap className="w-3.5 h-3.5 fill-current" /> {mpPotions}
          </button>
          <button
            onClick={() => onQuickConsume('food')}
            className="w-10 h-10 rounded-full bg-[#FBF2DC]/94 border-2 border-[#C9A063] flex items-center justify-center shadow cursor-pointer"
            title="Makan Cepat (F)"
          >
            <img src="/assets/ui_act_makan.webp" alt="Makan" className="w-7 h-7 object-contain" />
          </button>
        </div>

        {/* Skills + Sprint + Primary Action */}
        <div className="flex items-end gap-2">
          <button
            onPointerDown={() => {
              sim.isSprinting = true;
            }}
            onPointerUp={() => {
              sim.isSprinting = false;
            }}
            onPointerLeave={() => {
              sim.isSprinting = false;
            }}
            className="w-12 h-12 rounded-full bg-[#FBF2DC]/92 border-2 border-[#1F8A52] shadow-lg flex flex-col items-center justify-center cursor-pointer active:scale-95"
            title="Tahan untuk Lari (Shift)"
          >
            <img src="/assets/ui_act_lari.webp" alt="Lari" className="w-7 h-7 object-contain" />
          </button>

          <button
            onClick={onSkill1}
            className="relative w-13 h-13 rounded-full bg-gradient-to-br from-[#167B9E] to-[#0E5169] border-2 border-[#EED9A4] shadow-lg flex flex-col items-center justify-center text-white font-extrabold text-[10px] cursor-pointer active:scale-95"
            title="Skill 1 (Q)"
          >
            <Sparkles className="w-4 h-4" />
            <span>{sim.skill1Cooldown > 0 ? `${sim.skill1Cooldown.toFixed(1)}s` : 'SK1 [Q]'}</span>
          </button>

          <button
            onClick={onSkill2}
            className="relative w-13 h-13 rounded-full bg-gradient-to-br from-[#7042C4] to-[#4A268D] border-2 border-[#FFD85A] shadow-lg flex flex-col items-center justify-center text-white font-extrabold text-[10px] cursor-pointer active:scale-95"
            title="Skill 2 Ultimate (R)"
          >
            <Flame className="w-4 h-4 text-[#FFD85A]" />
            <span>{sim.skill2Cooldown > 0 ? `${sim.skill2Cooldown.toFixed(1)}s` : 'ULT [R]'}</span>
          </button>

          <button
            onClick={onPrimaryAction}
            className="w-20 h-20 rounded-full bg-gradient-to-br from-[#D49420] to-[#8C5808] border-3 border-[#FCEBBF] shadow-2xl flex flex-col items-center justify-center text-[#FFFAF0] cursor-pointer active:scale-95 transition-transform"
            title="Aksi Utama (Space / E)"
          >
            <img src="/assets/ui_act_aksi.webp" alt="Aksi" className="w-9 h-9 object-contain drop-shadow" />
            <span className="text-[10px] font-extrabold leading-tight px-1 text-center truncate max-w-[72px]">
              {sim.placementMode ? 'Pasang' : sim.fishing?.active ? 'Tarik!' : sim.nearbyTarget.label}
            </span>
          </button>
        </div>
      </div>

      {/* EVENT NATAL ANNOUNCEMENT POPUP */}
      {showEventBanner && CHRISTMAS_EVENT.isActive() && (
        <div className="fixed inset-0 z-50 bg-black/60 backdrop-blur-xs flex items-center justify-center p-4 pointer-events-auto">
          <div className="w-full max-w-md rounded-2xl bg-[#FBF2DC] border-3 border-[#C93838] shadow-2xl overflow-hidden">
            <div className="bg-gradient-to-r from-[#A62424] via-[#C93838] to-[#A62424] px-5 py-4 text-center text-[#FFFAF0]">
              <div className="inline-flex items-center gap-1.5 text-xs font-extrabold uppercase tracking-wider bg-white/15 px-3 py-0.5 rounded-full mb-1">
                <Snowflake className="w-3.5 h-3.5" /> Festival Musim Dingin
              </div>
              <h3 className="font-display text-2xl font-extrabold">EVENT NATAL LEMBAH AGUNG</h3>
              <p className="text-xs opacity-90 mt-0.5">
                Tersisa {CHRISTMAS_EVENT.daysRemaining()} hari lagi hingga 2 Januari 2027!
              </p>
            </div>
            <div className="p-5 text-center space-y-3">
              <div className="flex items-center justify-center gap-4">
                <img src="/assets/ico_sword_christmas.webp" alt="Pedang Natal" className="w-16 h-16 object-contain drop-shadow" />
                <img src="/assets/ico_christmas_gift.webp" alt="Kado Natal" className="w-14 h-14 object-contain drop-shadow" />
                <img src="/assets/ico_staff_christmas.webp" alt="Tongkat Natal" className="w-16 h-16 object-contain drop-shadow" />
              </div>
              <p className="text-xs text-[#3A2414] leading-relaxed">
                Kalahkan monster &amp; kejar <b>Goblin Pembawa Kado</b> di sekitar Alun-Alun untuk mengumpulkan{' '}
                <b>500 Kado Natal</b>, lalu tukarkan ke <b>Santa Claus</b> untuk senjata legendaris eksklusif!
              </p>
              <div className="flex gap-2 pt-1">
                <button
                  onClick={onDismissEventBanner}
                  className="flex-1 py-2.5 rounded-xl bg-[#F3E4C1] border border-[#C9A063] text-[#3A2414] font-bold text-xs cursor-pointer"
                >
                  Nanti Saja
                </button>
                <button
                  onClick={() => {
                    onDismissEventBanner();
                    onOpenPanel('CHRISTMAS');
                  }}
                  className="flex-1 py-2.5 rounded-xl bg-gradient-to-r from-[#C93838] to-[#9E2323] text-white font-extrabold text-xs shadow cursor-pointer"
                >
                  Lihat Hadiah Santa
                </button>
              </div>
            </div>
          </div>
        </div>
      )}
    </div>
  );
};
