package com.example.trazoatrazo.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

// Modelo de esquema de colores
@Immutable
data class ThemeColorScheme(
    val appTheme: AppTheme,
    // Fondos
    val vacio:        Color,
    val sombra:       Color,
    val dominio:      Color,
    // Primarios
    val maldicion:    Color,
    val tecnica:      Color,
    val kiEspiritual: Color,
    // Secundarios
    val expansion:    Color,
    val eco:          Color,
    val sukuna:       Color,
    // Texto
    val reversa:      Color,
    val reversaSuave: Color,
    // Categorías
    val flowersBg:      Color,
    val flowersAccent:  Color,
    val cartoonsBg:     Color,
    val cartoonsAccent: Color,
    val animalsBg:      Color,
    val animalsAccent:  Color,
    val springBg:       Color,
    val springAccent:   Color,
    val winterBg:       Color,
    val winterAccent:   Color
)

// ── Función helper ────────────────────────────────────────────────────────────
fun themeColorSchemeFor(theme: AppTheme): ThemeColorScheme = when (theme) {
    AppTheme.JJK_DARK      -> jjkDarkScheme
    AppTheme.MIDNIGHT_BLUE -> midnightBlueScheme
    AppTheme.FOREST        -> forestScheme
    AppTheme.AMBER         -> amberScheme
    AppTheme.CRIMSON       -> crimsonScheme
    AppTheme.SAKURA_NIGHT  -> sakuraNightScheme
    AppTheme.SPRING_GARDEN -> springGardenScheme
    AppTheme.SUMMER_SUN    -> summerSunScheme
    AppTheme.AUTUMN_LEAVES -> autumnLeavesScheme
    AppTheme.WINTER_SNOW   -> winterSnowScheme
    AppTheme.VALENTINE     -> valentineScheme
    AppTheme.CYBERPUNK     -> cyberpunkScheme
    AppTheme.GOLDEN_NIGHT  -> goldenNightScheme
    AppTheme.OCEAN_TIDE    -> oceanTideScheme
    AppTheme.RUBY_RED      -> rubyRedScheme
    AppTheme.SUNSET_PARTY  -> sunsetPartyScheme
    AppTheme.NEON_GALAXY   -> neonGalaxyScheme
    AppTheme.SPACE_MINT    -> spaceMintScheme
    AppTheme.VOLCANO       -> volcanoScheme
    AppTheme.MIDNIGHT_PURPLE -> midnightPurplePurpleScheme
    AppTheme.LIME_CYBER     -> limeCyberScheme
    AppTheme.FROST_LAVENDER -> frostLavenderScheme
}

// ─────────────────────────────────────────────────────────────────────────────
// ── 1. JJK OSCURO (morado · default actual) ───────────────────────────────────
// ─────────────────────────────────────────────────────────────────────────────
val jjkDarkScheme = ThemeColorScheme(
    appTheme = AppTheme.JJK_DARK,
    vacio        = Color(0xFF0A0A0A),
    sombra       = Color(0xFF141414),
    dominio      = Color(0xFF1E1E2E),
    maldicion    = Color(0xFF6B21A8),
    tecnica      = Color(0xFF9333EA),
    kiEspiritual = Color(0xFFC8A8F0),
    expansion    = Color(0xFF2D1B69),
    eco          = Color(0xFF7B6A9A),
    sukuna       = Color(0xFFB91C1C),
    reversa      = Color(0xFFEAEAEA),
    reversaSuave = Color(0xFFAAAAAA),
    flowersBg      = Color(0xFF1A1225),
    flowersAccent  = Color(0xFF9333EA),
    cartoonsBg     = Color(0xFF1A1A10),
    cartoonsAccent = Color(0xFFB45309),
    animalsBg      = Color(0xFF0F1A12),
    animalsAccent  = Color(0xFF16A34A),
    springBg       = Color(0xFF0F1A12),
    springAccent   = Color(0xFF22C55E),
    winterBg       = Color(0xFF0F1625),
    winterAccent   = Color(0xFF3B82F6)
)

