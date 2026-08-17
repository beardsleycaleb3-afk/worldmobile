package com.example.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.game.GameEngine
import com.example.game.GameMode
import com.example.game.MatchState
import com.example.model.AttackType
import com.example.model.StageData
import com.example.ui.theme.*
import kotlinx.coroutines.isActive

@Composable
fun ArenaScreen(
    engine: GameEngine,
    onBackToConsole: () -> Unit,
    onSelectRoster: () -> Unit,
    onNavigateToLeaderboard: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    var showPauseMenu by remember { mutableStateOf(false) }

    // Start BGM on arena enter, stop when leaving
    DisposableEffect(Unit) {
        engine.sound.startBgm()
        onDispose {
            engine.sound.stopBgm()
        }
    }

    // Game loop tick at 60 FPS
    LaunchedEffect(Unit) {
        var lastTime = System.nanoTime()
        while (isActive) {
            withFrameNanos { now ->
                val deltaSec = ((now - lastTime) / 1_000_000_000f).coerceIn(0.001f, 0.05f)
                lastTime = now
                engine.update(deltaSec)
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF0A0E17))
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // 1. Top HUD Header (Scores, Level, Health, Audio controls)
            ArenaTopHud(
                engine = engine,
                onPauseClick = { showPauseMenu = true },
                onToggleBgm = { engine.sound.toggleBgm() },
                onToggleSfx = { engine.sound.toggleSfx() },
                modifier = Modifier.fillMaxWidth()
            )

            // 2. Main Fight Canvas Arena
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .clip(RoundedCornerShape(bottomStart = 16.dp, bottomEnd = 16.dp))
                    .testTag("fight_canvas_container"),
                contentAlignment = Alignment.Center
            ) {
                FightCanvas(
                    engine = engine,
                    modifier = Modifier.fillMaxSize()
                )

                // Announcer Banner Overlay
                if (engine.bannerTimer > 0f) {
                    AnnouncerBanner(
                        title = engine.bannerText,
                        subtitle = engine.bannerSubtext,
                        modifier = Modifier.align(Alignment.Center)
                    )
                }

                // Combo Hit popup
                if (engine.player1.comboCount >= 2 && (System.currentTimeMillis() - engine.player1.lastHitTime < 1200)) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(start = 16.dp, top = 16.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color.Black.copy(alpha = 0.8f))
                            .border(1.dp, SuperMeterYellow, RoundedCornerShape(8.dp))
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        Column {
                            Text(
                                text = "${engine.player1.comboCount} HITS! COMBO",
                                color = SuperMeterYellow,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace
                            )
                            Text(
                                text = "+${engine.player1.comboCount * 50} PTS",
                                color = Color.White,
                                fontSize = 9.sp,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                    }
                }
            }

            // 3. Touch Arcade Controls (Optimized for Mobile Handheld Viewport 350x550 / 720x1440)
            TouchArcadeControls(
                engine = engine,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp)
            )
        }

        // Pause / Level Progression / Match Over Dialog
        if (showPauseMenu || engine.matchState == MatchState.MATCH_OVER) {
            MatchDialog(
                engine = engine,
                isMatchOver = engine.matchState == MatchState.MATCH_OVER,
                onResume = { showPauseMenu = false },
                onRestart = {
                    showPauseMenu = false
                    engine.loadCurrentLevel()
                },
                onNextLevel = {
                    showPauseMenu = false
                    engine.advanceToNextLevel()
                },
                onChangeStage = {
                    val currentIndex = StageData.stages.indexOf(engine.stage)
                    val nextStage = StageData.stages[(currentIndex + 1) % StageData.stages.size]
                    engine.stage = nextStage
                },
                onExitToConsole = {
                    showPauseMenu = false
                    onBackToConsole()
                },
                onSelectRoster = {
                    showPauseMenu = false
                    onSelectRoster()
                },
                onViewLeaderboard = {
                    showPauseMenu = false
                    onNavigateToLeaderboard()
                }
            )
        }
    }
}

