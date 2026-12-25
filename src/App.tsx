import React, { useEffect, useRef, useState } from 'react';

type Area = 'overworld' | 'cave';
type NodeKind = 'tree_oak' | 'tree_pine' | 'tree_banyan' | 'tree_sakura' | 'stone' | 'iron' | 'gold' | 'crystal';

interface ResourceNode {
  id: string;
  kind: NodeKind;
  x: number;
  y: number;
  hp: number;
  maxHp: number;
  respawnAt: number;
  shake: number;
}

interface Monster {
  id: string;
  name: string;
  sprite: string;
  x: number;
  y: number;
  homeX: number;
  homeY: number;
  hp: number;
  maxHp: number;
  respawnAt: number;
}

interface StaticProp {
  sprite: string;
  x: number;
  y: number;
  h: number;
  label?: string;
}

interface Particle {
  x: number;
  y: number;
  vx: number;
  vy: number;
  life: number;
  maxLife: number;
  color: string;
  size: number;
}

interface Popup {
  text: string;
  x: number;
  y: number;
  life: number;
  color: string;
}

const WORLD_W = 3200;
const WORLD_H = 2200;
const CAVE_W = 1600;
const CAVE_H = 1100;

const CAVE_ENTRANCE = { x: 2080, y: 660 };
const CAVE_EXIT = { x: 800, y: 980 };
const LUNA_POS = { x: 1510, y: 1030 };
const SANTA_POS = { x: 1710, y: 1050 };

const VILLAGE_PROPS: StaticProp[] = [
  { sprite: 'spr_house_lv12', x: 1600, y: 780, h: 210, label: 'Istana Lembah Agung' },
  { sprite: 'spr_house_lv5', x: 1270, y: 900, h: 145, label: 'Rumah Desa' },
  { sprite: 'spr_bldg_forge_f0', x: 1920, y: 920, h: 145, label: 'Bengkel Tempa' },
  { sprite: 'spr_bldg_windmill_f0', x: 1120, y: 690, h: 185, label: 'Kincir Angin' },
  { sprite: 'spr_stall_weapon', x: 1410, y: 1120, h: 98, label: 'Kios Senjata' },
  { sprite: 'spr_stall_magic', x: 1600, y: 1140, h: 98, label: 'Kios Sihir' },
  { sprite: 'spr_stall_produce', x: 1790, y: 1120, h: 98, label: 'Kios Pasar' },
  { sprite: 'spr_candi_altar', x: 2480, y: 1160, h: 155, label: 'Altar Raid' },
  { sprite: 'spr_mine_entrance', x: CAVE_ENTRANCE.x, y: CAVE_ENTRANCE.y, h: 130, label: 'Gua Tambang' },
  { sprite: 'spr_lamp_royal_on', x: 1460, y: 970, h: 86 },
  { sprite: 'spr_lamp_royal_on', x: 1740, y: 970, h: 86 },
  { sprite: 'spr_lamp_royal_on', x: 1460, y: 1220, h: 86 },
  { sprite: 'spr_lamp_royal_on', x: 1740, y: 1220, h: 86 },
  { sprite: 'spr_npc_elder', x: 1555, y: 960, h: 72, label: 'Tetua Desa' },
  { sprite: 'spr_npc_smith', x: 1875, y: 965, h: 72, label: 'Pandai Besi' },
  { sprite: 'spr_npc_merchant', x: 1790, y: 1165, h: 72, label: 'Pedagang' },
  { sprite: 'spr_animal_cow', x: 1210, y: 1260, h: 58 },
  { sprite: 'spr_animal_sheep', x: 1280, y: 1295, h: 50 },
  { sprite: 'spr_animal_chicken', x: 1330, y: 1255, h: 36 },
];

const CAVE_PROPS: StaticProp[] = [
  { sprite: 'spr_lamp_stone_on', x: 560, y: 860, h: 80 },
  { sprite: 'spr_lamp_stone_on', x: 1040, y: 860, h: 80 },
  { sprite: 'spr_lamp_stone_on', x: 460, y: 540, h: 80 },
  { sprite: 'spr_lamp_stone_on', x: 1140, y: 540, h: 80 },
  { sprite: 'spr_lamp_crystal_on', x: 680, y: 270, h: 86 },
  { sprite: 'spr_lamp_crystal_on', x: 920, y: 270, h: 86 },
  { sprite: 'spr_mine_crate', x: 690, y: 920, h: 56 },
  { sprite: 'spr_mine_crate', x: 910, y: 920, h: 56 },
  { sprite: 'spr_mine_crate', x: 390, y: 740, h: 56 },
  { sprite: 'spr_mine_crate', x: 1210, y: 740, h: 56 },
];

function createOverworldNodes(): ResourceNode[] {
  const defs: [NodeKind, number, number, number][] = [
    ['tree_oak', 1040, 820, 6], ['tree_oak', 980, 1080, 6], ['tree_pine', 1150, 1380, 6],
    ['tree_banyan', 1360, 1420, 8], ['tree_sakura', 920, 680, 7], ['tree_sakura', 840, 820, 7],
    ['tree_pine', 2020, 1260, 6], ['tree_oak', 2160, 980, 6], ['tree_pine', 2380, 840, 6],
    ['stone', 1940, 760, 6], ['stone', 2220, 740, 6],
    ['iron', 2360, 600, 8], ['gold', 2620, 500, 10], ['crystal', 2840, 420, 12],
  ];
  return defs.map(([kind, x, y, hp], i) => ({
    id: `ow_${i}`, kind, x, y, hp, maxHp: hp, respawnAt: 0, shake: 0,
  }));
}

