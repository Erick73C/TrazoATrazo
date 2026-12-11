package com.example.trazoatrazo.domain.model

import androidx.compose.runtime.Immutable

/**
 * Modelo de datos / UI para las notas de actualización de la versión de la aplicación.
 *
 * @param version Número o nombre de la versión (ej. "5.0" o "1.1.0").
 * @param title Título representativo de la actualización.
 * @param releaseDate Fecha o etiqueta de lanzamiento (opcional).
 * @param features Lista de novedades introducidas en la versión.
 * @param bugFixes Lista de errores corregidos.
 * @param improvements Lista opcional de mejoras adicionales o ajustes de rendimiento.
 */
@Immutable
data class UpdateNotes(
    val version: String,
    val title: String,
    val releaseDate: String? = null,
    val features: List<String>,
    val bugFixes: List<String>,
    val improvements: List<String> = emptyList()
)
