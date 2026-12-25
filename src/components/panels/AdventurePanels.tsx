import React, { useState } from 'react';
import { Calendar, CheckCircle2, Compass, Crown, Gift, MapPin, Navigation, ShieldAlert, Sparkles, Swords } from 'lucide-react';
import {
  CHARACTER_TIERS,
  CHRISTMAS_EVENT,
  COSMETIC_CATALOG,
  DAILY_LOGIN_REWARDS,
  MAP_LANDMARKS,
  RAID_BOSSES,
} from '../../data/combatCatalog';
import { ITEM_BY_ID, QUESTS } from '../../data/gameCatalog';
import { getItemIconUrl } from '../../data/itemIcons';
import type { ActiveRaidBoss, PlayerSave, RaidBossDef } from '../../data/types';
import { WORLD_BOUNDS } from '../../game/worldLayout';
import { ModalShell } from './ModalShell';

interface WorldMapPanelProps {
  playerX: number;
  playerY: number;
  onClose: () => void;
  onTeleport: (x: number, y: number, label: string) => void;
  onSetWaypoint: (x: number, y: number, label: string) => void;
}

export const WorldMapPanel: React.FC<WorldMapPanelProps> = ({
  playerX,
  playerY,
  onClose,
  onTeleport,
  onSetWaypoint,
}) => {
  const [selectedId, setSelectedId] = useState<string>(MAP_LANDMARKS[0].id);
  const selected = MAP_LANDMARKS.find((l) => l.id === selectedId) ?? MAP_LANDMARKS[0];

  return (
    <ModalShell title="Peta Benua Lembah Agung" subtitle="Pilih lokasi untuk memasang penanda arah atau Teleportasi Instan" onClose={onClose} maxWidthClass="max-w-4xl">
      <div className="grid grid-cols-1 lg:grid-cols-3 gap-4">
        {/* Interactive Map Canvas */}
        <div className="lg:col-span-2 relative aspect-[14/9.6] rounded-2xl bg-[#3D6E41] border-2 border-[#8C5808] overflow-hidden shadow-inner">
          {/* Painted Biome Zones */}
          <div className="absolute left-[44%] top-0 w-[56%] h-[26%] bg-[#DCE8F2]/85" />
          <div className="absolute left-[56%] top-[25%] w-[20%] h-[20%] bg-[#4782A6]/75" />
          <div className="absolute left-[56%] top-[46%] w-[20%] h-[26%] bg-[#D4B06A]/85" />
          <div className="absolute left-[74%] top-[40%] w-[26%] h-[60%] bg-[#5B3D3E]/85" />
          <div className="absolute left-0 top-[58%] w-[36%] h-[34%] bg-[#8C8375]/75" />
          <div className="absolute left-0 top-[92%] w-full h-[8%] bg-[#2282A6]/90" />
          <div className="absolute left-[26%] top-[26%] w-[10%] h-[11%] rounded-full bg-[#E8CE96]/90 border border-[#B87B14]" />
          <div className="absolute left-[32%] top-[37%] w-[7%] h-[7%] rounded-full bg-[#2B93B8]/90" />

          {/* Landmarks */}
          {MAP_LANDMARKS.map((lm) => {
            const active = lm.id === selected.id;
            return (
              <button
                key={lm.id}
                onClick={() => setSelectedId(lm.id)}
                style={{
                  left: `${(lm.x / WORLD_BOUNDS.WIDTH) * 100}%`,
                  top: `${(lm.y / WORLD_BOUNDS.HEIGHT) * 100}%`,
                }}
                className={`absolute -translate-x-1/2 -translate-y-1/2 transition-transform cursor-pointer ${
                  active ? 'scale-125 z-20' : 'hover:scale-110 z-10'
                }`}
                title={lm.name}
              >
                <span
                  className="block w-4 h-4 rounded-full border-2 border-[#FFFAF0] shadow-md"
                  style={{ backgroundColor: lm.color }}
                />
                {active && (
                  <span className="absolute left-1/2 -translate-x-1/2 -top-6 whitespace-nowrap px-1.5 py-0.5 rounded bg-[#3A2414]/90 text-[#FCEBBF] text-[10px] font-bold">
                    {lm.name}
                  </span>
                )}
              </button>
            );
          })}

          {/* Player marker */}
          <div
            style={{
              left: `${(playerX / WORLD_BOUNDS.WIDTH) * 100}%`,
              top: `${(playerY / WORLD_BOUNDS.HEIGHT) * 100}%`,
            }}
            className="absolute -translate-x-1/2 -translate-y-1/2 z-30 w-4 h-4 rounded-full bg-white border-3 border-[#1F8A52] shadow-lg animate-pulse"
            title="Posisimu"
          />
        </div>

        {/* Selected Landmark Detail + Quick List */}
        <div className="flex flex-col gap-3">
          <div className="p-3.5 rounded-xl bg-[#FFFAF0] border-2 border-[#C9A063]">
            <div className="flex items-center gap-2">
              <MapPin className="w-4 h-4 text-[#B87B14]" />
              <h3 className="font-display font-extrabold text-sm text-[#3A2414]">{selected.name}</h3>
            </div>
            <p className="text-xs text-[#6B4D33] mt-1">{selected.subtitle}</p>
            {selected.recommendedLevel && (
              <div className="mt-1.5 inline-block px-2 py-0.5 rounded bg-[#EED9A4] text-[#8C5808] text-[10px] font-extrabold">
                Rekomendasi Lv.{selected.recommendedLevel}+
              </div>
            )}
            <div className="mt-3 grid grid-cols-2 gap-2">
              <button
                onClick={() => {
                  onSetWaypoint(selected.x, selected.y, selected.name);
                  onClose();
                }}
                className="py-2 rounded-lg bg-[#F3E4C1] border border-[#C9A063] text-[#3A2414] text-xs font-extrabold inline-flex items-center justify-center gap-1 cursor-pointer"
              >
                <Navigation className="w-3.5 h-3.5" /> Arahkan
              </button>
              <button
                onClick={() => {
                  onTeleport(selected.x, selected.y, selected.name);
                  onClose();
                }}
                className="py-2 rounded-lg bg-gradient-to-r from-[#167B9E] to-[#115E7A] text-white text-xs font-extrabold inline-flex items-center justify-center gap-1 cursor-pointer"
              >
                <Compass className="w-3.5 h-3.5" /> Teleport
              </button>
            </div>
          </div>

          <div className="flex-1 max-h-60 overflow-y-auto parchment-scroll space-y-1.5 pr-1">
            {MAP_LANDMARKS.map((lm) => (
              <button
                key={lm.id}
                onClick={() => setSelectedId(lm.id)}
                className={`w-full text-left px-3 py-2 rounded-xl border text-xs flex items-center justify-between cursor-pointer ${
                  lm.id === selected.id
                    ? 'bg-[#EED9A4] border-[#8C5808] font-extrabold text-[#3A2414]'
                    : 'bg-[#FFFAF0] border-[#C9A063]/60 text-[#3A2414]'
                }`}
              >
                <span className="truncate">{lm.name}</span>
                {lm.recommendedLevel && <span className="text-[10px] text-[#8C5808] shrink-0">Lv.{lm.recommendedLevel}</span>}
              </button>
            ))}
          </div>
        </div>
      </div>
    </ModalShell>
  );
};

