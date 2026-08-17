package com.example.model

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.*

data class DesignConfig(
    val width: Float = 325f,
    val height: Float = 360f,
    val floorY: Float = 290f,
    val dprCap: Float = 2f
)

data class PhysicsConfig(
    val gravity: Float = 0.55f,
    val jumpVel: Float = -10f,
    val walkSpd: Float = 2.4f,
    val runSpd: Float = 5.0f,
    val friction: Float = 0.82f
)

data class CombatConfig(
    val playerReach: Float = 90f,
    val enemyReach: Float = 75f,
    val jabDmg: Int = 8,
    val punchDmg: Int = 14,
    val kickDmg: Int = 18,
    val crossDmg: Int = 16,
    val uppercutDmg: Int = 20,
    val roundhouseDmg: Int = 22,
    val headbuttDmg: Int = 26,
    val specialDmg: Int = 45,
    val comboWindowMs: Long = 420L,
    val attackLockMs: Long = 260L,
    val koPauseMs: Long = 2200L,
    val healOnWin: Int = 20,
    val superCooldownMs: Long = 6000L,
    val blockAbsorb: Float = 0.12f,
    val roundsToWin: Int = 2,
    val roundTime: Int = 99
)

enum class AttackType(val label: String, val damage: Int, val startupFrames: Int, val isSuper: Boolean = false) {
    JAB("Jab", 8, 3),
    PUNCH("Punch", 14, 6),
    KICK("Kick", 18, 6),
    CROSS("Cross", 16, 6),
    UPPERCUT("Uppercut", 20, 7),
    ROUNDHOUSE("Roundhouse", 22, 7),
    HEADBUTT("Headbutt", 26, 11),
    SPECIAL("Special Super", 45, 14, isSuper = true)
}

data class Fighter(
    val id: String,
    val name: String,
    val title: String,
    val origin: String,
    val style: String,
    val hp: Int,
    val atk: Int,
    val spd: Int,
    val def: Int,
    val color: Color,
    val special: String,
    val specialDescription: String,
    val bio: String
)

object RosterData {
    val fighters = listOf(
        Fighter(
            id = "persian",
            name = "XERXES",
            title = "Persian Warlord",
            origin = "Ancient Persia 480 BC",
            style = "Sword & Shield",
            hp = 110, atk = 85, spd = 75, def = 90,
            color = XerxesGold,
            special = "Solar Fury",
            specialDescription = "Channel radiant blazing sun energy into a devastating shield slam.",
            bio = "Legendary commander whose golden armor reflects celestial wrath across the arid sands."
        ),
        Fighter(
            id = "finnish",
            name = "TAPIO",
            title = "Crusader Knight",
            origin = "Finland 1250 AD",
            style = "Armored Brawler",
            hp = 120, atk = 90, spd = 65, def = 95,
            color = TapioBronze,
            special = "Iron Tempest",
            specialDescription = "Unleash an unyielding flurry of heavy iron-clad strikes.",
            bio = "A towering sentinel of northern steel, impervious to frigid cold and enemy steel alike."
        ),
        Fighter(
            id = "scottish",
            name = "ANGUS",
            title = "Highland Warrior",
            origin = "Scotland 1314 AD",
            style = "Kilt & Chain",
            hp = 115, atk = 88, spd = 70, def = 85,
            color = AngusGreen,
            special = "Thistle Storm",
            specialDescription = "Whirlwinds of thorny flail strikes that break through enemy guard.",
            bio = "Fierce clansman from the misty glens who fights with thunderous spirit and raw vigor."
        ),
        Fighter(
            id = "korean",
            name = "JOON",
            title = "Joseon Champion",
            origin = "Korea 1598 AD",
            style = "Boxing & Grapple",
            hp = 100, atk = 92, spd = 88, def = 75,
            color = JoonRoyalBlue,
            special = "Dragon Rush",
            specialDescription = "A lightning-quick five-hit combination finished with a rising dragon fist.",
            bio = "Master of royal martial arts renowned for precise footwork and explosive counter-attacks."
        ),
        Fighter(
            id = "kenyan",
            name = "OTIENO",
            title = "Maasai Warrior",
            origin = "Kenya 1880 AD",
            style = "Stick Fighting",
            hp = 105, atk = 87, spd = 92, def = 70,
            color = OtienoCrimson,
            special = "Savanna Strike",
            specialDescription = "High-velocity leaping strike powered by agile savanna hunting technique.",
            bio = "Incredible reflex warrior trained to leap high and strike before the opponent can react."
        ),
        Fighter(
            id = "wizard",
            name = "ALDRIC",
            title = "Battle Mage",
            origin = "Unknown Realm",
            style = "Arcane Combat",
            hp = 90, atk = 95, spd = 78, def = 72,
            color = AldricPurple,
            special = "Arcane Blast",
            specialDescription = "Summons mystic gravitational orbs that erupt in a luminous cosmic wave.",
            bio = "Mystic scholar who infuses ancient incantations directly into close-quarter hand-to-hand combat."
        ),
        Fighter(
            id = "egyptian",
            name = "SENEB",
            title = "Pharaoh's Champion",
            origin = "Egypt 1274 BC",
            style = "Khopesh Dueling",
            hp = 100, atk = 88, spd = 82, def = 80,
            color = SenebSand,
            special = "Sand Vortex",
            specialDescription = "Whips up a blinding sand whirlwind that pulls the foe in for a double slash.",
            bio = "Elite guardian of the sacred temples possessing unmatched khopesh curved blade mastery."
        ),
        Fighter(
            id = "rogue",
            name = "KADE",
            title = "Time Rogue",
            origin = "Unknown 1942 AD",
            style = "Street Fighting",
            hp = 95, atk = 90, spd = 90, def = 72,
            color = KadeRuby,
            special = "Rogue Strike",
            specialDescription = "Disappears into temporal shadows and reappears with a punishing knockout hook.",
            bio = "A temporally displaced brawler utilizing dirty street tactics and uncanny spacetime timing."
        ),
        Fighter(
            id = "ogre",
            name = "GORM",
            title = "Orc Berserker",
            origin = "Dark Realm",
            style = "Axe Berserker",
            hp = 140, atk = 98, spd = 55, def = 100,
            color = GormMoss,
            special = "Battlecry",
            specialDescription = "A ground-shaking roar followed by an earth-shattering overhead smash.",
            bio = "Massive juggernaut of pure brute force whose strikes crack the arena floor beneath him."
        ),
        Fighter(
            id = "brazilian",
            name = "RENZO",
            title = "MMA Champion",
            origin = "Brazil 2024 AD",
            style = "BJJ & Muay Thai",
            hp = 105, atk = 90, spd = 85, def = 80,
            color = RenzoEmerald,
            special = "Ground & Pound",
            specialDescription = "Double-leg takedown transitioning into rapid-fire clinch elbows and knees.",
            bio = "Modern combat sporting prodigy combining ruthless Muay Thai striking with submission dominance."
        )
    )

