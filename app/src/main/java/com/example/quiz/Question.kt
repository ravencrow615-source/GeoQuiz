package com.example.quiz

data class Question(
    val text: String,
    val options: List<String>,
    val correctIndex: Int
)

val geographyQuestions = listOf(
    Question(
        text = "Какая самая длинная река в мире?",
        options = listOf("Амазонка", "Нил", "Янцзы", "Миссисипи"),
        correctIndex = 1
    ),
    Question(
        text = "Столица Австралии?",
        options = listOf("Сидней", "Мельбурн", "Канберра", "Перт"),
        correctIndex = 2
    ),
    Question(
        text = "Самая высокая гора мира?",
        options = listOf("К2", "Эверест", "Килиманджаро", "Эльбрус"),
        correctIndex = 1
    ),
    Question(
        text = "Какой океан самый большой?",
        options = listOf("Атлантический", "Индийский", "Северный Ледовитый", "Тихий"),
        correctIndex = 3
    ),
    Question(
        text = "В какой стране находится пустыня Атакама?",
        options = listOf("Перу", "Чили", "Аргентина", "Боливия"),
        correctIndex = 1
    )
)
