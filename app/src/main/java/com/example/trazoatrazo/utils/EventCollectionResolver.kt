package com.example.trazoatrazo.utils

import com.example.trazoatrazo.data.specialEventsList
import com.example.trazoatrazo.domain.model.SpecialEvent
import java.time.LocalDate
import java.time.temporal.ChronoUnit

/**
 * Consultas puras que relacionan [SpecialEvent] con colecciones temporales
 * (v6.0). Misma filosofía que [EventDetector]: sin estado, sin DataStore.
 *
 * Una colección temporal solo entrega figuras nuevas mientras su evento
 * está activo; las figuras ya obtenidas se conservan siempre.
 */
object EventCollectionResolver {

    /** Eventos activos hoy que tienen colección temporal (revisa todos, no solo el primero). */
    fun activeEventsWithCollection(): List<SpecialEvent> =
        specialEventsList.filter { event ->
            event.temporaryCollectionId != null &&
                    DateProvider.isTodayWithin(
                        startMonth = event.startMonth,
                        startDay   = event.startDay,
                        endMonth   = event.endMonth,
                        endDay     = event.endDay
                    )
        }

    /** Ids de las colecciones temporales disponibles hoy. */
    fun activeCollectionIds(): Set<String> =
        activeEventsWithCollection().mapNotNull { it.temporaryCollectionId }.toSet()

    /** true si [collectionId] es temporal y su evento está activo hoy. */
    fun isCollectionActive(collectionId: String): Boolean =
        collectionId in activeCollectionIds()

    /** Evento dueño de [collectionId], esté activo o no (null si no es de ningún evento). */
    fun eventOfCollection(collectionId: String): SpecialEvent? =
        specialEventsList.firstOrNull { it.temporaryCollectionId == collectionId }


    /**
     * Días que le quedan a la colección temporal [collectionId] (0 = último día),
     * o null si no está activa hoy. Soporta eventos que cruzan fin de año.
     */
    fun daysRemaining(collectionId: String): Int? {
        val event = activeEventsWithCollection()
            .firstOrNull { it.temporaryCollectionId == collectionId } ?: return null
        val today = DateProvider.today()
        val crossesYear = event.startMonth * 100 + event.startDay > event.endMonth * 100 + event.endDay
        val endYear = if (crossesYear && today.monthValue >= event.startMonth) today.year + 1 else today.year
        val end = LocalDate.of(endYear, event.endMonth, event.endDay)
        return ChronoUnit.DAYS.between(today, end).toInt().coerceAtLeast(0)
    }
}