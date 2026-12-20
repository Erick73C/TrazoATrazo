package com.example.trazoatrazo.presentation.home

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.*
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.trazoatrazo.R
import com.example.trazoatrazo.audio.clickWithSound
import com.example.trazoatrazo.data.DrawingItem
import com.example.trazoatrazo.data.drawingCatalog
import com.example.trazoatrazo.domain.model.SpecialEvent
import com.example.trazoatrazo.domain.model.TimeCapsule
import com.example.trazoatrazo.navigation.Routes
import com.example.trazoatrazo.ui.components.DrawingCard
import com.example.trazoatrazo.presentation.gallery.GalleryScreen
import com.example.trazoatrazo.ui.theme.AppColors
import com.example.trazoatrazo.utils.categoryLabelFor
import kotlinx.coroutines.launch
import com.example.trazoatrazo.ui.background.DynamicBackground
import com.example.trazoatrazo.ui.background.LocalBackgroundConfig
import com.example.trazoatrazo.ui.components.LockedCapsuleOverlay
import com.example.trazoatrazo.ui.theme.LocalAppColors
import com.example.trazoatrazo.ui.theme.LocalUiTransparency
import com.example.trazoatrazo.utils.CapsuleUtils
import com.example.trazoatrazo.presentation.usage.AppUsageViewModel
import com.example.trazoatrazo.presentation.collectibles.AchievementsViewModel
import com.example.trazoatrazo.ui.components.EventInfoBox
import com.example.trazoatrazo.ui.components.UnlockBanner
import com.example.trazoatrazo.ui.components.UpdateNotesDialog
import com.example.trazoatrazo.utils.NotificationHelper
import com.example.trazoatrazo.utils.UnlockUtils
import java.util.Random
import com.example.trazoatrazo.ui.skin.LocalUiSkin
import com.example.trazoatrazo.ui.skin.SkinRole
import com.example.trazoatrazo.ui.skin.UiSkin
import com.example.trazoatrazo.ui.skin.skinDecoration
import androidx.compose.ui.draw.clipToBounds
import com.example.trazoatrazo.ui.skin.SkinAwareSurface
import com.example.trazoatrazo.ui.skin.skinMuted
import com.example.trazoatrazo.ui.skin.skinText
import com.example.trazoatrazo.ui.skin.LocalUiSkin
import com.example.trazoatrazo.ui.skin.skinAccent

