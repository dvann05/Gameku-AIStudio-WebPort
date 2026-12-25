import React, { useState } from 'react';
import { Check, Coins, Flame, Hammer, Home, Lock, Package, Sparkles, Sword, Wrench } from 'lucide-react';
import { TELEPORT_FX_TIERS } from '../../data/combatCatalog';
import {
  COOKING_RECIPES,
  CROPS,
  FURNITURE_ITEMS,
  getToolUpgradeCost,
  HOUSE_TIERS,
  ITEM_BY_ID,
  LIVESTOCK_CATALOG,
  STONE_WORKSHOP_RECIPES,
  STRUCTURES,
  WEAPON_RECIPES,
  WOOD_WORKSHOP_RECIPES,
} from '../../data/gameCatalog';
import { getItemIconUrl } from '../../data/itemIcons';
import type { AnimalSpecies, PlayerSave, RoomKind, StructureType } from '../../data/types';
import { ESTATE_UNLOCK_GOLD, ESTATE_UNLOCK_LEVEL } from '../../game/useGameEngine';
import { ModalShell } from './ModalShell';

interface InventoryPanelProps {
  save: PlayerSave;
  room: RoomKind;
  onClose: () => void;
  onConsume: (itemId: string) => void;
  onSell: (itemId: string, qty: number) => void;
  onEquipWeapon: (weaponId: string) => void;
  onSelectSeed: (seedId: string) => void;
  onStartPlacement: (kind: 'ESTATE_ITEM' | 'STRUCTURE' | 'FURNITURE', itemId: string) => void;
  onStartCook: (recipeId: string) => void;
  onCollectCook: (jobId: string) => void;
}

