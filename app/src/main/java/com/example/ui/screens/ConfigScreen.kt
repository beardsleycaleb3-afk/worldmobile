package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.game.GameEngine
import com.example.model.CombatConfig
import com.example.model.PhysicsConfig
import com.example.model.StageData
import com.example.ui.theme.*

@Composable
fun ConfigScreen(
    engine: GameEngine,
    onBack: () -> Unit,
    onApplyAndPlay: () -> Unit,
    modifier: Modifier = Modifier
) {
    var gravity by remember { mutableFloatStateOf(engine.physics.gravity) }
    var jumpVel by remember { mutableFloatStateOf(engine.physics.jumpVel) }
    var friction by remember { mutableFloatStateOf(engine.physics.friction) }
    var walkSpd by remember { mutableFloatStateOf(engine.physics.walkSpd) }

    var comboWindow by remember { mutableLongStateOf(engine.combat.comboWindowMs) }
    var blockAbsorb by remember { mutableFloatStateOf(engine.combat.blockAbsorb) }
    var roundTime by remember { mutableIntStateOf(engine.combat.roundTime) }
    var specialDmg by remember { mutableIntStateOf(engine.combat.specialDmg) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(BentoBackground)
    ) {
        // Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color.White)
                .padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                IconButton(onClick = onBack, modifier = Modifier.size(32.dp)) {
                    Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back", tint = Color(0xFF0F172A))
                }
                Column {
                    Text(
                        text = "Engine & Combat Config",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF0F172A)
                    )
                    Text(
                        text = "src / js / config.js (Bento Parameters)",
                        fontSize = 10.sp,
                        fontFamily = FontFamily.Monospace,
                        color = Color(0xFF64748B)
                    )
                }
            }

            Button(
                onClick = {
                    engine.physics = PhysicsConfig(
                        gravity = gravity,
                        jumpVel = jumpVel,
                        walkSpd = walkSpd,
                        runSpd = walkSpd * 2f,
                        friction = friction
                    )
                    engine.combat = CombatConfig(
                        comboWindowMs = comboWindow,
                        blockAbsorb = blockAbsorb,
                        roundTime = roundTime,
                        specialDmg = specialDmg
                    )
                    onApplyAndPlay()
                },
                colors = ButtonDefaults.buttonColors(containerColor = BentoPrimary),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                modifier = Modifier.height(32.dp)
            ) {
                Text("Apply", fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Physics Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(BentoBorder)),
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "PHYSICS CONSTANTS",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF94A3B8),
                                letterSpacing = 1.sp
                            )
                            IconButton(
                                onClick = {
                                    gravity = 0.55f
                                    jumpVel = -10f
                                    friction = 0.82f
                                    walkSpd = 2.4f
                                },
                                modifier = Modifier.size(24.dp)
                            ) {
                                Icon(imageVector = Icons.Default.Refresh, contentDescription = "Reset", modifier = Modifier.size(16.dp), tint = BentoPrimary)
                            }
                        }

                        // Gravity Slider
                        Column {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Gravity: ${"%.2f".format(gravity)}", fontSize = 11.sp, color = Color(0xFF334155))
                                Text("Default: 0.55", fontSize = 10.sp, color = Color(0xFF94A3B8), fontFamily = FontFamily.Monospace)
                            }
                            Slider(
                                value = gravity,
                                onValueChange = { gravity = it },
                                valueRange = 0.2f..1.2f,
                                colors = SliderDefaults.colors(thumbColor = BentoPrimary, activeTrackColor = BentoPrimary)
                            )
                        }

                        // Jump Velocity
                        Column {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Jump Velocity: ${"%.1f".format(jumpVel)}", fontSize = 11.sp, color = Color(0xFF334155))
                                Text("Default: -10.0", fontSize = 10.sp, color = Color(0xFF94A3B8), fontFamily = FontFamily.Monospace)
                            }
                            Slider(
                                value = jumpVel,
                                onValueChange = { jumpVel = it },
                                valueRange = -16f..-6f,
                                colors = SliderDefaults.colors(thumbColor = BentoPrimary, activeTrackColor = BentoPrimary)
                            )
                        }

                        // Friction
                        Column {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Friction: ${"%.2f".format(friction)}", fontSize = 11.sp, color = Color(0xFF334155))
                                Text("Default: 0.82", fontSize = 10.sp, color = Color(0xFF94A3B8), fontFamily = FontFamily.Monospace)
                            }
                            Slider(
                                value = friction,
                                onValueChange = { friction = it },
                                valueRange = 0.5f..0.98f,
                                colors = SliderDefaults.colors(thumbColor = BentoPrimary, activeTrackColor = BentoPrimary)
                            )
                        }
                    }
                }
            }

            // Combat Config Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = BentoDarkSurface),
                    border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(BentoDarkBorder)),
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "COMBAT RULES & TIMING",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF94A3B8),
                            letterSpacing = 1.sp
                        )

                        // Combo Window
                        Column {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Combo Window: ${comboWindow}ms", fontSize = 11.sp, color = Color.White)
                                Text("Default: 420ms", fontSize = 10.sp, color = Color(0xFF64748B), fontFamily = FontFamily.Monospace)
                            }
                            Slider(
                                value = comboWindow.toFloat(),
                                onValueChange = { comboWindow = it.toLong() },
                                valueRange = 200f..800f,
                                colors = SliderDefaults.colors(thumbColor = SuperMeterYellow, activeTrackColor = SuperMeterYellow)
                            )
                        }

                        // Block Absorb
                        Column {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Block Absorb: ${"%.2f".format(blockAbsorb)}", fontSize = 11.sp, color = Color.White)
                                Text("Default: 0.12", fontSize = 10.sp, color = Color(0xFF64748B), fontFamily = FontFamily.Monospace)
                            }
                            Slider(
                                value = blockAbsorb,
                                onValueChange = { blockAbsorb = it },
                                valueRange = 0.05f..0.50f,
                                colors = SliderDefaults.colors(thumbColor = SuperMeterYellow, activeTrackColor = SuperMeterYellow)
                            )
                        }

                        // Special Damage
                        Column {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Special Super Damage: $specialDmg", fontSize = 11.sp, color = Color.White)
                                Text("Default: 45", fontSize = 10.sp, color = Color(0xFF64748B), fontFamily = FontFamily.Monospace)
                            }
                            Slider(
                                value = specialDmg.toFloat(),
                                onValueChange = { specialDmg = it.toInt() },
                                valueRange = 25f..80f,
                                colors = SliderDefaults.colors(thumbColor = SuperMeterYellow, activeTrackColor = SuperMeterYellow)
                            )
                        }
                    }
                }
            }

            // Stage Selection
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(BentoBorder)),
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "STAGES (9)",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF94A3B8),
                            letterSpacing = 1.sp
                        )

                        for (stg in StageData.stages) {
                            val isSelected = engine.stage.id == stg.id
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (isSelected) BentoPrimaryContainer else Color(0xFFF8FAFC))
                                    .border(1.dp, if (isSelected) BentoPrimary else Color(0xFFE2E8F0), RoundedCornerShape(12.dp))
                                    .clickable { engine.stage = stg }
                                    .padding(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(22.dp)
                                                .clip(CircleShape)
                                                .background(stg.accentColor)
                                        )
                                        Column {
                                            Text(text = stg.name, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0F172A))
                                            Text(text = stg.location, fontSize = 9.sp, color = Color(0xFF64748B))
                                        }
                                    }
                                    if (isSelected) {
                                        Text(text = "Active", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = BentoPrimary)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
