import React, { useState } from 'react';
import { Award, Gift, LogOut, MessageSquare, Plus, Send, ShoppingBag, Trophy, User, Volume2 } from 'lucide-react';
import { computePlayerStats, getSovereignTitle, ITEM_BY_ID, VILLAGE_NPCS } from '../../data/gameCatalog';
import { getItemIconUrl } from '../../data/itemIcons';
import { buildLeaderboard } from '../../data/localStore';
import type { GameSettings, PlayerSave, TradeListing, VillageMessage } from '../../data/types';
import { ModalShell } from './ModalShell';

interface SocialPanelProps {
  save: PlayerSave;
  messages: VillageMessage[];
  onClose: () => void;
  onSendMessage: (text: string) => void;
  onGiftNpc: (npcId: string, itemId: string) => void;
}

export const SocialPanel: React.FC<SocialPanelProps> = ({
  save,
  messages,
  onClose,
  onSendMessage,
  onGiftNpc,
}) => {
  const [tab, setTab] = useState<'CHAT' | 'NPCS'>('NPCS');
  const [draft, setDraft] = useState('');
  const giftableItems = Object.entries(save.inventory)
    .filter(([id, q]) => q > 0 && ITEM_BY_ID[id] && ['FOOD', 'CROP', 'FISH', 'RESOURCE', 'ANIMAL_PRODUCT'].includes(ITEM_BY_ID[id].category))
    .slice(0, 8);

  return (
    <ModalShell title="Alun-Alun Sosial & Warga Desa" subtitle="Jalin keakraban dengan warga Lembah Agung dan tinggalkan pesan desa" onClose={onClose}>
      <div className="flex gap-2 mb-4">
        <button
          onClick={() => setTab('NPCS')}
          className={`px-3.5 py-2 rounded-xl text-xs font-extrabold cursor-pointer ${
            tab === 'NPCS' ? 'bg-[#1F8A52] text-white' : 'bg-[#F3E4C1] text-[#3A2414] border border-[#C9A063]'
          }`}
        >
          <Gift className="w-3.5 h-3.5 inline mr-1" /> Warga Desa &amp; Hadiah
        </button>
        <button
          onClick={() => setTab('CHAT')}
          className={`px-3.5 py-2 rounded-xl text-xs font-extrabold cursor-pointer ${
            tab === 'CHAT' ? 'bg-[#167B9E] text-white' : 'bg-[#F3E4C1] text-[#3A2414] border border-[#C9A063]'
          }`}
        >
          <MessageSquare className="w-3.5 h-3.5 inline mr-1" /> Papan Pesan Alun-Alun
        </button>
      </div>

      {tab === 'NPCS' ? (
        <div className="space-y-3">
          {VILLAGE_NPCS.map((npc) => {
            const aff = save.npcAffinity[npc.id] ?? 0;
            const fav = ITEM_BY_ID[npc.favoriteGiftId];
            return (
              <div key={npc.id} className="p-3.5 rounded-xl bg-[#FFFAF0] border border-[#C9A063] space-y-2">
                <div className="flex items-center justify-between gap-2">
                  <div className="flex items-center gap-3">
                    <img src={`/assets/spr_npc_${npc.spriteKey}.webp`} alt={npc.name} className="w-12 h-12 object-contain" />
                    <div>
                      <div className="font-display font-bold text-sm text-[#3A2414]">{npc.name}</div>
                      <div className="text-[11px] text-[#6B4D33]">{npc.role}</div>
                      <div className="text-[10px] font-bold text-[#1F8A52]">Favorit: {fav?.name ?? npc.favoriteGiftId}</div>
                    </div>
                  </div>
                  <span className="px-2.5 py-1 rounded-lg bg-[#EED9A4] text-[#8C5808] text-xs font-extrabold">
                    Keakraban: {aff}
                  </span>
                </div>
                <p className="text-xs italic text-[#6B4D33]">"{npc.greeting}"</p>
                {giftableItems.length > 0 && (
                  <div className="flex flex-wrap gap-1.5 pt-1">
                    {giftableItems.map(([id]) => (
                      <button
                        key={id}
                        onClick={() => onGiftNpc(npc.id, id)}
                        className="px-2 py-1 rounded-lg bg-[#F3E4C1] hover:bg-[#EED9A4] border border-[#C9A063] text-[10px] font-bold text-[#3A2414] cursor-pointer"
                      >
                        Beri {ITEM_BY_ID[id]?.name}
                      </button>
                    ))}
                  </div>
                )}
              </div>
            );
          })}
        </div>
      ) : (
        <div className="flex flex-col gap-3">
          <div className="h-64 overflow-y-auto parchment-scroll p-3 rounded-xl bg-[#FFFAF0] border border-[#C9A063] space-y-2">
            {messages.map((m) => (
              <div key={m.id} className="p-2.5 rounded-xl bg-[#F3E4C1]/70 border border-[#C9A063]/50">
                <div className="flex items-center justify-between text-[11px] font-extrabold text-[#8C5808]">
                  <span>
                    {m.sender} {m.badge ? <span className="text-[#1F8A52]">[{m.badge}]</span> : null}
                  </span>
                  <span className="text-[10px] font-normal text-[#8F6F50]">
                    {new Date(m.timestampMs).toLocaleTimeString('id-ID', { hour: '2-digit', minute: '2-digit' })}
                  </span>
                </div>
                <p className="text-xs text-[#3A2414] mt-0.5">{m.text}</p>
              </div>
            ))}
          </div>
          <form
            onSubmit={(e) => {
              e.preventDefault();
              onSendMessage(draft);
              setDraft('');
            }}
            className="flex gap-2"
          >
            <input
              type="text"
              value={draft}
              onChange={(e) => setDraft(e.target.value)}
              placeholder="Tulis pesan di Alun-Alun..."
              className="flex-1 px-3 py-2 rounded-xl bg-[#FFFAF0] border-2 border-[#C9A063] text-xs font-semibold text-[#3A2414] focus:outline-none focus:border-[#B87B14]"
            />
            <button
              type="submit"
              className="px-4 py-2 rounded-xl bg-[#167B9E] text-white text-xs font-extrabold inline-flex items-center gap-1 cursor-pointer"
            >
              <Send className="w-3.5 h-3.5" /> Kirim
            </button>
          </form>
        </div>
      )}
    </ModalShell>
  );
};