interface BossRaidPanelProps {
  save: PlayerSave;
  activeBoss: ActiveRaidBoss | null;
  onClose: () => void;
  onSummon: (bossId: RaidBossDef['id']) => void;
  onClaimReward: () => void;
}

export const BossRaidPanel: React.FC<BossRaidPanelProps> = ({
  save,
  activeBoss,
  onClose,
  onSummon,
  onClaimReward,
}) => {
  return (
    <ModalShell title="Arena Boss Raid Lembah Agung" subtitle="Panggil Boss raksasa dan bertarung bersama sekutu desa (Ksatria Arya & Penyihir Selene)!" onClose={onClose}>
      {activeBoss && (
        <div className="mb-4 p-4 rounded-2xl bg-[#F3E4C1] border-2 border-[#C93838]">
          <div className="flex items-center justify-between gap-2">
            <div>
              <div className="text-[11px] font-extrabold text-[#C93838] uppercase">Pertempuran Raid Aktif</div>
              <div className="font-display text-base font-extrabold text-[#3A2414]">
                {RAID_BOSSES.find((b) => b.id === activeBoss.defId)?.name}
              </div>
            </div>
            {activeBoss.defeated && !activeBoss.rewardClaimed && (
              <button
                onClick={onClaimReward}
                className="px-4 py-2 rounded-xl bg-[#1F8A52] text-white text-xs font-extrabold shadow cursor-pointer"
              >
                Klaim Hadiah Raid!
              </button>
            )}
          </div>
          <div className="mt-2 grid grid-cols-3 gap-2 text-xs">
            <div className="p-2 rounded-lg bg-[#FFFAF0] border border-[#C9A063]/60">
              <div className="text-[10px] text-[#6B4D33]">{save.displayName} (Kamu)</div>
              <div className="font-extrabold text-[#8C5808]">{activeBoss.damageDealtByPlayer.toLocaleString('id-ID')} DMG</div>
            </div>
            {activeBoss.allies.map((ally) => (
              <div key={ally.name} className="p-2 rounded-lg bg-[#FFFAF0] border border-[#C9A063]/60">
                <div className="text-[10px] text-[#6B4D33]">{ally.name}</div>
                <div className="font-extrabold text-[#167B9E]">{ally.damage.toLocaleString('id-ID')} DMG</div>
              </div>
            ))}
          </div>
        </div>
      )}

      <div className="grid grid-cols-1 md:grid-cols-3 gap-3">
        {RAID_BOSSES.map((boss) => (
          <div key={boss.id} className="p-4 rounded-2xl bg-[#FFFAF0] border-2 border-[#C9A063] flex flex-col justify-between gap-3">
            <div>
              <span
                className="inline-block px-2 py-0.5 rounded text-[10px] font-extrabold text-white mb-1.5"
                style={{ backgroundColor: boss.accentHex }}
              >
                TIER {boss.tier} • Rec Lv.{boss.recommendedLevel}+
              </span>
              <h3 className="font-display font-extrabold text-base text-[#3A2414]">{boss.name}</h3>
              <p className="text-xs text-[#6B4D33] mt-1">{boss.description}</p>
              <div className="mt-2.5 space-y-1 text-[11px] font-bold text-[#3A2414]">
                <div className="flex items-center gap-1.5"><ShieldAlert className="w-3.5 h-3.5 text-[#C93838]" /> HP: {boss.maxHp.toLocaleString('id-ID')}</div>
                <div className="flex items-center gap-1.5"><Swords className="w-3.5 h-3.5 text-[#B87B14]" /> Hadiah: {boss.goldReward.toLocaleString('id-ID')}G + {boss.xpReward} XP</div>
                <div className="text-[#1F8A52]">Drop: 2x {ITEM_BY_ID[boss.relicDropId]?.name} + 4 Kristal</div>
              </div>
            </div>
            <button
              onClick={() => onSummon(boss.id)}
              className="w-full py-2 rounded-xl bg-gradient-to-r from-[#C93838] to-[#962121] text-white font-extrabold text-xs shadow cursor-pointer"
            >
              Panggil &amp; Teleport ke Arena
            </button>
          </div>
        ))}
      </div>
    </ModalShell>
  );
};

