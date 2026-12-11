package com.example.trazoatrazo.domain.data

import com.example.trazoatrazo.domain.model.UpdateNotes

/**
 * Catálogo con la información de las notas de actualización por cada versión.
 * Permite mantener centralizado y bien organizado el historial de cambios de la app.
 */
object UpdateNotesCatalog {

    /**
     * Historial de notas de actualización ordenado por versión.
     */
    val releaseNotesList: List<UpdateNotes> = listOf(
        UpdateNotes(
            version = "5.4",
            title = "¡Novedades de Colorear! 🎨✨",
            releaseDate = "Versión Actual",
            features = listOf(
                "Zoom y movimiento con dos dedos para acercarte a las partes pequeñas del dibujo",
                "Relleno por zona 🪣: un toque llena toda el área del mismo color",
                "Contador por color que muestra cuántas zonas faltan en cada color",
                "Guardar tu obra terminada como imagen en la galería",
                "Revelado final con confeti, estrellas, precisión y tiempo jugado",
                "Nombres por descubrir: los dibujos aparecen como ??? hasta completarlos",
                "Récord personal que te avisa cuando superas tu mejor puntuación",
                "Botón ▶ CONTINUAR para retomar los dibujos a medias"
            ),
            bugFixes = listOf(
                "Solución a dibujos imposibles de terminar (Creeper y Spiderman)",
                "Corrección de celdas deformadas que se veían estiradas en algunas pantallas",
                "Se evita la pérdida de zonas coloreadas al pintar arrastrando rápido",
                "Reiniciar un dibujo ya no borra tus estrellas récord",
            ),
            improvements = listOf(
                "Selección automática del color al tocar una zona sin color elegido",
                "Vibración y sonido al acertar o fallar, según la configuración de sonido",
                "Confirmación antes de reiniciar un dibujo con progreso",
                "Al tocar un dibujo bloqueado se explica qué falta para desbloquearlo",
                "Tiempo jugado real: solo cuenta mientras estás en el dibujo",
                "Miniaturas que muestran tu avance real en cada dibujo",
                "El arrastre ya no suma errores al pasar sobre zonas de otro color",
                "Animación de la pista más fluida al reducir el redibujado del lienzo"
            )
        ),
        UpdateNotes(
            version = "1.0.0",
            title = "¡Bienvenida a Trazo a Trazo! 🌸",
            releaseDate = "Lanzamiento Inicial",
            features = listOf(
                "Explora y colorea hermosos dibujos creados con cariño",
                "Mensajes diarios de bienvenida y mensajes especiales",
                "Crea tus propios pixel arts y dibujos en lienzo libre"
            ),
            bugFixes = listOf(
                "Primera versión oficial de la aplicación"
            )
        )
    )

    /**
     * Obtiene las notas correspondientes a una versión especificada.
     * Si no se encuentra una nota específica, retorna la más reciente o una por defecto.
     */
    fun getNotesForVersion(versionName: String): UpdateNotes {
        return releaseNotesList.firstOrNull { it.version.equals(versionName, ignoreCase = true) }
            ?: releaseNotesList.firstOrNull()
            ?: UpdateNotes(
                version = versionName,
                title = "¡Nueva Actualización Versión $versionName! ✨",
                features = listOf(
                    "Nuevas mejoras y características añadidas a la aplicación",
                    "Experiencia visual optimizada y más sorpresas"
                ),
                bugFixes = listOf(
                    "Correcciones de errores menores y mejoras de estabilidad"
                )
            )
    }
}