// ── 2. AZUL NOCHE ─────────────────────────────────────────────────────────────
val midnightBlueScheme = ThemeColorScheme(
    appTheme = AppTheme.MIDNIGHT_BLUE,
    vacio        = Color(0xFF060B14),
    sombra       = Color(0xFF0D1525),
    dominio      = Color(0xFF162040),
    maldicion    = Color(0xFF1D4ED8),
    tecnica      = Color(0xFF3B82F6),
    kiEspiritual = Color(0xFFBFDBFE),
    expansion    = Color(0xFF1E3A6E),
    eco          = Color(0xFF5B7A99),
    sukuna       = Color(0xFFDC2626),
    reversa      = Color(0xFFE2EEFF),
    reversaSuave = Color(0xFF8AADC8),
    flowersBg      = Color(0xFF0A1430),
    flowersAccent  = Color(0xFF3B82F6),
    cartoonsBg     = Color(0xFF080E20),
    cartoonsAccent = Color(0xFF60A5FA),
    animalsBg      = Color(0xFF060C18),
    animalsAccent  = Color(0xFF38BDF8),
    springBg       = Color(0xFF0A1A10),
    springAccent   = Color(0xFF4ADE80),
    winterBg       = Color(0xFF081220),
    winterAccent   = Color(0xFF60A5FA)
)

// ── 3. BOSQUE ─────────────────────────────────────────────────────────────────
val forestScheme = ThemeColorScheme(
    appTheme = AppTheme.FOREST,
    vacio        = Color(0xFF050E07),
    sombra       = Color(0xFF0C1A0E),
    dominio      = Color(0xFF142818),
    maldicion    = Color(0xFF166534),
    tecnica      = Color(0xFF16A34A),
    kiEspiritual = Color(0xFFBBF7D0),
    expansion    = Color(0xFF14532D),
    eco          = Color(0xFF5E7A62),
    sukuna       = Color(0xFFDC2626),
    reversa      = Color(0xFFECFDF5),
    reversaSuave = Color(0xFF86EFAC),
    flowersBg      = Color(0xFF081A0C),
    flowersAccent  = Color(0xFF16A34A),
    cartoonsBg     = Color(0xFF061208),
    cartoonsAccent = Color(0xFF4ADE80),
    animalsBg      = Color(0xFF050E06),
    animalsAccent  = Color(0xFF22C55E),
    springBg       = Color(0xFF050E07),
    springAccent   = Color(0xFF16A34A),
    winterBg       = Color(0xFF050B14),
    winterAccent   = Color(0xFF3B82F6)
)

// ── 4. ÁMBAR ──────────────────────────────────────────────────────────────────
val amberScheme = ThemeColorScheme(
    appTheme = AppTheme.AMBER,
    vacio        = Color(0xFF0D0904),
    sombra       = Color(0xFF1C1408),
    dominio      = Color(0xFF2A1E0A),
    maldicion    = Color(0xFF92400E),
    tecnica      = Color(0xFFD97706),
    kiEspiritual = Color(0xFFFDE68A),
    expansion    = Color(0xFF451A03),
    eco          = Color(0xFF9A7A45),
    sukuna       = Color(0xFFDC2626),
    reversa      = Color(0xFFFFFBEB),
    reversaSuave = Color(0xFFF59E0B),
    flowersBg      = Color(0xFF1A1000),
    flowersAccent  = Color(0xFFD97706),
    cartoonsBg     = Color(0xFF140C00),
    cartoonsAccent = Color(0xFFF59E0B),
    animalsBg      = Color(0xFF100A00),
    animalsAccent  = Color(0xFFEAB308),
    springBg       = Color(0xFF101A05),
    springAccent   = Color(0xFF84CC16),
    winterBg       = Color(0xFF0A101A),
    winterAccent   = Color(0xFF3B82F6)
)