interface QuestsPanelProps {
  save: PlayerSave;
  onClose: () => void;
  onClaimQuest: (questId: string) => void;
  onClaimLogin: (day: number) => void;
}

export const QuestsPanel: React.FC<QuestsPanelProps> = ({
  save,
  onClose,
  onClaimQuest,
  onClaimLogin,
}) => {
  const [tab, setTab] = useState<'DAILY' | 'WEEKLY' | 'LOGIN'>('DAILY');
  const filtered = QUESTS.filter((q) => (tab === 'WEEKLY' ? q.isWeekly : !q.isWeekly));

  return (
    <ModalShell title="Papan Misi & Hadiah Harian" subtitle={`Total Monster Dikalahkan: ${save.monstersDefeated} • Boss Raid: ${save.bossesDefeated}`} onClose={onClose}>
      <div className="flex gap-2 mb-4">
        {([
          ['DAILY', 'Misi Harian'],
          ['WEEKLY', 'Misi Mingguan'],
          ['LOGIN', `Login Harian (Hari ${save.loginStreak}/7)`],
        ] as const).map(([k, lbl]) => (
          <button
            key={k}
            onClick={() => setTab(k)}
            className={`px-3.5 py-2 rounded-xl text-xs font-extrabold cursor-pointer ${
              tab === k ? 'bg-[#B87B14] text-white' : 'bg-[#F3E4C1] text-[#3A2414] border border-[#C9A063]'
            }`}
          >
            {lbl}
          </button>
        ))}
      </div>

      {tab === 'LOGIN' ? (
        <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-2.5">
          {DAILY_LOGIN_REWARDS.map((r) => {
            const claimed = save.claimedLoginDays.includes(r.day);
            const unlocked = r.day <= save.loginStreak;
            return (
              <div
                key={r.day}
                className={`p-3 rounded-xl border-2 flex flex-col justify-between gap-2 ${
                  claimed ? 'bg-[#D7EEDC]/70 border-[#1F8A52]' : unlocked ? 'bg-[#FFFAF0] border-[#B87B14]' : 'bg-[#F3E4C1]/60 border-[#C9A063]/60 opacity-75'
                }`}
              >
                <div className="flex items-center justify-between">
                  <span className="font-display font-bold text-xs text-[#3A2414] flex items-center gap-1">
                    <Calendar className="w-3.5 h-3.5 text-[#B87B14]" /> Hari {r.day}
                  </span>
                  {claimed && <CheckCircle2 className="w-4 h-4 text-[#1F8A52]" />}
                </div>
                <div className="flex items-center gap-2">
                  <img src={getItemIconUrl(r.itemId)} alt="" className="w-9 h-9 object-contain" />
                  <span className="text-[11px] font-bold text-[#3A2414]">{r.label}</span>
                </div>
                <button
                  onClick={() => onClaimLogin(r.day)}
                  disabled={!unlocked || claimed}
                  className={`w-full py-1.5 rounded-lg text-xs font-extrabold cursor-pointer ${
                    claimed
                      ? 'bg-[#1F8A52]/20 text-[#146339] cursor-default'
                      : unlocked
                      ? 'bg-[#1F8A52] text-white'
                      : 'bg-[#E9D7AD] text-[#8F6F50] cursor-not-allowed'
                  }`}
                >
                  {claimed ? 'Sudah Diklaim' : unlocked ? 'Klaim Hadiah' : 'Terkunci'}
                </button>
              </div>
            );
          })}
        </div>
      ) : (
        <div className="space-y-2.5">
          {filtered.map((q) => {
            const prog = Math.min(q.targetCount, save.questProgress[q.targetKey] ?? 0);
            const done = prog >= q.targetCount;
            const claimed = save.claimedQuests.includes(q.id);
            return (
              <div key={q.id} className="p-3.5 rounded-xl bg-[#FFFAF0] border border-[#C9A063] flex flex-col sm:flex-row sm:items-center justify-between gap-3">
                <div className="flex-1">
                  <div className="font-bold text-sm text-[#3A2414]">{q.title}</div>
                  <p className="text-xs text-[#6B4D33]">{q.description}</p>
                  <div className="mt-1.5 flex items-center gap-2">
                    <div className="w-36 h-2 rounded-full bg-[#3A2414]/15 overflow-hidden">
                      <div className="h-full bg-[#1F8A52]" style={{ width: `${(prog / q.targetCount) * 100}%` }} />
                    </div>
                    <span className="text-[11px] font-extrabold text-[#3A2414]">
                      {prog}/{q.targetCount}
                    </span>
                    <span className="text-[11px] font-bold text-[#8C5808]">
                      +{q.goldReward}G • +{q.xpReward}XP
                      {q.rewardItemId ? ` • ${q.rewardItemQty}x ${ITEM_BY_ID[q.rewardItemId]?.name}` : ''}
                    </span>
                  </div>
                </div>
                <button
                  onClick={() => onClaimQuest(q.id)}
                  disabled={!done || claimed}
                  className={`px-4 py-2 rounded-xl text-xs font-extrabold shrink-0 cursor-pointer ${
                    claimed
                      ? 'bg-[#D7EEDC] text-[#146339] cursor-default'
                      : done
                      ? 'bg-[#1F8A52] text-white shadow'
                      : 'bg-[#E9D7AD] text-[#8F6F50] cursor-not-allowed'
                  }`}
                >
                  {claimed ? 'Selesai' : done ? 'Klaim Hadiah' : 'Berjalan'}
                </button>
              </div>
            );
          })}
        </div>
      )}
    </ModalShell>
  );
};