    fun getFighter(id: String): Fighter =
        fighters.find { it.id == id } ?: fighters.first()
}

data class Stage(
    val id: String,
    val name: String,
    val location: String,
    val skyColorTop: Color,
    val skyColorBottom: Color,
    val floorColor: Color,
    val accentColor: Color,
    val description: String
)

object StageData {
    val stages = listOf(
        Stage(
            id = "stage1",
            name = "Persepolis Palace",
            location = "Ancient Persia",
            skyColorTop = Color(0xFF3B1E08),
            skyColorBottom = Color(0xFFC47A1E),
            floorColor = Color(0xFF4A341E),
            accentColor = Color(0xFFFFD700),
            description = "Grand golden pillars under a twilight desert dusk."
        ),
        Stage(
            id = "stage2",
            name = "Nordic Fjord",
            location = "Finland",
            skyColorTop = Color(0xFF0B192C),
            skyColorBottom = Color(0xFF387478),
            floorColor = Color(0xFF243642),
            accentColor = Color(0xFF68D2E8),
            description = "Glacial cliffs bathed in emerald aurora borealis."
        ),
        Stage(
            id = "stage3",
            name = "Highland Crags",
            location = "Scotland",
            skyColorTop = Color(0xFF1E2A1E),
            skyColorBottom = Color(0xFF4A5D4E),
            floorColor = Color(0xFF2D372E),
            accentColor = Color(0xFF86A789),
            description = "Misty Scottish highlands surrounded by ancient standing stones."
        ),
        Stage(
            id = "stage4",
            name = "Joseon Imperial Gate",
            location = "Korea",
            skyColorTop = Color(0xFF0F1A30),
            skyColorBottom = Color(0xFF344C64),
            floorColor = Color(0xFF1B2430),
            accentColor = Color(0xFF577BC1),
            description = "Ornate royal palace pavilion under a full moonlit sky."
        ),
        Stage(
            id = "stage5",
            name = "Serengeti Savanna",
            location = "Kenya",
            skyColorTop = Color(0xFF5C1D06),
            skyColorBottom = Color(0xFFD9534F),
            floorColor = Color(0xFF3E2723),
            accentColor = Color(0xFFFF9800),
            description = "Fiery sunset glowing over acacia silhouettes and open plains."
        ),
        Stage(
            id = "stage6",
            name = "Astral Sanctuary",
            location = "Arcane Realm",
            skyColorTop = Color(0xFF190033),
            skyColorBottom = Color(0xFF4D0066),
            floorColor = Color(0xFF240046),
            accentColor = Color(0xFFB5179E),
            description = "Floating mystic runes and celestial stardust rings."
        ),
        Stage(
            id = "stage7",
            name = "Temple of Ra",
            location = "Egypt",
            skyColorTop = Color(0xFF4A3B18),
            skyColorBottom = Color(0xFFD4A373),
            floorColor = Color(0xFF582F0E),
            accentColor = Color(0xFFE9D8A6),
            description = "Monumental stone hieroglyphs glowing in desert heat."
        ),
        Stage(
            id = "stage8",
            name = "Metropolis 1942",
            location = "Neon Noir",
            skyColorTop = Color(0xFF0D0D1A),
            skyColorBottom = Color(0xFF281C38),
            floorColor = Color(0xFF151520),
            accentColor = Color(0xFFFF0055),
            description = "Rain-slicked alleyways lit by vintage neon signage."
        ),
        Stage(
            id = "stage9",
            name = "Molten Chasm",
            location = "Dark Realm",
            skyColorTop = Color(0xFF2B0000),
            skyColorBottom = Color(0xFF6B1A00),
            floorColor = Color(0xFF1F0C07),
            accentColor = Color(0xFFFF4500),
            description = "Lava flows bubbling beneath craggy obsidian platforms."
        )
    )
}
