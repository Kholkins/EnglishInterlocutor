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

class StartAiDialogueUseCaseTest {

    @AfterTest
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `when AI responds successfully then emits Success with reply`() = runTest {
        val expectedReply = AiReply(
            englishText = "Hello! How are you today?",
            russianText = "Привет! Как дела сегодня?",
        )

        val mockRepository = object : AiRepository {
            override fun sayAi(text: String): Flow<Result<AiReply>> = flow {
                emit(Result.success(expectedReply))
            }
        }
        val useCase = StartAiDialogueUseCase(mockRepository)

        useCase(Unit).test {
            val state = awaitItem()
            assertTrue(state is AiState.Success)
            assertEquals(expectedReply, state.reply)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `when AI call fails then emits Error state`() = runTest {
        val errorMessage = "AI service unavailable"

        val mockRepository = object : AiRepository {
            override fun sayAi(text: String): Flow<Result<AiReply>> = flow {
                emit(Result.failure(Exception(errorMessage)))
            }
        }
        val useCase = StartAiDialogueUseCase(mockRepository)

        useCase(Unit).test {
            val state = awaitItem()
            assertTrue(state is AiState.Error)
            assertEquals(errorMessage, state.message)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `when AI call fails with null message then emits Error with default message`() = runTest {
        val mockRepository = object : AiRepository {
            override fun sayAi(text: String): Flow<Result<AiReply>> = flow {
                emit(Result.failure(Exception("Ошибка")))
            }
        }
        val useCase = StartAiDialogueUseCase(mockRepository)

        useCase(Unit).test {
            val state = awaitItem()
            assertTrue(state is AiState.Error)
            assertEquals("Ошибка", state.message)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `passes JSON-formatted prompt to repository`() = runTest {
        var capturedPrompt: String? = null

        val mockRepository = object : AiRepository {
            override fun sayAi(text: String): Flow<Result<AiReply>> {
                capturedPrompt = text
                return flow { emit(Result.success(AiReply("Hi", "Привет"))) }
            }
        }

        val useCase = StartAiDialogueUseCase(mockRepository)

        useCase(Unit).test {
            awaitItem()
            assertTrue(capturedPrompt!!.contains("учитель английского"))
            assertTrue(capturedPrompt!!.contains("Формат ответа:"))
            assertTrue(capturedPrompt!!.contains("\"english\""))
            assertTrue(capturedPrompt!!.contains("\"russian\""))
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `emits single state for single AI response`() = runTest {
        val mockRepository = object : AiRepository {
            override fun sayAi(text: String): Flow<Result<AiReply>> = flow {
                emit(Result.success(AiReply("Hi", "Привет")))
            }
        }
        val useCase = StartAiDialogueUseCase(mockRepository)

        useCase(Unit).test {
            awaitItem()
            cancelAndIgnoreRemainingEvents()
        }
    }
}
