package com.example.game

import androidx.compose.ui.graphics.Color
import com.example.audio.RetroAudioEngine
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.min
import kotlin.math.sin
import kotlin.random.Random

/**
 * Deterministic fixed-timestep 2D troll platformer simulation engine.
 */
class GameEngine(
    private val audio: RetroAudioEngine? = null,
    private val onDeath: (level: Int) -> Unit = {},
    private val onLevelClear: (level: Int, levelDeaths: Int) -> Unit = { _, _ -> },
    private val onBossVictory: (levelDeaths: Int) -> Unit = {},
    private val onVibrate: (heavy: Boolean) -> Unit = {}
) {
    private val fixedDt = 1f / 120f
    private var accumulator = 0f

    var currentLevel: LevelDef = LevelCatalog.getLevel(1)
        private set
    var theme: WorldTheme = WorldThemes.forLevel(1)
        private set
    var phase: GamePhase = GamePhase.PLAYING
        private set

    val player = PlayerState()
    val tiles = mutableListOf<RuntimeTile>()
    val spikes = mutableListOf<RuntimeSpike>()
    val saws = mutableListOf<RuntimeSaw>()
    val springs = mutableListOf<RuntimeSpring>()
    val doors = mutableListOf<RuntimeDoor>()
    val switches = mutableListOf<RuntimeSwitch>()
    val zones = mutableListOf<RuntimeZone>()
    val projectiles = mutableListOf<RuntimeProjectile>()
    val particles = mutableListOf<Particle>()
    val floatingTexts = mutableListOf<FloatingText>()
    val deathMarks = mutableListOf<DeathMark>()

    var boss: BossState? = null
        private set

    var controlsReversed = false
        private set
    var gravityFlipped = false
        private set
    var lowGravity = false
        private set
    var windForce = 0f
        private set

    var levelDeaths = 0
        private set
    var totalDeaths = 0
    var elapsedTime = 0f
        private set
    var worldTime = 0f
        private set

    private var hitstopTimer = 0f
    private var shakeIntensity = 0f
    private var shakeX = 0f
    private var shakeY = 0f
    private var bannerText: String? = null
    private var bannerTimer = 0f
    private var springLaunchTimer = 0f
    private var frameTick = 0L

    private val deathQuips = listOf(
        "OOPS!", "NOPE!", "BONK!", "HEH!", "YIKES!", "NICE TRY!",
        "TRAPPED!", "OOF!", "LOL!", "GOTCHA!", "WHOOPS!", "SPLAT!", "RUDE!"
    )

    private val bossButtonSpots = listOf(
        580f to 365f,
        215f to 305f,
        945f to 305f,
        580f to 240f
    )

    fun loadLevel(levelNumber: Int, resetDeaths: Boolean = true) {
        val lvl = LevelCatalog.getLevel(levelNumber)
        currentLevel = lvl
        theme = WorldThemes.forLevel(lvl.number)
        if (resetDeaths) {
            levelDeaths = 0
            deathMarks.clear()
        }
        resetAttempt()
    }

    fun resetAttempt() {
        val lvl = currentLevel
        phase = GamePhase.PLAYING
        elapsedTime = 0f
        accumulator = 0f
        hitstopTimer = 0f
        springLaunchTimer = 0f
        shakeIntensity = 0f
        shakeX = 0f
        shakeY = 0f
        bannerText = null
        bannerTimer = 0f

        tiles.clear()
        lvl.tiles.forEach { tiles.add(RuntimeTile(it)) }
        spikes.clear()
        lvl.spikes.forEach { spikes.add(RuntimeSpike(it)) }
        saws.clear()
        lvl.saws.forEach { saws.add(RuntimeSaw(it)) }
        springs.clear()
        lvl.springs.forEach { springs.add(RuntimeSpring(it)) }
        doors.clear()
        lvl.doors.forEach { doors.add(RuntimeDoor(it)) }
        switches.clear()
        lvl.switches.forEach { switches.add(RuntimeSwitch(it)) }
        zones.clear()
        lvl.zones.forEach { zones.add(RuntimeZone(it)) }
        projectiles.clear()
        particles.clear()
        floatingTexts.clear()

        controlsReversed = lvl.startReversed
        gravityFlipped = lvl.startFlippedGravity
        lowGravity = lvl.startLowGravity
        windForce = 0f

        boss = lvl.bossConfig?.let {
            BossState(
                hp = it.maxHp,
                maxHp = it.maxHp,
                x = it.startX,
                y = it.startY,
                baseY = it.startY,
                buttonX = bossButtonSpots[0].first,
                buttonY = bossButtonSpots[0].second
            )
        }

        player.x = lvl.spawnX
        player.y = lvl.spawnY
        player.vx = 0f
        player.vy = 0f
        player.facingRight = true
        player.onGround = false
        player.coyoteTimer = 0f
        player.jumpBufferTimer = 0f
        player.jumpsLeft = 2
        player.doubleJumpSpin = 0f
        player.scaleX = 0.4f
        player.scaleY = 1.6f
        player.runPhase = 0f
        player.eyesWideTimer = 0f
        player.alive = true
        player.deathTimer = 0f
        player.deathSpin = 0f
        player.invulnTimer = 0.15f
        player.spawnPop = 1f

        if (lvl.startReversed) {
            showBanner("CONTROLS REVERSED!", 2.0f)
        } else if (lvl.startFlippedGravity) {
            showBanner("GRAVITY FLIPPED!", 1.8f)
        }

        // Little spawn poof
        spawnDust(player.x + PLAYER_W * 0.5f, player.y + PLAYER_H * 0.5f, 8, theme.accent)
    }

    fun setPaused(paused: Boolean) {
        if (paused && (phase == GamePhase.PLAYING || phase == GamePhase.DEAD)) {
            phase = GamePhase.PAUSED
        } else if (!paused && phase == GamePhase.PAUSED) {
            phase = if (player.alive) GamePhase.PLAYING else GamePhase.DEAD
        }
    }

    fun step(rawDt: Float, input: InputState) {
        val dt = rawDt.coerceIn(0f, 0.05f)
        worldTime += dt

        if (phase == GamePhase.PAUSED) return

        // Update screen shake decay
        if (shakeIntensity > 0f) {
            shakeIntensity = (shakeIntensity - dt * 42f).coerceAtLeast(0f)
            shakeX = (Random.nextFloat() * 2f - 1f) * shakeIntensity
            shakeY = (Random.nextFloat() * 2f - 1f) * shakeIntensity
        } else {
            shakeX = 0f
            shakeY = 0f
        }

        if (bannerTimer > 0f) {
            bannerTimer -= dt
            if (bannerTimer <= 0f) bannerText = null
        }

        // Always update particles & floating texts for juicy feedback
        updateParticlesAndTexts(dt)

        if (hitstopTimer > 0f) {
            hitstopTimer -= dt
            frameTick++
            return
        }

        // Quick-restart during death animation if player presses Jump
        if (phase == GamePhase.DEAD) {
            player.deathTimer += dt
            if (player.deathEffect == DeathEffect.SPIN_OUT) {
                player.x += player.vx * dt
                player.y += player.vy * dt
                player.vy += 1200f * dt
                player.deathSpin += 14f * dt
            } else if (player.deathEffect == DeathEffect.GHOST_FLOAT) {
                player.ghostY -= 95f * dt
            }
            if (player.deathTimer > 0.62f || (player.deathTimer > 0.25f && input.jumpJustPressed)) {
                resetAttempt()
            }
            frameTick++
            return
        }

        if (phase == GamePhase.LEVEL_CLEAR || phase == GamePhase.BOSS_VICTORY) {
            // Animate victory confetti occasionally
            if (Random.nextFloat() < dt * 14f) {
                val color = listOf(Color(0xFFFFB703), Color(0xFFFF595E), Color(0xFF2EC4B6), Color(0xFFFFF1CC)).random()
                particles.add(
                    Particle(
                        x = Random.nextFloat() * WORLD_W,
                        y = -10f,
                        vx = Random.nextFloat() * 120f - 60f,
                        vy = 80f + Random.nextFloat() * 120f,
                        size = 7f + Random.nextFloat() * 6f,
                        color = color,
                        life = 2.5f,
                        maxLife = 2.5f,
                        gravity = 120f,
                        vRot = Random.nextFloat() * 10f - 5f
                    )
                )
            }
            frameTick++
            return
        }

        // Fixed-timestep gameplay simulation
        elapsedTime += dt
        accumulator += dt
        var jumpEdge = input.jumpJustPressed
        while (accumulator >= fixedDt) {
            simulateFixed(fixedDt, input.left, input.right, input.jumpHeld, jumpEdge)
            jumpEdge = false
            accumulator -= fixedDt
            if (phase != GamePhase.PLAYING) break
        }
        frameTick++
    }

    private fun simulateFixed(
        dt: Float,
        rawLeft: Boolean,
        rawRight: Boolean,
        jumpHeld: Boolean,
        jumpJustPressed: Boolean
    ) {
        val left = if (controlsReversed) rawRight else rawLeft
        val right = if (controlsReversed) rawLeft else rawRight

        val p = player
        if (p.invulnTimer > 0f) p.invulnTimer -= dt
        if (p.eyesWideTimer > 0f) p.eyesWideTimer -= dt
        if (p.spawnPop > 0f) p.spawnPop = (p.spawnPop - dt * 5f).coerceAtLeast(0f)
        if (p.doubleJumpSpin > 0f) p.doubleJumpSpin = (p.doubleJumpSpin - dt * 4.5f).coerceAtLeast(0f)
        if (springLaunchTimer > 0f) springLaunchTimer = (springLaunchTimer - dt).coerceAtLeast(0f)

        p.blinkTimer -= dt
        if (p.blinkTimer < -0.14f) p.blinkTimer = 2.2f + Random.nextFloat() * 2.5f

        // Smooth squash-stretch recovery
        p.scaleX += (1f - p.scaleX) * min(1f, dt * 16f)
        p.scaleY += (1f - p.scaleY) * min(1f, dt * 16f)

        // Update dynamic traps first
        updateZones()
        updateTiles(dt)
        updateSpikes(dt)
        updateSaws(dt)
        updateSprings(dt)
        updateDoors(dt)
        updateBoss(dt)
        updateProjectiles(dt)

        val pRect = RectF(p.x, p.y, PLAYER_W, PLAYER_H)

        // Horizontal movement with crisp acceleration/friction
        val maxSpeed = 325f
        val moveDir = (if (right) 1f else 0f) - (if (left) 1f else 0f)
        val accel = if (p.onGround) 3000f else 2100f
        val decel = if (p.onGround) 2800f else 900f

        if (moveDir != 0f) {
            p.vx += moveDir * accel * dt
            p.vx = p.vx.coerceIn(-maxSpeed, maxSpeed)
            p.facingRight = moveDir > 0f
            if (p.onGround) p.runPhase += dt * 16f
        } else {
            val step = decel * dt
            if (abs(p.vx) <= step) p.vx = 0f else p.vx -= kotlin.math.sign(p.vx) * step
        }

        // Apply conveyor / wind external velocity
        var extVx = windForce * dt
        if (p.onGround) {
            val footY = if (gravityFlipped) p.y - 3f else p.y + PLAYER_H + 3f
            val standingTile = tiles.firstOrNull {
                it.active && it.def.behavior == TileBehavior.CONVEYOR &&
                    p.x + PLAYER_W > it.x + 2f && p.x < it.x + it.def.w - 2f &&
                    footY >= it.y && footY <= it.y + it.def.h
            }
            if (standingTile != null) {
                extVx += standingTile.def.conveyorSpeed * dt
            }
        }

        // Coyote time & jump buffer
        if (p.onGround) {
            p.coyoteTimer = 0.11f
            p.jumpsLeft = 2
        } else {
            p.coyoteTimer = (p.coyoteTimer - dt).coerceAtLeast(0f)
        }

        if (jumpJustPressed) {
            p.jumpBufferTimer = 0.12f
        } else {
            p.jumpBufferTimer = (p.jumpBufferTimer - dt).coerceAtLeast(0f)
        }

        val gravDir = if (gravityFlipped) -1f else 1f
        val gravity = if (lowGravity) 1150f else 1980f

        // Perform Jump / Double Jump
        if (p.jumpBufferTimer > 0f) {
            if (p.coyoteTimer > 0f) {
                p.vy = -655f * gravDir
                p.onGround = false
                p.coyoteTimer = 0f
                p.jumpBufferTimer = 0f
                p.jumpsLeft = 1
                p.scaleX = 0.72f
                p.scaleY = 1.35f
                audio?.playJump()
                spawnDust(p.x + PLAYER_W * 0.5f, if (gravityFlipped) p.y else p.y + PLAYER_H, 5, Color(0xFFFFF1CC))
            } else if (p.jumpsLeft > 0) {
                p.vy = -595f * gravDir
                p.jumpBufferTimer = 0f
                p.jumpsLeft = 0
                p.doubleJumpSpin = 1f
                p.scaleX = 1.25f
                p.scaleY = 0.78f
                audio?.playDoubleJump()
                spawnDust(p.x + PLAYER_W * 0.5f, if (gravityFlipped) p.y else p.y + PLAYER_H, 7, theme.accent)
            }
        }

        // Frame-rate-independent variable jump height (keeps short taps snappy & springs untouched!)
        val extraJumpCutGravity = if (!jumpHeld && springLaunchTimer <= 0f) {
            if ((!gravityFlipped && p.vy < -180f) || (gravityFlipped && p.vy > 180f)) 1550f else 0f
        } else 0f

        // Gravity
        p.vy += (gravity + extraJumpCutGravity) * gravDir * dt
        p.vy = p.vy.coerceIn(-1060f, 920f)

        // Move X & resolve solid tiles
        p.x += p.vx * dt + extVx
        // Keep inside outer world side walls cleanly
        if (p.x < 0f) { p.x = 0f; p.vx = 0f }
        if (p.x + PLAYER_W > WORLD_W) { p.x = WORLD_W - PLAYER_W; p.vx = 0f }

        for (t in tiles) {
            if (!t.active) continue
            val pr = RectF(p.x, p.y, PLAYER_W, PLAYER_H)
            val tr = RectF(t.x, t.y, t.def.w, t.def.h)
            if (!pr.intersects(tr)) continue

            if (t.def.behavior == TileBehavior.FAKE_PASS) {
                if (!t.triggered) {
                    t.triggered = true
                    t.giggleTimer = 0.5f
                    t.active = false
                    t.smirked = true
                    audio?.playTrapTrigger()
                    p.eyesWideTimer = 0.6f
                    spawnText(t.x + t.def.w * 0.5f, t.y - 6f, t.def.taunt ?: "FAKE!", Color(0xFFFF595E))
                    spawnDust(t.x + t.def.w * 0.5f, t.y + t.def.h * 0.5f, 8, theme.tileHighlight)
                }
                continue
            }

            val netVx = p.vx + extVx / dt
            if (netVx > 0.1f) {
                p.x = t.x - PLAYER_W
                p.vx = 0f
            } else if (netVx < -0.1f) {
                p.x = t.x + t.def.w
                p.vx = 0f
            } else {
                // Moving wall pushed into a stationary player — resolve via shortest horizontal push-out
                val pushLeft = pr.right - tr.x
                val pushRight = tr.right - pr.x
                if (pushLeft < pushRight) {
                    p.x = t.x - PLAYER_W
                } else {
                    p.x = t.x + t.def.w
                }
            }
        }

        // Move Y & resolve solid tiles
        val wasOnGround = p.onGround
        p.onGround = false
        p.y += p.vy * dt

        for (t in tiles) {
            if (!t.active) {
                // Hidden Kaizo block check from below
                if (t.def.behavior == TileBehavior.KAIZO_HIDDEN) {
                    val pr = RectF(p.x, p.y, PLAYER_W, PLAYER_H)
                    val tr = RectF(t.x, t.y, t.def.w, t.def.h)
                    if (pr.intersects(tr) && !gravityFlipped && p.vy < 0f && p.y + 8f >= t.y + t.def.h * 0.4f) {
                        t.active = true
                        t.visible = true
                        t.triggered = true
                        t.revealPop = 1f
                        t.smirked = true
                        p.y = t.y + t.def.h
                        p.vy = 120f
                        p.eyesWideTimer = 0.5f
                        audio?.playBonk()
                        shake(6f)
                        spawnText(t.x + t.def.w * 0.5f, t.y - 8f, t.def.taunt ?: "BONK!", Color(0xFFFFB703))
                        spawnDust(t.x + t.def.w * 0.5f, t.y + t.def.h, 8, Color(0xFFFFB703))
                    }
                }
                continue
            }

            val pr = RectF(p.x, p.y, PLAYER_W, PLAYER_H)
            val tr = RectF(t.x, t.y, t.def.w, t.def.h)
            if (!pr.intersects(tr)) continue

            if (t.def.behavior == TileBehavior.FAKE_PASS) {
                if (!t.triggered) {
                    t.triggered = true
                    t.giggleTimer = 0.5f
                    t.active = false
                    t.smirked = true
                    audio?.playTrapTrigger()
                    p.eyesWideTimer = 0.6f
                    spawnText(t.x + t.def.w * 0.5f, t.y - 6f, t.def.taunt ?: "NOPE!", Color(0xFFFF595E))
                    spawnDust(t.x + t.def.w * 0.5f, t.y + t.def.h * 0.5f, 8, theme.tileHighlight)
                }
                continue
            }

            // If a lethal falling block slams straight down onto the player, squish them instead of teleporting on top!
            if (t.def.lethalOnMove && t.vy > 80f && pr.cy > tr.cy) {
                killPlayer(DeathEffect.BONK_FLATTEN, "SQUISH!")
                return
            }

            val movingDown = p.vy >= 0f && pr.cy <= tr.cy + 14f
            if (movingDown) {
                p.y = t.y - PLAYER_H
                if (!gravityFlipped) {
                    if (!wasOnGround && p.vy > 220f) {
                        p.scaleX = 1.28f
                        p.scaleY = 0.74f
                        spawnDust(p.x + PLAYER_W * 0.5f, p.y + PLAYER_H, 4, Color(0xFFFFF1CC))
                    }
                    p.onGround = true
                    onLandedOnTile(t)
                }
                p.vy = 0f
            } else {
                p.y = t.y + t.def.h
                if (gravityFlipped) {
                    if (!wasOnGround && abs(p.vy) > 220f) {
                        p.scaleX = 1.28f
                        p.scaleY = 0.74f
                    }
                    p.onGround = true
                    onLandedOnTile(t)
                } else if (t.def.lethalOnMove && t.vy > 80f) {
                    killPlayer(DeathEffect.BONK_FLATTEN, "SQUISH!")
                    return
                }
                p.vy = 0f
            }
        }

        // Check pit / ceiling out of bounds death
        if (p.y > WORLD_H + 55f || p.y + PLAYER_H < -120f) {
            killPlayer(DeathEffect.SPIN_OUT, if (gravityFlipped) "BYE SKY!" else "OOPS!")
            return
        }

        val finalPlayerRect = RectF(p.x + 3f, p.y + 3f, PLAYER_W - 6f, PLAYER_H - 6f)

        // Check falling crushing blocks
        for (t in tiles) {
            if (t.active && t.def.lethalOnMove && (abs(t.vy) > 150f || abs(t.vx) > 220f)) {
                val tr = RectF(t.x + 4f, t.y + 4f, t.def.w - 8f, t.def.h - 8f)
                if (finalPlayerRect.intersects(tr)) {
                    killPlayer(DeathEffect.BONK_FLATTEN, "SQUISHED!")
                    return
                }
            }
        }

        // Check switches
        for (sw in switches) {
            if (sw.pressed) continue
            val sr = RectF(sw.def.x, sw.def.y - 6f, sw.def.w, sw.def.h + 8f)
            if (pRect.intersects(sr)) {
                sw.pressed = true
                audio?.playTrapTrigger()
                shake(4f)
                sw.def.taunt?.let { spawnText(sw.def.x + sw.def.w * 0.5f, sw.def.y - 14f, it, Color(0xFFFFB703)) }
                activateTag(sw.def.triggerTag)
            }
        }

        // Check springs
        for (sp in springs) {
            val sr = RectF(sp.def.x + 2f, sp.def.y - 4f, sp.def.w - 4f, sp.def.h + 6f)
            if (finalPlayerRect.intersects(sr)) {
                p.vy = sp.def.launchVy * (if (gravityFlipped) -1f else 1f)
                if (sp.def.launchVx != 0f) p.vx = sp.def.launchVx
                p.onGround = false
                p.jumpsLeft = 1
                springLaunchTimer = 0.42f
                p.scaleX = 0.65f
                p.scaleY = 1.48f
                sp.compress = 1f
                audio?.playSpring()
                shake(if (sp.def.isTroll) 5f else 3f)
                if (sp.def.taunt != null) {
                    spawnText(sp.def.x + sp.def.w * 0.5f, sp.def.y - 16f, sp.def.taunt, Color(0xFFFFD166))
                }
                spawnDust(sp.def.x + sp.def.w * 0.5f, sp.def.y, 6, Color(0xFFFFD166))
            }
        }

        // Check spikes (slightly forgiving inner hitbox!)
        for (s in spikes) {
            if (!s.revealed && s.popProgress < 0.45f) continue
            val insetX = 6f
            val insetY = 7f
            val sr = when (s.def.dir) {
                SpikeDir.UP -> RectF(s.x + insetX, s.y + insetY, (s.def.w - insetX * 2f).coerceAtLeast(8f), (s.def.h - insetY).coerceAtLeast(8f))
                SpikeDir.DOWN -> RectF(s.x + insetX, s.y, (s.def.w - insetX * 2f).coerceAtLeast(8f), (s.def.h - insetY).coerceAtLeast(8f))
                SpikeDir.LEFT -> RectF(s.x + insetY, s.y + insetX, (s.def.w - insetY).coerceAtLeast(8f), (s.def.h - insetX * 2f).coerceAtLeast(8f))
                SpikeDir.RIGHT -> RectF(s.x, s.y + insetX, (s.def.w - insetY).coerceAtLeast(8f), (s.def.h - insetX * 2f).coerceAtLeast(8f))
            }
            if (finalPlayerRect.intersects(sr)) {
                killPlayer(randomFunnyDeath(), s.def.taunt ?: deathQuips.random())
                return
            }
        }

        // Check buzzsaws
        val pcx = p.x + PLAYER_W * 0.5f
        val pcy = p.y + PLAYER_H * 0.5f
        for (saw in saws) {
            if (!saw.active) continue
            if (hypot(pcx - saw.cx, pcy - saw.cy) < saw.def.radius + 11f) {
                killPlayer(DeathEffect.EXPLODE_PIXELS, saw.def.taunt ?: "CHOPPED!")
                return
            }
        }

        // Check boss & projectiles
        boss?.let { b ->
            if (!b.defeated) {
                // Check player hitting the Boss Golden Switch
                if (b.buttonActive) {
                    val br = RectF(b.buttonX - 4f, b.buttonY - 8f, 52f, 28f)
                    if (pRect.intersects(br)) {
                        damageBoss(b)
                    }
                }
                // Check boss spiky fist slam hitbox
                val fistR = RectF(b.fistTargetX - 28f, b.y + 40f + b.fistOffsetY - 24f, 56f, 48f)
                if (b.fistSlamming && finalPlayerRect.intersects(fistR)) {
                    killPlayer(DeathEffect.BONK_FLATTEN, "DEVIL SMASH!")
                    return
                }
                // Check boss body hitbox
                val bodyR = RectF(b.x - 42f, b.y - 36f, 84f, 72f)
                if (finalPlayerRect.intersects(bodyR)) {
                    killPlayer(DeathEffect.SPIN_OUT, "TOO CLOSE!")
                    return
                }
            }
        }

        for (proj in projectiles) {
            if (hypot(pcx - proj.x, pcy - proj.y) < proj.radius + 10f) {
                killPlayer(DeathEffect.EXPLODE_PIXELS, "ZAP!")
                return
            }
        }

        // Check doors
        for (door in doors) {
            if (!door.visible) continue
            val dr = RectF(door.x + 6f, door.y + 6f, door.def.w - 12f, door.def.h - 6f)
            if (!finalPlayerRect.intersects(dr)) continue
            if (door.isRunning) continue

            when (door.def.type) {
                DoorType.REAL -> {
                    // Check if it still has runaway points
                    if (door.runawayIndex < door.def.runawayPoints.size) {
                        triggerDoorRunaway(door)
                    } else {
                        door.openAmount = 1f
                        if (currentLevel.number == LevelCatalog.TOTAL_LEVELS) {
                            phase = GamePhase.BOSS_VICTORY
                            audio?.playBossVictory()
                            onBossVictory(levelDeaths)
                        } else {
                            phase = GamePhase.LEVEL_CLEAR
                            audio?.playLevelClear()
                            onLevelClear(currentLevel.number, levelDeaths)
                        }
                        spawnDust(door.x + door.def.w * 0.5f, door.y + door.def.h * 0.5f, 22, Color(0xFFFFB703))
                        return
                    }
                }
                DoorType.FAKE_KILL -> {
                    if (!door.fakeTriggered) {
                        door.fakeTriggered = true
                        audio?.playFakeDoor()
                        killPlayer(DeathEffect.GHOST_FLOAT, door.def.taunt ?: "FAKE DOOR!")
                        return
                    }
                }
                DoorType.FAKE_VANISH -> {
                    if (!door.fakeTriggered) {
                        door.fakeTriggered = true
                        door.visible = false
                        audio?.playFakeDoor()
                        shake(6f)
                        p.eyesWideTimer = 0.7f
                        spawnDust(door.x + door.def.w * 0.5f, door.y + door.def.h * 0.5f, 16, Color(0xFFFF595E))
                        spawnText(door.x + door.def.w * 0.5f, door.y, door.def.taunt ?: "NOT REAL!", Color(0xFFFF595E), 1.25f)
                        door.def.revealsDoorId?.let { targetId ->
                            doors.firstOrNull { it.def.id == targetId }?.let { realDoor ->
                                realDoor.visible = true
                                spawnDust(realDoor.x + realDoor.def.w * 0.5f, realDoor.y + realDoor.def.h * 0.5f, 14, theme.doorGlow)
                            }
                        }
                    }
                }
                DoorType.FALL_AWAY -> {
                    door.falling = true
                    door.vy = 140f
                    audio?.playFakeDoor()
                    spawnText(door.x + door.def.w * 0.5f, door.y - 10f, door.def.taunt ?: "BYE DOOR!", Color(0xFFFFB703))
                }
            }
        }
    }

    private fun onLandedOnTile(t: RuntimeTile) {
        if (t.def.behavior == TileBehavior.COLLAPSE_DELAY && !t.triggered) {
            t.triggered = true
            t.collapseTimer = t.def.collapseDelay
            audio?.playCrumble()
            if (t.def.taunt != null) {
                spawnText(t.x + t.def.w * 0.5f, t.y - 8f, t.def.taunt, Color(0xFFFFB703))
            }
        }
        // Carry player horizontally with sliding/patrolling tile
        if (t.vx != 0f) {
            player.x += t.vx * fixedDt
        }
    }

    private fun activateTag(tag: String) {
        for (t in tiles) {
            if (t.def.triggerTag != tag) continue
            when (t.def.behavior) {
                TileBehavior.VANISH_ON_TRIGGER -> {
                    t.active = false; t.visible = false; t.collapsed = true
                    spawnDust(t.x + t.def.w * 0.5f, t.y + t.def.h * 0.5f, 10, theme.tileHighlight)
                }
                TileBehavior.APPEAR_ON_TRIGGER -> {
                    t.active = true; t.visible = true; t.revealPop = 1f
                    spawnDust(t.x + t.def.w * 0.5f, t.y + t.def.h * 0.5f, 10, theme.accent)
                }
                TileBehavior.FALL_ON_TRIGGER, TileBehavior.SLIDE_ON_TRIGGER -> {
                    t.triggered = true
                }
                else -> {}
            }
        }
        for (s in spikes) {
            if (s.def.triggerTag == tag) {
                s.revealed = true
                s.triggered = true
                audio?.playSpikePop()
            }
        }
        for (saw in saws) {
            if (saw.def.triggerTag == tag) {
                saw.triggered = true
                saw.active = true
                audio?.playTrapTrigger()
            }
        }
        for (d in doors) {
            if (d.def.triggerTag == tag) {
                d.visible = true
                spawnDust(d.x + d.def.w * 0.5f, d.y + d.def.h * 0.5f, 14, theme.doorGlow)
            }
        }
    }

    private fun updateZones() {
        val pcx = player.x + PLAYER_W * 0.5f
        val pcy = player.y + PLAYER_H * 0.5f
        windForce = 0f

        for (z in zones) {
            if (!z.def.rect.contains(pcx, pcy)) continue
            if (z.def.type == ZoneType.WIND) {
                windForce = z.def.forceX
                if (!z.triggered && z.def.taunt != null) {
                    z.triggered = true
                    spawnText(pcx, pcy - 28f, z.def.taunt, Color(0xFF56CFE1))
                }
                continue
            }
            if (z.def.oneShot && z.triggered) continue
            z.triggered = true
            when (z.def.type) {
                ZoneType.REVERSE_CONTROLS -> {
                    if (!controlsReversed) {
                        controlsReversed = true
                        audio?.playReverse()
                        showBanner(z.def.taunt ?: "CONTROLS REVERSED!", 2.1f)
                        player.eyesWideTimer = 0.8f
                    }
                }
                ZoneType.NORMAL_CONTROLS -> {
                    if (controlsReversed) {
                        controlsReversed = false
                        audio?.playReverse()
                        showBanner(z.def.taunt ?: "BACK TO NORMAL!", 1.5f)
                    }
                }
                ZoneType.GRAVITY_FLIP -> {
                    if (!gravityFlipped) {
                        gravityFlipped = true
                        player.vy = -120f
                        player.onGround = false
                        audio?.playGravityFlip()
                        showBanner(z.def.taunt ?: "UP IS DOWN!", 1.8f)
                    }
                }
                ZoneType.GRAVITY_NORMAL -> {
                    if (gravityFlipped) {
                        gravityFlipped = false
                        player.vy = 120f
                        player.onGround = false
                        audio?.playGravityFlip()
                        showBanner(z.def.taunt ?: "GRAVITY FIXED!", 1.4f)
                    }
                }
                ZoneType.LOW_GRAVITY -> {
                    lowGravity = true
                    showBanner(z.def.taunt ?: "MOON MODE!", 1.5f)
                }
                ZoneType.TAUNT -> {
                    z.def.taunt?.let {
                        spawnText(pcx, player.y - 16f, it, Color(0xFFFFB703))
                    }
                }
                ZoneType.WIND -> {}
            }
        }
    }

    private fun updateTiles(dt: Float) {
        val pcx = player.x + PLAYER_W * 0.5f
        val pcy = player.y + PLAYER_H * 0.5f

        for (t in tiles) {
            if (t.revealPop > 0f) t.revealPop = (t.revealPop - dt * 5f).coerceAtLeast(0f)
            if (t.giggleTimer > 0f) t.giggleTimer = (t.giggleTimer - dt).coerceAtLeast(0f)
            t.vx = 0f
            t.vy = 0f

            // Trigger zone check
            val trig = t.def.triggerRect
            if (!t.triggered && trig != null && trig.contains(pcx, pcy)) {
                t.triggered = true
                when (t.def.behavior) {
                    TileBehavior.VANISH_ON_TRIGGER -> {
                        t.active = false
                        t.visible = false
                        t.collapsed = true
                        audio?.playCrumble()
                        player.eyesWideTimer = 0.5f
                        shake(4f)
                        spawnDust(t.x + t.def.w * 0.5f, t.y + t.def.h * 0.5f, 12, theme.tileHighlight)
                        t.def.taunt?.let { spawnText(t.x + t.def.w * 0.5f, t.y - 8f, it, Color(0xFFFF595E)) }
                    }
                    TileBehavior.APPEAR_ON_TRIGGER -> {
                        t.active = true
                        t.visible = true
                        t.revealPop = 1f
                        audio?.playBonk()
                        shake(5f)
                        spawnDust(t.x + t.def.w * 0.5f, t.y + t.def.h * 0.5f, 10, theme.accent)
                        t.def.taunt?.let { spawnText(t.x + t.def.w * 0.5f, t.y - 8f, it, Color(0xFFFFB703)) }
                    }
                    TileBehavior.FALL_ON_TRIGGER, TileBehavior.SLIDE_ON_TRIGGER -> {
                        audio?.playTrapTrigger()
                        t.def.taunt?.let { spawnText(t.x + t.def.w * 0.5f, t.y - 10f, it, Color(0xFFFFB703)) }
                    }
                    else -> {}
                }
            }

            // Collapse delay timer
            if (t.def.behavior == TileBehavior.COLLAPSE_DELAY && t.triggered && !t.collapsed) {
                t.collapseTimer -= dt
                if (t.collapseTimer <= 0f) {
                    t.collapsed = true
                    t.active = false
                    t.visible = false
                    shake(3f)
                    spawnDust(t.x + t.def.w * 0.5f, t.y + t.def.h * 0.5f, 10, theme.tileHighlight)
                }
            }

            // Slide / fall motion
            if ((t.def.behavior == TileBehavior.FALL_ON_TRIGGER || t.def.behavior == TileBehavior.SLIDE_ON_TRIGGER) && t.triggered) {
                val tx = t.def.x + t.def.moveDx
                val ty = t.def.y + t.def.moveDy
                val dx = tx - t.x
                val dy = ty - t.y
                val dist = hypot(dx, dy)
                if (dist > 1f) {
                    val step = min(dist, t.def.moveSpeed * dt)
                    t.vx = (dx / dist) * (step / dt)
                    t.vy = (dy / dist) * (step / dt)
                    t.x += (dx / dist) * step
                    t.y += (dy / dist) * step
                    if (hypot(tx - t.x, ty - t.y) <= 1.5f && t.def.behavior == TileBehavior.FALL_ON_TRIGGER) {
                        shake(6f)
                        spawnDust(t.x + t.def.w * 0.5f, t.y + t.def.h, 8, theme.tileHighlight)
                    }
                }
            }

            // Continuous patrol
            if (t.def.behavior == TileBehavior.PATROL) {
                val tx = if (t.patrolForward) t.def.x + t.def.moveDx else t.def.x
                val ty = if (t.patrolForward) t.def.y + t.def.moveDy else t.def.y
                val dx = tx - t.x
                val dy = ty - t.y
                val dist = hypot(dx, dy)
                if (dist < 2f) {
                    t.patrolForward = !t.patrolForward
                } else {
                    val step = min(dist, t.def.moveSpeed * dt)
                    t.vx = (dx / dist) * (step / dt)
                    t.vy = (dy / dist) * (step / dt)
                    t.x += (dx / dist) * step
                    t.y += (dy / dist) * step
                }
            }
        }
    }

    private fun updateSpikes(dt: Float) {
        val pcx = player.x + PLAYER_W * 0.5f
        val pcy = player.y + PLAYER_H * 0.5f

        for (s in spikes) {
            val trig = s.def.triggerRect
            if (!s.triggered && trig != null && trig.contains(pcx, pcy)) {
                s.triggered = true
                if (!s.revealed) {
                    s.revealed = true
                    audio?.playSpikePop()
                    player.eyesWideTimer = 0.45f
                    s.def.taunt?.let { spawnText(s.x + s.def.w * 0.5f, s.y - 14f, it, Color(0xFFFF595E)) }
                } else if (s.def.slideDx != 0f || s.def.slideDy != 0f) {
                    audio?.playSpikePop()
                    s.def.taunt?.let { spawnText(s.x + s.def.w * 0.5f, s.y - 14f, it, Color(0xFFFF595E)) }
                }
            }

            if (s.revealed && s.popProgress < 1f) {
                s.popProgress = (s.popProgress + dt * 9f).coerceAtMost(1f)
            }

            if (s.triggered && (s.def.slideDx != 0f || s.def.slideDy != 0f)) {
                val tx = s.def.x + s.def.slideDx
                val ty = s.def.y + s.def.slideDy
                val dx = tx - s.x
                val dy = ty - s.y
                val dist = hypot(dx, dy)
                if (dist > 1f) {
                    val step = min(dist, s.def.slideSpeed * dt)
                    s.x += (dx / dist) * step
                    s.y += (dy / dist) * step
                }
            }

            if (s.triggered && s.def.chasePlayerX) {
                val targetX = (player.x + PLAYER_W * 0.5f) - s.def.w * 0.5f
                val dx = targetX - s.x
                val step = dx.coerceIn(-s.def.slideSpeed * dt, s.def.slideSpeed * dt)
                s.x += step
            }
        }
    }

    private fun updateSaws(dt: Float) {
        val pcx = player.x + PLAYER_W * 0.5f
        val pcy = player.y + PLAYER_H * 0.5f

        for (saw in saws) {
            if (!saw.triggered && saw.def.triggerRect?.contains(pcx, pcy) == true) {
                saw.triggered = true
                saw.active = true
                audio?.playTrapTrigger()
                saw.def.taunt?.let { spawnText(saw.cx, saw.cy - 30f, it, Color(0xFFFF595E)) }
            }
            if (!saw.active) continue
            saw.angle += 420f * dt
            val tx = if (saw.forward) saw.def.endX else saw.def.cx
            val ty = if (saw.forward) saw.def.endY else saw.def.cy
            val dx = tx - saw.cx
            val dy = ty - saw.cy
            val dist = hypot(dx, dy)
            if (dist < 2f) {
                if (!saw.def.oneShotTrigger) saw.forward = !saw.forward
            } else {
                val step = min(dist, saw.def.speed * dt)
                saw.cx += (dx / dist) * step
                saw.cy += (dy / dist) * step
            }
        }
    }

    private fun updateSprings(dt: Float) {
        for (sp in springs) {
            if (sp.compress > 0f) sp.compress = (sp.compress - dt * 5f).coerceAtLeast(0f)
        }
    }

    private fun updateDoors(dt: Float) {
        val pcx = player.x + PLAYER_W * 0.5f
        val pcy = player.y + PLAYER_H * 0.5f

        for (d in doors) {
            if (!d.visible) continue
            if (d.def.type == DoorType.REAL && d.runawayIndex < d.def.runawayPoints.size && !d.isRunning) {
                val dist = hypot(pcx - (d.x + d.def.w * 0.5f), pcy - (d.y + d.def.h * 0.5f))
                if (dist < d.def.runawayRadius) {
                    triggerDoorRunaway(d)
                }
            }
            if (d.isRunning) {
                d.legPhase += dt * 26f
                val dx = d.targetX - d.x
                val dy = d.targetY - d.y
                val dist = hypot(dx, dy)
                if (dist < 3f) {
                    d.x = d.targetX
                    d.y = d.targetY
                    d.isRunning = false
                } else {
                    val step = min(dist, d.def.runawaySpeed * dt)
                    d.x += (dx / dist) * step
                    d.y += (dy / dist) * step
                }
            }
            if (d.falling) {
                d.vy += 1200f * dt
                d.y += d.vy * dt
                if (d.y > WORLD_H + 120f) d.visible = false
            }
        }
    }

    private fun triggerDoorRunaway(d: RuntimeDoor) {
        val pt = d.def.runawayPoints[d.runawayIndex]
        d.runawayIndex++
        d.targetX = pt.first
        d.targetY = pt.second
        d.isRunning = true
        player.eyesWideTimer = 0.65f
        audio?.playFakeDoor()
        shake(3.5f)
        spawnText(d.x + d.def.w * 0.5f, d.y - 12f, d.def.taunt ?: "NOPE! OVER HERE!", Color(0xFFFFB703), 1.15f)
    }

    private fun updateBoss(dt: Float) {
        val b = boss ?: return
        b.time += dt
        if (b.hitFlash > 0f) b.hitFlash = (b.hitFlash - dt * 4f).coerceAtLeast(0f)
        if (b.laughing > 0f) b.laughing = (b.laughing - dt).coerceAtLeast(0f)

        if (b.defeated) {
            b.defeatTimer += dt
            return
        }

        // Bobbing patrol motion
        val moveSpeed = when (b.phase) {
            1 -> 130f
            2 -> 210f
            else -> 285f
        }
        b.x += b.dir * moveSpeed * dt
        if (b.x > 960f) b.dir = -1f
        if (b.x < 240f) b.dir = 1f
        b.y = b.baseY + sin(b.time * (2.2f + b.phase * 0.5f)) * 18f

        // Button cooldown after hit
        if (!b.buttonActive) {
            b.buttonCooldown -= dt
            if (b.buttonCooldown <= 0f) {
                b.buttonIndex = (b.buttonIndex + 1) % bossButtonSpots.size
                b.buttonX = bossButtonSpots[b.buttonIndex].first
                b.buttonY = bossButtonSpots[b.buttonIndex].second
                b.buttonActive = true
                spawnDust(b.buttonX + 22f, b.buttonY + 8f, 10, Color(0xFFFFB703))
            }
        }

        // Fist slam animation
        if (b.fistSlamming) {
            b.fistOffsetY += dt * 780f
            if (b.fistOffsetY > 310f) {
                b.fistSlamming = false
                shake(9f)
                audio?.playBonk()
                spawnDust(b.fistTargetX, 550f, 14, Color(0xFFFF595E))
                b.fistOffsetY = 0f
            }
        }

        // Attack loop escalating by phase
        b.attackTimer -= dt
        if (b.attackTimer <= 0f) {
            val attackChoice = Random.nextInt(if (b.phase >= 2) 3 else 2)
            when (attackChoice) {
                0 -> {
                    // Aimed fire-spike projectiles
                    val count = if (b.phase == 3) 3 else 1
                    repeat(count) { i ->
                        val spread = (i - count / 2) * 0.24f
                        val dx = (player.x + PLAYER_W * 0.5f) - b.x
                        val dy = (player.y + PLAYER_H * 0.5f) - b.y
                        val baseAngle = kotlin.math.atan2(dy, dx) + spread
                        val speed = 290f + b.phase * 45f
                        projectiles.add(
                            RuntimeProjectile(
                                x = b.x,
                                y = b.y + 20f,
                                vx = cos(baseAngle) * speed,
                                vy = sin(baseAngle) * speed
                            )
                        )
                    }
                    b.laughing = 0.6f
                    audio?.playSpikePop()
                }
                1 -> {
                    // Ceiling spike rain!
                    val rainCount = 3 + b.phase
                    repeat(rainCount) {
                        projectiles.add(
                            RuntimeProjectile(
                                x = 140f + Random.nextFloat() * 920f,
                                y = 40f,
                                vx = 0f,
                                vy = 260f + b.phase * 40f,
                                isSpikeRain = true,
                                life = 4f
                            )
                        )
                    }
                    audio?.playTrapTrigger()
                    spawnText(b.x, b.y - 54f, "SPIKE RAIN!", Color(0xFFFFB703))
                }
                2 -> {
                    // Spiky fist slam + brief troll reverse
                    b.fistTargetX = (player.x + PLAYER_W * 0.5f).coerceIn(180f, 1020f)
                    b.fistOffsetY = 0f
                    b.fistSlamming = true
                    b.laughing = 0.7f
                    if (b.phase == 2 && Random.nextFloat() < 0.45f) {
                        controlsReversed = !controlsReversed
                        audio?.playReverse()
                        showBanner(if (controlsReversed) "HAHA! REVERSED!" else "OKAY, NORMAL!", 1.4f)
                    }
                }
            }
            b.attackTimer = when (b.phase) {
                1 -> 2.1f
                2 -> 1.65f
                else -> 1.25f
            }
        }
    }

    private fun damageBoss(b: BossState) {
        b.hp--
        b.hitFlash = 1f
        b.buttonActive = false
        b.buttonCooldown = 1.65f
        hitstopTimer = 0.08f
        shake(12f)
        audio?.playBossHit()
        spawnDust(b.x, b.y, 20, Color(0xFFFFB703))

        if (b.hp <= 0) {
            b.defeated = true
            controlsReversed = false
            projectiles.clear()
            saws.forEach { it.active = false }
            audio?.playBossVictory()
            showBanner("DEVIL DEFEATED!", 2.4f)
            spawnText(b.x, b.y - 30f, "NOOOO!!", Color(0xFFFF595E), 1.6f)
            // Massive confetti explosion!
            repeat(40) {
                val c = listOf(Color(0xFFFFB703), Color(0xFFFF595E), Color(0xFFFFF1CC), Color(0xFF2EC4B6)).random()
                particles.add(
                    Particle(
                        x = b.x, y = b.y,
                        vx = Random.nextFloat() * 520f - 260f,
                        vy = Random.nextFloat() * -420f - 60f,
                        size = 8f + Random.nextFloat() * 9f,
                        color = c, life = 1.6f, maxLife = 1.6f,
                        gravity = 600f, vRot = Random.nextFloat() * 14f - 7f
                    )
                )
            }
            // Reveal the final victory door (which does ONE last tiny troll runaway!)
            doors.firstOrNull { it.def.id == "boss_exit" }?.let { d ->
                d.visible = true
                spawnDust(d.x + d.def.w * 0.5f, d.y + d.def.h * 0.5f, 18, Color(0xFFFFB703))
            }
        } else {
            b.phase = when (b.hp) {
                3 -> 2
                2 -> 2
                else -> 3
            }
            val taunt = listOf("OW! MY HORNS!", "HEY! STOP THAT!", "OKAY, NO MORE MR. NICE DEVIL!").random()
            b.lastHitTaunt = taunt
            spawnText(b.x, b.y - 58f, taunt, Color(0xFFFFB703), 1.25f)
            if (b.hp == 1) {
                showBanner("FINAL PHASE!", 1.5f)
            }
        }
    }

    private fun updateProjectiles(dt: Float) {
        val iter = projectiles.iterator()
        while (iter.hasNext()) {
            val pr = iter.next()
            pr.x += pr.vx * dt
            pr.y += pr.vy * dt
            pr.rotation += 420f * dt
            pr.life -= dt
            if (pr.life <= 0f || pr.x < -60f || pr.x > WORLD_W + 60f || pr.y > WORLD_H + 60f || pr.y < -80f) {
                iter.remove()
            }
        }
    }

    private fun killPlayer(effect: DeathEffect, message: String) {
        if (phase != GamePhase.PLAYING) return
        phase = GamePhase.DEAD
        player.alive = false
        player.deathEffect = effect
        player.deathTimer = 0f
        player.ghostY = player.y
        if (effect == DeathEffect.SPIN_OUT) {
            player.vx = (if (Random.nextBoolean()) 1f else -1f) * 260f
            player.vy = -520f
        }
        hitstopTimer = 0.055f
        shake(10f)
        levelDeaths++
        totalDeaths++
        audio?.playDeath()
        onVibrate(true)
        onDeath(currentLevel.number)

        // Track chalk death X mark & tease repeat failures
        val existingIdx = deathMarks.indexOfFirst { hypot(it.x - (player.x + PLAYER_W * 0.5f), it.y - (player.y + PLAYER_H * 0.5f)) < 38f }
        val finalMsg = if (existingIdx >= 0) {
            val prev = deathMarks[existingIdx]
            deathMarks[existingIdx] = prev.copy(count = prev.count + 1)
            if (prev.count >= 2) "AGAIN?!" else message
        } else {
            if (deathMarks.size >= 14) deathMarks.removeAt(0)
            deathMarks.add(DeathMark(player.x + PLAYER_W * 0.5f, player.y + PLAYER_H * 0.5f))
            message
        }

        spawnText(
            x = (player.x + PLAYER_W * 0.5f).coerceIn(90f, WORLD_W - 90f),
            y = (player.y - 12f).coerceIn(60f, WORLD_H - 90f),
            text = finalMsg,
            color = Color(0xFFFF595E),
            scale = 1.3f
        )

        // Chunky pixel explosion
        val burstCount = when (effect) {
            DeathEffect.EXPLODE_PIXELS -> 24
            DeathEffect.CRUMBLE_DUST -> 18
            else -> 12
        }
        repeat(burstCount) { i ->
            val ang = Random.nextFloat() * 6.28318f
            val spd = 90f + Random.nextFloat() * 340f
            val col = when {
                i % 3 == 0 -> Color(0xFFFFF1CC)
                i % 3 == 1 -> theme.accent
                else -> Color(0xFFFF595E)
            }
            particles.add(
                Particle(
                    x = player.x + PLAYER_W * 0.5f,
                    y = player.y + PLAYER_H * 0.5f,
                    vx = cos(ang) * spd,
                    vy = sin(ang) * spd - 140f,
                    size = 6f + Random.nextFloat() * 8f,
                    color = col,
                    life = 0.75f + Random.nextFloat() * 0.45f,
                    maxLife = 1.2f,
                    gravity = 920f,
                    vRot = Random.nextFloat() * 14f - 7f
                )
            )
        }
    }

    private fun randomFunnyDeath(): DeathEffect = when (Random.nextInt(5)) {
        0 -> DeathEffect.EXPLODE_PIXELS
        1 -> DeathEffect.BONK_FLATTEN
        2 -> DeathEffect.GHOST_FLOAT
        3 -> DeathEffect.SPIN_OUT
        else -> DeathEffect.CRUMBLE_DUST
    }

    private fun shake(amount: Float) {
        shakeIntensity = maxOf(shakeIntensity, amount)
    }

    private fun showBanner(text: String, duration: Float) {
        bannerText = text
        bannerTimer = duration
    }

    private fun spawnDust(x: Float, y: Float, count: Int, color: Color) {
        repeat(count) {
            particles.add(
                Particle(
                    x = x + Random.nextFloat() * 14f - 7f,
                    y = y + Random.nextFloat() * 10f - 5f,
                    vx = Random.nextFloat() * 180f - 90f,
                    vy = -40f - Random.nextFloat() * 150f,
                    size = 5f + Random.nextFloat() * 6f,
                    color = color,
                    life = 0.35f + Random.nextFloat() * 0.25f,
                    maxLife = 0.6f,
                    gravity = 380f
                )
            )
        }
    }

    private fun spawnText(x: Float, y: Float, text: String, color: Color, scale: Float = 1f) {
        floatingTexts.add(
            FloatingText(
                x = x.coerceIn(95f, WORLD_W - 95f),
                y = y.coerceIn(50f, WORLD_H - 60f),
                text = text,
                color = color,
                scale = scale
            )
        )
    }

    private fun updateParticlesAndTexts(dt: Float) {
        val pIter = particles.iterator()
        while (pIter.hasNext()) {
            val pt = pIter.next()
            pt.x += pt.vx * dt
            pt.y += pt.vy * dt
            pt.vy += pt.gravity * dt
            pt.rotation += pt.vRot * dt
            pt.life -= dt
            if (pt.life <= 0f) pIter.remove()
        }

        val tIter = floatingTexts.iterator()
        while (tIter.hasNext()) {
            val ft = tIter.next()
            ft.y += ft.vy * dt
            ft.vy *= 0.94f
            ft.life -= dt
            if (ft.life <= 0f) tIter.remove()
        }
    }

    fun snapshot(): GameSnapshot = GameSnapshot(
        level = currentLevel,
        theme = theme,
        phase = phase,
        player = player.copy(),
        tiles = tiles.toList(),
        spikes = spikes.toList(),
        saws = saws.toList(),
        springs = springs.toList(),
        doors = doors.toList(),
        switches = switches.toList(),
        projectiles = projectiles.toList(),
        boss = boss?.copy(),
        particles = particles.toList(),
        floatingTexts = floatingTexts.toList(),
        deathMarks = deathMarks.toList(),
        controlsReversed = controlsReversed,
        gravityFlipped = gravityFlipped,
        lowGravity = lowGravity,
        windForce = windForce,
        shakeX = shakeX,
        shakeY = shakeY,
        levelDeaths = levelDeaths,
        totalDeaths = totalDeaths,
        elapsedTime = elapsedTime,
        worldTime = worldTime,
        activeBanner = bannerText,
        activeBannerTimer = bannerTimer,
        frameTick = frameTick
    )
}
