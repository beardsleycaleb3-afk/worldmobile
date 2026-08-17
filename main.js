/**
 * World Mobile Arena - Complete PWA Combat & System Engine
 * Optimized for mobile touch screens (350x550 viewport, 720x1440 resolution)
 */

import { drawFighter, drawVictoryCelebrationEffect, drawStageLandmarks } from './renderer.js';
import { EnemyController } from './enemy.js';

// --- SOUND ENGINE (Web Audio API Synthesizer) ---
class SoundEngine {
  constructor() {
    this.ctx = null;
    this.bgmPlaying = false;
    this.bgmTimer = null;
    this.isSfxEnabled = true;
    this.isBgmEnabled = true;
  }

  init() {
    if (!this.ctx) {
      const AudioContext = window.AudioContext || window.webkitAudioContext;
      if (AudioContext) {
        this.ctx = new AudioContext();
      }
    }
    if (this.ctx && this.ctx.state === 'suspended') {
      this.ctx.resume();
    }
  }

  playPunch() {
    if (!this.isSfxEnabled) return;
    this.init();
    if (!this.ctx) return;
    const osc = this.ctx.createOscillator();
    const gain = this.ctx.createGain();
    osc.type = 'triangle';
    osc.frequency.setValueAtTime(180, this.ctx.currentTime);
    osc.frequency.exponentialRampToValueAtTime(40, this.ctx.currentTime + 0.1);
    gain.gain.setValueAtTime(0.3, this.ctx.currentTime);
    gain.gain.linearRampToValueAtTime(0.01, this.ctx.currentTime + 0.1);
    osc.connect(gain);
    gain.connect(this.ctx.destination);
    osc.start();
    osc.stop(this.ctx.currentTime + 0.1);
  }

  playHeavyKick() {
    if (!this.isSfxEnabled) return;
    this.init();
    if (!this.ctx) return;
    const osc = this.ctx.createOscillator();
    const gain = this.ctx.createGain();
    osc.type = 'sawtooth';
    osc.frequency.setValueAtTime(220, this.ctx.currentTime);
    osc.frequency.exponentialRampToValueAtTime(30, this.ctx.currentTime + 0.18);
    gain.gain.setValueAtTime(0.4, this.ctx.currentTime);
    gain.gain.linearRampToValueAtTime(0.01, this.ctx.currentTime + 0.18);
    osc.connect(gain);
    gain.connect(this.ctx.destination);
    osc.start();
    osc.stop(this.ctx.currentTime + 0.18);
  }

  playHit() {
    if (!this.isSfxEnabled) return;
    this.init();
    if (!this.ctx) return;
    const osc = this.ctx.createOscillator();
    const gain = this.ctx.createGain();
    osc.type = 'square';
    osc.frequency.setValueAtTime(240, this.ctx.currentTime);
    osc.frequency.exponentialRampToValueAtTime(60, this.ctx.currentTime + 0.12);
    gain.gain.setValueAtTime(0.35, this.ctx.currentTime);
    gain.gain.linearRampToValueAtTime(0.01, this.ctx.currentTime + 0.12);
    osc.connect(gain);
    gain.connect(this.ctx.destination);
    osc.start();
    osc.stop(this.ctx.currentTime + 0.12);
  }

  playBlock() {
    if (!this.isSfxEnabled) return;
    this.init();
    if (!this.ctx) return;
    const osc = this.ctx.createOscillator();
    const gain = this.ctx.createGain();
    osc.type = 'sine';
    osc.frequency.setValueAtTime(440, this.ctx.currentTime);
    osc.frequency.exponentialRampToValueAtTime(220, this.ctx.currentTime + 0.08);
    gain.gain.setValueAtTime(0.2, this.ctx.currentTime);
    gain.gain.linearRampToValueAtTime(0.01, this.ctx.currentTime + 0.08);
    osc.connect(gain);
    gain.connect(this.ctx.destination);
    osc.start();
    osc.stop(this.ctx.currentTime + 0.08);
  }

  playSpecial() {
    if (!this.isSfxEnabled) return;
    this.init();
    if (!this.ctx) return;
    const osc = this.ctx.createOscillator();
    const gain = this.ctx.createGain();
    osc.type = 'sawtooth';
    osc.frequency.setValueAtTime(150, this.ctx.currentTime);
    osc.frequency.linearRampToValueAtTime(600, this.ctx.currentTime + 0.3);
    gain.gain.setValueAtTime(0.4, this.ctx.currentTime);
    gain.gain.linearRampToValueAtTime(0.01, this.ctx.currentTime + 0.35);
    osc.connect(gain);
    gain.connect(this.ctx.destination);
    osc.start();
    osc.stop(this.ctx.currentTime + 0.35);
  }

  playVictory() {
    if (!this.isSfxEnabled) return;
    this.init();
    if (!this.ctx) return;
    const notes = [261.63, 329.63, 392.0, 523.25];
    notes.forEach((freq, i) => {
      const osc = this.ctx.createOscillator();
      const gain = this.ctx.createGain();
      osc.type = 'triangle';
      osc.frequency.setValueAtTime(freq, this.ctx.currentTime + i * 0.12);
      gain.gain.setValueAtTime(0.3, this.ctx.currentTime + i * 0.12);
      gain.gain.linearRampToValueAtTime(0.01, this.ctx.currentTime + i * 0.12 + 0.25);
      osc.connect(gain);
      gain.connect(this.ctx.destination);
      osc.start(this.ctx.currentTime + i * 0.12);
      osc.stop(this.ctx.currentTime + i * 0.12 + 0.25);
    });
  }

  startBgm() {
    if (this.bgmPlaying || !this.isBgmEnabled) return;
    this.init();
    if (!this.ctx) return;
    this.bgmPlaying = true;
    const chords = [110, 130.81, 146.83, 164.81];
    let step = 0;
    this.bgmTimer = setInterval(() => {
      if (!this.isBgmEnabled || !this.bgmPlaying) return;
      try {
        const osc = this.ctx.createOscillator();
        const gain = this.ctx.createGain();
        osc.type = 'sine';
        osc.frequency.setValueAtTime(chords[step % chords.length], this.ctx.currentTime);
        gain.gain.setValueAtTime(0.05, this.ctx.currentTime);
        gain.gain.linearRampToValueAtTime(0.001, this.ctx.currentTime + 0.3);
        osc.connect(gain);
        gain.connect(this.ctx.destination);
        osc.start();
        osc.stop(this.ctx.currentTime + 0.3);
        step++;
      } catch (e) {
        // Ignored
      }
    }, 320);
  }

  stopBgm() {
    this.bgmPlaying = false;
    if (this.bgmTimer) {
      clearInterval(this.bgmTimer);
      this.bgmTimer = null;
    }
  }
}

