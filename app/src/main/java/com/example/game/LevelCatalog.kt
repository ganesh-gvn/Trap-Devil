package com.example.game

object LevelCatalog {
    const val TOTAL_LEVELS = 60

    val allLevels: List<LevelDef> by lazy {
        (LevelsPart1.levels + LevelsPart2.levels + LevelsPart3.levels + LevelsPart4.levels)
            .sortedBy { it.number }
    }

    fun getLevel(number: Int): LevelDef {
        val idx = (number - 1).coerceIn(0, allLevels.lastIndex)
        return allLevels[idx]
    }

    fun worldTitleFor(levelNumber: Int): String = WorldThemes.forLevel(levelNumber).name
}
