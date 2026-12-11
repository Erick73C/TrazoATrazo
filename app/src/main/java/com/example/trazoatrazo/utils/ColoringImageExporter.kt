package com.example.trazoatrazo.utils

import android.content.Context
import android.graphics.Bitmap
import android.widget.Toast
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.CanvasDrawScope
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.LayoutDirection
import com.example.trazoatrazo.domain.model.ColoringDrawing
import com.example.trazoatrazo.domain.model.ColoringRenderMode

fun saveColoringAsImage(
    context: Context,
    drawing: ColoringDrawing,
    message: String,
    subMessage: String
) {
    try {
        val artSize = 1024
        val footerHeight = 180
        val bgColor = Color.White
        val bitmap = Bitmap.createBitmap(artSize, artSize + footerHeight, Bitmap.Config.ARGB_8888)
        val canvas = android.graphics.Canvas(bitmap)
        val size = Size(artSize.toFloat(), artSize.toFloat())

        CanvasDrawScope().draw(
            density = Density(context),
            layoutDirection = LayoutDirection.Ltr,
            canvas = androidx.compose.ui.graphics.Canvas(canvas),
            size = size
        ) {
            drawRect(color = bgColor, size = size)
            val margin = artSize * 0.06f
            val area = artSize - margin * 2f

            when (drawing.renderMode) {
                ColoringRenderMode.PIXEL_GRID -> {
                    val gw = drawing.gridWidth.coerceAtLeast(1)
                    val gh = drawing.gridHeight.coerceAtLeast(1)
                    val cell = minOf(area / gw, area / gh)
                    val offX = (artSize - cell * gw) / 2f
                    val offY = (artSize - cell * gh) / 2f
                    drawing.regions.forEach { r ->
                        val c = drawing.palette.colorFor(r.correctColorNumber) ?: return@forEach
                        drawRect(
                            color = c,
                            topLeft = Offset(offX + r.cellCol * cell, offY + r.cellRow * cell),
                            size = Size(cell + 0.6f, cell + 0.6f)   // evita rendijas entre celdas
                        )
                    }
                }
                ColoringRenderMode.VECTOR -> drawing.regions.forEach { r ->
                    val c = drawing.palette.colorFor(r.correctColorNumber) ?: return@forEach
                    val path = Path().apply {
                        r.outline.forEachIndexed { i, p ->
                            val x = margin + p.x * area
                            val y = margin + p.y * area
                            if (i == 0) moveTo(x, y) else lineTo(x, y)
                        }
                        close()
                    }
                    drawPath(path, c)
                }
            }
        }

        val paint = android.graphics.Paint().apply { color = android.graphics.Color.WHITE }
        canvas.drawRect(0f, artSize.toFloat(), artSize.toFloat(), (artSize + footerHeight).toFloat(), paint)
        ImageUtils.drawFooterText(canvas, artSize, artSize.toFloat(), bgColor, message, subMessage)

        ImageUtils.saveBitmapToGallery(context, bitmap)
    } catch (e: Exception) {
        e.printStackTrace()
        Toast.makeText(context, "Error al guardar: ${e.message}", Toast.LENGTH_LONG).show()
    }
}