// ── 5. CRIMSON ────────────────────────────────────────────────────────────────
val crimsonScheme = ThemeColorScheme(
    appTheme = AppTheme.CRIMSON,
    vacio        = Color(0xFF0D0505),
    sombra       = Color(0xFF1A0808),
    dominio      = Color(0xFF2A0E0E),
    maldicion    = Color(0xFF991B1B),
    tecnica      = Color(0xFFDC2626),
    kiEspiritual = Color(0xFFFECACA),
    expansion    = Color(0xFF450A0A),
    eco          = Color(0xFF9A6A6A),
    sukuna       = Color(0xFFB91C1C),
    reversa      = Color(0xFFFFF1F1),
    reversaSuave = Color(0xFFFCA5A5),
    flowersBg      = Color(0xFF1A0A10),
    flowersAccent  = Color(0xFFDC2626),
    cartoonsBg     = Color(0xFF140606),
    cartoonsAccent = Color(0xFFF87171),
    animalsBg      = Color(0xFF100505),
    animalsAccent  = Color(0xFFEF4444),
    springBg       = Color(0xFF101A05),
    springAccent   = Color(0xFF22C55E),
    winterBg       = Color(0xFF050A1A),
    winterAccent   = Color(0xFF3B82F6)
)

// ── 6. SAKURA NIGHT ───────────────────────────────────────────────────────────
val sakuraNightScheme = ThemeColorScheme(
    appTheme = AppTheme.SAKURA_NIGHT,
    vacio        = Color(0xFF0F050A),
    sombra       = Color(0xFF1A0A14),
    dominio      = Color(0xFF2A1520),
    maldicion    = Color(0xFF881144),
    tecnica      = Color(0xFFD11A5E),
    kiEspiritual = Color(0xFFFFB7D5),
    expansion    = Color(0xFF4A0E2A),
    eco          = Color(0xFF9A6A80),
    sukuna       = Color(0xFFFF2E63),
    reversa      = Color(0xFFFFF0F5),
    reversaSuave = Color(0xFFFFC0CB),
    flowersBg      = Color(0xFF200A15),
    flowersAccent  = Color(0xFFD11A5E),
    cartoonsBg     = Color(0xFF1A050F),
    cartoonsAccent = Color(0xFFFF748C),
    animalsBg      = Color(0xFF15050A),
    animalsAccent  = Color(0xFFF06292),
    springBg       = Color(0xFF0A1A0F),
    springAccent   = Color(0xFF22C55E),
    winterBg       = Color(0xFF050A1A),
    winterAccent   = Color(0xFF3B82F6)
)

// ── 7. PRIMAVERA (Light) ──────────────────────────────────────────────────────
val springGardenScheme = ThemeColorScheme(
    appTheme = AppTheme.SPRING_GARDEN,
    vacio        = Color(0xFFF0FDF4),
    sombra       = Color(0xFFDCFCE7),
    dominio      = Color(0xFFBBF7D0),
    maldicion    = Color(0xFF166534),
    tecnica      = Color(0xFF22C55E),
    kiEspiritual = Color(0xFF4ADE80),
    expansion    = Color(0xFFDCFCE7),
    eco          = Color(0xFF059669),
    sukuna       = Color(0xFFEF4444),
    reversa      = Color(0xFF064E3B),
    reversaSuave = Color(0xFF065F46),
    flowersBg      = Color(0xFFECFDF5),
    flowersAccent  = Color(0xFF10B981),
    cartoonsBg     = Color(0xFFF0FDF4),
    cartoonsAccent = Color(0xFF22C55E),
    animalsBg      = Color(0xFFF7FEE7),
    animalsAccent  = Color(0xFF84CC16),
    springBg       = Color(0xFFF0FDF4),
    springAccent   = Color(0xFF22C55E),
    winterBg       = Color(0xFFF0F9FF),
    winterAccent   = Color(0xFF0EA5E9)
)

