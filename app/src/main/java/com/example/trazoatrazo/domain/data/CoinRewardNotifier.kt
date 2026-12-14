package com.example.trazoatrazo.domain.data

import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow

/**
 * Canal global de avisos "ganaste monedas". Los ViewModels que otorgan
 * monedas llaman a [notify]; `AppNavigation` lo escucha y muestra un
 * mensaje corto, sin que los ViewModels se conozcan entre sí.
 */
object CoinRewardNotifier {
    private val _events = MutableSharedFlow<String>(extraBufferCapacity = 16)
    val events: SharedFlow<String> = _events.asSharedFlow()

    fun notify(coins: Int, reason: String) {
        _events.tryEmit("🪙 +$coins monedas · $reason")
    }

    /** Aviso de texto libre (logros, subidas de nivel). */
    fun notifyMessage(text: String) {
        _events.tryEmit(text)
    }
}