interface TradePanelProps {
  save: PlayerSave;
  trades: TradeListing[];
  onClose: () => void;
  onBuy: (id: string) => void;
  onPost: (itemId: string, qty: number, price: number) => void;
}

export const TradePanel: React.FC<TradePanelProps> = ({ save, trades, onClose, onBuy, onPost }) => {
  const sellable = Object.entries(save.inventory).filter(
    ([id, q]) => q > 0 && id !== save.equippedWeaponId && Boolean(ITEM_BY_ID[id])
  );
  const [itemId, setItemId] = useState(sellable[0]?.[0] ?? '');
  const [qty, setQty] = useState(1);
  const [price, setPrice] = useState(100);

  return (
    <ModalShell title="Pasar Dagang Lembah Agung" subtitle={`Emas: ${save.gold.toLocaleString('id-ID')}G • Jual & beli hasil petualangan`} onClose={onClose}>
      {sellable.length > 0 && (
        <div className="mb-4 p-3.5 rounded-xl bg-[#F3E4C1] border border-[#C9A063] flex flex-wrap items-end gap-2">
          <div className="flex-1 min-w-[150px]">
            <label className="block text-[10px] font-bold text-[#6B4D33] mb-1">Pasang Barang Dijual</label>
            <select
              value={itemId}
              onChange={(e) => {
                setItemId(e.target.value);
                setPrice((ITEM_BY_ID[e.target.value]?.sellPrice ?? 50) * 2);
              }}
              className="w-full px-2.5 py-1.5 rounded-lg bg-[#FFFAF0] border border-[#C9A063] text-xs font-bold text-[#3A2414]"
            >
              {sellable.map(([id, q]) => (
                <option key={id} value={id}>
                  {ITEM_BY_ID[id]?.name} (Milik: {q})
                </option>
              ))}
            </select>
          </div>
          <div className="w-20">
            <label className="block text-[10px] font-bold text-[#6B4D33] mb-1">Jumlah</label>
            <input
              type="number"
              min={1}
              max={save.inventory[itemId] ?? 1}
              value={qty}
              onChange={(e) => setQty(Math.max(1, parseInt(e.target.value, 10) || 1))}
              className="w-full px-2 py-1.5 rounded-lg bg-[#FFFAF0] border border-[#C9A063] text-xs font-bold text-[#3A2414]"
            />
          </div>
          <div className="w-28">
            <label className="block text-[10px] font-bold text-[#6B4D33] mb-1">Total Harga (G)</label>
            <input
              type="number"
              min={10}
              value={price}
              onChange={(e) => setPrice(Math.max(10, parseInt(e.target.value, 10) || 10))}
              className="w-full px-2 py-1.5 rounded-lg bg-[#FFFAF0] border border-[#C9A063] text-xs font-bold text-[#3A2414]"
            />
          </div>
          <button
            onClick={() => itemId && onPost(itemId, qty, price)}
            className="px-4 py-1.5 rounded-lg bg-[#B87B14] text-white text-xs font-extrabold cursor-pointer"
          >
            Pasang Dagangan
          </button>
        </div>
      )}

      <div className="grid grid-cols-1 sm:grid-cols-2 gap-2.5">
        {trades.map((tr) => {
          const def = ITEM_BY_ID[tr.itemId];
          return (
            <div key={tr.id} className="p-3 rounded-xl bg-[#FFFAF0] border border-[#C9A063] flex items-center justify-between gap-2">
              <div className="flex items-center gap-2.5">
                <img src={getItemIconUrl(tr.itemId)} alt="" className="w-10 h-10 object-contain" />
                <div>
                  <div className="font-bold text-xs text-[#3A2414]">
                    {tr.qty}x {def?.name ?? tr.itemId}
                  </div>
                  <div className="text-[10px] text-[#6B4D33]">Penjual: {tr.sellerName}</div>
                </div>
              </div>
              <button
                onClick={() => onBuy(tr.id)}
                className="px-3 py-1.5 rounded-lg bg-[#1F8A52] text-white text-xs font-extrabold inline-flex items-center gap-1 cursor-pointer"
              >
                <ShoppingBag className="w-3.5 h-3.5" /> {tr.totalPrice.toLocaleString('id-ID')}G
              </button>
            </div>
          );
        })}
      </div>
    </ModalShell>
  );
};

