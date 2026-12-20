package com.example.game

import androidx.compose.ui.graphics.Color

data class WorldTheme(
    val id: Int,
    val name: String,
    val skyTop: Color,
    val skyBottom: Color,
    val bgArch: Color,
    val tileMain: Color,
    val tileHighlight: Color,
    val tileShadow: Color,
    val tileBorder: Color,
    val spikeFill: Color,
    val spikeHighlight: Color,
    val accent: Color,
    val doorFrame: Color,
    val doorGlow: Color,
    val textOnSky: Color
)

object WorldThemes {
    val all: List<WorldTheme> = listOf(
        // 0: Levels 1-5 — Sunburst Hall (classic Level Devil warm cream/terracotta)
        WorldTheme(
            id = 0, name = "SUNBURST HALL",
            skyTop = Color(0xFFFFF3CC), skyBottom = Color(0xFFFFDE99),
            bgArch = Color(0xFFF3CA7F),
            tileMain = Color(0xFF9E4B2D), tileHighlight = Color(0xFFC46D45),
            tileShadow = Color(0xFF6B2D17), tileBorder = Color(0xFF3E180B),
            spikeFill = Color(0xFF2B1B17), spikeHighlight = Color(0xFFFF595E),
            accent = Color(0xFFFF6B35),
            doorFrame = Color(0xFF3E180B), doorGlow = Color(0xFFFFB703),
            textOnSky = Color(0xFF4A1E0E)
        ),
        // 1: Levels 6-10 — Mint Cavern
        WorldTheme(
            id = 1, name = "MINT CAVERN",
            skyTop = Color(0xFFDDF9EE), skyBottom = Color(0xFFAEEBD5),
            bgArch = Color(0xFF8CD6BC),
            tileMain = Color(0xFF1F6F63), tileHighlight = Color(0xFF349989),
            tileShadow = Color(0xFF12463E), tileBorder = Color(0xFF0A2A25),
            spikeFill = Color(0xFF1A2E2B), spikeHighlight = Color(0xFFFF6B6B),
            accent = Color(0xFFFF5E78),
            doorFrame = Color(0xFF0A2A25), doorGlow = Color(0xFFFFD166),
            textOnSky = Color(0xFF0E3E37)
        ),
        // 2: Levels 11-15 — Amber Foundry
        WorldTheme(
            id = 2, name = "AMBER FOUNDRY",
            skyTop = Color(0xFFFFE2C2), skyBottom = Color(0xFFFFBD80),
            bgArch = Color(0xFFF09E5B),
            tileMain = Color(0xFFB34724), tileHighlight = Color(0xFFD96A3B),
            tileShadow = Color(0xFF732811), tileBorder = Color(0xFF3A1308),
            spikeFill = Color(0xFF2E1510), spikeHighlight = Color(0xFFFFD166),
            accent = Color(0xFFFF9F1C),
            doorFrame = Color(0xFF3A1308), doorGlow = Color(0xFF06D6A0),
            textOnSky = Color(0xFF4B1908)
        ),
        // 3: Levels 16-20 — Skyline Vault
        WorldTheme(
            id = 3, name = "SKYLINE VAULT",
            skyTop = Color(0xFFDCE7FF), skyBottom = Color(0xFFB0C6FF),
            bgArch = Color(0xFF8CA9F0),
            tileMain = Color(0xFF324A80), tileHighlight = Color(0xFF4E6EB0),
            tileShadow = Color(0xFF1E2E54), tileBorder = Color(0xFF101933),
            spikeFill = Color(0xFF161D36), spikeHighlight = Color(0xFFFF4D8D),
            accent = Color(0xFFFF4D8D),
            doorFrame = Color(0xFF101933), doorGlow = Color(0xFFFFCA3A),
            textOnSky = Color(0xFF18294F)
        ),
        // 4: Levels 21-25 — Candy Trap
        WorldTheme(
            id = 4, name = "CANDY TRAP",
            skyTop = Color(0xFFFFE3EF), skyBottom = Color(0xFFFFBDD9),
            bgArch = Color(0xFFF299C0),
            tileMain = Color(0xFF802A57), tileHighlight = Color(0xFFB0437C),
            tileShadow = Color(0xFF521736), tileBorder = Color(0xFF2E0B1D),
            spikeFill = Color(0xFF2E0B1D), spikeHighlight = Color(0xFF7AE582),
            accent = Color(0xFF00F5D4),
            doorFrame = Color(0xFF2E0B1D), doorGlow = Color(0xFFFFE66D),
            textOnSky = Color(0xFF4A1330)
        ),
        // 5: Levels 26-30 — Gravity Well
        WorldTheme(
            id = 5, name = "GRAVITY WELL",
            skyTop = Color(0xFFE7DEFF), skyBottom = Color(0xFFC4B0FF),
            bgArch = Color(0xFFA68DF2),
            tileMain = Color(0xFF4B3380), tileHighlight = Color(0xFF6E51B0),
            tileShadow = Color(0xFF2D1D52), tileBorder = Color(0xFF180E30),
            spikeFill = Color(0xFF191030), spikeHighlight = Color(0xFF4CC9F0),
            accent = Color(0xFF4CC9F0),
            doorFrame = Color(0xFF180E30), doorGlow = Color(0xFFFFD166),
            textOnSky = Color(0xFF28184D)
        ),
        // 6: Levels 31-35 — Toxic Sewer
        WorldTheme(
            id = 6, name = "TOXIC SEWER",
            skyTop = Color(0xFFE8FAC8), skyBottom = Color(0xFFC4E88B),
            bgArch = Color(0xFFA1CC66),
            tileMain = Color(0xFF4A6B22), tileHighlight = Color(0xFF6B9634),
            tileShadow = Color(0xFF2E4512), tileBorder = Color(0xFF192609),
            spikeFill = Color(0xFF1E2B0C), spikeHighlight = Color(0xFFFF7B00),
            accent = Color(0xFFFF7B00),
            doorFrame = Color(0xFF192609), doorGlow = Color(0xFF38F9D7),
            textOnSky = Color(0xFF24380A)
        ),
        // 7: Levels 36-40 — Frost Bite
        WorldTheme(
            id = 7, name = "FROST BITE",
            skyTop = Color(0xFFDAF4FF), skyBottom = Color(0xFFA2DEF7),
            bgArch = Color(0xFF7BC4E6),
            tileMain = Color(0xFF266894), tileHighlight = Color(0xFF458EC0),
            tileShadow = Color(0xFF164361), tileBorder = Color(0xFF0A2438),
            spikeFill = Color(0xFF0D2840), spikeHighlight = Color(0xFFFF4D6D),
            accent = Color(0xFFFF4D6D),
            doorFrame = Color(0xFF0A2438), doorGlow = Color(0xFFFFD166),
            textOnSky = Color(0xFF0E3452)
        ),
        // 8: Levels 41-45 — Shadow Keep
        WorldTheme(
            id = 8, name = "SHADOW KEEP",
            skyTop = Color(0xFF342A42), skyBottom = Color(0xFF211A2B),
            bgArch = Color(0xFF453857),
            tileMain = Color(0xFF604D78), tileHighlight = Color(0xFF836B9E),
            tileShadow = Color(0xFF3C2E4F), tileBorder = Color(0xFF140E1C),
            spikeFill = Color(0xFF16101F), spikeHighlight = Color(0xFFFF4D6D),
            accent = Color(0xFFFF4D6D),
            doorFrame = Color(0xFFFFB703), doorGlow = Color(0xFFFF595E),
            textOnSky = Color(0xFFFFF1CC)
        ),
        // 9: Levels 46-50 — Devil's Throne
        WorldTheme(
            id = 9, name = "DEVIL'S THRONE",
            skyTop = Color(0xFF3B131A), skyBottom = Color(0xFF1F090E),
            bgArch = Color(0xFF521B24),
            tileMain = Color(0xFF7A2230), tileHighlight = Color(0xFFA83647),
            tileShadow = Color(0xFF4A121B), tileBorder = Color(0xFF170508),
            spikeFill = Color(0xFF24080C), spikeHighlight = Color(0xFFFFB703),
            accent = Color(0xFFFFB703),
            doorFrame = Color(0xFFFFB703), doorGlow = Color(0xFFFF595E),
            textOnSky = Color(0xFFFFE5B4)
        ),
        // 10: Levels 51-55 — Magma Jungle
        WorldTheme(
            id = 10, name = "MAGMA JUNGLE",
            skyTop = Color(0xFF2B2118), skyBottom = Color(0xFF5E2514),
            bgArch = Color(0xFF3D3D24),
            tileMain = Color(0xFF3A6B4C), tileHighlight = Color(0xFF58996E),
            tileShadow = Color(0xFF21402D), tileBorder = Color(0xFF122117),
            spikeFill = Color(0xFF2E120A), spikeHighlight = Color(0xFFFF7B00),
            accent = Color(0xFFFF9F1C),
            doorFrame = Color(0xFFFFB703), doorGlow = Color(0xFF2EC4B6),
            textOnSky = Color(0xFFFFE8C2)
        ),
        // 11: Levels 56-60 — Cosmic Carnival
        WorldTheme(
            id = 11, name = "COSMIC CARNIVAL",
            skyTop = Color(0xFF151238), skyBottom = Color(0xFF33185E),
            bgArch = Color(0xFF4A2580),
            tileMain = Color(0xFF7A286D), tileHighlight = Color(0xFFB545A1),
            tileShadow = Color(0xFF471540), tileBorder = Color(0xFF1B081A),
            spikeFill = Color(0xFF1B0E38), spikeHighlight = Color(0xFF00F5D4),
            accent = Color(0xFF00F5D4),
            doorFrame = Color(0xFFFFD166), doorGlow = Color(0xFFFF4D8D),
            textOnSky = Color(0xFFFFF1CC)
        )
    )

    fun forLevel(levelNumber: Int): WorldTheme {
        val idx = ((levelNumber - 1) / 5).coerceIn(0, all.lastIndex)
        return all[idx]
    }
}
