package com.sante.priceindex.data.repository

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import com.sante.priceindex.data.model.UserProfile
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await

class AuthRepository(
    private val auth: FirebaseAuth,
    private val firestore: FirebaseFirestore
) {
    val currentUserId: String?
        get() = auth.currentUser?.uid

    fun observeAuthState(): Flow<FirebaseUser?> = callbackFlow {
        val listener = FirebaseAuth.AuthStateListener { firebaseAuth ->
            trySend(firebaseAuth.currentUser)
        }
        auth.addAuthStateListener(listener)
        awaitClose { auth.removeAuthStateListener(listener) }
    }

    suspend fun login(email: String, password: String): Result<UserProfile> = runCatching {
        val result = auth.signInWithEmailAndPassword(email.trim(), password).await()
        val profile = getOrCreateProfile(
            uid = result.user.requireUid(),
            name = email.substringBefore("@"),
            email = email.trim(),
            businessName = "Local Market Stall",
            isGuest = false
        )
        touchLastLogin(profile.uid)
        profile
    }

    suspend fun signup(name: String, email: String, password: String, businessName: String): Result<UserProfile> = runCatching {
        val result = auth.createUserWithEmailAndPassword(email.trim(), password).await()
        val profile = UserProfile(
            uid = result.user.requireUid(),
            name = name.trim(),
            email = email.trim(),
            businessName = businessName.trim(),
            isGuest = false
        )
        saveProfile(profile)
        profile
    }

    suspend fun forgotPassword(email: String): Result<Unit> = runCatching {
        auth.sendPasswordResetEmail(email.trim()).await()
    }

    suspend fun guestLogin(): Result<UserProfile> = runCatching {
        val result = auth.signInAnonymously().await()
        getOrCreateProfile(
            uid = result.user.requireUid(),
            name = "Guest Vendor",
            email = "guest@sante.local",
            businessName = "Guest Stall",
            isGuest = true
        )
    }

    fun logout() = auth.signOut()

    suspend fun currentProfile(): Result<UserProfile?> = runCatching {
        val uid = auth.currentUser?.uid ?: return@runCatching null
        firestore.collection("users").document(uid).get().await().toObject(UserProfile::class.java)
    }

    private suspend fun getOrCreateProfile(
        uid: String,
        name: String,
        email: String,
        businessName: String,
        isGuest: Boolean
    ): UserProfile {
        val ref = firestore.collection("users").document(uid)
        val existing = ref.get().await().toObject(UserProfile::class.java)
        if (existing != null) return existing

        val profile = UserProfile(
            uid = uid,
            name = name.ifBlank { if (isGuest) "Guest Vendor" else email.substringBefore("@") },
            email = email,
            businessName = businessName.ifBlank { "Local Market Stall" },
            isGuest = isGuest
        )
        saveProfile(profile)
        return profile
    }

    private suspend fun saveProfile(profile: UserProfile) {
        firestore.collection("users")
            .document(profile.uid)
            .set(
                mapOf(
                    "uid" to profile.uid,
                    "name" to profile.name,
                    "email" to profile.email,
                    "businessName" to profile.businessName,
                    "isGuest" to profile.isGuest,
                    "createdAt" to profile.createdAt,
                    "updatedAt" to FieldValue.serverTimestamp(),
                    "lastLoginAt" to FieldValue.serverTimestamp()
                ),
                SetOptions.merge()
            )
            .await()
    }

    private suspend fun touchLastLogin(uid: String) {
        firestore.collection("users")
            .document(uid)
            .set(
                mapOf("lastLoginAt" to FieldValue.serverTimestamp()),
                SetOptions.merge()
            )
            .await()
    }

    private fun FirebaseUser?.requireUid(): String =
        this?.uid?.takeIf { it.isNotBlank() } ?: error("Firebase user session was not created")
}
