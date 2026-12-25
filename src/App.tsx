import React, { useEffect, useRef, useState } from 'react';

type Area = 'overworld' | 'cave';
type NodeKind = 'tree' | 'stone' | 'iron' | 'gold' | 'crystal';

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
  x: number;
  y: number;
  homeX: number;
  homeY: number;
  hp: number;
  maxHp: number;
  color: string;
  respawnAt: number;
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
const LUNA_POS = { x: 1510, y: 1020 };
const SANTA_POS = { x: 1710, y: 1060 };

function createOverworldNodes(): ResourceNode[] {
  const list: ResourceNode[] = [];
  const trees = [
    [1180, 760], [1260, 880], [1120, 1180], [1340, 1340], [1890, 1280],
    [1980, 960], [920, 920], [820, 1240], [2280, 1180], [2440, 860],
  ];
  trees.forEach(([x, y], i) => {
    list.push({ id: `tree_${i}`, kind: 'tree', x, y, hp: 6, maxHp: 6, respawnAt: 0, shake: 0 });
  });
  const rocks: [NodeKind, number, number, number][] = [
    ['stone', 1940, 760, 6], ['stone', 2180, 740, 6],
    ['iron', 2320, 620, 8], ['gold', 2620, 520, 10],
    ['crystal', 2840, 420, 12],
  ];
  rocks.forEach(([kind, x, y, hp], i) => {
    list.push({ id: `ow_ore_${i}`, kind, x, y, hp, maxHp: hp, respawnAt: 0, shake: 0 });
  });
  return list;
}

function createCaveNodes(): ResourceNode[] {
  const defs: [NodeKind, number, number, number][] = [
    ['stone', 480, 840, 12], ['stone', 1120, 840, 12], ['stone', 800, 760, 12],
    ['iron', 340, 620, 16], ['iron', 560, 580, 16], ['iron', 1040, 580, 16], ['iron', 1260, 620, 16],
    ['gold', 460, 380, 22], ['gold', 800, 440, 22], ['gold', 1140, 380, 22],
    ['crystal', 640, 220, 30], ['crystal', 960, 220, 30], ['crystal', 800, 180, 30],
  ];
  return defs.map(([kind, x, y, hp], i) => ({
    id: `cave_${kind}_${i}`,
    kind,
    x,
    y,
    hp,
    maxHp: hp,
    respawnAt: 0,
    shake: 0,
  }));
}

