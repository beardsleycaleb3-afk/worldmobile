package com.example.ui.screens

import android.content.Context
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.game.LeaderboardService
import com.example.model.LeaderboardEntry
import com.example.model.LeaderboardSortBy
import com.example.model.RosterData
import com.example.ui.theme.*
import kotlinx.coroutines.launch

@Composable
fun LeaderboardScreen(
    leaderboardService: LeaderboardService,
    onBack: () -> Unit,
    onStartFight: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    var showEditNameDialog by remember { mutableStateOf(false) }
    var editNameInput by remember { mutableStateOf(leaderboardService.currentUserDisplayName) }
    var authMessage by remember { mutableStateOf<String?>(null) }
    var isSigningIn by remember { mutableStateOf(false) }

    val myRank = leaderboardService.getPlayerRank()
    val entries = leaderboardService.entries

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(BentoBackground)
    ) {
        // 1. Top Header Bar
        LeaderboardHeader(
            onBack = onBack,
            onRefresh = { leaderboardService.startRealtimeLeaderboardListener() },
            isLoading = leaderboardService.isLoading,
            syncError = leaderboardService.syncError
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(horizontal = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(top = 8.dp, bottom = 16.dp)
        ) {
            // 2. Player's Personal Stats Bento Card
            item {
                UserStatsBentoCard(
                    leaderboardService = leaderboardService,
                    rank = myRank,
                    onEditName = {
                        editNameInput = leaderboardService.currentUserDisplayName
                        showEditNameDialog = true
                    },
                    onGoogleSignIn = {
                        coroutineScope.launch {
                            isSigningIn = true
                            authMessage = null
                            val res = leaderboardService.signInWithGoogle(context)
                            isSigningIn = false
                            if (res.isSuccess) {
                                authMessage = "Signed in as ${res.getOrNull()}"
                            } else {
                                authMessage = "Sign-in initialized (${res.exceptionOrNull()?.message ?: "ready"})"
                            }
                        }
                    },
                    onSignOut = {
                        leaderboardService.signOut()
                        authMessage = "Signed out of Google"
                    },
                    isSigningIn = isSigningIn
                )
            }

            // Auth status feedback notification
            if (authMessage != null) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = BentoPrimaryContainer),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = authMessage ?: "",
                                fontSize = 11.sp,
                                color = BentoOnPrimaryContainer
                            )
                            IconButton(
                                onClick = { authMessage = null },
                                modifier = Modifier.size(20.dp)
                            ) {
                                Icon(Icons.Default.Close, contentDescription = "Dismiss", tint = BentoPrimary)
                            }
                        }
                    }
                }
            }

            // 3. Sort Filter Chips
            item {
                LeaderboardSortSelector(
                    currentSort = leaderboardService.currentSort,
                    onSelectSort = { leaderboardService.setSortBy(it) }
                )
            }

            // 4. Top 3 Champions Podium
            if (entries.isNotEmpty()) {
                item {
                    LeaderboardPodium(
                        topEntries = entries.take(3),
                        sortBy = leaderboardService.currentSort
                    )
                }
            }

            // 5. Full Leaderboard Ranking List
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "GLOBAL RANKINGS (${entries.size})",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF64748B),
                        letterSpacing = 0.5.sp
                    )
                    Text(
                        text = "SYNCED TO FIRESTORE",
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        color = BentoPrimary
                    )
                }
            }

            if (entries.isEmpty() && leaderboardService.isLoading) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(100.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(
                            color = BentoPrimary,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }
            } else {
                itemsIndexed(entries, key = { _, item -> item.userId }) { index, entry ->
                    LeaderboardRowItem(
                        rank = index + 1,
                        entry = entry,
                        isCurrentUser = entry.userId == leaderboardService.currentUserId,
                        sortBy = leaderboardService.currentSort
                    )
                }
            }
        }
    }

    // Custom Player Nickname Dialog
    if (showEditNameDialog) {
        AlertDialog(
            onDismissRequest = { showEditNameDialog = false },
            title = { Text("Fighter Nickname", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "Set your public arena combat alias for the global Firestore leaderboard:",
                        fontSize = 12.sp,
                        color = Color(0xFF475569)
                    )
                    OutlinedTextField(
                        value = editNameInput,
                        onValueChange = { editNameInput = it.take(20) },
                        singleLine = true,
                        placeholder = { Text("e.g. Thunderfist") },
                        modifier = Modifier.fillMaxWidth().testTag("fighter_name_input")
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        leaderboardService.updateDisplayName(editNameInput)
                        showEditNameDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = BentoPrimary),
                    modifier = Modifier.testTag("save_fighter_name_button")
                ) {
                    Text("Save Name")
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { showEditNameDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
fun LeaderboardHeader(
    onBack: () -> Unit,
    onRefresh: () -> Unit,
    isLoading: Boolean,
    syncError: String?,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .background(Color.White),
        color = Color.White,
        shadowElevation = 2.dp,
        border = androidx.compose.foundation.BorderStroke(1.dp, BentoBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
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
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFF1F5F9))
                ) {
                    Icon(
                        imageVector = Icons.Default.ArrowBack,
                        contentDescription = "Back",
                        tint = Color(0xFF0F172A),
                        modifier = Modifier.size(18.dp)
                    )
                }

                Column {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "LEADERBOARD",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = 0.5.sp,
                            color = Color(0xFF0F172A)
                        )
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(if (syncError == null) BentoPrimaryContainer else Color(0xFFFEE2E2))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = if (syncError == null) "FIRESTORE" else "OFFLINE",
                                fontSize = 8.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace,
                                color = if (syncError == null) BentoPrimaryDark else Color(0xFFDC2626)
                            )
                        }
                    }
                    Text(
                        text = "Global Win Streaks & Victories",
                        fontSize = 10.sp,
                        color = Color(0xFF64748B)
                    )
                }
            }

            IconButton(
                onClick = onRefresh,
                enabled = !isLoading,
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFF1F5F9))
                    .testTag("refresh_leaderboard_button")
            ) {
                if (isLoading) {
                    CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = BentoPrimary)
                } else {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = "Refresh",
                        tint = BentoPrimary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun UserStatsBentoCard(
    leaderboardService: LeaderboardService,
    rank: Int,
    onEditName: () -> Unit,
    onGoogleSignIn: () -> Unit,
    onSignOut: () -> Unit,
    isSigningIn: Boolean,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .testTag("user_stats_bento_card"),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(BentoBorder)),
        shape = RoundedCornerShape(20.dp)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Profile & Name row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(BentoPrimary),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "#$rank",
                            color = Color.White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                    }

                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                text = leaderboardService.currentUserDisplayName,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF0F172A),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Icon(
                                imageVector = Icons.Default.Edit,
                                contentDescription = "Edit name",
                                tint = BentoPrimary,
                                modifier = Modifier
                                    .size(14.dp)
                                    .clickable { onEditName() }
                            )
                        }
                        Text(
                            text = if (leaderboardService.isSignedInWithGoogle) "Google Account Synced" else "Local Profile (Tap to Sync)",
                            fontSize = 9.sp,
                            color = if (leaderboardService.isSignedInWithGoogle) BentoPrimaryDark else Color(0xFF94A3B8)
                        )
                    }
                }

                // Google Sign In / Out button
                if (leaderboardService.isSignedInWithGoogle) {
                    OutlinedButton(
                        onClick = onSignOut,
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp),
                        modifier = Modifier.height(28.dp)
                    ) {
                        Text("Sign Out", fontSize = 9.sp)
                    }
                } else {
                    Button(
                        onClick = onGoogleSignIn,
                        enabled = !isSigningIn,
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0F172A)),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
                        modifier = Modifier.height(28.dp).testTag("google_signin_button")
                    ) {
                        if (isSigningIn) {
                            CircularProgressIndicator(modifier = Modifier.size(12.dp), color = Color.White, strokeWidth = 1.5.dp)
                        } else {
                            Text("Google Sign-In", fontSize = 9.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // Stats 4-Grid
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                // Streak Tile
                StatMiniTile(
                    label = "ACTIVE STREAK",
                    value = "${leaderboardService.localCurrentWinStreak} 🔥",
                    subValue = "Best: ${leaderboardService.localBestWinStreak}",
                    containerColor = Color(0xFFFFF7ED),
                    accentColor = Color(0xFFEA580C),
                    modifier = Modifier.weight(1f)
                )

                // Victories Tile
                StatMiniTile(
                    label = "TOTAL VICTORIES",
                    value = "${leaderboardService.localTotalVictories} ⚔️",
                    subValue = "Fights: ${leaderboardService.localTotalFights}",
                    containerColor = Color(0xFFEFF6FF),
                    accentColor = Color(0xFF2563EB),
                    modifier = Modifier.weight(1f)
                )

                // High Score Tile
                StatMiniTile(
                    label = "HIGH SCORE",
                    value = "${leaderboardService.localHighScore}",
                    subValue = "Tier ${leaderboardService.localHighestTier}/10",
                    containerColor = Color(0xFFF0FDF4),
                    accentColor = Color(0xFF16A34A),
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
fun StatMiniTile(
    label: String,
    value: String,
    subValue: String,
    containerColor: Color,
    accentColor: Color,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(containerColor)
            .padding(horizontal = 8.dp, vertical = 6.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = label,
                fontSize = 7.sp,
                fontWeight = FontWeight.Bold,
                color = accentColor,
                letterSpacing = 0.5.sp
            )
            Text(
                text = value,
                fontSize = 12.sp,
                fontWeight = FontWeight.Black,
                fontFamily = FontFamily.Monospace,
                color = Color(0xFF0F172A)
            )
            Text(
                text = subValue,
                fontSize = 8.sp,
                color = Color(0xFF64748B),
                maxLines = 1
            )
        }
    }
}

@Composable
fun LeaderboardSortSelector(
    currentSort: LeaderboardSortBy,
    onSelectSort: (LeaderboardSortBy) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(Color(0xFFE2E8F0))
            .padding(3.dp),
        horizontalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        LeaderboardSortBy.entries.forEach { sort ->
            val isSelected = currentSort == sort
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(30.dp)
                    .clip(RoundedCornerShape(9.dp))
                    .background(if (isSelected) Color.White else Color.Transparent)
                    .clickable { onSelectSort(sort) }
                    .testTag("sort_${sort.name.lowercase()}"),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = sort.label,
                    fontSize = 10.sp,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                    color = if (isSelected) BentoPrimary else Color(0xFF64748B)
                )
            }
        }
    }
}