@Composable
fun ArenaTopHud(
    engine: GameEngine,
    onPauseClick: () -> Unit,
    onToggleBgm: () -> Unit,
    onToggleSfx: () -> Unit,
    modifier: Modifier = Modifier
) {
    val p1 = engine.player1
    val cpu = engine.cpu
    val gameState = engine.gameState

    Column(
        modifier = modifier
            .background(Color(0xFF0F172A))
            .padding(horizontal = 8.dp, vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        // Level & Score Top Meta Bar
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .background(BentoPrimary)
                        .padding(horizontal = 4.dp, vertical = 1.dp)
                ) {
                    Text(
                        text = if (engine.gameMode == GameMode.ARCADE) "LV ${gameState.currentLevel.levelNumber}" else engine.gameMode.name,
                        color = Color.White,
                        fontSize = 8.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                }
                Text(
                    text = engine.stage.name,
                    color = Color(0xFF94A3B8),
                    fontSize = 9.sp,
                    maxLines = 1
                )
            }

            // Score & Audio controls
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "SCORE: ${gameState.totalScore}",
                    color = SuperMeterYellow,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace
                )

                // Audio quick toggles
                Icon(
                    imageVector = if (engine.sound.isBgmEnabled) Icons.Default.MusicNote else Icons.Default.MusicOff,
                    contentDescription = "Toggle BGM",
                    tint = if (engine.sound.isBgmEnabled) BentoPrimary else Color(0xFF64748B),
                    modifier = Modifier
                        .size(16.dp)
                        .clickable { onToggleBgm() }
                )
                Icon(
                    imageVector = if (engine.sound.isSfxEnabled) Icons.Default.VolumeUp else Icons.Default.VolumeOff,
                    contentDescription = "Toggle SFX",
                    tint = if (engine.sound.isSfxEnabled) Color(0xFF38BDF8) else Color(0xFF64748B),
                    modifier = Modifier
                        .size(16.dp)
                        .clickable { onToggleSfx() }
                )
            }
        }

        // Health Bars & Timer
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // P1 Health Bar
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(12.dp)
                                .clip(CircleShape)
                                .background(p1.fighter.color)
                        )
                        Text(
                            text = p1.fighter.name,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                    // Win crowns / dots
                    Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                        repeat(engine.combat.roundsToWin) { idx ->
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .clip(CircleShape)
                                    .background(if (idx < p1.roundsWon) SuperMeterYellow else Color(0xFF334155))
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(2.dp))

                // P1 Health bar with lag decay
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .clip(RoundedCornerShape(3.dp))
                        .background(Color(0xFF1E293B))
                ) {
                    // Yellow Lag Bar
                    Box(
                        modifier = Modifier
                            .fillMaxWidth((p1.lagHp / p1.maxHp).coerceIn(0f, 1f))
                            .fillMaxHeight()
                            .background(HealthLag)
                    )
                    // Green Actual HP Bar
                    Box(
                        modifier = Modifier
                            .fillMaxWidth((p1.hp.toFloat() / p1.maxHp).coerceIn(0f, 1f))
                            .fillMaxHeight()
                            .background(if (p1.hp > p1.maxHp * 0.25f) HealthGreen else HealthDamage)
                    )
                }

                // P1 Super Gauge
                Spacer(modifier = Modifier.height(2.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(3.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(Color(0xFF334155))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth((p1.superMeter / 100f).coerceIn(0f, 1f))
                            .fillMaxHeight()
                            .background(if (p1.superMeter >= 100f) SuperMeterYellow else SuperMeterCyan)
                    )
                }
            }

            // Center Round Timer & Pause
            Column(
                modifier = Modifier
                    .padding(horizontal = 6.dp)
                    .clickable { onPauseClick() },
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(Color(0xFF1E293B))
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = "${engine.roundTimeRemaining.toInt()}",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        color = if (engine.roundTimeRemaining <= 10) HealthDamage else Color.White
                    )
                }
                Text(
                    text = "R${engine.round}",
                    fontSize = 8.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF94A3B8)
                )
            }

            // CPU Health Bar
            Column(modifier = Modifier.weight(1f), horizontalAlignment = Alignment.End) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Win crowns
                    Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                        repeat(engine.combat.roundsToWin) { idx ->
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .clip(CircleShape)
                                    .background(if (idx < cpu.roundsWon) SuperMeterYellow else Color(0xFF334155))
                            )
                        }
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = cpu.fighter.name,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                        Box(
                            modifier = Modifier
                                .size(12.dp)
                                .clip(CircleShape)
                                .background(cpu.fighter.color)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(2.dp))

                // CPU Health bar with lag decay
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .clip(RoundedCornerShape(3.dp))
                        .background(Color(0xFF1E293B))
                ) {
                    // Yellow Lag Bar
                    Box(
                        modifier = Modifier
                            .fillMaxWidth((cpu.lagHp / cpu.maxHp).coerceIn(0f, 1f))
                            .fillMaxHeight()
                            .align(Alignment.CenterEnd)
                            .background(HealthLag)
                    )
                    // Green Actual HP Bar
                    Box(
                        modifier = Modifier
                            .fillMaxWidth((cpu.hp.toFloat() / cpu.maxHp).coerceIn(0f, 1f))
                            .fillMaxHeight()
                            .align(Alignment.CenterEnd)
                            .background(if (cpu.hp > cpu.maxHp * 0.25f) HealthGreen else HealthDamage)
                    )
                }

                // CPU Super Gauge
                Spacer(modifier = Modifier.height(2.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(3.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(Color(0xFF334155))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth((cpu.superMeter / 100f).coerceIn(0f, 1f))
                            .fillMaxHeight()
                            .align(Alignment.CenterEnd)
                            .background(if (cpu.superMeter >= 100f) SuperMeterYellow else SuperMeterCyan)
                    )
                }
            }
        }
    }
}