// ── 8. VERANO (Bright) ────────────────────────────────────────────────────────
val summerSunScheme = ThemeColorScheme(
    appTheme = AppTheme.SUMMER_SUN,
    vacio        = Color(0xFFFFFBEB),
    sombra       = Color(0xFFFEF3C7),
    dominio      = Color(0xFFFDE68A),
    maldicion    = Color(0xFFB45309),
    tecnica      = Color(0xFFF59E0B),
    kiEspiritual = Color(0xFFFBBF24),
    expansion    = Color(0xFFFEF3C7),
    eco          = Color(0xFFD97706),
    sukuna       = Color(0xFFEF4444),
    reversa      = Color(0xFF451A03),
    reversaSuave = Color(0xFF78350F),
    flowersBg      = Color(0xFFFFF7ED),
    flowersAccent  = Color(0xFFF97316),
    cartoonsBg     = Color(0xFFFFFBEB),
    cartoonsAccent = Color(0xFFF59E0B),
    animalsBg      = Color(0xFFFEF9C3),
    animalsAccent  = Color(0xFFEAB308),
    springBg       = Color(0xFFF0FDF4),
    springAccent   = Color(0xFF22C55E),
    winterBg       = Color(0xFFF0F9FF),
    winterAccent   = Color(0xFF0EA5E9)
)

// ── 9. OTOÑO (Warm) ───────────────────────────────────────────────────────────
val autumnLeavesScheme = ThemeColorScheme(
    appTheme = AppTheme.AUTUMN_LEAVES,
    vacio        = Color(0xFF2A1810),
    sombra       = Color(0xFF3D251A),
    dominio      = Color(0xFF5C3626),
    maldicion    = Color(0xFF7C2D12),
    tecnica      = Color(0xFFC2410C),
    kiEspiritual = Color(0xFFFB923C),
    expansion    = Color(0xFF431407),
    eco          = Color(0xFFA87A66),
    sukuna       = Color(0xFFB91C1C),
    reversa      = Color(0xFFFFF7ED),
    reversaSuave = Color(0xFFFFEDD5),
    flowersBg      = Color(0xFF351A10),
    flowersAccent  = Color(0xFFC2410C),
    cartoonsBg     = Color(0xFF2D150B),
    cartoonsAccent = Color(0xFFEA580C),
    animalsBg      = Color(0xFF251005),
    animalsAccent  = Color(0xFFD97706),
    springBg       = Color(0xFF1A2510),
    springAccent   = Color(0xFF84CC16),
    winterBg       = Color(0xFF101A25),
    winterAccent   = Color(0xFF3B82F6)
)

// ── 10. INVIERNO (Cold/Light) ─────────────────────────────────────────────────
val winterSnowScheme = ThemeColorScheme(
    appTheme = AppTheme.WINTER_SNOW,
    vacio        = Color(0xFFF8FAFC),
    sombra       = Color(0xFFF1F5F9),
    dominio      = Color(0xFFE2E8F0),
    maldicion    = Color(0xFF1E40AF),
    tecnica      = Color(0xFF3B82F6),
    kiEspiritual = Color(0xFF93C5FD),
    expansion    = Color(0xFFF1F5F9),
    eco          = Color(0xFF475569),
    sukuna       = Color(0xFFE11D48),
    reversa      = Color(0xFF0F172A),
    reversaSuave = Color(0xFF1E293B),
    flowersBg      = Color(0xFFEFF6FF),
    flowersAccent  = Color(0xFF2563EB),
    cartoonsBg     = Color(0xFFF8FAFC),
    cartoonsAccent = Color(0xFF3B82F6),
    animalsBg      = Color(0xFFF1F5F9),
    animalsAccent  = Color(0xFF0EA5E9),
    springBg       = Color(0xFFF0FDF4),
    springAccent   = Color(0xFF22C55E),
    winterBg       = Color(0xFFF8FAFC),
    winterAccent   = Color(0xFF3B82F6)
)