// HomeScreen
@Composable
fun HomeScreen(
    viewModel: HomeViewModel = viewModel(),
    appUsageViewModel: AppUsageViewModel,
    achievementsViewModel: AchievementsViewModel = viewModel(),
    onDrawingClick: (categoryId: String, drawingId: String) -> Unit,
    onLetterClick:  () -> Unit,
    onSettingsClick: () -> Unit,
    onUpdateNotesClick: () -> Unit = {},
    onMyCreationsClick: () -> Unit,
    onColoringClick: () -> Unit,
    onCollectiblesClick: () -> Unit = {},
    onBoxesClick: () -> Unit = {},
    onAchievementsClick: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val achievementsUiState by achievementsViewModel.uiState.collectAsStateWithLifecycle()
    val transparency = LocalUiTransparency.current

    val currentLevel = achievementsUiState.collector.level
    val collectorLevelText = "Niv. ${currentLevel.level}: ${currentLevel.title}"

    // Racha de uso y notificaciones
    val daysOpenedCount by appUsageViewModel.daysOpenedCount.collectAsStateWithLifecycle()
    val notifiedIds     by appUsageViewModel.notifiedIds.collectAsStateWithLifecycle()
    val lastShownEventId by appUsageViewModel.lastShownEventId.collectAsStateWithLifecycle()

    val context = androidx.compose.ui.platform.LocalContext.current

    // Eventos
    LaunchedEffect(uiState.activeEvent?.id, lastShownEventId) {
        val event = uiState.activeEvent
        if (event != null && event.id != lastShownEventId) {
            viewModel.toggleEventInfo(true)
        }
    }

    LaunchedEffect(Unit) {
        appUsageViewModel.registerAppOpenToday()
    }

    // Desbloqueos
    LaunchedEffect(daysOpenedCount, notifiedIds) {
        val unlockedNow = UnlockUtils.currentlyUnlockedDrawingIds(daysOpenedCount)
        val pendingId = unlockedNow.firstOrNull { it !in notifiedIds }
        if (pendingId != null) {
            val requirement = UnlockUtils.findRequirementFor(pendingId)
            val drawingTitle = drawingCatalog.values.flatten().find { it.id == pendingId }?.title ?: "Nuevo dibujo"
            
            viewModel.setUnlockBanner(requirement?.unlockedMessage ?: "🌻 Nuevo recuerdo desbloqueado")
            NotificationHelper.showUnlockNotification(context, drawingTitle)
            appUsageViewModel.markAsNotified(pendingId)
        }
    }

    // Cápsulas
    LaunchedEffect(Unit, notifiedIds) {
        drawingCatalog.values.flatten().forEach { drawing ->
            if (drawing.capsuleId != null && !CapsuleUtils.isCapsuleLocked(drawing.id)) {
                if (drawing.id !in notifiedIds) {
                    NotificationHelper.showUnlockNotification(context, drawing.title)
                    appUsageViewModel.markAsNotified(drawing.id)
                }
            }
        }
    }

    // Animaciones
    val headerAnim  = remember { Animatable(0f) }
    val welcomeAnim = remember { Animatable(0f) }
    val tabsAnim    = remember { Animatable(0f) }

    LaunchedEffect(Unit) {
        headerAnim.animateTo( 1f, tween(700, easing = EaseOutBack))
        welcomeAnim.animateTo(1f, tween(550, easing = EaseOutCubic))
        tabsAnim.animateTo(   1f, tween(450, easing = EaseOutCubic))
    }

    val pagerState     = rememberPagerState(pageCount = { uiState.tabs.size })
    val coroutineScope = rememberCoroutineScope()
    var showCategories by rememberSaveable { mutableStateOf(false) }

    DynamicBackground(
        theme   = LocalAppColors.current.appTheme,
        config  = LocalBackgroundConfig.current,
        bgColor = AppColors.Vacio,
        eventOverride = uiState.activeEvent
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            HomeHeader(
                animValueProvider = { headerAnim.value },
                activeEvent       = uiState.activeEvent,
                streakCount       = daysOpenedCount,
                collectorLevel    = collectorLevelText,
                onSettingsClick   = onSettingsClick,
                onUpdateNotesClick = onUpdateNotesClick,
                onEventClick       = { viewModel.toggleEventInfo(true) },
                transparency      = transparency
            )

            uiState.unlockBannerMessage?.let { message ->
                UnlockBanner(
                    message     = message,
                    onDismissed = { viewModel.setUnlockBanner(null) }
                )
            }

            // Divider sutil reactivo
            Spacer(Modifier.height(8.dp))
            HorizontalDivider(
                thickness = 0.5.dp,
                color = LocalAppColors.current.reversa.copy(alpha = 0.1f),
                modifier = Modifier.padding(horizontal = 20.dp)
            )
            Spacer(Modifier.height(16.dp))

            WelcomeSection(
                message           = uiState.welcomeMessage,
                animValueProvider = { welcomeAnim.value },
                onMessageTap      = { viewModel.onMessageTap(AppColors.Sombra, uiState.activeEvent) },
                onEnvelopeTap     = onLetterClick,
                transparency      = transparency
            )

            AnimatedContent(
                targetState = showCategories,
                transitionSpec = {
                    (fadeIn(tween(400)) + scaleIn(initialScale = 0.92f)) togetherWith
                    (fadeOut(tween(300)) + scaleOut(targetScale = 0.92f))
                },
                label = "home_content_transition"
            ) { targetShowCategories ->
                if (!targetShowCategories) {
                    HomeMenu(
                        animValueProvider = { tabsAnim.value },
                        onMyCreationsClick = onMyCreationsClick,
                        onDrawingsClick = { showCategories = true },
                        onColoringClick = onColoringClick,
                        onCollectiblesClick = onCollectiblesClick,
                        onBoxesClick = onBoxesClick,
                        onAchievementsClick = onAchievementsClick,
                        transparency = transparency
                    )
                } else {
                    Column(modifier = Modifier.fillMaxSize()) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            HeaderActionButton(
                                content = { Text("⬅️", fontSize = 14.sp) },
                                onClick = { showCategories = false },
                                transparency = transparency
                            )
                            Text("Categorías de Dibujo", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = LocalAppColors.current.reversa)
                        }

                        CategoryTabRow(
                            tabs = uiState.tabs,
                            selectedIndex = pagerState.currentPage,
                            animValueProvider = { tabsAnim.value },
                            transparency = transparency,
                            onTabClick = { index ->
                                coroutineScope.launch { pagerState.animateScrollToPage(index) }
                            }
                        )

                        HorizontalPager(
                            state = pagerState,
                            modifier = Modifier.weight(1f),
                            key = { page -> page }
                        ) { page ->
                            val tab = uiState.tabs[page]
                            if (tab.categoryId == Routes.Category.GALLERY) {
                                GalleryScreen()
                            } else {
                                DrawingsPage(
                                    categoryId = tab.categoryId,
                                    activeEvent = uiState.activeEvent,
                                    daysOpenedCount = daysOpenedCount,
                                    onDrawingClick = onDrawingClick
                                )
                            }
                        }
                    }
                }
            }
        }

        val currentEvent = uiState.activeEvent
        if (uiState.showEventInfo && currentEvent != null) {
            EventInfoBox(
                event     = currentEvent,
                onDismiss = {
                    viewModel.toggleEventInfo(false)
                    appUsageViewModel.markEventAsShown(currentEvent.id)
                }
            )
        }

        val updateNotes = uiState.updateNotes
        if (uiState.showUpdateNotes && updateNotes != null) {
            UpdateNotesDialog(
                updateNotes = updateNotes,
                onDismiss   = viewModel::dismissUpdateNotes
            )
        }
    }
}

