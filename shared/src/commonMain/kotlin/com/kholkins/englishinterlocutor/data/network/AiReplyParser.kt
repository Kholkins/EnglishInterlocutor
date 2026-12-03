package com.kholkins.englishinterlocutor.data.network

import com.kholkins.englishinterlocutor.data.network.dto.AiReplyDto
import com.kholkins.englishinterlocutor.domain.model.AiReply
import kotlinx.serialization.json.Json

/**
 * Parses the AI teacher's textual response into a typed [AiReply].
 *
 * The model is asked to return a single JSON object, but it may still wrap it
 * in markdown fences or add surrounding prose. We extract the first JSON object
 * and validate that both fields are present and non-blank.
 */
class AiReplyParser(
    private val json: Json = Json {
        ignoreUnknownKeys = true
        isLenient = true
    },
) {

    fun parse(raw: String): Result<AiReply> = runCatching {
        val dto = json.decodeFromString<AiReplyDto>(extractJsonObject(raw))
        AiReply(
            englishText = dto.english.trim(),
            russianText = dto.russian.trim(),
        ).also { reply ->
            require(reply.englishText.isNotEmpty()) { "AI reply is missing english text" }
            require(reply.russianText.isNotEmpty()) { "AI reply is missing russian text" }
        }
    }

    private fun extractJsonObject(raw: String): String {
        val start = raw.indexOf('{')
        val end = raw.lastIndexOf('}')
        require(start >= 0 && end > start) { "AI response does not contain a JSON object" }
        return raw.substring(start, end + 1)
    }
}
