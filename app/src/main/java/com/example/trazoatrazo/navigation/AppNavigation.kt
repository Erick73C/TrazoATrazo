package com.example.trazoatrazo.navigation

import android.widget.Toast
import androidx.activity.compose.BackHandler
import com.example.trazoatrazo.drawings.flowers.RosaScreen
import com.example.trazoatrazo.drawings.flowers.TulipanScreen
import com.example.trazoatrazo.drawings.animals.PerritoScreen
import com.example.trazoatrazo.drawings.animals.CamaleonScreen
import com.example.trazoatrazo.drawings.animals.AxoloteScreen
import com.example.trazoatrazo.drawings.spring.MariquitaScreen
import com.example.trazoatrazo.drawings.spring.ButterflyScreen
import com.example.trazoatrazo.drawings.spring.CherryTreeScreen
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.trazoatrazo.domain.data.CoinRewardNotifier
import com.example.trazoatrazo.drawings.animals.CatBlackScreen
import com.example.trazoatrazo.drawings.animals.TurtleScreen
import com.example.trazoatrazo.drawings.flowers.FlowerScreen
import com.example.trazoatrazo.drawings.flowers.GirasolScreen
import com.example.trazoatrazo.drawings.flowers.ImprovedSunflowerScreen
import com.example.trazoatrazo.drawings.shapes.BatmanScreen
import com.example.trazoatrazo.drawings.shapes.HarleyScreen
import com.example.trazoatrazo.drawings.shapes.TrofeoScreen
import com.example.trazoatrazo.drawings.shapes.HeartScreen
import com.example.trazoatrazo.drawings.special.EnvelopeScreen
import com.example.trazoatrazo.drawings.special.BirthdayCakeScreen
import com.example.trazoatrazo.drawings.special.LetterContentScreen
import com.example.trazoatrazo.drawings.special.PixelEditorScreen
import com.example.trazoatrazo.drawings.winter.ChristmasTreeScreen
import com.example.trazoatrazo.drawings.winter.SnowflakeScreen
import com.example.trazoatrazo.drawings.winter.SnowmanScreen
import com.example.trazoatrazo.presentation.home.HomeScreen
import com.example.trazoatrazo.presentation.pixeleditor.MyCreationsScreen
import com.example.trazoatrazo.presentation.pixeleditor.PixelArtReplayScreen
import com.example.trazoatrazo.presentation.pixeleditor.PixelArtViewModel
import com.example.trazoatrazo.presentation.settings.SettingsScreen
import com.example.trazoatrazo.presentation.settings.SettingsViewModel
import com.example.trazoatrazo.presentation.usage.AppUsageViewModel
import com.example.trazoatrazo.ui.theme.LocalAppColors
import com.example.trazoatrazo.ui.background.LocalBackgroundConfig
import com.example.trazoatrazo.ui.components.LockedCapsuleOverlay
import com.example.trazoatrazo.ui.theme.LocalAppFont
import com.example.trazoatrazo.ui.theme.LocalMessageStyle
import com.example.trazoatrazo.ui.theme.themeColorSchemeFor
import com.example.trazoatrazo.ui.theme.typographyFor
import com.example.trazoatrazo.utils.CapsuleUtils
import com.example.trazoatrazo.utils.UnlockUtils
import com.example.trazoatrazo.presentation.loading.AppLoadingScreen
import com.example.trazoatrazo.drawings.special.ColoringEditorScreen
import com.example.trazoatrazo.presentation.collectibles.AchievementsScreen
import com.example.trazoatrazo.presentation.collectibles.AchievementsViewModel
import com.example.trazoatrazo.presentation.coloring.ColoringListScreen
import com.example.trazoatrazo.presentation.coloring.ColoringViewModel
import com.example.trazoatrazo.presentation.collectibles.CollectionShelfScreen
import com.example.trazoatrazo.presentation.collectibles.CollectionDetailScreen
import com.example.trazoatrazo.presentation.collectibles.CollectionViewModel
import com.example.trazoatrazo.presentation.collectibles.BoxesInventoryScreen
import com.example.trazoatrazo.presentation.collectibles.BoxOpeningScreen
import com.example.trazoatrazo.presentation.collectibles.BoxViewModel
import com.example.trazoatrazo.presentation.collectibles.ShopScreen
import com.example.trazoatrazo.presentation.notes.UpdateNotesHistoryScreen
import com.example.trazoatrazo.ui.components.FigureGrantedDialog
import com.example.trazoatrazo.presentation.skins.SkinsViewModel
import com.example.trazoatrazo.ui.skin.LocalUiSkin