interface WardrobePanelProps {
  save: PlayerSave;
  onClose: () => void;
  onSelectTier: (tier: number) => void;
  onBuyOrEquipCosmetic: (id: string) => void;
}

export const WardrobePanel: React.FC<WardrobePanelProps> = ({
  save,
  onClose,
  onSelectTier,
  onBuyOrEquipCosmetic,
}) => {
  return (
    <ModalShell title="Lemari Kostum & Evolusi Karakter" subtitle={`Emas: ${save.gold.toLocaleString('id-ID')}G • Level ${save.level}`} onClose={onClose}>
      <div className="space-y-5">
        <div>
          <h3 className="font-display text-sm font-extrabold text-[#3A2414] mb-2 flex items-center gap-1.5">
            <Crown className="w-4 h-4 text-[#B87B14]" /> Evolusi Penampilan Karakter (Tier 1–5)
          </h3>
          <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-5 gap-2">
            {CHARACTER_TIERS.map((t) => {
              const active = save.appearance.characterTier === t.tier;
              const unlocked = save.level >= t.unlockLevel;
              return (
                <button
                  key={t.tier}
                  onClick={() => onSelectTier(t.tier)}
                  className={`p-2.5 rounded-xl border-2 text-left transition-all cursor-pointer ${
                    active
                      ? 'bg-[#EED9A4] border-[#8C5808]'
                      : unlocked
                      ? 'bg-[#FFFAF0] border-[#C9A063] hover:border-[#B87B14]'
                      : 'bg-[#F3E4C1]/60 border-[#C9A063]/50 opacity-70'
                  }`}
                >
                  <div className="font-display font-extrabold text-xs text-[#3A2414]">Tier {t.tier}</div>
                  <div className="text-[10px] text-[#6B4D33] mt-0.5 line-clamp-2">{t.name.split('—')[1] ?? t.name}</div>
                  <div className="mt-2 text-[10px] font-extrabold text-[#8C5808]">
                    {active ? 'Dipakai' : !unlocked ? `Buka Lv.${t.unlockLevel}` : t.goldCost === 0 ? 'Gratis' : `${t.goldCost.toLocaleString('id-ID')}G`}
                  </div>
                </button>
              );
            })}
          </div>
        </div>

        <div>
          <h3 className="font-display text-sm font-extrabold text-[#3A2414] mb-2 flex items-center gap-1.5">
            <Sparkles className="w-4 h-4 text-[#7042C4]" /> Aksesori, Topi, Jubah &amp; Aura
          </h3>
          <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-2.5">
            {COSMETIC_CATALOG.map((c) => {
              const owned = save.ownedCosmetics.includes(c.id);
              const equipped =
                save.appearance.outfitId === c.id ||
                save.appearance.hatId === c.id ||
                save.appearance.capeId === c.id ||
                save.appearance.auraId === c.id;
              return (
                <div key={c.id} className="p-3 rounded-xl bg-[#FFFAF0] border border-[#C9A063] flex flex-col justify-between gap-2">
                  <div className="flex items-center gap-2">
                    <span className="w-5 h-5 rounded-full border border-[#3A2414]/30 shrink-0" style={{ backgroundColor: c.accentHex }} />
                    <div>
                      <div className="font-bold text-xs text-[#3A2414]">{c.name}</div>
                      <div className="text-[10px] text-[#6B4D33]">{c.description}</div>
                    </div>
                  </div>
                  <button
                    onClick={() => onBuyOrEquipCosmetic(c.id)}
                    className={`w-full py-1.5 rounded-lg text-xs font-extrabold cursor-pointer ${
                      equipped ? 'bg-[#1F8A52] text-white' : owned ? 'bg-[#7042C4] text-white' : 'bg-[#B87B14] text-white'
                    }`}
                  >
                    {equipped ? 'Sedang Dipakai' : owned ? 'Pakai' : `Beli (${c.cost.toLocaleString('id-ID')}G)`}
                  </button>
                </div>
              );
            })}
          </div>
        </div>
      </div>
    </ModalShell>
  );
};

