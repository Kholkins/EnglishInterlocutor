package com.kholkins.englishinterlocutor.domain.usecase

import com.kholkins.englishinterlocutor.core.domain.FlowUseCase
import com.kholkins.englishinterlocutor.domain.exception.NetworkException
import com.kholkins.englishinterlocutor.domain.model.AiState
import com.kholkins.englishinterlocutor.domain.repository.AiRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class AddAiDialogueUseCase(
    private val aiRepository: AiRepository,
): FlowUseCase<String, AiState>(){

    override suspend fun execute(params: String): Flow<AiState> {
        return aiRepository.sayAi(
            AiDialoguePrompts.followUp(params)
        ).map { result ->
            result.fold(
                onSuccess = { AiState.Success(it) },
                onFailure = { error ->
                    val userMessage = when (error) {
                        is NetworkException -> error.userMessage
                        else -> error.message ?: "Ошибка получения ответа"
                    }
                    AiState.Error(userMessage)
                }
            )
        }
    }
}