function createCaveNodes(): ResourceNode[] {
  const defs: [NodeKind, number, number, number][] = [
    ['stone', 480, 840, 12], ['stone', 1120, 840, 12], ['stone', 800, 760, 12],
    ['iron', 340, 620, 16], ['iron', 560, 580, 16], ['iron', 1040, 580, 16], ['iron', 1260, 620, 16],
    ['gold', 460, 380, 22], ['gold', 800, 440, 22], ['gold', 1140, 380, 22],
    ['crystal', 640, 220, 30], ['crystal', 960, 220, 30], ['crystal', 800, 180, 30],
  ];
  return defs.map(([kind, x, y, hp], i) => ({
    id: `cave_${kind}_${i}`, kind, x, y, hp, maxHp: hp, respawnAt: 0, shake: 0,
  }));
}

function createMonsters(): Monster[] {
  return [
    { id: 'm1', name: 'Slime Rimba', sprite: 'spr_mon_slime', x: 1050, y: 1540, homeX: 1050, homeY: 1540, hp: 45, maxHp: 45, respawnAt: 0 },
    { id: 'm2', name: 'Goblin Pencuri', sprite: 'spr_mon_goblin', x: 2180, y: 1460, homeX: 2180, homeY: 1460, hp: 65, maxHp: 65, respawnAt: 0 },
    { id: 'm3', name: 'Serigala Salju', sprite: 'spr_mon_wolf', x: 2560, y: 640, homeX: 2560, homeY: 640, hp: 80, maxHp: 80, respawnAt: 0 },
    { id: 'm4', name: 'Golem Batu', sprite: 'spr_mon_golem', x: 2560, y: 1540, homeX: 2560, homeY: 1540, hp: 110, maxHp: 110, respawnAt: 0 },
  ];
}

function drawSpriteCentered(
  ctx: CanvasRenderingContext2D,
  img: HTMLImageElement | undefined,
  cx: number,
  bottomY: number,
  targetH: number
) {
  if (!img || !img.complete || img.naturalWidth === 0) return;
  const aspect = img.naturalWidth / img.naturalHeight;
  const w = targetH * aspect;
  ctx.drawImage(img, cx - w / 2, bottomY - targetH, w, targetH);
}

