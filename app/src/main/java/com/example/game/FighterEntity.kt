package com.example.game

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import com.example.model.AttackType
import com.example.model.Fighter
import com.example.model.PhysicsConfig
import com.example.ui.theme.*
import kotlin.math.cos
import kotlin.math.sin

enum class AnimState {
    IDLE,
    WALK,
    RUN,
    JUMP,
    CROUCH,
    ATTACK,
    HURT,
    BLOCK,
    SPECIAL,
    VICTORY,
    KO
}

class FighterEntity(
    val fighter: Fighter,
    var x: Float,
    var y: Float,
    var facing: Int = 1, // 1 = East (right), -1 = West (left)
    val isCpu: Boolean = false
) {
    var vx: Float = 0f
    var vy: Float = 0f
    var isGrounded: Boolean = true

    var maxHp: Int = fighter.hp
    var hp: Int = fighter.hp
    var lagHp: Float = fighter.hp.toFloat()
    var superMeter: Float = 30f // 0..100

    var state: AnimState = AnimState.IDLE
    var currentAttack: AttackType? = null
    var attackTimer: Float = 0f
    var attackDuration: Float = 0f
    var hasDealtDamage: Boolean = false

    var hurtTimer: Float = 0f
    var blockTimer: Float = 0f
    var animTime: Float = 0f
    var roundsWon: Int = 0

    var comboCount: Int = 0
    var lastHitTime: Long = 0L

    fun update(
        deltaSec: Float,
        physics: PhysicsConfig,
        floorY: Float,
        boundaryMinX: Float,
        boundaryMaxX: Float
    ) {
        animTime += deltaSec

        // Lag HP smooth decay
        if (lagHp > hp) {
            lagHp = (lagHp - deltaSec * 35f).coerceAtLeast(hp.toFloat())
        }

        // Apply physics
        if (!isGrounded) {
            vy += physics.gravity * (deltaSec * 60f)
            y += vy * (deltaSec * 60f)
            if (y >= floorY) {
                y = floorY
                vy = 0f
                isGrounded = true
                if (state == AnimState.JUMP) {
                    state = AnimState.IDLE
                }
            }
        }

        // Horizontal velocity and friction
        x += vx * (deltaSec * 60f)
        if (isGrounded && state != AnimState.WALK && state != AnimState.RUN) {
            vx *= physics.friction
            if (kotlin.math.abs(vx) < 0.1f) vx = 0f
        }

        // Boundaries
        x = x.coerceIn(boundaryMinX, boundaryMaxX)

        // Super meter slow passive charge
        if (state != AnimState.KO) {
            superMeter = (superMeter + deltaSec * 3.5f).coerceIn(0f, 100f)
        }

        // Handle states
        when (state) {
            AnimState.ATTACK, AnimState.SPECIAL -> {
                attackTimer += deltaSec
                if (attackTimer >= attackDuration) {
                    state = AnimState.IDLE
                    currentAttack = null
                    hasDealtDamage = false
                }
            }
            AnimState.HURT -> {
                hurtTimer -= deltaSec
                if (hurtTimer <= 0f) {
                    state = AnimState.IDLE
                }
            }
            AnimState.BLOCK -> {
                blockTimer -= deltaSec
                if (blockTimer <= 0f) {
                    state = AnimState.IDLE
                }
            }
            else -> {}
        }
    }

    fun startAttack(attack: AttackType) {
        if (state == AnimState.HURT || state == AnimState.KO || state == AnimState.VICTORY) return
        if (state == AnimState.ATTACK || state == AnimState.SPECIAL) return

        currentAttack = attack
        attackTimer = 0f
        hasDealtDamage = false

        if (attack.isSuper) {
            if (superMeter >= 100f) {
                superMeter = 0f
                state = AnimState.SPECIAL
                attackDuration = 0.65f
            }
        } else {
            state = AnimState.ATTACK
            attackDuration = (attack.startupFrames * 0.045f + 0.18f)
        }
    }

    fun jump(physics: PhysicsConfig) {
        if (isGrounded && state != AnimState.HURT && state != AnimState.KO) {
            vy = physics.jumpVel
            isGrounded = false
            state = AnimState.JUMP
        }
    }

    fun move(dir: Int, physics: PhysicsConfig, run: Boolean = false) {
        if (state == AnimState.ATTACK || state == AnimState.SPECIAL || state == AnimState.HURT || state == AnimState.KO) return
        val speed = if (run) physics.runSpd else physics.walkSpd
        vx = dir * speed * (fighter.spd / 80f)
        if (isGrounded) {
            state = if (run) AnimState.RUN else AnimState.WALK
        }
    }

    fun stopMove() {
        if (state == AnimState.WALK || state == AnimState.RUN) {
            vx = 0f
            if (isGrounded) {
                state = AnimState.IDLE
            }
        }
    }

    fun block() {
        if (state != AnimState.HURT && state != AnimState.KO && state != AnimState.ATTACK && state != AnimState.SPECIAL) {
            state = AnimState.BLOCK
            blockTimer = 0.35f
            vx = 0f
        }
    }

    fun takeDamage(amount: Int, pushback: Float, isSuper: Boolean = false): Boolean {
        if (state == AnimState.KO) return false

        val isBlocking = state == AnimState.BLOCK
        val actualDmg = if (isBlocking) {
            (amount * 0.12f).toInt().coerceAtLeast(1)
        } else {
            // Defense stat scaling
            (amount * (100f / fighter.def.coerceAtLeast(50))).toInt().coerceAtLeast(2)
        }

        hp = (hp - actualDmg).coerceAtLeast(0)
        superMeter = (superMeter + actualDmg * 0.5f).coerceIn(0f, 100f)

        if (isBlocking) {
            vx = -facing * pushback * 0.4f
            return false // Was blocked
        }

        vx = -facing * pushback
        if (hp <= 0) {
            state = AnimState.KO
        } else {
            state = AnimState.HURT
            hurtTimer = if (isSuper) 0.45f else 0.22f
        }
        return true // Clean hit
    }

    fun resetForRound(startX: Float, startFloorY: Float, startFacing: Int) {
        x = startX
        y = startFloorY
        vx = 0f
        vy = 0f
        isGrounded = true
        hp = maxHp
        lagHp = maxHp.toFloat()
        facing = startFacing
        state = AnimState.IDLE
        currentAttack = null
        attackTimer = 0f
        hurtTimer = 0f
        blockTimer = 0f
        comboCount = 0
    }

    fun draw(drawScope: DrawScope, scale: Float) {
        drawScope.apply {
            val cx = x * scale
            val cy = y * scale
            val f = facing.toFloat()
            val charColor = fighter.color

            // Draw shadow under fighter
            drawOval(
                color = Color.Black.copy(alpha = 0.35f),
                topLeft = Offset(cx - 24f * scale, cy - 6f * scale),
                size = androidx.compose.ui.geometry.Size(48f * scale, 12f * scale)
            )

            // Calculate animation offsets
            val idleSway = sin(animTime * 6f) * 3f * scale
            val walkCycle = sin(animTime * 12f) * 12f * scale
            val isAttacking = state == AnimState.ATTACK || state == AnimState.SPECIAL
            val attackProgress = if (isAttacking) (attackTimer / attackDuration).coerceIn(0f, 1f) else 0f

            // Flash white when hurt
            val bodyColor = if (state == AnimState.HURT && (animTime * 30).toInt() % 2 == 0) {
                Color.White
            } else {
                charColor
            }

            // Head position
            val headY = cy - (65f * scale) + if (state == AnimState.IDLE) idleSway else 0f
            val headX = cx + (if (state == AnimState.CROUCH) f * 8f * scale else 0f)

            // Super aura glow if special is active or ready, or Victory champion glow
            if (state == AnimState.VICTORY) {
                drawVictoryCelebrationEffect(
                    drawScope = this,
                    scale = scale,
                    cx = cx,
                    cy = cy,
                    headX = headX,
                    headY = headY,
                    charColor = charColor,
                    facing = f
                )
            } else if (state == AnimState.SPECIAL) {
                drawCircle(
                    color = charColor.copy(alpha = 0.35f + sin(animTime * 20f) * 0.2f),
                    radius = 45f * scale,
                    center = Offset(cx, cy - 35f * scale)
                )
            } else if (superMeter >= 100f) {
                drawCircle(
                    color = Color(0xFFFFD700).copy(alpha = 0.25f + sin(animTime * 10f) * 0.15f),
                    radius = 36f * scale,
                    center = Offset(cx, cy - 35f * scale)
                )
            }

            // 1. Draw Legs
            val legOffsetY = if (state == AnimState.CROUCH) -15f * scale else 0f
            val leftLegX = cx - (8f * scale * f) + if (state == AnimState.WALK) walkCycle else 0f
            val rightLegX = cx + (8f * scale * f) - if (state == AnimState.WALK) walkCycle else 0f

            // Left leg
            drawLine(
                color = Color(0xFF1E293B),
                start = Offset(cx, cy - 30f * scale + legOffsetY),
                end = Offset(leftLegX, cy),
                strokeWidth = 7f * scale,
                cap = androidx.compose.ui.graphics.StrokeCap.Round
            )
            // Right leg (front)
            val kickOffset = if (isAttacking && (currentAttack == AttackType.KICK || currentAttack == AttackType.ROUNDHOUSE)) {
                sin(attackProgress * Math.PI.toFloat()) * 40f * scale * f
            } else 0f

            drawLine(
                color = Color(0xFF334155),
                start = Offset(cx, cy - 30f * scale + legOffsetY),
                end = Offset(rightLegX + kickOffset, cy - (if (kickOffset != 0f) 25f * scale else 0f)),
                strokeWidth = 7f * scale,
                cap = androidx.compose.ui.graphics.StrokeCap.Round
            )

            // 2. Draw Torso
            val torsoTopY = headY + 12f * scale
            val torsoBottomY = cy - 30f * scale + legOffsetY
            drawLine(
                color = bodyColor,
                start = Offset(headX, torsoTopY),
                end = Offset(cx, torsoBottomY),
                strokeWidth = 14f * scale,
                cap = androidx.compose.ui.graphics.StrokeCap.Round
            )

            // Belt / sash
            drawLine(
                color = Color(0xFF0F172A),
                start = Offset(cx - 8f * scale, torsoBottomY - 2f * scale),
                end = Offset(cx + 8f * scale, torsoBottomY - 2f * scale),
                strokeWidth = 4f * scale
            )

            // 3. Draw Head
            drawCircle(
                color = Color(0xFFFFD1A4), // Skin tone
                radius = 9f * scale,
                center = Offset(headX, headY)
            )

            // Fighter-specific Headdress / Helmet / Mask
            when (fighter.id) {
                "persian" -> { // Xerxes gold crown plume
                    drawCircle(color = XerxesGold, radius = 9.5f * scale, center = Offset(headX, headY), style = Stroke(3f * scale))
                    drawLine(color = Color(0xFFFF0055), start = Offset(headX, headY - 8f * scale), end = Offset(headX - f * 6f * scale, headY - 16f * scale), strokeWidth = 3f * scale)
                }
                "finnish" -> { // Crusader iron helm
                    drawCircle(color = Color(0xFF94A3B8), radius = 9.5f * scale, center = Offset(headX, headY))
                    drawLine(color = Color(0xFFE2E8F0), start = Offset(headX - 4f * scale, headY), end = Offset(headX + 4f * scale, headY), strokeWidth = 2f * scale)
                }
                "scottish" -> { // Highland warrior red beard/hair
                    drawCircle(color = Color(0xFFD97706), radius = 9f * scale, center = Offset(headX - f * 2f * scale, headY - 4f * scale))
                }
                "korean" -> { // Joseon headband
                    drawLine(color = Color(0xFF1E293B), start = Offset(headX - 9f * scale, headY - 3f * scale), end = Offset(headX + 9f * scale, headY - 3f * scale), strokeWidth = 3f * scale)
                }
                "kenyan" -> { // Maasai red crown
                    drawLine(color = OtienoCrimson, start = Offset(headX - 6f * scale, headY - 10f * scale), end = Offset(headX + 6f * scale, headY - 10f * scale), strokeWidth = 4f * scale)
                }
                "wizard" -> { // Arcane hood
                    drawCircle(color = AldricPurple, radius = 10f * scale, center = Offset(headX, headY - 2f * scale))
                }
                "egyptian" -> { // Nemes headdress
                    drawLine(color = SenebSand, start = Offset(headX - 7f * scale, headY - 7f * scale), end = Offset(headX + 7f * scale, headY - 7f * scale), strokeWidth = 4f * scale)
                }
                "rogue" -> { // 1942 fedora
                    drawLine(color = Color(0xFF1E293B), start = Offset(headX - 12f * scale, headY - 7f * scale), end = Offset(headX + 12f * scale, headY - 7f * scale), strokeWidth = 4f * scale)
                }
                "ogre" -> { // Orc berserker green skin & tusks
                    drawCircle(color = GormMoss, radius = 11f * scale, center = Offset(headX, headY))
                }
                "brazilian" -> { // MMA hair
                    drawCircle(color = Color(0xFF1C1917), radius = 8.5f * scale, center = Offset(headX, headY - 3f * scale))
                }
            }

            // Eyes (facing direction)
            drawCircle(
                color = Color.Black,
                radius = 1.5f * scale,
                center = Offset(headX + (4f * scale * f), headY - 1f * scale)
            )

            // 4. Draw Arms & Attacks
            val shoulderX = headX
            val shoulderY = torsoTopY + 4f * scale

            if (state == AnimState.BLOCK) {
                // Defensive guard pose
                drawLine(
                    color = bodyColor,
                    start = Offset(shoulderX, shoulderY),
                    end = Offset(headX + 12f * scale * f, headY),
                    strokeWidth = 6f * scale,
                    cap = androidx.compose.ui.graphics.StrokeCap.Round
                )
                // Shield / Guard Energy
                drawCircle(
                    color = Color(0xFF38BDF8).copy(alpha = 0.6f),
                    radius = 20f * scale,
                    center = Offset(headX + 16f * scale * f, cy - 40f * scale),
                    style = Stroke(3f * scale)
                )
            } else if (isAttacking) {
                // Attack animation extension
                val extension = sin(attackProgress * Math.PI.toFloat())
                val attackReach = when (currentAttack) {
                    AttackType.JAB -> 30f * scale
                    AttackType.PUNCH -> 42f * scale
                    AttackType.CROSS -> 45f * scale
                    AttackType.UPPERCUT -> 35f * scale
                    AttackType.HEADBUTT -> 26f * scale
                    AttackType.SPECIAL -> 55f * scale
                    else -> 20f * scale
                }
                val armEndY = when (currentAttack) {
                    AttackType.UPPERCUT -> shoulderY - (30f * scale * extension)
                    AttackType.HEADBUTT -> shoulderY + (10f * scale)
                    else -> shoulderY
                }
                val armEndX = shoulderX + (attackReach * extension * f)

                // Arm thrust
                drawLine(
                    color = bodyColor,
                    start = Offset(shoulderX, shoulderY),
                    end = Offset(armEndX, armEndY),
                    strokeWidth = 7f * scale,
                    cap = androidx.compose.ui.graphics.StrokeCap.Round
                )

                // Fist / Weapon Flare
                drawCircle(
                    color = if (currentAttack?.isSuper == true) Color(0xFFFFD700) else Color(0xFFFFD1A4),
                    radius = 6f * scale,
                    center = Offset(armEndX, armEndY)
                )

                // Special energy trail
                if (currentAttack?.isSuper == true) {
                    drawCircle(
                        color = charColor.copy(alpha = 0.8f),
                        radius = (14f + sin(animTime * 30f) * 6f) * scale,
                        center = Offset(armEndX, armEndY)
                    )
                }
            } else if (state == AnimState.VICTORY) {
                // Victory Frame Sequence: Triumphant dual-raised arms with animated celebration fist pumps
                val pump1 = sin(animTime * 8f) * 6f * scale
                val pump2 = cos(animTime * 8f) * 6f * scale

                // Left Arm raised high
                val leftHandX = shoulderX - (10f * scale * f)
                val leftHandY = headY - (18f * scale) + pump1
                drawLine(
                    color = bodyColor,
                    start = Offset(shoulderX, shoulderY),
                    end = Offset(leftHandX, leftHandY),
                    strokeWidth = 6f * scale,
                    cap = androidx.compose.ui.graphics.StrokeCap.Round
                )
                drawCircle(
                    color = Color(0xFFFFD700),
                    radius = 5.5f * scale,
                    center = Offset(leftHandX, leftHandY)
                )

                // Right Arm raised high with triumphant clenched fist
                val rightHandX = shoulderX + (12f * scale * f)
                val rightHandY = headY - (22f * scale) + pump2
                drawLine(
                    color = bodyColor,
                    start = Offset(shoulderX, shoulderY),
                    end = Offset(rightHandX, rightHandY),
                    strokeWidth = 6f * scale,
                    cap = androidx.compose.ui.graphics.StrokeCap.Round
                )
                drawCircle(
                    color = Color(0xFFFFD700),
                    radius = 6.5f * scale,
                    center = Offset(rightHandX, rightHandY)
                )
            } else {
                // Normal resting / walking arms
                val armSwing = if (state == AnimState.WALK) -walkCycle * 0.8f else sin(animTime * 4f) * 4f * scale
                drawLine(
                    color = bodyColor,
                    start = Offset(shoulderX, shoulderY),
                    end = Offset(shoulderX + (12f * scale * f) + armSwing, cy - 35f * scale),
                    strokeWidth = 6f * scale,
                    cap = androidx.compose.ui.graphics.StrokeCap.Round
                )
            }
        }
    }

    /**
     * Renders triumphant victory visual effects including a pulsating golden champion aura,
     * radiant rotating light beams, and floating victory sparkles.
     */
    private fun drawVictoryCelebrationEffect(
        drawScope: DrawScope,
        scale: Float,
        cx: Float,
        cy: Float,
        headX: Float,
        headY: Float,
        charColor: Color,
        facing: Float
    ) {
        drawScope.apply {
            val centerOffset = Offset(cx, cy - 40f * scale)
            val auraPulse = sin(animTime * 6f) * 8f * scale

            // 1. Golden Champion Radiant Halo
            drawCircle(
                color = Color(0xFFFFD700).copy(alpha = 0.25f + sin(animTime * 8f) * 0.15f),
                radius = 52f * scale + auraPulse,
                center = centerOffset
            )

            // Inner character color bloom
            drawCircle(
                color = charColor.copy(alpha = 0.3f),
                radius = 38f * scale + auraPulse * 0.5f,
                center = centerOffset
            )

            // 2. Rotating radiant victory rays (6 rays)
            val rayCount = 6
            val rayLength = 58f * scale + auraPulse
            for (i in 0 until rayCount) {
                val angle = (animTime * 1.8f) + (i * (Math.PI * 2 / rayCount)).toFloat()
                val rayEndX = cx + cos(angle) * rayLength
                val rayEndY = (cy - 40f * scale) + sin(angle) * rayLength
                drawLine(
                    color = Color(0xFFFFE082).copy(alpha = 0.45f + sin(animTime * 12f + i) * 0.2f),
                    start = centerOffset,
                    end = Offset(rayEndX, rayEndY),
                    strokeWidth = 3f * scale,
                    cap = androidx.compose.ui.graphics.StrokeCap.Round
                )
            }

            // 3. Floating Celebration Sparkles around winner
            val sparkleCount = 5
            for (i in 0 until sparkleCount) {
                val sparkTime = (animTime * 1.5f + i * 1.25f) % 2.5f
                val sparkProgress = sparkTime / 2.5f
                val sparkY = cy - (sparkProgress * 95f * scale)
                val sparkX = cx + sin((animTime * 3f) + i * 1.5f) * (26f * scale)
                val sparkAlpha = (1f - sparkProgress).coerceIn(0f, 1f)

                drawCircle(
                    color = if (i % 2 == 0) Color(0xFFFFD700).copy(alpha = sparkAlpha) else Color.White.copy(alpha = sparkAlpha),
                    radius = (3.5f - sparkProgress * 2f).coerceAtLeast(1f) * scale,
                    center = Offset(sparkX, sparkY)
                )
            }

            // 4. Champion Trophy/Crown Flare above head
            val crownY = headY - 26f * scale
            drawCircle(
                color = Color(0xFFFFD700),
                radius = (5f + sin(animTime * 10f) * 2f) * scale,
                center = Offset(headX, crownY)
            )
            drawLine(
                color = Color.White,
                start = Offset(headX - 8f * scale, crownY),
                end = Offset(headX + 8f * scale, crownY),
                strokeWidth = 2f * scale
            )
            drawLine(
                color = Color.White,
                start = Offset(headX, crownY - 8f * scale),
                end = Offset(headX, crownY + 8f * scale),
                strokeWidth = 2f * scale
            )
        }
    }
}