@Composable
fun AppNavigation(
    navController: NavHostController = rememberNavController()
) {
    val settingsViewModel: SettingsViewModel = viewModel()
    val selectedTheme by settingsViewModel.selectedTheme.collectAsStateWithLifecycle()
    val themeReady by settingsViewModel.themeReady.collectAsStateWithLifecycle()
    val backgroundConfig by settingsViewModel.backgroundConfig.collectAsStateWithLifecycle()
    val selectedFont by settingsViewModel.selectedFont.collectAsStateWithLifecycle()
    val selectedMessageStyle by settingsViewModel.selectedMessageStyle.collectAsStateWithLifecycle()
    val pixelArtViewModel: PixelArtViewModel = viewModel()
    val appUsageViewModel: AppUsageViewModel = viewModel()
    val coloringViewModel: ColoringViewModel = viewModel()
    val collectionViewModel: CollectionViewModel = viewModel()
    val achievementsViewModel: AchievementsViewModel = viewModel()
    val achievementsState by achievementsViewModel.uiState.collectAsStateWithLifecycle()
    val skinsViewModel: SkinsViewModel = viewModel()
    val selectedSkin by skinsViewModel.selectedSkin.collectAsStateWithLifecycle()

    val figureGranted by collectionViewModel.figureGranted.collectAsState()
    figureGranted?.let { event ->
        FigureGrantedDialog(event, onDismiss = collectionViewModel::clearFigureGranted)
    }

    val context = LocalContext.current

    LaunchedEffect(Unit) {
        CoinRewardNotifier.events.collect { msg ->
            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
        }
    }
    val boxViewModel: BoxViewModel = viewModel()

    // Evita que themeReady (que suele llegar rápido) corte la animación
    // a medio camino.
    var loadingAnimationFinished by remember { mutableStateOf(false) }

    CompositionLocalProvider(
        LocalAppColors provides themeColorSchemeFor(selectedTheme),
        LocalBackgroundConfig provides backgroundConfig,
        LocalAppFont provides selectedFont,
        LocalMessageStyle provides selectedMessageStyle,
        LocalUiSkin provides selectedSkin
    ) {
        MaterialTheme(
            typography = typographyFor(selectedFont)
        ) {
            if (!themeReady || !loadingAnimationFinished) {
                AppLoadingScreen(
                    onFinished = { loadingAnimationFinished = true }
                )
            } else {
                NavHost(
                    navController = navController,
                    startDestination = Routes.HOME
                ) {
                    composable(Routes.HOME) {
                        HomeScreen(
                            appUsageViewModel = appUsageViewModel,
                            achievementsViewModel = achievementsViewModel,
                            onDrawingClick = { categoryId, drawingId ->
                                navController.navigate(Routes.drawing(categoryId, drawingId))
                            },
                            onLetterClick = { navController.navigate(Routes.LETTER) },
                            onSettingsClick = { navController.navigate(Routes.SETTINGS) },
                            onUpdateNotesClick = { navController.navigate(Routes.UPDATE_NOTES) },
                            onMyCreationsClick = { navController.navigate(Routes.MY_CREATIONS) },
                            onColoringClick = { navController.navigate(Routes.COLORING_LIST) },
                            onCollectiblesClick = { navController.navigate(Routes.COLLECTIBLES) },
                            onBoxesClick = { navController.navigate(Routes.BOXES) },
                            onAchievementsClick = { navController.navigate(Routes.ACHIEVEMENTS) }
                        )
                    }

                    composable(Routes.UPDATE_NOTES) {
                        UpdateNotesHistoryScreen(
                            onBack = { navController.popBackStack() }
                        )
                    }

                    composable(Routes.COLLECTIBLES) {
                        CollectionShelfScreen(
                            viewModel = collectionViewModel,
                            hasClaimable = achievementsState.claimableCount > 0,
                            collectorLevel = achievementsState.collector.level,
                            onBack = { navController.popBackStack() },
                            onCollectionClick = { collectionId ->
                                navController.navigate(Routes.collectionDetail(collectionId))
                            },
                            onAchievementsClick = { navController.navigate(Routes.ACHIEVEMENTS) }
                        )
                    }

                    composable(Routes.ACHIEVEMENTS) {
                        AchievementsScreen(
                            viewModel = achievementsViewModel,
                            onBack = { navController.popBackStack() }
                        )
                    }

                    composable(
                        route = Routes.COLLECTION_DETAIL,
                        arguments = listOf(navArgument("collectionId") {
                            type = NavType.StringType
                        })
                    ) { backStackEntry ->
                        val collectionId = backStackEntry.arguments?.getString("collectionId") ?: ""
                        CollectionDetailScreen(
                            collectionId = collectionId,
                            viewModel = collectionViewModel,
                            onBack = { navController.popBackStack() }
                        )
                    }

                    composable(Routes.BOXES) {
                        BoxesInventoryScreen(
                            viewModel = boxViewModel,
                            onBack = { navController.popBackStack() },
                            onOpenBox = { boxId -> navController.navigate(Routes.boxOpening(boxId)) },
                            onShopClick = { navController.navigate(Routes.SHOP) }
                        )
                    }

                    composable(Routes.SHOP) {
                        ShopScreen(
                            viewModel = boxViewModel,
                            onBack = { navController.popBackStack() }
                        )
                    }

                    composable(
                        route = Routes.BOX_OPENING,
                        arguments = listOf(navArgument("boxId") { type = NavType.StringType })
                    ) { backStackEntry ->
                        val boxId = backStackEntry.arguments?.getString("boxId") ?: ""
                        BoxOpeningScreen(
                            boxId = boxId,
                            viewModel = boxViewModel,
                            onBack = { navController.popBackStack() }
                        )
                    }

                    composable(Routes.DRAWING) { backStackEntry: NavBackStackEntry ->
                        val categoryId = backStackEntry.arguments?.getString("categoryId") ?: ""
                        val drawingId = backStackEntry.arguments?.getString("drawingId") ?: ""

                        // Gate defensivo de Cápsulas del Tiempo
                        // Si este drawingId pertenece a una cápsula que aún no se desbloquea,
                        // se muestra el candado en vez de la pantalla real, sin importar
                        // por dónde se llegó aquí (tap normal, back-stack
                        val lockedCapsule = remember(drawingId) {
                            CapsuleUtils.findCapsuleFor(drawingId)
                                ?.takeIf { CapsuleUtils.isCapsuleLocked(drawingId) }
                        }

                        if (lockedCapsule != null) {
                            LockedCapsuleOverlay(
                                capsule = lockedCapsule,
                                onBack = { navController.popBackStack() }
                            )
                            return@composable
                        }

                        val daysOpenedCount by appUsageViewModel.daysOpenedCount.collectAsStateWithLifecycle()
                        val isRaceLocked = remember(drawingId, daysOpenedCount) {
                            UnlockUtils.isDrawingLocked(drawingId, daysOpenedCount)
                        }

                        if (isRaceLocked) {
                            LaunchedEffect(Unit) { navController.popBackStack() }
                            return@composable
                        }

                        val onDrawingBack: () -> Unit = {
                            // Solo se otorga si el dibujo no está bloqueado
                            if (lockedCapsule == null && !isRaceLocked) {
                                collectionViewModel.grantFigureForDrawing(drawingId)
                            }
                            navController.popBackStack()
                        }
                        BackHandler(onBack = onDrawingBack)

                        when (categoryId) {
                            Routes.Category.FLOWERS -> when (drawingId) {
                                Routes.Drawings.GIRASOL -> GirasolScreen(onBack = onDrawingBack)
                                Routes.Drawings.FLORES -> FlowerScreen(onBack = { navController.popBackStack() })
                                Routes.Drawings.ROSA -> RosaScreen(onBack = { navController.popBackStack() })
                                Routes.Drawings.TULIPAN -> TulipanScreen(onBack = { navController.popBackStack() })
                                Routes.Drawings.IMPROVED_SUNFLOWER -> ImprovedSunflowerScreen(onBack = { navController.popBackStack() })
                            }

                            Routes.Category.CARTOONS -> when (drawingId) {
                                Routes.Drawings.HEART -> HeartScreen(onBack = { navController.popBackStack() })
                                Routes.Drawings.BATMAN -> BatmanScreen(onBack = onDrawingBack)
                                Routes.Drawings.TROFEO -> TrofeoScreen(onBack = { navController.popBackStack() })
                                Routes.Drawings.HARLEY -> HarleyScreen(onBack = onDrawingBack)
                            }

                            Routes.Category.ANIMALS -> when (drawingId) {
                                Routes.Drawings.TURTLE -> TurtleScreen(onBack = onDrawingBack)
                                Routes.Drawings.PERRITO -> PerritoScreen(onBack = { navController.popBackStack() })
                                Routes.Drawings.CAMALEON -> CamaleonScreen(onBack = { navController.popBackStack() })
                                Routes.Drawings.AXOLOTE -> AxoloteScreen(onBack = { navController.popBackStack() })
                                Routes.Drawings.CAT_BLACK -> CatBlackScreen(onBack = onDrawingBack)
                                Routes.Drawings.BUTTERFLY -> ButterflyScreen(onBack = onDrawingBack)
                                Routes.Drawings.SNOWMAN -> SnowmanScreen(onBack = onDrawingBack)
                            }

                            Routes.Category.SPECIAL -> when (drawingId) {
                                Routes.Drawings.carta -> EnvelopeScreen(
                                    onBack = { navController.popBackStack() },
                                    onReadLetter = { navController.navigate(Routes.LETTER_CONTENT) }
                                )

                                Routes.Drawings.PIXEL_EDITOR -> PixelEditorScreen(
                                    viewModel = pixelArtViewModel,
                                    onBack = { navController.popBackStack() },
                                    onReplay = { id -> navController.navigate(Routes.pixelReplay(id.toString())) }
                                )

                                Routes.Drawings.BIRTHDAY_CAKE -> BirthdayCakeScreen(onBack = { navController.popBackStack() })
                            }

                            Routes.Category.SPRING -> when (drawingId) {
                                Routes.Drawings.CHERRY_TREE -> CherryTreeScreen(onBack = { navController.popBackStack() })
                                Routes.Drawings.MARIQUITA -> MariquitaScreen(onBack = { navController.popBackStack() })
                                Routes.Drawings.BUTTERFLY -> ButterflyScreen(onBack = { navController.popBackStack() })
                            }

                            Routes.Category.WINTER -> when (drawingId) {
                                Routes.Drawings.SNOWMAN -> SnowmanScreen(onBack = { navController.popBackStack() })
                                Routes.Drawings.CHRISTMAS_TREE -> ChristmasTreeScreen(onBack = { navController.popBackStack() })
                                Routes.Drawings.COPONIEVE -> SnowflakeScreen(onBack = { navController.popBackStack() })
                            }
                        }
                    }

                    composable(Routes.LETTER) { LetterContentScreen(onBack = { navController.popBackStack() }) }
                    composable(Routes.LETTER_CONTENT) { LetterContentScreen(onBack = { navController.popBackStack() }) }
                    composable(Routes.SETTINGS) {
                        SettingsScreen(
                            viewModel = settingsViewModel,
                            skinsViewModel = skinsViewModel,
                            onBack = { navController.popBackStack() }
                        )
                    }

                    // ── "Mis Creaciones" + Editor de píxeles ──────────────────────
                    composable(Routes.MY_CREATIONS) {
                        MyCreationsScreen(
                            viewModel = pixelArtViewModel,
                            onBack = { navController.popBackStack() },
                            onNewCreation = { navController.navigate(Routes.PIXEL_EDITOR_NEW) },
                            onOpenCreation = { id ->
                                navController.navigate(
                                    Routes.pixelEditorEdit(
                                        id.toString()
                                    )
                                )
                            },
                            onReplay = { id -> navController.navigate(Routes.pixelReplay(id.toString())) }
                        )
                    }

                    composable(Routes.PIXEL_EDITOR_NEW) {
                        PixelEditorScreen(
                            viewModel = pixelArtViewModel,
                            onBack = { navController.popBackStack() },
                            onReplay = { id -> navController.navigate(Routes.pixelReplay(id.toString())) }
                        )
                    }

                    composable(
                        route = Routes.PIXEL_EDITOR_EDIT,
                        arguments = listOf(navArgument("artworkId") { type = NavType.StringType })
                    ) { backStackEntry ->
                        PixelEditorScreen(
                            viewModel = pixelArtViewModel,
                            existingArtworkId = backStackEntry.arguments?.getString("artworkId")
                                ?.toLongOrNull(),
                            onBack = { navController.popBackStack() },
                            onReplay = { id -> navController.navigate(Routes.pixelReplay(id.toString())) }
                        )
                    }

                    composable(
                        route = Routes.PIXEL_REPLAY,
                        arguments = listOf(navArgument("artworkId") { type = NavType.StringType })
                    ) { backStackEntry ->
                        val id = backStackEntry.arguments?.getString("artworkId")?.toLongOrNull()

                        if (id != null) {
                            PixelArtReplayScreen(
                                drawingId = id,
                                viewModel = pixelArtViewModel,
                                onBack = { navController.popBackStack() }
                            )
                        } else {
                            LaunchedEffect(Unit) { navController.popBackStack() }
                        }
                    }

                    // ── "Colorear" — lista + editor ────────────────────────────────
                    composable(Routes.COLORING_LIST) {
                        ColoringListScreen(
                            viewModel = coloringViewModel,
                            appUsageViewModel = appUsageViewModel,
                            onBack = { navController.popBackStack() },
                            onDrawingClick = { drawingId ->
                                navController.navigate(Routes.coloringEditor(drawingId))
                            }
                        )
                    }

                    composable(
                        route = Routes.COLORING_EDITOR,
                        arguments = listOf(navArgument("drawingId") { type = NavType.StringType })
                    ) { backStackEntry ->
                        val drawingId = backStackEntry.arguments?.getString("drawingId")

                        if (drawingId != null) {
                            ColoringEditorScreen(
                                drawingId = drawingId,
                                viewModel = coloringViewModel,
                                onBack = { navController.popBackStack() }
                            )
                        } else {
                            LaunchedEffect(Unit) { navController.popBackStack() }
                        }
                    }
                }
            }
        }

    }
}
