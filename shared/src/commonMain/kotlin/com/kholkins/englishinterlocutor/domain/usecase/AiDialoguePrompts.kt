package com.kholkins.englishinterlocutor.domain.usecase

internal object AiDialoguePrompts {

    private const val FORMAT_INSTRUCTION =
        "Формат ответа: только один JSON-объект без markdown и без пояснений: " +
            """{"english": "фраза на английском языке", "russian": "перевод этой фразы на русский язык"}"""

    fun start(): String =
        "Ты - учитель английского. Выдай фразу для начала англоязычного диалога " +
            "на распространенную тему. $FORMAT_INSTRUCTION"

    fun followUp(userPhrase: String): String =
        "Ты - учитель английского. Выдай примерную короткую фразу для поддержки " +
            "англоязычного диалога после фразы - $userPhrase. Без предисловий. " +
            "Используй выдуманные сюжетные данные. $FORMAT_INSTRUCTION"
}
