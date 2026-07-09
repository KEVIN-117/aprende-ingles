package com.example.data.api

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test

class GeminiServiceTest {

    @Test
    fun testJsonParsing() {
        val jsonText = """
        {
          "verbs": [
            {
              "present": "compile",
              "past": "compiled",
              "participle": "compiled",
              "spanish": "compilar",
              "pronunciation": "/kəm'paɪl/",
              "isIrregular": false,
              "exampleEnglish": "You must compile the code before running it.",
              "exampleSpanish": "Debes compilar el código antes de ejecutarlo."
            }
          ]
        }
        """.trimIndent()

        val adapter = GeminiRetrofitClient.moshiInstance.adapter(GeminiDailyPackResponse::class.java)
        val result = adapter.fromJson(jsonText)
        assertNotNull(result)
        assertEquals(1, result!!.verbs.size)
        
        val verb = result.verbs[0]
        assertEquals("compile", verb.present)
        assertEquals("compiled", verb.past)
        assertEquals("compiled", verb.participle)
        assertEquals("compilar", verb.spanish)
        assertEquals("/kəm'paɪl/", verb.pronunciation)
        assertEquals(false, verb.isIrregular)
        assertEquals("You must compile the code before running it.", verb.exampleEnglish)
        assertEquals("Debes compilar el código antes de ejecutarlo.", verb.exampleSpanish)
    }
}
