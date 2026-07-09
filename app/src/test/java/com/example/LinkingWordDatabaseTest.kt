package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.database.AppDatabase
import com.example.data.model.LinkingWord
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class LinkingWordDatabaseTest {

    private lateinit var db: AppDatabase

    @Before
    fun createDb() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
    }

    @After
    fun closeDb() {
        db.close()
    }

    @Test
    fun writeAndReadLinkingWord() = runBlocking {
        val word = LinkingWord(
            english = "however",
            spanish = "sin embargo",
            exampleEnglish = "I like tea; however, I prefer coffee.",
            exampleSpanish = "Me gusta el té; sin embargo, prefiero el café.",
            pronunciation = "/haʊˈɛvər/",
            type = "contrast"
        )
        
        val dao = db.linkingWordDao()
        dao.insertLinkingWords(listOf(word))
        
        val allWords = dao.getAllLinkingWords()
        assertEquals(1, allWords.size)
        assertEquals("however", allWords[0].english)
        assertEquals("sin embargo", allWords[0].spanish)
        assertEquals("contrast", allWords[0].type)
        
        // Test pagination
        val page = dao.getLinkingWordsPage(10, 0)
        assertEquals(1, page.size)
        
        // Test search
        val searchResult = dao.searchLinkingWordsPage("embargo", 10, 0)
        assertEquals(1, searchResult.size)
        
        val searchCount = dao.getSearchCount("embargo")
        assertEquals(1, searchCount)
    }
}
