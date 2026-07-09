package com.example.data.api

import android.content.Context
import android.util.Log
import com.google.firebase.FirebaseApp
import com.google.firebase.firestore.FirebaseFirestore
import com.example.data.model.Verb
import com.example.data.model.LinkingWord
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume

class FirebaseService(private val context: Context) {
    private var db: FirebaseFirestore? = null

    init {
        try {
            if (FirebaseApp.getApps(context).isEmpty()) {
                FirebaseApp.initializeApp(context)
            }
            db = FirebaseFirestore.getInstance()
            Log.d("FirebaseService", "Firebase Firestore initialized successfully.")
        } catch (e: Exception) {
            Log.e("FirebaseService", "Failed to initialize Firebase App: ${e.localizedMessage}")
        }
    }

    // Suspend function to fetch categories from Firestore
    suspend fun fetchCategories(): List<String> = suspendCancellableCoroutine { continuation ->
        val firestore = db
        if (firestore == null) {
            Log.w("FirebaseService", "Firestore is null, returning default categories.")
            continuation.resume(listOf("General", "Ingeniería de Software", "Medicina", "Derecho"))
            return@suspendCancellableCoroutine
        }

        firestore.collection("categories")
            .get()
            .addOnSuccessListener { snapshot ->
                if (snapshot == null || snapshot.isEmpty) {
                    continuation.resume(listOf("General", "Ingeniería de Software", "Medicina", "Derecho"))
                } else {
                    val categoriesList = mutableListOf<String>()
                    for (doc in snapshot.documents) {
                        val name = doc.getString("name") ?: doc.id
                        categoriesList.add(name)
                    }
                    continuation.resume(categoriesList.distinct())
                }
            }
            .addOnFailureListener { exception ->
                Log.w("FirebaseService", "Error getting categories from Firestore: ${exception.localizedMessage}. Using default ones.")
                continuation.resume(listOf("General", "Ingeniería de Software", "Medicina", "Derecho"))
            }
    }

    // Suspend function to fetch verbs
    suspend fun fetchVerbs(): List<Verb> = suspendCancellableCoroutine { continuation ->
        val firestore = db
        if (firestore == null) {
            Log.w("FirebaseService", "Firestore is null, returning empty list of verbs.")
            continuation.resume(emptyList())
            return@suspendCancellableCoroutine
        }

        firestore.collection("verbs")
            .get()
            .addOnSuccessListener { snapshot ->
                if (snapshot == null) {
                    continuation.resume(emptyList())
                    return@addOnSuccessListener
                }
                val list = mutableListOf<Verb>()
                for (doc in snapshot.documents) {
                    try {
                        val english = doc.getString("english") ?: ""
                        val present = doc.getString("present") ?: english
                        if (present.isEmpty()) continue

                        val past = doc.getString("past") ?: ""
                        val participle = doc.getString("participle") ?: ""
                        val spanish = doc.getString("spanish") ?: ""
                        val pronunciation = doc.getString("pronunciation") ?: ""
                        val type = doc.getString("type") ?: "regular"
                        val isIrregular = type.equals("irregular", ignoreCase = true) || doc.getBoolean("isIrregular") ?: false
                        val exampleEnglish = doc.getString("exampleEnglish") ?: doc.getString("example_english") ?: ""
                        val exampleSpanish = doc.getString("exampleSpanish") ?: doc.getString("example_spanish") ?: ""
                        val verbCat = doc.getString("category") ?: "General"

                        list.add(
                            Verb(
                                present = present,
                                past = past,
                                participle = participle,
                                spanish = spanish,
                                pronunciation = pronunciation,
                                isIrregular = isIrregular,
                                exampleEnglish = exampleEnglish,
                                exampleSpanish = exampleSpanish,
                                category = verbCat
                            )
                        )
                    } catch (e: Exception) {
                        Log.e("FirebaseService", "Error parsing verb document: ${e.localizedMessage}")
                    }
                }
                continuation.resume(list)
            }
            .addOnFailureListener { exception ->
                Log.w("FirebaseService", "Error getting verbs from Firestore: ${exception.localizedMessage}")
                continuation.resume(emptyList())
            }
    }

    // Suspend function to fetch linking words from Firestore
    suspend fun fetchLinkingWords(): List<LinkingWord> = suspendCancellableCoroutine { continuation ->
        val firestore = db
        if (firestore == null) {
            Log.w("FirebaseService", "fetchLinkingWords: Firestore is null, returning empty list.")
            continuation.resume(emptyList())
            return@suspendCancellableCoroutine
        }

        Log.d("FirebaseService", "fetchLinkingWords: Starting to fetch linking words from Firestore...")
        firestore.collection("linking_words")
            .get()
            .addOnSuccessListener { snapshot ->
                if (snapshot == null) {
                    Log.w("FirebaseService", "fetchLinkingWords: Snapshot is null.")
                    continuation.resume(emptyList())
                    return@addOnSuccessListener
                }
                val list = mutableListOf<LinkingWord>()
                for (doc in snapshot.documents) {
                    try {
                        val english = doc.getString("english") ?: ""
                        if (english.isEmpty()) continue

                        val spanish = doc.getString("spanish") ?: ""
                        val exampleEnglish = doc.getString("exampleEnglish") ?: doc.getString("example_english") ?: ""
                        val exampleSpanish = doc.getString("exampleSpanish") ?: doc.getString("example_spanish") ?: ""
                        val pronunciation = doc.getString("pronunciation") ?: ""
                        val type = doc.getString("type") ?: ""

                        list.add(
                            LinkingWord(
                                english = english,
                                spanish = spanish,
                                exampleEnglish = exampleEnglish,
                                exampleSpanish = exampleSpanish,
                                pronunciation = pronunciation,
                                type = type
                            )
                        )
                    } catch (e: Exception) {
                        Log.e("FirebaseService", "fetchLinkingWords: Error parsing document ${doc.id}: ${e.localizedMessage}")
                    }
                }
                Log.d("FirebaseService", "fetchLinkingWords: Successfully parsed ${list.size} linking words.")
                continuation.resume(list)
            }
            .addOnFailureListener { exception ->
                Log.e("FirebaseService", "fetchLinkingWords: Failed to fetch from Firestore: ${exception.localizedMessage}", exception)
                continuation.resume(emptyList())
            }
    }

}



