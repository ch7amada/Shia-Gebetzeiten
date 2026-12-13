package de.gebetszeiten.hamburg.ui.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

// Primary: Deep Petrol / Green (#126B57)
val PetrolPrimaryLight = Color(0xFF126B57)
val PetrolOnPrimaryLight = Color(0xFFFFFFFF)
val PetrolPrimaryContainerLight = Color(0xFFA7F2DA)
val PetrolOnPrimaryContainerLight = Color(0xFF002119)

// Secondary: Calm Slate-Teal
val TealSecondaryLight = Color(0xFF4B635B)
val TealOnSecondaryLight = Color(0xFFFFFFFF)
val TealSecondaryContainerLight = Color(0xFFCDE8DE)
val TealOnSecondaryContainerLight = Color(0xFF072019)

// Tertiary: Warm Gold Accent (#8B6417)
val GoldTertiaryLight = Color(0xFF8B6417)
val GoldOnTertiaryLight = Color(0xFFFFFFFF)
val GoldTertiaryContainerLight = Color(0xFFFFDEA8)
val GoldOnTertiaryContainerLight = Color(0xFF2B1A00)

// Neutral Light Surfaces (#F7F9F5)
val NeutralBackgroundLight = Color(0xFFF7F9F5)
val NeutralOnBackgroundLight = Color(0xFF181D1B)
val NeutralSurfaceLight = Color(0xFFF7F9F5)
val NeutralOnSurfaceLight = Color(0xFF181D1B)
val NeutralSurfaceVariantLight = Color(0xFFDBE5E0)
val NeutralOnSurfaceVariantLight = Color(0xFF3F4945)
val NeutralOutlineLight = Color(0xFF6F7975)
val NeutralOutlineVariantLight = Color(0xFFBFC9C4)

val SurfaceContainerLowestLight = Color(0xFFFFFFFF)
val SurfaceContainerLowLight = Color(0xFFF0F4F0)
val SurfaceContainerLight = Color(0xFFEAEFEA)
val SurfaceContainerHighLight = Color(0xFFE4E9E5)
val SurfaceContainerHighestLight = Color(0xFFDFE4DF)

val ErrorLight = Color(0xFFBA1A1A)
val OnErrorLight = Color(0xFFFFFFFF)
val ErrorContainerLight = Color(0xFFFFDAD6)
val OnErrorContainerLight = Color(0xFF410002)

// Dark Color Scheme
val PetrolPrimaryDark = Color(0xFF8BD5BE)
val PetrolOnPrimaryDark = Color(0xFF00382B)
val PetrolPrimaryContainerDark = Color(0xFF005140)
val PetrolOnPrimaryContainerDark = Color(0xFFA7F2DA)

val TealSecondaryDark = Color(0xFFB1CCC2)
val TealOnSecondaryDark = Color(0xFF1D352E)
val TealSecondaryContainerDark = Color(0xFF344C44)
val TealOnSecondaryContainerDark = Color(0xFFCDE8DE)

val GoldTertiaryDark = Color(0xFFEBC06E)
val GoldOnTertiaryDark = Color(0xFF462E00)
val GoldTertiaryContainerDark = Color(0xFF654500)
val GoldOnTertiaryContainerDark = Color(0xFFFFDEA8)

val NeutralBackgroundDark = Color(0xFF0F1513)
val NeutralOnBackgroundDark = Color(0xFFDFE4E0)
val NeutralSurfaceDark = Color(0xFF0F1513)
val NeutralOnSurfaceDark = Color(0xFFDFE4E0)
val NeutralSurfaceVariantDark = Color(0xFF3F4945)
val NeutralOnSurfaceVariantDark = Color(0xFFBFC9C4)
val NeutralOutlineDark = Color(0xFF89938E)
val NeutralOutlineVariantDark = Color(0xFF3F4945)

val SurfaceContainerLowestDark = Color(0xFF0A0F0D)
val SurfaceContainerLowDark = Color(0xFF171D1B)
val SurfaceContainerDark = Color(0xFF1B211F)
val SurfaceContainerHighDark = Color(0xFF252B29)
val SurfaceContainerHighestDark = Color(0xFF303634)

val ErrorDark = Color(0xFFFFB4AB)
val OnErrorDark = Color(0xFF690005)
val ErrorContainerDark = Color(0xFF93000A)
val OnErrorContainerDark = Color(0xFFFFDAD6)

val GebetszeitenLightColorScheme = lightColorScheme(
    primary = PetrolPrimaryLight,
    onPrimary = PetrolOnPrimaryLight,
    primaryContainer = PetrolPrimaryContainerLight,
    onPrimaryContainer = PetrolOnPrimaryContainerLight,
    secondary = TealSecondaryLight,
    onSecondary = TealOnSecondaryLight,
    secondaryContainer = TealSecondaryContainerLight,
    onSecondaryContainer = TealOnSecondaryContainerLight,
    tertiary = GoldTertiaryLight,
    onTertiary = GoldOnTertiaryLight,
    tertiaryContainer = GoldTertiaryContainerLight,
    onTertiaryContainer = GoldOnTertiaryContainerLight,
    error = ErrorLight,
    onError = OnErrorLight,
    errorContainer = ErrorContainerLight,
    onErrorContainer = OnErrorContainerLight,
    background = NeutralBackgroundLight,
    onBackground = NeutralOnBackgroundLight,
    surface = NeutralSurfaceLight,
    onSurface = NeutralOnSurfaceLight,
    surfaceVariant = NeutralSurfaceVariantLight,
    onSurfaceVariant = NeutralOnSurfaceVariantLight,
    outline = NeutralOutlineLight,
    outlineVariant = NeutralOutlineVariantLight,
    surfaceContainerLowest = SurfaceContainerLowestLight,
    surfaceContainerLow = SurfaceContainerLowLight,
    surfaceContainer = SurfaceContainerLight,
    surfaceContainerHigh = SurfaceContainerHighLight,
    surfaceContainerHighest = SurfaceContainerHighestLight
)

val GebetszeitenDarkColorScheme = darkColorScheme(
    primary = PetrolPrimaryDark,
    onPrimary = PetrolOnPrimaryDark,
    primaryContainer = PetrolPrimaryContainerDark,
    onPrimaryContainer = PetrolOnPrimaryContainerDark,
    secondary = TealSecondaryDark,
    onSecondary = TealOnSecondaryDark,
    secondaryContainer = TealSecondaryContainerDark,
    onSecondaryContainer = TealOnSecondaryContainerDark,
    tertiary = GoldTertiaryDark,
    onTertiary = GoldOnTertiaryDark,
    tertiaryContainer = GoldTertiaryContainerDark,
    onTertiaryContainer = GoldOnTertiaryContainerDark,
    error = ErrorDark,
    onError = OnErrorDark,
    errorContainer = ErrorContainerDark,
    onErrorContainer = OnErrorContainerDark,
    background = NeutralBackgroundDark,
    onBackground = NeutralOnBackgroundDark,
    surface = NeutralSurfaceDark,
    onSurface = NeutralOnSurfaceDark,
    surfaceVariant = NeutralSurfaceVariantDark,
    onSurfaceVariant = NeutralOnSurfaceVariantDark,
    outline = NeutralOutlineDark,
    outlineVariant = NeutralOutlineVariantDark,
    surfaceContainerLowest = SurfaceContainerLowestDark,
    surfaceContainerLow = SurfaceContainerLowDark,
    surfaceContainer = SurfaceContainerDark,
    surfaceContainerHigh = SurfaceContainerHighDark,
    surfaceContainerHighest = SurfaceContainerHighestDark
)
