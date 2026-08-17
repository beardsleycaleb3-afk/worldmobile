package com.example.game

import androidx.compose.ui.graphics.Color
import kotlin.random.Random

data class Particle(
    var x: Float,
    var y: Float,
    var vx: Float,
    var vy: Float,
    var color: Color,
    var size: Float,
    var alpha: Float = 1.0f,
    var life: Float = 1.0f,
    val maxLife: Float = 1.0f
)

class ParticleManager {
    val particles = mutableListOf<Particle>()

    fun emitHitSparks(x: Float, y: Float, color: Color, count: Int = 12, isSuper: Boolean = false) {
        val countToSpawn = if (isSuper) count * 2 else count
        for (i in 0 until countToSpawn) {
            val speed = Random.nextFloat() * 6f + 2f
            val angle = Random.nextFloat() * Math.PI.toFloat() * 2f
            val sparkColor = if (isSuper) {
                listOf(Color(0xFFFFD700), Color(0xFFFF5722), Color.White).random()
            } else {
                listOf(color, Color(0xFFFFC107), Color.White).random()
            }
            particles.add(
                Particle(
                    x = x,
                    y = y,
                    vx = kotlin.math.cos(angle) * speed,
                    vy = kotlin.math.sin(angle) * speed - 1.5f,
                    color = sparkColor,
                    size = if (isSuper) Random.nextFloat() * 8f + 4f else Random.nextFloat() * 5f + 2f,
                    life = 1.0f,
                    maxLife = Random.nextFloat() * 0.4f + 0.3f
                )
            )
        }
    }

    fun emitBlockShield(x: Float, y: Float) {
        for (i in 0 until 8) {
            val angle = Random.nextFloat() * Math.PI.toFloat() * 2f
            val speed = Random.nextFloat() * 3f + 1f
            particles.add(
                Particle(
                    x = x,
                    y = y,
                    vx = kotlin.math.cos(angle) * speed,
                    vy = kotlin.math.sin(angle) * speed,
                    color = Color(0xFF60A5FA),
                    size = Random.nextFloat() * 6f + 2f,
                    life = 1.0f,
                    maxLife = 0.25f
                )
            )
        }
    }

    fun update(deltaSec: Float) {
        val iterator = particles.iterator()
        while (iterator.hasNext()) {
            val p = iterator.next()
            p.x += p.vx
            p.y += p.vy
            p.vy += 0.15f // gravity on sparks
            p.life -= deltaSec / p.maxLife
            p.alpha = (p.life).coerceIn(0f, 1f)
            if (p.life <= 0f) {
                iterator.remove()
            }
        }
    }
}
