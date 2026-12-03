package com.kholkins.englishinterlocutor.data.repository

import com.kholkins.englishinterlocutor.data.api.BackendApi
import com.kholkins.englishinterlocutor.data.network.AiReplyParser
import com.kholkins.englishinterlocutor.domain.exception.NetworkException
import com.kholkins.englishinterlocutor.domain.exception.toNetworkException
import com.kholkins.englishinterlocutor.domain.model.AiReply
import com.kholkins.englishinterlocutor.domain.repository.AiRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

class AiRepositoryImpl(
    private val api: BackendApi,
    private val replyParser: AiReplyParser = AiReplyParser(),
) : AiRepository {

    override fun sayAi(text: String): Flow<Result<AiReply>> = flow {
        val result = api.aiChat(text)
        if (result.isSuccess) {
            val parsed = replyParser.parse(result.getOrNull().orEmpty())
            val reply = parsed.getOrNull()
            if (reply != null) {
                emit(Result.success(reply))
            } else {
                emit(
                    Result.failure(
                        NetworkException.AiResponseFormatException(parsed.exceptionOrNull()),
                    ),
                )
            }
        } else {
            val exception = result.exceptionOrNull()
            val networkException = exception?.toNetworkException()
                ?: NetworkException.AiResponseException(exception)
            emit(Result.failure(networkException))
        }
    }
}
