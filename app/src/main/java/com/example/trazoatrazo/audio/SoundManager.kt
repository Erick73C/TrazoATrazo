package com.example.trazoatrazo.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import android.view.SoundEffectConstants
import android.view.View
import com.example.trazoatrazo.R

/**
 * Enum que define los tipos de sonido disponibles.
 *
 * SYSTEM: Utiliza SoundEffectConstants.CLICK (sonido nativo del sistema).
 * MINECRAFT_CLICK: Sonido personalizado minecraft_click.mp3.
 * TELEPORT1_CW1OT9L: Sonido personalizado teleport1_cw1ot9l.mp3.
 */
enum class SoundType {
    SYSTEM,
    MINECRAFT_CLICK,
    TELEPORT1_CW1OT9L
}

/**
 * SoundManager es un Singleton que gestiona la reproducción de sonidos.
 *
 * Maneja:
 * - Sonidos del sistema (SoundEffectConstants.CLICK) sin SoundPool.
 * - Sonidos personalizados (.mp3) usando SoundPool para mejor rendimiento.
 * - Control de volumen centralizado (0.0 a 1.0).
 * - Precarga de sonidos al inicializar (lazy loading).
 * - Thread-safe con synchronized.
 *
 * Uso:
 * ```
 * val soundManager = SoundManager.getInstance(context)
 * soundManager.playSound(SoundType.MINECRAFT_CLICK, volume = 0.8f)
 * soundManager.playSound(SoundType.SYSTEM, volume = 1.0f, view = myView)
 * soundManager.release() // Llamar al destruir la Activity
 * ```
 *
 * @author Erick Omar Pérez González
 */
class SoundManager private constructor(private val context: Context) {

    private val soundPool: SoundPool
    private val soundMap: Map<SoundType, Int>
    private var isSoundPoolReady = false

    companion object {
        @Volatile
        private var instance: SoundManager? = null

        /**
         * Obtiene la instancia única del SoundManager.
         * Thread-safe con double-checked locking.
         *
         * @param context Contexto de la aplicación.
         * @return Instancia única de SoundManager.
         */
        fun getInstance(context: Context): SoundManager {
            return instance ?: synchronized(this) {
                instance ?: SoundManager(context.applicationContext).also { instance = it }
            }
        }
    }

    init {
        // ── Configurar atributos de audio para Android 10+ ──
        val audioAttributes = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_NOTIFICATION_RINGTONE)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()

        // ── Crear SoundPool con máximo 4 streams simultáneos ──
        soundPool = SoundPool.Builder()
            .setMaxStreams(4)
            .setAudioAttributes(audioAttributes)
            .build()

        // ── Listener para detectar cuando los sonidos están listos ──
        soundPool.setOnLoadCompleteListener { _, _, status ->
            if (status == 0) {
                isSoundPoolReady = true
            }
        }

        // ── Precarga de sonidos personalizados ──
        soundMap = mapOf(
            SoundType.MINECRAFT_CLICK to soundPool.load(context, R.raw.minecraft_click, 1),
            SoundType.TELEPORT1_CW1OT9L to soundPool.load(context, R.raw.teleport1_cw1ot9l, 1)
        )
    }

    /**
     * Reproduce un sonido según el tipo especificado.
     *
     * - Si [soundType] es SYSTEM, usa [SoundEffectConstants.CLICK] (requiere View).
     * - Si es personalizado, usa SoundPool (no requiere View).
     *
     * @param soundType Tipo de sonido a reproducir.
     * @param volume Volumen de reproducción (0.0 a 1.0). Default: 1.0f.
     * @param view View opcional para reproducir sonido del sistema. Ignorado si no es SYSTEM.
     */
    fun playSound(
        soundType: SoundType,
        volume: Float = 1.0f,
        view: View? = null
    ) {
        try {
            when (soundType) {
                SoundType.SYSTEM -> {
                    // Usar sonido nativo del sistema (respeta configuración de silencio del usuario)
                    view?.playSoundEffect(SoundEffectConstants.CLICK)
                }
                else -> {
                    // Usar SoundPool si está listo
                    if (!isSoundPoolReady) {
                        return
                    }
                    val soundId = soundMap[soundType] ?: return
                    // play(soundId, leftVolume, rightVolume, priority, loop, rate)
                    soundPool.play(soundId, volume, volume, 1, 0, 1.0f)
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }

    /**
     * Libera los recursos del SoundPool.
     * **IMPORTANTE:** Llamar en onDestroy() de la Activity o cuando ya no se use sonidos.
     */
    fun release() {
        try {
            soundPool.release()
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}