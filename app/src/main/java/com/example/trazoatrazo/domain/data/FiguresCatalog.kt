package com.example.trazoatrazo.domain.data

import com.example.trazoatrazo.domain.model.colection.CollectionDefinition
import com.example.trazoatrazo.domain.model.colection.FigureDefinition
import com.example.trazoatrazo.domain.model.colection.Rarity
import com.example.trazoatrazo.navigation.Routes


/**
 * Catálogo estático de figuras coleccionables — mismo patrón que
 * [com.example.trazoatrazo.data.MemorisData] o [ColoringCatalog]: fuente
 * única de verdad definida en código, sin dependencia de Room ni de
 * ningún ViewModel.
 *
 * En esta primera fase (v5.1) solo se define la colección "Trazo a Trazo",
 * compuesta por dibujos que ya existen en la app — cada [FigureDefinition]
 * usa [FigureDefinition.linkedDrawingId] para apuntar a un dibujo real de
 * [com.example.trazoatrazo.data.drawingCatalog], evitando la necesidad de
 * arte nuevo y sirviendo de base para el futuro hook "dibujo completado →
 * figura otorgada" (fase v5.4).
 *
 * ── Cómo agregar una figura nueva ─────────────────────────────────────────
 * 1. Definir el [FigureDefinition] con su [Rarity] y (opcional) [FigureDefinition.linkedDrawingId].
 * 2. Agregarla a la lista de figuras de su colección.
 * 3. Si pertenece a una colección nueva, agregar el [CollectionDefinition]
 *    correspondiente a [collectionsCatalog].
 */

// ── Colección: Trazo a Trazo ────────────────────────────────────────────────
// Rarezas asignadas de forma ilustrativa por ahora — se pueden recalibrar
// cuando entre el sistema de cajas (v5.3) y se necesite balancear probabilidades.


//─────────────────────────DECLARACION DE FIGURAS───────────────────────────────
private val girasolFigure = FigureDefinition(
    id = "figure_girasol",
    collectionNumber = 1,
    name = "Girasol",
    collectionId = "col_trazo_a_trazo",
    franchise = "Trazo a Trazo",
    rarity = Rarity.COMUN,
    linkedDrawingId = Routes.Drawings.GIRASOL,
)

private val turtleFigure = FigureDefinition(
    id = "figure_turtle",
    collectionNumber = 2,
    name = "Tortuga",
    collectionId = "col_trazo_a_trazo",
    franchise = "Trazo a Trazo",
    rarity = Rarity.COMUN,
    linkedDrawingId = Routes.Drawings.TURTLE
)

private val catBlackFigure = FigureDefinition(
    id = "figure_cat_black",
    collectionNumber = 3,
    name = "Gatito Negro",
    collectionId = "col_trazo_a_trazo",
    franchise = "Trazo a Trazo",
    rarity = Rarity.RARA,
    linkedDrawingId = Routes.Drawings.CAT_BLACK
)

private val harleyFigure = FigureDefinition(
    id = "figure_harley",
    collectionNumber = 4,
    name = "Harley Quinn",
    collectionId = "col_trazo_a_trazo",
    franchise = "Trazo a Trazo",
    rarity = Rarity.EPICA,
    linkedDrawingId = Routes.Drawings.HARLEY
)

private val batmanFunkoFigure = FigureDefinition(
    id = "figure_batman_funko",
    collectionNumber = 5,
    name = "Batman Funko",
    collectionId = "col_trazo_a_trazo",
    franchise = "Trazo a Trazo",
    rarity = Rarity.EPICA,
    linkedDrawingId = Routes.Drawings.BATMAN
)

private val butterflyFigure = FigureDefinition(
    id = "figure_butterfly",
    collectionNumber = 6,
    name = "Mariposa",
    collectionId = "col_trazo_a_trazo",
    franchise = "Trazo a Trazo",
    rarity = Rarity.RARA,
    linkedDrawingId = Routes.Drawings.BUTTERFLY
)

private val snowmanFigure = FigureDefinition(
    id = "figure_snowman",
    collectionNumber = 7,
    name = "Muñeco de Nieve",
    collectionId = "col_trazo_a_trazo",
    franchise = "Trazo a Trazo",
    rarity = Rarity.LEGENDARIA,
    linkedDrawingId = Routes.Drawings.SNOWMAN
)