export const InventoryPanel: React.FC<InventoryPanelProps> = ({
  save,
  room,
  onClose,
  onConsume,
  onSell,
  onEquipWeapon,
  onStartPlacement,
  onStartCook,
  onCollectCook,
}) => {
  const [tab, setTab] = useState<'BAG' | 'COOK'>('BAG');
  const [filter, setFilter] = useState<'ALL' | 'WEAPON' | 'FOOD' | 'SEED' | 'ESTATE' | 'RESOURCE'>('ALL');

  const entries = Object.entries(save.inventory)
    .filter(([, qty]) => qty > 0)
    .map(([id, qty]) => ({ id, qty, def: ITEM_BY_ID[id] }))
    .filter((e) => Boolean(e.def))
    .filter((e) => {
      if (filter === 'ALL') return true;
      if (filter === 'ESTATE') return e.def.category === 'ESTATE_ITEM' || e.def.category === 'FURNITURE';
      if (filter === 'FOOD') return e.def.category === 'FOOD' || e.def.category === 'FISH' || e.def.category === 'CROP' || e.def.category === 'ANIMAL_PRODUCT';
      if (filter === 'RESOURCE') return e.def.category === 'RESOURCE' || e.def.category === 'LOOT';
      return e.def.category === filter;
    });

  return (
    <ModalShell title="Tas & Dapur Petualang" subtitle={`Emas: ${save.gold.toLocaleString('id-ID')}G`} onClose={onClose}>
      <div className="flex gap-2 mb-4">
        <button
          onClick={() => setTab('BAG')}
          className={`px-4 py-2 rounded-xl font-bold text-xs cursor-pointer ${
            tab === 'BAG' ? 'bg-[#B87B14] text-white' : 'bg-[#F3E4C1] text-[#3A2414] border border-[#C9A063]'
          }`}
        >
          <Package className="w-3.5 h-3.5 inline mr-1" /> Isi Tas ({entries.length})
        </button>
        <button
          onClick={() => setTab('COOK')}
          className={`px-4 py-2 rounded-xl font-bold text-xs cursor-pointer ${
            tab === 'COOK' ? 'bg-[#1F8A52] text-white' : 'bg-[#F3E4C1] text-[#3A2414] border border-[#C9A063]'
          }`}
        >
          <Flame className="w-3.5 h-3.5 inline mr-1" /> Dapur Masak ({save.cookingJobs.length})
        </button>
      </div>

      {tab === 'BAG' ? (
        <>
          <div className="flex flex-wrap gap-1.5 mb-3">
            {([
              ['ALL', 'Semua'],
              ['WEAPON', 'Senjata'],
              ['FOOD', 'Makanan/Panen'],
              ['SEED', 'Benih'],
              ['ESTATE', 'Lahan/Furnitur'],
              ['RESOURCE', 'Bahan/Loot'],
            ] as const).map(([k, lbl]) => (
              <button
                key={k}
                onClick={() => setFilter(k)}
                className={`px-2.5 py-1 rounded-lg text-[11px] font-bold cursor-pointer ${
                  filter === k ? 'bg-[#3A2414] text-[#FCEBBF]' : 'bg-[#EED9A4]/70 text-[#3A2414]'
                }`}
              >
                {lbl}
              </button>
            ))}
          </div>

          {entries.length === 0 ? (
            <div className="text-center py-10 text-sm text-[#6B4D33]">Belum ada item pada kategori ini.</div>
          ) : (
            <div className="grid grid-cols-1 sm:grid-cols-2 gap-2.5">
              {entries.map(({ id, qty, def }) => {
                const isEquipped = save.equippedWeaponId === id;
                const canEat = Boolean(def.hpRestore || def.mpRestore || def.energyRestore);
                return (
                  <div
                    key={id}
                    className={`p-3 rounded-xl border flex items-center gap-3 ${
                      isEquipped ? 'bg-[#EED9A4] border-[#8C5808]' : 'bg-[#FFFAF0] border-[#C9A063]/70'
                    }`}
                  >
                    <img src={getItemIconUrl(id)} alt={def.name} className="w-11 h-11 object-contain shrink-0" />
                    <div className="flex-1 min-w-0">
                      <div className="flex items-center justify-between gap-1">
                        <span className="font-bold text-xs text-[#3A2414] truncate">{def.name}</span>
                        <span className="text-xs font-extrabold text-[#8C5808]">x{qty}</span>
                      </div>
                      <p className="text-[10px] text-[#6B4D33] line-clamp-1">{def.description}</p>
                      <div className="mt-1.5 flex flex-wrap gap-1.5">
                        {def.category === 'WEAPON' && (
                          <button
                            onClick={() => onEquipWeapon(id)}
                            disabled={isEquipped}
                            className={`px-2.5 py-0.5 rounded-md text-[10px] font-extrabold cursor-pointer ${
                              isEquipped ? 'bg-[#1F8A52] text-white' : 'bg-[#B87B14] text-white'
                            }`}
                          >
                            {isEquipped ? 'Dipakai' : 'Pakai'}
                          </button>
                        )}
                        {canEat && (
                          <button
                            onClick={() => onConsume(id)}
                            className="px-2.5 py-0.5 rounded-md bg-[#1F8A52] text-white text-[10px] font-extrabold cursor-pointer"
                          >
                            Konsumsi
                          </button>
                        )}
                        {def.category === 'ESTATE_ITEM' && (
                          <button
                            onClick={() => onStartPlacement('ESTATE_ITEM', id)}
                            className="px-2.5 py-0.5 rounded-md bg-[#167B9E] text-white text-[10px] font-extrabold cursor-pointer"
                          >
                            {room === 'ESTATE' ? 'Pasang di Lahan' : 'Pasang (Wilayahku)'}
                          </button>
                        )}
                        {def.category === 'FURNITURE' && (
                          <button
                            onClick={() => onStartPlacement('FURNITURE', id)}
                            className="px-2.5 py-0.5 rounded-md bg-[#7042C4] text-white text-[10px] font-extrabold cursor-pointer"
                          >
                            {room === 'HOUSE_INTERIOR' ? 'Pasang di Rumah' : 'Pasang (Dalam Rumah)'}
                          </button>
                        )}
                        {!isEquipped && (
                          <button
                            onClick={() => onSell(id, 1)}
                            className="px-2 py-0.5 rounded-md bg-[#F3E4C1] border border-[#C9A063] text-[#6B4D33] text-[10px] font-bold cursor-pointer"
                          >
                            Jual 1 ({def.sellPrice}G)
                          </button>
                        )}
                      </div>
                    </div>
                  </div>
                );
              })}
            </div>
          )}
        </>
      ) : (
        <div className="space-y-4">
          {save.cookingJobs.length > 0 && (
            <div className="p-3 rounded-xl bg-[#EED9A4]/70 border border-[#C9A063] space-y-2">
              <div className="text-xs font-extrabold text-[#3A2414]">Antrean Memasak</div>
              {save.cookingJobs.map((job) => {
                const rem = Math.max(0, Math.ceil((job.finishAtMs - Date.now()) / 1000));
                const ready = rem <= 0;
                return (
                  <div key={job.id} className="flex items-center justify-between bg-[#FFFAF0] p-2 rounded-lg border border-[#C9A063]/60">
                    <div className="flex items-center gap-2">
                      <img src={getItemIconUrl(job.outputItemId)} alt="" className="w-8 h-8 object-contain" />
                      <span className="text-xs font-bold text-[#3A2414]">
                        {job.outputQty}x {ITEM_BY_ID[job.outputItemId]?.name}
                      </span>
                    </div>
                    {ready ? (
                      <button
                        onClick={() => onCollectCook(job.id)}
                        className="px-3 py-1 rounded-lg bg-[#1F8A52] text-white text-xs font-extrabold cursor-pointer"
                      >
                        Ambil!
                      </button>
                    ) : (
                      <span className="text-xs font-bold text-[#8C5808]">{rem} dtk</span>
                    )}
                  </div>
                );
              })}
            </div>
          )}

          <div className="grid grid-cols-1 sm:grid-cols-2 gap-2.5">
            {COOKING_RECIPES.map((rec) => {
              const canCook = Object.entries(rec.ingredients).every(([k, n]) => (save.inventory[k] ?? 0) >= n);
              return (
                <div key={rec.id} className="p-3 rounded-xl bg-[#FFFAF0] border border-[#C9A063]/80 flex flex-col justify-between gap-2">
                  <div className="flex items-center gap-2.5">
                    <img src={getItemIconUrl(rec.outputItemId)} alt={rec.name} className="w-11 h-11 object-contain" />
                    <div>
                      <div className="font-bold text-xs text-[#3A2414]">{rec.name} (x{rec.outputQty})</div>
                      <div className="text-[10px] text-[#6B4D33]">{rec.description}</div>
                    </div>
                  </div>
                  <div className="flex flex-wrap gap-1.5 text-[10px] font-bold">
                    {Object.entries(rec.ingredients).map(([ing, n]) => {
                      const have = save.inventory[ing] ?? 0;
                      return (
                        <span
                          key={ing}
                          className={`px-2 py-0.5 rounded ${have >= n ? 'bg-[#D7EEDC] text-[#146339]' : 'bg-[#FDE2E2] text-[#C93838]'}`}
                        >
                          {ITEM_BY_ID[ing]?.name ?? ing} {have}/{n}
                        </span>
                      );
                    })}
                  </div>
                  <button
                    onClick={() => onStartCook(rec.id)}
                    disabled={!canCook}
                    className={`w-full py-1.5 rounded-lg text-xs font-extrabold cursor-pointer ${
                      canCook ? 'bg-[#1F8A52] text-white' : 'bg-[#E9D7AD] text-[#8F6F50] cursor-not-allowed'
                    }`}
                  >
                    Masak ({rec.durationSeconds} dtk)
                  </button>
                </div>
              );
            })}
          </div>
        </div>
      )}
    </ModalShell>
  );
};

