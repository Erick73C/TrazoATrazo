package com.example.trazoatrazo.domain.data


import com.example.trazoatrazo.domain.model.colection.BoxDefinition
import com.example.trazoatrazo.domain.model.colection.BoxRarityWeight
import com.example.trazoatrazo.domain.model.colection.FigureDefinition
import com.example.trazoatrazo.domain.model.colection.Rarity
import kotlin.random.Random
import com.example.trazoatrazo.utils.EventCollectionResolver

/**
 * Catálogo estático de cajas — mismo patrón que [figuresCatalog]/[collectionsCatalog].
 *
 * En esta fase (v5.3) se definen dos cajas para probar el flujo completo de
 * apertura: una gratuita por tiempo y una comprable con monedas. Las
 * probabilidades de [BoxDefinition.rarityWeights] son un punto de partida —
 * se recalibran después sin tocar ningún otro archivo.
 */

val basicFreeBox = BoxDefinition(
    id = "box_basic_free",
    name = "Caja Básica",
    emoji = "📦",
    description = "Una caja gratuita que se recarga cada 8 horas",
    figuresPerOpening = 1,
    rarityWeights = listOf(
        BoxRarityWeight(Rarity.COMUN, weight = 70),
        BoxRarityWeight(Rarity.RARA, weight = 25),
        BoxRarityWeight(Rarity.EPICA, weight = 5)
    ),
    freeCooldownHours = 8
)

val premiumCoinBox = BoxDefinition(
    id = "box_premium_coins",
    name = "Caja Premium",
    emoji = "🎁",
    description = "Mayor probabilidad de figuras raras",
    figuresPerOpening = 1,
    rarityWeights = listOf(
        BoxRarityWeight(Rarity.COMUN, weight = 40),
        BoxRarityWeight(Rarity.RARA, weight = 35),
        BoxRarityWeight(Rarity.EPICA, weight = 20),
        BoxRarityWeight(Rarity.LEGENDARIA, weight = 5)
    ),
    coinCost = 150
)

val navidadBox = BoxDefinition(
    id = "box_navidad_2026",
    name = "Caja Navideña",
    emoji = "🎄",
    description = "Solo figuras de Navidad 2026. Disponible por tiempo limitado",
    figuresPerOpening = 1,
    rarityWeights = listOf(
        BoxRarityWeight(Rarity.COMUN, weight = 45),
        BoxRarityWeight(Rarity.RARA, weight = 30),
        BoxRarityWeight(Rarity.EPICA, weight = 18),
        BoxRarityWeight(Rarity.LEGENDARIA, weight = 7)
    ),
    coinCost = 50,
    seasonalCollectionId = "col_navidad_2026"
)

val boxesCatalog: List<BoxDefinition> = listOf(basicFreeBox, premiumCoinBox, navidadBox)

val boxesCatalogById: Map<String, BoxDefinition> by lazy { boxesCatalog.associateBy { it.id } }

/**
 * Sortea una [Rarity] dentro de [box] según sus [BoxDefinition.rarityWeights].
 * Ponderación simple: cada peso es proporcional a su probabilidad dentro del
 * total de la caja.
 */
fun drawRarity(box: BoxDefinition, random: Random = Random.Default): Rarity {
    val totalWeight = box.rarityWeights.sumOf { it.weight }
    if (totalWeight <= 0) return Rarity.COMUN

    var roll = random.nextInt(totalWeight)
    for (entry in box.rarityWeights) {
        if (roll < entry.weight) return entry.rarity
        roll -= entry.weight
    }
    return box.rarityWeights.last().rarity
}

/**
 * Elige una figura al azar entre las que tienen [rarity] en [figuresCatalog].
 * Si no hay ninguna de esa rareza (catálogo aún chico), degrada a cualquier
 * figura disponible en vez de devolver null — evita que una caja "falle" por
 * falta de contenido mientras el catálogo crece.
 */
fun drawFigureFor(
    rarity: Rarity,
    collectionId: String? = null,
    random: Random = Random.Default
): FigureDefinition? {
    val available = if (collectionId != null) {
        // Caja de temporada: solo su colección, esté o no activa (ya fue pagada).
        figuresByCollectionId[collectionId].orEmpty()
    } else {
        val activeSeasonal = EventCollectionResolver.activeCollectionIds()
        figuresCatalog.filter { it.seasonYear == null || it.collectionId in activeSeasonal }
    }
    val pool = available.filter { it.rarity == rarity }
    return pool.ifEmpty { available }.randomOrNull(random)
}

/** true si la caja se puede comprar hoy: las normales siempre, las de temporada solo con su evento activo. */
fun isBoxAvailable(box: BoxDefinition): Boolean =
    box.seasonalCollectionId == null ||
            EventCollectionResolver.isCollectionActive(box.seasonalCollectionId)