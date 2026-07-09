package com.example.data.repository

import com.example.data.dao.ProgressDao
import com.example.data.dao.VerbDao
import com.example.data.dao.LinkingWordDao
import com.example.data.model.Progress
import com.example.data.model.Verb
import com.example.data.model.LinkingWord
import com.example.data.api.FirebaseService
import android.util.Log
import kotlinx.coroutines.flow.Flow
import java.util.*

class LanguageRepository(
    private val verbDao: VerbDao,
    private val progressDao: ProgressDao,
    private val linkingWordDao: LinkingWordDao,
    private val firebaseService: FirebaseService? = null
) {
    val allVerbsFlow: Flow<List<Verb>> = verbDao.getAllVerbsFlow()
    val allProgressFlow: Flow<List<Progress>> = progressDao.getAllProgressFlow()
    val activeDaysCountFlow: Flow<Int> = progressDao.getActiveDaysCountFlow()
    val totalCorrectItemsFlow: Flow<Int> = progressDao.getTotalCorrectItemsFlow()

    suspend fun syncFromFirebase(category: String) {
        val fService = firebaseService ?: return
        try {
            val remoteVerbs = fService.fetchVerbs()
            if (remoteVerbs.isNotEmpty()) {
                verbDao.insertVerbs(remoteVerbs)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    suspend fun getCachedDailyPack(category: String, date: Date = Date()): DailyPack {
        // Calculate date seed
        val calendar = Calendar.getInstance()
        calendar.time = date
        val year = calendar.get(Calendar.YEAR)
        val dayOfYear = calendar.get(Calendar.DAY_OF_YEAR)
        val seed = (year * 1000 + dayOfYear).toLong()

        // Get all verbs
        val allVerbs = verbDao.getAllVerbs()
        
        // Filter verbs by category, fallback to General if empty
        val verbsPool = allVerbs.filter { it.category.equals(category, ignoreCase = true) }
            .ifEmpty { allVerbs.filter { it.category.equals("General", ignoreCase = true) } }
            .ifEmpty { allVerbs } // absolute fallback

        // Select 5 verbs deterministically using the seed
        val selectedVerbs = if (verbsPool.isNotEmpty()) {
            val rand = Random(seed)
            val mutablePool = verbsPool.toMutableList()
            val list = mutableListOf<Verb>()
            for (i in 0 until minOf(3, mutablePool.size)) {
                val index = rand.nextInt(mutablePool.size)
                list.add(mutablePool.removeAt(index))
            }
            list
        } else {
            emptyList()
        }

        return DailyPack(verbs = selectedVerbs)
    }

    suspend fun getDailyPack(category: String, date: Date = Date()): DailyPack {
        // Attempt to sync the latest from Firestore
        syncFromFirebase(category)
        return getCachedDailyPack(category, date)
    }

    suspend fun insertVerbs(verbs: List<Verb>) = verbDao.insertVerbs(verbs)
    suspend fun insertProgress(progress: Progress) = progressDao.insertProgress(progress)

    suspend fun getProgressForDate(dateStr: String): List<Progress> {
        return progressDao.getProgressForDate(dateStr)
    }

    suspend fun syncLinkingWordsFromFirebase() {
        val fService = firebaseService ?: run {
            Log.w("LanguageRepository", "syncLinkingWordsFromFirebase: firebaseService is null.")
            return
        }
        try {
            Log.d("LanguageRepository", "syncLinkingWordsFromFirebase: Starting sync from Firebase...")
            val remoteWords = fService.fetchLinkingWords()
            Log.d("LanguageRepository", "syncLinkingWordsFromFirebase: Fetched ${remoteWords.size} words from Firebase.")
            if (remoteWords.isNotEmpty()) {
                linkingWordDao.insertLinkingWords(remoteWords)
                Log.d("LanguageRepository", "syncLinkingWordsFromFirebase: Successfully inserted ${remoteWords.size} words into Room.")
            } else {
                Log.w("LanguageRepository", "syncLinkingWordsFromFirebase: Fetched 0 words. Local database won't be updated.")
            }
        } catch (e: Exception) {
            Log.e("LanguageRepository", "syncLinkingWordsFromFirebase: Error syncing linking words", e)
        }
    }

    suspend fun getLinkingWordsPage(page: Int, pageSize: Int, searchQuery: String = ""): List<LinkingWord> {
        val offset = (page - 1) * pageSize
        return if (searchQuery.isBlank()) {
            linkingWordDao.getLinkingWordsPage(pageSize, offset)
        } else {
            linkingWordDao.searchLinkingWordsPage(searchQuery.trim(), pageSize, offset)
        }
    }

    suspend fun getLinkingWordsCount(searchQuery: String = ""): Int {
        return if (searchQuery.isBlank()) {
            linkingWordDao.getCount()
        } else {
            linkingWordDao.getSearchCount(searchQuery.trim())
        }
    }
}

data class DailyPack(
    val verbs: List<Verb>
)