// --- ROSTER DATA, STAGES & DIFFICULTY TIERS ---
const FIGHTERS = [
  { id: 'xerxes', name: 'Xerxes', title: 'Persian Warlord', color: '#EAB308', accentColor: '#CA8A04', speed: 4.8, attackPower: 12, defense: 1.0, specialName: 'Solar Fury', avatar: '👑' },
  { id: 'tapio', name: 'Tapio', title: 'Crusader Knight', color: '#D97706', accentColor: '#B45309', speed: 4.2, attackPower: 14, defense: 1.15, specialName: 'Iron Tempest', avatar: '🛡️' },
  { id: 'angus', name: 'Angus', title: 'Highland Warrior', color: '#16A34A', accentColor: '#15803D', speed: 4.5, attackPower: 13, defense: 1.05, specialName: 'Thistle Storm', avatar: '⚔️' },
  { id: 'joon', name: 'Joon', title: 'Joseon Champion', color: '#2563EB', accentColor: '#1D4ED8', speed: 5.2, attackPower: 14, defense: 0.95, specialName: 'Dragon Rush', avatar: '🐉' },
  { id: 'otieno', name: 'Otieno', title: 'Maasai Warrior', color: '#DC2626', accentColor: '#B91C1C', speed: 5.5, attackPower: 13, defense: 0.9, specialName: 'Savanna Strike', avatar: '🦁' },
  { id: 'aldric', name: 'Aldric', title: 'Battle Mage', color: '#9333EA', accentColor: '#7E22CE', speed: 4.6, attackPower: 15, defense: 0.9, specialName: 'Arcane Blast', avatar: '🔮' },
  { id: 'seneb', name: 'Seneb', title: 'Pharaoh Guardian', color: '#D4A373', accentColor: '#A3704C', speed: 4.9, attackPower: 13, defense: 1.0, specialName: 'Sand Vortex', avatar: '🏛️' },
  { id: 'kade', name: 'Kade', title: 'Time Rogue', color: '#E11D48', accentColor: '#BE123C', speed: 5.4, attackPower: 14, defense: 0.9, specialName: 'Rogue Strike', avatar: '⏳' },
  { id: 'renzo', name: 'Renzo', title: 'MMA Champion', color: '#059669', accentColor: '#047857', speed: 5.0, attackPower: 14, defense: 1.0, specialName: 'Ground & Pound', avatar: '🥊' },
  { id: 'gorm', name: 'Gorm', title: 'Orc Berserker', color: '#4D7C0F', accentColor: '#3F6212', speed: 3.8, attackPower: 18, defense: 1.3, specialName: 'Battlecry Berserk', avatar: '👹' }
];

const STAGES = [
  { id: 'persepolis', name: 'Persepolis Palace', location: 'Ancient Persia', bg1: '#3B1E08', bg2: '#C47A1E', floor: '#4A341E', accent: '#FFD700', tier: 1, landmark: 'columns' },
  { id: 'fjord', name: 'Nordic Glacial Fjord', location: 'Finland', bg1: '#0B192C', bg2: '#387478', floor: '#243642', accent: '#68D2E8', tier: 2, landmark: 'aurora' },
  { id: 'crags', name: 'Highland Standing Stones', location: 'Scotland', bg1: '#1E2A1E', bg2: '#4A5D4E', floor: '#2D372E', accent: '#86A789', tier: 3, landmark: 'stones' },
  { id: 'imperial_gate', name: 'Joseon Imperial Gate', location: 'Korea', bg1: '#0F1A30', bg2: '#344C64', floor: '#1B2430', accent: '#577BC1', tier: 4, landmark: 'pagoda' },
  { id: 'savanna', name: 'Serengeti Savanna', location: 'Kenya', bg1: '#5C1D06', bg2: '#D9534F', floor: '#3E2723', accent: '#FF9800', tier: 5, landmark: 'acacia' },
  { id: 'celestial_spire', name: 'Astral Celestial Spire', location: 'Arcane Realm', bg1: '#190033', bg2: '#4D0066', floor: '#240046', accent: '#B5179E', tier: 6, landmark: 'runes' },
  { id: 'temple_ra', name: 'Temple of the Sun God', location: 'Egypt', bg1: '#4A3B18', bg2: '#D4A373', floor: '#582F0E', accent: '#E9D8A6', tier: 7, landmark: 'pyramids' },
  { id: 'metropolis_1942', name: 'Noir Metropolis 1942', location: 'Neon Noir', bg1: '#0D0D1A', bg2: '#281C38', floor: '#151520', accent: '#FF0055', tier: 8, landmark: 'skyline' },
  { id: 'brazil_octagon', name: 'Brazilian Octagon', location: 'Modern Arena', bg1: '#064E3B', bg2: '#047857', floor: '#022C22', accent: '#10B981', tier: 9, landmark: 'stadium' },
  { id: 'abyss', name: 'Coliseum of the Abyss', location: 'Dark Realm', bg1: '#2B0000', bg2: '#6B1A00', floor: '#1F0C07', accent: '#FF4500', tier: 10, landmark: 'lava' }
];

const DIFFICULTY_TIERS = [
  { tier: 1, label: 'NOVICE', speedMul: 0.85, aggro: 0.45, block: 0.15, hpMul: 1.0, atkMul: 1.0, title: 'Tier 1: Novice Initiation' },
  { tier: 2, label: 'NOVICE +', speedMul: 0.90, aggro: 0.50, block: 0.20, hpMul: 1.05, atkMul: 1.05, title: 'Tier 2: Nordic Trial' },
  { tier: 3, label: 'EASY', speedMul: 0.95, aggro: 0.55, block: 0.25, hpMul: 1.08, atkMul: 1.08, title: 'Tier 3: Highland Clash' },
  { tier: 4, label: 'MEDIUM', speedMul: 1.0, aggro: 0.60, block: 0.30, hpMul: 1.12, atkMul: 1.10, title: 'Tier 4: Joseon Duel' },
  { tier: 5, label: 'MEDIUM +', speedMul: 1.05, aggro: 0.65, block: 0.35, hpMul: 1.15, atkMul: 1.15, title: 'Tier 5: Savanna Challenge' },
  { tier: 6, label: 'HARD', speedMul: 1.10, aggro: 0.70, block: 0.40, hpMul: 1.20, atkMul: 1.20, title: 'Tier 6: Astral Sorcery' },
  { tier: 7, label: 'HARD +', speedMul: 1.15, aggro: 0.75, block: 0.45, hpMul: 1.22, atkMul: 1.22, title: 'Tier 7: Pharaoh Guardian' },
  { tier: 8, label: 'EXPERT', speedMul: 1.20, aggro: 0.80, block: 0.50, hpMul: 1.25, atkMul: 1.28, title: 'Tier 8: Noir Shadows' },
  { tier: 9, label: 'MASTER', speedMul: 1.25, aggro: 0.85, block: 0.55, hpMul: 1.30, atkMul: 1.32, title: 'Tier 9: Octagon Apex' },
  { tier: 10, label: 'CHAMPION APEX', speedMul: 1.35, aggro: 0.90, block: 0.60, hpMul: 1.40, atkMul: 1.40, title: 'Tier 10: Grand Champion' }
];

// --- APP & GAME STATE CONTROLLER ---
class GameApp {
  constructor() {
    this.sound = new SoundEngine();
    this.currentScreen = 'console'; // 'console', 'arena', 'roster', 'leaderboard', 'config'
    this.p1Fighter = FIGHTERS[0];
    this.cpuFighter = FIGHTERS[1];

    // Stats & Persistence
    this.stats = this.loadStats();
    this.leaderboard = this.loadLeaderboard();

    // Ensure active stage corresponds to current progression tier
    this.stage = STAGES[(this.stats.currentTier - 1) % STAGES.length];
    this.cpuFighter = FIGHTERS[this.stats.currentTier % FIGHTERS.length];

    // Combat Engine variables
    this.canvas = null;
    this.ctx = null;
    this.running = false;
    this.lastTime = 0;

    // Fighters in Match
    this.p1 = null;
    this.p2 = null;
    this.projectiles = [];
    this.particles = [];
    this.roundTime = 60;
    this.roundTimer = 0;
    this.p1Wins = 0;
    this.p2Wins = 0;
    this.matchOver = false;
    this.matchWinner = null;
    this.comboCount = 0;
    this.comboTimer = 0;
    this.lastTierUnlocked = 0;
    this.leaderboardSort = 'score'; // 'score' | 'streak' | 'victories'

    // Touch inputs
    this.input = {
      left: false,
      right: false,
      up: false,
      down: false,
      lightPunch: false,
      heavyKick: false,
      special: false,
      block: false
    };

    this.initDOM();
    this.initTouchControls();
    this.renderScreen();
  }

