package com.example.trazoatrazo.audio

import androidx.compose.foundation.LocalIndication
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.LocalView
import com.example.trazoatrazo.data.SoundPreferences
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/**
 * Retorna un callback que reproduce un sonido antes de invocar la acción.
 *
 * - Obtiene SoundManager y SoundPreferences del contexto.
 * - Respeta configuración: sonidos activados, volumen, tipo de sonido.
 * - Agrega delay automático de 100ms para evitar taps dobles.
 * - Para componentes que exponen parámetro `onClick` nativo (Button, IconButton, etc.).
 *
 * Uso:
 * ```
 * Button(onClick = soundClick { /* acción */ }) {
 *     Text("Presiona")
 * }
 * ```
 *
 * @param delayMs Delay en milisegundos antes de ejecutar la acción. Default: 100ms.
 * @param block La acción a ejecutar después del sonido y delay.
 * @return Lambda segura para pasar a parámetros onClick.
 *
 * @author Erick Omar Pérez González
 */
@Composable
fun soundClick(delayMs: Long = 100, block: () -> Unit): () -> Unit {
    // Si estamos en modo de inspección (Preview), no inicializar SoundManager ni SoundPreferences
    // para evitar errores de renderizado (NoClassDefFoundError: SoundPool$Builder).
    if (LocalInspectionMode.current) return block

    val context = LocalContext.current
    val view = LocalView.current
    val soundManager = SoundManager.getInstance(context)
    val soundPrefs = SoundPreferences(context)
    val scope = rememberCoroutineScope()

    return {
        scope.launch {
            // ── Obtener configuración actual (Snapshot) ────────────────────────
            try {
                val soundsEnabled = soundPrefs.getSoundsEnabledFlow().first()
                if (soundsEnabled) {
                    val soundType = soundPrefs.getSelectedSoundTypeFlow().first()
                    val volumeInt = soundPrefs.getVolumeFlow().first()
                    val volume = volumeInt / 100f

                    // ── Reproducir sonido ─────────────────────────────
                    if (soundType == SoundType.SYSTEM) {
                        soundManager.playSound(
                            soundType = SoundType.SYSTEM,
                            volume = volume,
                            view = view
                        )
                    } else {
                        soundManager.playSound(
                            soundType = soundType,
                            volume = volume
                        )
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }

            // ── Delay para evitar taps dobles ──────────────────────────────────
            delay(delayMs)

            // ── Ejecutar acción ────────────────────────────────────────────────
            block()
        }
    }
}

/**
 * Extensión de Modifier que agrega un listener de click con sonido automático.
 *
 * Internamente delega a [soundClick] para reproducir sonido antes de invocar [onClick].
 * Diseñado para componentes que NO exponen parámetro onClick nativo (Box, Surface, Row, etc.).
 *
 * Uso:
 * ```
 * Box(
 *     modifier = Modifier
 *         .clickWithSound { /* acción */ }
 *         .size(100.dp)
 * ) {
 *     Text("Presiona")
 * }
 * ```
 *
 * @param onClick La acción a ejecutar después del sonido y delay.
 * @param delayMs Delay en milisegundos. Default: 100ms.
 * @return Modifier con clickable que reproduce sonido automáticamente.
 *
 * @author Erick Omar Pérez González
 */
@Composable
fun Modifier.clickWithSound(
    onClick: () -> Unit,
    delayMs: Long = 100
): Modifier {
    val click = soundClick(delayMs = delayMs, block = onClick)
    val interactionSource = remember { MutableInteractionSource() }
    val indication = LocalIndication.current

    return this.clickable(
        onClick = click,
        interactionSource = interactionSource,
        indication = indication
    )
}