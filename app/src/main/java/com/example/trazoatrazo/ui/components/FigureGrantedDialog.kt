package com.example.trazoatrazo.ui.components

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import com.example.trazoatrazo.presentation.collectibles.FigureGrantedEvent

/** Aviso al usuario de que obtuvo una figura por completar un dibujo. */
@Composable
fun FigureGrantedDialog(
    event: FigureGrantedEvent,
    onDismiss: () -> Unit
) {
    val rarity = event.figure.rarity
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (event.wasNew) "¡Nueva figura!" else "¡Figura repetida!") },
        text = {
            Text(
                "Por ver completo el dibujo obtuviste a " +
                        "${event.figure.name} ${rarity.emoji} (${rarity.label}).\n" +
                        if (event.wasNew) "Ya está en tu colección." else "Subió a ${event.starLevel} ⭐."
            )
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("¡Genial!") } }
    )
}