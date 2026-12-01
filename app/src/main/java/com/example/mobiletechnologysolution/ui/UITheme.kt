package com.example.mobiletechnologysolution.ui

import com.badlogic.gdx.graphics.Color

/**
 * Single Source of Truth for 10 Thematic Level UI Palettes.
 * Defines primary/secondary accents, glass panel background, outline borders,
 * typography colors, corner styles, and thin decorative patterns.
 */
data class UITheme(
    val levelNumber: Int,
    val levelTitle: String,
    val primaryAccent: Color,
    val secondaryAccent: Color,
    val glassPanelBg: Color,
    val panelOutline: Color,
    val textColor: Color,
    val successColor: Color,
    val dangerHpColor: Color,
    val cornerStyle: CornerStyle,
    val decoPattern: DecoPattern
) {
    enum class CornerStyle {
        CHAMFER,
        ROUND,
        ANGLED,
        SHARP
    }

    enum class DecoPattern {
        WOOD_RUST,
        EKG_LINE,
        HAZARD_STRIPES,
        FOG_WOOD,
        METRO_SIGN,
        GRID_LINES,
        CANDLE_ORNAMENT,
        RIVET_BORDER,
        SMOKE_CRACK,
        ALARM_HAZARD
    }

    companion object {
        fun getThemeForLevel(levelNumber: Int): UITheme {
            return when (levelNumber.coerceIn(1, 10)) {
                1 -> UITheme(
                    levelNumber = 1,
                    levelTitle = "LEVEL 1: SUBURBAN OUTBREAK",
                    primaryAccent = Color(1.0f, 0.55f, 0.0f, 1f), // Sunset Orange #FF8C00
                    secondaryAccent = Color(0.70f, 0.13f, 0.13f, 1f), // Brick Red #B22222
                    glassPanelBg = Color(0.10f, 0.07f, 0.04f, 0.88f),
                    panelOutline = Color(0.55f, 0.27f, 0.07f, 0.9f),
                    textColor = Color(1f, 1f, 1f, 1f),
                    successColor = Color(0.2f, 0.85f, 0.35f, 1f),
                    dangerHpColor = Color(0.95f, 0.2f, 0.2f, 1f),
                    cornerStyle = CornerStyle.ANGLED,
                    decoPattern = DecoPattern.WOOD_RUST
                )
                2 -> UITheme(
                    levelNumber = 2,
                    levelTitle = "LEVEL 2: HOSPITAL CORRIDOR",
                    primaryAccent = Color(0.50f, 1.0f, 0.83f, 1f), // Medical Teal #7FFFD4
                    secondaryAccent = Color(0.86f, 0.08f, 0.24f, 1f), // Blood Red #DC143C
                    glassPanelBg = Color(0.04f, 0.07f, 0.10f, 0.88f),
                    panelOutline = Color(0.28f, 0.82f, 0.80f, 0.9f),
                    textColor = Color(0.94f, 0.97f, 1.0f, 1f),
                    successColor = Color(0.2f, 0.9f, 0.5f, 1f),
                    dangerHpColor = Color(0.95f, 0.15f, 0.25f, 1f),
                    cornerStyle = CornerStyle.ROUND,
                    decoPattern = DecoPattern.EKG_LINE
                )
                3 -> UITheme(
                    levelNumber = 3,
                    levelTitle = "LEVEL 3: ABANDONED WAREHOUSE",
                    primaryAccent = Color(1.0f, 0.84f, 0.0f, 1f), // Industrial Yellow #FFD700
                    secondaryAccent = Color(0.44f, 0.50f, 0.56f, 1f), // Steel Gray #708090
                    glassPanelBg = Color(0.08f, 0.08f, 0.08f, 0.90f),
                    panelOutline = Color(0.90f, 0.76f, 0.0f, 0.95f),
                    textColor = Color(1f, 1f, 1f, 1f),
                    successColor = Color(0.3f, 0.9f, 0.3f, 1f),
                    dangerHpColor = Color(0.95f, 0.25f, 0.15f, 1f),
                    cornerStyle = CornerStyle.SHARP,
                    decoPattern = DecoPattern.HAZARD_STRIPES
                )
                4 -> UITheme(
                    levelNumber = 4,
                    levelTitle = "LEVEL 4: FOGGY WOODS",
                    primaryAccent = Color(0.24f, 0.70f, 0.44f, 1f), // Moss Green #3CB371
                    secondaryAccent = Color(0.55f, 0.35f, 0.17f, 1f), // Earth Brown #8B5A2B
                    glassPanelBg = Color(0.04f, 0.10f, 0.06f, 0.88f),
                    panelOutline = Color(0.18f, 0.55f, 0.34f, 0.9f),
                    textColor = Color(0.94f, 1.0f, 0.94f, 1f),
                    successColor = Color(0.25f, 0.9f, 0.45f, 1f),
                    dangerHpColor = Color(0.9f, 0.2f, 0.2f, 1f),
                    cornerStyle = CornerStyle.CHAMFER,
                    decoPattern = DecoPattern.FOG_WOOD
                )
                5 -> UITheme(
                    levelNumber = 5,
                    levelTitle = "LEVEL 5: METRO STATION",
                    primaryAccent = Color(0.12f, 0.56f, 1.0f, 1f), // Metro Blue #1E90FF
                    secondaryAccent = Color(1.0f, 0.76f, 0.03f, 1f), // Platform Yellow #FFC107
                    glassPanelBg = Color(0.05f, 0.09f, 0.15f, 0.88f),
                    panelOutline = Color(0.90f, 0.66f, 0.0f, 0.9f),
                    textColor = Color(0.98f, 0.98f, 0.82f, 1f),
                    successColor = Color(0.2f, 0.85f, 0.4f, 1f),
                    dangerHpColor = Color(0.95f, 0.2f, 0.2f, 1f),
                    cornerStyle = CornerStyle.ANGLED,
                    decoPattern = DecoPattern.METRO_SIGN
                )
                6 -> UITheme(
                    levelNumber = 6,
                    levelTitle = "LEVEL 6: SECRET LAB",
                    primaryAccent = Color(0.0f, 1.0f, 1.0f, 1f), // Cyan Hologram #00FFFF
                    secondaryAccent = Color(0.0f, 1.0f, 0.50f, 1f), // Bio Green #00FF7F
                    glassPanelBg = Color(0.03f, 0.10f, 0.11f, 0.90f),
                    panelOutline = Color(0.0f, 0.81f, 0.82f, 0.95f),
                    textColor = Color(0.88f, 1.0f, 1.0f, 1f),
                    successColor = Color(0.0f, 1.0f, 0.5f, 1f),
                    dangerHpColor = Color(1.0f, 0.2f, 0.3f, 1f),
                    cornerStyle = CornerStyle.CHAMFER,
                    decoPattern = DecoPattern.GRID_LINES
                )
                7 -> UITheme(
                    levelNumber = 7,
                    levelTitle = "LEVEL 7: ANCIENT CATACOMBS",
                    primaryAccent = Color(0.58f, 0.44f, 0.86f, 1f), // Dark Purple #9370DB
                    secondaryAccent = Color(0.85f, 0.65f, 0.13f, 1f), // Faded Gold #DAA520
                    glassPanelBg = Color(0.09f, 0.06f, 0.11f, 0.90f),
                    panelOutline = Color(0.72f, 0.53f, 0.04f, 0.9f),
                    textColor = Color(1.0f, 0.97f, 0.86f, 1f),
                    successColor = Color(0.3f, 0.85f, 0.4f, 1f),
                    dangerHpColor = Color(0.9f, 0.15f, 0.25f, 1f),
                    cornerStyle = CornerStyle.ANGLED,
                    decoPattern = DecoPattern.CANDLE_ORNAMENT
                )
                8 -> UITheme(
                    levelNumber = 8,
                    levelTitle = "LEVEL 8: MILITARY OUTPOST",
                    primaryAccent = Color(0.42f, 0.56f, 0.14f, 1f), // Military Green #6B8E23
                    secondaryAccent = Color(1.0f, 0.27f, 0.0f, 1f), // Orange Alert #FF4500
                    glassPanelBg = Color(0.07f, 0.09f, 0.06f, 0.90f),
                    panelOutline = Color(0.33f, 0.42f, 0.18f, 0.95f),
                    textColor = Color(0.96f, 0.96f, 0.86f, 1f),
                    successColor = Color(0.3f, 0.85f, 0.3f, 1f),
                    dangerHpColor = Color(0.95f, 0.2f, 0.1f, 1f),
                    cornerStyle = CornerStyle.SHARP,
                    decoPattern = DecoPattern.RIVET_BORDER
                )
                9 -> UITheme(
                    levelNumber = 9,
                    levelTitle = "LEVEL 9: RUINED MALL",
                    primaryAccent = Color(0.80f, 0.36f, 0.36f, 1f), // Smoky Red #CD5C5C
                    secondaryAccent = Color(1.0f, 0.39f, 0.28f, 1f), // Flame Orange #FF6347
                    glassPanelBg = Color(0.10f, 0.06f, 0.06f, 0.90f),
                    panelOutline = Color(0.70f, 0.13f, 0.13f, 0.95f),
                    textColor = Color(0.98f, 0.98f, 0.98f, 1f),
                    successColor = Color(0.25f, 0.85f, 0.35f, 1f),
                    dangerHpColor = Color(0.95f, 0.15f, 0.15f, 1f),
                    cornerStyle = CornerStyle.ANGLED,
                    decoPattern = DecoPattern.SMOKE_CRACK
                )
                10 -> UITheme(
                    levelNumber = 10,
                    levelTitle = "LEVEL 10: THE BOSS CITADEL",
                    primaryAccent = Color(1.0f, 0.0f, 0.0f, 1f), // Alarm Crimson Red #FF0000
                    secondaryAccent = Color(1.0f, 0.84f, 0.0f, 1f), // Alarm Gold #FFD700
                    glassPanelBg = Color(0.10f, 0.0f, 0.0f, 0.92f),
                    panelOutline = Color(0.85f, 0.0f, 0.0f, 0.98f),
                    textColor = Color(1.0f, 0.99f, 0.82f, 1f),
                    successColor = Color(0.3f, 0.95f, 0.4f, 1f),
                    dangerHpColor = Color(1.0f, 0.0f, 0.0f, 1f),
                    cornerStyle = CornerStyle.SHARP,
                    decoPattern = DecoPattern.ALARM_HAZARD
                )
                else -> getThemeForLevel(1)
            }
        }
    }
}
