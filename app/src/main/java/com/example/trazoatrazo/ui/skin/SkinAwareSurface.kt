package com.example.trazoatrazo.ui.skin

import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Contenedor que respeta el diseño propio de cada pantalla.
 *
 * - Skin DEFAULT: llama a [defaultLook], que recibe el [modifier] y el contenido y
 *   dibuja el diseño original (imágenes, degradados, transparencia), sin cambios.
 * - Otro skin: usa un [SkinnedSurface] completo (colores + personaje).
 *
 * [contentHeight] es el alto del contenido sin márgenes; con skin se le suman los
 * márgenes del personaje para que la tarjeta interior conserve el mismo tamaño.
 * Dentro del contenido, usa `skinText(...)` / `skinMuted(...)` en vez de colores fijos.
 */
@Composable
fun SkinAwareSurface(
    modifier: Modifier = Modifier,
    role: SkinRole = SkinRole.FEATURED,
    contentHeight: Dp? = null,
    cornerRadius: Dp = 16.dp,
    contentMinHeight: Dp? = null,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    onClick: (() -> Unit)? = null,
    defaultLook: @Composable (modifier: Modifier, content: @Composable BoxScope.() -> Unit) -> Unit,
    content: @Composable BoxScope.() -> Unit
) {
    val skin = LocalUiSkin.current
    if (skin == UiSkin.DEFAULT) {
        defaultLook(modifier, content)
    } else {
        val outer = skinOuterPadding(skin, role)
        val margins = outer.calculateTopPadding() + outer.calculateBottomPadding()
        val heightModifier = when {
            contentHeight != null    -> Modifier.height(contentHeight + margins)
            contentMinHeight != null -> Modifier.heightIn(min = contentMinHeight + margins)
            else                     -> Modifier
        }
        SkinnedSurface(
            modifier = modifier.then(heightModifier),
            role = role,
            skin = skin,
            cornerRadius = cornerRadius,
            contentPadding = contentPadding,
            onClick = onClick,
            content = content
        )
    }
}