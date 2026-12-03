package com.kholkins.englishinterlocutor.domain.model

sealed interface AiState {
    data object Loading : AiState
    data class Success(val reply: AiReply) : AiState
    data class Error(val message: String) : AiState
}