@Composable
fun LeaderboardPodium(
    topEntries: List<LeaderboardEntry>,
    sortBy: LeaderboardSortBy,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.Bottom
    ) {
        // Silver 2nd place
        if (topEntries.size >= 2) {
            PodiumCard(
                entry = topEntries[1],
                rank = 2,
                rankColor = Color(0xFF94A3B8),
                badgeText = "2ND",
                sortBy = sortBy,
                height = 110.dp,
                modifier = Modifier.weight(1f)
            )
        } else {
            Spacer(modifier = Modifier.weight(1f))
        }

        // Gold 1st place
        if (topEntries.isNotEmpty()) {
            PodiumCard(
                entry = topEntries[0],
                rank = 1,
                rankColor = SuperMeterYellow,
                badgeText = "👑 CHAMPION",
                sortBy = sortBy,
                height = 130.dp,
                modifier = Modifier.weight(1.15f)
            )
        }

        // Bronze 3rd place
        if (topEntries.size >= 3) {
            PodiumCard(
                entry = topEntries[2],
                rank = 3,
                rankColor = Color(0xFFB45309),
                badgeText = "3RD",
                sortBy = sortBy,
                height = 100.dp,
                modifier = Modifier.weight(1f)
            )
        } else {
            Spacer(modifier = Modifier.weight(1f))
        }
    }
}

