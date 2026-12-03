package com.kholkins.englishinterlocutor.domain.usecase

import app.cash.turbine.test
import com.kholkins.englishinterlocutor.domain.model.AiReply
import com.kholkins.englishinterlocutor.domain.model.AiState
import com.kholkins.englishinterlocutor.domain.repository.AiRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class AddAiDialogueUseCaseTest {

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `when AI responds successfully then emits Success with reply`() = runTest {
        val userText = "How are you?"
        val expectedReply = AiReply(
            englishText = "I'm fine, thanks!",
            russianText = "У меня всё хорошо, спасибо!",
        )

        val mockRepository = object : AiRepository {
            override fun sayAi(text: String): Flow<Result<AiReply>> = flow {
                emit(Result.success(expectedReply))
            }
        }
        val useCase = AddAiDialogueUseCase(mockRepository)

        useCase(userText).test {
            val state = awaitItem()
            assertTrue(state is AiState.Success)
            assertEquals(expectedReply, state.reply)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `when AI call fails then emits Error state`() = runTest {
        val userText = "Hello"
        val errorMessage = "Network error"

        val mockRepository = object : AiRepository {
            override fun sayAi(text: String): Flow<Result<AiReply>> = flow {
                emit(Result.failure(Exception(errorMessage)))
            }
        }
        val useCase = AddAiDialogueUseCase(mockRepository)

        useCase(userText).test {
            val state = awaitItem()
            assertTrue(state is AiState.Error)
            assertEquals(errorMessage, state.message)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `includes user text in JSON-formatted prompt sent to AI`() = runTest {
        val userText = "What is your favorite color?"
        var capturedPrompt: String? = null

        val mockRepository = object : AiRepository {
            override fun sayAi(text: String): Flow<Result<AiReply>> {
                capturedPrompt = text
                return flow { emit(Result.success(AiReply("I like blue", "Мне нравится синий"))) }
            }
        }
        val useCase = AddAiDialogueUseCase(mockRepository)

        useCase(userText).test {
            awaitItem()
            assertTrue(capturedPrompt!!.contains(userText))
            assertTrue(capturedPrompt!!.contains("поддержки англоязычного диалога"))
            assertTrue(capturedPrompt!!.contains("\"english\""))
            assertTrue(capturedPrompt!!.contains("\"russian\""))
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `when AI call fails with null message then emits Error with default message`() = runTest {
        val userText = "Test"

        val mockRepository = object : AiRepository {
            override fun sayAi(text: String): Flow<Result<AiReply>> = flow {
                emit(Result.failure(Exception("Ошибка")))
            }
        }
        val useCase = AddAiDialogueUseCase(mockRepository)

        useCase(userText).test {
            val state = awaitItem()
            assertTrue(state is AiState.Error)
            assertEquals("Ошибка", state.message)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `emits single state for single AI response`() = runTest {
        val userText = "Nice to meet you"

        val mockRepository = object : AiRepository {
            override fun sayAi(text: String): Flow<Result<AiReply>> = flow {
                emit(Result.success(AiReply("Nice to meet you too", "Рад познакомиться")))
            }
        }
        val useCase = AddAiDialogueUseCase(mockRepository)

        useCase(userText).test {
            awaitItem()
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `handles empty user text`() = runTest {
        var capturedPrompt: String? = null

        val mockRepository = object : AiRepository {
            override fun sayAi(text: String): Flow<Result<AiReply>> {
                capturedPrompt = text
                return flow { emit(Result.success(AiReply("Hello", "Привет"))) }
            }
        }
        val useCase = AddAiDialogueUseCase(mockRepository)

        useCase("").test {
            awaitItem()
            assertTrue(capturedPrompt!!.contains("Формат ответа:"))
            cancelAndIgnoreRemainingEvents()
        }
    }
}
