package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "verbs")
data class Verb(
    @PrimaryKey val present: String,
    val past: String = "",
    val participle: String = "",
    val spanish: String,
    val pronunciation: String,
    val isIrregular: Boolean = false,
    val exampleEnglish: String,
    val exampleSpanish: String,
    val category: String = "General" // Verbs can also be tagged by area or General
)

@Entity(tableName = "progress")
data class Progress(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val itemId: String,
    val itemType: String, // "verb" or "word"
    val learnedDate: String, // "yyyy-MM-dd"
    val isCorrect: Boolean,
    val rating: Int = 1 // Support review spacing/repetition if needed
)

@Entity(tableName = "linking_words")
data class LinkingWord(
    @PrimaryKey val english: String,
    val spanish: String,
    val exampleEnglish: String,
    val exampleSpanish: String,
    val pronunciation: String,
    val type: String
)