interface ChristmasExchangePanelProps {
  save: PlayerSave;
  onClose: () => void;
  onExchange: (weaponId: 'sword_christmas' | 'staff_christmas') => void;
}

export const ChristmasExchangePanel: React.FC<ChristmasExchangePanelProps> = ({
  save,
  onClose,
  onExchange,
}) => {
  const gifts = save.inventory.christmas_gift ?? 0;
  return (
    <ModalShell
      title="Penukaran Kado Santa Claus"
      subtitle={`Event Natal aktif (${CHRISTMAS_EVENT.daysRemaining()} hari lagi) • Kado Natal milikmu: ${gifts}/${CHRISTMAS_EVENT.exchangeCost}`}
      onClose={onClose}
      maxWidthClass="max-w-2xl"
    >
      <div className="p-3.5 rounded-xl bg-[#C93838]/10 border border-[#C93838]/40 text-xs text-[#3A2414] mb-4 flex items-center gap-3">
        <img src="/assets/ico_christmas_gift.webp" alt="Kado" className="w-12 h-12 object-contain" />
        <div>
          <b>Cara Mendapatkan Kado Natal:</b> Kalahkan monster di seluruh benua (+2 Kado) atau kejar{' '}
          <b>Goblin Pembawa Kado</b> di pinggiran Alun-Alun Desa (+12 Kado)!
        </div>
      </div>

      <div className="grid grid-cols-1 sm:grid-cols-2 gap-3">
        {([
          ['sword_christmas', 'Pedang Kristal Natal Legendaris', '+420 ATK • +90 MAG • Elemen Es'],
          ['staff_christmas', 'Tongkat Bintang Natal Legendaris', '+110 ATK • +460 MAG • Elemen Suci'],
        ] as const).map(([id, name, stat]) => (
          <div key={id} className="p-4 rounded-2xl bg-[#FFFAF0] border-2 border-[#C93838]/60 flex flex-col items-center text-center gap-2.5">
            <img src={getItemIconUrl(id)} alt={name} className="w-20 h-20 object-contain drop-shadow" />
            <div className="font-display font-extrabold text-sm text-[#3A2414]">{name}</div>
            <div className="text-xs font-bold text-[#1F8A52]">{stat}</div>
            <button
              onClick={() => onExchange(id)}
              disabled={gifts < CHRISTMAS_EVENT.exchangeCost}
              className={`w-full py-2 rounded-xl text-xs font-extrabold inline-flex items-center justify-center gap-1.5 cursor-pointer ${
                gifts >= CHRISTMAS_EVENT.exchangeCost
                  ? 'bg-[#C93838] text-white shadow'
                  : 'bg-[#E9D7AD] text-[#8F6F50] cursor-not-allowed'
              }`}
            >
              <Gift className="w-4 h-4" /> Tukar {CHRISTMAS_EVENT.exchangeCost} Kado
            </button>
          </div>
        ))}
      </div>
    </ModalShell>
  );
};
