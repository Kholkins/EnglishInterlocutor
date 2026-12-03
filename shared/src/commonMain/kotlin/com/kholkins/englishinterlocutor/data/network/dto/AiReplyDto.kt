package com.kholkins.englishinterlocutor.data.network.dto

import kotlinx.serialization.Serializable

@Serializable
data class AiReplyDto(
    val english: String,
    val russian: String,
)