interface RankPanelProps {
  save: PlayerSave;
  onClose: () => void;
}

export const RankPanel: React.FC<RankPanelProps> = ({ save, onClose }) => {
  const board = buildLeaderboard(save);
  return (
    <ModalShell title="Peringkat Penguasa Lembah Agung" subtitle="Diurutkan berdasarkan Total Power Tempur & Kemegahan Wilayah" onClose={onClose}>
      <div className="space-y-2">
        {board.map((row, idx) => (
          <div
            key={row.id}
            className={`p-3 rounded-xl border-2 flex items-center justify-between gap-3 ${
              row.isPlayer ? 'bg-[#EED9A4] border-[#8C5808]' : 'bg-[#FFFAF0] border-[#C9A063]/70'
            }`}
          >
            <div className="flex items-center gap-3">
              <div
                className={`w-8 h-8 rounded-lg flex items-center justify-center font-display font-extrabold text-sm ${
                  idx === 0
                    ? 'bg-[#FFD84D] text-[#3A2414]'
                    : idx === 1
                    ? 'bg-[#D7DDE5] text-[#3A2414]'
                    : idx === 2
                    ? 'bg-[#DFAC7C] text-[#3A2414]'
                    : 'bg-[#F3E4C1] text-[#6B4D33]'
                }`}
              >
                {idx < 3 ? <Trophy className="w-4 h-4" /> : `#${idx + 1}`}
              </div>
              <div>
                <div className="font-display font-bold text-sm text-[#3A2414]">
                  {row.name} {row.isPlayer && <span className="text-xs text-[#1F8A52]">(Kamu)</span>}
                </div>
                <div className="text-[11px] text-[#6B4D33]">
                  {row.title} • Lv.{row.level} • Rumah Lv.{row.houseLevel}
                </div>
              </div>
            </div>
            <div className="text-right">
              <div className="font-display font-extrabold text-sm text-[#8C5808]">{row.power.toLocaleString('id-ID')}</div>
              <div className="text-[10px] font-bold text-[#6B4D33]">POWER</div>
            </div>
          </div>
        ))}
      </div>
    </ModalShell>
  );
};

interface ProfilePanelProps {
  save: PlayerSave;
  onClose: () => void;
  onAllocateStat: (stat: 'strStat' | 'intStat' | 'vitStat' | 'agiStat' | 'lukStat' | 'staStat') => void;
  onRename: (name: string) => void;
  onSwitchCharacter: () => void;
}