// ── COMPONENTES PRIVADOS ──────────────────────────────────────────────────────

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun HomeHeader(
    animValueProvider: () -> Float,
    activeEvent:       SpecialEvent?,
    streakCount:       Int,
    collectorLevel:    String = "Nivel 1",
    onSettingsClick:   () -> Unit,
    onUpdateNotesClick: () -> Unit,
    onEventClick:      () -> Unit,
    transparency:      Float
) {
    val appColors = LocalAppColors.current
    
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer {
                val scale = animValueProvider()
                scaleX = scale
                scaleY = scale
            }
            .padding(top = 48.dp, bottom = 10.dp, start = 16.dp, end = 16.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Fila Principal: Logo + Título + Botones de Acción
            Row(
                verticalAlignment     = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier              = Modifier.fillMaxWidth()
            ) {
                // Logo Box reactivo
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(
                            Brush.linearGradient(
                                colors = listOf(appColors.maldicion, appColors.dominio)
                            )
                        )
                        .drawWithContent {
                            drawContent()
                            drawRoundRect(
                                color = appColors.maldicion.copy(alpha = 0.5f),
                                cornerRadius = CornerRadius(14.dp.toPx()),
                                style = Stroke(2.dp.toPx())
                            )
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_recuerdos_logo_foreground),
                        contentDescription = null,
                        modifier = Modifier.size(50.dp)
                    )
                }

                // Título principal adaptable
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text          = "Trazo a Trazo",
                        fontSize      = 22.sp,
                        fontWeight    = FontWeight.Black,
                        color         = appColors.reversa,
                        letterSpacing = (-0.5).sp,
                        maxLines      = 1,
                        overflow      = TextOverflow.Ellipsis
                    )
                    Text(
                        text       = "Mi Rincón Creativo ✨",
                        fontSize   = 11.sp,
                        fontWeight = FontWeight.Medium,
                        color      = appColors.reversaSuave.copy(alpha = 0.7f),
                        maxLines   = 1,
                        overflow   = TextOverflow.Ellipsis
                    )
                }

                // Botones de acción principales
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    activeEvent?.let { event ->
                        HeaderActionButton(
                            content = { Text(event.bannerEmoji, fontSize = 16.sp) },
                            onClick = onEventClick,
                            transparency = transparency
                        )
                    }
                    
                    HeaderActionButton(
                        content = { Text("📜", fontSize = 16.sp) },
                        onClick = onUpdateNotesClick,
                        transparency = transparency
                    )

                    HeaderActionButton(
                        content = { Text("⚙️", fontSize = 16.sp) },
                        onClick = onSettingsClick,
                        transparency = transparency
                    )
                }
            }

            // Fila de Badges Informativos (Racha, Nivel Coleccionista, Versión) adaptables con FlowRow
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                // Badge 1: Racha
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(appColors.sombra.copy(alpha = 0.5f))
                        .drawWithContent {
                            drawContent()
                            drawRoundRect(
                                color = appColors.kiEspiritual.copy(alpha = 0.4f),
                                cornerRadius = CornerRadius(20.dp.toPx()),
                                style = Stroke(1.dp.toPx())
                            )
                        }
                        .padding(horizontal = 9.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = "🔥 Racha: $streakCount días",
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = appColors.kiEspiritual
                    )
                }

                // Badge 2: Nivel Coleccionista
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(appColors.sombra.copy(alpha = 0.5f))
                        .drawWithContent {
                            drawContent()
                            drawRoundRect(
                                color = Color(0xFFFFD700).copy(alpha = 0.5f),
                                cornerRadius = CornerRadius(20.dp.toPx()),
                                style = Stroke(1.dp.toPx())
                            )
                        }
                        .padding(horizontal = 9.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = "👑 $collectorLevel",
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFFFD700)
                    )
                }

                // Badge 3: Versión de la app
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(appColors.sombra.copy(alpha = 0.5f))
                        .clickWithSound(onClick = onUpdateNotesClick)
                        .padding(horizontal = 8.dp, vertical = 3.dp)
                ) {
                    Text(
                        text     = "📜 V 5.4",
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Bold,
                        color    = appColors.tecnica
                    )
                }
            }
        }
    }
}

