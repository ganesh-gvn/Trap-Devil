package com.example.game

import androidx.compose.ui.graphics.Color

const val WORLD_W = 1200f
const val WORLD_H = 675f
const val PLAYER_W = 30f
const val PLAYER_H = 40f

data class RectF(
    val x: Float,
    val y: Float,
    val w: Float,
    val h: Float
) {
    val right get() = x + w
    val bottom get() = y + h
    val cx get() = x + w * 0.5f
    val cy get() = y + h * 0.5f

    fun intersects(other: RectF): Boolean =
        x < other.right && right > other.x && y < other.bottom && bottom > other.y

    fun contains(px: Float, py: Float): Boolean =
        px >= x && px <= right && py >= y && py <= bottom
}

enum class TileBehavior {
    SOLID,
    FAKE_PASS,          // Looks real, drops you straight through
    COLLAPSE_DELAY,     // Wiggles and breaks shortly after player lands
    VANISH_ON_TRIGGER,  // Instantly disappears when triggerRect is entered (or switch hit)
    FALL_ON_TRIGGER,    // Slams/falls along (moveDx, moveDy) when triggered
    SLIDE_ON_TRIGGER,   // Moves smoothly by (moveDx, moveDy) when triggered
    KAIZO_HIDDEN,       // Invisible until bonked from below or touched, then pops solid
    APPEAR_ON_TRIGGER,  // Materializes solid when triggered
    PATROL,             // Moves back and forth continuously
    CONVEYOR            // Pushes standing player horizontally
}

data class TileDef(
    val id: String,
    val x: Float,
    val y: Float,
    val w: Float,
    val h: Float,
    val behavior: TileBehavior = TileBehavior.SOLID,
    val triggerRect: RectF? = null,
    val triggerTag: String? = null,
    val moveDx: Float = 0f,
    val moveDy: Float = 0f,
    val moveSpeed: Float = 380f,
    val collapseDelay: Float = 0.28f,
    val conveyorSpeed: Float = 180f,
    val lethalOnMove: Boolean = false,
    val taunt: String? = null,
    val showCrackHint: Boolean = false
)

enum class SpikeDir { UP, DOWN, LEFT, RIGHT }

data class SpikeDef(
    val id: String,
    val x: Float,
    val y: Float,
    val w: Float,
    val h: Float,
    val dir: SpikeDir = SpikeDir.UP,
    val startsHidden: Boolean = false,
    val triggerRect: RectF? = null,
    val triggerTag: String? = null,
    val slideDx: Float = 0f,
    val slideDy: Float = 0f,
    val slideSpeed: Float = 420f,
    val chasePlayerX: Boolean = false,
    val taunt: String? = null
)

data class SawDef(
    val id: String,
    val cx: Float,
    val cy: Float,
    val radius: Float = 24f,
    val endX: Float = cx,
    val endY: Float = cy,
    val speed: Float = 200f,
    val oneShotTrigger: Boolean = false,
    val triggerRect: RectF? = null,
    val triggerTag: String? = null,
    val taunt: String? = null
)

data class SpringDef(
    val id: String,
    val x: Float,
    val y: Float,
    val w: Float = 48f,
    val h: Float = 18f,
    val launchVy: Float = -900f,
    val launchVx: Float = 0f,
    val isTroll: Boolean = false,
    val taunt: String? = null
)

enum class DoorType { REAL, FAKE_KILL, FAKE_VANISH, FALL_AWAY }

data class DoorDef(
    val id: String,
    val x: Float,
    val y: Float,
    val w: Float = 52f,
    val h: Float = 72f,
    val type: DoorType = DoorType.REAL,
    val startsHidden: Boolean = false,
    val revealsDoorId: String? = null,
    val runawayPoints: List<Pair<Float, Float>> = emptyList(),
    val runawayRadius: Float = 92f,
    val runawaySpeed: Float = 520f,
    val triggerTag: String? = null,
    val taunt: String? = null
)