@Composable
fun FightCanvas(
    engine: GameEngine,
    modifier: Modifier = Modifier
) {
    val stage = engine.stage
    val p1 = engine.player1
    val cpu = engine.cpu
    val particles = engine.particles

    Canvas(modifier = modifier) {
        val canvasWidth = size.width
        val canvasHeight = size.height
        val scale = canvasWidth / engine.arenaWidth

        // 1. Draw Atmospheric Sky Gradient
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(stage.skyColorTop, stage.skyColorBottom),
                startY = 0f,
                endY = canvasHeight * 0.8f
            ),
            size = size
        )

        // 2. Draw Distant Stage Architecture Silhouettes
        val horizonY = (engine.floorY - 70f) * scale
        drawRect(
            color = stage.floorColor.copy(alpha = 0.5f),
            topLeft = Offset(0f, horizonY),
            size = Size(canvasWidth, (engine.floorY * scale) - horizonY)
        )

        // Pillars / monuments
        for (i in 0 until 5) {
            val px = (i * 75f + 20f) * scale
            drawRect(
                color = stage.accentColor.copy(alpha = 0.2f),
                topLeft = Offset(px, horizonY - 40f * scale),
                size = Size(18f * scale, 60f * scale)
            )
        }

        // 3. Draw Arena Floor & Border Line
        val floorCanvasY = engine.floorY * scale
        drawRect(
            color = stage.floorColor,
            topLeft = Offset(0f, floorCanvasY),
            size = Size(canvasWidth, canvasHeight - floorCanvasY)
        )
        drawLine(
            color = stage.accentColor.copy(alpha = 0.8f),
            start = Offset(0f, floorCanvasY),
            end = Offset(canvasWidth, floorCanvasY),
            strokeWidth = 3f * scale
        )

        // 4. Draw Fighters
        p1.draw(this, scale)
        cpu.draw(this, scale)

        // 5. Draw Particle Sparks & Bursts
        for (p in particles.particles) {
            drawCircle(
                color = p.color.copy(alpha = p.alpha),
                radius = p.size * scale,
                center = Offset(p.x * scale, p.y * scale)
            )
        }
    }
}