// ── Colección temporal: Navidad 2026 (v6.0) ─────────────────────────────────
private val navidadRegaloFigure = FigureDefinition(
    id = "figure_navidad_regalo_2026",
    collectionNumber = 1,
    name = "Regalo",
    collectionId = "col_navidad_2026",
    franchise = "Navidad",
    rarity = Rarity.COMUN,
    seasonYear = 2026
)

private val navidadArbolFigure = FigureDefinition(
    id = "figure_navidad_arbol_2026",
    collectionNumber = 2,
    name = "Árbol de Navidad",
    collectionId = "col_navidad_2026",
    franchise = "Navidad",
    rarity = Rarity.RARA,
    linkedDrawingId = Routes.Drawings.CHRISTMAS_TREE,
    seasonYear = 2026
)

private val navidadEstrellaFigure = FigureDefinition(
    id = "figure_navidad_estrella_2026",
    collectionNumber = 3,
    name = "Estrella Navideña",
    collectionId = "col_navidad_2026",
    franchise = "Navidad",
    rarity = Rarity.EPICA,
    seasonYear = 2026
)

private val navidadRenoFigure = FigureDefinition(
    id = "figure_navidad_reno_2026",
    collectionNumber = 4,
    name = "Reno Brillante",
    collectionId = "col_navidad_2026",
    franchise = "Navidad",
    rarity = Rarity.LEGENDARIA,
    seasonYear = 2026
)


//─────────────────────────DECLARACION DE COLECCIONES───────────────────────────────
private val trazoATrazoCollection = CollectionDefinition(
    id = "col_trazo_a_trazo",
    title = "Trazo a Trazo",
    emoji = "✏️",
    franchise = "Trazo a Trazo",
    figureIds = listOf(
        //PONER TODAS LAS FIGURAS QUE PERTENECEN A ESTA COLECCION
        girasolFigure.id,
        turtleFigure.id,
        catBlackFigure.id,
        harleyFigure.id,
        batmanFunkoFigure.id,
        butterflyFigure.id,
        snowmanFigure.id
    )
    // isTemporary, seasonYear, completionRewardId → defaults (reservados para v5.6/v6.0)
)

private val navidad2026Collection = CollectionDefinition(
    id = "col_navidad_2026",
    title = "Navidad 2026",
    emoji = "🎄",
    franchise = "Navidad",
    figureIds = listOf(
        navidadRegaloFigure.id,
        navidadArbolFigure.id,
        navidadEstrellaFigure.id,
        navidadRenoFigure.id
    ),
    isTemporary = true,
    seasonYear = 2026
)


// ── Catálogo completo ───────────────────────────────────────────────────────

val figuresCatalog: List<FigureDefinition> = listOf(
    girasolFigure,
    turtleFigure,
    catBlackFigure,
    harleyFigure,
    batmanFunkoFigure,
    butterflyFigure,
    snowmanFigure,
    navidadRegaloFigure,
    navidadArbolFigure,
    navidadEstrellaFigure,
    navidadRenoFigure
    // Próximas figuras/colecciones se agregan aquí, siguiendo el mismo patrón.
)

val collectionsCatalog: List<CollectionDefinition> = listOf(
    trazoATrazoCollection,
    navidad2026Collection
)

/** Índice por id — usado por el futuro `CollectionRepository`/ViewModel al resolver una figura puntual. */
val figuresCatalogById: Map<String, FigureDefinition> by lazy {
    figuresCatalog.associateBy { it.id }
}

/** Índice dibujo → figura. Solo incluye figuras con [FigureDefinition.linkedDrawingId]. */
val figuresCatalogByDrawingId: Map<String, FigureDefinition> by lazy {
    figuresCatalog
        .filter { it.linkedDrawingId != null }
        .associateBy { it.linkedDrawingId!! }
}

/** Figuras agrupadas por colección — evita filtrar `figuresCatalog` completo por cada colección en la UI. */
val figuresByCollectionId: Map<String, List<FigureDefinition>> by lazy {
    figuresCatalog.groupBy { it.collectionId }
}

/** Índice por id de colección — usado por la estantería para listar todas las colecciones existentes. */
val collectionsCatalogById: Map<String, CollectionDefinition> by lazy {
    collectionsCatalog.associateBy { it.id }
}

/** Figuras permanentes (no son de temporada). Base de los logros "todas las figuras". */
val permanentFiguresCatalog: List<FigureDefinition> by lazy {
    figuresCatalog.filter { it.seasonYear == null }
}