@Composable
private fun HeaderActionButton(
    content: @Composable () -> Unit,
    onClick: () -> Unit,
    transparency: Float = 0f
) {
    val appColors = LocalAppColors.current
    Box(
        modifier = Modifier
            .size(36.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(appColors.sombra.copy(alpha = (1f - transparency).coerceIn(0f, 1f)))
            .drawWithContent {
                drawContent()
                if (transparency > 0f) {
                    drawRoundRect(
                        color = appColors.maldicion.copy(alpha = 0.3f * transparency),
                        cornerRadius = CornerRadius(10.dp.toPx()),
                        style = Stroke(1.2f)
                    )
                }
            }
            .clickWithSound(onClick = onClick),
        contentAlignment = Alignment.Center,
        content = { content() }
    )
}

@Composable
private fun HomeMenu(
    animValueProvider: () -> Float,
    onMyCreationsClick: () -> Unit,
    onDrawingsClick: () -> Unit,
    onColoringClick: () -> Unit,
    onCollectiblesClick: () -> Unit,
    onBoxesClick: () -> Unit,
    onAchievementsClick: () -> Unit = {},
    transparency: Float = 0f
) {
    val appColors = LocalAppColors.current
    val context = androidx.compose.ui.platform.LocalContext.current
    // Con un Super Tema activo hace falta más aire: los personajes asoman por arriba
    val hasSkin = LocalUiSkin.current != UiSkin.DEFAULT
    
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer { alpha = animValueProvider() }
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(
                    start = 16.dp,
                    end = 16.dp,
                    top = if (hasSkin) 32.dp else 10.dp,
                    bottom = if (hasSkin) 60.dp else 80.dp
                ),
            verticalArrangement = Arrangement.spacedBy(if (hasSkin) 26.dp else 12.dp)
        ) {
            // Botón Llamativo: Mis Creaciones
            SkinAwareSurface(
                modifier = Modifier.fillMaxWidth(),
                role = SkinRole.FEATURED,
                contentHeight = 100.dp,
                cornerRadius = 22.dp,
                contentPadding = PaddingValues(0.dp),
                onClick = onMyCreationsClick,
                defaultLook = { mod, inner ->
                    Box(
                        modifier = mod
                            .height(100.dp)
                            .clip(RoundedCornerShape(22.dp))
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(
                                        appColors.maldicion.copy(alpha = (0.9f * (1f - transparency)).coerceIn(0f, 1f)),
                                        appColors.expansion.copy(alpha = (0.9f * (1f - transparency)).coerceIn(0f, 1f))
                                    ),
                                    start = Offset(0f, 0f),
                                    end = Offset(1000f, 1000f)
                                )
                            )
                            .drawWithContent {
                                drawContent()
                                drawRoundRect(
                                    color = appColors.maldicion.copy(alpha = 0.6f),
                                    cornerRadius = CornerRadius(22.dp.toPx()),
                                    style = Stroke(2.dp.toPx())
                                )
                            }
                            .clickable { onMyCreationsClick() }
                    ) { inner() }
                }
            ) {
                Box(modifier = Modifier.fillMaxSize().clipToBounds()) {
                    // Decoración de fondo: Logo semi-transparente
                    Icon(
                        painter = painterResource(id = R.drawable.ic_recuerdos_logo_foreground),
                        contentDescription = null,
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .size(90.dp)
                            .offset(x = 12.dp, y = 12.dp)
                            .alpha(0.12f),
                        tint = skinText(appColors.reversa)
                    )

                    Row(
                        modifier = Modifier.fillMaxSize().padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(appColors.vacio.copy(alpha = 0.3f))
                                .padding(2.dp)
                                .background(appColors.vacio.copy(alpha = 0.1f), RoundedCornerShape(14.dp))
                                .padding(4.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.icono_mis_creaciones_home),
                                contentDescription = null,
                                modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(10.dp))
                            )
                        }
                        Spacer(Modifier.width(14.dp))
                        Column {
                            Text(
                                text = "Mis Creaciones",
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Black,
                                color = skinText(appColors.reversa),
                                letterSpacing = (-0.5).sp
                            )
                            Spacer(Modifier.height(2.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(modifier = Modifier.size(5.dp).clip(CircleShape).background(skinMuted(appColors.reversaSuave).copy(alpha = 0.7f)))
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = "Toca para ver tu galería personal",
                                    fontSize = 12.sp,
                                    color = skinMuted(appColors.reversaSuave.copy(alpha = 0.9f)),
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }

            // Divider "EXPLORA"
            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                Text(
                    text = "EXPLORA",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = appColors.reversa.copy(alpha = 0.3f),
                    letterSpacing = 2.sp
                )
                HorizontalDivider(
                    thickness = 0.5.dp,
                    color = appColors.reversa.copy(alpha = 0.1f),
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 80.dp)
                )
            }

            // Fila 1: Botones de exploración ("Dibujos" y "Colorear")
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                MenuSmallButton(
                    modifier = Modifier.weight(1f),
                    imageRes = R.drawable.icono_dibujos_home,
                    title = "Dibujos",
                    subtitle = "Crea tus propios dibujos",
                    accentColor = Color(0xFF4ADE80), // Verde
                    badgeText = "POPULAR",
                    enabled = true,
                    onClick = onDrawingsClick,
                    transparency = transparency
                )
                MenuSmallButton(
                    modifier = Modifier.weight(1f),
                    imageRes = R.drawable.icono_colorear_home,
                    title = "Colorear",
                    subtitle = "Dales vida a tus trazos",
                    accentColor = Color(0xFFF43F5E), // Rojo/Rosa
                    badgeText = "PARA TI",
                    enabled = true,
                    onClick = onColoringClick,
                    transparency = transparency
                )
            }

            // Fila 2: Cajas y Colección
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                MenuSmallButton(
                    modifier = Modifier.weight(1f),
                    imageRes = R.drawable.ic_launcher_foreground,
                    title = "Cajas",
                    subtitle = "Consigue nuevas figuras",
                    accentColor = Color(0xFFA855F7), // Violeta
                    badgeText = "NUEVO",
                    enabled = true,
                    onClick = onBoxesClick,
                    transparency = transparency
                )
                MenuSmallButton(
                    modifier = Modifier.weight(1f),
                    imageRes = R.drawable.icono_coleccion_home,
                    title = "Colección",
                    subtitle = "Descubre tus figuritas",
                    accentColor = Color(0xFF38BDF8), // Celeste
                    badgeText = "NUEVO",
                    enabled = true,
                    onClick = onCollectiblesClick,
                    transparency = transparency
                )
            }

            // Botón Dorado: Logros (Debajo de los 4 botones)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(100.dp)
                    .skinDecoration(SkinRole.FEATURED)
                    .clip(RoundedCornerShape(22.dp))
                    .background(
                        Brush.linearGradient(
                            colors = listOf(
                                Color(0xFFF59E0B).copy(alpha = (0.95f * (1f - transparency)).coerceIn(0.4f, 1f)),
                                Color(0xFFD97706).copy(alpha = (0.95f * (1f - transparency)).coerceIn(0.4f, 1f)),
                                Color(0xFFB8860B).copy(alpha = (0.95f * (1f - transparency)).coerceIn(0.4f, 1f))
                            ),
                            start = Offset(0f, 0f),
                            end = Offset(1000f, 1000f)
                        )
                    )
                    .drawWithContent {
                        drawContent()
                        drawRoundRect(
                            color = Color(0xFFFFD700).copy(alpha = 0.8f),
                            cornerRadius = CornerRadius(22.dp.toPx()),
                            style = Stroke(2.2f.dp.toPx())
                        )
                    }
                    .clickable { onAchievementsClick() }
            ) {
                // Decoración de fondo: Ícono trofeo semi-transparente
                Text(
                    text = "🏆",
                    fontSize = 70.sp,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .offset(x = 10.dp, y = 15.dp)
                        .alpha(0.18f)
                )

                Row(
                    modifier = Modifier.fillMaxSize().padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(56.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(Color(0xFF78350F).copy(alpha = 0.3f))
                            .padding(2.dp)
                            .background(Color(0xFFFEF3C7).copy(alpha = 0.2f), RoundedCornerShape(14.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("🏆", fontSize = 28.sp)
                    }
                    Spacer(Modifier.width(14.dp))
                    Column {
                        Text(
                            text = "Logros",
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Black,
                            color = Color(0xFFFFFBEB),
                            letterSpacing = (-0.5).sp
                        )
                        Spacer(Modifier.height(2.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(modifier = Modifier.size(5.dp).clip(CircleShape).background(Color(0xFFFEF3C7).copy(alpha = 0.8f)))
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = "Desbloquea insignias, trofeos y medallas",
                                fontSize = 12.sp,
                                color = Color(0xFFFEF3C7),
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(12.dp))
        }
    }
}

@Composable
private fun MenuSmallButton(
    modifier: Modifier = Modifier,
    imageRes: Int,
    title: String,
    subtitle: String,
    accentColor: Color,
    badgeText: String? = null,
    enabled: Boolean = true,
    onClick: () -> Unit,
    transparency: Float = 0f
) {
    val appColors = LocalAppColors.current
    val context = androidx.compose.ui.platform.LocalContext.current
    var isPressed by remember { mutableStateOf(false) }

    val effectiveAccent = if (enabled) accentColor else accentColor.copy(alpha = 0.65f)
    val buttonAlpha = if (enabled) 1f else 0.75f

    val scale by animateFloatAsState(
        targetValue = if (isPressed && enabled) 0.94f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "button_scale"
    )

    val infiniteTransition = rememberInfiniteTransition(label = "button_anim")
    val floatOffset by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = if (enabled) -2.5f else 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = EaseInOutSine),
            repeatMode = RepeatMode.Reverse
        ),
        label = "floatOffset"
    )

    val handleClick: () -> Unit = {
        if (enabled) onClick()
        else android.widget.Toast.makeText(context, "🔒 Sección disponible próximamente", android.widget.Toast.LENGTH_SHORT).show()
    }

    SkinAwareSurface(
        modifier = modifier.alpha(buttonAlpha),
        role = SkinRole.ACTION,
        contentHeight = 130.dp,
        cornerRadius = 20.dp,
        contentPadding = PaddingValues(12.dp),
        onClick = handleClick,
        defaultLook = { mod, inner ->
            Box(
                modifier = mod
                    .scale(scale)
                    .height(130.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(appColors.sombra.copy(alpha = (1f - transparency).coerceIn(0f, 1f)))
                    .drawWithContent {
                        drawContent()
                        val dotColor = effectiveAccent.copy(alpha = 0.08f)
                        val spacing = 12.dp.toPx()
                        repeat((size.width / spacing).toInt()) { x ->
                            repeat((size.height / spacing).toInt()) { y ->
                                drawCircle(dotColor, radius = 1.2.dp.toPx(), center = Offset(x * spacing + spacing / 2, y * spacing + spacing / 2))
                            }
                        }
                        drawRoundRect(
                            color = effectiveAccent.copy(alpha = 0.45f),
                            cornerRadius = CornerRadius(20.dp.toPx()),
                            style = Stroke(width = 2.5.dp.toPx())
                        )
                        drawRoundRect(
                            color = appColors.maldicion.copy(alpha = 0.15f),
                            cornerRadius = CornerRadius(20.dp.toPx()),
                            style = Stroke(width = 1.dp.toPx())
                        )
                    }
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = handleClick
                    )
                    .pointerInput(Unit) {
                        awaitPointerEventScope {
                            while (true) {
                                val event = awaitPointerEvent()
                                isPressed = event.type == PointerEventType.Press
                            }
                        }
                    }
                    .padding(12.dp)
            ) { inner() }
        }
    ) {
        // Decoración de fondo
        Box(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .size(50.dp)
                .offset(x = (-8).dp, y = 8.dp)
                .alpha(0.2f)
                .background(effectiveAccent, CircleShape)
        )

        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Box(
                modifier = Modifier
                    .offset(y = floatOffset.dp)
                    .size(48.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(effectiveAccent.copy(alpha = 0.25f), effectiveAccent.copy(alpha = 0.1f))
                        )
                    )
                    .drawWithContent {
                        drawContent()
                        drawRoundRect(
                            color = effectiveAccent.copy(alpha = 0.4f),
                            cornerRadius = CornerRadius(14.dp.toPx()),
                            style = Stroke(2.dp.toPx())
                        )
                    },
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = imageRes),
                    contentDescription = null,
                    modifier = Modifier.fillMaxSize().padding(6.dp).clip(RoundedCornerShape(8.dp))
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = title,
                    fontSize = 14.5.sp,
                    fontWeight = FontWeight.Black,
                    color = skinText(appColors.reversa),
                    letterSpacing = (-0.3).sp
                )
                Text(
                    text = subtitle,
                    fontSize = 10.sp,
                    color = skinMuted(appColors.reversaSuave.copy(alpha = 0.75f)),
                    lineHeight = 13.sp,
                    maxLines = 2,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        // Badge
        if (badgeText != null) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .clip(RoundedCornerShape(6.dp))
                    .background(effectiveAccent.copy(alpha = 0.2f))
                    .drawWithContent {
                        drawContent()
                        drawRoundRect(
                            color = effectiveAccent,
                            cornerRadius = CornerRadius(6.dp.toPx()),
                            style = Stroke(1.dp.toPx())
                        )
                    }
                    .padding(horizontal = 5.dp, vertical = 2.dp)
            ) {
                Text(
                    text = badgeText,
                    fontSize = 7.5.sp,
                    fontWeight = FontWeight.Black,
                    color = effectiveAccent
                )
            }
        }

        // Flecha / Candado abajo a la derecha
        Box(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .size(18.dp)
                .clip(CircleShape)
                .background(effectiveAccent.copy(alpha = 0.1f)),
            contentAlignment = Alignment.Center
        ) {
            Text(if (enabled) "→" else "🔒", color = effectiveAccent, fontSize = 9.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun WelcomeSection(
    message:           String,
    animValueProvider: () -> Float,
    onMessageTap:      () -> Unit,
    onEnvelopeTap:     () -> Unit,
    transparency:      Float = 0f
) {
    val appColors = LocalAppColors.current

    // Flotación del sobre
    val infiniteTransition = rememberInfiniteTransition(label = "envelope_float")
    val envelopeOffsetY by infiniteTransition.animateFloat(
        initialValue  = 0f,
        targetValue   = -9f,
        animationSpec = infiniteRepeatable(
            animation  = tween(2400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "envelopeY"
    )
    val envelopeRotation by infiniteTransition.animateFloat(
        initialValue  = -1.5f,
        targetValue   = 1.5f,
        animationSpec = infiniteRepeatable(
            animation  = tween(3200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "envelopeRot"
    )

    SkinAwareSurface(
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer { alpha = animValueProvider() }
            .padding(horizontal = 16.dp),
        role = SkinRole.FEATURED,
        contentMinHeight = 110.dp,
        cornerRadius = 24.dp,
        contentPadding = PaddingValues(0.dp),
        onClick = onMessageTap,
        defaultLook = { mod, inner ->
            Box(
                modifier = mod
                    .heightIn(min = 110.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                appColors.sombra.copy(alpha = (1f - transparency).coerceIn(0.35f, 1f)),
                                appColors.dominio.copy(alpha = (1f - transparency).coerceIn(0.45f, 1f))
                            )
                        )
                    )
                    .clickable(onClick = onMessageTap)
            ) { inner() }
        }
    ) {
        if (LocalUiSkin.current == UiSkin.DEFAULT) {
        Canvas(modifier = Modifier.matchParentSize()) {
            val random = Random(123)
            repeat(30) {
                drawCircle(
                    color = Color.White.copy(alpha = random.nextFloat() * 0.45f),
                    radius = random.nextFloat() * 1.5f.dp.toPx(),
                    center = Offset(random.nextFloat() * size.width, random.nextFloat() * size.height)
                )
            }
        }
            }

        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(skinAccent(appColors.maldicion)))
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "MENSAJE DEL DÍA",
                        fontSize = 10.sp,
                        color = skinText(appColors.reversa).copy(alpha = 0.7f),
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
                }
                Spacer(Modifier.height(6.dp))

                // Tamaño de letra adaptativo para garantizar lectura de mensajes largos sin recortes
                val textSize = if (message.length > 90) 12.sp else if (message.length > 55) 13.sp else 14.sp
                val textLineHeight = if (message.length > 90) 15.sp else if (message.length > 55) 16.5.sp else 17.5.sp

                Text(
                    text = message,
                    color = skinText(appColors.reversa),
                    fontSize = textSize,
                    fontWeight = FontWeight.ExtraBold,
                    maxLines = 6,
                    overflow = TextOverflow.Ellipsis,
                    lineHeight = textLineHeight
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = "Toca para cambiar →",
                    fontSize = 10.sp,
                    color = skinText(appColors.reversa).copy(alpha = 0.5f)
                )
            }

            Spacer(Modifier.width(8.dp))

            Box(
                modifier = Modifier
                    .size(64.dp)
                    .offset { IntOffset(0, envelopeOffsetY.dp.roundToPx()) }
                    .graphicsLayer { rotationZ = envelopeRotation }
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication        = null,
                        onClick           = onEnvelopeTap
                    ),
                contentAlignment = Alignment.Center
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val w   = size.width
                    val h   = size.height
                    val pad = 8f

                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(appColors.maldicion.copy(alpha = 0.25f), Color.Transparent),
                            center = Offset(w / 2f, h / 2f),
                            radius = w * 0.65f
                        ),
                        radius = w * 0.65f,
                        center = Offset(w / 2f, h / 2f)
                    )

                    val bodyTop  = h * 0.25f
                    val bodyLeft = pad
                    val bodyW    = w - pad * 2
                    val bodyH    = h * 0.62f

                    drawRoundRect(
                        brush        = Brush.linearGradient(
                            colors = listOf(appColors.sombra, appColors.dominio),
                            start  = Offset(0f, bodyTop),
                            end    = Offset(0f, bodyTop + bodyH)
                        ),
                        topLeft      = Offset(bodyLeft, bodyTop),
                        size         = Size(bodyW, bodyH),
                        cornerRadius = CornerRadius(10f)
                    )

                    drawRoundRect(
                        color        = appColors.maldicion.copy(alpha = 0.55f),
                        topLeft      = Offset(bodyLeft, bodyTop),
                        size         = Size(bodyW, bodyH),
                        cornerRadius = CornerRadius(10f),
                        style        = Stroke(width = 1.5f.dp.toPx())
                    )

                    val flapPath = Path().apply {
                        moveTo(bodyLeft + 2f, bodyTop + 2f)
                        lineTo(w / 2f, bodyTop + bodyH * 0.44f)
                        lineTo(bodyLeft + bodyW - 2f, bodyTop + 2f)
                    }
                    drawPath(flapPath, color = appColors.expansion.copy(alpha = 0.85f), style = Stroke(2.2f.dp.toPx()))

                    val hx  = w / 2f
                    val hy  = bodyTop + bodyH * 0.68f
                    val hr  = 5.5f.dp.toPx()
                    drawCircle(appColors.kiEspiritual, hr, Offset(hx - hr * 0.55f, hy - hr * 0.1f))
                    drawCircle(appColors.kiEspiritual, hr, Offset(hx + hr * 0.55f, hy - hr * 0.1f))
                    val heartFill = Path().apply {
                        moveTo(hx - hr * 1.15f, hy + hr * 0.2f)
                        lineTo(hx, hy + hr * 1.5f)
                        lineTo(hx + hr * 1.15f, hy + hr * 0.2f)
                        close()
                    }
                    drawPath(heartFill, color = appColors.kiEspiritual)
                }
            }
        }
    }
}