@Composable
fun AnnouncerBanner(
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(Color.Black.copy(alpha = 0.85f))
            .border(2.dp, SuperMeterYellow, RoundedCornerShape(16.dp))
            .padding(horizontal = 24.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = title,
                fontSize = 22.sp,
                fontWeight = FontWeight.Black,
                color = SuperMeterYellow,
                letterSpacing = 2.sp,
                textAlign = TextAlign.Center
            )
            if (subtitle.isNotEmpty()) {
                Text(
                    text = subtitle,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    letterSpacing = 1.sp,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
fun TouchArcadeControls(
    engine: GameEngine,
    modifier: Modifier = Modifier
) {
    val p1 = engine.player1
    val isSuperReady = p1.superMeter >= 100f

    val superPulse = rememberInfiniteTransition(label = "superPulse")
    val pulseBorder by superPulse.animateFloat(
        initialValue = 1f,
        targetValue = 3f,
        animationSpec = infiniteRepeatable(
            animation = tween(600, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(160.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // LEFT ZONE: Virtual D-Pad
        Box(
            modifier = Modifier
                .size(140.dp)
                .padding(4.dp),
            contentAlignment = Alignment.Center
        ) {
            // D-Pad Background cross
            Box(
                modifier = Modifier
                    .size(120.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF1E293B).copy(alpha = 0.7f))
                    .border(1.dp, Color(0xFF334155), CircleShape)
            )

            // Up (Jump)
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .size(40.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color(0xFF334155))
                    .clickable { engine.playerJump() }
                    .testTag("dpad_up"),
                contentAlignment = Alignment.Center
            ) {
                Icon(imageVector = Icons.Default.KeyboardArrowUp, contentDescription = "Jump", tint = Color.White)
            }

            // Down (Block / Crouch)
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .size(40.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color(0xFF334155))
                    .clickable { engine.playerBlock() }
                    .testTag("dpad_down"),
                contentAlignment = Alignment.Center
            ) {
                Icon(imageVector = Icons.Default.KeyboardArrowDown, contentDescription = "Block", tint = Color.White)
            }

            // Left (Move Left)
            Box(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .size(40.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color(0xFF334155))
                    .pointerInput(Unit) {
                        detectTapGestures(
                            onPress = {
                                engine.playerMove(-1)
                                tryAwaitRelease()
                                engine.playerStopMove()
                            }
                        )
                    }
                    .testTag("dpad_left"),
                contentAlignment = Alignment.Center
            ) {
                Icon(imageVector = Icons.Default.KeyboardArrowLeft, contentDescription = "Left", tint = Color.White)
            }

            // Right (Move Right)
            Box(
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .size(40.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color(0xFF334155))
                    .pointerInput(Unit) {
                        detectTapGestures(
                            onPress = {
                                engine.playerMove(1)
                                tryAwaitRelease()
                                engine.playerStopMove()
                            }
                        )
                    }
                    .testTag("dpad_right"),
                contentAlignment = Alignment.Center
            ) {
                Icon(imageVector = Icons.Default.KeyboardArrowRight, contentDescription = "Right", tint = Color.White)
            }
        }

        // RIGHT ZONE: Combat Action Matrix
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(start = 6.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            // Row 1: Primary Attacks
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                ArcadeActionButton(
                    label = "JAB",
                    color = Color(0xFF3B82F6),
                    modifier = Modifier.weight(1f),
                    onClick = { engine.playerAttack(AttackType.JAB) }
                )
                ArcadeActionButton(
                    label = "PUNCH",
                    color = Color(0xFF0284C7),
                    modifier = Modifier.weight(1f),
                    onClick = { engine.playerAttack(AttackType.PUNCH) }
                )
                ArcadeActionButton(
                    label = "KICK",
                    color = Color(0xFFE11D48),
                    modifier = Modifier.weight(1f),
                    onClick = { engine.playerAttack(AttackType.KICK) }
                )
            }

            // Row 2: Heavy Combat Techniques
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                ArcadeActionButton(
                    label = "UPPER",
                    color = Color(0xFF8B5CF6),
                    modifier = Modifier.weight(1f),
                    onClick = { engine.playerAttack(AttackType.UPPERCUT) }
                )
                ArcadeActionButton(
                    label = "ROUND",
                    color = Color(0xFFD97706),
                    modifier = Modifier.weight(1f),
                    onClick = { engine.playerAttack(AttackType.ROUNDHOUSE) }
                )
                ArcadeActionButton(
                    label = "GUARD",
                    color = Color(0xFF10B981),
                    modifier = Modifier.weight(1f),
                    onClick = { engine.playerBlock() }
                )
            }

            // Row 3: Super Special Attack Button
            Button(
                onClick = {
                    if (isSuperReady) {
                        engine.playerAttack(AttackType.SPECIAL)
                    }
                },
                enabled = isSuperReady,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(38.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .border(
                        if (isSuperReady) pulseBorder.dp else 1.dp,
                        if (isSuperReady) SuperMeterYellow else Color(0xFF334155),
                        RoundedCornerShape(10.dp)
                    )
                    .testTag("super_special_button"),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isSuperReady) Color(0xFFB45309) else Color(0xFF1E293B),
                    disabledContainerColor = Color(0xFF1E293B),
                    disabledContentColor = Color(0xFF64748B)
                ),
                contentPadding = PaddingValues(0.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.ElectricBolt,
                        contentDescription = null,
                        tint = if (isSuperReady) SuperMeterYellow else Color(0xFF64748B),
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (isSuperReady) "★ ${p1.fighter.special.uppercase()} ★" else "CHARGE SUPER (${p1.superMeter.toInt()}%)",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isSuperReady) Color.White else Color(0xFF94A3B8)
                    )
                }
            }
        }
    }
}

@Composable
fun ArcadeActionButton(
    label: String,
    color: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .height(36.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(color.copy(alpha = 0.85f))
            .border(1.dp, color.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
            .clickable { onClick() }
            .testTag("action_${label.lowercase()}"),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = Color.White
        )
    }
}