data class SwitchDef(
    val id: String,
    val x: Float,
    val y: Float,
    val w: Float = 40f,
    val h: Float = 16f,
    val triggerTag: String,
    val taunt: String? = null
)

enum class ZoneType { REVERSE_CONTROLS, NORMAL_CONTROLS, GRAVITY_FLIP, GRAVITY_NORMAL, WIND, LOW_GRAVITY, TAUNT }

data class ZoneDef(
    val id: String,
    val rect: RectF,
    val type: ZoneType,
    val forceX: Float = 0f,
    val taunt: String? = null,
    val oneShot: Boolean = true
)

data class BossConfig(
    val maxHp: Int = 4,
    val startX: Float = 600f,
    val startY: Float = 190f
)

data class LevelDef(
    val number: Int,
    val title: String,
    val worldThemeId: Int,
    val spawnX: Float = 80f,
    val spawnY: Float = 490f,
    val tiles: List<TileDef> = emptyList(),
    val spikes: List<SpikeDef> = emptyList(),
    val saws: List<SawDef> = emptyList(),
    val springs: List<SpringDef> = emptyList(),
    val doors: List<DoorDef> = emptyList(),
    val switches: List<SwitchDef> = emptyList(),
    val zones: List<ZoneDef> = emptyList(),
    val startReversed: Boolean = false,
    val startFlippedGravity: Boolean = false,
    val startLowGravity: Boolean = false,
    val hintText: String? = null,
    val bossConfig: BossConfig? = null
)

enum class DeathEffect { EXPLODE_PIXELS, BONK_FLATTEN, GHOST_FLOAT, SPIN_OUT, CRUMBLE_DUST }

enum class GamePhase { PLAYING, DEAD, LEVEL_CLEAR, BOSS_VICTORY, PAUSED }

data class RuntimeTile(
    val def: TileDef,
    var x: Float = def.x,
    var y: Float = def.y,
    var vx: Float = 0f,
    var vy: Float = 0f,
    var active: Boolean = def.behavior != TileBehavior.KAIZO_HIDDEN && def.behavior != TileBehavior.APPEAR_ON_TRIGGER,
    var visible: Boolean = def.behavior != TileBehavior.KAIZO_HIDDEN && def.behavior != TileBehavior.APPEAR_ON_TRIGGER,
    var triggered: Boolean = false,
    var collapsed: Boolean = false,
    var collapseTimer: Float = -1f,
    var revealPop: Float = 0f,
    var patrolForward: Boolean = true,
    var giggleTimer: Float = 0f,
    var smirked: Boolean = false
)

data class RuntimeSpike(
    val def: SpikeDef,
    var x: Float = def.x,
    var y: Float = def.y,
    var revealed: Boolean = !def.startsHidden,
    var popProgress: Float = if (def.startsHidden) 0f else 1f,
    var triggered: Boolean = false
)

data class RuntimeSaw(
    val def: SawDef,
    var cx: Float = def.cx,
    var cy: Float = def.cy,
    var angle: Float = 0f,
    var forward: Boolean = true,
    var triggered: Boolean = !def.oneShotTrigger,
    var active: Boolean = !def.oneShotTrigger
)

data class RuntimeSpring(
    val def: SpringDef,
    var compress: Float = 0f
)

data class RuntimeDoor(
    val def: DoorDef,
    var x: Float = def.x,
    var y: Float = def.y,
    var visible: Boolean = !def.startsHidden,
    var openAmount: Float = 0f,
    var runawayIndex: Int = 0,
    var isRunning: Boolean = false,
    var targetX: Float = def.x,
    var targetY: Float = def.y,
    var legPhase: Float = 0f,
    var falling: Boolean = false,
    var vy: Float = 0f,
    var fakeTriggered: Boolean = false
)

data class RuntimeSwitch(
    val def: SwitchDef,
    var pressed: Boolean = false
)

data class RuntimeZone(
    val def: ZoneDef,
    var triggered: Boolean = false
)

