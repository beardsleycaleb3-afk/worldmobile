package com.example.game

import android.content.Context
import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.credentials.CredentialManager
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialException
import com.example.model.LeaderboardEntry
import com.example.model.LeaderboardSortBy
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.Query
import kotlinx.coroutines.*
import java.util.UUID

/**
 * Service to manage persistent user leaderboard, stats (win streaks, fight victories, high scores)
 * synchronized with Firebase Firestore and Google Sign-In via Credential Manager.
 */
class LeaderboardService(
    private val context: Context
) {
    private val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    private val prefs = context.getSharedPreferences("world_mobile_leaderboard", Context.MODE_PRIVATE)

    // Observable states
    var entries by mutableStateOf<List<LeaderboardEntry>>(emptyList())
    var isLoading by mutableStateOf(false)
    var syncError by mutableStateOf<String?>(null)
    var currentSort by mutableStateOf(LeaderboardSortBy.SCORE)

    // Current User Profile & Stats
    var currentUserId by mutableStateOf(getStoredUserId())
    var currentUserDisplayName by mutableStateOf(prefs.getString("user_name", "Warrior #$userShortId") ?: "Warrior")
    var currentUserEmail by mutableStateOf(prefs.getString("user_email", null))
    var currentUserPhotoUrl by mutableStateOf(prefs.getString("user_photo", null))
    var isSignedInWithGoogle by mutableStateOf(prefs.getBoolean("signed_in_google", false))

    // Local cached stats
    var localHighScore by mutableIntStateOf(prefs.getInt("local_high_score", 0))
    var localCurrentWinStreak by mutableIntStateOf(prefs.getInt("local_win_streak", 0))
    var localBestWinStreak by mutableIntStateOf(prefs.getInt("local_best_win_streak", 0))
    var localTotalVictories by mutableIntStateOf(prefs.getInt("local_total_victories", 0))
    var localTotalFights by mutableIntStateOf(prefs.getInt("local_total_fights", 0))
    var localHighestTier by mutableIntStateOf(prefs.getInt("local_highest_tier", 1))

    private var snapshotListener: ListenerRegistration? = null

    private val userShortId: String
        get() = currentUserId.takeLast(4)

    init {
        // Load initial local profile
        loadLocalEntry()
        startRealtimeLeaderboardListener()
    }

    private fun getStoredUserId(): String {
        var id = prefs.getString("user_id", null)
        if (id == null) {
            id = "user_" + UUID.randomUUID().toString().replace("-", "").take(12)
            prefs.edit().putString("user_id", id).apply()
        }
        return id
    }

    private fun loadLocalEntry() {
        val myEntry = LeaderboardEntry(
            userId = currentUserId,
            displayName = currentUserDisplayName,
            photoUrl = currentUserPhotoUrl,
            fighterName = prefs.getString("favorite_fighter", "Xerxes") ?: "Xerxes",
            highScore = localHighScore,
            currentWinStreak = localCurrentWinStreak,
            bestWinStreak = localBestWinStreak,
            totalVictories = localTotalVictories,
            totalFights = localTotalFights,
            highestCampaignTier = localHighestTier,
            lastUpdated = System.currentTimeMillis()
        )
        // If entries list is empty, initialize with self
        if (entries.isEmpty()) {
            entries = listOf(myEntry)
        }
    }

    /**
     * Start listening to realtime leaderboard updates in Firestore with fallback.
     */
    fun startRealtimeLeaderboardListener() {
        isLoading = true
        syncError = null

        try {
            val firestore = FirebaseFirestore.getInstance()
            val queryField = when (currentSort) {
                LeaderboardSortBy.SCORE -> "highScore"
                LeaderboardSortBy.WIN_STREAK -> "bestWinStreak"
                LeaderboardSortBy.VICTORIES -> "totalVictories"
            }

            snapshotListener?.remove()
            snapshotListener = firestore.collection("leaderboard")
                .orderBy(queryField, Query.Direction.DESCENDING)
                .limit(50)
                .addSnapshotListener { snapshot, error ->
                    isLoading = false
                    if (error != null) {
                        Log.w("LeaderboardService", "Firestore listen error: ${error.message}")
                        syncError = "Offline mode - showing local data"
                        ensureSelfInEntries()
                        return@addSnapshotListener
                    }

                    if (snapshot != null && !snapshot.isEmpty) {
                        val list = snapshot.documents.mapNotNull { doc ->
                            doc.data?.let { LeaderboardEntry.fromMap(doc.id, it) }
                        }
                        entries = list
                        ensureSelfInEntries()
                        syncError = null
                    } else {
                        ensureSelfInEntries()
                    }
                }
        } catch (e: Exception) {
            isLoading = false
            syncError = "Offline cache active"
            Log.w("LeaderboardService", "Failed to start Firestore listener: ${e.message}")
            ensureSelfInEntries()
        }
    }

    private fun ensureSelfInEntries() {
        val existing = entries.find { it.userId == currentUserId }
        if (existing == null) {
            val myEntry = LeaderboardEntry(
                userId = currentUserId,
                displayName = currentUserDisplayName,
                photoUrl = currentUserPhotoUrl,
                fighterName = prefs.getString("favorite_fighter", "Xerxes") ?: "Xerxes",
                highScore = localHighScore,
                currentWinStreak = localCurrentWinStreak,
                bestWinStreak = localBestWinStreak,
                totalVictories = localTotalVictories,
                totalFights = localTotalFights,
                highestCampaignTier = localHighestTier
            )
            entries = (entries + myEntry).sortedByDescending {
                when (currentSort) {
                    LeaderboardSortBy.SCORE -> it.highScore
                    LeaderboardSortBy.WIN_STREAK -> it.bestWinStreak
                    LeaderboardSortBy.VICTORIES -> it.totalVictories
                }
            }
        }
    }

    fun setSortBy(sort: LeaderboardSortBy) {
        if (currentSort != sort) {
            currentSort = sort
            startRealtimeLeaderboardListener()
        }
    }

    /**
     * Record a fight outcome (victory or loss) and sync to Firestore.
     */
    fun recordFightResult(
        isVictory: Boolean,
        scoreDelta: Int,
        matchScore: Int,
        fighterName: String,
        campaignTier: Int
    ) {
        localTotalFights++
        if (isVictory) {
            localTotalVictories++
            localCurrentWinStreak++
            if (localCurrentWinStreak > localBestWinStreak) {
                localBestWinStreak = localCurrentWinStreak
            }
        } else {
            localCurrentWinStreak = 0
        }

        if (matchScore > localHighScore) {
            localHighScore = matchScore
        }
        if (campaignTier > localHighestTier) {
            localHighestTier = campaignTier
        }

        // Save locally
        prefs.edit()
            .putInt("local_total_fights", localTotalFights)
            .putInt("local_total_victories", localTotalVictories)
            .putInt("local_win_streak", localCurrentWinStreak)
            .putInt("local_best_win_streak", localBestWinStreak)
            .putInt("local_high_score", localHighScore)
            .putInt("local_highest_tier", localHighestTier)
            .putString("favorite_fighter", fighterName)
            .apply()

        val updatedEntry = LeaderboardEntry(
            userId = currentUserId,
            displayName = currentUserDisplayName,
            photoUrl = currentUserPhotoUrl,
            fighterName = fighterName,
            highScore = localHighScore,
            currentWinStreak = localCurrentWinStreak,
            bestWinStreak = localBestWinStreak,
            totalVictories = localTotalVictories,
            totalFights = localTotalFights,
            highestCampaignTier = localHighestTier,
            lastUpdated = System.currentTimeMillis()
        )

        // Optimistically update local list
        entries = (entries.filter { it.userId != currentUserId } + updatedEntry).sortedByDescending {
            when (currentSort) {
                LeaderboardSortBy.SCORE -> it.highScore
                LeaderboardSortBy.WIN_STREAK -> it.bestWinStreak
                LeaderboardSortBy.VICTORIES -> it.totalVictories
            }
        }

        // Push to Firestore
        scope.launch {
            try {
                FirebaseFirestore.getInstance()
                    .collection("leaderboard")
                    .document(currentUserId)
                    .set(updatedEntry.toMap())
                    .addOnSuccessListener {
                        Log.d("LeaderboardService", "Leaderboard stats updated in Firestore")
                    }
                    .addOnFailureListener { e ->
                        Log.w("LeaderboardService", "Firestore update failed: ${e.message}")
                    }
            } catch (e: Exception) {
                Log.w("LeaderboardService", "Error syncing with Firestore: ${e.message}")
            }
        }
    }

    /**
     * Update user custom alias / fighter nickname.
     */
    fun updateDisplayName(newName: String) {
        val trimmed = newName.trim().take(20)
        if (trimmed.isNotEmpty()) {
            currentUserDisplayName = trimmed
            prefs.edit().putString("user_name", trimmed).apply()
            recordFightResult(
                isVictory = false,
                scoreDelta = 0,
                matchScore = localHighScore,
                fighterName = prefs.getString("favorite_fighter", "Xerxes") ?: "Xerxes",
                campaignTier = localHighestTier
            )
        }
    }

    /**
     * Google Sign-In using Jetpack Credential Manager.
     */
    suspend fun signInWithGoogle(context: Context, serverClientId: String = ""): Result<String> = withContext(Dispatchers.IO) {
        try {
            val credentialManager = CredentialManager.create(context)
            val googleIdOption = GetGoogleIdOption.Builder()
                .setFilterByAuthorizedAccounts(false)
                .setAutoSelectEnabled(false)
                .apply {
                    if (serverClientId.isNotEmpty()) {
                        setServerClientId(serverClientId)
                    }
                }
                .build()

            val request = GetCredentialRequest.Builder()
                .addCredentialOption(googleIdOption)
                .build()

            val result = credentialManager.getCredential(context, request)
            val credential = result.credential

            if (credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                val googleIdToken = GoogleIdTokenCredential.createFrom(credential.data)
                val idToken = googleIdToken.idToken
                val email = googleIdToken.id
                val name = googleIdToken.displayName ?: email.substringBefore("@")
                val photo = googleIdToken.profilePictureUri?.toString()

                currentUserDisplayName = name
                currentUserEmail = email
                currentUserPhotoUrl = photo
                isSignedInWithGoogle = true
                currentUserId = "uid_" + email.hashCode().toString().replace("-", "n")

                prefs.edit()
                    .putString("user_id", currentUserId)
                    .putString("user_name", name)
                    .putString("user_email", email)
                    .putString("user_photo", photo)
                    .putBoolean("signed_in_google", true)
                    .apply()

                // Authenticate with Firebase if token is available
                try {
                    val authCredential = GoogleAuthProvider.getCredential(idToken, null)
                    FirebaseAuth.getInstance().signInWithCredential(authCredential)
                } catch (e: Exception) {
                    Log.w("LeaderboardService", "Firebase auth credential sign in error: ${e.message}")
                }

                // Sync new profile to Firestore
                recordFightResult(
                    isVictory = false,
                    scoreDelta = 0,
                    matchScore = localHighScore,
                    fighterName = prefs.getString("favorite_fighter", "Xerxes") ?: "Xerxes",
                    campaignTier = localHighestTier
                )

                Result.success(name)
            } else {
                Result.failure(Exception("Unknown credential format received"))
            }
        } catch (e: GetCredentialException) {
            Log.w("LeaderboardService", "Credential Manager exception: ${e.message}")
            Result.failure(e)
        } catch (e: Exception) {
            Log.w("LeaderboardService", "Sign In exception: ${e.message}")
            Result.failure(e)
        }
    }

    fun signOut() {
        try {
            FirebaseAuth.getInstance().signOut()
        } catch (e: Exception) {
            // Ignored
        }
        isSignedInWithGoogle = false
        currentUserEmail = null
        currentUserPhotoUrl = null
        prefs.edit()
            .putBoolean("signed_in_google", false)
            .remove("user_email")
            .remove("user_photo")
            .apply()
    }

    fun getPlayerRank(): Int {
        val index = entries.indexOfFirst { it.userId == currentUserId }
        return if (index >= 0) index + 1 else entries.size + 1
    }
}