@Composable
fun MatchDialog(
    engine: GameEngine,
    isMatchOver: Boolean,
    onResume: () -> Unit,
    onRestart: () -> Unit,
    onNextLevel: () -> Unit,
    onChangeStage: () -> Unit,
    onExitToConsole: () -> Unit,
    onSelectRoster: () -> Unit,
    onViewLeaderboard: () -> Unit = {}
) {
    val gameState = engine.gameState
    val isPlayerWinner = isMatchOver && engine.player1.roundsWon >= engine.combat.roundsToWin

    AlertDialog(
        onDismissRequest = { if (!isMatchOver) onResume() },
        title = {
            Text(
                text = if (isMatchOver) (if (isPlayerWinner) "VICTORY ACHIEVED!" else "DEFEATED") else "BATTLE PAUSED",
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                color = if (isPlayerWinner) SuperMeterYellow else Color(0xFF0F172A)
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (isMatchOver) {
                    // Level completion & score summary
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFFF1F5F9))
                            .padding(10.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = "LEVEL ${gameState.currentLevel.levelNumber}: ${gameState.currentLevel.title}",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = BentoPrimary
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Total Score", fontSize = 11.sp, color = Color(0xFF475569))
                                Text("${gameState.totalScore} PTS", fontSize = 12.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace, color = Color(0xFF0F172A))
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Current Streak", fontSize = 11.sp, color = Color(0xFF475569))
                                Text("${gameState.currentWinStreak} 🔥", fontSize = 11.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace, color = Color(0xFFEA580C))
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Total Victories", fontSize = 11.sp, color = Color(0xFF475569))
                                Text("${gameState.totalFightVictories} ⚔️", fontSize = 11.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace, color = Color(0xFF2563EB))
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Bonus Objective", fontSize = 10.sp, color = Color(0xFF64748B))
                                Text(gameState.currentLevel.bonusObjective, fontSize = 10.sp, color = BentoPrimary, fontWeight = FontWeight.Medium)
                            }

                            if (isPlayerWinner && engine.gameMode == GameMode.ARCADE && !gameState.isCampaignCompleted) {
                                Spacer(modifier = Modifier.height(4.dp))
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(Color(0xFFFEF3C7))
                                        .border(1.dp, Color(0xFFF59E0B), RoundedCornerShape(8.dp))
                                        .padding(6.dp)
                                ) {
                                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Text(
                                            text = "🎉 UNLOCKED TIER ${gameState.highestLevelUnlocked} & NEW STAGE!",
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFFB45309)
                                        )
                                        val nextLvl = gameState.currentLevel
                                        Text(
                                            text = "Stage: ${nextLvl.stage.name} (${nextLvl.difficulty.label})",
                                            fontSize = 9.sp,
                                            color = Color(0xFF92400E)
                                        )
                                    }
                                }
                            }
                        }
                    }
                } else {
                    Text(
                        text = "Stage: ${engine.stage.name} (${engine.stage.location})",
                        fontSize = 12.sp,
                        color = Color(0xFF475569)
                    )
                    Text(
                        text = "Difficulty: ${engine.difficulty.label} • Mode: ${engine.gameMode.label}",
                        fontSize = 11.sp,
                        color = Color(0xFF64748B),
                        fontFamily = FontFamily.Monospace
                    )
                }
            }
        },
        confirmButton = {
            if (isPlayerWinner && engine.gameMode == GameMode.ARCADE) {
                Button(
                    onClick = onNextLevel,
                    colors = ButtonDefaults.buttonColors(containerColor = BentoPrimary)
                ) {
                    Text("Next Level (${gameState.currentLevelIndex + 1}/10)")
                }
            } else if (!isMatchOver) {
                Button(
                    onClick = onResume,
                    colors = ButtonDefaults.buttonColors(containerColor = BentoPrimary)
                ) {
                    Text("Resume")
                }
            } else {
                Button(
                    onClick = onRestart,
                    colors = ButtonDefaults.buttonColors(containerColor = BentoPrimary)
                ) {
                    Text("Rematch")
                }
            }
        },
        dismissButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                if (isMatchOver) {
                    FilledTonalButton(onClick = onViewLeaderboard) {
                        Text("Scores", fontSize = 11.sp)
                    }
                }
                OutlinedButton(onClick = onChangeStage) {
                    Text("Stage", fontSize = 11.sp)
                }
                OutlinedButton(onClick = onSelectRoster) {
                    Text("Roster", fontSize = 11.sp)
                }
                OutlinedButton(onClick = onExitToConsole) {
                    Text("Console", fontSize = 11.sp)
                }
            }
        }
    )
}
