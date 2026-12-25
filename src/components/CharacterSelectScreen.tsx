import React, { useState } from 'react';
import { Crown, Plus, Shield, Sparkles, Sword, Trash2, Wand2, Play } from 'lucide-react';
import { computePlayerStats, getSovereignTitle } from '../data/gameCatalog';
import { createNewCharacter, deleteSlot, loadAllSlots, saveSlot, SLOT_IDS } from '../data/localStore';
import type { CharacterAppearance, PlayerSave } from '../data/types';
import { audioManager } from '../game/audioManager';

interface CharacterSelectScreenProps {
  onSelectCharacter: (save: PlayerSave) => void;
}

const CLASS_OPTIONS: Array<{
  id: CharacterAppearance['gender'];
  label: string;
  subtitle: string;
  preview: string;
  accent: string;
  Icon: React.FC<{ className?: string }>;
}> = [
  {
    id: 'male',
    label: 'Pria Pedang',
    subtitle: 'Ksatria jarak dekat dengan tebasan kuat & pertahanan kokoh.',
    preview: '/assets/spr_hero_victory.webp',
    accent: '#B87B14',
    Icon: Sword,
  },
  {
    id: 'female_sword',
    label: 'Wanita Pedang',
    subtitle: 'Pendekar lincah dengan kombo pedang cepat & kritikal tinggi.',
    preview: '/assets/spr_char_f_sword_run.webp',
    accent: '#1F8A52',
    Icon: Shield,
  },
  {
    id: 'mage',
    label: 'Mage Sihir',
    subtitle: 'Penyihir jarak jauh dengan proyektil Aether & sihir area luas.',
    preview: '/assets/spr_mage_victory.webp',
    accent: '#7042C4',
    Icon: Wand2,
  },
];

function getClassPortrait(gender: CharacterAppearance['gender']): { src: string; isSheet?: boolean } {
  if (gender === 'mage') return { src: '/assets/spr_mage_victory.webp' };
  if (gender === 'female_sword') return { src: '/assets/spr_char_f_sword_run.webp', isSheet: true };
  return { src: '/assets/spr_hero_victory.webp' };
}

