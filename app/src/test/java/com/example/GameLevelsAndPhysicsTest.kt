package com.example

import com.example.game.DoorType
import com.example.game.GameEngine
import com.example.game.GamePhase
import com.example.game.InputState
import com.example.game.LevelCatalog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class GameLevelsAndPhysicsTest {

    @Test
    fun all60LevelsExistWithUniqueNumbersAndRealDoor() {
        val levels = LevelCatalog.allLevels
        assertEquals("Expected exactly 60 levels", 60, levels.size)

        val numbers = levels.map { it.number }.toSet()
        assertEquals("Level numbers must be unique 1..60", (1..60).toSet(), numbers)

        for (lvl in levels) {
            assertTrue("Level ${lvl.number} must have a real exit door", lvl.doors.any { it.type == DoorType.REAL })
            assertTrue("Level ${lvl.number} must have at least one tile", lvl.tiles.isNotEmpty())
        }
        assertNotNull("Level 50 must have bossConfig", LevelCatalog.getLevel(50).bossConfig)
        assertNotNull("Level 60 must have bossConfig", LevelCatalog.getLevel(60).bossConfig)
        assertEquals(5, LevelCatalog.getLevel(60).bossConfig!!.maxHp)
    }

    @Test
    fun playerCanMoveJumpAndDoubleJump() {
        val engine = GameEngine()
        engine.loadLevel(1)
        val startX = engine.player.x

        // Settle player onto ground
        repeat(20) {
            engine.step(1f / 60f, InputState())
        }
        assertTrue("Player should stand on ground", engine.player.onGround)

        // Move right
        repeat(20) {
            engine.step(1f / 60f, InputState(right = true))
        }
        assertTrue("Player should move right", engine.player.x > startX + 30f)

        // Jump + double jump
        engine.step(1f / 60f, InputState(jumpHeld = true, jumpJustPressed = true))
        assertEquals(1, engine.player.jumpsLeft)
        repeat(10) {
            engine.step(1f / 60f, InputState(jumpHeld = true))
        }
        engine.step(1f / 60f, InputState(jumpHeld = true, jumpJustPressed = true))
        assertEquals(0, engine.player.jumpsLeft)
    }

    @Test
    fun level1DisappearingFloorTrapTriggers() {
        val engine = GameEngine()
        engine.loadLevel(1)
        // Walk player across level 1 into the ambush zone (x >= 340)
        repeat(90) {
            engine.step(1f / 60f, InputState(right = true))
        }
        val trapTile = engine.tiles.first { it.def.id == "f2" }
        assertTrue("Level 1 trap floor should vanish when triggered", trapTile.triggered && !trapTile.active)
    }

    @Test
    fun bossLevelsInitializeAndTrackPhase() {
        val engine = GameEngine()
        engine.loadLevel(50)
        assertEquals(GamePhase.PLAYING, engine.phase)
        assertNotNull(engine.boss)
        assertEquals(4, engine.boss!!.hp)
        assertEquals(1, engine.boss!!.phase)

        engine.loadLevel(60)
        assertEquals(GamePhase.PLAYING, engine.phase)
        assertNotNull(engine.boss)
        assertEquals(5, engine.boss!!.hp)
        assertEquals(1, engine.boss!!.phase)
    }

    @Test
    fun quickTapJumpStillHasGoodHeight() {
        val engine = GameEngine()
        engine.loadLevel(1)
        repeat(20) { engine.step(1f / 60f, InputState()) }
        val groundY = engine.player.y

        // Quick 1-frame tap
        engine.step(1f / 60f, InputState(jumpHeld = true, jumpJustPressed = true))
        var minY = engine.player.y
        repeat(35) {
            engine.step(1f / 60f, InputState(jumpHeld = false))
            if (engine.player.y < minY) minY = engine.player.y
        }
        val height = groundY - minY
        assertTrue("Short tap jump height should be >= 50px, was $height", height >= 50f)
    }

    @Test
    fun springLaunchReachesFullHeightWithoutHoldingJump() {
        val engine = GameEngine()
        engine.loadLevel(8) // Has spring at x=340, y=522
        engine.player.x = 345f
        engine.player.y = 480f
        var minY = engine.player.y
        repeat(35) {
            engine.step(1f / 60f, InputState(jumpHeld = false))
            if (engine.player.y < minY) minY = engine.player.y
        }
        assertTrue("Spring should launch high even without holding jump, minY=$minY", minY < 260f)
    }

    @Test
    fun all60LevelsHaveInBoundsSpawnAndDoors() {
        for (lvl in LevelCatalog.allLevels) {
            assertTrue("Level ${lvl.number} spawnX out of bounds", lvl.spawnX in 0f..1170f)
            assertTrue("Level ${lvl.number} spawnY out of bounds", lvl.spawnY in 0f..635f)
            for (door in lvl.doors) {
                assertTrue("Level ${lvl.number} door ${door.id} x out of bounds", door.x in 0f..1160f)
                assertTrue("Level ${lvl.number} door ${door.id} y out of bounds", door.y in 0f..620f)
            }
        }
    }
}