  loadStats() {
    const raw = localStorage.getItem('world_mobile_stats');
    if (raw) {
      try {
        const parsed = JSON.parse(raw);
        if (!parsed.highestTier) parsed.highestTier = 1;
        if (!parsed.currentTier) parsed.currentTier = parsed.highestTier;
        return parsed;
      } catch (e) {}
    }
    return {
      displayName: 'Warrior #' + Math.floor(1000 + Math.random() * 9000),
      highScore: 12500,
      currentWinStreak: 0,
      bestWinStreak: 4,
      totalVictories: 12,
      totalFights: 18,
      highestTier: 1,
      currentTier: 1,
      fighter: 'Xerxes'
    };
  }

  saveStats() {
    localStorage.setItem('world_mobile_stats', JSON.stringify(this.stats));
  }

  loadLeaderboard() {
    const raw = localStorage.getItem('world_mobile_leaderboard_cache');
    if (raw) {
      try {
        return JSON.parse(raw);
      } catch (e) {}
    }
    return [
      { id: '1', displayName: 'ApexChampion', fighter: 'Xerxes', highScore: 48000, bestWinStreak: 12, totalVictories: 38 },
      { id: '2', displayName: 'ShadowBlade', fighter: 'Lyra', highScore: 41200, bestWinStreak: 9, totalVictories: 31 },
      { id: '3', displayName: 'RoninKensei', fighter: 'Ronin', highScore: 36500, bestWinStreak: 7, totalVictories: 26 },
      { id: '4', displayName: 'ValkyrieQueen', fighter: 'Valkyrie', highScore: 29000, bestWinStreak: 5, totalVictories: 20 },
      { id: 'self', displayName: this.stats.displayName, fighter: this.stats.fighter, highScore: this.stats.highScore, bestWinStreak: this.stats.bestWinStreak, totalVictories: this.stats.totalVictories }
    ];
  }

  saveLeaderboard() {
    localStorage.setItem('world_mobile_leaderboard_cache', JSON.stringify(this.leaderboard));
  }

  initDOM() {
    this.container = document.getElementById('app');
  }

  navigate(screen) {
    this.currentScreen = screen;
    if (screen === 'arena') {
      this.sound.init();
      this.sound.startBgm();
      this.startMatch();
    } else {
      this.sound.stopBgm();
      this.running = false;
    }
    this.renderScreen();
  }

  renderScreen() {
    if (!this.container) return;

    let html = '';
    switch (this.currentScreen) {
      case 'console':
        html = this.renderConsoleHTML();
        break;
      case 'arena':
        html = this.renderArenaHTML();
        break;
      case 'roster':
        html = this.renderRosterHTML();
        break;
      case 'leaderboard':
        html = this.renderLeaderboardHTML();
        break;
      case 'config':
        html = this.renderConfigHTML();
        break;
    }

    this.container.innerHTML = html;
    this.attachScreenEvents();

    if (this.currentScreen === 'arena') {
      this.initArenaCanvas();
    }
  }

  renderConsoleHTML() {
    const myRank = this.getPlayerRank();
    return `
      <div class="screen-console">
        <!-- Top App Bar -->
        <header class="top-nav">
          <div class="brand">
            <span class="brand-badge">PWA</span>
            <h1>WORLD MOBILE</h1>
          </div>
          <div class="actions">
            <button id="btn-to-config" class="icon-btn" aria-label="Settings">⚙️</button>
          </div>
        </header>

        <!-- Scrollable Bento Grid -->
        <div class="bento-container">
          <!-- Main Hero Fight Card -->
          <div class="bento-card hero-card" id="card-hero-fight">
            <div class="hero-header">
              <span class="badge live-badge">TIER ${this.stats.currentTier} • ${DIFFICULTY_TIERS[this.stats.currentTier - 1].label}</span>
              <span class="stage-tag">${this.stage.name}</span>
            </div>
            <div class="versus-preview">
              <div class="fighter-side p1">
                <span class="avatar">${this.p1Fighter.avatar}</span>
                <span class="name">${this.p1Fighter.name}</span>
                <span class="role">PLAYER 1</span>
              </div>
              <div class="vs-divider">VS</div>
              <div class="fighter-side cpu">
                <span class="avatar">${this.cpuFighter.avatar}</span>
                <span class="name">${this.cpuFighter.name}</span>
                <span class="role">TIER ${this.stats.currentTier} BOSS</span>
              </div>
            </div>
            <button id="btn-quick-fight" class="btn-primary-large">
              <span>⚔️ BATTLE TIER ${this.stats.currentTier}</span>
            </button>
          </div>

          <!-- Firestore Leaderboard Summary Card -->
          <div class="bento-card leaderboard-summary-card" id="card-leaderboard-summary">
            <div class="card-head">
              <div class="card-head-title">
                <span class="badge gold-badge">GLOBAL</span>
                <h3>LEADERBOARD</h3>
              </div>
              <span class="action-link">VIEW ALL ›</span>
            </div>
            <div class="user-rank-strip">
              <div class="rank-circle">#${myRank}</div>
              <div class="user-meta">
                <div class="user-name">${this.stats.displayName}</div>
                <div class="user-sub">${this.stats.totalVictories} Victories • Best Streak ${this.stats.bestWinStreak}</div>
              </div>
              <div class="streak-badge">${this.stats.currentWinStreak} 🔥 STREAK</div>
            </div>
          </div>

          <!-- Level Progression & Tournament Tier Card -->
          <div class="bento-card campaign-card" id="card-campaign">
            <div class="card-head">
              <span class="badge blue-badge">PROGRESSION</span>
              <span class="tier-indicator">TIER ${this.stats.currentTier}/10 (UNLOCKED ${this.stats.highestTier})</span>
            </div>
            <p class="campaign-desc">
              ${this.stats.highestTier >= 10 
                ? '🏆 All 10 tiers & background stages unlocked! You are the Grand Champion.'
                : `Win Tier ${this.stats.highestTier} to unlock <strong>${STAGES[this.stats.highestTier].name}</strong> (${DIFFICULTY_TIERS[this.stats.highestTier].label}).`}
            </p>
            <div class="progress-bar-bg">
              <div class="progress-bar-fill" style="width: ${(this.stats.highestTier / 10) * 100}%;"></div>
            </div>
          </div>

          <!-- Fighter Selection Quick Card -->
          <div class="bento-card roster-card" id="card-roster-quick">
            <div class="card-head">
              <h3>SELECT FIGHTER</h3>
              <span class="action-link">ROSTER (10) ›</span>
            </div>
            <div class="fighter-mini-grid" style="grid-template-columns: repeat(5, 1fr);">
              ${FIGHTERS.slice(0, 5).map(f => `
                <div class="mini-fighter-item ${f.id === this.p1Fighter.id ? 'active' : ''}" data-fighter-id="${f.id}">
                  <span class="mini-avatar">${f.avatar}</span>
                  <span class="mini-name">${f.name}</span>
                </div>
              `).join('')}
            </div>
          </div>
        </div>

        <!-- Bottom Navigation Bar -->
        <nav class="bottom-bar">
          <button class="nav-item active" id="nav-console"><span class="icon">🎮</span><span>Console</span></button>
          <button class="nav-item" id="nav-arena"><span class="icon">⚔️</span><span>Arena</span></button>
          <button class="nav-item" id="nav-roster"><span class="icon">👥</span><span>Roster</span></button>
          <button class="nav-item" id="nav-scores"><span class="icon">🏆</span><span>Scores</span></button>
        </nav>
      </div>
    `;
  }

