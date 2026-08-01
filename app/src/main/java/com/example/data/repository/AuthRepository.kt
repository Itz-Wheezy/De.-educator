package com.example.data.repository

import android.content.Context
import android.util.Log
import com.example.data.local.EduDatabase
import com.example.data.models.EducationLevel
import com.example.data.models.UserProfileEntity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

class AuthRepository(private val context: Context) {
    private val db = EduDatabase.getDatabase(context)
    private val userProfileDao = db.userProfileDao()

    private val auth: FirebaseAuth? by lazy {
        try {
            FirebaseAuth.getInstance()
        } catch (e: Exception) {
            Log.w("AuthRepository", "FirebaseAuth not configured: ${e.message}")
            null
        }
    }

    private val firestore: FirebaseFirestore? by lazy {
        try {
            FirebaseFirestore.getInstance()
        } catch (e: Exception) {
            Log.w("AuthRepository", "FirebaseFirestore not configured: ${e.message}")
            null
        }
    }

    val userProfileFlow: Flow<UserProfileEntity?> = userProfileDao.getUserProfileFlow("local_user")

    suspend fun login(email: String, pass: String): Result<UserProfileEntity> = withContext(Dispatchers.IO) {
        try {
            var userId = "local_user"
            var name = email.substringBefore("@").replaceFirstChar { it.uppercase() }
            
            auth?.let { firebaseAuth ->
                try {
                    val authResult = firebaseAuth.signInWithEmailAndPassword(email, pass).await()
                    authResult.user?.let { user ->
                        userId = user.uid
                        name = user.displayName ?: name
                    }
                } catch (e: Exception) {
                    Log.w("AuthRepository", "Firebase Auth signin fallback: ${e.message}")
                }
            }

            // Check or insert profile
            var profile = userProfileDao.getUserProfile(userId)
            if (profile == null) {
                profile = UserProfileEntity(
                    uid = userId,
                    name = name,
                    email = email,
                    level = EducationLevel.SHS.code,
                    levelName = EducationLevel.SHS.displayName,
                    schoolName = "Prempeh College, Kumasi"
                )
                userProfileDao.insertOrUpdateProfile(profile)
            }
            
            // Sync with Firestore if possible
            syncProfileToFirestore(profile)

            Result.success(profile)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun signUp(
        name: String,
        email: String,
        pass: String,
        level: EducationLevel,
        schoolName: String
    ): Result<UserProfileEntity> = withContext(Dispatchers.IO) {
        try {
            var userId = "local_user"

            auth?.let { firebaseAuth ->
                try {
                    val authResult = firebaseAuth.createUserWithEmailAndPassword(email, pass).await()
                    authResult.user?.let { user ->
                        userId = user.uid
                    }
                } catch (e: Exception) {
                    Log.w("AuthRepository", "Firebase Auth signup fallback: ${e.message}")
                }
            }

            val newProfile = UserProfileEntity(
                uid = userId,
                name = name.ifBlank { "Ghanaian Student" },
                email = email,
                level = level.code,
                levelName = level.displayName,
                schoolName = schoolName.ifBlank { "Ghana Education Service" },
                streakDays = 1,
                totalStudyHours = 1.0f,
                quizzesCompleted = 0,
                averageScorePercent = 100
            )

            userProfileDao.insertOrUpdateProfile(newProfile)
            syncProfileToFirestore(newProfile)

            Result.success(newProfile)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun loginAsGuest(): UserProfileEntity = withContext(Dispatchers.IO) {
        var profile = userProfileDao.getUserProfile("local_user")
        if (profile == null) {
            profile = UserProfileEntity(
                uid = "local_user",
                name = "Kofi Mensah",
                email = "kofi.mensah@edumate.gh",
                level = EducationLevel.SHS.code,
                levelName = EducationLevel.SHS.displayName,
                schoolName = "Achimota Senior High, Accra",
                streakDays = 7,
                totalStudyHours = 18.5f,
                quizzesCompleted = 15,
                averageScorePercent = 92
            )
            userProfileDao.insertOrUpdateProfile(profile)
        }
        profile
    }

    suspend fun updateProfile(updatedProfile: UserProfileEntity) = withContext(Dispatchers.IO) {
        userProfileDao.insertOrUpdateProfile(updatedProfile)
        syncProfileToFirestore(updatedProfile)
    }

    private fun syncProfileToFirestore(profile: UserProfileEntity) {
        firestore?.let { db ->
            try {
                val dataMap = mapOf(
                    "uid" to profile.uid,
                    "name" to profile.name,
                    "email" to profile.email,
                    "level" to profile.level,
                    "levelName" to profile.levelName,
                    "schoolName" to profile.schoolName,
                    "streakDays" to profile.streakDays,
                    "totalStudyHours" to profile.totalStudyHours,
                    "updatedAt" to System.currentTimeMillis()
                )
                db.collection("users").document(profile.uid).set(dataMap)
            } catch (e: Exception) {
                Log.w("AuthRepository", "Firestore sync skipped: ${e.message}")
            }
        }
    }

    fun logout() {
        try {
            auth?.signOut()
        } catch (e: Exception) {
            Log.w("AuthRepository", "Signout error: ${e.message}")
        }
    }
}