export const ProfilePanel: React.FC<ProfilePanelProps> = ({
  save,
  onClose,
  onAllocateStat,
  onRename,
  onSwitchCharacter,
}) => {
  const [nameInput, setNameInput] = useState(save.displayName);
  const stats = computePlayerStats(save);

  const statRows: Array<{ key: 'strStat' | 'intStat' | 'vitStat' | 'agiStat' | 'lukStat' | 'staStat'; label: string; desc: string }> = [
    { key: 'strStat', label: 'STR (Kekuatan)', desc: '+3 Serangan Fisik' },
    { key: 'intStat', label: 'INT (Kecerdasan)', desc: '+4 Sihir & +14 Maks MP' },
    { key: 'vitStat', label: 'VIT (Vitalitas)', desc: '+18 Maks HP & +2 Pertahanan' },
    { key: 'agiStat', label: 'AGI (Kelincahan)', desc: '+Kecepatan Gerak' },
    { key: 'lukStat', label: 'LUK (Keberuntungan)', desc: '+1.2% Peluang Kritikal' },
    { key: 'staStat', label: 'STA (Stamina)', desc: '+10 Maks Stamina' },
  ];

  return (
    <ModalShell title="Profil & Atribut Pahlawan" subtitle={`${getSovereignTitle(save.level)} • Power ${stats.power.toLocaleString('id-ID')}`} onClose={onClose}>
      <div className="grid grid-cols-1 md:grid-cols-2 gap-4">
        <div className="space-y-3">
          <div className="p-3.5 rounded-xl bg-[#FFFAF0] border border-[#C9A063]">
            <div className="flex items-center gap-2 font-display font-bold text-sm text-[#3A2414] mb-2">
              <User className="w-4 h-4 text-[#B87B14]" /> Identitas Karakter
            </div>
            <div className="flex gap-2">
              <input
                type="text"
                maxLength={20}
                value={nameInput}
                onChange={(e) => setNameInput(e.target.value)}
                className="flex-1 px-3 py-1.5 rounded-lg bg-[#FBF2DC] border border-[#C9A063] text-xs font-bold text-[#3A2414]"
              />
              <button
                onClick={() => onRename(nameInput)}
                className="px-3 py-1.5 rounded-lg bg-[#B87B14] text-white text-xs font-extrabold cursor-pointer"
              >
                Simpan
              </button>
            </div>
          </div>

          <div className="p-3.5 rounded-xl bg-[#FFFAF0] border border-[#C9A063] space-y-1.5 text-xs">
            <div className="font-display font-bold text-sm text-[#3A2414] mb-1 flex items-center gap-1.5">
              <Award className="w-4 h-4 text-[#1F8A52]" /> Ringkasan Tempur
            </div>
            <div className="flex justify-between"><span>Serangan Efektif</span><b>{stats.attack}</b></div>
            <div className="flex justify-between"><span>Pertahanan (DEF)</span><b>{stats.defense}</b></div>
            <div className="flex justify-between"><span>Peluang Kritikal</span><b>{Math.round(stats.critChance * 100)}%</b></div>
            <div className="flex justify-between"><span>Senjata Aktif</span><b>{stats.weapon?.name ?? '-'}</b></div>
            <div className="flex justify-between"><span>Monster Dikalahkan</span><b>{save.monstersDefeated}</b></div>
            <div className="flex justify-between"><span>Total Panen / Ikan</span><b>{save.totalHarvested} / {save.totalFishCaught}</b></div>
          </div>

          <button
            onClick={onSwitchCharacter}
            className="w-full py-2.5 rounded-xl bg-[#C93838]/12 hover:bg-[#C93838]/20 border border-[#C93838] text-[#C93838] font-extrabold text-xs inline-flex items-center justify-center gap-1.5 cursor-pointer"
          >
            <LogOut className="w-4 h-4" /> Ganti Slot Karakter (Simpan Otomatis)
          </button>
        </div>

        <div className="p-3.5 rounded-xl bg-[#FFFAF0] border border-[#C9A063] space-y-2">
          <div className="flex items-center justify-between mb-1">
            <span className="font-display font-bold text-sm text-[#3A2414]">Distribusi Stat RPG</span>
            <span className="px-2.5 py-0.5 rounded-lg bg-[#1F8A52] text-white text-xs font-extrabold">
              Sisa Poin: {save.statPoints}
            </span>
          </div>
          {statRows.map((row) => (
            <div key={row.key} className="flex items-center justify-between p-2 rounded-lg bg-[#FBF2DC] border border-[#C9A063]/60">
              <div>
                <div className="text-xs font-extrabold text-[#3A2414]">{row.label}</div>
                <div className="text-[10px] text-[#6B4D33]">{row.desc}</div>
              </div>
              <div className="flex items-center gap-2">
                <span className="font-display font-extrabold text-sm text-[#8C5808] w-6 text-right">{save[row.key]}</span>
                <button
                  onClick={() => onAllocateStat(row.key)}
                  disabled={save.statPoints <= 0}
                  className={`w-7 h-7 rounded-lg flex items-center justify-center cursor-pointer ${
                    save.statPoints > 0 ? 'bg-[#1F8A52] text-white' : 'bg-[#E9D7AD] text-[#8F6F50] cursor-not-allowed'
                  }`}
                >
                  <Plus className="w-4 h-4" />
                </button>
              </div>
            </div>
          ))}
        </div>
      </div>
    </ModalShell>
  );
};