  renderArenaHTML() {
    return `
      <div class="screen-arena">
        <!-- In-game HUD -->
        <div class="arena-hud">
          <div class="hud-top">
            <div class="fighter-hud p1-hud">
              <div class="fighter-info">
                <span class="hud-name">${this.p1Fighter.name}</span>
                <span class="hud-rounds">${'🔴'.repeat(this.p1Wins)}</span>
              </div>
              <div class="hud-bar-bg"><div id="p1-hp" class="hud-hp-fill" style="width: 100%;"></div></div>
              <div class="hud-bar-bg super-bar"><div id="p1-sp" class="hud-sp-fill" style="width: 0%;"></div></div>
            </div>

            <div class="timer-box">
              <span id="match-timer">60</span>
            </div>

            <div class="fighter-hud p2-hud">
              <div class="fighter-info">
                <span class="hud-rounds">${'🔴'.repeat(this.p2Wins)}</span>
                <span class="hud-name">${this.cpuFighter.name}</span>
              </div>
              <div class="hud-bar-bg"><div id="p2-hp" class="hud-hp-fill" style="width: 100%;"></div></div>
              <div class="hud-bar-bg super-bar"><div id="p2-sp" class="hud-sp-fill" style="width: 0%;"></div></div>
            </div>
          </div>

          <div class="hud-sub">
            <span id="combo-hud" class="combo-text"></span>
            <button id="btn-pause-match" class="btn-pause">PAUSE</button>
          </div>
        </div>

        <!-- 60FPS Combat Canvas -->
        <div class="canvas-wrapper">
          <canvas id="combat-canvas" width="350" height="280"></canvas>
        </div>

        <!-- Mobile Touch Controls Layout (D-Pad + Action Buttons) -->
        <div class="touch-controls-container">
          <!-- Left Virtual D-Pad -->
          <div class="dpad-grid" id="touch-dpad">
            <div class="dpad-btn up" data-dir="up">▲</div>
            <div class="dpad-btn left" data-dir="left">◀</div>
            <div class="dpad-center">●</div>
            <div class="dpad-btn right" data-dir="right">▶</div>
            <div class="dpad-btn down" data-dir="down">▼</div>
          </div>

          <!-- Right Combat Action Buttons -->
          <div class="action-buttons-cluster">
            <div class="btn-row">
              <button class="touch-btn lp-btn" id="btn-touch-lp" data-action="lp">
                <span>LP</span>
                <small>Punch</small>
              </button>
              <button class="touch-btn hp-btn" id="btn-touch-hp" data-action="hp">
                <span>HP</span>
                <small>Kick</small>
              </button>
            </div>
            <div class="btn-row">
              <button class="touch-btn sp-btn" id="btn-touch-sp" data-action="sp">
                <span>SP</span>
                <small>Super</small>
              </button>
              <button class="touch-btn blk-btn" id="btn-touch-blk" data-action="blk">
                <span>BLK</span>
                <small>Guard</small>
              </button>
            </div>
          </div>
        </div>

        <!-- End of Match Result Overlay Modal -->
        <div id="match-dialog" class="match-dialog hidden">
          <div class="dialog-card">
            <h2 id="dialog-title">VICTORY!</h2>
            <p id="dialog-message">Match concluded.</p>
            <div class="dialog-stats" id="dialog-stats-summary"></div>
            <div class="dialog-buttons">
              <button id="btn-rematch" class="btn-primary">REMATCH</button>
              <button id="btn-arena-scores" class="btn-secondary">LEADERBOARD</button>
              <button id="btn-arena-exit" class="btn-secondary">CONSOLE</button>
            </div>
          </div>
        </div>
      </div>
    `;
  }

  renderRosterHTML() {
    return `
      <div class="screen-roster">
        <header class="top-nav">
          <button id="btn-roster-back" class="icon-btn">←</button>
          <h1>CHAMPIONS ROSTER</h1>
          <div style="width:34px;"></div>
        </header>

        <div class="roster-list">
          ${FIGHTERS.map(f => `
            <div class="roster-card-item ${f.id === this.p1Fighter.id ? 'selected' : ''}" data-roster-id="${f.id}">
              <div class="roster-avatar-box" style="background:${f.color}">
                <span class="avatar-emoji">${f.avatar}</span>
              </div>
              <div class="roster-info">
                <h3>${f.name}</h3>
                <span class="roster-title">${f.title}</span>
                <div class="stats-pills">
                  <span>ATK: ${f.attackPower}</span>
                  <span>SPD: ${f.speed}</span>
                  <span>DEF: ${f.defense}x</span>
                </div>
                <small class="special-name">Super: ${f.specialName}</small>
              </div>
              <button class="btn-select-fighter ${f.id === this.p1Fighter.id ? 'active' : ''}">
                ${f.id === this.p1Fighter.id ? 'ACTIVE' : 'SELECT'}
              </button>
            </div>
          `).join('')}
        </div>
      </div>
    `;
  }

