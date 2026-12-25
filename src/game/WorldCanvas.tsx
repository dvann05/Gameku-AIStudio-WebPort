import React, { useEffect, useRef } from 'react';
import { CHRISTMAS_EVENT, MONSTER_SPECIES, RAID_BOSSES } from '../data/combatCatalog';
import { CROP_BY_ID, VILLAGE_NPCS } from '../data/gameCatalog';
import type { Facing, PlayerSave, WorldMonster, WorldResourceNode } from '../data/types';
import { getFurnitureSheetCoords, spriteAtlas } from './spriteAtlas';
import type { SimRuntime } from './useGameEngine';
import {
  CHRISTMAS_DECOR_TREES,
  CHRISTMAS_SNOWMEN,
  getEstateBounds,
  HOUSE_INTERIOR_BOUNDS,
  MINE_ENTRANCES,
  MINING_CAVE_BOUNDS,
  WORLD_BOUNDS,
  WORLD_KIOSKS,
} from './worldLayout';

interface WorldCanvasProps {
  simRef: React.MutableRefObject<SimRuntime>;
  save: PlayerSave;
  onCanvasTap?: () => void;
}

function facingToRow(facing: Facing): number {
  switch (facing) {
    case 'DOWN': return 0;
    case 'UP': return 1;
    case 'LEFT': return 2;
    case 'RIGHT': return 3;
  }
}

function drawGroundedShadow(ctx: CanvasRenderingContext2D, cx: number, footY: number, rx: number, ry: number, alpha = 0.34) {
  ctx.save();
  ctx.fillStyle = `rgba(12, 22, 16, ${alpha})`;
  ctx.beginPath();
  ctx.ellipse(cx, footY, rx, ry, 0, 0, Math.PI * 2);
  ctx.fill();
  ctx.restore();
}

function drawNameplate(ctx: CanvasRenderingContext2D, x: number, y: number, text: string, bg = 'rgba(58, 36, 20, 0.78)', fg = '#FFF7E4') {
  ctx.save();
  ctx.font = '700 11px "Plus Jakarta Sans", sans-serif';
  const w = ctx.measureText(text).width + 14;
  ctx.fillStyle = bg;
  ctx.beginPath();
  ctx.roundRect(x - w / 2, y - 16, w, 18, 6);
  ctx.fill();
  ctx.fillStyle = fg;
  ctx.textAlign = 'center';
  ctx.textBaseline = 'middle';
  ctx.fillText(text, x, y - 7);
  ctx.restore();
}

