package com.example.trazoatrazo.domain.model.colection

import androidx.compose.ui.graphics.Color

enum class Rarity(val label: String, val emoji: String, val color: Color)
{
    COMUN("Común", "🟢", Color(0xFF5AC4A1)),
    RARA("Rara", "🔵", Color(0xFF329FEC)),
    EPICA("Epica", "🟣", Color(0xFF5456C9)),
    LEGENDARIA("Legendaria", "🟠", Color(0xFFDCA641))
}