// ── 11. VALENTINE (Pink/Soft) ──────────────────────────────────────────────────
val valentineScheme = ThemeColorScheme(
    appTheme = AppTheme.VALENTINE,
    vacio        = Color(0xFFFFF5F7),
    sombra       = Color(0xFFFFE4E9),
    dominio      = Color(0xFFFFD1DC),
    maldicion    = Color(0xFFE91E63),
    tecnica      = Color(0xFFFF4081),
    kiEspiritual = Color(0xFFFF80AB),
    expansion    = Color(0xFFFFE4E9),
    eco          = Color(0xFFAD1457),
    sukuna       = Color(0xFFC2185B),
    reversa      = Color(0xFF880E4F),
    reversaSuave = Color(0xFFC2185B),
    flowersBg      = Color(0xFFFFF0F5),
    flowersAccent  = Color(0xFFFF4081),
    cartoonsBg     = Color(0xFFFFF5F7),
    cartoonsAccent = Color(0xFFF06292),
    animalsBg      = Color(0xFFFCE4EC),
    animalsAccent  = Color(0xFFEC407A),
    springBg       = Color(0xFFFDF2F4),
    springAccent   = Color(0xFFF48FB1),
    winterBg       = Color(0xFFF0F9FF),
    winterAccent   = Color(0xFF0EA5E9)
)

// ── 12. CYBERPUNK (Neon/Dark) ──────────────────────────────────────────────────
val cyberpunkScheme = ThemeColorScheme(
    appTheme = AppTheme.CYBERPUNK,
    vacio        = Color(0xFF050505),
    sombra       = Color(0xFF0A0A15),
    dominio      = Color(0xFF0D0D25),
    maldicion    = Color(0xFF00FFCC),
    tecnica      = Color(0xFF00E5FF),
    kiEspiritual = Color(0xFFBCFF00),
    expansion    = Color(0xFF1A1A3A),
    eco          = Color(0xFF0091EA),
    sukuna       = Color(0xFFFF0055),
    reversa      = Color(0xFFE0E0E0),
    reversaSuave = Color(0xFF00FFCC),
    flowersBg      = Color(0xFF08081A),
    flowersAccent  = Color(0xFF00FFCC),
    cartoonsBg     = Color(0xFF050505),
    cartoonsAccent = Color(0xFFFF0055),
    animalsBg      = Color(0xFF0A0A20),
    animalsAccent  = Color(0xFF00E5FF),
    springBg       = Color(0xFF05150A),
    springAccent   = Color(0xFF00FF41),
    winterBg       = Color(0xFF050B14),
    winterAccent   = Color(0xFF3B82F6)
)

// ── 13. NOCHE DE ORO (Black/Gold) ──────────────────────────────────────────────
val goldenNightScheme = ThemeColorScheme(
    appTheme = AppTheme.GOLDEN_NIGHT,
    vacio        = Color(0xFF050505),
    sombra       = Color(0xFF0A0A0A),
    dominio      = Color(0xFF141414),
    maldicion    = Color(0xFFD4A017),
    tecnica      = Color(0xFFFFD700),
    kiEspiritual = Color(0xFFF5E6C8),
    expansion    = Color(0xFF1A1A1A),
    eco          = Color(0xFF9A7A30),
    sukuna       = Color(0xFFB91C1C),
    reversa      = Color(0xFFF5E6C8),
    reversaSuave = Color(0xFFD4A017),
    flowersBg      = Color(0xFF0D0D0D),
    flowersAccent  = Color(0xFFD4A017),
    cartoonsBg     = Color(0xFF0A0A0A),
    cartoonsAccent = Color(0xFFFFD700),
    animalsBg      = Color(0xFF050505),
    animalsAccent  = Color(0xFFF5E6C8),
    springBg       = Color(0xFF0D0D0D),
    springAccent   = Color(0xFFD4A017),
    winterBg       = Color(0xFF0A101A),
    winterAccent   = Color(0xFF3B82F6)
)

