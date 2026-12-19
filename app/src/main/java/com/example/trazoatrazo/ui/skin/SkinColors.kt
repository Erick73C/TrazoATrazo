package com.example.trazoatrazo.ui.skin

import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.example.trazoatrazo.ui.theme.AppColors

/**
 * Colores para el contenido dentro de un [SkinnedSurface]. Con el skin
 * DEFAULT devuelven el color `default` (el de siempre, el aspecto no cambia);
 * con otro skin se adaptan al color del skin para que el texto se lea
 * sobre fondos claros u oscuros.
 */

/** Texto principal: el color de contenido que provee el [SkinnedSurface]. */
@Composable
fun skinText(): Color = LocalContentColor.current

/** Texto secundario / atenuado. */
@Composable
fun skinMuted(default: Color = AppColors.Eco): Color =
    if (LocalUiSkin.current == UiSkin.DEFAULT) default
    else LocalContentColor.current.copy(alpha = 0.7f)

/** Color de énfasis (números, barras de progreso). */
@Composable
fun skinAccent(default: Color = AppColors.Tecnica): Color =
    if (LocalUiSkin.current == UiSkin.DEFAULT) default
    else LocalUiSkin.current.strokeColor

/** Fondo de las barras de progreso. */
@Composable
fun skinTrack(default: Color = AppColors.Dominio): Color =
    if (LocalUiSkin.current == UiSkin.DEFAULT) default
    else LocalContentColor.current.copy(alpha = 0.15f)

/** Texto principal: con DEFAULT el color `default`; con otro skin, el color de contenido del skin. */
@Composable
fun skinText(default: Color = AppColors.Reversa): Color =
    if (LocalUiSkin.current == UiSkin.DEFAULT) default else LocalContentColor.current