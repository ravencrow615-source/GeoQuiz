package com.example.quiz

import kotlin.random.Random

data class Question(
    val country: String,
    val text: String,
    val options: List<String>,
    val correctIndex: Int,
    val bonus: Bonus = Bonus.NONE
)

enum class Bonus { NONE, PLUS_HINT, MINUS_HINT }

// Пока 20 стран для теста (потом расширим до 195)
val geographyQuestions = listOf(
    Question("Россия", "Какая самая длинная река в России?", listOf("Волга", "Обь", "Лена", "Енисей"), 0, Bonus.NONE),
    Question("Норвегия", "Какая страна известна своими фьордами?", listOf("Швеция", "Норвегия", "Дания", "Финляндия"), 1, Bonus.PLUS_HINT),
    Question("Швеция", "Столица Швеции?", listOf("Осло", "Хельсинки", "Стокгольм", "Копенгаген"), 2, Bonus.NONE),
    Question("Финляндия", "Какая страна известна как «страна тысячи озёр»?", listOf("Швеция", "Финляндия", "Норвегия", "Дания"), 1, Bonus.NONE),
    Question("Эстония", "Столица Эстонии?", listOf("Рига", "Вильнюс", "Таллин", "Тарту"), 2, Bonus.MINUS_HINT),
    Question("Латвия", "Столица Латвии?", listOf("Рига", "Таллин", "Каунас", "Клайпеда"), 0, Bonus.NONE),
    Question("Литва", "Столица Литвы?", listOf("Рига", "Вильнюс", "Таллин", "Каунас"), 1, Bonus.NONE),
    Question("Польша", "Столица Польши?", listOf("Краков", "Гданьск", "Варшава", "Лодзь"), 2, Bonus.PLUS_HINT),
    Question("Германия", "Столица Германии?", listOf("Мюнхен", "Берлин", "Гамбург", "Кёльн"), 1, Bonus.NONE),
    Question("Дания", "Столица Дании?", listOf("Осло", "Стокгольм", "Копенгаген", "Хельсинки"), 2, Bonus.NONE),
    Question("Нидерланды", "Столица Нидерландов?", listOf("Амстердам", "Роттердам", "Гаага", "Утрехт"), 0, Bonus.NONE),
    Question("Бельгия", "Столица Бельгии?", listOf("Брюгге", "Антверпен", "Брюссель", "Льеж"), 2, Bonus.MINUS_HINT),
    Question("Франция", "Столица Франции?", listOf("Лион", "Марсель", "Париж", "Ницца"), 2, Bonus.NONE),
    Question("Испания", "Столица Испании?", listOf("Барселона", "Мадрид", "Севилья", "Валенсия"), 1, Bonus.NONE),
    Question("Португалия", "Столица Португалии?", listOf("Порту", "Лиссабон", "Коимбра", "Фару"), 1, Bonus.PLUS_HINT),
    Question("Италия", "Столица Италии?", listOf("Милан", "Рим", "Венеция", "Неаполь"), 1, Bonus.NONE),
    Question("Греция", "Столица Греции?", listOf("Афины", "Салоники", "Патры", "Ираклион"), 0, Bonus.NONE),
    Question("Турция", "Столица Турции?", listOf("Стамбул", "Анкара", "Измир", "Анталья"), 1, Bonus.NONE),
    Question("Болгария", "Столица Болгарии?", listOf("Пловдив", "Варна", "София", "Бургас"), 2, Bonus.NONE),
    Question("Сербия", "Столица Сербии?", listOf("Нови-Сад", "Белград", "Ниш", "Крагуевац"), 1, Bonus.NONE)
)
