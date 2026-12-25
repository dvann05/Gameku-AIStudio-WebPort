export type SfxName =
  | 'slash'
  | 'magic'
  | 'skill'
  | 'chop'
  | 'mine'
  | 'fish_cast'
  | 'fish_catch'
  | 'harvest'
  | 'coin'
  | 'levelup'
  | 'build'
  | 'hurt'
  | 'teleport'
  | 'ui';

class GameAudioManager {
  private ctx: AudioContext | null = null;
  public enabled = true;
  public volume = 0.55;

  private ensureContext(): AudioContext | null {
    if (!this.enabled) return null;
    if (typeof window === 'undefined') return null;
    if (!this.ctx) {
      const AudioCtx = window.AudioContext || (window as unknown as { webkitAudioContext: typeof AudioContext }).webkitAudioContext;
      if (AudioCtx) {
        this.ctx = new AudioCtx();
      }
    }
    if (this.ctx && this.ctx.state === 'suspended') {
      this.ctx.resume().catch(() => {});
    }
    return this.ctx;
  }

  public play(name: SfxName): void {
    const ctx = this.ensureContext();
    if (!ctx) return;
    const now = ctx.currentTime;
    const vol = Math.max(0.02, Math.min(1, this.volume)) * 0.25;

    const tone = (
      type: OscillatorType,
      startFreq: number,
      endFreq: number,
      duration: number,
      delay = 0,
      gainMul = 1
    ) => {
      const osc = ctx.createOscillator();
      const gain = ctx.createGain();
      osc.type = type;
      osc.frequency.setValueAtTime(startFreq, now + delay);
      osc.frequency.exponentialRampToValueAtTime(Math.max(20, endFreq), now + delay + duration);
      gain.gain.setValueAtTime(0.001, now + delay);
      gain.gain.linearRampToValueAtTime(vol * gainMul, now + delay + 0.015);
      gain.gain.exponentialRampToValueAtTime(0.001, now + delay + duration);
      osc.connect(gain);
      gain.connect(ctx.destination);
      osc.start(now + delay);
      osc.stop(now + delay + duration + 0.02);
    };

    switch (name) {
      case 'slash':
        tone('sawtooth', 520, 140, 0.11, 0, 0.85);
        tone('triangle', 820, 260, 0.09, 0.02, 0.5);
        break;
      case 'magic':
        tone('sine', 520, 980, 0.16, 0, 0.8);
        tone('triangle', 740, 1220, 0.18, 0.05, 0.55);
        break;
      case 'skill':
        tone('sawtooth', 320, 880, 0.22, 0, 0.9);
        tone('sine', 640, 1420, 0.28, 0.06, 0.7);
        tone('triangle', 220, 90, 0.24, 0.04, 0.7);
        break;
      case 'chop':
        tone('square', 190, 85, 0.09, 0, 0.7);
        tone('triangle', 120, 60, 0.08, 0.02, 0.6);
        break;
      case 'mine':
        tone('triangle', 920, 420, 0.11, 0, 0.8);
        tone('square', 1240, 680, 0.07, 0.01, 0.4);
        break;
      case 'fish_cast':
        tone('sine', 340, 620, 0.14, 0, 0.6);
        tone('sine', 420, 190, 0.15, 0.1, 0.5);
        break;
      case 'fish_catch':
        tone('sine', 523, 659, 0.12, 0, 0.8);
        tone('sine', 659, 880, 0.16, 0.1, 0.85);
        tone('triangle', 880, 1046, 0.2, 0.2, 0.75);
        break;
      case 'harvest':
        tone('sine', 460, 680, 0.1, 0, 0.7);
        tone('sine', 680, 880, 0.11, 0.07, 0.65);
        break;
      case 'coin':
        tone('sine', 988, 1318, 0.1, 0, 0.75);
        tone('sine', 1318, 1760, 0.14, 0.07, 0.65);
        break;
      case 'levelup':
        tone('triangle', 523, 523, 0.14, 0, 0.85);
        tone('triangle', 659, 659, 0.14, 0.11, 0.85);
        tone('triangle', 784, 784, 0.14, 0.22, 0.85);
        tone('sine', 1046, 1175, 0.32, 0.33, 0.95);
        break;
      case 'build':
        tone('square', 240, 160, 0.09, 0, 0.65);
        tone('triangle', 440, 620, 0.14, 0.08, 0.75);
        break;
      case 'hurt':
        tone('sawtooth', 180, 72, 0.15, 0, 0.85);
        break;
      case 'teleport':
        tone('sine', 380, 1280, 0.35, 0, 0.75);
        tone('triangle', 640, 1680, 0.32, 0.08, 0.55);
        break;
      case 'ui':
        tone('sine', 660, 820, 0.06, 0, 0.45);
        break;
    }
  }
}

export const audioManager = new GameAudioManager();
