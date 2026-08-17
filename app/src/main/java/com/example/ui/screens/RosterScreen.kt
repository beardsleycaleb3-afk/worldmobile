package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ElectricBolt
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.Fighter
import com.example.model.RosterData
import com.example.ui.theme.*

@Composable
fun RosterScreen(
    selectedP1: Fighter,
    selectedCpu: Fighter,
    onSelectP1: (Fighter) -> Unit,
    onSelectCpu: (Fighter) -> Unit,
    onBack: () -> Unit,
    onStartFight: () -> Unit,
    modifier: Modifier = Modifier
) {
    var inspectingFighter by remember { mutableStateOf(selectedP1) }
    var selectingForCpu by remember { mutableStateOf(false) }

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
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back", tint = Color(0xFF0F172A))
                }
                Column {
                    Text(
                        text = "Fighter Roster (10)",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF0F172A)
                    )
                    Text(
                        text = if (selectingForCpu) "Selecting CPU Opponent" else "Selecting Player 1",
                        fontSize = 10.sp,
                        color = BentoPrimary
                    )
                }
            }

            // Quick Toggle & Fight Button
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                OutlinedButton(
                    onClick = { selectingForCpu = !selectingForCpu },
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
                    modifier = Modifier.height(32.dp)
                ) {
                    Text(
                        text = if (selectingForCpu) "Target: CPU" else "Target: P1",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Button(
                    onClick = onStartFight,
                    colors = ButtonDefaults.buttonColors(containerColor = BentoPrimary),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
                    modifier = Modifier.height(32.dp).testTag("roster_start_fight_button")
                ) {
                    Text("Fight", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        // Detailed Fighter Spotlight Card
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(Color.White)
                .border(1.dp, BentoBorder, RoundedCornerShape(20.dp))
                .padding(12.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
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
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(inspectingFighter.color),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = inspectingFighter.name.take(1),
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                        }
                        Column {
                            Text(
                                text = inspectingFighter.name,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Black,
                                color = Color(0xFF0F172A)
                            )
                            Text(
                                text = "${inspectingFighter.title} • ${inspectingFighter.origin}",
                                fontSize = 10.sp,
                                color = Color(0xFF64748B)
                            )
                        }
                    }

                    // Select Button
                    Button(
                        onClick = {
                            if (selectingForCpu) {
                                onSelectCpu(inspectingFighter)
                            } else {
                                onSelectP1(inspectingFighter)
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if ((!selectingForCpu && selectedP1.id == inspectingFighter.id) || (selectingForCpu && selectedCpu.id == inspectingFighter.id)) BentoPrimaryDark else BentoPrimary
                        ),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                        modifier = Modifier.height(28.dp)
                    ) {
                        Icon(imageVector = Icons.Default.Check, contentDescription = null, modifier = Modifier.size(12.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if ((!selectingForCpu && selectedP1.id == inspectingFighter.id) || (selectingForCpu && selectedCpu.id == inspectingFighter.id)) "Selected" else "Pick",
                            fontSize = 10.sp
                        )
                    }
                }

                Text(
                    text = inspectingFighter.bio,
                    fontSize = 11.sp,
                    color = Color(0xFF334155),
                    lineHeight = 14.sp
                )

                // Stats Matrix
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    StatPill("HP", inspectingFighter.hp, 140, Color(0xFF10B981), Modifier.weight(1f))
                    StatPill("ATK", inspectingFighter.atk, 100, Color(0xFFEF4444), Modifier.weight(1f))
                    StatPill("SPD", inspectingFighter.spd, 100, Color(0xFF3B82F6), Modifier.weight(1f))
                    StatPill("DEF", inspectingFighter.def, 100, Color(0xFFF59E0B), Modifier.weight(1f))
                }

                // Special Move Callout
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFFF8FAFC))
                        .border(1.dp, Color(0xFFE2E8F0), RoundedCornerShape(12.dp))
                        .padding(8.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.ElectricBolt,
                            contentDescription = null,
                            tint = SuperMeterYellow,
                            modifier = Modifier.size(14.dp)
                        )
                        Column {
                            Text(
                                text = "SUPER: ${inspectingFighter.special}",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF0F172A)
                            )
                            Text(
                                text = inspectingFighter.specialDescription,
                                fontSize = 9.sp,
                                color = Color(0xFF64748B)
                            )
                        }
                    }
                }
            }
        }

        // Roster List
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(horizontal = 12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            items(RosterData.fighters) { fighter ->
                val isP1 = selectedP1.id == fighter.id
                val isCpu = selectedCpu.id == fighter.id

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(if (inspectingFighter.id == fighter.id) BentoPrimaryContainer.copy(alpha = 0.5f) else Color.White)
                        .border(
                            1.dp,
                            if (inspectingFighter.id == fighter.id) BentoPrimary else BentoBorder,
                            RoundedCornerShape(16.dp)
                        )
                        .clickable {
                            inspectingFighter = fighter
                            if (selectingForCpu) onSelectCpu(fighter) else onSelectP1(fighter)
                        }
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(26.dp)
                                    .clip(CircleShape)
                                    .background(fighter.color),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = fighter.name.take(1),
                                    color = Color.White,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Column {
                                Text(
                                    text = fighter.name,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF0F172A)
                                )
                                Text(
                                    text = "${fighter.style} • ${fighter.origin}",
                                    fontSize = 9.sp,
                                    color = Color(0xFF64748B)
                                )
                            }
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            if (isP1) {
                                Badge(containerColor = BentoPrimary) {
                                    Text("P1", color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                            if (isCpu) {
                                Badge(containerColor = Color(0xFFDC2626)) {
                                    Text("CPU", color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
            item {
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
fun StatPill(label: String, value: Int, max: Int, color: Color, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(Color(0xFFF1F5F9))
            .padding(horizontal = 6.dp, vertical = 4.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(text = label, fontSize = 8.sp, fontWeight = FontWeight.Bold, color = Color(0xFF64748B))
            Text(text = "$value", fontSize = 9.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace, color = Color(0xFF0F172A))
        }
        Spacer(modifier = Modifier.height(2.dp))
        LinearProgressIndicator(
            progress = { (value.toFloat() / max).coerceIn(0f, 1f) },
            modifier = Modifier
                .fillMaxWidth()
                .height(3.dp)
                .clip(RoundedCornerShape(2.dp)),
            color = color,
            trackColor = Color(0xFFE2E8F0)
        )
    }
}