  renderLeaderboardHTML() {
    let sorted = [...this.leaderboard];
    if (this.leaderboardSort === 'streak') {
      sorted.sort((a, b) => b.bestWinStreak - a.bestWinStreak);
    } else if (this.leaderboardSort === 'victories') {
      sorted.sort((a, b) => b.totalVictories - a.totalVictories);
    } else {
      sorted.sort((a, b) => b.highScore - a.highScore);
    }

    return `
      <div class="screen-leaderboard">
        <header class="top-nav">
          <button id="btn-scores-back" class="icon-btn">←</button>
          <div class="header-center">
            <h1>GLOBAL LEADERBOARD</h1>
            <span class="sub-badge">FIRESTORE CLOUD SYNC</span>
          </div>
          <button id="btn-refresh-scores" class="icon-btn" title="Refresh Live Scores">🔄</button>
        </header>

        <div class="leaderboard-content">
          <!-- Player Profile & Global Stats Bento Card -->
          <div class="bento-card user-profile-card">
            <div class="profile-header">
              <div class="profile-avatar">${this.p1Fighter.avatar}</div>
              <div class="profile-details">
                <div class="profile-name" id="user-display-name">${this.stats.displayName} ✏️</div>
                <span class="profile-sub">Favorite Fighter: <strong>${this.stats.fighter}</strong></span>
              </div>
            </div>
            <div class="profile-stats-grid">
              <div class="stat-box">
                <label>WIN STREAK</label>
                <strong>${this.stats.currentWinStreak} 🔥</strong>
                <small>Best: ${this.stats.bestWinStreak}</small>
              </div>
              <div class="stat-box">
                <label>VICTORIES</label>
                <strong>${this.stats.totalVictories} ⚔️</strong>
                <small>Matches: ${this.stats.totalFights}</small>
              </div>
              <div class="stat-box">
                <label>HIGH SCORE</label>
                <strong>${this.stats.highScore}</strong>
                <small>Tier ${this.stats.highestTier}/10</small>
              </div>
            </div>
          </div>

          <!-- Sort Filter Chips -->
          <div class="sort-filter-bar" style="display:flex;gap:6px;margin:4px 0 10px 0;">
            <button class="sort-chip ${this.leaderboardSort === 'score' ? 'active' : ''}" data-sort="score" style="flex:1;padding:6px 4px;font-size:10px;font-weight:700;border-radius:8px;border:1px solid ${this.leaderboardSort === 'score' ? '#3B82F6' : '#334155'};background:${this.leaderboardSort === 'score' ? '#1E3A8A' : '#1E293B'};color:${this.leaderboardSort === 'score' ? '#93C5FD' : '#94A3B8'};">
              🏆 High Score
            </button>
            <button class="sort-chip ${this.leaderboardSort === 'streak' ? 'active' : ''}" data-sort="streak" style="flex:1;padding:6px 4px;font-size:10px;font-weight:700;border-radius:8px;border:1px solid ${this.leaderboardSort === 'streak' ? '#F59E0B' : '#334155'};background:${this.leaderboardSort === 'streak' ? '#78350F' : '#1E293B'};color:${this.leaderboardSort === 'streak' ? '#FDE68A' : '#94A3B8'};">
              🔥 Win Streak
            </button>
            <button class="sort-chip ${this.leaderboardSort === 'victories' ? 'active' : ''}" data-sort="victories" style="flex:1;padding:6px 4px;font-size:10px;font-weight:700;border-radius:8px;border:1px solid ${this.leaderboardSort === 'victories' ? '#10B981' : '#334155'};background:${this.leaderboardSort === 'victories' ? '#064E3B' : '#1E293B'};color:${this.leaderboardSort === 'victories' ? '#A7F3D0' : '#94A3B8'};">
              ⚔️ Victories
            </button>
          </div>

          <!-- Top 3 Champions Podium -->
          <div class="podium-row">
            ${sorted.slice(0, 3).map((item, idx) => {
              const primaryStat = this.leaderboardSort === 'streak' 
                ? `${item.bestWinStreak} 🔥` 
                : this.leaderboardSort === 'victories' 
                ? `${item.totalVictories} ⚔️` 
                : `${item.highScore} PTS`;
              return `
                <div class="podium-box rank-${idx + 1}">
                  <span class="podium-badge">${idx === 0 ? '👑 1ST' : idx === 1 ? '🥈 2ND' : '🥉 3RD'}</span>
                  <span class="podium-name">${item.displayName}</span>
                  <strong class="podium-score">${primaryStat}</strong>
                </div>
              `;
            }).join('')}
          </div>

          <!-- Ranking List -->
          <div class="ranking-list">
            ${sorted.map((item, idx) => {
              const isSelf = item.id === 'self' || item.displayName === this.stats.displayName;
              return `
                <div class="rank-row ${isSelf ? 'self' : ''}">
                  <span class="rank-num">#${idx + 1}</span>
                  <div class="rank-info">
                    <strong>${item.displayName} ${isSelf ? '<span style="font-size:9px;color:#3B82F6;">(YOU)</span>' : ''}</strong>
                    <small>${item.fighter} • ⚔️ ${item.totalVictories} Victories • 🔥 ${item.bestWinStreak} Best Streak</small>
                  </div>
                  <div class="rank-points">
                    <strong>${this.leaderboardSort === 'streak' ? `${item.bestWinStreak} 🔥` : this.leaderboardSort === 'victories' ? `${item.totalVictories} ⚔️` : item.highScore}</strong>
                    <small>${this.leaderboardSort === 'streak' ? 'STREAK' : this.leaderboardSort === 'victories' ? 'WINS' : 'PTS'}</small>
                  </div>
                </div>
              `;
            }).join('')}
          </div>
        </div>
      </div>
    `;
  }

  renderConfigHTML() {
    return `
      <div class="screen-config">
        <header class="top-nav">
          <button id="btn-config-back" class="icon-btn">←</button>
          <h1>SETTINGS</h1>
          <div style="width:34px;"></div>
        </header>

        <div class="config-list">
          <div class="bento-card config-card">
            <h3>Audio Controls</h3>
            <div class="config-toggle-row">
              <span>Sound Effects (SFX)</span>
              <input type="checkbox" id="toggle-sfx" ${this.sound.isSfxEnabled ? 'checked' : ''}>
            </div>
            <div class="config-toggle-row">
              <span>Background Synthesizer (BGM)</span>
              <input type="checkbox" id="toggle-bgm" ${this.sound.isBgmEnabled ? 'checked' : ''}>
            </div>
          </div>

          <div class="bento-card config-card">
            <div style="display:flex;justify-content:space-between;align-items:center;margin-bottom:8px;">
              <h3>Select Arena Stage</h3>
              <span class="badge blue-badge">TIER ${this.stats.highestTier}/10 UNLOCKED</span>
            </div>
            <div class="stage-selector">
              ${STAGES.map(s => {
                const isUnlocked = s.tier <= this.stats.highestTier;
                const isActive = s.id === this.stage.id;
                const tierInfo = DIFFICULTY_TIERS[s.tier - 1];
                return `
                  <div class="stage-option ${isActive ? 'active' : ''} ${!isUnlocked ? 'locked' : ''}" 
                       data-stage-id="${s.id}" 
                       data-tier="${s.tier}"
                       style="${!isUnlocked ? 'opacity: 0.55; border-style: dashed;' : ''}">
                    <div style="display:flex;justify-content:space-between;align-items:center;">
                      <strong style="font-size:10px;">${isUnlocked ? s.name : '🔒 ' + s.name}</strong>
                      <span style="font-size:8px;font-weight:800;color:#3B82F6;">T${s.tier}</span>
                    </div>
                    <div style="font-size:8px;color:#64748B;margin-top:2px;">
                      ${isUnlocked ? `${s.location} • ${tierInfo.label}` : `Unlock at Tier ${s.tier}`}
                    </div>
                  </div>
                `;
              }).join('')}
            </div>
          </div>

          <div class="bento-card config-card">
            <h3>PWA & Level Progression Engine</h3>
            <p style="font-size:11px;color:#94a3b8;line-height:1.5;">
              Wired on root with <code>./index.html</code>, <code>./manifest.json</code>, <code>./sw.js</code>. Defeating each opponent unlocks the next difficulty tier & background stage!
            </p>
          </div>
        </div>
      </div>
    `;
  }