@Composable
fun PodiumCard(
    entry: LeaderboardEntry,
    rank: Int,
    rankColor: Color,
    badgeText: String,
    sortBy: LeaderboardSortBy,
    height: androidx.compose.ui.unit.Dp,
    modifier: Modifier = Modifier
) {
    val fighterColor = RosterData.fighters.find { it.name.equals(entry.fighterName, ignoreCase = true) }?.color ?: BentoPrimary

    Card(
        modifier = modifier
            .height(height)
            .clip(RoundedCornerShape(16.dp)),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = CardDefaults.outlinedCardBorder().copy(brush = androidx.compose.ui.graphics.SolidColor(rankColor.copy(alpha = 0.6f))),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .background(rankColor.copy(alpha = 0.2f))
                    .padding(horizontal = 6.dp, vertical = 2.dp)
            ) {
                Text(
                    text = badgeText,
                    fontSize = 8.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (rank == 1) Color(0xFFB45309) else Color(0xFF334155),
                    fontFamily = FontFamily.Monospace
                )
            }

            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(fighterColor)
                    .border(2.dp, rankColor, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = entry.displayName.take(1).uppercase(),
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp
                )
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = entry.displayName,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF0F172A),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                val metric = when (sortBy) {
                    LeaderboardSortBy.SCORE -> "${entry.highScore} PTS"
                    LeaderboardSortBy.WIN_STREAK -> "${entry.bestWinStreak} 🔥 STREAK"
                    LeaderboardSortBy.VICTORIES -> "${entry.totalVictories} ⚔️ WINS"
                }
                Text(
                    text = metric,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace,
                    color = BentoPrimary
                )
            }
        }
    }
}