// ── 14. MAREA OCEÁNICA (Vibrante / Light) ────────────────────────────────────
val oceanTideScheme = ThemeColorScheme(
    appTheme = AppTheme.OCEAN_TIDE,
    vacio        = Color(0xFFE0F7FA),
    sombra       = Color(0xFFB2EBF2),
    dominio      = Color(0xFF80DEEA),
    maldicion    = Color(0xFF00ACC1),
    tecnica      = Color(0xFF00BCD4),
    kiEspiritual = Color(0xFF26C6DA),
    expansion    = Color(0xFFB2EBF2),
    eco          = Color(0xFF00838F),
    sukuna       = Color(0xFFD32F2F),
    reversa      = Color(0xFF006064),
    reversaSuave = Color(0xFF0097A7),
    flowersBg      = Color(0xFFE0F2F1),
    flowersAccent  = Color(0xFF009688),
    cartoonsBg     = Color(0xFFE1F5FE),
    cartoonsAccent = Color(0xFF03A9F4),
    animalsBg      = Color(0xFFE0F7FA),
    animalsAccent  = Color(0xFF00BCD4),
    springBg       = Color(0xFFF1F8E9),
    springAccent   = Color(0xFF8BC34A),
    winterBg       = Color(0xFFE3F2FD),
    winterAccent   = Color(0xFF2196F3)
)

// ── 15. ROJO RUBÍ (Vibrante / Light) ──────────────────────────────────────────
val rubyRedScheme = ThemeColorScheme(
    appTheme = AppTheme.RUBY_RED,
    vacio        = Color(0xFFFEF2F2),
    sombra       = Color(0xFFFEE2E2),
    dominio      = Color(0xFFFECACA),
    maldicion    = Color(0xFFB91C1C),
    tecnica      = Color(0xFFDC2626),
    kiEspiritual = Color(0xFFEF4444),
    expansion    = Color(0xFFFEE2E2),
    eco          = Color(0xFF991B1B),
    sukuna       = Color(0xFF7F1D1D),
    reversa      = Color(0xFF450A0A),
    reversaSuave = Color(0xFF7F1D1D),
    flowersBg      = Color(0xFFFFF1F2),
    flowersAccent  = Color(0xFFE11D48),
    cartoonsBg     = Color(0xFFFFF7ED),
    cartoonsAccent = Color(0xFFEA580C),
    animalsBg      = Color(0xFFFEF2F2),
    animalsAccent  = Color(0xFFDC2626),
    springBg       = Color(0xFFF0FDF4),
    springAccent   = Color(0xFF16A34A),
    winterBg       = Color(0xFFF0F9FF),
    winterAccent   = Color(0xFF0284C7)
)

// ── 16. FIESTA SUNSET (Vibrante / Light) ──────────────────────────────────────
val sunsetPartyScheme = ThemeColorScheme(
    appTheme = AppTheme.SUNSET_PARTY,
    vacio        = Color(0xFFFFF7ED),
    sombra       = Color(0xFFFFEDD5),
    dominio      = Color(0xFFFED7AA),
    maldicion    = Color(0xFFBE123C),
    tecnica      = Color(0xFFF43F5E),
    kiEspiritual = Color(0xFFFB923C),
    expansion    = Color(0xFFFFEDD5),
    eco          = Color(0xFF9F1239),
    sukuna       = Color(0xFF881337),
    reversa      = Color(0xFF4C0519),
    reversaSuave = Color(0xFF9F1239),
    flowersBg      = Color(0xFFFFF1F2),
    flowersAccent  = Color(0xFFF43F5E),
    cartoonsBg     = Color(0xFFFFFBEB),
    cartoonsAccent = Color(0xFFD97706),
    animalsBg      = Color(0xFFFFF7ED),
    animalsAccent  = Color(0xFFFB923C),
    springBg       = Color(0xFFF0FDF4),
    springAccent   = Color(0xFF16A34A),
    winterBg       = Color(0xFFF0F9FF),
    winterAccent   = Color(0xFF0284C7)
)