  attachScreenEvents() {
    // Console events
    const heroCard = document.getElementById('card-hero-fight');
    if (heroCard) heroCard.onclick = () => this.navigate('arena');

    const quickFight = document.getElementById('btn-quick-fight');
    if (quickFight) quickFight.onclick = (e) => { e.stopPropagation(); this.navigate('arena'); };

    const lbCard = document.getElementById('card-leaderboard-summary');
    if (lbCard) lbCard.onclick = () => this.navigate('leaderboard');

    const rosterCard = document.getElementById('card-roster-quick');
    if (rosterCard) rosterCard.onclick = () => this.navigate('roster');

    const toConfig = document.getElementById('btn-to-config');
    if (toConfig) toConfig.onclick = () => this.navigate('config');

    // Bottom navigation items
    const navConsole = document.getElementById('nav-console');
    if (navConsole) navConsole.onclick = () => this.navigate('console');
    const navArena = document.getElementById('nav-arena');
    if (navArena) navArena.onclick = () => this.navigate('arena');
    const navRoster = document.getElementById('nav-roster');
    if (navRoster) navRoster.onclick = () => this.navigate('roster');
    const navScores = document.getElementById('nav-scores');
    if (navScores) navScores.onclick = () => this.navigate('leaderboard');

    // Fighter quick selectors
    document.querySelectorAll('.mini-fighter-item').forEach(el => {
      el.onclick = (e) => {
        e.stopPropagation();
        const fid = el.getAttribute('data-fighter-id');
        const found = FIGHTERS.find(f => f.id === fid);
        if (found) {
          this.p1Fighter = found;
          this.stats.fighter = found.name;
          this.saveStats();
          this.renderScreen();
        }
      };
    });

    // Roster events
    const rosterBack = document.getElementById('btn-roster-back');
    if (rosterBack) rosterBack.onclick = () => this.navigate('console');
    document.querySelectorAll('.roster-card-item').forEach(el => {
      el.onclick = () => {
        const fid = el.getAttribute('data-roster-id');
        const found = FIGHTERS.find(f => f.id === fid);
        if (found) {
          this.p1Fighter = found;
          this.stats.fighter = found.name;
          this.saveStats();
          this.renderScreen();
        }
      };
    });

    // Leaderboard events
    const scoresBack = document.getElementById('btn-scores-back');
    if (scoresBack) scoresBack.onclick = () => this.navigate('console');

    const refreshScores = document.getElementById('btn-refresh-scores');
    if (refreshScores) {
      refreshScores.onclick = () => {
        this.renderScreen();
      };
    }

    document.querySelectorAll('.sort-chip').forEach(el => {
      el.onclick = () => {
        const sortType = el.getAttribute('data-sort');
        if (sortType) {
          this.leaderboardSort = sortType;
          this.renderScreen();
        }
      };
    });

    const editName = document.getElementById('user-display-name');
    if (editName) {
      editName.onclick = () => {
        const newName = prompt('Enter your fighter alias for the leaderboard:', this.stats.displayName);
        if (newName && newName.trim()) {
          this.stats.displayName = newName.trim().slice(0, 20);
          this.saveStats();
          const selfEntry = this.leaderboard.find(x => x.id === 'self');
          if (selfEntry) selfEntry.displayName = this.stats.displayName;
          this.saveLeaderboard();
          this.renderScreen();
        }
      };
    }

    // Config events
    const configBack = document.getElementById('btn-config-back');
    if (configBack) configBack.onclick = () => this.navigate('console');

    const sfxToggle = document.getElementById('toggle-sfx');
    if (sfxToggle) {
      sfxToggle.onchange = (e) => {
        this.sound.isSfxEnabled = e.target.checked;
      };
    }
    const bgmToggle = document.getElementById('toggle-bgm');
    if (bgmToggle) {
      bgmToggle.onchange = (e) => {
        this.sound.isBgmEnabled = e.target.checked;
      };
    }

    document.querySelectorAll('.stage-option').forEach(el => {
      el.onclick = () => {
        const sid = el.getAttribute('data-stage-id');
        const tier = parseInt(el.getAttribute('data-tier'), 10);
        if (tier > this.stats.highestTier) {
          alert(`🔒 Stage Locked!\nDefeat Tier ${tier - 1} in the Arena to unlock this stage and difficulty tier.`);
          return;
        }
        const found = STAGES.find(s => s.id === sid);
        if (found) {
          this.stage = found;
          this.stats.currentTier = found.tier;
          this.cpuFighter = FIGHTERS[found.tier % FIGHTERS.length];
          this.saveStats();
          this.renderScreen();
        }
      };
    });

    // Arena in-match modal actions
    const pauseBtn = document.getElementById('btn-pause-match');
    if (pauseBtn) {
      pauseBtn.onclick = () => {
        this.running = !this.running;
        pauseBtn.innerText = this.running ? 'PAUSE' : 'RESUME';
      };
    }

    const rematchBtn = document.getElementById('btn-rematch');
    if (rematchBtn) {
      rematchBtn.onclick = () => {
        this.startMatch();
        const dialog = document.getElementById('match-dialog');
        if (dialog) dialog.classList.add('hidden');
      };
    }

    const arenaScores = document.getElementById('btn-arena-scores');
    if (arenaScores) {
      arenaScores.onclick = () => {
        this.navigate('leaderboard');
      };
    }

    const arenaExit = document.getElementById('btn-arena-exit');
    if (arenaExit) {
      arenaExit.onclick = () => {
        this.navigate('console');
      };
    }
  }

  initTouchControls() {
    // Prevent zoom/pinch on game controls
    const handleTouch = (key, state) => {
      this.input[key] = state;
      if (state) {
        if (key === 'lightPunch') this.triggerP1Attack('lp');
        if (key === 'heavyKick') this.triggerP1Attack('hp');
        if (key === 'special') this.triggerP1Attack('sp');
      }
    };

    document.addEventListener('touchstart', (e) => {
      const target = e.target.closest('[data-dir], [data-action]');
      if (!target) return;
      e.preventDefault();
      const dir = target.getAttribute('data-dir');
      const act = target.getAttribute('data-action');
      if (dir) handleTouch(dir, true);
      if (act === 'lp') handleTouch('lightPunch', true);
      if (act === 'hp') handleTouch('heavyKick', true);
      if (act === 'sp') handleTouch('special', true);
      if (act === 'blk') handleTouch('block', true);
    }, { passive: false });

    document.addEventListener('touchend', (e) => {
      const target = e.target.closest('[data-dir], [data-action]');
      if (!target) return;
      e.preventDefault();
      const dir = target.getAttribute('data-dir');
      const act = target.getAttribute('data-action');
      if (dir) handleTouch(dir, false);
      if (act === 'lp') handleTouch('lightPunch', false);
      if (act === 'hp') handleTouch('heavyKick', false);
      if (act === 'sp') handleTouch('special', false);
      if (act === 'blk') handleTouch('block', false);
    }, { passive: false });
  }

  getPlayerRank() {
    const sorted = [...this.leaderboard].sort((a, b) => b.highScore - a.highScore);
    const idx = sorted.findIndex(item => item.id === 'self' || item.displayName === this.stats.displayName);
    return idx >= 0 ? idx + 1 : 1;
  }

  // --- COMBAT SIMULATION & CANVAS ---
  initArenaCanvas() {
    this.canvas = document.getElementById('combat-canvas');
    if (!this.canvas) return;
    this.ctx = this.canvas.getContext('2d');
    this.running = true;
    this.lastTime = performance.now();
    requestAnimationFrame((t) => this.gameLoop(t));
  }

  startMatch() {
    this.roundTime = 60;
    this.roundTimer = 0;
    this.matchOver = false;
    this.matchWinner = null;
    this.projectiles = [];
    this.particles = [];

    // Sync active stage and CPU opponent according to current progression tier
    this.stage = STAGES[(this.stats.currentTier - 1) % STAGES.length];
    this.cpuFighter = FIGHTERS[this.stats.currentTier % FIGHTERS.length];
    const tierConfig = DIFFICULTY_TIERS[(this.stats.currentTier - 1) % DIFFICULTY_TIERS.length];

    // P1 Instance
    this.p1 = {
      x: 70,
      y: 200,
      vx: 0,
      vy: 0,
      isGrounded: true,
      hp: 100,
      maxHp: 100,
      sp: 20,
      maxSp: 100,
      state: 'idle', // 'idle', 'moving', 'punching', 'kicking', 'special', 'blocking', 'hit', 'knockdown', 'victory'
      stateTimer: 0,
      facing: 1, // 1 for right, -1 for left
      fighter: this.p1Fighter
    };

    // CPU P2 Instance via EnemyController
    this.p2 = new EnemyController(this.cpuFighter, tierConfig);
  }

  triggerP1Attack(type) {
    if (!this.p1 || this.matchOver || this.p1.state === 'hit' || this.p1.state === 'knockdown') return;
    if (type === 'lp') {
      this.p1.state = 'punching';
      this.p1.stateTimer = 15;
      this.sound.playPunch();
      this.checkMeleeHit(this.p1, this.p2, 10, 20);
    } else if (type === 'hp') {
      this.p1.state = 'kicking';
      this.p1.stateTimer = 22;
      this.sound.playHeavyKick();
      this.checkMeleeHit(this.p1, this.p2, 18, 35);
    } else if (type === 'sp') {
      if (this.p1.sp >= 30) {
        this.p1.sp -= 30;
        this.p1.state = 'special';
        this.p1.stateTimer = 30;
        this.sound.playSpecial();
        this.spawnProjectile(this.p1.x + this.p1.facing * 20, this.p1.y - 25, this.p1.facing, this.p1Fighter.color);
      }
    }
  }

