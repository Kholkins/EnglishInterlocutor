package com.kholkins.englishinterlocutor.data.network

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class AiReplyParserTest {

    private val parser = AiReplyParser()

    @Test
    fun `parses plain json`() {
        val reply = parser.parse("""{"english": "Hello", "russian": "Привет"}""").getOrThrow()

        assertEquals("Hello", reply.englishText)
        assertEquals("Привет", reply.russianText)
    }

    @Test
    fun `parses json wrapped in markdown fence`() {
        val raw = """
            ```json
            {"english": "Hello", "russian": "Привет"}
            ```
        """.trimIndent()

        val reply = parser.parse(raw).getOrThrow()

        assertEquals("Hello", reply.englishText)
        assertEquals("Привет", reply.russianText)
    }

    @Test
    fun `parses json surrounded by prose`() {
        val raw = """Вот фраза: {"english": "Hello", "russian": "Привет"} — готово."""

        val reply = parser.parse(raw).getOrThrow()

        assertEquals("Hello", reply.englishText)
        assertEquals("Привет", reply.russianText)
    }

    @Test
    fun `trims whitespace around values`() {
        val reply = parser.parse("""{"english": "  Hello  ", "russian": "  Привет  "}""").getOrThrow()

        assertEquals("Hello", reply.englishText)
        assertEquals("Привет", reply.russianText)
    }

    @Test
    fun `ignores unknown json keys`() {
        val reply = parser.parse(
            """{"english": "Hello", "russian": "Привет", "confidence": 0.9}""",
        ).getOrThrow()

        assertEquals("Hello", reply.englishText)
        assertEquals("Привет", reply.russianText)
    }

    @Test
    fun `fails when required key is missing`() {
        val result = parser.parse("""{"english": "Hello"}""")

        assertTrue(result.isFailure)
    }

    @Test
    fun `fails when a value is blank`() {
        val result = parser.parse("""{"english": " ", "russian": "Привет"}""")

        assertTrue(result.isFailure)
    }

    @Test
    fun `fails when response has no json object`() {
        val result = parser.parse("Hello|Привет")

        assertTrue(result.isFailure)
    }
}