// ── 17. GALAXIA NEÓN ──────────────────────────────────────────────────────────
val neonGalaxyScheme = ThemeColorScheme(
    appTheme = AppTheme.NEON_GALAXY,
    vacio        = Color(0xFF0F0B29),
    sombra       = Color(0xFF1B1440),
    dominio      = Color(0xFF261D59),
    maldicion    = Color(0xFFC026D3),
    tecnica      = Color(0xFFF02AD3),
    kiEspiritual = Color(0xFF22D3EE),
    expansion    = Color(0xFF1E1B4B),
    eco          = Color(0xFF818CF8),
    sukuna       = Color(0xFFF43F5E),
    reversa      = Color(0xFFFDF4FF),
    reversaSuave = Color(0xFFE879F9),
    flowersBg      = Color(0xFF1E1B4B),
    flowersAccent  = Color(0xFFD946EF),
    cartoonsBg     = Color(0xFF0F172A),
    cartoonsAccent = Color(0xFF38BDF8),
    animalsBg      = Color(0xFF1E1B4B),
    animalsAccent  = Color(0xFF818CF8),
    springBg       = Color(0xFF064E3B),
    springAccent   = Color(0xFF10B981),
    winterBg       = Color(0xFF0F172A),
    winterAccent   = Color(0xFF0EA5E9)
)

// ── 18. MENTA ESPACIAL ────────────────────────────────────────────────────────
val spaceMintScheme = ThemeColorScheme(
    appTheme = AppTheme.SPACE_MINT,
    vacio        = Color(0xFF061512),
    sombra       = Color(0xFF0D2824),
    dominio      = Color(0xFF153F39),
    maldicion    = Color(0xFF0D9488),
    tecnica      = Color(0xFF2DD4BF),
    kiEspiritual = Color(0xFF99F6E4),
    expansion    = Color(0xFF134E4A),
    eco          = Color(0xFF5EEAD4),
    sukuna       = Color(0xFFF43F5E),
    reversa      = Color(0xFFF0FDFA),
    reversaSuave = Color(0xFF2DD4BF),
    flowersBg      = Color(0xFF0F1A12),
    flowersAccent  = Color(0xFF10B981),
    cartoonsBg     = Color(0xFF061512),
    cartoonsAccent = Color(0xFF2DD4BF),
    animalsBg      = Color(0xFF061512),
    animalsAccent  = Color(0xFF2DD4BF),
    springBg       = Color(0xFF061512),
    springAccent   = Color(0xFF10B981),
    winterBg       = Color(0xFF0F172A),
    winterAccent   = Color(0xFF0EA5E9)
)

// ── 19. VOLCÁN ────────────────────────────────────────────────────────────────
val volcanoScheme = ThemeColorScheme(
    appTheme = AppTheme.VOLCANO,
    vacio        = Color(0xFF0F0909),
    sombra       = Color(0xFF1C1010),
    dominio      = Color(0xFF2A1515),
    maldicion    = Color(0xFF7C2D12),
    tecnica      = Color(0xFFEA580C),
    kiEspiritual = Color(0xFFFB923C),
    expansion    = Color(0xFF450A0A),
    eco          = Color(0xFF94A3B8),
    sukuna       = Color(0xFFB91C1C),
    reversa      = Color(0xFFFEF2F2),
    reversaSuave = Color(0xFFFCA5A5),
    flowersBg      = Color(0xFF1A0A0A),
    flowersAccent  = Color(0xFFEA580C),
    cartoonsBg     = Color(0xFF0F0909),
    cartoonsAccent = Color(0xFFFB923C),
    animalsBg      = Color(0xFF0F0909),
    animalsAccent  = Color(0xFFEA580C),
    springBg       = Color(0xFF1A2E05),
    springAccent   = Color(0xFF65A30D),
    winterBg       = Color(0xFF0F172A),
    winterAccent   = Color(0xFF0EA5E9)
)

