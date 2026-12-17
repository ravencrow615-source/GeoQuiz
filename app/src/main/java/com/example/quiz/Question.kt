package com.example.quiz

data class Question(
    val text: String,
    val options: List<String>,
    val correctIndex: Int
)

data class ActiveQuestion(
    val text: String,
    val options: List<String>,
    val correctIndex: Int
)

val geographyQuestions = listOf(
    Question("Какая самая длинная река в мире?", listOf("Амазонка", "Нил", "Янцзы", "Миссисипи"), 1),
    Question("Столица Австралии?", listOf("Сидней", "Мельбурн", "Канберра", "Перт"), 2),
    Question("Самая высокая гора мира?", listOf("К2", "Эверест", "Килиманджаро", "Эльбрус"), 1),
    Question("Какой океан самый большой?", listOf("Атлантический", "Индийский", "Северный Ледовитый", "Тихий"), 3),
    Question("В какой стране находится пустыня Атакама?", listOf("Перу", "Чили", "Аргентина", "Боливия"), 1)
)

fun Question.shuffled(): ActiveQuestion {
    val indexed = options.mapIndexed { index, s -> index to s }.shuffled()
    val newCorrect = indexed.indexOfFirst { it.first == correctIndex }
    return ActiveQuestion(text, indexed.map { it.second }, newCorrect)
}
