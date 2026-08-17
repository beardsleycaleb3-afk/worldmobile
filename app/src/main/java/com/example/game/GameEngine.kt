package com.example.game

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import com.example.model.*
import kotlin.math.abs
import kotlin.random.Random

enum class MatchState {
    STARTING,
    FIGHTING,
    ROUND_OVER,
    MATCH_OVER,
    PAUSED
}

enum class GameMode(val label: String, val description: String) {
    ARCADE("Campaign", "10 Tournament Levels with progressive difficulty & boss challenges"),
    VERSUS("Quick Fight", "Custom single match vs selected CPU opponent"),
    DOJO("Dojo Practice", "Infinite health sparring ring to master combos & specials")
}

enum class CpuDifficulty(val label: String, val aggroRate: Float, val blockChance: Float, val speedMultiplier: Float = 1.0f) {
    EASY("Easy", 0.35f, 0.20f, 0.9f),
    MEDIUM("Medium", 0.55f, 0.45f, 1.0f),
    HARD("Hard", 0.75f, 0.70f, 1.15f),
    MASTER("Master", 0.92f, 0.88f, 1.3f)
}

class GameEngine(
    var p1Fighter: Fighter = RosterData.fighters[0],
    var cpuFighter: Fighter = RosterData.fighters[1],
    var stage: Stage = StageData.stages[0],
    var physics: PhysicsConfig = PhysicsConfig(),
    var combat: CombatConfig = CombatConfig(),
    var leaderboardService: LeaderboardService? = null
) {
    val sound = SoundEngine()
    val particles = ParticleManager()
    val gameState = GameState(p1Fighter)

    var matchState by mutableStateOf(MatchState.STARTING)
    var gameMode by mutableStateOf(GameMode.ARCADE)
    var difficulty by mutableStateOf(CpuDifficulty.MEDIUM)

    var round by mutableIntStateOf(1)
    var roundTimeRemaining by mutableFloatStateOf(99f)
    var bannerText by mutableStateOf("ROUND 1")
    var bannerSubtext by mutableStateOf("READY... FIGHT!")
    var bannerTimer by mutableFloatStateOf(2.0f)

    lateinit var player1: FighterEntity
    lateinit var cpu: FighterEntity

    val arenaWidth = 325f
    val floorY = 290f

    init {
        loadCurrentLevel()
    }

    /**
     * Load state for the current campaign level or versus matchup.
     */
    fun loadCurrentLevel() {
        if (gameMode == GameMode.ARCADE) {
            val level = gameState.currentLevel
            cpuFighter = level.opponent
            stage = level.stage
            difficulty = level.difficulty
        }
        resetMatch(p1Fighter, cpuFighter, stage)
    }

    fun resetMatch(newP1: Fighter, newCpu: Fighter, newStage: Stage) {
        p1Fighter = newP1
        cpuFighter = newCpu
        stage = newStage
        gameState.playerFighter = newP1

        player1 = FighterEntity(p1Fighter, x = 70f, y = floorY, facing = 1, isCpu = false)
        cpu = FighterEntity(cpuFighter, x = 255f, y = floorY, facing = -1, isCpu = true)

        // Apply campaign scaling if in arcade mode
        if (gameMode == GameMode.ARCADE) {
            val level = gameState.currentLevel
            cpu.maxHp = (cpuFighter.hp * level.hpScale).toInt()
            cpu.hp = cpu.maxHp
            cpu.lagHp = cpu.maxHp.toFloat()
        }

        round = 1
        roundTimeRemaining = combat.roundTime.toFloat()
        matchState = MatchState.STARTING

        if (gameMode == GameMode.ARCADE) {
            val level = gameState.currentLevel
            bannerText = "LEVEL ${level.levelNumber}"
            bannerSubtext = "${level.title.uppercase()} - FIGHT!"
        } else {
            bannerText = "ROUND 1"
            bannerSubtext = "READY... FIGHT!"
        }
        bannerTimer = 1.8f

        // Ensure BGM is running
        sound.startBgm()
    }

    fun startNextRound() {
        player1.resetForRound(70f, floorY, 1)
        cpu.resetForRound(255f, floorY, -1)
        roundTimeRemaining = combat.roundTime.toFloat()
        matchState = MatchState.STARTING
        bannerText = "ROUND $round"
        bannerSubtext = "FIGHT!"
        bannerTimer = 1.8f
    }

    // ─────────────────────────────────────────────────────────────
    // PLAYER CONTROLS WITH INTEGRATED SOUND TRIGGERS
    // ─────────────────────────────────────────────────────────────

    fun playerJump() {
        if (matchState != MatchState.FIGHTING && matchState != MatchState.STARTING) return
        if (player1.isGrounded) {
            player1.jump(physics)
            sound.playJump()
        }
    }

    fun playerMove(dir: Int, run: Boolean = false) {
        if (matchState != MatchState.FIGHTING) return
        player1.move(dir, physics, run)
    }

    fun playerStopMove() {
        player1.stopMove()
    }

    fun playerBlock() {
        if (matchState != MatchState.FIGHTING) return
        player1.block()
        sound.playBlock()
    }

    fun playerAttack(type: AttackType) {
        if (matchState != MatchState.FIGHTING) return
        if (type.isSuper && player1.superMeter < 100f) return

        player1.startAttack(type)
        if (type.isSuper) {
            sound.playSpecial()
        } else {
            sound.playAttackSwing(type)
        }
    }

    // ─────────────────────────────────────────────────────────────
    // UPDATE CYCLE
    // ─────────────────────────────────────────────────────────────

    fun update(deltaSec: Float) {
        particles.update(deltaSec)

        if (matchState == MatchState.PAUSED) return

        if (bannerTimer > 0f) {
            bannerTimer -= deltaSec
            if (bannerTimer <= 0f && matchState == MatchState.STARTING) {
                matchState = MatchState.FIGHTING
            }
        }

        // Always face each other
        if (matchState == MatchState.FIGHTING) {
            if (player1.x < cpu.x) {
                player1.facing = 1
                cpu.facing = -1
            } else {
                player1.facing = -1
                cpu.facing = 1
            }

            // Round timer
            if (gameMode != GameMode.DOJO) {
                roundTimeRemaining -= deltaSec
                if (roundTimeRemaining <= 0f) {
                    roundTimeRemaining = 0f
                    handleTimeOut()
                }
            }

            // AI Decision logic
            if (gameMode != GameMode.DOJO) {
                updateCpuAi(deltaSec)
            }

            // Check attack collisions
            checkCombatHits()
        }

        // Entity physics updates
        player1.update(deltaSec, physics, floorY, 20f, arenaWidth - 20f)
        cpu.update(deltaSec, physics, floorY, 20f, arenaWidth - 20f)

        // Check Round End conditions
        if (matchState == MatchState.FIGHTING) {
            if (player1.hp <= 0 || cpu.hp <= 0) {
                handleKnockout()
            }
        } else if (matchState == MatchState.ROUND_OVER) {
            if (bannerTimer <= 0f) {
                if (player1.roundsWon >= combat.roundsToWin || cpu.roundsWon >= combat.roundsToWin) {
                    matchState = MatchState.MATCH_OVER
                    val playerWon = player1.roundsWon >= combat.roundsToWin
                    gameState.recordFightOutcome(playerWon)
                    leaderboardService?.recordFightResult(
                        isVictory = playerWon,
                        scoreDelta = gameState.totalScore,
                        matchScore = gameState.totalScore,
                        fighterName = player1.fighter.name,
                        campaignTier = gameState.currentLevel.levelNumber
                    )
                    if (playerWon) {
                        sound.playVictory()
                        if (gameMode == GameMode.ARCADE) {
                            val hasMoreLevels = gameState.recordMatchVictory()
                            bannerText = if (hasMoreLevels) "LEVEL COMPLETE!" else "CHAMPION OF THE REALMS!"
                            bannerSubtext = if (hasMoreLevels) "Advancing to Level ${gameState.currentLevelIndex + 1}" else "ALL 10 TOURNAMENT TIERS CONQUERED"
                        } else {
                            bannerText = "VICTORY!"
                            bannerSubtext = "${player1.fighter.name} WINS THE MATCH"
                        }
                    } else {
                        bannerText = "DEFEAT"
                        bannerSubtext = "TRY AGAIN"
                    }
                    bannerTimer = 4.0f
                } else {
                    round++
                    startNextRound()
                }
            }
        }
    }

    private fun checkCombatHits() {
        val dist = abs(player1.x - cpu.x)

        // 1. Player attacking CPU
        if (player1.state == AnimState.ATTACK || player1.state == AnimState.SPECIAL) {
            if (!player1.hasDealtDamage && player1.attackTimer > 0.08f) {
                val reach = if (player1.state == AnimState.SPECIAL) combat.playerReach * 1.3f else combat.playerReach
                if (dist <= reach) {
                    val atk = player1.currentAttack ?: AttackType.PUNCH
                    val dmg = if (atk.isSuper) combat.specialDmg else atk.damage
                    val isClean = cpu.takeDamage(dmg, pushback = 3.5f, isSuper = atk.isSuper)
                    player1.hasDealtDamage = true

                    if (isClean) {
                        sound.playHit(heavy = atk.isSuper || atk == AttackType.UPPERCUT || atk == AttackType.HEADBUTT)
                        particles.emitHitSparks(cpu.x, cpu.y - 45f, p1Fighter.color, isSuper = atk.isSuper)
                        player1.comboCount++
                        player1.lastHitTime = System.currentTimeMillis()
                        gameState.recordHit(dmg, player1.comboCount, atk.isSuper)
                    } else {
                        sound.playBlock()
                        particles.emitBlockShield(cpu.x, cpu.y - 45f)
                    }
                }
            }
        }

        // 2. CPU attacking Player
        if (cpu.state == AnimState.ATTACK || cpu.state == AnimState.SPECIAL) {
            if (!cpu.hasDealtDamage && cpu.attackTimer > 0.08f) {
                val reach = if (cpu.state == AnimState.SPECIAL) combat.enemyReach * 1.3f else combat.enemyReach
                if (dist <= reach) {
                    val atk = cpu.currentAttack ?: AttackType.PUNCH
                    val atkScale = if (gameMode == GameMode.ARCADE) gameState.currentLevel.atkScale else 1.0f
                    val rawDmg = if (atk.isSuper) combat.specialDmg else atk.damage
                    val dmg = (rawDmg * atkScale).toInt()
                    val isClean = player1.takeDamage(dmg, pushback = 3.5f, isSuper = atk.isSuper)
                    cpu.hasDealtDamage = true

                    if (isClean) {
                        sound.playHit(heavy = atk.isSuper || atk == AttackType.UPPERCUT)
                        particles.emitHitSparks(player1.x, player1.y - 45f, cpuFighter.color, isSuper = atk.isSuper)
                        cpu.comboCount++
                    } else {
                        sound.playBlock()
                        particles.emitBlockShield(player1.x, player1.y - 45f)
                    }
                }
            }
        }
    }

    private var aiActionTimer = 0f
    private var aiDecisionInterval = 0.25f

    private fun updateCpuAi(deltaSec: Float) {
        aiActionTimer += deltaSec
        if (aiActionTimer < aiDecisionInterval) return
        aiActionTimer = 0f
        aiDecisionInterval = (Random.nextFloat() * 0.25f + 0.12f) / difficulty.speedMultiplier

        val dist = abs(cpu.x - player1.x)
        val p1IsAttacking = player1.state == AnimState.ATTACK || player1.state == AnimState.SPECIAL

        // 1. Reactive Block
        if (p1IsAttacking && dist < combat.playerReach && Random.nextFloat() < difficulty.blockChance) {
            cpu.block()
            sound.playBlock()
            return
        }

        // 2. Super attack if ready and in range
        if (cpu.superMeter >= 100f && dist < combat.enemyReach * 1.3f && Random.nextFloat() < 0.85f) {
            cpu.startAttack(AttackType.SPECIAL)
            sound.playSpecial()
            return
        }

        // 3. Close range combat
        if (dist <= combat.enemyReach) {
            if (Random.nextFloat() < difficulty.aggroRate) {
                val chosenAttack = listOf(
                    AttackType.JAB,
                    AttackType.PUNCH,
                    AttackType.KICK,
                    AttackType.CROSS,
                    AttackType.UPPERCUT,
                    AttackType.ROUNDHOUSE,
                    AttackType.HEADBUTT
                ).random()
                cpu.startAttack(chosenAttack)
                sound.playAttackSwing(chosenAttack)
            } else {
                // Step back / block
                if (Random.nextFloat() < 0.5f) {
                    cpu.block()
                } else {
                    cpu.move(if (cpu.x < player1.x) -1 else 1, physics)
                }
            }
        } else {
            // Approach or Jump
            if (Random.nextFloat() < 0.25f && cpu.isGrounded) {
                cpu.jump(physics)
                sound.playJump()
            }
            val approachDir = if (cpu.x > player1.x) -1 else 1
            cpu.move(approachDir, physics, run = dist > 130f)
        }
    }

    private fun handleKnockout() {
        matchState = MatchState.ROUND_OVER
        bannerTimer = 2.4f
        sound.playKo()

        if (player1.hp <= 0 && cpu.hp <= 0) {
            bannerText = "DOUBLE K.O.!"
            bannerSubtext = "DRAW"
        } else if (player1.hp <= 0) {
            cpu.roundsWon++
            cpu.state = AnimState.VICTORY
            bannerText = "K.O.!"
            bannerSubtext = "${cpu.fighter.name} WINS ROUND $round"
        } else {
            player1.roundsWon++
            player1.state = AnimState.VICTORY
            // Record round scoring
            gameState.recordRoundVictory(player1.hp, player1.maxHp, roundTimeRemaining)
            // Heal bonus on round win
            player1.hp = (player1.hp + combat.healOnWin).coerceAtMost(player1.maxHp)
            bannerText = "K.O.!"
            bannerSubtext = "${player1.fighter.name} WINS ROUND $round"
        }
    }

    private fun handleTimeOut() {
        matchState = MatchState.ROUND_OVER
        bannerTimer = 2.4f
        sound.playKo()

        if (player1.hp > cpu.hp) {
            player1.roundsWon++
            gameState.recordRoundVictory(player1.hp, player1.maxHp, 0f)
            bannerText = "TIME UP!"
            bannerSubtext = "${player1.fighter.name} WINS ON HEALTH"
        } else if (cpu.hp > player1.hp) {
            cpu.roundsWon++
            bannerText = "TIME UP!"
            bannerSubtext = "${cpu.fighter.name} WINS ON HEALTH"
        } else {
            bannerText = "TIME UP!"
            bannerSubtext = "DRAW"
        }
    }

    /**
     * Advance to the next level in Arcade Campaign mode.
     */
    fun advanceToNextLevel() {
        loadCurrentLevel()
    }

    fun restartLevel() {
        loadCurrentLevel()
    }
}
