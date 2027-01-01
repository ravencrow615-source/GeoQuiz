package com.example.quiz.ui

import androidx.compose.ui.geometry.Offset

// Маршрут — 100 точек (1280 x 1600). Первая — старт, последняя — финиш.
val testRoutePoints: List<Offset> = listOf(
    Offset(926f, 1296f),
    Offset(884f, 1290f),
    Offset(850f, 1298f),
    Offset(813f, 1315f),
    Offset(763f, 1313f),
    Offset(724f, 1304f),
    Offset(676f, 1308f),
    Offset(648f, 1342f),
    Offset(616f, 1371f),
    Offset(588f, 1406f),
    Offset(563f, 1425f),
    Offset(525f, 1435f),
    Offset(480f, 1430f),
    Offset(454f, 1408f),
    Offset(431f, 1379f),
    Offset(416f, 1342f),
    Offset(394f, 1309f),
    Offset(385f, 1265f),
    Offset(405f, 1232f),
    Offset(379f, 1196f),
    Offset(363f, 1155f),
    Offset(351f, 1118f),
    Offset(384f, 1097f),
    Offset(377f, 1055f),
    Offset(404f, 1023f),
    Offset(445f, 1009f),
    Offset(486f, 1000f),
    Offset(525f, 985f),
    Offset(573f, 970f),
    Offset(611f, 954f),
    Offset(652f, 953f),
    Offset(672f, 919f),
    Offset(664f, 877f),
    Offset(656f, 837f),
    Offset(616f, 826f),
    Offset(586f, 792f),
    Offset(586f, 753f),
    Offset(601f, 715f),
    Offset(650f, 709f),
    Offset(680f, 734f),
    Offset(721f, 744f),
    Offset(757f, 760f),
    Offset(790f, 778f),
    Offset(825f, 793f),
    Offset(846f, 829f),
    Offset(891f, 854f),
    Offset(937f, 851f),
    Offset(933f, 807f),
    Offset(949f, 759f),
    Offset(943f, 718f),
    Offset(957f, 682f),
    Offset(969f, 646f),
    Offset(983f, 612f),
    Offset(945f, 586f),
    Offset(974f, 563f),
    Offset(975f, 528f),
    Offset(961f, 501f),
    Offset(924f, 485f),
    Offset(897f, 456f),
    Offset(856f, 446f),
    Offset(827f, 465f),
    Offset(797f, 486f),
    Offset(768f, 509f),
    Offset(731f, 521f),
    Offset(694f, 542f),
    Offset(650f, 543f),
    Offset(602f, 528f),
    Offset(565f, 515f),
    Offset(528f, 503f),
    Offset(504f, 479f),
    Offset(468f, 500f),
    Offset(446f, 537f),
    Offset(412f, 556f),
    Offset(371f, 559f),
    Offset(354f, 526f),
    Offset(350f, 485f),
    Offset(372f, 461f),
    Offset(401f, 441f),
    Offset(436f, 425f),
    Offset(474f, 417f),
    Offset(514f, 411f),
    Offset(547f, 395f),
    Offset(586f, 405f),
    Offset(620f, 415f),
    Offset(659f, 416f),
    Offset(694f, 415f),
    Offset(725f, 394f),
    Offset(755f, 373f),
    Offset(789f, 356f),
    Offset(808f, 330f),
    Offset(830f, 305f),
    Offset(851f, 279f),
    Offset(828f, 261f),
    Offset(790f, 250f),
    Offset(754f, 244f),
    Offset(720f, 228f),
    Offset(689f, 209f),
    Offset(660f, 190f),
    Offset(628f, 173f),
    Offset(601f, 152f)
)

data class RouteEvent(
    val text: String,
    val hintDelta: Int
)

// Ключи — 0-базированные (точка 7 → индекс 6, ..., точка 97 → индекс 96)
val routeEvents: Map<Int, RouteEvent> = mapOf(
    6 to RouteEvent("Привал! Отдохни и получи 1 подсказку", +1),                                      // 7
    8 to RouteEvent("Белка стащила у тебя подсказку. Будь внимательнее!", -1),                         // 9
    12 to RouteEvent("Привал! Отдохни и получи 1 подсказку", +1),                                     // 13
    18 to RouteEvent("Чтобы переплыть реку, надо набраться сил. +1 подсказка!", +1),                   // 19
    23 to RouteEvent("Самое время подкрепиться! Получи 1 подсказку!", +1),                            // 24
    27 to RouteEvent("Этого озера не было на карте! Придётся обойти и потерять 1 подсказку", -1),      // 28
    37 to RouteEvent("Река на пути. Отдохни перед переправой и получи подсказку", +1),                 // 38
    42 to RouteEvent("Ты на берегу живописного озера. Получи 1 подсказку", +1),                       // 43
    46 to RouteEvent("Наберись сил перед тем как переплыть озеро и получи подсказку", +1),             // 47
    49 to RouteEvent("Ого, как высоко! Подсказка тебе не помешает!", +1),                              // 50
    53 to RouteEvent("Ты на вершине! Отдохни и полюбуйся видом. +1 подсказка", +1),                    // 54
    55 to RouteEvent("Осторожно! Подсказка улетела в пропасть!", -1),                                  // 56
    59 to RouteEvent("Какая красота! Полюбуйся видами и получи 1 подсказку", +1),                      // 60
    67 to RouteEvent("Кто-то стащил твою подсказку! Будь внимательнее!", -1),                         // 68
    72 to RouteEvent("Посиди на берегу озера. Можешь порыбачить и получить подсказку", +1),            // 73
    76 to RouteEvent("Болото! Придётся выбираться и потерять подсказку", -1),                          // 77
    80 to RouteEvent("Болото! Эх, подсказка утонула.", -1),                                            // 81
    81 to RouteEvent("Да тут везде болото! Теряем 1 подсказку и аккуратно уходим отсюда.", -1),        // 82
    89 to RouteEvent("Лес и горы позади, а впереди бескрайняя степь! Держи подсказку!", +1),           // 90
    91 to RouteEvent("Вокруг лишь знойная пустыня, песок и обжигающий ветер. Воды! -1 подсказка", -1), // 92
    93 to RouteEvent("Оазис! Отдохни и получи подсказку", +1),                                         // 94
    96 to RouteEvent("Что там за шум впереди? Неужели это море!? +1 подсказка", +1)                    // 97
)