// ── 20. PÚRPURA PROFUNDO ──────────────────────────────────────────────────────
val midnightPurplePurpleScheme = ThemeColorScheme(
    appTheme = AppTheme.MIDNIGHT_PURPLE,
    vacio        = Color(0xFF0A0510),
    sombra       = Color(0xFF150A20),
    dominio      = Color(0xFF201030),
    maldicion    = Color(0xFF7E22CE),
    tecnica      = Color(0xFF9333EA),
    kiEspiritual = Color(0xFFD8B4FE),
    expansion    = Color(0xFF2D1B4B),
    eco          = Color(0xFF6B21A8),
    sukuna       = Color(0xFFBE123C),
    reversa      = Color(0xFFF3E8FF),
    reversaSuave = Color(0xFFA855F7),
    flowersBg      = Color(0xFF1E1B4B),
    flowersAccent  = Color(0xFF9333EA),
    cartoonsBg     = Color(0xFF1A1A10),
    cartoonsAccent = Color(0xFFD97706),
    animalsBg      = Color(0xFF0F1A12),
    animalsAccent  = Color(0xFF16A34A),
    springBg       = Color(0xFF0F1A12),
    springAccent   = Color(0xFF22C55E),
    winterBg       = Color(0xFF0F1625),
    winterAccent   = Color(0xFF3B82F6)
)

// ── 21. LIMA CÍBER ────────────────────────────────────────────────────────────
val limeCyberScheme = ThemeColorScheme(
    appTheme = AppTheme.LIME_CYBER,
    vacio        = Color(0xFF000000),
    sombra       = Color(0xFF050505),
    dominio      = Color(0xFF0A0A0A),
    maldicion    = Color(0xFF84CC16),
    tecnica      = Color(0xFFA3E635),
    kiEspiritual = Color(0xFFD9F99D),
    expansion    = Color(0xFF1A1A1A),
    eco          = Color(0xFF4D7C0F),
    sukuna       = Color(0xFFFF0055),
    reversa      = Color(0xFFECFCCB),
    reversaSuave = Color(0xFFA3E635),
    flowersBg      = Color(0xFF0A0A0A),
    flowersAccent  = Color(0xFF84CC16),
    cartoonsBg     = Color(0xFF050505),
    cartoonsAccent = Color(0xFFA3E635),
    animalsBg      = Color(0xFF0A0A0A),
    animalsAccent  = Color(0xFFD9F99D),
    springBg       = Color(0xFF05150A),
    springAccent   = Color(0xFF00FF41),
    winterBg       = Color(0xFF050B14),
    winterAccent   = Color(0xFF3B82F6)
)

// ── 22. LAVANDA GÉLIDA ────────────────────────────────────────────────────────
val frostLavenderScheme = ThemeColorScheme(
    appTheme = AppTheme.FROST_LAVENDER,
    vacio        = Color(0xFFF5F3FF),
    sombra       = Color(0xFFEDE9FE),
    dominio      = Color(0xFFDDD6FE),
    maldicion    = Color(0xFF7C3AED),
    tecnica      = Color(0xFF8B5CF6),
    kiEspiritual = Color(0xFFC4B5FD),
    expansion    = Color(0xFFEDE9FE),
    eco          = Color(0xFF6D28D9),
    sukuna       = Color(0xFFEF4444),
    reversa      = Color(0xFF2E1065),
    reversaSuave = Color(0xFF5B21B6),
    flowersBg      = Color(0xFFF5F3FF),
    flowersAccent  = Color(0xFF8B5CF6),
    cartoonsBg     = Color(0xFFF5F3FF),
    cartoonsAccent = Color(0xFFC4B5FD),
    animalsBg      = Color(0xFFEDE9FE),
    animalsAccent  = Color(0xFF7C3AED),
    springBg       = Color(0xFFF0FDF4),
    springAccent   = Color(0xFF22C55E),
    winterBg       = Color(0xFFF0F9FF),
    winterAccent   = Color(0xFF0EA5E9)
)