interface BuildPanelProps {
  save: PlayerSave;
  room: RoomKind;
  onClose: () => void;
  onUpgradeHouse: () => void;
  onUpgradeTool: (tool: 'axeLevel' | 'pickaxeLevel' | 'rodLevel' | 'swordLevel') => void;
  onStartPlaceStructure: (type: StructureType) => void;
  onEnterEstate: () => void;
}

export const BuildPanel: React.FC<BuildPanelProps> = ({
  save,
  room,
  onClose,
  onUpgradeHouse,
  onUpgradeTool,
  onStartPlaceStructure,
  onEnterEstate,
}) => {
  const [tab, setTab] = useState<'HOUSE' | 'STRUCT' | 'TOOLS'>('HOUSE');
  const curTier = HOUSE_TIERS[Math.min(HOUSE_TIERS.length - 1, save.houseLevel - 1)];
  const nextTier = HOUSE_TIERS[save.houseLevel] ?? null;
  const totalWood = (save.inventory.wood_pine ?? 0) + (save.inventory.wood_oak ?? 0) + (save.inventory.plank_pine ?? 0) * 2;

  return (
    <ModalShell title="Pembangunan & Upgrade Alat" subtitle="Tingkatkan rumah, bangun struktur Wilayahku, dan tempa peralatan" onClose={onClose}>
      <div className="flex gap-2 mb-4">
        {([
          ['HOUSE', 'Rumah Lv.1–12', Home],
          ['STRUCT', 'Struktur Lahan', Hammer],
          ['TOOLS', 'Upgrade Alat', Wrench],
        ] as const).map(([id, label, Icon]) => (
          <button
            key={id}
            onClick={() => setTab(id)}
            className={`px-3.5 py-2 rounded-xl text-xs font-bold inline-flex items-center gap-1.5 cursor-pointer ${
              tab === id ? 'bg-[#B87B14] text-white' : 'bg-[#F3E4C1] text-[#3A2414] border border-[#C9A063]'
            }`}
          >
            <Icon className="w-3.5 h-3.5" /> {label}
          </button>
        ))}
      </div>

      {tab === 'HOUSE' && (
        <div className="space-y-4">
          <div className="p-4 rounded-2xl bg-[#FFFAF0] border-2 border-[#C9A063] flex flex-col sm:flex-row items-center gap-4">
            <img
              src={`/assets/spr_house_lv${Math.min(12, save.houseLevel)}.webp`}
              alt={curTier.name}
              className="w-32 h-32 object-contain"
            />
            <div className="flex-1">
              <span className="text-[11px] font-extrabold uppercase tracking-wider text-[#8C5808]">Rumah Saat Ini • Lv.{save.houseLevel}/12</span>
              <h3 className="font-display text-lg font-extrabold text-[#3A2414]">{curTier.name}</h3>
              <p className="text-xs text-[#6B4D33] mt-0.5">{curTier.description}</p>
              <div className="mt-2 flex flex-wrap gap-2 text-[11px] font-bold">
                <span className="px-2 py-0.5 rounded bg-[#EED9A4] text-[#3A2414]">Power +{curTier.powerBonus}</span>
                <span className="px-2 py-0.5 rounded bg-[#D7EEDC] text-[#146339]">Maks {curTier.maxPlots} Ladang</span>
                <span className="px-2 py-0.5 rounded bg-[#D7EEDC] text-[#146339]">Maks {curTier.maxAnimals} Ternak</span>
              </div>
            </div>
          </div>

          {nextTier ? (
            <div className="p-4 rounded-2xl bg-[#F3E4C1]/80 border border-[#C9A063]">
              <div className="flex items-center justify-between">
                <div>
                  <div className="text-xs font-extrabold text-[#8C5808]">Upgrade Berikutnya → Lv.{nextTier.level}</div>
                  <div className="font-display text-base font-bold text-[#3A2414]">{nextTier.name}</div>
                </div>
                <button
                  onClick={onUpgradeHouse}
                  className="px-4 py-2 rounded-xl bg-gradient-to-r from-[#1F8A52] to-[#146339] text-white text-xs font-extrabold shadow cursor-pointer"
                >
                  Upgrade Rumah
                </button>
              </div>
              <div className="mt-3 grid grid-cols-2 sm:grid-cols-4 gap-2 text-xs font-bold">
                <div className="p-2 rounded-lg bg-[#FFFAF0]">Emas: {save.gold}/{nextTier.goldCost}G</div>
                <div className="p-2 rounded-lg bg-[#FFFAF0]">Kayu: {totalWood}/{nextTier.woodCost}</div>
                <div className="p-2 rounded-lg bg-[#FFFAF0]">Batu: {save.inventory.stone ?? 0}/{nextTier.stoneCost}</div>
                <div className="p-2 rounded-lg bg-[#FFFAF0]">Besi: {save.inventory.iron_ingot ?? 0}/{nextTier.ironCost}</div>
              </div>
            </div>
          ) : (
            <div className="p-4 rounded-xl bg-[#D7EEDC] text-[#146339] font-bold text-sm text-center">
              Rumahmu telah mencapai tingkatan legendaris tertinggi (Lv.12)!
            </div>
          )}
        </div>
      )}

      {tab === 'STRUCT' && (
        <div className="space-y-3">
          {room !== 'ESTATE' && (
            <div className="p-3 rounded-xl bg-[#EED9A4] border border-[#B87B14] flex items-center justify-between">
              <span className="text-xs font-bold text-[#3A2414]">Struktur dipasang di dalam Wilayahku (Lahan Pribadi).</span>
              <button
                onClick={() => {
                  onClose();
                  onEnterEstate();
                }}
                className="px-3 py-1.5 rounded-lg bg-[#1F8A52] text-white text-xs font-extrabold cursor-pointer"
              >
                Ke Wilayahku
              </button>
            </div>
          )}
          <div className="grid grid-cols-1 sm:grid-cols-2 gap-3">
            {STRUCTURES.map((st) => (
              <div key={st.id} className="p-3 rounded-xl bg-[#FFFAF0] border border-[#C9A063] flex flex-col justify-between gap-2">
                <div>
                  <div className="font-display font-bold text-sm text-[#3A2414]">{st.name}</div>
                  <p className="text-[11px] text-[#6B4D33] mt-0.5">{st.description}</p>
                  <div className="mt-1.5 text-[10px] font-extrabold text-[#1F8A52]">
                    +{st.powerBonus} Power • +{st.passiveGoldPerMin}G/menit
                  </div>
                </div>
                <div className="text-[10px] font-bold text-[#6B4D33]">
                  Biaya: {st.goldCost}G • Kayu {st.woodCost} • Batu {st.stoneCost} • Besi {st.ironCost}
                </div>
                <button
                  onClick={() => onStartPlaceStructure(st.id)}
                  className="w-full py-1.5 rounded-lg bg-[#B87B14] text-white text-xs font-extrabold cursor-pointer"
                >
                  Bangun &amp; Pasang
                </button>
              </div>
            ))}
          </div>
        </div>
      )}

      {tab === 'TOOLS' && (
        <div className="grid grid-cols-1 sm:grid-cols-2 gap-3">
          {([
            ['axeLevel', 'Kapak Rimba', 'Mempercepat penebangan pohon & hasil kayu.'],
            ['pickaxeLevel', 'Beliung Tambang', 'Mempercepat penambangan bijih & kristal.'],
            ['rodLevel', 'Pancing Danau', 'Memperlebar zona hijau & peluang Ikan Koi Emas.'],
            ['swordLevel', 'Penguasaan Senjata', 'Meningkatkan serangan dasar Pedang & Tongkat.'],
          ] as const).map(([key, name, desc]) => {
            const lvl = save[key];
            const cost = getToolUpgradeCost(lvl);
            return (
              <div key={key} className="p-3.5 rounded-xl bg-[#FFFAF0] border border-[#C9A063] flex flex-col justify-between gap-2">
                <div>
                  <div className="flex items-center justify-between">
                    <span className="font-display font-bold text-sm text-[#3A2414]">{name}</span>
                    <span className="px-2 py-0.5 rounded bg-[#EED9A4] text-[#8C5808] text-xs font-extrabold">Lv.{lvl}/10</span>
                  </div>
                  <p className="text-[11px] text-[#6B4D33] mt-1">{desc}</p>
                </div>
                {lvl < 10 ? (
                  <>
                    <div className="text-[10px] font-bold text-[#6B4D33]">
                      Upgrade: {cost.gold}G • Kayu {cost.wood} • Batu {cost.stone}
                      {cost.iron > 0 ? ` • Besi ${cost.iron}` : ''}
                    </div>
                    <button
                      onClick={() => onUpgradeTool(key)}
                      className="w-full py-1.5 rounded-lg bg-[#1F8A52] text-white text-xs font-extrabold cursor-pointer"
                    >
                      Tingkatkan ke Lv.{lvl + 1}
                    </button>
                  </>
                ) : (
                  <div className="text-xs font-extrabold text-[#1F8A52] text-center py-1">Maksimal!</div>
                )}
              </div>
            );
          })}
        </div>
      )}
    </ModalShell>
  );
};