export default function App() {
  const canvasRef = useRef<HTMLCanvasElement | null>(null);
  const minimapRef = useRef<HTMLCanvasElement | null>(null);

  const [area, setArea] = useState<Area>('overworld');
  const [zoneName, setZoneName] = useState('Alun-Alun Lembah Agung');
  const [hp, setHp] = useState(120);
  const [mp] = useState(80);
  const [sta, setSta] = useState(100);
  const [gold, setGold] = useState(250);
  const [xp, setXp] = useState(0);
  const [pickaxeLv, setPickaxeLv] = useState(3);
  const [bag, setBag] = useState({ wood: 0, stone: 0, iron: 0, goldOre: 0, crystal: 0 });
  const [isNight, setIsNight] = useState(false);
  const [lunaDialog, setLunaDialog] = useState<string | null>(
    'Selamat datang di Lembah Agung Web! Sekarang seluruh dunia memakai sprite asli APK — gunakan WASD atau Analog untuk menjelajah dan masuk ke Gua Tambang!'
  );
  const [targetLabel, setTargetLabel] = useState('Aksi');
  const [targetHostile, setTargetHostile] = useState(false);
  const [joyKnob, setJoyKnob] = useState({ x: 0, y: 0, active: false });

  const stateRef = useRef({
    area: 'overworld' as Area,
    px: 1600,
    py: 1050,
    facingX: 0,
    facingY: 1,
    moving: false,
    actionTimer: 0,
    actionKind: 'mine' as 'mine' | 'chop',
    keys: new Set<string>(),
    joyX: 0,
    joyY: 0,
    owNodes: createOverworldNodes(),
    caveNodes: createCaveNodes(),
    monsters: createMonsters(),
    particles: [] as Particle[],
    popups: [] as Popup[],
    isNight: false,
    pickaxeLv: 3,
    t: 0,
  });

  useEffect(() => { stateRef.current.isNight = isNight; }, [isNight]);
  useEffect(() => { stateRef.current.pickaxeLv = pickaxeLv; }, [pickaxeLv]);

  const spawnParticles = (x: number, y: number, color: string, count = 9) => {
    const s = stateRef.current;
    for (let i = 0; i < count; i++) {
      const ang = (Math.PI * 2 * i) / count + Math.random() * 0.5;
      const spd = 45 + Math.random() * 85;
      s.particles.push({
        x, y, vx: Math.cos(ang) * spd, vy: Math.sin(ang) * spd - 20,
        life: 0, maxLife: 0.45 + Math.random() * 0.25, color, size: 3 + Math.random() * 2.5,
      });
    }
  };

  const addPopup = (text: string, x: number, y: number, color: string) => {
    stateRef.current.popups.push({ text, x, y, life: 0, color });
  };

  const toggleCave = (enter: boolean) => {
    const s = stateRef.current;
    s.area = enter ? 'cave' : 'overworld';
    if (enter) {
      s.px = CAVE_EXIT.x;
      s.py = CAVE_EXIT.y - 60;
      setZoneName('Gua Tambang');
    } else {
      s.px = CAVE_ENTRANCE.x;
      s.py = CAVE_ENTRANCE.y + 70;
      setZoneName('Lembah Agung');
    }
    setArea(s.area);
    addPopup(enter ? 'Masuk Gua Tambang' : 'Keluar ke Lembah Agung', s.px, s.py - 55, '#f2c14e');
  };

  const triggerPrimaryAction = () => {
    const s = stateRef.current;
    const now = performance.now();

    if (s.area === 'overworld') {
      if (Math.hypot(s.px - CAVE_ENTRANCE.x, s.py - CAVE_ENTRANCE.y) < 105) {
        toggleCave(true);
        return;
      }
      if (Math.hypot(s.px - LUNA_POS.x, s.py - LUNA_POS.y) < 95) {
        setLunaDialog('Halo! Batu di Gua Tambang sekarang jauh lebih kokoh (minimal 3 hit) dan memberi bonus +1 bijih. Coba masuk lewat pintu gua di timur laut ya!');
        return;
      }
      if (Math.hypot(s.px - SANTA_POS.x, s.py - SANTA_POS.y) < 95) {
        setLunaDialog('Ho Ho Ho! Kumpulkan Kado & Kristal untuk menempa senjata legendaris Lembah Agung!');
        return;
      }
      const m = s.monsters.find((mon) => mon.hp > 0 && Math.hypot(s.px - mon.x, s.py - mon.y) < 115);
      if (m) {
        s.actionKind = 'chop';
        s.actionTimer = 0.28;
        const dmg = 14 + s.pickaxeLv * 4;
        m.hp = Math.max(0, m.hp - dmg);
        spawnParticles(m.x, m.y - 20, '#ff6b57', 10);
        addPopup(`-${dmg}`, m.x, m.y - 54, '#ff8070');
        if (m.hp === 0) {
          m.respawnAt = now + 12000;
          setGold((g) => g + 25);
          setXp((v) => v + 20);
          addPopup('+25 Emas • +20 XP', m.x, m.y - 74, '#f2c14e');
        }
        return;
      }
    } else if (Math.hypot(s.px - CAVE_EXIT.x, s.py - CAVE_EXIT.y) < 95) {
      toggleCave(false);
      return;
    }

    const pool = s.area === 'cave' ? s.caveNodes : s.owNodes;
    let best: ResourceNode | null = null;
    let bestD = 105;
    for (const n of pool) {
      if (n.hp <= 0) continue;
      const d = Math.hypot(s.px - n.x, s.py - n.y);
      if (d < bestD) { bestD = d; best = n; }
    }
    if (!best) return;

    const isTree = best.kind.startsWith('tree_');
    s.actionKind = isTree ? 'chop' : 'mine';
    s.actionTimer = 0.28;

    const rawPower = s.pickaxeLv;
    const hitDmg = s.area === 'cave' ? Math.min(rawPower, Math.max(1, Math.floor(best.maxHp / 3))) : rawPower;
    best.hp = Math.max(0, best.hp - hitDmg);
    best.shake = 0.25;
    setSta((v) => Math.max(0, v - 1));

    const pColor = isTree ? '#c89455' : best.kind === 'crystal' ? '#64e3ff' : best.kind === 'gold' ? '#ffd54f' : '#d0d8e0';
    spawnParticles(best.x, best.y - 24, pColor, 9);
    addPopup(`-${hitDmg}`, best.x, best.y - 52, '#fff8e7');

    if (best.hp === 0) {
      best.respawnAt = now + 18000;
      const bonus = s.area === 'cave' ? 1 : 0;
      const qty = 2 + bonus;
      setXp((v) => v + (best!.kind === 'crystal' ? 26 : best!.kind === 'gold' ? 18 : 10));
      setBag((b) => ({
        wood: b.wood + (isTree ? qty : 0),
        stone: b.stone + (best!.kind === 'stone' ? qty : 0),
        iron: b.iron + (best!.kind === 'iron' ? qty : 0),
        goldOre: b.goldOre + (best!.kind === 'gold' ? qty : 0),
        crystal: b.crystal + (best!.kind === 'crystal' ? qty : 0),
      }));
      const name = isTree ? 'Kayu' : best.kind === 'stone' ? 'Batu' : best.kind === 'iron' ? 'Bijih Besi' : best.kind === 'gold' ? 'Bijih Emas' : 'Kristal Murni';
      addPopup(`+${qty} ${name}`, best.x, best.y - 72, '#3ccb7f');
    }
  };

  useEffect(() => {
    const onKeyDown = (e: KeyboardEvent) => {
      const k = e.key.toLowerCase();
      stateRef.current.keys.add(k);
      if (k === ' ') { e.preventDefault(); triggerPrimaryAction(); }
    };
    const onKeyUp = (e: KeyboardEvent) => stateRef.current.keys.delete(e.key.toLowerCase());
    window.addEventListener('keydown', onKeyDown);
    window.addEventListener('keyup', onKeyUp);
    return () => {
      window.removeEventListener('keydown', onKeyDown);
      window.removeEventListener('keyup', onKeyUp);
    };
  }, []);

  useEffect(() => {
    const imgs: Record<string, HTMLImageElement> = {};
    const names = [
      'tex_grass.jpg', 'tex_snow.jpg', 'tex_sand.jpg', 'tex_cave.jpg',
      'spr_hero_down_0.webp', 'spr_hero_down_1.webp', 'spr_hero_down_2.webp', 'spr_hero_down_3.webp',
      'spr_hero_up_0.webp', 'spr_hero_up_1.webp', 'spr_hero_up_2.webp', 'spr_hero_up_3.webp',
      'spr_hero_left_0.webp', 'spr_hero_left_1.webp', 'spr_hero_left_2.webp', 'spr_hero_left_3.webp',
      'spr_hero_right_0.webp', 'spr_hero_right_1.webp', 'spr_hero_right_2.webp', 'spr_hero_right_3.webp',
      'spr_hero_mine_0.webp', 'spr_hero_mine_1.webp', 'spr_hero_chop_0.webp', 'spr_hero_chop_1.webp',
      'spr_tree_oak.webp', 'spr_tree_pine.webp', 'spr_tree_banyan.webp', 'spr_tree_new_3.webp',
      'spr_rock_stone.webp', 'spr_rock_ore.webp', 'spr_rock_gold.webp', 'spr_rock_crystal.webp',
      'spr_mine_entrance.webp', 'spr_mine_crate.webp',
      'spr_lamp_stone_on.webp', 'spr_lamp_crystal_on.webp', 'spr_lamp_royal_on.webp',
      'spr_house_lv12.webp', 'spr_house_lv5.webp', 'spr_bldg_forge_f0.webp', 'spr_bldg_windmill_f0.webp',
      'spr_stall_weapon.webp', 'spr_stall_magic.webp', 'spr_stall_produce.webp', 'spr_candi_altar.webp',
      'spr_mon_slime.webp', 'spr_mon_goblin.webp', 'spr_mon_golem.webp', 'spr_mon_wolf.webp',
      'spr_npc_elder.webp', 'spr_npc_merchant.webp', 'spr_npc_smith.webp', 'spr_npc_santa.webp',
      'spr_animal_cow.webp', 'spr_animal_sheep.webp', 'spr_animal_chicken.webp',
      'portrait_luna_happy.webp',
    ];
    for (const n of names) {
      const key = n.replace(/\.(webp|jpg)$/, '');
      const im = new Image();
      im.src = `./assets/${n}`;
      imgs[key] = im;
    }

    let raf = 0;
    let last = performance.now();

    const loop = (now: number) => {
      const dt = Math.min(0.05, (now - last) / 1000);
      last = now;
      const s = stateRef.current;
      s.t += dt;
      if (s.actionTimer > 0) s.actionTimer = Math.max(0, s.actionTimer - dt);

      let dx = s.joyX;
      let dy = s.joyY;
      if (s.keys.has('w') || s.keys.has('arrowup')) dy -= 1;
      if (s.keys.has('s') || s.keys.has('arrowdown')) dy += 1;
      if (s.keys.has('a') || s.keys.has('arrowleft')) dx -= 1;
      if (s.keys.has('d') || s.keys.has('arrowright')) dx += 1;
      const mag = Math.hypot(dx, dy);
      s.moving = mag > 0.05;
      if (s.moving) {
        const sprint = s.keys.has('shift') ? 1.45 : 1.0;
        const speed = 225 * sprint;
        const nx = dx / Math.max(1, mag);
        const ny = dy / Math.max(1, mag);
        s.facingX = nx;
        s.facingY = ny;
        const maxW = s.area === 'cave' ? CAVE_W - 70 : WORLD_W - 60;
        const maxH = s.area === 'cave' ? CAVE_H - 70 : WORLD_H - 60;
        s.px = Math.max(60, Math.min(maxW, s.px + nx * speed * dt));
        s.py = Math.max(60, Math.min(maxH, s.py + ny * speed * dt));
      }

      if (s.area === 'overworld') {
        const zn =
          s.px > 2350 && s.py < 950 ? 'Gletser Salju Utara' :
          s.px > 2200 && s.py > 1350 ? 'Savana Timur' :
          Math.hypot(s.px - 1600, s.py - 1050) < 380 ? 'Alun-Alun Lembah Agung' :
          'Padang Lembah Agung';
        setZoneName((prev) => (prev === zn ? prev : zn));
      }

      for (const n of [...s.owNodes, ...s.caveNodes]) {
        if (n.hp <= 0 && n.respawnAt > 0 && now >= n.respawnAt) { n.hp = n.maxHp; n.respawnAt = 0; }
        if (n.shake > 0) n.shake = Math.max(0, n.shake - dt);
      }
      for (const m of s.monsters) {
        if (m.hp <= 0 && m.respawnAt > 0 && now >= m.respawnAt) { m.hp = m.maxHp; m.respawnAt = 0; }
        else if (m.hp > 0) {
          m.x = m.homeX + Math.sin(s.t * 1.1 + m.homeX) * 45;
          m.y = m.homeY + Math.cos(s.t * 0.9 + m.homeY) * 30;
        }
      }

      s.particles = s.particles.filter((p) => {
        p.life += dt; p.x += p.vx * dt; p.y += p.vy * dt; p.vy += 150 * dt;
        return p.life < p.maxLife;
      });
      s.popups = s.popups.filter((p) => { p.life += dt; p.y -= 34 * dt; return p.life < 1.1; });

      // Target detection
      let target: { x: number; y: number; hostile: boolean; label: string } | null = null;
      if (s.area === 'overworld') {
        if (Math.hypot(s.px - CAVE_ENTRANCE.x, s.py - CAVE_ENTRANCE.y) < 105) target = { x: CAVE_ENTRANCE.x, y: CAVE_ENTRANCE.y, hostile: false, label: 'Masuk Gua' };
        else if (Math.hypot(s.px - LUNA_POS.x, s.py - LUNA_POS.y) < 95) target = { x: LUNA_POS.x, y: LUNA_POS.y, hostile: false, label: 'Bicara' };
        else if (Math.hypot(s.px - SANTA_POS.x, s.py - SANTA_POS.y) < 95) target = { x: SANTA_POS.x, y: SANTA_POS.y, hostile: false, label: 'Sinterklas' };
        else {
          const mon = s.monsters.find((m) => m.hp > 0 && Math.hypot(s.px - m.x, s.py - m.y) < 115);
          if (mon) target = { x: mon.x, y: mon.y, hostile: true, label: 'Serang' };
        }
      } else if (Math.hypot(s.px - CAVE_EXIT.x, s.py - CAVE_EXIT.y) < 95) {
        target = { x: CAVE_EXIT.x, y: CAVE_EXIT.y, hostile: false, label: 'Keluar' };
      }
      if (!target) {
        const pool = s.area === 'cave' ? s.caveNodes : s.owNodes;
        let best: ResourceNode | null = null;
        let bestD = 105;
        for (const n of pool) {
          if (n.hp <= 0) continue;
          const d = Math.hypot(s.px - n.x, s.py - n.y);
          if (d < bestD) { bestD = d; best = n; }
        }
        if (best) target = { x: best.x, y: best.y, hostile: false, label: best.kind.startsWith('tree_') ? 'Tebang' : 'Tambang' };
      }
      setTargetLabel((prev) => (prev === (target?.label ?? 'Aksi') ? prev : (target?.label ?? 'Aksi')));
      setTargetHostile((prev) => (prev === Boolean(target?.hostile) ? prev : Boolean(target?.hostile)));

      // Render Canvas
      const canvas = canvasRef.current;
      if (canvas) {
        const dpr = window.devicePixelRatio || 1;
        const w = canvas.clientWidth;
        const h = canvas.clientHeight;
        if (canvas.width !== Math.floor(w * dpr) || canvas.height !== Math.floor(h * dpr)) {
          canvas.width = Math.floor(w * dpr);
          canvas.height = Math.floor(h * dpr);
        }
        const ctx = canvas.getContext('2d')!;
        ctx.save();
        ctx.scale(dpr, dpr);

        const maxW = s.area === 'cave' ? CAVE_W : WORLD_W;
        const maxH = s.area === 'cave' ? CAVE_H : WORLD_H;
        const camX = Math.max(0, Math.min(maxW - w, s.px - w / 2));
        const camY = Math.max(0, Math.min(maxH - h, s.py - h / 2));
        ctx.translate(-camX, -camY);

        // Ground Texture
        const bgImg = s.area === 'cave' ? imgs.tex_cave : imgs.tex_grass;
        if (bgImg?.complete && bgImg.naturalWidth > 0) {
          const pat = ctx.createPattern(bgImg, 'repeat');
          if (pat) { ctx.fillStyle = pat; ctx.fillRect(0, 0, maxW, maxH); }
        } else {
          ctx.fillStyle = s.area === 'cave' ? '#1c202a' : '#3a6f42';
          ctx.fillRect(0, 0, maxW, maxH);
        }

        if (s.area === 'overworld') {
          if (imgs.tex_snow?.complete && imgs.tex_snow.naturalWidth > 0) {
            const pSnow = ctx.createPattern(imgs.tex_snow, 'repeat');
            if (pSnow) {
              ctx.save(); ctx.beginPath(); ctx.ellipse(2780, 480, 520, 460, 0, 0, Math.PI * 2);
              ctx.fillStyle = pSnow; ctx.fill(); ctx.restore();
            }
          }
          if (imgs.tex_sand?.complete && imgs.tex_sand.naturalWidth > 0) {
            const pSand = ctx.createPattern(imgs.tex_sand, 'repeat');
            if (pSand) {
              ctx.save(); ctx.beginPath(); ctx.ellipse(2680, 1750, 560, 420, 0, 0, Math.PI * 2);
              ctx.fillStyle = pSand; ctx.fill(); ctx.restore();
            }
          }
          // Alun-Alun stone plaza
          ctx.fillStyle = 'rgba(209, 186, 142, 0.86)';
          ctx.beginPath(); ctx.roundRect(1380, 920, 440, 310, 40); ctx.fill();
          ctx.strokeStyle = 'rgba(130, 98, 56, 0.72)'; ctx.lineWidth = 6; ctx.stroke();

          // Lake with ripples
          ctx.fillStyle = '#2587a1';
          ctx.beginPath(); ctx.ellipse(1580, 1560, 250, 125, 0, 0, Math.PI * 2); ctx.fill();
          ctx.strokeStyle = 'rgba(200, 248, 255, 0.55)'; ctx.lineWidth = 3;
          ctx.beginPath();
          ctx.ellipse(1580, 1560, 228 + Math.sin(s.t * 2.2) * 5, 110 + Math.sin(s.t * 2.2) * 3, 0, 0, Math.PI * 2);
          ctx.stroke();
        } else {
          ctx.strokeStyle = '#3b4259';
          ctx.lineWidth = 28;
          ctx.strokeRect(14, 14, CAVE_W - 28, CAVE_H - 28);
          ctx.fillStyle = 'rgba(242, 193, 78, 0.25)';
          ctx.beginPath(); ctx.arc(CAVE_EXIT.x, CAVE_EXIT.y, 44, 0, Math.PI * 2); ctx.fill();
          ctx.strokeStyle = '#f2c14e'; ctx.lineWidth = 3; ctx.stroke();
          ctx.fillStyle = '#fff8e7'; ctx.font = 'bold 12px system-ui'; ctx.textAlign = 'center';
          ctx.fillText('← Keluar Gua', CAVE_EXIT.x, CAVE_EXIT.y - 50);
        }

        // Rotating RPG Target Ring (under entities)
        if (target) {
          const ringR = 40 + Math.sin(s.t * 5.5) * 3;
          const col = target.hostile ? '#ff5252' : '#f2c14e';
          ctx.strokeStyle = col;
          ctx.lineWidth = 3.5;
          for (let seg = 0; seg < 4; seg++) {
            const startA = s.t * 1.4 + seg * (Math.PI / 2);
            ctx.beginPath(); ctx.arc(target.x, target.y, ringR, startA, startA + 0.9); ctx.stroke();
          }
        }

        // Collect all Y-sorted drawables!
        const drawables: { y: number; draw: () => void }[] = [];

        // Static props (houses, stalls, lamps, NPCs, livestock)
        const props = s.area === 'cave' ? CAVE_PROPS : VILLAGE_PROPS;
        for (const pr of props) {
          drawables.push({
            y: pr.y,
            draw: () => {
              ctx.fillStyle = 'rgba(0,0,0,0.28)';
              ctx.beginPath(); ctx.ellipse(pr.x, pr.y, pr.h * 0.34, pr.h * 0.12, 0, 0, Math.PI * 2); ctx.fill();
              drawSpriteCentered(ctx, imgs[pr.sprite], pr.x, pr.y + 6, pr.h);
              if (pr.label) {
                ctx.font = 'bold 11px system-ui'; ctx.textAlign = 'center';
                ctx.fillStyle = 'rgba(0,0,0,0.7)'; ctx.fillText(pr.label, pr.x + 1, pr.y - pr.h + 1);
                ctx.fillStyle = '#fff8e7'; ctx.fillText(pr.label, pr.x, pr.y - pr.h);
              }
            },
          });
        }

        // Luna & Santa in Overworld
        if (s.area === 'overworld') {
          drawables.push({
            y: LUNA_POS.y,
            draw: () => {
              ctx.fillStyle = 'rgba(0,0,0,0.3)';
              ctx.beginPath(); ctx.ellipse(LUNA_POS.x, LUNA_POS.y, 20, 8, 0, 0, Math.PI * 2); ctx.fill();
              drawSpriteCentered(ctx, imgs.portrait_luna_happy, LUNA_POS.x, LUNA_POS.y + 4, 68);
              ctx.font = 'bold 11px system-ui'; ctx.textAlign = 'center';
              ctx.fillStyle = '#ffd6e9'; ctx.fillText('Luna', LUNA_POS.x, LUNA_POS.y - 68);
            },
          });
          drawables.push({
            y: SANTA_POS.y,
            draw: () => {
              ctx.fillStyle = 'rgba(0,0,0,0.3)';
              ctx.beginPath(); ctx.ellipse(SANTA_POS.x, SANTA_POS.y, 22, 9, 0, 0, Math.PI * 2); ctx.fill();
              drawSpriteCentered(ctx, imgs.spr_npc_santa, SANTA_POS.x, SANTA_POS.y + 4, 78);
              ctx.font = 'bold 11px system-ui'; ctx.textAlign = 'center';
              ctx.fillStyle = '#ffdf6b'; ctx.fillText('Sinterklas', SANTA_POS.x, SANTA_POS.y - 78);
            },
          });

          for (const m of s.monsters) {
            if (m.hp <= 0) continue;
            drawables.push({
              y: m.y,
              draw: () => {
                ctx.fillStyle = 'rgba(0,0,0,0.3)';
                ctx.beginPath(); ctx.ellipse(m.x, m.y, 26, 10, 0, 0, Math.PI * 2); ctx.fill();
                drawSpriteCentered(ctx, imgs[m.sprite], m.x, m.y + 4, 72);
                ctx.fillStyle = 'rgba(0,0,0,0.65)'; ctx.fillRect(m.x - 24, m.y - 76, 48, 6);
                ctx.fillStyle = '#ff5252'; ctx.fillRect(m.x - 24, m.y - 76, 48 * (m.hp / m.maxHp), 6);
                ctx.fillStyle = '#fff'; ctx.font = 'bold 10px system-ui'; ctx.textAlign = 'center';
                ctx.fillText(m.name, m.x, m.y - 82);
              },
            });
          }
        }

        // Resource nodes (real trees & rocks)
        const pool = s.area === 'cave' ? s.caveNodes : s.owNodes;
        for (const n of pool) {
          if (n.hp <= 0) continue;
          const shakeX = n.shake > 0 ? Math.sin(s.t * 55) * 4 : 0;
          const sprKey =
            n.kind === 'tree_oak' ? 'spr_tree_oak' :
            n.kind === 'tree_pine' ? 'spr_tree_pine' :
            n.kind === 'tree_banyan' ? 'spr_tree_banyan' :
            n.kind === 'tree_sakura' ? 'spr_tree_new_3' :
            n.kind === 'crystal' ? 'spr_rock_crystal' :
            n.kind === 'gold' ? 'spr_rock_gold' :
            n.kind === 'iron' ? 'spr_rock_ore' : 'spr_rock_stone';
          const hSpr = n.kind.startsWith('tree_') ? 132 : 66;
          drawables.push({
            y: n.y,
            draw: () => {
              ctx.fillStyle = 'rgba(0,0,0,0.32)';
              ctx.beginPath(); ctx.ellipse(n.x, n.y, hSpr * 0.32, hSpr * 0.12, 0, 0, Math.PI * 2); ctx.fill();
              drawSpriteCentered(ctx, imgs[sprKey], n.x + shakeX, n.y + 6, hSpr);
              if (n.hp < n.maxHp) {
                ctx.fillStyle = 'rgba(0,0,0,0.7)'; ctx.fillRect(n.x - 24, n.y - hSpr - 6, 48, 6);
                ctx.fillStyle = '#3ccb7f'; ctx.fillRect(n.x - 24, n.y - hSpr - 6, 48 * (n.hp / n.maxHp), 6);
              }
            },
          });
        }

        // Player Hero (real directional animated sprite!)
        drawables.push({
          y: s.py,
          draw: () => {
            ctx.fillStyle = 'rgba(0,0,0,0.34)';
            ctx.beginPath(); ctx.ellipse(s.px, s.py, 22, 9, 0, 0, Math.PI * 2); ctx.fill();
            let heroKey = 'spr_hero_down_0';
            if (s.actionTimer > 0) {
              const f = Math.floor(s.t * 12) % 2;
              heroKey = s.actionKind === 'mine' ? `spr_hero_mine_${f}` : `spr_hero_chop_${f}`;
            } else {
              const dir =
                Math.abs(s.facingX) > Math.abs(s.facingY)
                  ? (s.facingX > 0 ? 'right' : 'left')
                  : (s.facingY < 0 ? 'up' : 'down');
              const frame = s.moving ? Math.floor(s.t * 9) % 4 : 0;
              heroKey = `spr_hero_${dir}_${frame}`;
            }
            drawSpriteCentered(ctx, imgs[heroKey], s.px, s.py + 4, 78);
            ctx.font = 'bold 11px system-ui'; ctx.textAlign = 'center';
            ctx.fillStyle = 'rgba(0,0,0,0.75)'; ctx.fillText('Petualang', s.px + 1, s.py - 78);
            ctx.fillStyle = '#fff8e7'; ctx.fillText('Petualang', s.px, s.py - 79);
          },
        });

        drawables.sort((a, b) => a.y - b.y);
        for (const d of drawables) d.draw();

        // Particles & Popups
        for (const p of s.particles) {
          ctx.globalAlpha = Math.max(0, 1 - p.life / p.maxLife);
          ctx.fillStyle = p.color;
          ctx.beginPath(); ctx.arc(p.x, p.y, p.size, 0, Math.PI * 2); ctx.fill();
        }
        ctx.globalAlpha = 1;
        for (const pop of s.popups) {
          ctx.globalAlpha = Math.max(0, 1 - pop.life / 1.1);
          ctx.font = 'bold 13px system-ui'; ctx.textAlign = 'center';
          ctx.fillStyle = '#000'; ctx.fillText(pop.text, pop.x + 1, pop.y + 1);
          ctx.fillStyle = pop.color; ctx.fillText(pop.text, pop.x, pop.y);
        }
        ctx.globalAlpha = 1;
        ctx.restore();

        if (s.area === 'overworld' && s.isNight) {
          ctx.fillStyle = 'rgba(10, 18, 40, 0.44)';
          ctx.fillRect(0, 0, w, h);
        }
      }

      // Minimap
      const mm = minimapRef.current;
      if (mm) {
        const mctx = mm.getContext('2d')!;
        const mw = mm.width;
        const mh = mm.height;
        mctx.fillStyle = s.area === 'cave' ? '#1c202a' : '#264a30';
        mctx.fillRect(0, 0, mw, mh);
        const scale = 0.08;
        const toMx = (wx: number) => mw / 2 + (wx - s.px) * scale;
        const toMy = (wy: number) => mh / 2 + (wy - s.py) * scale;

        const pool = s.area === 'cave' ? s.caveNodes : s.owNodes;
        for (const n of pool) {
          if (n.hp <= 0) continue;
          mctx.fillStyle = n.kind.startsWith('tree_') ? '#4caf50' : n.kind === 'crystal' ? '#64e3ff' : '#ffd54f';
          mctx.fillRect(toMx(n.x) - 2, toMy(n.y) - 2, 4, 4);
        }
        if (s.area === 'overworld') {
          for (const m of s.monsters) {
            if (m.hp <= 0) continue;
            mctx.fillStyle = '#ff5252';
            mctx.beginPath(); mctx.arc(toMx(m.x), toMy(m.y), 3, 0, Math.PI * 2); mctx.fill();
          }
        }
        mctx.fillStyle = 'rgba(242, 193, 78, 0.25)';
        const ang = Math.atan2(s.facingY, s.facingX);
        mctx.beginPath(); mctx.moveTo(mw / 2, mh / 2); mctx.arc(mw / 2, mh / 2, 24, ang - 0.5, ang + 0.5); mctx.closePath(); mctx.fill();
        mctx.fillStyle = '#ffffff'; mctx.beginPath(); mctx.arc(mw / 2, mh / 2, 4.5, 0, Math.PI * 2); mctx.fill();
        mctx.fillStyle = '#f2c14e'; mctx.beginPath(); mctx.arc(mw / 2, mh / 2, 2.5, 0, Math.PI * 2); mctx.fill();
      }

      raf = requestAnimationFrame(loop);
    };
    raf = requestAnimationFrame(loop);
    return () => cancelAnimationFrame(raf);
  }, []);

  const handleJoyPointer = (e: React.PointerEvent<HTMLDivElement>) => {
    const rect = e.currentTarget.getBoundingClientRect();
    const cx = rect.left + rect.width / 2;
    const cy = rect.top + rect.height / 2;
    const maxR = rect.width * 0.36;
    const dx = e.clientX - cx;
    const dy = e.clientY - cy;
    const dist = Math.hypot(dx, dy);
    const clampedX = dist > maxR ? (dx / dist) * maxR : dx;
    const clampedY = dist > maxR ? (dy / dist) * maxR : dy;
    stateRef.current.joyX = clampedX / maxR;
    stateRef.current.joyY = clampedY / maxR;
    setJoyKnob({ x: clampedX, y: clampedY, active: true });
  };

  const resetJoy = () => {
    stateRef.current.joyX = 0;
    stateRef.current.joyY = 0;
    setJoyKnob({ x: 0, y: 0, active: false });
  };

  return (
    <div className="game-shell">
      <canvas ref={canvasRef} className="world-canvas" />

      <div className="hud-top-left">
        <div className="hud-card">
          <div className="hud-row">
            <span className="hud-title">Lembah Agung Web</span>
            <span style={{ fontSize: 11, color: '#f2c14e', fontWeight: 700 }}>🪙 {gold} • XP {xp}</span>
          </div>
          <div className="bar-wrap">
            <div className="bar-line"><span style={{ width: 26, color: '#ff8070' }}>HP</span><div className="bar-track"><div className="bar-fill" style={{ width: `${(hp / 120) * 100}%`, background: '#ef5350' }} /></div></div>
            <div className="bar-line"><span style={{ width: 26, color: '#64b5f6' }}>MP</span><div className="bar-track"><div className="bar-fill" style={{ width: `${(mp / 80) * 100}%`, background: '#42a5f5' }} /></div></div>
            <div className="bar-line"><span style={{ width: 26, color: '#ffd54f' }}>STA</span><div className="bar-track"><div className="bar-fill" style={{ width: `${sta}%`, background: '#ffca28' }} /></div></div>
          </div>
          <div style={{ marginTop: 6, fontSize: 10, color: '#cfe3d2' }}>
            🪵 {bag.wood} · 🪨 {bag.stone} · ⛓️ {bag.iron} · 🥇 {bag.goldOre} · 💎 {bag.crystal}
          </div>
        </div>
        <div className="hud-zone-pill">
          <span style={{ color: '#3ccb7f' }}>●</span>
          <span>{zoneName}</span>
        </div>
      </div>

      <div className="hud-top-right">
        <div className="hud-btn-row">
          <button className="hud-btn" onClick={() => toggleCave(area !== 'cave')}>
            {area === 'cave' ? '← Keluar Gua' : '⛏️ Gua Tambang'}
          </button>
          <button className="hud-btn" onClick={() => setIsNight((v) => !v)}>
            {isNight ? '☀️ Siang' : '🌙 Malam'}
          </button>
          <button className="hud-btn" onClick={() => setPickaxeLv((v) => (v >= 5 ? 1 : v + 1))}>
            Pickaxe Lv.{pickaxeLv}
          </button>
          <button className="hud-btn" onClick={() => { setSta(100); setHp(120); }}>
            🍎 Pulih
          </button>
        </div>
        <div className="minimap-box">
          <canvas ref={minimapRef} width={144} height={96} />
        </div>
      </div>

      {lunaDialog && (
        <div className="luna-dialog" onClick={() => setLunaDialog(null)}>
          <img src="./assets/portrait_luna_happy.webp" alt="Luna" className="luna-portrait" />
          <div className="luna-text-col">
            <div className="luna-header">
              <span className="luna-name">Luna</span>
              <span className="luna-close">Tutup ✕</span>
            </div>
            <div className="luna-body">{lunaDialog}</div>
          </div>
        </div>
      )}

      <div
        className="joystick-zone"
        onPointerDown={(e) => { e.currentTarget.setPointerCapture(e.pointerId); handleJoyPointer(e); }}
        onPointerMove={(e) => { if (e.buttons > 0) handleJoyPointer(e); }}
        onPointerUp={resetJoy}
        onPointerCancel={resetJoy}
      >
        <img src="./assets/ui_joy_base.webp" alt="Analog" style={{ width: '100%', height: '100%', opacity: joyKnob.active ? 0.9 : 0.72, pointerEvents: 'none' }} />
        <img
          src="./assets/ui_joy_knob.webp"
          alt=""
          style={{
            position: 'absolute',
            width: joyKnob.active ? 52 : 48,
            height: joyKnob.active ? 52 : 48,
            transform: `translate(${joyKnob.x}px, ${joyKnob.y}px)`,
            opacity: joyKnob.active ? 0.96 : 0.8,
            pointerEvents: 'none',
          }}
        />
      </div>

      <div className="action-cluster">
        <button className="action-btn-sm" onClick={() => setLunaDialog('Hai! Semua bangunan, pohon, batu, dan karakter kini memakai sprite asli Lembah Agung!')}>
          Luna
        </button>
        <button className={`action-btn ${targetHostile ? 'hostile' : ''}`} onClick={triggerPrimaryAction}>
          {targetLabel}
        </button>
      </div>
    </div>
  );
}