  spawnProjectile(x, y, dir, color) {
    this.projectiles.push({
      x,
      y,
      vx: dir * 7,
      color,
      radius: 12,
      owner: 1,
      lifetime: 60
    });
  }

  checkMeleeHit(attacker, defender, damage, range) {
    const dist = Math.abs(attacker.x - defender.x);
    if (dist < range + 20) {
      if (defender.state === 'blocking' || (defender === this.p1 && this.input.block)) {
        defender.hp -= Math.max(1, Math.floor(damage * 0.2));
        this.sound.playBlock();
        this.spawnHitSparks(defender.x, defender.y - 20, '#F59E0B');
      } else {
        defender.hp -= damage;
        defender.state = 'hit';
        defender.stateTimer = 18;
        defender.vx = attacker.facing * 4;
        attacker.sp = Math.min(100, attacker.sp + 12);
        if (attacker === this.p1) {
          this.comboCount++;
          this.comboTimer = 90;
        }
        this.sound.playHit();
        this.spawnHitSparks(defender.x, defender.y - 20, '#EF4444');
      }

      if (defender.hp <= 0) {
        defender.hp = 0;
        defender.state = 'knockdown';
        this.endMatch(attacker === this.p1 ? 'P1' : 'CPU');
      }
    }
  }

  spawnHitSparks(x, y, color) {
    for (let i = 0; i < 8; i++) {
      this.particles.push({
        x,
        y,
        vx: (Math.random() - 0.5) * 6,
        vy: (Math.random() - 0.5) * 6 - 2,
        color,
        life: 20
      });
    }
  }

  endMatch(winner) {
    this.matchOver = true;
    this.matchWinner = winner;
    const isP1Win = winner === 'P1';
    let newlyUnlocked = false;
    let unlockedTierNum = this.stats.highestTier;

    if (isP1Win) {
      this.p1.state = 'victory';
      if (typeof this.p2.setKnockdownState === 'function') {
        this.p2.setKnockdownState();
      } else {
        this.p2.state = 'knockdown';
      }
      this.p1Wins++;
      this.stats.totalVictories++;
      this.stats.currentWinStreak++;
      if (this.stats.currentWinStreak > this.stats.bestWinStreak) {
        this.stats.bestWinStreak = this.stats.currentWinStreak;
      }
      this.stats.highScore += 3500 + this.stats.currentWinStreak * 500 + this.stats.currentTier * 1000;

      // Unlock next tier & stage if beating current highest tier
      if (this.stats.currentTier >= this.stats.highestTier && this.stats.highestTier < 10) {
        this.stats.highestTier++;
        this.stats.currentTier = this.stats.highestTier;
        newlyUnlocked = true;
        unlockedTierNum = this.stats.highestTier;
      } else if (this.stats.currentTier < this.stats.highestTier) {
        this.stats.currentTier++;
      }

      // Update active stage and next opponent
      this.stage = STAGES[(this.stats.currentTier - 1) % STAGES.length];
      this.cpuFighter = FIGHTERS[this.stats.currentTier % FIGHTERS.length];

      this.sound.playVictory();
    } else {
      if (typeof this.p2.setVictoryState === 'function') {
        this.p2.setVictoryState(this.sound);
      } else {
        this.p2.state = 'victory';
        this.sound.playVictory();
      }
      this.p1.state = 'knockdown';
      this.p2Wins++;
      this.stats.currentWinStreak = 0;
    }
    this.stats.totalFights++;
    this.saveStats();

    // Update self in leaderboard
    const self = this.leaderboard.find(x => x.id === 'self');
    if (self) {
      self.highScore = this.stats.highScore;
      self.bestWinStreak = this.stats.bestWinStreak;
      self.totalVictories = this.stats.totalVictories;
      this.saveLeaderboard();
    }

    setTimeout(() => {
      const dialog = document.getElementById('match-dialog');
      const title = document.getElementById('dialog-title');
      const msg = document.getElementById('dialog-message');
      const statsSum = document.getElementById('dialog-stats-summary');
      const rematchBtn = document.getElementById('btn-rematch');
      if (dialog && title && msg && statsSum) {
        title.innerText = isP1Win ? 'VICTORY!' : 'DEFEAT';
        title.style.color = isP1Win ? '#10B981' : '#EF4444';
        msg.innerText = isP1Win 
          ? `Tier ${this.stats.currentTier - (newlyUnlocked ? 1 : 0)} Conquered!` 
          : `Tier ${this.stats.currentTier} overwhelmed your defenses.`;

        const nextStageObj = STAGES[(this.stats.currentTier - 1) % STAGES.length];
        const nextTierObj = DIFFICULTY_TIERS[(this.stats.currentTier - 1) % DIFFICULTY_TIERS.length];

        let unlockHtml = '';
        if (newlyUnlocked) {
          unlockHtml = `
            <div style="background:#FEF3C7;border:1px solid #F59E0B;border-radius:10px;padding:8px;margin-bottom:8px;text-align:left;">
              <div style="color:#B45309;font-weight:900;font-size:11px;">🎉 UNLOCKED TIER ${unlockedTierNum} & NEW STAGE!</div>
              <div style="color:#92400E;font-size:10px;margin-top:2px;">
                <strong>Stage:</strong> ${nextStageObj.name} (${nextStageObj.location})<br>
                <strong>Difficulty:</strong> ${nextTierObj.label}
              </div>
            </div>
          `;
        }

        statsSum.innerHTML = `
          ${unlockHtml}
          <div>Active Streak: <strong>${this.stats.currentWinStreak} 🔥</strong></div>
          <div>Total Victories: <strong>${this.stats.totalVictories} ⚔️</strong></div>
          <div>High Score: <strong>${this.stats.highScore} PTS</strong></div>
          <div style="margin-top:4px;color:#3B82F6;font-weight:700;">
            Next Match: Tier ${this.stats.currentTier} • ${nextStageObj.name}
          </div>
        `;

        if (rematchBtn) {
          rematchBtn.innerText = isP1Win ? `⚔️ FIGHT TIER ${this.stats.currentTier} (${nextStageObj.name})` : `RETRY TIER ${this.stats.currentTier}`;
        }

        dialog.classList.remove('hidden');
      }
    }, 800);
  }

  gameLoop(time) {
    if (!this.running || this.currentScreen !== 'arena') return;
    const dt = (time - this.lastTime) / 1000;
    this.lastTime = time;

    this.updateGame(dt);
    this.renderCanvas();

    requestAnimationFrame((t) => this.gameLoop(t));
  }