interface KioskShopPanelProps {
  mode: 'KIOSK_WEAPON' | 'KIOSK_SEED' | 'KIOSK_MAGIC';
  save: PlayerSave;
  onClose: () => void;
  onBuyItem: (itemId: string, qty: number) => void;
  onForgeWeapon: (weaponId: string) => void;
  onBuyTeleportFx: (tier: number) => void;
}

export const KioskShopPanel: React.FC<KioskShopPanelProps> = ({
  mode,
  save,
  onClose,
  onBuyItem,
  onForgeWeapon,
  onBuyTeleportFx,
}) => {
  const [weaponTab, setWeaponTab] = useState<'sword' | 'staff'>(
    save.appearance.gender === 'mage' ? 'staff' : 'sword'
  );

  if (mode === 'KIOSK_WEAPON') {
    const list = WEAPON_RECIPES.filter((w) => w.weaponType === weaponTab && !w.weaponItemId.includes('christmas'));
    return (
      <ModalShell title="Bengkel Senjata Pandai Besi Raka" subtitle={`Emas: ${save.gold.toLocaleString('id-ID')}G • Tempa 60 senjata Tier 1–30`} onClose={onClose}>
        <div className="flex gap-2 mb-3">
          <button
            onClick={() => setWeaponTab('sword')}
            className={`px-4 py-1.5 rounded-xl text-xs font-extrabold cursor-pointer ${
              weaponTab === 'sword' ? 'bg-[#B87B14] text-white' : 'bg-[#F3E4C1] text-[#3A2414]'
            }`}
          >
            <Sword className="w-3.5 h-3.5 inline mr-1" /> 30 Pedang
          </button>
          <button
            onClick={() => setWeaponTab('staff')}
            className={`px-4 py-1.5 rounded-xl text-xs font-extrabold cursor-pointer ${
              weaponTab === 'staff' ? 'bg-[#7042C4] text-white' : 'bg-[#F3E4C1] text-[#3A2414]'
            }`}
          >
            <Sparkles className="w-3.5 h-3.5 inline mr-1" /> 30 Tongkat Sihir
          </button>
        </div>
        <div className="grid grid-cols-1 sm:grid-cols-2 gap-2.5">
          {list.map((w) => {
            const owned = (save.inventory[w.weaponItemId] ?? 0) > 0;
            return (
              <div key={w.weaponItemId} className="p-3 rounded-xl bg-[#FFFAF0] border border-[#C9A063] flex flex-col justify-between gap-2">
                <div className="flex items-center gap-2.5">
                  <img src={getItemIconUrl(w.weaponItemId)} alt={w.name} className="w-11 h-11 object-contain" />
                  <div className="min-w-0">
                    <div className="font-bold text-xs text-[#3A2414] truncate">
                      [T{w.tier}] {w.name}
                    </div>
                    <div className="text-[10px] font-bold text-[#1F8A52]">
                      +{w.attackBonus} ATK • +{w.magicBonus} MAG • +{w.critBonus}% Crit
                    </div>
                  </div>
                </div>
                <div className="flex flex-wrap gap-1 text-[10px] font-bold">
                  <span className="px-1.5 py-0.5 rounded bg-[#EED9A4] text-[#8C5808]">{w.goldCost.toLocaleString('id-ID')}G</span>
                  {Object.entries(w.ingredients).map(([k, n]) => (
                    <span
                      key={k}
                      className={`px-1.5 py-0.5 rounded ${
                        (save.inventory[k] ?? 0) >= n ? 'bg-[#D7EEDC] text-[#146339]' : 'bg-[#FDE2E2] text-[#C93838]'
                      }`}
                    >
                      {ITEM_BY_ID[k]?.name ?? k} {save.inventory[k] ?? 0}/{n}
                    </span>
                  ))}
                </div>
                <button
                  onClick={() => onForgeWeapon(w.weaponItemId)}
                  className="w-full py-1.5 rounded-lg bg-[#B87B14] hover:bg-[#8C5808] text-white text-xs font-extrabold cursor-pointer"
                >
                  {owned ? 'Tempa Lagi' : 'Tempa & Pakai'}
                </button>
              </div>
            );
          })}
        </div>
      </ModalShell>
    );
  }

  if (mode === 'KIOSK_SEED') {
    return (
      <ModalShell title="Kios Benih Saudagar Maya (Stok ∞)" subtitle={`Emas: ${save.gold.toLocaleString('id-ID')}G • 32 Jenis Tanaman Ladang`} onClose={onClose}>
        <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-2.5">
          {CROPS.map((c) => {
            const def = ITEM_BY_ID[c.seedId];
            return (
              <div key={c.id} className="p-2.5 rounded-xl bg-[#FFFAF0] border border-[#C9A063] flex flex-col justify-between gap-2">
                <div className="flex items-center gap-2">
                  <img src={getItemIconUrl(c.seedId)} alt={c.name} className="w-10 h-10 object-contain" />
                  <div className="min-w-0">
                    <div className="font-bold text-xs text-[#3A2414] truncate">{def?.name}</div>
                    <div className="text-[10px] text-[#6B4D33]">
                      {c.growSeconds} dtk • Jual {ITEM_BY_ID[c.harvestId]?.sellPrice}G
                    </div>
                  </div>
                </div>
                <div className="flex gap-1.5">
                  <button
                    onClick={() => onBuyItem(c.seedId, 1)}
                    className="flex-1 py-1 rounded-lg bg-[#1F8A52] text-white text-[11px] font-extrabold cursor-pointer"
                  >
                    +1 ({def?.buyPrice}G)
                  </button>
                  <button
                    onClick={() => onBuyItem(c.seedId, 5)}
                    className="px-2.5 py-1 rounded-lg bg-[#B87B14] text-white text-[11px] font-extrabold cursor-pointer"
                  >
                    x5
                  </button>
                </div>
              </div>
            );
          })}
        </div>
      </ModalShell>
    );
  }

  const potionIds = [
    'health_potion', 'health_potion_mid', 'health_potion_high',
    'mana_potion', 'mana_potion_mid', 'mana_potion_high',
    'bread', 'royal_stew', 'hero_elixir',
  ];

  return (
    <ModalShell title="Kios Ramuan & Portal Aether (Stok ∞)" subtitle={`Emas: ${save.gold.toLocaleString('id-ID')}G`} onClose={onClose}>
      <div className="space-y-5">
        <div>
          <h3 className="font-display text-sm font-extrabold text-[#3A2414] mb-2">Ramuan HP, MP &amp; Makanan</h3>
          <div className="grid grid-cols-1 sm:grid-cols-3 gap-2.5">
            {potionIds.map((id) => {
              const def = ITEM_BY_ID[id];
              if (!def) return null;
              return (
                <div key={id} className="p-2.5 rounded-xl bg-[#FFFAF0] border border-[#C9A063] flex flex-col justify-between gap-2">
                  <div className="flex items-center gap-2">
                    <img src={getItemIconUrl(id)} alt={def.name} className="w-10 h-10 object-contain" />
                    <div className="min-w-0">
                      <div className="font-bold text-xs text-[#3A2414] truncate">{def.name}</div>
                      <div className="text-[10px] text-[#6B4D33] line-clamp-1">{def.description}</div>
                    </div>
                  </div>
                  <div className="flex gap-1.5">
                    <button
                      onClick={() => onBuyItem(id, 1)}
                      className="flex-1 py-1 rounded-lg bg-[#167B9E] text-white text-[11px] font-extrabold cursor-pointer"
                    >
                      Beli ({def.buyPrice}G)
                    </button>
                    <button
                      onClick={() => onBuyItem(id, 5)}
                      className="px-2.5 py-1 rounded-lg bg-[#B87B14] text-white text-[11px] font-extrabold cursor-pointer"
                    >
                      x5
                    </button>
                  </div>
                </div>
              );
            })}
          </div>
        </div>

        <div>
          <h3 className="font-display text-sm font-extrabold text-[#3A2414] mb-2">Efek Portal Teleportasi</h3>
          <div className="grid grid-cols-1 sm:grid-cols-3 gap-2.5">
            {TELEPORT_FX_TIERS.map((fx) => {
              const owned = save.ownedTeleportFxTiers.includes(fx.tier);
              const active = save.appearance.teleportFxTier === fx.tier;
              return (
                <div key={fx.tier} className="p-3 rounded-xl bg-[#FFFAF0] border border-[#C9A063] flex flex-col justify-between gap-2">
                  <div>
                    <div className="font-bold text-xs text-[#3A2414]">{fx.name}</div>
                    <p className="text-[10px] text-[#6B4D33] mt-0.5">{fx.description}</p>
                  </div>
                  <button
                    onClick={() => onBuyTeleportFx(fx.tier)}
                    className={`w-full py-1.5 rounded-lg text-xs font-extrabold cursor-pointer ${
                      active ? 'bg-[#1F8A52] text-white' : owned ? 'bg-[#7042C4] text-white' : 'bg-[#B87B14] text-white'
                    }`}
                  >
                    {active ? 'Sedang Aktif' : owned ? 'Aktifkan' : `Beli (${fx.cost.toLocaleString('id-ID')}G)`}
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

interface WorkshopPanelProps {
  station: 'wood' | 'stone';
  save: PlayerSave;
  onClose: () => void;
  onStartJob: (recipeId: string) => void;
  onCollectJob: (jobId: string) => void;
}

export const WorkshopPanel: React.FC<WorkshopPanelProps> = ({
  station,
  save,
  onClose,
  onStartJob,
  onCollectJob,
}) => {
  const recipes = station === 'wood' ? WOOD_WORKSHOP_RECIPES : STONE_WORKSHOP_RECIPES;
  const jobs = station === 'wood' ? save.woodWorkshopJobs : save.stoneWorkshopJobs;
  const title = station === 'wood' ? 'Pondok Tukang Kayu' : 'Pondok Tukang Batu & Peleburan';

  return (
    <ModalShell title={title} subtitle="Olah bahan mentah menjadi papan, batu bata, dan batang logam mulia" onClose={onClose}>
      {jobs.length > 0 && (
        <div className="mb-4 p-3 rounded-xl bg-[#EED9A4]/75 border border-[#C9A063] space-y-2">
          <div className="text-xs font-extrabold text-[#3A2414]">Sedang Diproses</div>
          {jobs.map((j) => {
            const rem = Math.max(0, Math.ceil((j.finishAtMs - Date.now()) / 1000));
            return (
              <div key={j.id} className="flex items-center justify-between bg-[#FFFAF0] p-2 rounded-lg border border-[#C9A063]/60">
                <span className="text-xs font-bold text-[#3A2414]">
                  {j.outputQty}x {ITEM_BY_ID[j.outputItemId]?.name}
                </span>
                {rem <= 0 ? (
                  <button
                    onClick={() => onCollectJob(j.id)}
                    className="px-3 py-1 rounded-lg bg-[#1F8A52] text-white text-xs font-extrabold cursor-pointer"
                  >
                    Ambil!
                  </button>
                ) : (
                  <span className="text-xs font-bold text-[#8C5808]">{rem} dtk</span>
                )}
              </div>
            );
          })}
        </div>
      )}

      <div className="grid grid-cols-1 sm:grid-cols-2 gap-3">
        {recipes.map((r) => {
          const canCraft = Object.entries(r.ingredients).every(([k, n]) => (save.inventory[k] ?? 0) >= n);
          return (
            <div key={r.id} className="p-3 rounded-xl bg-[#FFFAF0] border border-[#C9A063] flex flex-col justify-between gap-2">
              <div className="flex items-center gap-2.5">
                <img src={getItemIconUrl(r.outputItemId)} alt={r.name} className="w-11 h-11 object-contain" />
                <div>
                  <div className="font-bold text-xs text-[#3A2414]">{r.name}</div>
                  <p className="text-[10px] text-[#6B4D33]">{r.description}</p>
                </div>
              </div>
              <div className="flex flex-wrap gap-1 text-[10px] font-bold">
                {Object.entries(r.ingredients).map(([k, n]) => (
                  <span
                    key={k}
                    className={`px-2 py-0.5 rounded ${(save.inventory[k] ?? 0) >= n ? 'bg-[#D7EEDC] text-[#146339]' : 'bg-[#FDE2E2] text-[#C93838]'}`}
                  >
                    {ITEM_BY_ID[k]?.name ?? k} {save.inventory[k] ?? 0}/{n}
                  </span>
                ))}
              </div>
              <button
                onClick={() => onStartJob(r.id)}
                disabled={!canCraft}
                className={`w-full py-1.5 rounded-lg text-xs font-extrabold cursor-pointer ${
                  canCraft ? 'bg-[#B87B14] text-white' : 'bg-[#E9D7AD] text-[#8F6F50] cursor-not-allowed'
                }`}
              >
                Olah ({r.durationSeconds} dtk)
              </button>
            </div>
          );
        })}
      </div>
    </ModalShell>
  );
};

interface EstateGatePanelProps {
  save: PlayerSave;
  onClose: () => void;
  onUnlock: () => void;
}

export const EstateGatePanel: React.FC<EstateGatePanelProps> = ({ save, onClose, onUnlock }) => {
  const discountReady = save.level >= ESTATE_UNLOCK_LEVEL;
  const cost = discountReady ? 1000 : ESTATE_UNLOCK_GOLD;
  return (
    <ModalShell title="Gerbang Wilayahku (Lahan Pribadi)" subtitle="Miliki ladang pertanian, peternakan, bangunan, dan rumah impianmu!" onClose={onClose} maxWidthClass="max-w-md">
      <div className="text-center space-y-3">
        <div className="w-16 h-16 mx-auto rounded-2xl bg-[#EED9A4] border-2 border-[#B87B14] flex items-center justify-center text-[#8C5808]">
          <Lock className="w-8 h-8" />
        </div>
        <p className="text-xs text-[#3A2414] leading-relaxed">
          Buka akses permanen ke <b>Wilayahku</b> untuk bercocok tanam 32 jenis tanaman, memelihara 6 jenis hewan ternak,
          meng-upgrade Rumah hingga Lv.12, dan menata interior bersama <b>Luna</b>!
        </p>
        <div className="p-3 rounded-xl bg-[#FFFAF0] border border-[#C9A063] text-xs font-bold text-[#6B4D33]">
          Biaya Buka Lahan: <span className="text-[#8C5808]">{cost.toLocaleString('id-ID')}G</span>
          {discountReady && <span className="ml-1 text-[#1F8A52]">(Diskon Level {ESTATE_UNLOCK_LEVEL}+!)</span>}
        </div>
        <button
          onClick={onUnlock}
          className="w-full py-2.5 rounded-xl bg-gradient-to-r from-[#1F8A52] to-[#146339] text-white font-extrabold text-sm shadow cursor-pointer"
        >
          <Coins className="w-4 h-4 inline mr-1.5" /> Buka Wilayahku ({cost.toLocaleString('id-ID')}G)
        </button>
      </div>
    </ModalShell>
  );
};

interface EstateShopPanelProps {
  save: PlayerSave;
  onClose: () => void;
  onBuyItem: (itemId: string, qty: number) => void;
  onBuyLivestock: (species: AnimalSpecies) => void;
}

export const EstateShopPanel: React.FC<EstateShopPanelProps> = ({
  save,
  onClose,
  onBuyItem,
  onBuyLivestock,
}) => {
  const [tab, setTab] = useState<'LAND' | 'ANIMALS' | 'FURN'>('LAND');
  const estateItems = ['farm_plot_kit', 'pen_chicken', 'pen_rabbit', 'pen_sheep', 'pen_pigeon', 'pen_cow'];

  return (
    <ModalShell title="Toko Pengurus Nara (Wilayahku)" subtitle={`Emas: ${save.gold.toLocaleString('id-ID')}G`} onClose={onClose}>
      <div className="flex gap-2 mb-4">
        {([
          ['LAND', 'Tanah & Kandang'],
          ['ANIMALS', 'Beli Hewan Ternak'],
          ['FURN', '16 Furnitur Rumah'],
        ] as const).map(([k, lbl]) => (
          <button
            key={k}
            onClick={() => setTab(k)}
            className={`px-3.5 py-2 rounded-xl text-xs font-extrabold cursor-pointer ${
              tab === k ? 'bg-[#1F8A52] text-white' : 'bg-[#F3E4C1] text-[#3A2414] border border-[#C9A063]'
            }`}
          >
            {lbl}
          </button>
        ))}
      </div>

      {tab === 'LAND' && (
        <div className="grid grid-cols-1 sm:grid-cols-2 gap-2.5">
          {estateItems.map((id) => {
            const def = ITEM_BY_ID[id];
            if (!def) return null;
            return (
              <div key={id} className="p-3 rounded-xl bg-[#FFFAF0] border border-[#C9A063] flex items-center justify-between gap-2">
                <div className="flex items-center gap-2.5">
                  <img src={getItemIconUrl(id)} alt={def.name} className="w-11 h-11 object-contain" />
                  <div>
                    <div className="font-bold text-xs text-[#3A2414]">{def.name}</div>
                    <div className="text-[10px] text-[#6B4D33]">{def.description}</div>
                  </div>
                </div>
                <button
                  onClick={() => onBuyItem(id, 1)}
                  className="px-3 py-1.5 rounded-lg bg-[#B87B14] text-white text-xs font-extrabold shrink-0 cursor-pointer"
                >
                  {def.buyPrice}G
                </button>
              </div>
            );
          })}
        </div>
      )}

      {tab === 'ANIMALS' && (
        <div className="grid grid-cols-1 sm:grid-cols-2 gap-2.5">
          {Object.values(LIVESTOCK_CATALOG).map((ani) => (
            <div key={ani.species} className="p-3 rounded-xl bg-[#FFFAF0] border border-[#C9A063] flex items-center justify-between gap-2">
              <div className="flex items-center gap-2.5">
                <img src={getItemIconUrl(ani.productId)} alt={ani.name} className="w-10 h-10 object-contain" />
                <div>
                  <div className="font-bold text-xs text-[#3A2414]">{ani.name}</div>
                  <div className="text-[10px] text-[#6B4D33]">{ani.description}</div>
                </div>
              </div>
              <button
                onClick={() => onBuyLivestock(ani.species)}
                className="px-3 py-1.5 rounded-lg bg-[#1F8A52] text-white text-xs font-extrabold shrink-0 cursor-pointer"
              >
                {ani.cost}G
              </button>
            </div>
          ))}
        </div>
      )}

      {tab === 'FURN' && (
        <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-3 gap-2.5">
          {FURNITURE_ITEMS.map((f) => (
            <div key={f.id} className="p-2.5 rounded-xl bg-[#FFFAF0] border border-[#C9A063] flex flex-col justify-between gap-2">
              <div className="flex items-center gap-2">
                <img src={getItemIconUrl(f.id)} alt={f.name} className="w-10 h-10 object-contain" />
                <div className="min-w-0">
                  <div className="font-bold text-xs text-[#3A2414] truncate">{f.name}</div>
                  <div className="text-[10px] text-[#6B4D33] line-clamp-1">{f.desc}</div>
                </div>
              </div>
              <button
                onClick={() => onBuyItem(f.id, 1)}
                className="w-full py-1 rounded-lg bg-[#7042C4] text-white text-xs font-extrabold cursor-pointer"
              >
                Beli ({f.price}G)
              </button>
            </div>
          ))}
        </div>
      )}
    </ModalShell>
  );
};

interface HouseActionModalProps {
  save: PlayerSave;
  onClose: () => void;
  onEnterHouse: () => void;
  onOpenUpgrade: () => void;
}

export const HouseActionModal: React.FC<HouseActionModalProps> = ({
  save,
  onClose,
  onEnterHouse,
  onOpenUpgrade,
}) => {
  const tier = HOUSE_TIERS[Math.min(HOUSE_TIERS.length - 1, save.houseLevel - 1)];
  return (
    <ModalShell title={`Rumah Lv.${save.houseLevel} — ${tier.name}`} subtitle="Masuk ke ruang interior bersama Luna atau tingkatkan bangunan" onClose={onClose} maxWidthClass="max-w-md">
      <div className="flex flex-col items-center gap-4 text-center">
        <img src={`/assets/spr_house_lv${Math.min(12, save.houseLevel)}.webp`} alt={tier.name} className="w-36 h-36 object-contain" />
        <div className="w-full grid grid-cols-2 gap-2.5">
          <button
            onClick={onEnterHouse}
            className="py-2.5 rounded-xl bg-[#1F8A52] text-white font-extrabold text-xs shadow cursor-pointer flex items-center justify-center gap-1.5"
          >
            <Home className="w-4 h-4" /> Masuk Rumah
          </button>
          <button
            onClick={onOpenUpgrade}
            className="py-2.5 rounded-xl bg-[#B87B14] text-white font-extrabold text-xs shadow cursor-pointer flex items-center justify-center gap-1.5"
          >
            <Check className="w-4 h-4" /> Upgrade Rumah
          </button>
        </div>
      </div>
    </ModalShell>
  );
};