export const WorldCanvas: React.FC<WorldCanvasProps> = ({ simRef, save, onCanvasTap }) => {
  const canvasRef = useRef<HTMLCanvasElement | null>(null);
  const saveRef = useRef(save);
  saveRef.current = save;

  useEffect(() => {
    spriteAtlas.preloadCore();
    const canvas = canvasRef.current;
    if (!canvas) return;
    const ctx = canvas.getContext('2d');
    if (!ctx) return;

    let rafId = 0;
    let lastRenderMs = 0;
    const TARGET_FRAME_MS = 1000 / 30;

    const resize = () => {
      const dpr = Math.min(window.devicePixelRatio || 1, 1.25);
      const w = window.innerWidth;
      const h = window.innerHeight;
      canvas.width = Math.round(w * dpr);
      canvas.height = Math.round(h * dpr);
      canvas.style.width = `${w}px`;
      canvas.style.height = `${h}px`;
      ctx.setTransform(dpr, 0, 0, dpr, 0, 0);
    };
    resize();
    window.addEventListener('resize', resize);

    const drawPlayer = (sim: SimRuntime, cur: PlayerSave) => {
      const x = sim.playerX;
      const y = sim.playerY;
      const tier = Math.max(1, Math.min(5, cur.appearance.characterTier || 1));
      const gender = cur.appearance.gender;
      const row = facingToRow(sim.facing);

      // Aura cosmetic
      if (cur.appearance.auraId !== 'aura_none') {
        const auraColor =
          cur.appearance.auraId === 'aura_gold'
            ? 'rgba(240, 192, 64, 0.36)'
            : cur.appearance.auraId === 'aura_emerald'
            ? 'rgba(46, 204, 113, 0.34)'
            : 'rgba(142, 91, 242, 0.38)';
        const pulse = 1 + Math.sin(performance.now() * 0.005) * 0.1;
        ctx.save();
        ctx.strokeStyle = auraColor;
        ctx.lineWidth = 4;
        ctx.beginPath();
        ctx.ellipse(x, y - 4, 34 * pulse, 15 * pulse, 0, 0, Math.PI * 2);
        ctx.stroke();
        ctx.restore();
      }

      drawGroundedShadow(ctx, x, y + 2, 24, 10, 0.36);

      // Cape subtle drape
      if (cur.appearance.capeId !== 'cape_none') {
        const capeCol =
          cur.appearance.capeId === 'cape_emerald'
            ? '#1F8A52'
            : cur.appearance.capeId === 'cape_gold'
            ? '#C98A1A'
            : '#4E3878';
        ctx.save();
        ctx.fillStyle = capeCol;
        ctx.globalAlpha = 0.85;
        ctx.beginPath();
        ctx.moveTo(x - 14, y - 46);
        ctx.lineTo(x + 14, y - 46);
        ctx.lineTo(x + 18, y - 10);
        ctx.lineTo(x - 18, y - 10);
        ctx.closePath();
        ctx.fill();
        ctx.restore();
      }

      const anim = sim.actionAnim;
      const isActing = anim !== 'NONE' && sim.actionTimer > 0;
      const hitFlash = sim.hurtFlashTimer > 0;
      const targetH = 88;
      let drawn = false;

      if (gender === 'mage') {
        const actionSuffix =
          anim === 'ATTACK' || anim === 'SPIN'
            ? 'fight'
            : anim === 'SKILL2'
            ? 'skill'
            : anim === 'CHOP'
            ? 'chop'
            : anim === 'MINE'
            ? 'mine'
            : anim === 'HOE'
            ? 'hoe'
            : anim === 'WATER'
            ? 'harvest'
            : anim === 'FISH'
            ? 'fish'
            : 'run';
        const cols = actionSuffix === 'fish' ? 8 : 6;
        const sheet = `spr_char_m_t${tier}_${actionSuffix}`;
        const frame = isActing
          ? Math.floor(((0.5 - sim.actionTimer) / 0.5) * cols) % cols
          : sim.isMoving
          ? Math.floor(sim.walkTime * 10) % cols
          : 0;
        drawn = spriteAtlas.drawSheetCell(ctx, sheet, cols, 4, frame, row, x, y + 6, targetH, { hitFlash });
      } else if (gender === 'female_sword') {
        const prefix = tier === 1 ? 'spr_char_f_sword' : `spr_char_f_t${tier}`;
        const actionSuffix =
          anim === 'ATTACK'
            ? 'fight'
            : anim === 'SPIN' || anim === 'SKILL2'
            ? 'skill'
            : anim === 'CHOP'
            ? 'chop'
            : anim === 'MINE'
            ? 'mine'
            : anim === 'HOE'
            ? 'hoe'
            : anim === 'WATER'
            ? 'harvest'
            : anim === 'FISH'
            ? 'fish'
            : 'run';
        const cols = actionSuffix === 'fish' ? 8 : 6;
        const sheet = `${prefix}_${actionSuffix}`;
        const frame = isActing
          ? Math.floor(((0.5 - sim.actionTimer) / 0.5) * cols) % cols
          : sim.isMoving
          ? Math.floor(sim.walkTime * 10) % cols
          : 0;
        drawn = spriteAtlas.drawSheetCell(ctx, sheet, cols, 4, frame, row, x, y + 6, targetH, { hitFlash });
      } else {
        // Male warrior 4x4 (skill2 is 5x4)
        if (anim === 'SKILL2' && isActing) {
          const frame = Math.floor(((0.52 - sim.actionTimer) / 0.52) * 5) % 5;
          drawn = spriteAtlas.drawSheetCell(ctx, `spr_char_t${tier}_skill2`, 5, 4, frame, row, x, y + 6, targetH, { hitFlash });
        } else {
          const suffix =
            anim === 'ATTACK' || anim === 'SPIN'
              ? 'fight'
              : anim === 'CHOP'
              ? 'chop'
              : anim === 'MINE'
              ? 'mine'
              : anim === 'HOE'
              ? 'hoe'
              : anim === 'WATER'
              ? 'water'
              : anim === 'FISH'
              ? 'fish'
              : 'run';
          const sheet = `spr_char_t${tier}_${suffix}`;
          const fRow =
            suffix === 'fight'
              ? anim === 'SPIN'
                ? 3
                : sim.facing === 'RIGHT'
                ? 1
                : sim.facing === 'LEFT'
                ? 2
                : 0
              : row;
          const frame = isActing
            ? Math.floor(((0.4 - sim.actionTimer) / 0.4) * 4) % 4
            : sim.isMoving
            ? Math.floor(sim.walkTime * 9) % 4
            : 0;
          drawn = spriteAtlas.drawSheetCell(ctx, sheet, 4, 4, frame, fRow, x, y + 6, targetH, { hitFlash });
        }
      }

      if (!drawn) {
        ctx.fillStyle = '#B87B14';
        ctx.beginPath();
        ctx.arc(x, y - 28, 22, 0, Math.PI * 2);
        ctx.fill();
      }

      // Hat accent badge
      if (cur.appearance.hatId === 'hat_crown') {
        ctx.save();
        ctx.fillStyle = '#FFD84D';
        ctx.strokeStyle = '#8C5808';
        ctx.lineWidth = 1.5;
        ctx.beginPath();
        ctx.moveTo(x - 10, y - 74);
        ctx.lineTo(x - 6, y - 84);
        ctx.lineTo(x, y - 77);
        ctx.lineTo(x + 6, y - 84);
        ctx.lineTo(x + 10, y - 74);
        ctx.closePath();
        ctx.fill();
        ctx.stroke();
        ctx.restore();
      } else if (cur.appearance.hatId === 'hat_santa') {
        ctx.save();
        ctx.fillStyle = '#D93838';
        ctx.beginPath();
        ctx.moveTo(x - 11, y - 73);
        ctx.lineTo(x + 11, y - 73);
        ctx.lineTo(x + 3, y - 89);
        ctx.closePath();
        ctx.fill();
        ctx.fillStyle = '#FFFFFF';
        ctx.beginPath();
        ctx.arc(x + 4, y - 89, 3.5, 0, Math.PI * 2);
        ctx.fill();
        ctx.restore();
      }

      drawNameplate(ctx, x, y - 82, `${cur.displayName} • Lv.${cur.level}`, 'rgba(58, 36, 20, 0.82)', '#FCEBBF');
    };

    const drawResourceNode = (n: WorldResourceNode) => {
      if (n.hp <= 0) return;
      const isTree = n.kind === 'PINE_TREE' || n.kind === 'OAK_TREE' || n.kind === 'IRONWOOD_TREE';
      drawGroundedShadow(ctx, n.x, n.y + 4, isTree ? 34 : 26, isTree ? 13 : 10, 0.32);
      const hitFlash = n.hitFlashTimer > 0;
      if (isTree) {
        const spr = `spr_tree_new_${n.treeVariant % 12}`;
        const ok = spriteAtlas.drawSprite(ctx, spr, n.x, n.y + 8, n.kind === 'IRONWOOD_TREE' ? 148 : 132, { hitFlash });
        if (!ok) {
          ctx.fillStyle = '#2E7D32';
          ctx.beginPath();
          ctx.arc(n.x, n.y - 45, 34, 0, Math.PI * 2);
          ctx.fill();
        }
      } else {
        const spr =
          n.kind === 'STONE_ROCK'
            ? 'spr_rock_stone'
            : n.kind === 'IRON_VEIN'
            ? 'spr_rock_ore'
            : n.kind === 'GOLD_VEIN'
            ? 'spr_rock_gold'
            : 'spr_rock_crystal_cyan';
        const ok = spriteAtlas.drawSprite(ctx, spr, n.x, n.y + 6, 74, { hitFlash });
        if (!ok) {
          ctx.fillStyle = '#7E7A74';
          ctx.beginPath();
          ctx.arc(n.x, n.y - 20, 24, 0, Math.PI * 2);
          ctx.fill();
        }
      }
      if (n.hp < n.maxHp) {
        const pct = n.hp / n.maxHp;
        ctx.fillStyle = 'rgba(25, 18, 12, 0.72)';
        ctx.fillRect(n.x - 24, n.y + 10, 48, 6);
        ctx.fillStyle = isTree ? '#43B875' : '#E8B838';
        ctx.fillRect(n.x - 23, n.y + 11, 46 * pct, 4);
      }
    };

    const drawMonster = (m: WorldMonster) => {
      if (m.hp <= 0) return;
      const spec = MONSTER_SPECIES[m.speciesId];
      drawGroundedShadow(ctx, m.x, m.y + 4, spec.radius * 0.9, spec.radius * 0.36, 0.35);
      const hitFlash = m.hitFlashTimer > 0;
      let drawn = false;
      if (spec.spriteSheetKey) {
        const cols = spec.spriteCols ?? 4;
        const frame = m.isMoving ? Math.floor(m.animTime * 7) % cols : Math.floor(m.animTime * 2) % cols;
        drawn = spriteAtlas.drawSheetCell(
          ctx,
          spec.spriteSheetKey,
          cols,
          4,
          frame,
          facingToRow(m.facing),
          m.x,
          m.y + 8,
          spec.radius * 2.8,
          { hitFlash }
        );
      } else if (spec.staticSpritePrefix) {
        const bob = Math.sin(m.animTime * 6) * 3;
        const spr =
          spec.staticSpritePrefix === 'slime'
            ? Math.floor(m.animTime * 4) % 2 === 0
              ? 'spr_mon_slime'
              : 'spr_mon_slime_1'
            : spec.staticSpritePrefix === 'goblin'
            ? Math.floor(m.animTime * 4) % 2 === 0
              ? 'spr_mon_goblin'
              : 'spr_mon_goblin_1'
            : spec.staticSpritePrefix === 'golem'
            ? Math.floor(m.animTime * 3) % 2 === 0
              ? 'spr_mon_golem'
              : 'spr_mon_golem_1'
            : `spr_mon_${spec.staticSpritePrefix}`;
        drawn = spriteAtlas.drawSprite(ctx, spr, m.x, m.y + 8 + bob, spec.radius * 2.6, {
          flipX: m.facing === 'LEFT',
          hitFlash,
        });
      }
      if (!drawn) {
        ctx.fillStyle = spec.accentHex;
        ctx.beginPath();
        ctx.arc(m.x, m.y - spec.radius, spec.radius, 0, Math.PI * 2);
        ctx.fill();
      }
      // HP bar & label
      const barW = 54;
      const pct = m.hp / m.maxHp;
      ctx.fillStyle = 'rgba(20, 14, 10, 0.78)';
      ctx.fillRect(m.x - barW / 2, m.y - spec.radius * 2.6 - 10, barW, 6);
      ctx.fillStyle = m.speciesId === 'GIFT_GOBLIN' ? '#F1C40F' : '#E04848';
      ctx.fillRect(m.x - barW / 2 + 1, m.y - spec.radius * 2.6 - 9, (barW - 2) * pct, 4);
      drawNameplate(
        ctx,
        m.x,
        m.y - spec.radius * 2.6 - 14,
        `Lv.${spec.level} ${spec.displayName}`,
        m.isAggro ? 'rgba(155, 32, 32, 0.85)' : 'rgba(42, 28, 18, 0.72)'
      );
    };

    const render = (now: number) => {
      if (now - lastRenderMs < TARGET_FRAME_MS - 1) {
        rafId = requestAnimationFrame(render);
        return;
      }
      lastRenderMs = now;
      const sim = simRef.current;
      const cur = saveRef.current;
      const w = window.innerWidth;
      const h = window.innerHeight;
      const nowSec = performance.now() / 1000;

      ctx.clearRect(0, 0, w, h);

      // Camera shake offset
      const shakeX = sim.shakeTimer > 0 ? (Math.random() - 0.5) * sim.shakeMag * 2 : 0;
      const shakeY = sim.shakeTimer > 0 ? (Math.random() - 0.5) * sim.shakeMag * 2 : 0;

      ctx.save();
      ctx.translate(Math.round(w / 2 - sim.camX + shakeX), Math.round(h / 2 - sim.camY + shakeY));

      const viewLeft = sim.camX - w / 2 - 220;
      const viewRight = sim.camX + w / 2 + 220;
      const viewTop = sim.camY - h / 2 - 220;
      const viewBottom = sim.camY + h / 2 + 220;

      const drawables: Array<{ y: number; draw: () => void }> = [];

      if (sim.room === 'HOUSE_INTERIOR') {
        ctx.fillStyle = '#2B1D13';
        ctx.fillRect(viewLeft, viewTop, w + 440, h + 440);
        const bg = spriteAtlas.get('bg_house_interior.webp');
        if (bg) {
          ctx.drawImage(bg, 0, 0, HOUSE_INTERIOR_BOUNDS.WIDTH, HOUSE_INTERIOR_BOUNDS.HEIGHT);
        } else {
          ctx.fillStyle = '#D7B98E';
          ctx.fillRect(0, 0, HOUSE_INTERIOR_BOUNDS.WIDTH, HOUSE_INTERIOR_BOUNDS.HEIGHT);
        }

        // Subtle placement grid when placing furniture
        if (sim.placementMode?.kind === 'FURNITURE') {
          ctx.save();
          ctx.strokeStyle = 'rgba(184, 123, 20, 0.35)';
          ctx.lineWidth = 1;
          for (let c = 0; c <= HOUSE_INTERIOR_BOUNDS.GRID_COLS; c++) {
            const gx = HOUSE_INTERIOR_BOUNDS.OFFSET_X + c * HOUSE_INTERIOR_BOUNDS.CELL_W;
            ctx.beginPath();
            ctx.moveTo(gx, HOUSE_INTERIOR_BOUNDS.OFFSET_Y);
            ctx.lineTo(gx, HOUSE_INTERIOR_BOUNDS.OFFSET_Y + HOUSE_INTERIOR_BOUNDS.GRID_ROWS * HOUSE_INTERIOR_BOUNDS.CELL_H);
            ctx.stroke();
          }
          for (let r = 0; r <= HOUSE_INTERIOR_BOUNDS.GRID_ROWS; r++) {
            const gy = HOUSE_INTERIOR_BOUNDS.OFFSET_Y + r * HOUSE_INTERIOR_BOUNDS.CELL_H;
            ctx.beginPath();
            ctx.moveTo(HOUSE_INTERIOR_BOUNDS.OFFSET_X, gy);
            ctx.lineTo(HOUSE_INTERIOR_BOUNDS.OFFSET_X + HOUSE_INTERIOR_BOUNDS.GRID_COLS * HOUSE_INTERIOR_BOUNDS.CELL_W, gy);
            ctx.stroke();
          }
          ctx.restore();
        }

        // Exit mat
        ctx.fillStyle = 'rgba(184, 123, 20, 0.45)';
        ctx.beginPath();
        ctx.roundRect(HOUSE_INTERIOR_BOUNDS.EXIT_X - 58, HOUSE_INTERIOR_BOUNDS.EXIT_Y - 18, 116, 36, 10);
        ctx.fill();
        drawNameplate(ctx, HOUSE_INTERIOR_BOUNDS.EXIT_X, HOUSE_INTERIOR_BOUNDS.EXIT_Y + 26, 'Pintu Keluar');

        // Furniture items
        for (const f of cur.furniture) {
          const fx = HOUSE_INTERIOR_BOUNDS.OFFSET_X + (f.gridX + 0.5) * HOUSE_INTERIOR_BOUNDS.CELL_W;
          const fy = HOUSE_INTERIOR_BOUNDS.OFFSET_Y + (f.gridY + 0.85) * HOUSE_INTERIOR_BOUNDS.CELL_H;
          const isRug = f.itemId === 'furn_rug';
          drawables.push({
            y: isRug ? 1 : fy,
            draw: () => {
              const sc = getFurnitureSheetCoords(f.itemId);
              if (sc) {
                spriteAtlas.drawSheetCell(ctx, sc.sheet, 4, 4, f.rotation & 3, sc.row, fx, fy, isRug ? 105 : 94);
              }
            },
          });
        }

        // House NPC Luna
        const luna = sim.houseNpc;
        drawables.push({
          y: luna.y,
          draw: () => {
            drawGroundedShadow(ctx, luna.x, luna.y + 3, 22, 9, 0.34);
            const sheet = `spr_house_npc_${luna.activity}`;
            const frame = Math.floor(luna.animTime * 7) % 6;
            spriteAtlas.drawSheetCell(ctx, sheet, 6, 4, frame, facingToRow(luna.facing), luna.x, luna.y + 6, 86);
            drawNameplate(ctx, luna.x, luna.y - 80, 'Luna • Pengurus Rumah', 'rgba(112, 66, 196, 0.84)', '#FFF8E8');
          },
        });
      } else if (sim.room === 'MINING_CAVE') {
        const slatePat = spriteAtlas.getPattern(ctx, 'tex_crystal_slate_1797636984801.jpg');
        ctx.fillStyle = slatePat ?? '#2A2D36';
        ctx.fillRect(0, 0, MINING_CAVE_BOUNDS.WIDTH, MINING_CAVE_BOUNDS.HEIGHT);
        // Cave walls
        ctx.strokeStyle = '#181A22';
        ctx.lineWidth = 44;
        ctx.strokeRect(22, 22, MINING_CAVE_BOUNDS.WIDTH - 44, MINING_CAVE_BOUNDS.HEIGHT - 44);

        // Exit portal glow
        ctx.fillStyle = 'rgba(255, 212, 102, 0.32)';
        ctx.beginPath();
        ctx.ellipse(MINING_CAVE_BOUNDS.EXIT_X, MINING_CAVE_BOUNDS.EXIT_Y, 62, 28, 0, 0, Math.PI * 2);
        ctx.fill();
        drawNameplate(ctx, MINING_CAVE_BOUNDS.EXIT_X, MINING_CAVE_BOUNDS.EXIT_Y - 12, 'Tangga Keluar Gua');

        for (const n of sim.caveResources) {
          if (n.hp > 0) drawables.push({ y: n.y, draw: () => drawResourceNode(n) });
        }
      } else if (sim.room === 'ESTATE') {
        const bounds = getEstateBounds(cur.houseLevel);
        const grassPat = spriteAtlas.getPattern(ctx, 'tex_grass_meadow.webp');
        ctx.fillStyle = grassPat ?? '#629E4D';
        ctx.fillRect(0, 0, bounds.width, bounds.height);

        // Estate border fence & cobble walkway
        const cobble = spriteAtlas.getPattern(ctx, 'tex_cobblestone_path.webp');
        ctx.fillStyle = cobble ?? '#C9B796';
        ctx.fillRect(bounds.houseX - 65, bounds.houseDoorY, 130, bounds.height - bounds.houseDoorY - 50);

        ctx.strokeStyle = '#8C5808';
        ctx.lineWidth = 14;
        ctx.strokeRect(30, 140, bounds.width - 60, bounds.height - 170);
        drawNameplate(ctx, bounds.exitX, bounds.exitY - 18, 'Gerbang Kembali ke Desa', 'rgba(31, 138, 82, 0.88)');

        // Farm plots (ground layer)
        for (const p of cur.farmPlots) {
          spriteAtlas.drawSprite(ctx, p.watered ? 'spr_soil_wet' : 'spr_soil_dry', p.x, p.y + 28, 68);
          if (p.cropId) {
            const crop = CROP_BY_ID[p.cropId];
            const prog = p.growthProgress;
            const stageScale = 0.45 + prog * 0.65;
            if (prog >= 1) {
              const pulse = 1 + Math.sin(nowSec * 5) * 0.08;
              spriteAtlas.drawSprite(ctx, `ico_crop_${p.cropId}`, p.x, p.y + 8, 42 * pulse);
              drawNameplate(ctx, p.x, p.y - 34, 'Panen!', 'rgba(31, 138, 82, 0.92)');
            } else {
              ctx.fillStyle = crop?.accentHex ?? '#4CAF50';
              ctx.beginPath();
              ctx.arc(p.x, p.y - 4, 12 * stageScale, 0, Math.PI * 2);
              ctx.fill();
              ctx.fillStyle = 'rgba(20, 15, 10, 0.65)';
              ctx.fillRect(p.x - 20, p.y + 18, 40, 5);
              ctx.fillStyle = p.watered ? '#4FC3F7' : '#8BC34A';
              ctx.fillRect(p.x - 19, p.y + 19, 38 * prog, 3);
            }
          }
        }

        // Player House (Lv.1-12)
        drawables.push({
          y: bounds.houseY + 45,
          draw: () => {
            drawGroundedShadow(ctx, bounds.houseX, bounds.houseY + 48, 150, 42, 0.34);
            spriteAtlas.drawSprite(ctx, `spr_house_lv${Math.max(1, Math.min(12, cur.houseLevel))}`, bounds.houseX, bounds.houseY + 56, 260);
            drawNameplate(ctx, bounds.houseX, bounds.houseY - 195, `Rumah Lv.${cur.houseLevel} • Masuk / Upgrade`, 'rgba(184, 123, 20, 0.9)');
          },
        });

        // Pengurus Nara NPC
        const nara = VILLAGE_NPCS.find((n) => n.inEstate);
        if (nara) {
          drawables.push({
            y: nara.y,
            draw: () => {
              drawGroundedShadow(ctx, nara.x, nara.y + 3, 22, 9, 0.34);
              spriteAtlas.drawSprite(ctx, 'spr_npc_merchant', nara.x, nara.y + 6, 86);
              drawNameplate(ctx, nara.x, nara.y - 84, 'Pengurus Nara (Toko Lahan)', 'rgba(22, 123, 158, 0.9)');
            },
          });
        }

        // Pasture Pens
        for (const pen of cur.pasturePens) {
          const spr =
            pen.penKind === 'CHICKEN'
              ? 'spr_chicken_coop'
              : pen.penKind === 'SHEEP'
              ? 'spr_pen_sheep'
              : pen.penKind === 'RABBIT'
              ? 'spr_pen_rabbit'
              : pen.penKind === 'COW'
              ? 'spr_pen_cow'
              : 'spr_pen_pigeon';
          drawables.push({
            y: pen.y + 20,
            draw: () => {
              drawGroundedShadow(ctx, pen.x, pen.y + 24, 72, 24, 0.28);
              spriteAtlas.drawSprite(ctx, spr, pen.x, pen.y + 30, 132);
            },
          });
        }

        // Livestock Animals
        for (const a of cur.livestock) {
          drawables.push({
            y: a.y,
            draw: () => {
              drawGroundedShadow(ctx, a.x, a.y + 3, 18, 8, 0.3);
              const frame = Math.floor(nowSec * 5) % 4;
              if (a.species === 'CHICKEN') {
                spriteAtlas.drawSprite(ctx, `spr_chicken_down_${frame}`, a.x, a.y + 6, 46);
              } else if (a.species === 'COW') {
                spriteAtlas.drawSheetCell(ctx, 'spr_cow_sheet', 6, 5, frame, 0, a.x, a.y + 8, 72);
              } else if (a.species === 'SHEEP_WHITE') {
                spriteAtlas.drawSheetCell(ctx, 'spr_sheep_white_sheet', 6, 5, frame, 0, a.x, a.y + 8, 60);
              } else if (a.species === 'SHEEP_BLACK') {
                spriteAtlas.drawSheetCell(ctx, 'spr_sheep_black_sheet', 6, 5, frame, 0, a.x, a.y + 8, 60);
              } else if (a.species === 'RABBIT') {
                spriteAtlas.drawSheetCell(ctx, 'spr_rabbit_sheet', 6, 5, frame, 0, a.x, a.y + 8, 46);
              } else {
                spriteAtlas.drawSheetCell(ctx, 'spr_pigeon_sheet', 6, 6, frame, 0, a.x, a.y + 8, 44);
              }
              if (a.readyToCollect) {
                drawNameplate(ctx, a.x, a.y - 54, 'Siap Diambil!', 'rgba(184, 123, 20, 0.94)');
              }
            },
          });
        }

        // Estate Structures
        for (const st of cur.structures) {
          drawables.push({
            y: st.y + 32,
            draw: () => {
              drawGroundedShadow(ctx, st.x, st.y + 36, 78, 26, 0.32);
              const fIdx = Math.floor(nowSec * 6) % 8;
              if (st.type === 'windmill') {
                spriteAtlas.drawSprite(ctx, `spr_bldg_windmill_f${fIdx}`, st.x, st.y + 42, 186);
              } else if (st.type === 'forge') {
                spriteAtlas.drawSprite(ctx, `spr_bldg_forge_f${fIdx}`, st.x, st.y + 42, 168);
              } else if (st.type === 'watchtower') {
                spriteAtlas.drawSprite(ctx, `spr_bldg_watchtower_f${fIdx}`, st.x, st.y + 42, 196);
              } else if (st.type === 'wood_workshop') {
                spriteAtlas.drawSheetCell(ctx, 'spr_bldg_wood_workshop', 4, 3, Math.floor(nowSec * 5) % 4, 0, st.x, st.y + 42, 168);
              } else if (st.type === 'stone_workshop') {
                spriteAtlas.drawSheetCell(ctx, 'spr_bldg_stone_workshop', 4, 3, Math.floor(nowSec * 5) % 4, 0, st.x, st.y + 42, 168);
              } else {
                spriteAtlas.drawSprite(ctx, 'spr_struct_monument', st.x, st.y + 42, 174);
              }
            },
          });
        }
      } else {
        // === MAIN LEMBAH AGUNG OPEN WORLD ===
        const grassPat = spriteAtlas.getPattern(ctx, 'tex_grass_meadow.webp');
        ctx.fillStyle = grassPat ?? '#629E4D';
        ctx.fillRect(viewLeft, viewTop, w + 440, h + 440);

        // Biome terrain patches (drawn only if intersecting viewport)
        const biomeRects: Array<[number, number, number, number, string, string]> = [
          [6200, 0, 7800, 2500, 'tex_snow_tundra_1797636982115.jpg', '#DCE8F2'],
          [7800, 2400, 2800, 2100, 'tex_crystal_slate_1797636984801.jpg', '#54738C'],
          [7800, 4400, 2800, 2500, 'tex_savanna_sand_1797636983057.jpg', '#D4B06A'],
          [10400, 3900, 3600, 5700, 'tex_volcanic_ruin.webp', '#4A393A'],
          [0, 5600, 5100, 3250, 'tex_ancient_ruins_1797636983700.jpg', '#8B8376'],
          [5350, 2050, 2500, 4800, 'tex_forest_moss_1797636982722.jpg', '#487A45'],
          [0, 2050, 2400, 3600, 'tex_forest_moss_1797636982722.jpg', '#487A45'],
          [0, 8850, 14000, 800, 'tex_water_lake.webp', '#2684A8'],
        ];
        for (const [rx, ry, rw, rh, tex, fallback] of biomeRects) {
          if (rx + rw < viewLeft || rx > viewRight || ry + rh < viewTop || ry > viewBottom) continue;
          const pat = spriteAtlas.getPattern(ctx, tex);
          ctx.fillStyle = pat ?? fallback;
          ctx.fillRect(rx, ry, rw, rh);
        }

        // Alun-Alun Desa Cobblestone Plaza & Roads
        const cobble = spriteAtlas.getPattern(ctx, 'tex_cobblestone_path.webp');
        ctx.fillStyle = cobble ?? '#CBB795';
        ctx.beginPath();
        ctx.roundRect(3650, 2520, 1180, 960, 64);
        ctx.fill();
        ctx.strokeStyle = 'rgba(140, 88, 8, 0.35)';
        ctx.lineWidth = 6;
        ctx.stroke();
        // Main cardinal roads
        ctx.fillRect(4150, 740, 140, 1800);
        ctx.fillRect(2560, 2900, 3400, 120);

        // Central Lake & Savanna Oasis
        const waterPat = spriteAtlas.getPattern(ctx, 'tex_water_lake.webp');
        ctx.save();
        ctx.fillStyle = waterPat ?? '#2B93B8';
        ctx.beginPath();
        ctx.ellipse(WORLD_BOUNDS.LAKE_CENTER_X, WORLD_BOUNDS.LAKE_CENTER_Y, WORLD_BOUNDS.LAKE_RX, WORLD_BOUNDS.LAKE_RY, 0, 0, Math.PI * 2);
        ctx.fill();
        ctx.strokeStyle = '#D9C398';
        ctx.lineWidth = 14;
        ctx.stroke();

        ctx.beginPath();
        ctx.ellipse(9520, 5480, 220, 150, 0, 0, Math.PI * 2);
        ctx.fill();
        ctx.stroke();
        ctx.restore();

        // Wooden Dock & Boat
        spriteAtlas.drawSprite(ctx, 'spr_lake_dock', 4710, 3760, 140);
        spriteAtlas.drawSprite(ctx, 'spr_lake_boat', 4910, 3810 + Math.sin(nowSec * 2) * 3, 74);

        // Estate Gate Banner
        drawables.push({
          y: WORLD_BOUNDS.ESTATE_GATE_Y,
          draw: () => {
            spriteAtlas.drawSprite(ctx, 'spr_fence_gate', WORLD_BOUNDS.ESTATE_GATE_X, WORLD_BOUNDS.ESTATE_GATE_Y + 12, 118);
            drawNameplate(
              ctx,
              WORLD_BOUNDS.ESTATE_GATE_X,
              WORLD_BOUNDS.ESTATE_GATE_Y - 102,
              cur.estateUnlocked ? 'Gerbang Wilayahku' : 'Gerbang Wilayahku (Terkunci)',
              'rgba(31, 138, 82, 0.92)'
            );
          },
        });

        // World Kiosks & Workshops
        for (const k of WORLD_KIOSKS) {
          if (k.x < viewLeft || k.x > viewRight || k.y < viewTop || k.y > viewBottom) continue;
          drawables.push({
            y: k.y + 20,
            draw: () => {
              drawGroundedShadow(ctx, k.x, k.y + 24, k.width * 0.42, 22, 0.3);
              if (k.sprite === 'spr_bldg_wood_workshop' || k.sprite === 'spr_bldg_stone_workshop') {
                spriteAtlas.drawSheetCell(ctx, k.sprite, 4, 3, Math.floor(nowSec * 5) % 4, 0, k.x, k.y + 30, k.height);
              } else {
                spriteAtlas.drawSprite(ctx, k.sprite, k.x, k.y + 30, k.height);
              }
              drawNameplate(ctx, k.x, k.y - k.height + 24, k.label, 'rgba(140, 88, 8, 0.9)', '#FFF9EB');
            },
          });
        }

        // Mine Entrances
        for (const me of MINE_ENTRANCES) {
          if (me.x < viewLeft || me.x > viewRight || me.y < viewTop || me.y > viewBottom) continue;
          drawables.push({
            y: me.y,
            draw: () => {
              drawGroundedShadow(ctx, me.x, me.y + 10, 62, 20, 0.35);
              spriteAtlas.drawSprite(ctx, 'spr_mine_entrance', me.x, me.y + 16, 138);
              drawNameplate(ctx, me.x, me.y - 122, me.name, 'rgba(54, 48, 62, 0.9)');
            },
          });
        }

        // Christmas Decor (Event Natal active!)
        if (CHRISTMAS_EVENT.isActive()) {
          for (const t of CHRISTMAS_DECOR_TREES) {
            if (t.x < viewLeft || t.x > viewRight || t.y < viewTop || t.y > viewBottom) continue;
            drawables.push({
              y: t.y,
              draw: () => {
                drawGroundedShadow(ctx, t.x, t.y + 6, 46, 16, 0.32);
                const f = Math.floor(nowSec * 4) % 8;
                spriteAtlas.drawSheetCell(ctx, 'spr_tree_christmas_sheet', 4, 2, f % 4, Math.floor(f / 4), t.x, t.y + 10, 156);
              },
            });
          }
          for (const sm of CHRISTMAS_SNOWMEN) {
            if (sm.x < viewLeft || sm.x > viewRight || sm.y < viewTop || sm.y > viewBottom) continue;
            drawables.push({
              y: sm.y,
              draw: () => {
                drawGroundedShadow(ctx, sm.x, sm.y + 4, 22, 8, 0.28);
                spriteAtlas.drawSprite(ctx, 'spr_prop_snowman', sm.x, sm.y + 8, 72);
              },
            });
          }
        }

        // Village NPCs
        for (const npc of VILLAGE_NPCS) {
          if (npc.inEstate) continue;
          if (npc.id === 'npc_santa' && !CHRISTMAS_EVENT.isActive()) continue;
          if (npc.x < viewLeft || npc.x > viewRight || npc.y < viewTop || npc.y > viewBottom) continue;
          drawables.push({
            y: npc.y,
            draw: () => {
              drawGroundedShadow(ctx, npc.x, npc.y + 3, 22, 9, 0.35);
              spriteAtlas.drawSprite(ctx, `spr_npc_${npc.spriteKey}`, npc.x, npc.y + 6, npc.id === 'npc_santa' ? 92 : 86);
              drawNameplate(
                ctx,
                npc.x,
                npc.y - 84,
                npc.name,
                npc.id === 'npc_santa' ? 'rgba(186, 36, 36, 0.92)' : 'rgba(22, 123, 158, 0.9)'
              );
            },
          });
        }

        // World Resources
        for (const n of sim.worldResources) {
          if (n.hp <= 0) continue;
          if (n.x < viewLeft || n.x > viewRight || n.y < viewTop || n.y > viewBottom) continue;
          drawables.push({ y: n.y, draw: () => drawResourceNode(n) });
        }

        // Monsters
        for (const m of sim.monsters) {
          if (m.hp <= 0) continue;
          if (m.x < viewLeft || m.x > viewRight || m.y < viewTop || m.y > viewBottom) continue;
          drawables.push({ y: m.y, draw: () => drawMonster(m) });
        }

        // Active Raid Boss
        const boss = sim.activeBoss;
        if (boss && !boss.defeated && boss.x > viewLeft - 120 && boss.x < viewRight + 120 && boss.y > viewTop - 120 && boss.y < viewBottom + 120) {
          const bDef = RAID_BOSSES.find((b) => b.id === boss.defId);
          // Telegraph AoE ring
          if (boss.aoeWindupTimer > 0) {
            ctx.save();
            const fillPct = 1 - boss.aoeWindupTimer / 1.25;
            ctx.fillStyle = 'rgba(220, 48, 48, 0.24)';
            ctx.beginPath();
            ctx.arc(boss.aoeTargetX, boss.aoeTargetY, 135, 0, Math.PI * 2);
            ctx.fill();
            ctx.strokeStyle = 'rgba(255, 92, 92, 0.9)';
            ctx.lineWidth = 3;
            ctx.stroke();
            ctx.fillStyle = 'rgba(255, 80, 80, 0.28)';
            ctx.beginPath();
            ctx.arc(boss.aoeTargetX, boss.aoeTargetY, 135 * fillPct, 0, Math.PI * 2);
            ctx.fill();
            ctx.restore();
          }
          drawables.push({
            y: boss.y,
            draw: () => {
              drawGroundedShadow(ctx, boss.x, boss.y + 8, 72, 26, 0.44);
              const prefix =
                boss.defId === 'golem_titan'
                  ? 'spr_boss_t1'
                  : boss.defId === 'abyssal_kronos'
                  ? 'spr_boss_t3'
                  : 'spr_boss_t2';
              const action = boss.isAttacking || boss.aoeWindupTimer > 0 ? 'fight' : 'run';
              const cols = prefix === 'spr_boss_t2' && action === 'fight' ? 5 : 6;
              const frame = Math.floor(boss.animTime * 7) % cols;
              spriteAtlas.drawSheetCell(
                ctx,
                `${prefix}_${action}`,
                cols,
                4,
                frame,
                facingToRow(boss.facing),
                boss.x,
                boss.y + 14,
                210,
                { hitFlash: boss.hitFlashTimer > 0 }
              );
              drawNameplate(ctx, boss.x, boss.y - 196, `BOSS • ${bDef?.name ?? 'Raid Boss'}`, 'rgba(148, 24, 24, 0.92)', '#FFE6A0');
            },
          });
        }
      }

      // Add Player to Y-sorted drawables
      drawables.push({ y: sim.playerY, draw: () => drawPlayer(sim, cur) });
      drawables.sort((a, b) => a.y - b.y);
      for (const item of drawables) item.draw();

      // Placement ghost preview
      if (sim.placementMode) {
        ctx.save();
        ctx.strokeStyle = '#1F8A52';
        ctx.fillStyle = 'rgba(31, 138, 82, 0.26)';
        ctx.lineWidth = 3;
        if (sim.placementMode.kind === 'FURNITURE' && sim.room === 'HOUSE_INTERIOR') {
          const gx = Math.max(0, Math.min(HOUSE_INTERIOR_BOUNDS.GRID_COLS - 1, Math.floor((sim.playerX - HOUSE_INTERIOR_BOUNDS.OFFSET_X) / HOUSE_INTERIOR_BOUNDS.CELL_W)));
          const gy = Math.max(0, Math.min(HOUSE_INTERIOR_BOUNDS.GRID_ROWS - 1, Math.floor((sim.playerY - HOUSE_INTERIOR_BOUNDS.OFFSET_Y) / HOUSE_INTERIOR_BOUNDS.CELL_H)));
          const fx = HOUSE_INTERIOR_BOUNDS.OFFSET_X + gx * HOUSE_INTERIOR_BOUNDS.CELL_W;
          const fy = HOUSE_INTERIOR_BOUNDS.OFFSET_Y + gy * HOUSE_INTERIOR_BOUNDS.CELL_H;
          ctx.fillRect(fx, fy, HOUSE_INTERIOR_BOUNDS.CELL_W, HOUSE_INTERIOR_BOUNDS.CELL_H);
          ctx.strokeRect(fx, fy, HOUSE_INTERIOR_BOUNDS.CELL_W, HOUSE_INTERIOR_BOUNDS.CELL_H);
        } else {
          ctx.beginPath();
          ctx.arc(sim.playerX, sim.playerY + 24, 38, 0, Math.PI * 2);
          ctx.fill();
          ctx.stroke();
        }
        ctx.restore();
      }

      // Fishing line & bobber
      if (sim.fishing?.active) {
        const f = sim.fishing;
        ctx.save();
        ctx.strokeStyle = '#FFF5D6';
        ctx.lineWidth = 2;
        ctx.beginPath();
        ctx.moveTo(sim.playerX + 18, sim.playerY - 38);
        ctx.quadraticCurveTo((sim.playerX + f.castX) / 2, Math.min(sim.playerY, f.castY) - 45, f.castX, f.castY);
        ctx.stroke();
        ctx.fillStyle = '#E53935';
        ctx.beginPath();
        ctx.arc(f.castX, f.castY + Math.sin(nowSec * 9) * 3, 7, 0, Math.PI * 2);
        ctx.fill();
        ctx.strokeStyle = 'rgba(255,255,255,0.75)';
        ctx.beginPath();
        ctx.ellipse(f.castX, f.castY + 2, 16 + Math.sin(nowSec * 6) * 4, 7, 0, 0, Math.PI * 2);
        ctx.stroke();
        ctx.restore();
      }

      // Mage Projectiles VFX
      for (const p of sim.projectiles) {
        const sheet = p.kind === 'mage_skill1' ? `spr_vfx_mage_skill1_t${p.tier}` : `spr_vfx_mage_basic_t${p.tier}`;
        const frame = Math.floor((1 - p.life / p.maxLife) * 10) % 5;
        const ok = spriteAtlas.drawSheetCell(ctx, sheet, 5, 1, frame, 0, p.x, p.y + p.radius, p.radius * 2.4);
        if (!ok) {
          ctx.fillStyle = p.color;
          ctx.beginPath();
          ctx.arc(p.x, p.y, p.radius * 0.55, 0, Math.PI * 2);
          ctx.fill();
        }
      }

      // Skill 2 Burst VFX
      if (sim.skill2Vfx) {
        const fx = sim.skill2Vfx;
        const idx = Math.min(11, Math.floor((fx.elapsed / fx.duration) * 12));
        spriteAtlas.drawSheetCell(ctx, `spr_vfx_skill2_t${fx.tier}`, 6, 2, idx % 6, Math.floor(idx / 6), fx.x, fx.y + 70, 260);
      }

      // Teleport FX
      if (sim.teleportFx) {
        const fx = sim.teleportFx;
        const sheet = fx.tier === 1 ? 'spr_fx_teleport_dasar' : fx.tier === 2 ? 'spr_fx_teleport_elit' : 'spr_fx_teleport_master';
        const idx = Math.min(27, Math.floor((fx.elapsed / fx.duration) * 28));
        spriteAtlas.drawSheetCell(ctx, sheet, 6, 5, idx % 6, Math.floor(idx / 6), fx.x, fx.y + 24, 170);
      }

      // Particles
      for (const pt of sim.particles) {
        ctx.save();
        ctx.globalAlpha = Math.max(0, pt.life / pt.maxLife);
        ctx.fillStyle = pt.color;
        ctx.beginPath();
        ctx.arc(pt.x, pt.y, pt.size, 0, Math.PI * 2);
        ctx.fill();
        ctx.restore();
      }

      // Floating Popups
      for (const pop of sim.popups) {
        ctx.save();
        ctx.globalAlpha = Math.min(1, pop.life / 0.35);
        ctx.font = pop.big ? '800 18px "Cinzel", serif' : '700 14px "Plus Jakarta Sans", sans-serif';
        ctx.textAlign = 'center';
        ctx.strokeStyle = 'rgba(26, 15, 8, 0.88)';
        ctx.lineWidth = 4;
        ctx.strokeText(pop.text, pop.x, pop.y);
        ctx.fillStyle = pop.color;
        ctx.fillText(pop.text, pop.x, pop.y);
        ctx.restore();
      }

      // Waypoint Directional Arrow
      if (sim.room === 'WORLD' && sim.waypoint) {
        const dx = sim.waypoint.x - sim.playerX;
        const dy = sim.waypoint.y - sim.playerY;
        const dist = Math.hypot(dx, dy);
        if (dist < 140) {
          sim.waypoint = null;
        } else {
          const ang = Math.atan2(dy, dx);
          const ax = sim.playerX + Math.cos(ang) * 84;
          const ay = sim.playerY - 26 + Math.sin(ang) * 84;
          ctx.save();
          ctx.translate(ax, ay);
          ctx.rotate(ang);
          ctx.fillStyle = '#FFD84D';
          ctx.strokeStyle = '#5E3806';
          ctx.lineWidth = 2;
          ctx.beginPath();
          ctx.moveTo(14, 0);
          ctx.lineTo(-8, -9);
          ctx.lineTo(-4, 0);
          ctx.lineTo(-8, 9);
          ctx.closePath();
          ctx.fill();
          ctx.stroke();
          ctx.restore();
          drawNameplate(ctx, ax, ay - 16, `${sim.waypoint.label} (${Math.round(dist / 10)}m)`, 'rgba(140, 88, 8, 0.9)');
        }
      }

      ctx.restore();

      // Screen-space Day/Night lighting & Weather (Rain / Snow)
      if (sim.room === 'WORLD' || sim.room === 'ESTATE') {
        const t = sim.dayTimeSec;
        if (t > 360 && t < 480) {
          // Warm golden dusk
          const alpha = Math.sin(((t - 360) / 120) * Math.PI) * 0.22;
          ctx.fillStyle = `rgba(214, 112, 42, ${alpha})`;
          ctx.fillRect(0, 0, w, h);
        } else if (t >= 480) {
          // Cozy starlight night
          const alpha = Math.sin(((t - 480) / 180) * Math.PI) * 0.34;
          ctx.fillStyle = `rgba(18, 28, 56, ${alpha})`;
          ctx.fillRect(0, 0, w, h);
        }

        if (sim.weather === 'RAIN') {
          ctx.save();
          ctx.strokeStyle = 'rgba(180, 224, 255, 0.42)';
          ctx.lineWidth = 1.4;
          for (let i = 0; i < 60; i++) {
            const rx = ((i * 97 + nowSec * 220) % (w + 120)) - 60;
            const ry = ((i * 61 + nowSec * 580) % (h + 60)) - 30;
            ctx.beginPath();
            ctx.moveTo(rx, ry);
            ctx.lineTo(rx - 6, ry + 18);
            ctx.stroke();
          }
          ctx.restore();
        } else if (sim.weather === 'SNOW') {
          ctx.save();
          ctx.fillStyle = 'rgba(255, 255, 255, 0.72)';
          for (let i = 0; i < 48; i++) {
            const sx = ((i * 113 + Math.sin(nowSec + i) * 28 + nowSec * 18) % (w + 40)) - 20;
            const sy = ((i * 73 + nowSec * (46 + (i % 5) * 10)) % (h + 40)) - 20;
            ctx.beginPath();
            ctx.arc(sx, sy, 2 + (i % 3), 0, Math.PI * 2);
            ctx.fill();
          }
          ctx.restore();
        }
      }

      rafId = requestAnimationFrame(render);
    };

    rafId = requestAnimationFrame(render);
    return () => {
      cancelAnimationFrame(rafId);
      window.removeEventListener('resize', resize);
    };
  }, [simRef]);

  return (
    <canvas
      ref={canvasRef}
      onClick={onCanvasTap}
      className="fixed inset-0 block w-full h-full cursor-crosshair"
    />
  );
};