function createMonsters(): Monster[] {
  return [
    { id: 'm1', name: 'Slime Rimba', x: 1050, y: 1480, homeX: 1050, homeY: 1480, hp: 45, maxHp: 45, color: '#4ce896', respawnAt: 0 },
    { id: 'm2', name: 'Goblin Kado', x: 2150, y: 1450, homeX: 2150, homeY: 1450, hp: 65, maxHp: 65, color: '#ff6b57', respawnAt: 0 },
    { id: 'm3', name: 'Slime Salju', x: 2560, y: 640, homeX: 2560, homeY: 640, hp: 80, maxHp: 80, color: '#7ee8ff', respawnAt: 0 },
  ];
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
    'Selamat datang di Lembah Agung Web Edition! Gunakan WASD atau Analog untuk berjalan, dan tombol Aksi / Spasi untuk menambang atau menyapa.'
  );
  const [targetLabel, setTargetLabel] = useState('Aksi');
  const [targetHostile, setTargetHostile] = useState(false);
  const [joyKnob, setJoyKnob] = useState({ x: 0, y: 0, active: false });

  const stateRef = useRef({
    area: 'overworld' as Area,
    px: 1600,
    py: 1120,
    facingX: 0,
    facingY: 1,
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

  useEffect(() => {
    stateRef.current.isNight = isNight;
  }, [isNight]);

  useEffect(() => {
    stateRef.current.pickaxeLv = pickaxeLv;
  }, [pickaxeLv]);

  const spawnParticles = (x: number, y: number, color: string, count = 8) => {
    const s = stateRef.current;
    for (let i = 0; i < count; i++) {
      const ang = (Math.PI * 2 * i) / count + Math.random() * 0.5;
      const spd = 45 + Math.random() * 85;
      s.particles.push({
        x,
        y,
        vx: Math.cos(ang) * spd,
        vy: Math.sin(ang) * spd - 20,
        life: 0,
        maxLife: 0.45 + Math.random() * 0.25,
        color,
        size: 3 + Math.random() * 2.5,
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
    addPopup(enter ? 'Masuk Gua Tambang' : 'Keluar ke Lembah Agung', s.px, s.py - 45, '#f2c14e');
  };

  const triggerPrimaryAction = () => {
    const s = stateRef.current;
    const now = performance.now();

    if (s.area === 'overworld') {
      if (Math.hypot(s.px - CAVE_ENTRANCE.x, s.py - CAVE_ENTRANCE.y) < 95) {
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
      // Check nearby monster
      const m = s.monsters.find((mon) => mon.hp > 0 && Math.hypot(s.px - mon.x, s.py - mon.y) < 110);
      if (m) {
        const dmg = 14 + s.pickaxeLv * 4;
        m.hp = Math.max(0, m.hp - dmg);
        spawnParticles(m.x, m.y, '#ff6b57', 10);
        addPopup(`-${dmg}`, m.x, m.y - 34, '#ff8070');
        if (m.hp === 0) {
          m.respawnAt = now + 12000;
          setGold((g) => g + 25);
          setXp((v) => v + 20);
          addPopup('+25 Emas • +20 XP', m.x, m.y - 54, '#f2c14e');
        }
        return;
      }
    } else {
      if (Math.hypot(s.px - CAVE_EXIT.x, s.py - CAVE_EXIT.y) < 95) {
        toggleCave(false);
        return;
      }
    }

    // Check resource nodes
    const pool = s.area === 'cave' ? s.caveNodes : s.owNodes;
    let best: ResourceNode | null = null;
    let bestD = 98;
    for (const n of pool) {
      if (n.hp <= 0) continue;
      const d = Math.hypot(s.px - n.x, s.py - n.y);
      if (d < bestD) {
        bestD = d;
        best = n;
      }
    }
    if (!best) return;

    const rawPower = s.pickaxeLv;
    const hitDmg = s.area === 'cave' ? Math.min(rawPower, Math.max(1, Math.floor(best.maxHp / 3))) : rawPower;
    best.hp = Math.max(0, best.hp - hitDmg);
    best.shake = 0.25;
    setSta((v) => Math.max(0, v - 1));

    const pColor =
      best.kind === 'tree' ? '#c89455' :
      best.kind === 'crystal' ? '#64e3ff' :
      best.kind === 'gold' ? '#ffd54f' : '#d0d8e0';
    spawnParticles(best.x, best.y - 10, pColor, 9);
    addPopup(`-${hitDmg}`, best.x, best.y - 32, '#fff8e7');

    if (best.hp === 0) {
      best.respawnAt = now + 18000;
      const bonus = s.area === 'cave' ? 1 : 0;
      const qty = 2 + bonus;
      setXp((v) => v + (best!.kind === 'crystal' ? 26 : best!.kind === 'gold' ? 18 : 10));
      setBag((b) => ({
        wood: b.wood + (best!.kind === 'tree' ? qty : 0),
        stone: b.stone + (best!.kind === 'stone' ? qty : 0),
        iron: b.iron + (best!.kind === 'iron' ? qty : 0),
        goldOre: b.goldOre + (best!.kind === 'gold' ? qty : 0),
        crystal: b.crystal + (best!.kind === 'crystal' ? qty : 0),
      }));
      const names: Record<NodeKind, string> = {
        tree: 'Kayu',
        stone: 'Batu',
        iron: 'Bijih Besi',
        gold: 'Bijih Emas',
        crystal: 'Kristal Murni',
      };
      addPopup(`+${qty} ${names[best.kind]}`, best.x, best.y - 52, '#3ccb7f');
    }
  };

  useEffect(() => {
    const onKeyDown = (e: KeyboardEvent) => {
      const k = e.key.toLowerCase();
      stateRef.current.keys.add(k);
      if (k === ' ') {
        e.preventDefault();
        triggerPrimaryAction();
      }
    };
    const onKeyUp = (e: KeyboardEvent) => {
      stateRef.current.keys.delete(e.key.toLowerCase());
    };
    window.addEventListener('keydown', onKeyDown);
    window.addEventListener('keyup', onKeyUp);
    return () => {
      window.removeEventListener('keydown', onKeyDown);
      window.removeEventListener('keyup', onKeyUp);
    };
  }, []);

  useEffect(() => {
    const imgs: Record<string, HTMLImageElement> = {};
    const load = (key: string, src: string) => {
      const im = new Image();
      im.src = src;
      imgs[key] = im;
    };
    load('grass', './assets/tex_grass.jpg');
    load('snow', './assets/tex_snow.jpg');
    load('sand', './assets/tex_sand.jpg');
    load('cave', './assets/tex_cave.jpg');
    load('santa', './assets/spr_npc_santa.webp');
    load('luna', './assets/portrait_luna_happy.webp');

    let raf = 0;
    let last = performance.now();

    const loop = (now: number) => {
      const dt = Math.min(0.05, (now - last) / 1000);
      last = now;
      const s = stateRef.current;
      s.t += dt;

      // Movement
      let dx = s.joyX;
      let dy = s.joyY;
      if (s.keys.has('w') || s.keys.has('arrowup')) dy -= 1;
      if (s.keys.has('s') || s.keys.has('arrowdown')) dy += 1;
      if (s.keys.has('a') || s.keys.has('arrowleft')) dx -= 1;
      if (s.keys.has('d') || s.keys.has('arrowright')) dx += 1;
      const mag = Math.hypot(dx, dy);
      if (mag > 0.05) {
        const sprint = s.keys.has('shift') ? 1.45 : 1.0;
        const speed = 220 * sprint;
        const nx = dx / Math.max(1, mag);
        const ny = dy / Math.max(1, mag);
        s.facingX = nx;
        s.facingY = ny;
        const maxW = s.area === 'cave' ? CAVE_W - 70 : WORLD_W - 60;
        const maxH = s.area === 'cave' ? CAVE_H - 70 : WORLD_H - 60;
        s.px = Math.max(60, Math.min(maxW, s.px + nx * speed * dt));
        s.py = Math.max(60, Math.min(maxH, s.py + ny * speed * dt));
      }

      // Zone name
      if (s.area === 'overworld') {
        const zn =
          s.px > 2350 && s.py < 950 ? 'Gletser Salju Utara' :
          s.px > 2200 && s.py > 1350 ? 'Savana Timur' :
          Math.hypot(s.px - 1600, s.py - 1100) < 360 ? 'Alun-Alun Lembah Agung' :
          'Padang Lembah Agung';
        setZoneName((prev) => (prev === zn ? prev : zn));
      }

      // Respawns & timers
      for (const n of [...s.owNodes, ...s.caveNodes]) {
        if (n.hp <= 0 && n.respawnAt > 0 && now >= n.respawnAt) {
          n.hp = n.maxHp;
          n.respawnAt = 0;
        }
        if (n.shake > 0) n.shake = Math.max(0, n.shake - dt);
      }
      for (const m of s.monsters) {
        if (m.hp <= 0 && m.respawnAt > 0 && now >= m.respawnAt) {
          m.hp = m.maxHp;
          m.respawnAt = 0;
        } else if (m.hp > 0) {
          m.x = m.homeX + Math.sin(s.t * 1.1 + m.homeX) * 45;
          m.y = m.homeY + Math.cos(s.t * 0.9 + m.homeY) * 30;
        }
      }

      // Particles & popups
      s.particles = s.particles.filter((p) => {
        p.life += dt;
        p.x += p.vx * dt;
        p.y += p.vy * dt;
        p.vy += 150 * dt;
        return p.life < p.maxLife;
      });
      s.popups = s.popups.filter((p) => {
        p.life += dt;
        p.y -= 34 * dt;
        return p.life < 1.1;
      });

      // Find nearest target for HUD & target ring
      let target: { x: number; y: number; hostile: boolean; label: string } | null = null;
      if (s.area === 'overworld') {
        if (Math.hypot(s.px - CAVE_ENTRANCE.x, s.py - CAVE_ENTRANCE.y) < 95) {
          target = { x: CAVE_ENTRANCE.x, y: CAVE_ENTRANCE.y, hostile: false, label: 'Masuk Gua' };
        } else if (Math.hypot(s.px - LUNA_POS.x, s.py - LUNA_POS.y) < 95) {
          target = { x: LUNA_POS.x, y: LUNA_POS.y, hostile: false, label: 'Bicara' };
        } else if (Math.hypot(s.px - SANTA_POS.x, s.py - SANTA_POS.y) < 95) {
          target = { x: SANTA_POS.x, y: SANTA_POS.y, hostile: false, label: 'Sinterklas' };
        } else {
          const mon = s.monsters.find((m) => m.hp > 0 && Math.hypot(s.px - m.x, s.py - m.y) < 110);
          if (mon) target = { x: mon.x, y: mon.y, hostile: true, label: 'Serang' };
        }
      } else if (Math.hypot(s.px - CAVE_EXIT.x, s.py - CAVE_EXIT.y) < 95) {
        target = { x: CAVE_EXIT.x, y: CAVE_EXIT.y, hostile: false, label: 'Keluar' };
      }
      if (!target) {
        const pool = s.area === 'cave' ? s.caveNodes : s.owNodes;
        let best: ResourceNode | null = null;
        let bestD = 98;
        for (const n of pool) {
          if (n.hp <= 0) continue;
          const d = Math.hypot(s.px - n.x, s.py - n.y);
          if (d < bestD) {
            bestD = d;
            best = n;
          }
        }
        if (best) {
          target = { x: best.x, y: best.y, hostile: false, label: best.kind === 'tree' ? 'Tebang' : 'Tambang' };
        }
      }
      setTargetLabel((prev) => (prev === (target?.label ?? 'Aksi') ? prev : (target?.label ?? 'Aksi')));
      setTargetHostile((prev) => (prev === Boolean(target?.hostile) ? prev : Boolean(target?.hostile)));

      // Render main canvas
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

        // Background texture
        const bgImg = s.area === 'cave' ? imgs.cave : imgs.grass;
        if (bgImg && bgImg.complete && bgImg.naturalWidth > 0) {
          const pat = ctx.createPattern(bgImg, 'repeat');
          if (pat) {
            ctx.fillStyle = pat;
            ctx.fillRect(0, 0, maxW, maxH);
          }
        } else {
          ctx.fillStyle = s.area === 'cave' ? '#1c202a' : '#3a6f42';
          ctx.fillRect(0, 0, maxW, maxH);
        }

        if (s.area === 'overworld') {
          // Snow & Savanna biome patches
          if (imgs.snow?.complete && imgs.snow.naturalWidth > 0) {
            const pSnow = ctx.createPattern(imgs.snow, 'repeat');
            if (pSnow) {
              ctx.save();
              ctx.beginPath();
              ctx.ellipse(2780, 480, 520, 460, 0, 0, Math.PI * 2);
              ctx.fillStyle = pSnow;
              ctx.fill();
              ctx.restore();
            }
          }
          if (imgs.sand?.complete && imgs.sand.naturalWidth > 0) {
            const pSand = ctx.createPattern(imgs.sand, 'repeat');
            if (pSand) {
              ctx.save();
              ctx.beginPath();
              ctx.ellipse(2680, 1750, 560, 420, 0, 0, Math.PI * 2);
              ctx.fillStyle = pSand;
              ctx.fill();
              ctx.restore();
            }
          }

          // Village Alun-Alun & roads
          ctx.fillStyle = 'rgba(209, 186, 142, 0.85)';
          ctx.beginPath();
          ctx.roundRect(1420, 960, 360, 260, 36);
          ctx.fill();
          ctx.strokeStyle = 'rgba(130, 98, 56, 0.7)';
          ctx.lineWidth = 6;
          ctx.stroke();

          // Lake with ripples
          ctx.fillStyle = '#2a8fa8';
          ctx.beginPath();
          ctx.ellipse(1580, 1520, 240, 125, 0, 0, Math.PI * 2);
          ctx.fill();
          ctx.strokeStyle = 'rgba(200, 248, 255, 0.55)';
          ctx.lineWidth = 3;
          ctx.beginPath();
          ctx.ellipse(1580, 1520, 220 + Math.sin(s.t * 2.2) * 5, 110 + Math.sin(s.t * 2.2) * 3, 0, 0, Math.PI * 2);
          ctx.stroke();

          // Cave entrance
          ctx.fillStyle = '#252936';
          ctx.beginPath();
          ctx.arc(CAVE_ENTRANCE.x, CAVE_ENTRANCE.y, 44, Math.PI, 0);
          ctx.lineTo(CAVE_ENTRANCE.x + 44, CAVE_ENTRANCE.y + 18);
          ctx.lineTo(CAVE_ENTRANCE.x - 44, CAVE_ENTRANCE.y + 18);
          ctx.closePath();
          ctx.fill();
          ctx.strokeStyle = '#64e3ff';
          ctx.lineWidth = 3;
          ctx.stroke();
          ctx.fillStyle = '#fff8e7';
          ctx.font = 'bold 12px system-ui';
          ctx.textAlign = 'center';
          ctx.fillText('Gua Tambang', CAVE_ENTRANCE.x, CAVE_ENTRANCE.y - 52);

          // Luna & Santa NPCs
          const drawNpc = (x: number, y: number, name: string, color: string, img?: HTMLImageElement) => {
            ctx.fillStyle = 'rgba(0,0,0,0.32)';
            ctx.beginPath();
            ctx.ellipse(x, y + 18, 20, 9, 0, 0, Math.PI * 2);
            ctx.fill();
            if (img && img.complete && img.naturalWidth > 0) {
              ctx.drawImage(img, x - 24, y - 34, 48, 52);
            } else {
              ctx.fillStyle = color;
              ctx.beginPath();
              ctx.arc(x, y - 4, 18, 0, Math.PI * 2);
              ctx.fill();
            }
            ctx.fillStyle = '#fff8e7';
            ctx.font = 'bold 11px system-ui';
            ctx.textAlign = 'center';
            ctx.fillText(name, x, y - 40);
          };
          drawNpc(LUNA_POS.x, LUNA_POS.y, 'Luna', '#ffd6e9', imgs.luna);
          drawNpc(SANTA_POS.x, SANTA_POS.y, 'Sinterklas', '#ff5252', imgs.santa);

          // Monsters
          for (const m of s.monsters) {
            if (m.hp <= 0) continue;
            ctx.fillStyle = 'rgba(0,0,0,0.3)';
            ctx.beginPath();
            ctx.ellipse(m.x, m.y + 16, 22, 10, 0, 0, Math.PI * 2);
            ctx.fill();
            ctx.fillStyle = m.color;
            ctx.beginPath();
            ctx.arc(m.x, m.y, 20, 0, Math.PI * 2);
            ctx.fill();
            // HP bar
            ctx.fillStyle = 'rgba(0,0,0,0.6)';
            ctx.fillRect(m.x - 24, m.y - 32, 48, 6);
            ctx.fillStyle = '#ff5252';
            ctx.fillRect(m.x - 24, m.y - 32, 48 * (m.hp / m.maxHp), 6);
            ctx.fillStyle = '#fff';
            ctx.font = 'bold 10px system-ui';
            ctx.textAlign = 'center';
            ctx.fillText(m.name, m.x, m.y - 38);
          }
        } else {
          // Cave walls & warm crystal lamps
          ctx.strokeStyle = '#3b4259';
          ctx.lineWidth = 28;
          ctx.strokeRect(14, 14, CAVE_W - 28, CAVE_H - 28);
          // Exit gate
          ctx.fillStyle = 'rgba(242, 193, 78, 0.25)';
          ctx.beginPath();
          ctx.arc(CAVE_EXIT.x, CAVE_EXIT.y, 42, 0, Math.PI * 2);
          ctx.fill();
          ctx.strokeStyle = '#f2c14e';
          ctx.lineWidth = 3;
          ctx.stroke();
          ctx.fillStyle = '#fff8e7';
          ctx.font = 'bold 12px system-ui';
          ctx.textAlign = 'center';
          ctx.fillText('← Keluar Gua', CAVE_EXIT.x, CAVE_EXIT.y - 48);
        }

        // Resource nodes (with two-stage shadow + HP bar when damaged)
        const pool = s.area === 'cave' ? s.caveNodes : s.owNodes;
        for (const n of pool) {
          if (n.hp <= 0) continue;
          const shakeX = n.shake > 0 ? Math.sin(s.t * 55) * 4 : 0;
          ctx.fillStyle = 'rgba(0,0,0,0.34)';
          ctx.beginPath();
          ctx.ellipse(n.x, n.y + 18, 26, 11, 0, 0, Math.PI * 2);
          ctx.fill();

          if (n.kind === 'tree') {
            ctx.fillStyle = '#6d4c31';
            ctx.fillRect(n.x - 7 + shakeX, n.y - 8, 14, 26);
            ctx.fillStyle = '#2d7a43';
            ctx.beginPath();
            ctx.arc(n.x + shakeX, n.y - 24, 28, 0, Math.PI * 2);
            ctx.fill();
          } else {
            const col =
              n.kind === 'crystal' ? '#64e3ff' :
              n.kind === 'gold' ? '#f2c14e' :
              n.kind === 'iron' ? '#b0bec5' : '#8d99a6';
            ctx.fillStyle = '#474f5e';
            ctx.beginPath();
            ctx.ellipse(n.x + shakeX, n.y, 24, 18, 0, 0, Math.PI * 2);
            ctx.fill();
            ctx.fillStyle = col;
            ctx.beginPath();
            ctx.arc(n.x - 6 + shakeX, n.y - 5, 7, 0, Math.PI * 2);
            ctx.arc(n.x + 8 + shakeX, n.y + 2, 6, 0, Math.PI * 2);
            ctx.fill();
          }

          if (n.hp < n.maxHp) {
            ctx.fillStyle = 'rgba(0,0,0,0.65)';
            ctx.fillRect(n.x - 22, n.y - 36, 44, 6);
            ctx.fillStyle = '#3ccb7f';
            ctx.fillRect(n.x - 22, n.y - 36, 44 * (n.hp / n.maxHp), 6);
          }
        }

        // Rotating RPG Target Ring
        if (target) {
          const ringR = 38 + Math.sin(s.t * 5.5) * 3;
          const col = target.hostile ? '#ff5252' : '#f2c14e';
          ctx.strokeStyle = col;
          ctx.lineWidth = 3.5;
          for (let seg = 0; seg < 4; seg++) {
            const startA = s.t * 1.4 + seg * (Math.PI / 2);
            ctx.beginPath();
            ctx.arc(target.x, target.y + 8, ringR, startA, startA + 0.9);
            ctx.stroke();
          }
        }

        // Player (two-stage grounded shadow + aura + hero)
        ctx.fillStyle = 'rgba(0,0,0,0.36)';
        ctx.beginPath();
        ctx.ellipse(s.px, s.py + 18, 22, 10, 0, 0, Math.PI * 2);
        ctx.fill();
        ctx.fillStyle = '#3ccb7f';
        ctx.beginPath();
        ctx.arc(s.px, s.py - 4, 18, 0, Math.PI * 2);
        ctx.fill();
        ctx.strokeStyle = '#f2c14e';
        ctx.lineWidth = 3;
        ctx.stroke();
        ctx.fillStyle = '#fff8e7';
        ctx.font = 'bold 11px system-ui';
        ctx.textAlign = 'center';
        ctx.fillText('Petualang', s.px, s.py - 30);

        // Particles
        for (const p of s.particles) {
          const a = Math.max(0, 1 - p.life / p.maxLife);
          ctx.globalAlpha = a;
          ctx.fillStyle = p.color;
          ctx.beginPath();
          ctx.arc(p.x, p.y, p.size, 0, Math.PI * 2);
          ctx.fill();
        }
        ctx.globalAlpha = 1;

        // Floating popups
        for (const pop of s.popups) {
          ctx.globalAlpha = Math.max(0, 1 - pop.life / 1.1);
          ctx.font = 'bold 13px system-ui';
          ctx.textAlign = 'center';
          ctx.fillStyle = '#000';
          ctx.fillText(pop.text, pop.x + 1, pop.y + 1);
          ctx.fillStyle = pop.color;
          ctx.fillText(pop.text, pop.x, pop.y);
        }
        ctx.globalAlpha = 1;
        ctx.restore();

        // Day/Night overlay (only in overworld)
        if (s.area === 'overworld' && s.isNight) {
          ctx.fillStyle = 'rgba(10, 18, 40, 0.45)';
          ctx.fillRect(0, 0, w, h);
        }
      }

      // Render Local Radar Minimap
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
          mctx.fillStyle = n.kind === 'tree' ? '#4caf50' : n.kind === 'crystal' ? '#64e3ff' : '#ffd54f';
          mctx.fillRect(toMx(n.x) - 2, toMy(n.y) - 2, 4, 4);
        }
        if (s.area === 'overworld') {
          for (const m of s.monsters) {
            if (m.hp <= 0) continue;
            mctx.fillStyle = '#ff5252';
            mctx.beginPath();
            mctx.arc(toMx(m.x), toMy(m.y), 3, 0, Math.PI * 2);
            mctx.fill();
          }
        }
        // Player arrow + golden vision cone
        mctx.fillStyle = 'rgba(242, 193, 78, 0.25)';
        const ang = Math.atan2(s.facingY, s.facingX);
        mctx.beginPath();
        mctx.moveTo(mw / 2, mh / 2);
        mctx.arc(mw / 2, mh / 2, 24, ang - 0.5, ang + 0.5);
        mctx.closePath();
        mctx.fill();
        mctx.fillStyle = '#ffffff';
        mctx.beginPath();
        mctx.arc(mw / 2, mh / 2, 4.5, 0, Math.PI * 2);
        mctx.fill();
        mctx.fillStyle = '#f2c14e';
        mctx.beginPath();
        mctx.arc(mw / 2, mh / 2, 2.5, 0, Math.PI * 2);
        mctx.fill();
      }

      raf = requestAnimationFrame(loop);
    };
    raf = requestAnimationFrame(loop);
    return () => cancelAnimationFrame(raf);
  }, []);

  // Touch/Pointer Virtual Joystick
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

      {/* Top-Left HUD */}
      <div className="hud-top-left">
        <div className="hud-card">
          <div className="hud-row">
            <span className="hud-title">Lembah Agung Web</span>
            <span style={{ fontSize: 11, color: '#f2c14e', fontWeight: 700 }}>🪙 {gold} • XP {xp}</span>
          </div>
          <div className="bar-wrap">
            <div className="bar-line">
              <span style={{ width: 26, color: '#ff8070' }}>HP</span>
              <div className="bar-track"><div className="bar-fill" style={{ width: `${(hp / 120) * 100}%`, background: '#ef5350' }} /></div>
            </div>
            <div className="bar-line">
              <span style={{ width: 26, color: '#64b5f6' }}>MP</span>
              <div className="bar-track"><div className="bar-fill" style={{ width: `${(mp / 80) * 100}%`, background: '#42a5f5' }} /></div>
            </div>
            <div className="bar-line">
              <span style={{ width: 26, color: '#ffd54f' }}>STA</span>
              <div className="bar-track"><div className="bar-fill" style={{ width: `${sta}%`, background: '#ffca28' }} /></div>
            </div>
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

      {/* Top-Right HUD + Minimap */}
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

      {/* Luna Dialog Bubble (Cream Terang + Teks Hitam) */}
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

      {/* Virtual Analog Joystick */}
      <div
        className="joystick-zone"
        onPointerDown={(e) => {
          e.currentTarget.setPointerCapture(e.pointerId);
          handleJoyPointer(e);
        }}
        onPointerMove={(e) => {
          if (e.buttons > 0) handleJoyPointer(e);
        }}
        onPointerUp={resetJoy}
        onPointerCancel={resetJoy}
      >
        <img
          src="./assets/ui_joy_base.webp"
          alt="Analog"
          style={{ width: '100%', height: '100%', opacity: joyKnob.active ? 0.9 : 0.72, pointerEvents: 'none' }}
        />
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

      {/* Action Buttons */}
      <div className="action-cluster">
        <button className="action-btn-sm" onClick={() => setLunaDialog('Hai! Ada yang bisa Luna bantu hari ini? Coba jelajahi Gua Tambang untuk mencari Kristal Murni!')}>
          Luna
        </button>
        <button
          className={`action-btn ${targetHostile ? 'hostile' : ''}`}
          onClick={triggerPrimaryAction}
        >
          {targetLabel}
        </button>
      </div>
    </div>
  );
}
