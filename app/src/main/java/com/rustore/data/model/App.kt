package com.rustore.data.model

data class App(
    val id: String,
    val name: String,
    val developer: String,
    val category: Category,
    val icon: String,
    val shortDescription: String,
    val fullDescription: String,
    val ageRating: AgeRating,
    val screenshots: List<String>,
    val apkUrl: String? = null
)

enum class Category(val displayName: String) {
    FINANCE("Финансы"),
    TOOLS("Инструменты"),
    GAMES("Игры"),
    GOVERNMENT("Государственные"),
    TRANSPORT("Транспорт")
}

enum class AgeRating(val displayName: String) {
    ZERO_PLUS("0+"),
    SIX_PLUS("6+"),
    EIGHT_PLUS("8+"),
    TWELVE_PLUS("12+"),
    SIXTEEN_PLUS("16+"),
    EIGHTEEN_PLUS("18+")
}

