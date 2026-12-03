package com.kholkins.englishinterlocutor.domain.repository

import com.kholkins.englishinterlocutor.domain.model.AiReply
import kotlinx.coroutines.flow.Flow

interface AiRepository {
    fun sayAi(text: String): Flow<Result<AiReply>>
}