@Composable
private fun CategoryTabRow(
    tabs:              List<TabInfo>,
    selectedIndex:     Int,
    animValueProvider: () -> Float,
    onTabClick:        (Int) -> Unit,
    transparency:      Float = 0f
) {
    val scrollState = rememberScrollState()

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer { alpha = animValueProvider() }
            .background(LocalAppColors.current.sombra.copy(alpha = (1f - transparency).coerceIn(0f, 1f)))
            .horizontalScroll(scrollState)
            .padding(horizontal = 16.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(20.dp),
        verticalAlignment     = Alignment.CenterVertically
    ) {
        tabs.forEachIndexed { index, tab ->
            val isSelected = index == selectedIndex

            val bgColor by animateColorAsState(
                targetValue   = if (isSelected) {
                    val baseAlpha = 0.22f
                    tab.accentColor.copy(alpha = (baseAlpha * (1f - transparency)).coerceIn(0f, 1f))
                } else Color.Transparent,
                animationSpec = tween(220),
                label = "tabBg_$index"
            )
            val labelColor by animateColorAsState(
                targetValue   = if (isSelected) tab.accentColor else LocalAppColors.current.eco,
                animationSpec = tween(220),
                label = "tabLabel_$index"
            )
            val tabScale by animateFloatAsState(
                targetValue   = if (isSelected) 1.08f else 1f,
                animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
                label = "tabScale_$index"
            )

            Column(
                modifier = Modifier
                    .scale(tabScale)
                    .clip(RoundedCornerShape(13.dp))
                    .background(bgColor)
                    .drawWithContent {
                        drawContent()
                        if (isSelected && transparency > 0f) {
                            drawRoundRect(
                                color = tab.accentColor.copy(alpha = 0.4f * transparency),
                                cornerRadius = CornerRadius(13.dp.toPx()),
                                style = Stroke(1f)
                            )
                        }
                    }
                    .clickable { onTabClick(index) }
                    .padding(horizontal = 9.dp, vertical = 7.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(tab.emoji, fontSize = 19.sp)
                Text(
                    text       = tab.label,
                    fontSize   = 9.sp,
                    color      = labelColor,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                    maxLines   = 1
                )
                Box(
                    modifier = Modifier
                        .height(3.dp)
                        .width(if (isSelected) 18.dp else 0.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(tab.accentColor)
                )
            }
        }
    }
}

@Composable
private fun DrawingsPage(
    categoryId:     String,
    activeEvent:    SpecialEvent?,
    daysOpenedCount: Int,
    onDrawingClick: (categoryId: String, drawingId: String) -> Unit
) {
    val drawings = drawingCatalog[categoryId] ?: emptyList()
    var lockedCapsuleToShow by remember { mutableStateOf<TimeCapsule?>(null) }

    val eventDrawing = remember(activeEvent?.id, categoryId) {
        val event = activeEvent
        if (event != null && event.temporaryDrawingCategoryId == categoryId) {
            drawingCatalog[categoryId]?.firstOrNull { it.id == event.temporaryDrawingId }
        } else null
    }

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            contentPadding      = PaddingValues(horizontal = 18.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            eventDrawing?.let { drawing ->
                item {
                    DrawingCard(
                        emoji         = drawing.emoji,
                        title         = drawing.title,
                        description   = activeEvent?.bannerMessage ?: drawing.description,
                        categoryId    = categoryId,
                        accentColor   = activeEvent?.accentColor ?: drawing.accentColor,
                        categoryLabel = "Destacado",
                        isNew         = true,
                        onClick       = { onDrawingClick(categoryId, drawing.id) }
                    )
                }
            }

            itemsIndexed(
                items = drawings,
                key   = { _: Int, drawing: DrawingItem -> drawing.id }
            ) { _: Int, drawing: DrawingItem ->
                val capsule = remember(drawing.capsuleId) {
                    drawing.capsuleId?.let { CapsuleUtils.findCapsuleById(it) }
                }
                val isCapsuleLockedNow = capsule != null &&
                        CapsuleUtils.isCapsuleLocked(drawing.id)
                val capsuleDaysRemaining = if (isCapsuleLockedNow)
                    CapsuleUtils.daysRemainingFor(drawing.id) else 0L

                val requirement = remember(drawing.id) {
                    UnlockUtils.findRequirementFor(drawing.id)
                }
                val isRaceLockedNow = remember(requirement, daysOpenedCount) {
                    requirement != null && daysOpenedCount < requirement.requiredDaysOpened
                }
                val raceDaysRemaining = remember(requirement, daysOpenedCount) {
                    (requirement?.let { it.requiredDaysOpened - daysOpenedCount } ?: 0)
                        .coerceAtLeast(0)
                }

                DrawingCard(
                    emoji                = drawing.emoji,
                    title                = drawing.title,
                    description          = drawing.description,
                    categoryId           = categoryId,
                    accentColor          = drawing.accentColor,
                    categoryLabel        = categoryLabelFor(categoryId),
                    isNew                = drawing.isNew,
                    isCapsule            = drawing.capsuleId != null,
                    isRace               = requirement != null,
                    isCapsuleLocked      = isCapsuleLockedNow,
                    capsuleDaysRemaining = capsuleDaysRemaining,
                    isRaceLocked         = isRaceLockedNow,
                    raceDaysRemaining    = raceDaysRemaining,
                    onClick              = { onDrawingClick(categoryId, drawing.id) },
                    onLockedClick        = {
                        if (isCapsuleLockedNow) lockedCapsuleToShow = capsule
                    }
                )
            }
            item { Spacer(Modifier.height(20.dp)) }
        }

        lockedCapsuleToShow?.let { capsule ->
            LockedCapsuleOverlay(
                capsule = capsule,
                onBack  = { lockedCapsuleToShow = null }
            )
        }
    }
}
