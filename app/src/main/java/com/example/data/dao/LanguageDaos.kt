package com.example.data.dao

import androidx.room.*
import com.example.data.model.Progress
import com.example.data.model.Verb
import com.example.data.model.LinkingWord
import kotlinx.coroutines.flow.Flow

@Dao
interface VerbDao {
    @Query("SELECT * FROM verbs")
    fun getAllVerbsFlow(): Flow<List<Verb>>

    @Query("SELECT * FROM verbs")
    suspend fun getAllVerbs(): List<Verb>

    @Query("SELECT * FROM verbs WHERE category = :category")
    suspend fun getVerbsByCategory(category: String): List<Verb>

    @Query("SELECT * FROM verbs WHERE present = :present")
    suspend fun getVerbByPresent(present: String): Verb?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVerbs(verbs: List<Verb>)

    @Query("SELECT COUNT(*) FROM verbs")
    suspend fun getCount(): Int
}

@Dao
interface ProgressDao {
    @Query("SELECT * FROM progress ORDER BY learnedDate DESC")
    fun getAllProgressFlow(): Flow<List<Progress>>

    @Query("SELECT * FROM progress WHERE learnedDate = :date")
    suspend fun getProgressForDate(date: String): List<Progress>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProgress(progress: Progress)

    @Query("SELECT COUNT(DISTINCT learnedDate) FROM progress WHERE isCorrect = 1")
    fun getActiveDaysCountFlow(): Flow<Int>

    @Query("SELECT COUNT(*) FROM progress WHERE isCorrect = 1")
    fun getTotalCorrectItemsFlow(): Flow<Int>
}

@Dao
interface LinkingWordDao {
    @Query("SELECT * FROM linking_words")
    suspend fun getAllLinkingWords(): List<LinkingWord>

    @Query("SELECT * FROM linking_words LIMIT :limit OFFSET :offset")
    suspend fun getLinkingWordsPage(limit: Int, offset: Int): List<LinkingWord>

    @Query("SELECT * FROM linking_words WHERE english LIKE '%' || :query || '%' OR spanish LIKE '%' || :query || '%' LIMIT :limit OFFSET :offset")
    suspend fun searchLinkingWordsPage(query: String, limit: Int, offset: Int): List<LinkingWord>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLinkingWords(linkingWords: List<LinkingWord>)

    @Query("SELECT COUNT(*) FROM linking_words")
    suspend fun getCount(): Int

    @Query("SELECT COUNT(*) FROM linking_words WHERE english LIKE '%' || :query || '%' OR spanish LIKE '%' || :query || '%'")
    suspend fun getSearchCount(query: String): Int
}


