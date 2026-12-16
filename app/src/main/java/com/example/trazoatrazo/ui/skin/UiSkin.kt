package com.example.trazoatrazo.ui.skin


import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/**
 * Define qué tan protagonista es el componente dentro de la pantalla
 * para evitar saturar la interfaz.
 */
enum class SkinRole {
    CONTAINER, // Tarjetas grandes / Header (decoración sutil en esquina)
    FEATURED,  // Componente protagonista / MessageCard (personaje completo)
    ACTION     // Botones / Grid 2x2 (compacto + animación al presionar)
}

@Immutable
enum class UiSkin(
    val id: String,
    val displayName: String,
    val emoji: String,
    val bodyColor: Color,
    val contentColor: Color,
    val detailPrimary: Color,
    val detailSecondary: Color,
    val strokeColor: Color,
    val outerMargins: PaddingValues
) {
    DEFAULT(
        id = "default",
        displayName = "Default",
        emoji = "🔷",
        bodyColor = Color(0xFF1D61F2),       // Azul pill clásico
        contentColor = Color.White,
        detailPrimary = Color(0xFF1550C6),
        detailSecondary = Color.Unspecified,
        strokeColor = Color(0xFF1550C6),
        outerMargins = PaddingValues(0.dp)
    ),
    CAPYBARA(
        id = "capybara",
        displayName = "Capybara",
        emoji = "🦫",
        bodyColor = Color(0xFFD7A86E),       // Tan cálido Capibara
        contentColor = Color(0xFF3E2305),
        detailPrimary = Color(0xFFF97316),   // Naranja mandarina
        detailSecondary = Color(0xFF16A34A), // Hojita verde
        strokeColor = Color(0xFF4A2810),
        outerMargins = PaddingValues(top = 22.dp, bottom = 4.dp)
    ),
    FROG(
        id = "frog",
        displayName = "Frog",
        emoji = "🐸",
        bodyColor = Color(0xFF058B43),       // Verde rana vivo
        contentColor = Color.White,
        detailPrimary = Color(0xFFEE6C4D),   // Barra inferior terracota/naranja
        detailSecondary = Color(0xFF86EFAC),
        strokeColor = Color(0xFF02411E),
        outerMargins = PaddingValues(top = 18.dp, bottom = 8.dp)
    ),
    CAT_DOG(
        id = "cat_dog",
        displayName = "Cat dog",
        emoji = "🐾",
        bodyColor = Color(0xFFFFF7D6),       // Crema cálido
        contentColor = Color(0xFF451A03),
        detailPrimary = Color(0xFFF97316),   // Gato naranja
        detailSecondary = Color(0xFF60A5FA), // Perro azul
        strokeColor = Color(0xFF5C3A21),
        outerMargins = PaddingValues(top = 24.dp, bottom = 10.dp, start = 4.dp, end = 4.dp)
    ),
    FACEPALM(
        id = "facepalm",
        displayName = "Facepalm",
        emoji = "🤦",
        bodyColor = Color(0xFFFFFFFF),       // Blanco puro
        contentColor = Color(0xFF000000),
        detailPrimary = Color(0xFF000000),   // Trazos/cabello negro
        detailSecondary = Color(0xFF64748B),
        strokeColor = Color(0xFF000000),
        outerMargins = PaddingValues(top = 18.dp, end = 12.dp)
    ),
    HEART_PEPE(
        id = "heart_pepe",
        displayName = "Heart Pepe",
        emoji = "💖",
        bodyColor = Color(0xFFFCEBF2),       // Rosa pastel suave
        contentColor = Color(0xFF831843),
        detailPrimary = Color(0xFFEC4899),   // Corazones rosas
        detailSecondary = Color(0xFF65A30D), // Pepe frog verde
        strokeColor = Color(0xFFDB2777),
        outerMargins = PaddingValues(top = 16.dp, start = 14.dp, bottom = 8.dp)
    )
}

val LocalUiSkin = staticCompositionLocalOf { UiSkin.DEFAULT }

/** Skin con el [UiSkin.id] dado, o [UiSkin.DEFAULT] si no existe (ej. id guardado de una versión futura). */
fun uiSkinFromId(id: String?): UiSkin = UiSkin.entries.firstOrNull { it.id == id } ?: UiSkin.DEFAULT