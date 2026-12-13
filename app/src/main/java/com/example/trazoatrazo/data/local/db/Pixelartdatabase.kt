package com.example.trazoatrazo.data.local.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.trazoatrazo.data.local.dao.ColoringDrawingDao
import com.example.trazoatrazo.data.local.dao.FigureInventoryDao
import com.example.trazoatrazo.data.local.dao.PixelDrawingDao
import com.example.trazoatrazo.data.local.entity.ColoringDrawingEntity
import com.example.trazoatrazo.data.local.entity.FigureInventoryEntity
import com.example.trazoatrazo.data.local.entity.PixelDrawingEntity
import com.example.trazoatrazo.data.local.entity.StrokeEntity

/**
 * Base de datos Room para el editor de píxeles.
 *
 * Versión 1 — tablas iniciales:
 *   · pixel_drawings  → metadata de cada dibujo
 *   · drawing_strokes → historial de trazos (orden de pintado)
 *
 * Singleton: una sola instancia para toda la app.
 * Se crea en [AppNavigation] (o en Application) y se pasa al Repository.
 *
 *
 * Versión 2 — agrega la tabla de "Dibujos para colorear":
 *   · coloring_progress → progreso acumulado por dibujo (ver [ColoringDrawingEntity])
 *
 * Ambas tablas nuevas no tienen relación con las del pixel editor — conviven
 * en la misma base solo por conveniencia (un único archivo .db, un único
 * singleton), no porque compartan lógica.
 *
 * Singleton: una sola instancia para toda la app.
 * Se crea en [AppNavigation] (o en Application) y se pasa a cada Repository.
 */
@Database(
    entities = [
        PixelDrawingEntity::class,
        StrokeEntity::class,
        ColoringDrawingEntity::class,
        FigureInventoryEntity::class
    ],
    version = 4,
    exportSchema = false
)
abstract class PixelArtDatabase : RoomDatabase() {

    abstract fun pixelDrawingDao(): PixelDrawingDao
    abstract fun coloringDrawingDao(): ColoringDrawingDao
    abstract fun figureInventoryDao(): FigureInventoryDao

    companion object {
        @Volatile
        private var INSTANCE: PixelArtDatabase? = null

        /**
         * Migración 1 → 2: agrega ÚNICAMENTE la tabla `coloring_progress`.
         *
         * No toca `pixel_drawings` ni `drawing_strokes` — los dibujos y
         * trazos ya guardados por el usuario en el editor de píxeles se
         * conservan intactos. Sin esta migración explícita, Room caería en
         * `fallbackToDestructiveMigration()` y borraría TODA la base de
         * datos (incluidas las creaciones del pixel editor) al detectar el
         * cambio de versión — por eso es obligatoria aquí.
         *
         * El esquema SQL de la tabla debe coincidir exactamente con
         * [ColoringDrawingEntity] (tipos, nombres de columna y defaults).
         */
        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `coloring_progress` (
                        `drawingId` TEXT NOT NULL,
                        `coloredRegionIdsRaw` TEXT NOT NULL DEFAULT '',
                        `correctAttempts` INTEGER NOT NULL DEFAULT 0,
                        `incorrectAttempts` INTEGER NOT NULL DEFAULT 0,
                        `startedAt` INTEGER,
                        `completedAt` INTEGER,
                        `starsEarned` INTEGER NOT NULL DEFAULT 0,
                        `updatedAt` INTEGER NOT NULL,
                        PRIMARY KEY(`drawingId`)
                    )
                    """.trimIndent()
                )
            }
        }

        /**
         * Migración 2 → 3: agrega ÚNICAMENTE la tabla `figure_inventory`.
         * No toca `pixel_drawings`, `drawing_strokes` ni `coloring_progress` —
         * mismo criterio que [MIGRATION_1_2].
         */
        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `figure_inventory` (
                        `figureId` TEXT NOT NULL,
                        `variantId` TEXT NOT NULL DEFAULT 'base',
                        `starLevel` INTEGER NOT NULL,
                        `timesObtained` INTEGER NOT NULL,
                        `firstObtainedAt` INTEGER NOT NULL,
                        `lastObtainedAt` INTEGER NOT NULL,
                        `isFavorite` INTEGER NOT NULL DEFAULT 0,
                        PRIMARY KEY(`figureId`, `variantId`)
                    )
                    """.trimIndent()
                )
            }
        }

        private val MIGRATION_3_4 = object : Migration(3, 4)  {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE `coloring_progress` ADD COLUMN `playTimeMillis` INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE `coloring_progress` ADD COLUMN `bestStars` INTEGER NOT NULL DEFAULT 0")
                // Los dibujos ya completados conservan sus estrellas como récord
                db.execSQL("UPDATE `coloring_progress` SET `bestStars` = `starsEarned`")
            }
        }

        fun getInstance(context: Context): PixelArtDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    PixelArtDatabase::class.java,
                    "pixel_art.db"
                )
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4)
                    // Red de seguridad SOLO para casos no cubiertos por
                    // una migración explícita (ej. saltar de v1 a v3 sin
                    // pasar por v2). Con MIGRATION_1_2 declarada arriba,
                    // el camino normal 1→2 nunca cae aquí.
                    .fallbackToDestructiveMigration()
                    .build()
                    .also { INSTANCE = it }
            }
    }
}