data class RuntimeProjectile(
    var x: Float,
    var y: Float,
    var vx: Float,
    var vy: Float,
    var radius: Float = 13f,
    var rotation: Float = 0f,
    var isSpikeRain: Boolean = false,
    var life: Float = 6f
)

data class BossState(
    var hp: Int,
    val maxHp: Int,
    var x: Float,
    var y: Float,
    var baseY: Float,
    var phase: Int = 1,
    var time: Float = 0f,
    var attackTimer: Float = 1.6f,
    var hitFlash: Float = 0f,
    var laughing: Float = 0f,
    var defeated: Boolean = false,
    var defeatTimer: Float = 0f,
    var fistOffsetY: Float = 0f,
    var fistTargetX: Float = 600f,
    var fistSlamming: Boolean = false,
    var buttonX: Float = 580f,
    var buttonY: Float = 365f,
    var buttonActive: Boolean = true,
    var buttonCooldown: Float = 0f,
    var buttonIndex: Int = 0,
    var dir: Float = 1f,
    var lastHitTaunt: String = ""
)

data class PlayerState(
    var x: Float = 80f,
    var y: Float = 490f,
    var vx: Float = 0f,
    var vy: Float = 0f,
    var facingRight: Boolean = true,
    var onGround: Boolean = false,
    var coyoteTimer: Float = 0f,
    var jumpBufferTimer: Float = 0f,
    var jumpsLeft: Int = 2,
    var doubleJumpSpin: Float = 0f,
    var scaleX: Float = 1f,
    var scaleY: Float = 1f,
    var runPhase: Float = 0f,
    var eyesWideTimer: Float = 0f,
    var blinkTimer: Float = 2.4f,
    var alive: Boolean = true,
    var deathEffect: DeathEffect = DeathEffect.EXPLODE_PIXELS,
    var deathTimer: Float = 0f,
    var deathSpin: Float = 0f,
    var ghostY: Float = 0f,
    var invulnTimer: Float = 0f,
    var spawnPop: Float = 1f
)

data class Particle(
    var x: Float,
    var y: Float,
    var vx: Float,
    var vy: Float,
    var size: Float,
    var color: Color,
    var life: Float,
    var maxLife: Float,
    var gravity: Float = 900f,
    var rotation: Float = 0f,
    var vRot: Float = 0f,
    var isSkull: Boolean = false
)

data class FloatingText(
    var x: Float,
    var y: Float,
    var vy: Float = -65f,
    var text: String,
    var color: Color,
    var life: Float = 1.15f,
    var maxLife: Float = 1.15f,
    var scale: Float = 1f
)

data class DeathMark(
    val x: Float,
    val y: Float,
    val count: Int = 1
)

data class InputState(
    var left: Boolean = false,
    var right: Boolean = false,
    var jumpHeld: Boolean = false,
    var jumpJustPressed: Boolean = false
)

class GameSnapshot(
    val level: LevelDef,
    val theme: WorldTheme,
    val phase: GamePhase,
    val player: PlayerState,
    val tiles: List<RuntimeTile>,
    val spikes: List<RuntimeSpike>,
    val saws: List<RuntimeSaw>,
    val springs: List<RuntimeSpring>,
    val doors: List<RuntimeDoor>,
    val switches: List<RuntimeSwitch>,
    val projectiles: List<RuntimeProjectile>,
    val boss: BossState?,
    val particles: List<Particle>,
    val floatingTexts: List<FloatingText>,
    val deathMarks: List<DeathMark>,
    val controlsReversed: Boolean,
    val gravityFlipped: Boolean,
    val lowGravity: Boolean,
    val windForce: Float,
    val shakeX: Float,
    val shakeY: Float,
    val levelDeaths: Int,
    val totalDeaths: Int,
    val elapsedTime: Float,
    val worldTime: Float,
    val activeBanner: String?,
    val activeBannerTimer: Float,
    val frameTick: Long
)
