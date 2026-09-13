package com.example.trazoatrazo.domain.model.colection

enum class FigureVariant(val id: String, val displayName: String, val emoji: String)  {
    BASE("base", "Original", ""),
    RAINBOW("rainbow", "Rainbow", "🌈"),
    DARK("dark", "Dark", "🌑"),
    HOLOGRAPHIC("holographic", "Holographic", "✨"),
    GOLDEN("golden", "Golden", "🔥"),
    WINTER("winter", "Winter", "❄️"),
    HALLOWEEN("halloween", "Halloween", "🎃")
}