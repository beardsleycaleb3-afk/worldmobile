/**
 * enemy.js - CPU Enemy Controller & State Engine
 * Manages CPU combat decision making, difficulty scaling, and match outcome states (Knockdown & Victory).
 */

export class EnemyController {
  constructor(fighterData, tierConfig = { aggro: 0.6, block: 0.25, speedMul: 1.0, hpMul: 1.0, atkMul: 1.0 }) {
    this.fighter = fighterData;
    this.tierConfig = tierConfig;
    this.x = 240;
    this.y = 200;
    this.vx = 0;
    this.vy = 0;
    this.isGrounded = true;
    this.maxHp = Math.round(100 * (tierConfig.hpMul || 1.0));
    this.hp = this.maxHp;
    this.sp = 10;
    this.maxSp = 100;
    this.state = 'idle'; // 'idle', 'moving', 'punching', 'kicking', 'special', 'blocking', 'hit', 'knockdown', 'victory'
    this.stateTimer = 0;
    this.facing = -1;
    this.aiTimer = 0;
  }

  /**
   * Triggers the celebratory victory state for the enemy,
   * activating the triumphant frame sequence and triggering the victory sound effect.
   *
   * @param {Object} soundEngine Optional sound engine instance to trigger victory SFX
   */
  setVictoryState(soundEngine = null) {
    this.state = 'victory';
    this.stateTimer = 9999;
    this.vx = 0;
    this.vy = 0;
    if (soundEngine && typeof soundEngine.playVictory === 'function') {
      soundEngine.playVictory();
    }
  }

  /**
   * Sets the fallen knockdown state upon match loss.
   */
  setKnockdownState() {
    this.state = 'knockdown';
    this.stateTimer = 9999;
    this.vx = 0;
  }

  /**
   * Updates CPU decision making and combat actions.
   *
   * @param {number} dt Delta time
   * @param {Object} player Player 1 instance
   * @param {Object} combatCallbacks Melee hit and projectile spawn handlers
   */
  update(dt, player, combatCallbacks = {}) {
    if (!player || this.state === 'knockdown' || this.state === 'victory') {
      return;
    }

    const tCfg = this.tierConfig || { aggro: 0.6, block: 0.25, speedMul: 1.0, atkMul: 1.0 };
    const aiInterval = Math.max(18, Math.floor(42 / (tCfg.speedMul || 1.0)));
    this.aiTimer++;

    if (this.aiTimer > aiInterval && this.state === 'idle') {
      this.aiTimer = 0;
      const dist = Math.abs(player.x - this.x);

      if (dist > 65) {
        this.vx = this.facing * (2.8 * (tCfg.speedMul || 1.0));
        this.state = 'moving';
      } else {
        const rand = Math.random();
        const baseDmg = Math.round((this.fighter.attackPower || 14) * (tCfg.atkMul || 1.0));

        if (rand < (tCfg.aggro || 0.6) * 0.5) {
          this.state = 'punching';
          this.stateTimer = Math.max(10, Math.floor(16 / (tCfg.speedMul || 1.0)));
          if (combatCallbacks.onMeleeHit) {
            combatCallbacks.onMeleeHit(this, player, Math.round(baseDmg * 0.7), 20);
          }
        } else if (rand < (tCfg.aggro || 0.6)) {
          this.state = 'kicking';
          this.stateTimer = Math.max(14, Math.floor(22 / (tCfg.speedMul || 1.0)));
          if (combatCallbacks.onMeleeHit) {
            combatCallbacks.onMeleeHit(this, player, baseDmg, 30);
          }
        } else if (rand < (tCfg.aggro || 0.6) + (tCfg.block || 0.25)) {
          this.state = 'blocking';
          this.stateTimer = 22;
        } else if (Math.random() < 0.15 && this.isGrounded) {
          this.vy = -10;
          this.isGrounded = false;
        }
      }
    }
  }
}
