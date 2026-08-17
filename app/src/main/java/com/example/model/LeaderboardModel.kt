package com.example.model

/**
 * Filter sorting criteria for the global Leaderboard.
 */
enum class LeaderboardSortBy(val label: String) {
    SCORE("High Score"),
    WIN_STREAK("Win Streak"),
    VICTORIES("Victories")
}

/**
 * Representation of a player's entry in the Firestore leaderboard.
 */
data class LeaderboardEntry(
    val userId: String = "",
    val displayName: String = "Fighter",
    val photoUrl: String? = null,
    val fighterName: String = "Xerxes",
    val highScore: Int = 0,
    val currentWinStreak: Int = 0,
    val bestWinStreak: Int = 0,
    val totalVictories: Int = 0,
    val totalFights: Int = 0,
    val highestCampaignTier: Int = 1,
    val lastUpdated: Long = System.currentTimeMillis()
) {
    fun toMap(): Map<String, Any?> {
        return mapOf(
            "userId" to userId,
            "displayName" to displayName,
            "photoUrl" to photoUrl,
            "fighterName" to fighterName,
            "highScore" to highScore,
            "currentWinStreak" to currentWinStreak,
            "bestWinStreak" to bestWinStreak,
            "totalVictories" to totalVictories,
            "totalFights" to totalFights,
            "highestCampaignTier" to highestCampaignTier,
            "lastUpdated" to lastUpdated
        )
    }

    companion object {
        fun fromMap(id: String, map: Map<String, Any?>): LeaderboardEntry {
            return LeaderboardEntry(
                userId = map["userId"] as? String ?: id,
                displayName = map["displayName"] as? String ?: "Warrior",
                photoUrl = map["photoUrl"] as? String,
                fighterName = map["fighterName"] as? String ?: "Xerxes",
                highScore = (map["highScore"] as? Number)?.toInt() ?: 0,
                currentWinStreak = (map["currentWinStreak"] as? Number)?.toInt() ?: 0,
                bestWinStreak = (map["bestWinStreak"] as? Number)?.toInt() ?: 0,
                totalVictories = (map["totalVictories"] as? Number)?.toInt() ?: 0,
                totalFights = (map["totalFights"] as? Number)?.toInt() ?: 0,
                highestCampaignTier = (map["highestCampaignTier"] as? Number)?.toInt() ?: 1,
                lastUpdated = (map["lastUpdated"] as? Number)?.toLong() ?: System.currentTimeMillis()
            )
        }
    }
}
