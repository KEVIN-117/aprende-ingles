package com.example.data.api

import com.example.BuildConfig
import com.example.data.model.Verb
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Query
import java.util.concurrent.TimeUnit

// --- Gemini API Models ---

@JsonClass(generateAdapter = true)
data class Part(val text: String)

@JsonClass(generateAdapter = true)
data class Content(val parts: List<Part>)

@JsonClass(generateAdapter = true)
data class ResponseFormat(val mimeType: String)

@JsonClass(generateAdapter = true)
data class GenerationConfig(
    val responseMimeType: String? = null,
    val temperature: Float? = null
)

@JsonClass(generateAdapter = true)
data class GenerateContentRequest(
    val contents: List<Content>,
    val generationConfig: GenerationConfig? = null,
    val systemInstruction: Content? = null
)

@JsonClass(generateAdapter = true)
data class Candidate(val content: Content)

@JsonClass(generateAdapter = true)
data class GenerateContentResponse(val candidates: List<Candidate>?)

// --- App Business Models for Parsing Gemini Output ---

@JsonClass(generateAdapter = true)
data class GeminiVerb(
    val present: String,
    val past: String,
    val participle: String,
    val spanish: String,
    val pronunciation: String,
    val isIrregular: Boolean,
    val exampleEnglish: String,
    val exampleSpanish: String
)

@JsonClass(generateAdapter = true)
data class GeminiDailyPackResponse(
    val verbs: List<GeminiVerb>
)

// --- Retrofit Interface ---

interface GeminiApiService {
    @POST("v1beta/models/gemini-3.5-flash:generateContent")
    suspend fun generateContent(
        @Query("key") apiKey: String,
        @Body request: GenerateContentRequest
    ): GenerateContentResponse
}

object GeminiRetrofitClient {
    private const val BASE_URL = "https://generativelanguage.googleapis.com/"

    private val moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(45, TimeUnit.SECONDS)
        .readTimeout(45, TimeUnit.SECONDS)
        .writeTimeout(45, TimeUnit.SECONDS)
        .build()

    val service: GeminiApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(GeminiApiService::class.java)
        }

    val moshiInstance: Moshi get() = moshi
}

class GeminiService {

    suspend fun generateDailyPack(occupationArea: String): List<Verb>? = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            // No valid API key configured yet
            return@withContext null
        }

        val prompt = """
            Generate a personalized English-Spanish learning pack of verbs for a user whose professional area is "$occupationArea".
            You MUST return exactly 5 verbs in a JSON format.
            
            Format requirements:
            1. Verbs: 5 English verbs (some regular, some irregular) that are useful or common in the "$occupationArea" area or in general. For each verb, provide:
               - present: infinitive form (e.g. "compile" or "solve" for Software)
               - past: past simple form (e.g. "compiled")
               - participle: past participle form (e.g. "compiled")
               - spanish: Spanish translation (e.g. "compilar")
               - pronunciation: phonetic spelling representation in Spanish-friendly English phonetics (e.g. "/kəmˈpaɪl/")
               - isIrregular: boolean indicating if it is irregular
               - exampleEnglish: an example sentence in English using this verb in the context of "$occupationArea"
               - exampleSpanish: the translation of that example sentence in Spanish

            Respond ONLY with a valid JSON object matching the following structure. Do NOT include markdown code blocks (such as ```json or ```). Just the raw JSON string.

            Structure:
            {
              "verbs": [
                {
                  "present": "compile",
                  "past": "compiled",
                  "participle": "compiled",
                  "spanish": "compilar",
                  "pronunciation": "/kəmˈpaɪl/",
                  "isIrregular": false,
                  "exampleEnglish": "You must compile the code before running it.",
                  "exampleSpanish": "Debes compilar el código antes de ejecutarlo."
                }
              ]
            }
        """.trimIndent()

        val systemInstructionText = "You are an expert bilingual English and Spanish language teacher. You always output valid raw JSON objects with no surrounding markdown or explanation text."

        val request = GenerateContentRequest(
            contents = listOf(Content(parts = listOf(Part(prompt)))),
            generationConfig = GenerationConfig(
                responseMimeType = "application/json",
                temperature = 0.5f
            ),
            systemInstruction = Content(parts = listOf(Part(systemInstructionText)))
        )

        try {
            val response = GeminiRetrofitClient.service.generateContent(apiKey, request)
            val jsonText = response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
            if (jsonText != null) {
                // Parse using Moshi
                val adapter = GeminiRetrofitClient.moshiInstance.adapter(GeminiDailyPackResponse::class.java)
                // Sanitise potential trailing or leading backticks just in case
                val cleanJson = jsonText.trim()
                    .removePrefix("```json")
                    .removePrefix("```")
                    .removeSuffix("```")
                    .trim()

                val result = adapter.fromJson(cleanJson)
                if (result != null) {
                    val verbs = result.verbs.map {
                        Verb(
                            present = it.present,
                            past = it.past,
                            participle = it.participle,
                            spanish = it.spanish,
                            pronunciation = it.pronunciation,
                            isIrregular = it.isIrregular,
                            exampleEnglish = it.exampleEnglish,
                            exampleSpanish = it.exampleSpanish,
                            category = occupationArea
                        )
                    }
                    return@withContext verbs
                }
            }
            null
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
}
