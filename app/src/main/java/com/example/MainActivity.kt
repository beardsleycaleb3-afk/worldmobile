package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.game.GameEngine
import com.example.game.GameMode
import com.example.game.LeaderboardService
import com.example.model.RosterData
import com.example.model.StageData
import com.example.ui.screens.ArenaScreen
import com.example.ui.screens.BentoConsoleScreen
import com.example.ui.screens.ConfigScreen
import com.example.ui.screens.LeaderboardScreen
import com.example.ui.screens.RosterScreen
import com.example.ui.theme.*

enum class AppTab(val label: String, val icon: ImageVector) {
    CONSOLE("Console", Icons.Default.AutoAwesome),
    ARENA("Arena", Icons.Default.SportsKabaddi),
    ROSTER("Roster", Icons.Default.People),
    LEADERBOARD("Scores", Icons.Default.EmojiEvents),
    CONFIG("Config", Icons.Default.Tune)
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                WorldMobileApp()
            }
        }
    }
}

@Composable
fun WorldMobileApp() {
    val context = androidx.compose.ui.platform.LocalContext.current
    val leaderboardService = remember { LeaderboardService(context) }
    val engine = remember {
        GameEngine(
            p1Fighter = RosterData.fighters[0], // Xerxes
            cpuFighter = RosterData.fighters[1], // Tapio
            stage = StageData.stages[0], // Persepolis
            leaderboardService = leaderboardService
        )
    }

    var currentTab by remember { mutableStateOf(AppTab.CONSOLE) }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .testTag("world_mobile_root_scaffold"),
        bottomBar = {
            if (currentTab != AppTab.ARENA) {
                BentoBottomNav(
                    currentTab = currentTab,
                    onTabSelected = { currentTab = it }
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (currentTab) {
                AppTab.CONSOLE -> {
                    BentoConsoleScreen(
                        engine = engine,
                        onNavigateToArena = { currentTab = AppTab.ARENA },
                        onNavigateToRoster = { currentTab = AppTab.ROSTER },
                        onNavigateToLeaderboard = { currentTab = AppTab.LEADERBOARD },
                        onNavigateToConfig = { currentTab = AppTab.CONFIG },
                        onSelectFighter = { fighter ->
                            engine.p1Fighter = fighter
                            engine.resetMatch(fighter, engine.cpuFighter, engine.stage)
                        }
                    )
                }
                AppTab.ARENA -> {
                    ArenaScreen(
                        engine = engine,
                        onBackToConsole = { currentTab = AppTab.CONSOLE },
                        onSelectRoster = { currentTab = AppTab.ROSTER },
                        onNavigateToLeaderboard = { currentTab = AppTab.LEADERBOARD }
                    )
                }
                AppTab.ROSTER -> {
                    RosterScreen(
                        selectedP1 = engine.p1Fighter,
                        selectedCpu = engine.cpuFighter,
                        onSelectP1 = { fighter ->
                            engine.p1Fighter = fighter
                            engine.resetMatch(fighter, engine.cpuFighter, engine.stage)
                        },
                        onSelectCpu = { fighter ->
                            engine.cpuFighter = fighter
                            engine.resetMatch(engine.p1Fighter, fighter, engine.stage)
                        },
                        onBack = { currentTab = AppTab.CONSOLE },
                        onStartFight = {
                            engine.resetMatch(engine.p1Fighter, engine.cpuFighter, engine.stage)
                            currentTab = AppTab.ARENA
                        }
                    )
                }
                AppTab.LEADERBOARD -> {
                    LeaderboardScreen(
                        leaderboardService = leaderboardService,
                        onBack = { currentTab = AppTab.CONSOLE },
                        onStartFight = {
                            engine.resetMatch(engine.p1Fighter, engine.cpuFighter, engine.stage)
                            currentTab = AppTab.ARENA
                        }
                    )
                }
                AppTab.CONFIG -> {
                    ConfigScreen(
                        engine = engine,
                        onBack = { currentTab = AppTab.CONSOLE },
                        onApplyAndPlay = {
                            engine.resetMatch(engine.p1Fighter, engine.cpuFighter, engine.stage)
                            currentTab = AppTab.ARENA
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun BentoBottomNav(
    currentTab: AppTab,
    onTabSelected: (AppTab) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .height(64.dp),
        color = Color.White,
        tonalElevation = 4.dp,
        border = androidx.compose.foundation.BorderStroke(1.dp, BentoBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 8.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            AppTab.entries.forEach { tab ->
                val isSelected = currentTab == tab
                Column(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onTabSelected(tab) }
                        .padding(horizontal = 12.dp, vertical = 4.dp)
                        .testTag("nav_tab_${tab.name.lowercase()}"),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Box(
                        modifier = Modifier
                            .width(44.dp)
                            .height(26.dp)
                            .clip(RoundedCornerShape(13.dp))
                            .background(if (isSelected) BentoPrimaryContainer else Color.Transparent),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = tab.icon,
                            contentDescription = tab.label,
                            tint = if (isSelected) BentoPrimary else Color(0xFF64748B),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = tab.label,
                        fontSize = 10.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        color = if (isSelected) BentoPrimary else Color(0xFF64748B)
                    )
                }
            }
        }
    }
}