@Composable
fun LeaderboardRowItem(
    rank: Int,
    entry: LeaderboardEntry,
    isCurrentUser: Boolean,
    sortBy: LeaderboardSortBy,
    modifier: Modifier = Modifier
) {
    val fighterColor = RosterData.fighters.find { it.name.equals(entry.fighterName, ignoreCase = true) }?.color ?: BentoPrimary

    Card(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .testTag("leaderboard_row_$rank"),
        colors = CardDefaults.cardColors(
            containerColor = if (isCurrentUser) BentoPrimaryContainer else Color.White
        ),
        border = CardDefaults.outlinedCardBorder().copy(
            brush = androidx.compose.ui.graphics.SolidColor(
                if (isCurrentUser) BentoPrimary else BentoBorder
            )
        ),
        shape = RoundedCornerShape(14.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Rank and Fighter Avatar
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = "#$rank",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace,
                    color = if (rank <= 3) BentoPrimary else Color(0xFF64748B),
                    modifier = Modifier.width(26.dp)
                )

                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .clip(CircleShape)
                        .background(fighterColor),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = entry.fighterName.take(1).uppercase(),
                        color = Color.White,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Column {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = entry.displayName,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF0F172A),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (isCurrentUser) {
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(BentoPrimary)
                                    .padding(horizontal = 4.dp, vertical = 1.dp)
                            ) {
                                Text("YOU", color = Color.White, fontSize = 7.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                    Text(
                        text = "${entry.fighterName} • ${entry.totalVictories} Wins • ${entry.bestWinStreak} Best Streak",
                        fontSize = 9.sp,
                        color = Color(0xFF64748B)
                    )
                }
            }

            // Primary sorting metric
            Column(horizontalAlignment = Alignment.End) {
                val primaryValue = when (sortBy) {
                    LeaderboardSortBy.SCORE -> "${entry.highScore}"
                    LeaderboardSortBy.WIN_STREAK -> "${entry.bestWinStreak} 🔥"
                    LeaderboardSortBy.VICTORIES -> "${entry.totalVictories} ⚔️"
                }
                Text(
                    text = primaryValue,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Black,
                    fontFamily = FontFamily.Monospace,
                    color = Color(0xFF0F172A)
                )
                Text(
                    text = when (sortBy) {
                        LeaderboardSortBy.SCORE -> "POINTS"
                        LeaderboardSortBy.WIN_STREAK -> "STREAK"
                        LeaderboardSortBy.VICTORIES -> "VICTORIES"
                    },
                    fontSize = 7.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF94A3B8)
                )
            }
        }
    }
}