  updateGame(dt) {
    if (!this.p1 || !this.p2) return;

    // Timer
    this.roundTimer += dt;
    if (this.roundTimer >= 1 && this.roundTime > 0 && !this.matchOver) {
      this.roundTime--;
      this.roundTimer = 0;
      const elTimer = document.getElementById('match-timer');
      if (elTimer) elTimer.innerText = this.roundTime;
      if (this.roundTime <= 0) {
        this.endMatch(this.p1.hp >= this.p2.hp ? 'P1' : 'CPU');
      }
    }

    // P1 movement
    if (this.p1.state !== 'hit' && this.p1.state !== 'knockdown' && !this.matchOver) {
      if (this.input.left) {
        this.p1.vx = -this.p1Fighter.speed;
        this.p1.state = 'moving';
      } else if (this.input.right) {
        this.p1.vx = this.p1Fighter.speed;
        this.p1.state = 'moving';
      } else {
        this.p1.vx = 0;
        if (this.p1.state === 'moving') this.p1.state = 'idle';
      }

      if (this.input.up && this.p1.isGrounded) {
        this.p1.vy = -11;
        this.p1.isGrounded = false;
      }

      if (this.input.block) {
        this.p1.state = 'blocking';
      } else if (this.p1.state === 'blocking') {
        this.p1.state = 'idle';
      }
    }

    // Gravity & Physics
    [this.p1, this.p2].forEach(p => {
      p.vy += 0.6; // gravity
      p.x += p.vx;
      p.y += p.vy;

      if (p.y >= 220) {
        p.y = 220;
        p.vy = 0;
        p.isGrounded = true;
      }

      // Arena bounds
      if (p.x < 30) p.x = 30;
      if (p.x > 320) p.x = 320;

      // Timers
      if (p.stateTimer > 0) {
        p.stateTimer--;
        if (p.stateTimer <= 0 && p.state !== 'knockdown') {
          p.state = 'idle';
          p.vx = 0;
        }
      }
    });

    // Face each other
    if (this.p1.x < this.p2.x) {
      this.p1.facing = 1;
      this.p2.facing = -1;
    } else {
      this.p1.facing = -1;
      this.p2.facing = 1;
    }

    // Dynamic CPU AI scaled by unlocked difficulty tier
    if (!this.matchOver) {
      if (typeof this.p2.update === 'function') {
        this.p2.update(dt, this.p1, {
          onMeleeHit: (attacker, defender, damage, range) => {
            this.checkMeleeHit(attacker, defender, damage, range);
          }
        });
      } else {
        const tCfg = this.p2.tierConfig || DIFFICULTY_TIERS[0];
        const aiInterval = Math.max(18, Math.floor(42 / tCfg.speedMul));
        this.p2.aiTimer = (this.p2.aiTimer || 0) + 1;

        if (this.p2.aiTimer > aiInterval && this.p2.state === 'idle') {
          this.p2.aiTimer = 0;
          const dist = Math.abs(this.p1.x - this.p2.x);
          if (dist > 65) {
            this.p2.vx = this.p2.facing * (2.8 * tCfg.speedMul);
          } else {
            const rand = Math.random();
            const baseDmg = Math.round(this.p2.fighter.attackPower * tCfg.atkMul);

            if (rand < tCfg.aggro * 0.5) {
              this.p2.state = 'punching';
              this.p2.stateTimer = Math.max(10, Math.floor(16 / tCfg.speedMul));
              this.checkMeleeHit(this.p2, this.p1, Math.round(baseDmg * 0.7), 20);
            } else if (rand < tCfg.aggro) {
              this.p2.state = 'kicking';
              this.p2.stateTimer = Math.max(14, Math.floor(22 / tCfg.speedMul));
              this.checkMeleeHit(this.p2, this.p1, baseDmg, 30);
            } else if (rand < tCfg.aggro + tCfg.block) {
              this.p2.state = 'blocking';
              this.p2.stateTimer = 22;
            } else if (Math.random() < 0.15 && this.p2.isGrounded) {
              this.p2.vy = -10;
              this.p2.isGrounded = false;
            }
          }
        }
      }
    }

    // Update Projectiles
    this.projectiles.forEach((proj, idx) => {
      proj.x += proj.vx;
      proj.lifetime--;

      // Hit check
      const target = proj.owner === 1 ? this.p2 : this.p1;
      if (Math.abs(proj.x - target.x) < 20 && Math.abs(proj.y - target.y) < 40) {
        target.hp = Math.max(0, target.hp - 20);
        target.state = 'hit';
        target.stateTimer = 20;
        this.spawnHitSparks(target.x, target.y - 20, proj.color);
        this.sound.playHit();
        this.projectiles.splice(idx, 1);
        if (target.hp <= 0) {
          target.state = 'knockdown';
          this.endMatch(proj.owner === 1 ? 'P1' : 'CPU');
        }
      } else if (proj.lifetime <= 0 || proj.x < 0 || proj.x > 350) {
        this.projectiles.splice(idx, 1);
      }
    });

    // Update Particles
    this.particles.forEach((pt, idx) => {
      pt.x += pt.vx;
      pt.y += pt.vy;
      pt.life--;
      if (pt.life <= 0) this.particles.splice(idx, 1);
    });

    // Combo timer
    if (this.comboTimer > 0) {
      this.comboTimer--;
      if (this.comboTimer <= 0) {
        this.comboCount = 0;
      }
    }

    // Update HUD DOM
    const p1Hp = document.getElementById('p1-hp');
    const p2Hp = document.getElementById('p2-hp');
    const p1Sp = document.getElementById('p1-sp');
    const p2Sp = document.getElementById('p2-sp');
    const comboHud = document.getElementById('combo-hud');

    if (p1Hp) p1Hp.style.width = `${Math.max(0, (this.p1.hp / this.p1.maxHp) * 100)}%`;
    if (p2Hp) p2Hp.style.width = `${Math.max(0, (this.p2.hp / this.p2.maxHp) * 100)}%`;
    if (p1Sp) p1Sp.style.width = `${Math.max(0, (this.p1.sp / this.p1.maxSp) * 100)}%`;
    if (p2Sp) p2Sp.style.width = `${Math.max(0, (this.p2.sp / this.p2.maxSp) * 100)}%`;
    if (comboHud) {
      comboHud.innerText = this.comboCount > 1 ? `${this.comboCount} HIT COMBO!` : '';
    }
  }

  renderCanvas() {
    if (!this.ctx) return;
    const ctx = this.ctx;

    // Stage Background Gradient
    const grad = ctx.createLinearGradient(0, 0, 0, 280);
    grad.addColorStop(0, this.stage.bg1);
    grad.addColorStop(1, this.stage.bg2);
    ctx.fillStyle = grad;
    ctx.fillRect(0, 0, 350, 280);

    // Draw Distinct Stage Landmark Art & Atmosphere
    this.drawStageLandmarks(ctx, this.stage);

    // Arena Floor
    ctx.fillStyle = this.stage.floor || '#334155';
    ctx.fillRect(0, 220, 350, 60);
    ctx.fillStyle = this.stage.accent;
    ctx.fillRect(0, 220, 350, 3);

    // Draw Shadows
    [this.p1, this.p2].forEach(p => {
      ctx.fillStyle = 'rgba(0,0,0,0.35)';
      ctx.beginPath();
      ctx.ellipse(p.x, 222, 18, 6, 0, 0, Math.PI * 2);
      ctx.fill();
    });

    // Draw Fighters
    this.drawFighter(ctx, this.p1, true);
    this.drawFighter(ctx, this.p2, false);

    // Draw Projectiles
    this.projectiles.forEach(pr => {
      ctx.fillStyle = pr.color;
      ctx.beginPath();
      ctx.arc(pr.x, pr.y, pr.radius, 0, Math.PI * 2);
      ctx.fill();
    });

    // Draw Particles
    this.particles.forEach(pt => {
      ctx.fillStyle = pt.color;
      ctx.fillRect(pt.x, pt.y, 3, 3);
    });
  }

  drawStageLandmarks(ctx, stage) {
    drawStageLandmarks(ctx, stage, this.lastTime);
  }

  drawFighter(ctx, p, isP1) {
    drawFighter(ctx, p, isP1, this.lastTime);
  }

  drawVictoryCelebrationEffect(ctx, p, isP1) {
    drawVictoryCelebrationEffect(ctx, p, isP1, this.lastTime);
  }
}

// Instantiate and attach when DOM is ready
window.addEventListener('DOMContentLoaded', () => {
  window.gameApp = new GameApp();

  // Register PWA Service Worker
  if ('serviceWorker' in navigator) {
    navigator.serviceWorker.register('./sw.js').then((reg) => {
      console.log('PWA Service Worker registered:', reg.scope);
    }).catch((err) => {
      console.warn('Service Worker registration skipped:', err);
    });
  }
});
