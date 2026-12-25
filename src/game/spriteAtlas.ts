class SpriteAtlas {
  private images = new Map<string, HTMLImageElement>();
  private loading = new Set<string>();
  private patterns = new Map<string, CanvasPattern | null>();

  public get(name: string): HTMLImageElement | null {
    const filename = name.includes('.') ? name : `${name}.webp`;
    const cached = this.images.get(filename);
    if (cached) {
      return cached.complete && cached.naturalWidth > 0 ? cached : null;
    }
    if (!this.loading.has(filename)) {
      this.loading.add(filename);
      const img = new Image();
      img.decoding = 'async';
      img.src = `/assets/${filename}`;
      img.onload = () => {
        this.images.set(filename, img);
        this.loading.delete(filename);
      };
      img.onerror = () => {
        this.loading.delete(filename);
      };
      this.images.set(filename, img);
    }
    return null;
  }

  public getPattern(ctx: CanvasRenderingContext2D, name: string): CanvasPattern | null {
    const filename = name.includes('.') ? name : `${name}.webp`;
    if (this.patterns.has(filename)) {
      return this.patterns.get(filename) ?? null;
    }
    const img = this.get(filename);
    if (!img) return null;
    const pat = ctx.createPattern(img, 'repeat');
    this.patterns.set(filename, pat);
    return pat;
  }

  public drawSprite(
    ctx: CanvasRenderingContext2D,
    name: string,
    cx: number,
    bottomY: number,
    targetH: number,
    opts?: { flipX?: boolean; alpha?: number; hitFlash?: boolean; scaleX?: number; scaleY?: number }
  ): boolean {
    const img = this.get(name);
    if (!img) return false;
    const aspect = img.naturalWidth / Math.max(1, img.naturalHeight);
    const drawH = Math.max(1, targetH);
    const drawW = Math.max(1, drawH * aspect);
    const sx = (opts?.flipX ? -1 : 1) * (opts?.scaleX ?? 1);
    const sy = opts?.scaleY ?? 1;

    ctx.save();
    if (opts?.alpha !== undefined && opts.alpha < 1) ctx.globalAlpha = opts.alpha;
    ctx.translate(cx, bottomY);
    if (sx !== 1 || sy !== 1) ctx.scale(sx, sy);
    if (opts?.hitFlash) {
      ctx.filter = 'brightness(2.2) contrast(1.1)';
    }
    ctx.drawImage(img, -drawW / 2, -drawH, drawW, drawH);
    ctx.restore();
    return true;
  }

  public drawSheetCell(
    ctx: CanvasRenderingContext2D,
    sheetName: string,
    cols: number,
    rows: number,
    col: number,
    row: number,
    cx: number,
    bottomY: number,
    targetH: number,
    opts?: { flipX?: boolean; alpha?: number; hitFlash?: boolean }
  ): boolean {
    const img = this.get(sheetName);
    if (!img) return false;
    const cw = img.naturalWidth / cols;
    const ch = img.naturalHeight / rows;
    const safeCol = ((col % cols) + cols) % cols;
    const safeRow = Math.max(0, Math.min(rows - 1, row));
    const aspect = cw / Math.max(1, ch);
    const drawH = Math.max(1, targetH);
    const drawW = Math.max(1, drawH * aspect);

    ctx.save();
    if (opts?.alpha !== undefined && opts.alpha < 1) ctx.globalAlpha = opts.alpha;
    ctx.translate(cx, bottomY);
    if (opts?.flipX) ctx.scale(-1, 1);
    if (opts?.hitFlash) {
      ctx.filter = 'brightness(2.3) contrast(1.1)';
    }
    ctx.drawImage(
      img,
      safeCol * cw,
      safeRow * ch,
      cw,
      ch,
      -drawW / 2,
      -drawH,
      drawW,
      drawH
    );
    ctx.restore();
    return true;
  }

  public preloadCore(): void {
    const core = [
      'tex_grass_meadow.webp',
      'tex_cobblestone_path.webp',
      'tex_water_lake.webp',
      'tex_volcanic_ruin.webp',
      'tex_forest_moss_1797636982722.jpg',
      'tex_savanna_sand_1797636983057.jpg',
      'tex_snow_tundra_1797636982115.jpg',
      'tex_crystal_slate_1797636984801.jpg',
      'tex_ancient_ruins_1797636983700.jpg',
      'bg_house_interior.webp',
      'spr_stall_weapon.webp',
      'spr_stall_produce.webp',
      'spr_stall_magic.webp',
      'spr_bldg_wood_workshop.webp',
      'spr_bldg_stone_workshop.webp',
      'spr_struct_market.webp',
      'spr_struct_monument.webp',
      'spr_prop_notice_board.webp',
      'spr_npc_elder.webp',
      'spr_npc_smith.webp',
      'spr_npc_merchant.webp',
      'spr_npc_santa.webp',
      'spr_tree_christmas_sheet.webp',
      'spr_prop_snowman.webp',
      'spr_mine_entrance.webp',
      'spr_lake_dock.webp',
      'spr_lake_boat.webp',
      'spr_soil_dry.webp',
      'spr_soil_wet.webp',
      'spr_house_lv1.webp',
      'spr_char_t1_run.webp',
      'spr_char_f_sword_run.webp',
      'spr_char_m_t1_run.webp',
    ];
    core.forEach((f) => this.get(f));
  }
}

export const spriteAtlas = new SpriteAtlas();

export function getFurnitureSheetCoords(itemId: string): { sheet: string; row: number } | null {
  switch (itemId) {
    case 'furn_chair': return { sheet: 'spr_furn_sheet_1', row: 0 };
    case 'furn_chest': return { sheet: 'spr_furn_sheet_1', row: 1 };
    case 'furn_bookshelf': return { sheet: 'spr_furn_sheet_1', row: 2 };
    case 'furn_wardrobe': return { sheet: 'spr_furn_sheet_1', row: 3 };
    case 'furn_stove': return { sheet: 'spr_furn_sheet_2', row: 0 };
    case 'furn_kitchen_table': return { sheet: 'spr_furn_sheet_2', row: 1 };
    case 'furn_weapon_rack': return { sheet: 'spr_furn_sheet_2', row: 2 };
    case 'furn_clock': return { sheet: 'spr_furn_sheet_2', row: 3 };
    case 'furn_bed_single': return { sheet: 'spr_furn_sheet_3', row: 0 };
    case 'furn_bed_royal': return { sheet: 'spr_furn_sheet_3', row: 1 };
    case 'furn_dining_table': return { sheet: 'spr_furn_sheet_3', row: 2 };
    case 'furn_sofa': return { sheet: 'spr_furn_sheet_3', row: 3 };
    case 'furn_alchemy': return { sheet: 'spr_furn_sheet_4', row: 0 };
    case 'furn_fireplace': return { sheet: 'spr_furn_sheet_4', row: 1 };
    case 'furn_rug': return { sheet: 'spr_furn_sheet_4', row: 2 };
    case 'furn_nightstand': return { sheet: 'spr_furn_sheet_4', row: 3 };
    default: return null;
  }
}
