package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.game.GameEngine
import com.example.game.GameMode
import com.example.model.Fighter
import com.example.model.RosterData
import com.example.ui.components.*
import com.example.ui.theme.*

@Composable
fun BentoConsoleScreen(
    engine: GameEngine,
    onNavigateToArena: () -> Unit,
    onNavigateToRoster: () -> Unit,
    onNavigateToLeaderboard: () -> Unit,
    onNavigateToConfig: () -> Unit,
    onSelectFighter: (Fighter) -> Unit,
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(BentoBackground)
    ) {
        // Top Bento Header
        BentoHeader(
            onDeployClick = onNavigateToArena,
            onSettingsClick = onNavigateToConfig
        )

        // Main Bento Grid Content
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .verticalScroll(scrollState)
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // 1. Project Status Bento Card (Span 2)
            BentoProjectStatusCard(
                onCardClick = onNavigateToArena
            )

            // 2. Persistent Leaderboard Highlight Card (Streak, Victories & Firestore Rank)
            engine.leaderboardService?.let { service ->
                BentoLeaderboardSummaryCard(
                    leaderboardService = service,
                    onViewLeaderboard = onNavigateToLeaderboard
                )
            }

            // 3. Level Progression Tournament Card
            BentoLevelProgressCard(
                gameState = engine.gameState,
                onStartCampaign = {
                    engine.gameMode = GameMode.ARCADE
                    engine.loadCurrentLevel()
                    onNavigateToArena()
                }
            )

            // 3. Bento Grid 2-Column Row (Physics Engine & Combat Config)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                BentoPhysicsCard(
                    physics = engine.physics,
                    onCardClick = onNavigateToConfig,
                    modifier = Modifier.weight(1f)
                )

                BentoCombatConfigCard(
                    combat = engine.combat,
                    onCardClick = onNavigateToConfig,
                    modifier = Modifier.weight(1f)
                )
            }

            // 4. Roster Bento Card (Span 2)
            BentoRosterCard(
                fighters = RosterData.fighters,
                onSelectFighter = { fighter ->
                    onSelectFighter(fighter)
                    onNavigateToRoster()
                },
                onViewAllClick = onNavigateToRoster
            )

            // 5. Quick Match Launch Bento Tile
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(Color.White)
                    .border(1.dp, BentoBorder, RoundedCornerShape(24.dp))
                    .padding(14.dp)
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
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(BentoPrimaryContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.SportsKabaddi,
                                contentDescription = null,
                                tint = BentoPrimary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Column {
                            Text(
                                text = "Arcade Tournament Tier ${engine.gameState.currentLevel.levelNumber}",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF0F172A)
                            )
                            Text(
                                text = "P1: ${engine.p1Fighter.name} vs ${engine.gameState.currentLevel.opponent.name}",
                                fontSize = 10.sp,
                                color = Color(0xFF64748B)
                            )
                        }
                    }

                    Button(
                        onClick = {
                            engine.gameMode = GameMode.ARCADE
                            engine.loadCurrentLevel()
                            onNavigateToArena()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = BentoPrimary),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 0.dp),
                        modifier = Modifier.height(34.dp).testTag("quick_start_fight_button")
                    ) {
                        Text("Fight", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}