export const CharacterSelectScreen: React.FC<CharacterSelectScreenProps> = ({ onSelectCharacter }) => {
  const [slots, setSlots] = useState<Record<string, PlayerSave | null>>(() => loadAllSlots());
  const [creatingSlotId, setCreatingSlotId] = useState<string | null>(null);
  const [newName, setNewName] = useState('');
  const [newClass, setNewClass] = useState<CharacterAppearance['gender']>('male');
  const [deletingSlotId, setDeletingSlotId] = useState<string | null>(null);

  const handleCreate = (e: React.FormEvent) => {
    e.preventDefault();
    if (!creatingSlotId) return;
    const clean = newName.trim() || 'Petualang';
    const created = createNewCharacter(creatingSlotId, clean, newClass);
    saveSlot(created);
    setSlots(loadAllSlots());
    setCreatingSlotId(null);
    setNewName('');
    audioManager.play('levelup');
    onSelectCharacter(created);
  };

  const handleDelete = (slotId: string) => {
    deleteSlot(slotId);
    setSlots(loadAllSlots());
    setDeletingSlotId(null);
    audioManager.play('ui');
  };

  return (
    <div className="relative w-full h-full overflow-y-auto overflow-x-hidden">
      {/* Full-bleed Lembah Agung hero art */}
      <img
        src="/assets/img_valley_hero_1797529714282.jpg"
        alt="Lembah Agung"
        className="fixed inset-0 w-full h-full object-cover"
      />
      <div className="fixed inset-0 bg-gradient-to-b from-[#2B1B0E]/60 via-[#24170C]/45 to-[#1E130A]/80" />

      <div className="relative z-10 min-h-full max-w-6xl mx-auto px-4 py-6 sm:py-10 flex flex-col justify-between">
        {/* Title Emblem Header */}
        <header className="text-center mb-6">
          <div className="inline-flex items-center gap-3 px-5 py-2 rounded-2xl bg-[#FBF2DC]/95 border-2 border-[#C9A063] shadow-xl">
            <img
              src="/assets/ic_lembah_agung_emblem_1797529721408.jpg"
              alt="Emblem"
              className="w-11 h-11 rounded-xl border border-[#B87B14] object-cover"
            />
            <div className="text-left">
              <h1 className="font-display text-2xl sm:text-3xl font-extrabold tracking-wide text-[#3A2414]">
                LEMBAH AGUNG
              </h1>
              <p className="text-xs font-semibold text-[#6B4D33]">
                RPG Fantasi &amp; Simulasi Kehidupan • Pilih Slot Karakter (Penyimpanan Lokal)
              </p>
            </div>
          </div>
        </header>

        {/* 4 Vertical Character Slot Cards */}
        <div className="grid grid-cols-1 sm:grid-cols-2 lg:grid-cols-4 gap-4 my-auto">
          {SLOT_IDS.map((slotId, index) => {
            const char = slots[slotId];
            if (!char) {
              return (
                <button
                  key={slotId}
                  onClick={() => {
                    audioManager.play('ui');
                    setCreatingSlotId(slotId);
                    setNewName(`Pahlawan ${index + 1}`);
                  }}
                  className="group min-h-[310px] rounded-2xl bg-[#FBF2DC]/88 hover:bg-[#FFFAF0]/96 border-2 border-dashed border-[#C9A063] hover:border-[#B87B14] p-5 flex flex-col items-center justify-center gap-3 transition-all shadow-lg hover:-translate-y-1 cursor-pointer"
                >
                  <div className="w-16 h-16 rounded-full bg-[#EED9A4] border-2 border-[#B87B14] flex items-center justify-center text-[#8C5808] group-hover:scale-110 transition-transform">
                    <Plus className="w-8 h-8" />
                  </div>
                  <div className="font-display text-lg font-bold text-[#3A2414]">Slot {index + 1} Kosong</div>
                  <p className="text-xs text-[#6B4D33] text-center max-w-[180px]">
                    Buat petualang baru: Pria Pedang, Wanita Pedang, atau Mage Sihir.
                  </p>
                </button>
              );
            }

            const stats = computePlayerStats(char);
            const portrait = getClassPortrait(char.appearance.gender);
            const classLabel =
              char.appearance.gender === 'mage'
                ? 'Mage Sihir'
                : char.appearance.gender === 'female_sword'
                ? 'Wanita Pedang'
                : 'Pria Pedang';

            return (
              <div
                key={slotId}
                className="relative min-h-[310px] rounded-2xl bg-[#FBF2DC]/95 border-2 border-[#C9A063] shadow-xl p-4 flex flex-col justify-between transition-all hover:-translate-y-1"
              >
                <div className="flex items-start justify-between gap-2">
                  <div>
                    <span className="inline-block text-[10px] font-extrabold uppercase tracking-wider px-2 py-0.5 rounded-md bg-[#EED9A4] text-[#8C5808]">
                      Slot {index + 1} • {classLabel}
                    </span>
                    <h2 className="font-display text-lg font-bold text-[#3A2414] mt-1 leading-tight">
                      {char.displayName}
                    </h2>
                    <div className="text-[11px] font-semibold text-[#6B4D33] flex items-center gap-1">
                      <Crown className="w-3.5 h-3.5 text-[#B87B14]" />
                      {getSovereignTitle(char.level)}
                    </div>
                  </div>
                  <button
                    onClick={() => setDeletingSlotId(slotId)}
                    title="Hapus karakter"
                    className="p-1.5 rounded-lg text-[#8F6F50] hover:text-[#C93838] hover:bg-[#C93838]/10 transition-colors cursor-pointer"
                  >
                    <Trash2 className="w-4 h-4" />
                  </button>
                </div>

                {/* Character Preview */}
                <div className="my-3 h-28 rounded-xl bg-gradient-to-b from-[#EED9A4]/60 to-[#DFC48A]/60 border border-[#C9A063]/60 flex items-center justify-center overflow-hidden">
                  {portrait.isSheet ? (
                    <div
                      className="w-24 h-24 bg-no-repeat"
                      style={{
                        backgroundImage: `url(${portrait.src})`,
                        backgroundSize: '600% 400%',
                        backgroundPosition: '0% 0%',
                      }}
                    />
                  ) : (
                    <img src={portrait.src} alt={char.displayName} className="h-24 object-contain drop-shadow" />
                  )}
                </div>

                {/* Quick Stats */}
                <div className="grid grid-cols-3 gap-1.5 text-center mb-3">
                  <div className="rounded-lg bg-[#F3E4C1] border border-[#C9A063]/60 py-1.5">
                    <div className="text-[10px] text-[#6B4D33] font-semibold">Level</div>
                    <div className="text-sm font-extrabold text-[#3A2414]">{char.level}</div>
                  </div>
                  <div className="rounded-lg bg-[#F3E4C1] border border-[#C9A063]/60 py-1.5">
                    <div className="text-[10px] text-[#6B4D33] font-semibold">Power</div>
                    <div className="text-sm font-extrabold text-[#8C5808]">{stats.power.toLocaleString('id-ID')}</div>
                  </div>
                  <div className="rounded-lg bg-[#F3E4C1] border border-[#C9A063]/60 py-1.5">
                    <div className="text-[10px] text-[#6B4D33] font-semibold">Emas</div>
                    <div className="text-sm font-extrabold text-[#1F8A52]">{char.gold.toLocaleString('id-ID')}G</div>
                  </div>
                </div>

                <button
                  onClick={() => {
                    audioManager.play('ui');
                    onSelectCharacter(char);
                  }}
                  className="w-full py-2.5 rounded-xl bg-gradient-to-r from-[#1F8A52] to-[#146339] hover:brightness-110 text-[#FFFAF0] font-bold text-sm flex items-center justify-center gap-2 shadow-md cursor-pointer"
                >
                  <Play className="w-4 h-4 fill-current" />
                  Masuk Lembah Agung
                </button>
              </div>
            );
          })}
        </div>

        {/* Bottom Controls Tip */}
        <footer className="mt-6 text-center">
          <div className="inline-flex flex-wrap items-center justify-center gap-x-4 gap-y-1 px-4 py-2 rounded-xl bg-[#3A2414]/80 border border-[#C9A063]/60 text-[#FBF2DC] text-xs">
            <span className="inline-flex items-center gap-1"><Sparkles className="w-3.5 h-3.5 text-[#FFD85A]" /> Event Natal Aktif!</span>
            <span>Kontrol Web: <b>WASD / Panah</b> Gerak</span>
            <span><b>Space / E</b> Aksi &amp; Serang</span>
            <span><b>Q / R</b> Skill</span>
            <span><b>Shift</b> Lari</span>
            <span>+ Joystick Virtual</span>
          </div>
        </footer>
      </div>

      {/* Create Character Modal */}
      {creatingSlotId && (
        <div className="fixed inset-0 z-50 bg-black/60 backdrop-blur-xs flex items-center justify-center p-4">
          <form
            onSubmit={handleCreate}
            className="w-full max-w-lg rounded-2xl bg-[#FBF2DC] border-2 border-[#C9A063] shadow-2xl p-6"
          >
            <h2 className="font-display text-xl font-bold text-[#3A2414]">Buat Karakter Baru</h2>
            <p className="text-xs text-[#6B4D33] mt-1">Pilih nama dan kelas petualangmu di Lembah Agung.</p>

            <div className="mt-4">
              <label className="block text-xs font-bold text-[#3A2414] mb-1">Nama Karakter</label>
              <input
                type="text"
                maxLength={20}
                value={newName}
                onChange={(e) => setNewName(e.target.value)}
                placeholder="Masukkan nama..."
                className="w-full px-3.5 py-2.5 rounded-xl bg-[#FFFAF0] border-2 border-[#C9A063] text-[#3A2414] font-semibold focus:outline-none focus:border-[#B87B14]"
                autoFocus
              />
            </div>

            <div className="mt-4">
              <label className="block text-xs font-bold text-[#3A2414] mb-2">Pilih Kelas</label>
              <div className="grid grid-cols-1 sm:grid-cols-3 gap-2.5">
                {CLASS_OPTIONS.map((opt) => {
                  const active = newClass === opt.id;
                  const Icon = opt.Icon;
                  return (
                    <button
                      type="button"
                      key={opt.id}
                      onClick={() => setNewClass(opt.id)}
                      className={`p-3 rounded-xl border-2 text-left transition-all cursor-pointer ${
                        active
                          ? 'bg-[#EED9A4] border-[#8C5808] shadow-md'
                          : 'bg-[#FFFAF0] border-[#C9A063]/60 hover:border-[#B87B14]'
                      }`}
                    >
                      <div className="flex items-center gap-1.5 font-bold text-sm text-[#3A2414]">
                        <Icon className="w-4 h-4 text-[#8C5808]" />
                        {opt.label}
                      </div>
                      <p className="text-[11px] text-[#6B4D33] mt-1 leading-snug">{opt.subtitle}</p>
                    </button>
                  );
                })}
              </div>
            </div>

            <div className="mt-6 flex justify-end gap-2">
              <button
                type="button"
                onClick={() => setCreatingSlotId(null)}
                className="px-4 py-2 rounded-xl bg-[#F3E4C1] border border-[#C9A063] text-[#3A2414] font-bold text-sm cursor-pointer"
              >
                Batal
              </button>
              <button
                type="submit"
                className="px-5 py-2 rounded-xl bg-gradient-to-r from-[#B87B14] to-[#8C5808] text-[#FFFAF0] font-bold text-sm shadow cursor-pointer"
              >
                Mulai Petualangan
              </button>
            </div>
          </form>
        </div>
      )}

      {/* Delete Confirmation Modal */}
      {deletingSlotId && (
        <div className="fixed inset-0 z-50 bg-black/60 backdrop-blur-xs flex items-center justify-center p-4">
          <div className="w-full max-w-sm rounded-2xl bg-[#FBF2DC] border-2 border-[#C93838] shadow-2xl p-5">
            <h3 className="font-display text-lg font-bold text-[#3A2414]">Hapus Karakter?</h3>
            <p className="text-xs text-[#6B4D33] mt-1">
              Data karakter <b>{slots[deletingSlotId]?.displayName}</b> di perangkat ini akan dihapus permanen.
            </p>
            <div className="mt-5 flex justify-end gap-2">
              <button
                onClick={() => setDeletingSlotId(null)}
                className="px-4 py-2 rounded-xl bg-[#F3E4C1] border border-[#C9A063] text-[#3A2414] font-bold text-sm cursor-pointer"
              >
                Batal
              </button>
              <button
                onClick={() => handleDelete(deletingSlotId)}
                className="px-4 py-2 rounded-xl bg-[#C93838] text-white font-bold text-sm cursor-pointer"
              >
                Hapus
              </button>
            </div>
          </div>
        </div>
      )}
    </div>
  );
};