interface SettingsPanelProps {
  settings: GameSettings;
  onClose: () => void;
  onUpdate: (patch: Partial<GameSettings>) => void;
  onSwitchCharacter: () => void;
}

export const SettingsPanel: React.FC<SettingsPanelProps> = ({
  settings,
  onClose,
  onUpdate,
  onSwitchCharacter,
}) => {
  return (
    <ModalShell title="Pengaturan Permainan" subtitle="Sesuaikan audio, tampilan peta, dan performa grafis" onClose={onClose} maxWidthClass="max-w-md">
      <div className="space-y-3">
        <label className="flex items-center justify-between p-3 rounded-xl bg-[#FFFAF0] border border-[#C9A063] cursor-pointer">
          <span className="text-xs font-extrabold text-[#3A2414] flex items-center gap-2">
            <Volume2 className="w-4 h-4 text-[#B87B14]" /> Efek Suara RPG (SFX)
          </span>
          <input
            type="checkbox"
            checked={settings.sfxEnabled}
            onChange={(e) => onUpdate({ sfxEnabled: e.target.checked })}
            className="w-4 h-4 accent-[#1F8A52]"
          />
        </label>

        <div className="p-3 rounded-xl bg-[#FFFAF0] border border-[#C9A063]">
          <div className="flex justify-between text-xs font-extrabold text-[#3A2414] mb-1">
            <span>Volume Efek Suara</span>
            <span>{Math.round(settings.sfxVolume * 100)}%</span>
          </div>
          <input
            type="range"
            min={0.1}
            max={1}
            step={0.05}
            value={settings.sfxVolume}
            onChange={(e) => onUpdate({ sfxVolume: parseFloat(e.target.value) })}
            className="w-full accent-[#B87B14]"
          />
        </div>

        <label className="flex items-center justify-between p-3 rounded-xl bg-[#FFFAF0] border border-[#C9A063] cursor-pointer">
          <span className="text-xs font-extrabold text-[#3A2414]">Tampilkan Angka Damage &amp; Loot</span>
          <input
            type="checkbox"
            checked={settings.showDamageNumbers}
            onChange={(e) => onUpdate({ showDamageNumbers: e.target.checked })}
            className="w-4 h-4 accent-[#1F8A52]"
          />
        </label>

        <label className="flex items-center justify-between p-3 rounded-xl bg-[#FFFAF0] border border-[#C9A063] cursor-pointer">
          <span className="text-xs font-extrabold text-[#3A2414]">Tampilkan Minimap Dunia</span>
          <input
            type="checkbox"
            checked={settings.showMinimap}
            onChange={(e) => onUpdate({ showMinimap: e.target.checked })}
            className="w-4 h-4 accent-[#1F8A52]"
          />
        </label>

        <label className="flex items-center justify-between p-3 rounded-xl bg-[#FFFAF0] border border-[#C9A063] cursor-pointer">
          <span className="text-xs font-extrabold text-[#3A2414]">Partikel Grafis Tinggi</span>
          <input
            type="checkbox"
            checked={settings.highQualityParticles}
            onChange={(e) => onUpdate({ highQualityParticles: e.target.checked })}
            className="w-4 h-4 accent-[#1F8A52]"
          />
        </label>

        <button
          onClick={onSwitchCharacter}
          className="w-full py-2.5 rounded-xl bg-[#3A2414] text-[#FCEBBF] font-extrabold text-xs inline-flex items-center justify-center gap-1.5 cursor-pointer"
        >
          <LogOut className="w-4 h-4" /> Kembali ke Pilih Karakter
        </button>
      </div>
    </ModalShell>
  );
};
