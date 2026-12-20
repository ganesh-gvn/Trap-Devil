package com.example.game

/**
 * Helper builders for clean, mathematically solvable troll level definitions.
 */
internal object LevelDsl {
    fun floor(id: String, x: Float, w: Float, y: Float = 540f, h: Float = 150f, behavior: TileBehavior = TileBehavior.SOLID, triggerRect: RectF? = null, triggerTag: String? = null, taunt: String? = null, showCrackHint: Boolean = false) =
        TileDef(id = id, x = x, y = y, w = w, h = h, behavior = behavior, triggerRect = triggerRect, triggerTag = triggerTag, taunt = taunt, showCrackHint = showCrackHint)

    fun plat(id: String, x: Float, y: Float, w: Float, h: Float = 30f, behavior: TileBehavior = TileBehavior.SOLID, triggerRect: RectF? = null, triggerTag: String? = null, moveDx: Float = 0f, moveDy: Float = 0f, moveSpeed: Float = 260f, collapseDelay: Float = 0.28f, conveyorSpeed: Float = 180f, lethalOnMove: Boolean = false, taunt: String? = null, showCrackHint: Boolean = false) =
        TileDef(id = id, x = x, y = y, w = w, h = h, behavior = behavior, triggerRect = triggerRect, triggerTag = triggerTag, moveDx = moveDx, moveDy = moveDy, moveSpeed = moveSpeed, collapseDelay = collapseDelay, conveyorSpeed = conveyorSpeed, lethalOnMove = lethalOnMove, taunt = taunt, showCrackHint = showCrackHint)

    fun ceiling(id: String = "ceil", x: Float = 0f, w: Float = WORLD_W, h: Float = 50f) =
        TileDef(id = id, x = x, y = 0f, w = w, h = h)

    fun spikeUp(id: String, x: Float, y: Float = 508f, w: Float = 44f, h: Float = 32f, hidden: Boolean = false, trig: RectF? = null, tag: String? = null, slideDx: Float = 0f, slideDy: Float = 0f, slideSpeed: Float = 380f, chase: Boolean = false, taunt: String? = null) =
        SpikeDef(id = id, x = x, y = y, w = w, h = h, dir = SpikeDir.UP, startsHidden = hidden, triggerRect = trig, triggerTag = tag, slideDx = slideDx, slideDy = slideDy, slideSpeed = slideSpeed, chasePlayerX = chase, taunt = taunt)

    fun spikeDown(id: String, x: Float, y: Float = 50f, w: Float = 44f, h: Float = 34f, hidden: Boolean = false, trig: RectF? = null, tag: String? = null, slideDy: Float = 0f, slideSpeed: Float = 460f, taunt: String? = null) =
        SpikeDef(id = id, x = x, y = y, w = w, h = h, dir = SpikeDir.DOWN, startsHidden = hidden, triggerRect = trig, triggerTag = tag, slideDy = slideDy, slideSpeed = slideSpeed, taunt = taunt)

    fun spikeLeft(id: String, x: Float, y: Float, w: Float = 32f, h: Float = 44f, hidden: Boolean = false, trig: RectF? = null, slideDx: Float = 0f, slideSpeed: Float = 420f, taunt: String? = null) =
        SpikeDef(id = id, x = x, y = y, w = w, h = h, dir = SpikeDir.LEFT, startsHidden = hidden, triggerRect = trig, slideDx = slideDx, slideSpeed = slideSpeed, taunt = taunt)

    fun spikeRight(id: String, x: Float, y: Float, w: Float = 32f, h: Float = 44f, hidden: Boolean = false, trig: RectF? = null, slideDx: Float = 0f, slideSpeed: Float = 420f, taunt: String? = null) =
        SpikeDef(id = id, x = x, y = y, w = w, h = h, dir = SpikeDir.RIGHT, startsHidden = hidden, triggerRect = trig, slideDx = slideDx, slideSpeed = slideSpeed, taunt = taunt)
}

internal object LevelsPart1 {
    private val d = LevelDsl

    val levels: List<LevelDef> = listOf(
        // 1: Classic opening disappearing pit!
        LevelDef(
            number = 1, title = "TOTALLY SAFE", worldThemeId = 0,
            hintText = "Just walk to the door. Probably.",
            tiles = listOf(
                d.floor("f1", 0f, 430f),
                d.floor("f2", 430f, 150f, behavior = TileBehavior.VANISH_ON_TRIGGER, triggerRect = RectF(340f, 350f, 150f, 200f), taunt = "NOPE!"),
                d.floor("f3", 580f, 620f),
                d.ceiling()
            ),
            doors = listOf(DoorDef("exit", 1040f, 468f))
        ),

        // 2: Sliding floor spike ambush!
        LevelDef(
            number = 2, title = "SHY SPIKES", worldThemeId = 0,
            tiles = listOf(d.floor("f1", 0f, WORLD_W), d.ceiling()),
            spikes = listOf(
                d.spikeUp("s1", 360f, hidden = true, trig = RectF(260f, 360f, 140f, 190f), taunt = "BOO!"),
                d.spikeUp("s2", 620f, w = 88f, trig = RectF(500f, 300f, 180f, 250f), slideDx = 140f, slideSpeed = 360f, taunt = "SCARY!"),
                d.spikeUp("s3", 930f, hidden = true, trig = RectF(850f, 340f, 120f, 210f), taunt = "WATCH OUT!")
            ),
            doors = listOf(DoorDef("exit", 1060f, 468f))
        ),

        // 3: Runaway exit door!
        LevelDef(
            number = 3, title = "DOOR? WHAT DOOR?", worldThemeId = 0,
            tiles = listOf(
                d.floor("f1", 0f, 480f),
                d.floor("f2", 600f, 600f),
                d.plat("p1", 760f, 400f, 170f),
                d.ceiling()
            ),
            spikes = listOf(
                d.spikeUp("s1", 495f, y = 620f, w = 90f)
            ),
            doors = listOf(
                DoorDef(
                    id = "exit", x = 390f, y = 468f,
                    runawayPoints = listOf(960f to 468f, 820f to 328f),
                    runawayRadius = 95f, runawaySpeed = 560f,
                    taunt = "OVER HERE!"
                )
            )
        ),

        // 4: Falling ceiling crusher + pit!
        LevelDef(
            number = 4, title = "HEADS UP", worldThemeId = 0,
            tiles = listOf(
                d.floor("f1", 0f, 420f),
                d.floor("f2", 540f, 660f),
                d.plat("fall1", 320f, 80f, 110f, 60f, behavior = TileBehavior.FALL_ON_TRIGGER, triggerRect = RectF(270f, 250f, 180f, 300f), moveDy = 400f, moveSpeed = 520f, lethalOnMove = true, taunt = "BONK!"),
                d.plat("fall2", 720f, 80f, 160f, 70f, behavior = TileBehavior.FALL_ON_TRIGGER, triggerRect = RectF(670f, 250f, 200f, 300f), moveDy = 390f, moveSpeed = 560f, lethalOnMove = true, taunt = "WATCH TOP!"),
                d.ceiling()
            ),
            spikes = listOf(d.spikeUp("s1", 920f, hidden = true, trig = RectF(850f, 360f, 120f, 190f), taunt = "HEH!")),
            doors = listOf(DoorDef("exit", 1070f, 468f))
        ),

        // 5: Fake safe platforms + kaizo surprise block!
        LevelDef(
            number = 5, title = "TRUST ISSUES", worldThemeId = 0,
            tiles = listOf(
                d.floor("f1", 0f, 260f),
                d.plat("p1", 340f, 490f, 120f, behavior = TileBehavior.FAKE_PASS, taunt = "FAKE!"),
                d.plat("p2", 340f, 405f, 120f),
                d.plat("k1", 500f, 360f, 64f, 40f, behavior = TileBehavior.KAIZO_HIDDEN, taunt = "BONK!"),
                d.plat("p3", 580f, 430f, 120f),
                d.plat("p4", 770f, 490f, 120f, behavior = TileBehavior.FAKE_PASS, taunt = "NOPE!"),
                d.plat("p5", 760f, 385f, 130f),
                d.floor("f2", 950f, 250f),
                d.ceiling()
            ),
            doors = listOf(DoorDef("exit", 1060f, 468f))
        ),

        // 6: Mint Cavern — Collapsing bridge!
        LevelDef(
            number = 6, title = "RUN DON'T STOP", worldThemeId = 1,
            tiles = listOf(
                d.floor("f1", 0f, 220f),
                d.plat("c1", 250f, 540f, 110f, 38f, behavior = TileBehavior.COLLAPSE_DELAY, collapseDelay = 0.22f, showCrackHint = true),
                d.plat("c2", 385f, 500f, 110f, 38f, behavior = TileBehavior.COLLAPSE_DELAY, collapseDelay = 0.20f, showCrackHint = true),
                d.plat("c3", 525f, 460f, 110f, 38f, behavior = TileBehavior.COLLAPSE_DELAY, collapseDelay = 0.19f, showCrackHint = true),
                d.plat("c4", 670f, 490f, 110f, 38f, behavior = TileBehavior.COLLAPSE_DELAY, collapseDelay = 0.18f, showCrackHint = true),
                d.plat("c5", 815f, 520f, 110f, 38f, behavior = TileBehavior.COLLAPSE_DELAY, collapseDelay = 0.22f, showCrackHint = true),
                d.floor("f2", 960f, 240f),
                d.ceiling()
            ),
            spikes = listOf(d.spikeDown("sd1", 560f, y = 50f, w = 88f, hidden = true, trig = RectF(500f, 200f, 150f, 300f), slideDy = 240f, taunt = "ZOOM!")),
            doors = listOf(DoorDef("exit", 1060f, 468f))
        ),

        // 7: Fake exit door kills, real one behind!
        LevelDef(
            number = 7, title = "WRONG DOOR", worldThemeId = 1,
            tiles = listOf(
                d.floor("f1", 0f, WORLD_W),
                d.plat("p1", 100f, 390f, 150f),
                d.plat("p2", 420f, 330f, 170f),
                d.plat("p3", 780f, 380f, 170f),
                d.ceiling()
            ),
            spikes = listOf(
                d.spikeUp("s1", 560f, hidden = true, trig = RectF(460f, 420f, 160f, 130f), taunt = "NOPE!")
            ),
            doors = listOf(
                DoorDef("fake1", 1040f, 468f, type = DoorType.FAKE_VANISH, revealsDoorId = "real1", taunt = "JK! LOOK UP!"),
                DoorDef("real1", 140f, 318f, type = DoorType.REAL, startsHidden = true)
            )
        ),

        // 8: Troll spring sends you into ceiling spikes!
        LevelDef(
            number = 8, title = "BOING OF DOOM", worldThemeId = 1,
            tiles = listOf(
                d.floor("f1", 0f, 440f),
                d.floor("f2", 520f, 680f),
                d.plat("p1", 670f, 360f, 150f),
                d.plat("p2", 900f, 290f, 200f),
                d.ceiling()
            ),
            springs = listOf(
                SpringDef("troll_sp", 340f, 522f, launchVy = -1050f, isTroll = true, taunt = "WHEEE!"),
                SpringDef("good_sp", 580f, 522f, launchVy = -760f)
            ),
            spikes = listOf(
                d.spikeDown("sd1", 310f, y = 50f, w = 132f, taunt = "CEILING!"),
                d.spikeUp("s2", 770f, y = 508f, w = 88f, hidden = true, trig = RectF(690f, 400f, 150f, 150f))
            ),
            doors = listOf(DoorDef("exit", 1000f, 218f))
        ),

        // 9: Moving walls ambush!
        LevelDef(
            number = 9, title = "WALL HUG", worldThemeId = 1,
            tiles = listOf(
                d.floor("f1", 0f, WORLD_W),
                d.plat("w1", 460f, 280f, 65f, 260f, behavior = TileBehavior.SLIDE_ON_TRIGGER, triggerRect = RectF(260f, 350f, 120f, 200f), moveDx = -140f, moveSpeed = 480f, lethalOnMove = false, taunt = "EXCUSE ME!"),
                d.plat("w2", 830f, 250f, 65f, 290f, behavior = TileBehavior.SLIDE_ON_TRIGGER, triggerRect = RectF(620f, 220f, 140f, 320f), moveDy = -130f, moveSpeed = 420f),
                d.plat("step1", 190f, 430f, 110f),
                d.plat("step2", 620f, 380f, 120f),
                d.ceiling()
            ),
            spikes = listOf(
                d.spikeUp("s1", 550f, hidden = true, trig = RectF(460f, 190f, 180f, 360f), taunt = "HI!")
            ),
            doors = listOf(DoorDef("exit", 1050f, 468f))
        ),

        // 10: Reversed controls surprise!
        LevelDef(
            number = 10, title = "BACKWARDS DAY", worldThemeId = 1,
            tiles = listOf(
                d.floor("f1", 0f, 450f),
                d.floor("f2", 580f, 620f),
                d.plat("p1", 720f, 430f, 130f),
                d.ceiling()
            ),
            zones = listOf(
                ZoneDef("rev", RectF(250f, 200f, 120f, 350f), ZoneType.REVERSE_CONTROLS, taunt = "LEFT IS RIGHT!")
            ),
            spikes = listOf(
                d.spikeUp("s1", 880f, w = 88f, hidden = true, trig = RectF(740f, 350f, 150f, 200f), taunt = "SURPRISE!")
            ),
            doors = listOf(DoorDef("exit", 1050f, 468f))
        ),

        // 11: Amber Foundry — Buzzsaw debut!
        LevelDef(
            number = 11, title = "TRIM DAY", worldThemeId = 2,
            tiles = listOf(
                d.floor("f1", 0f, WORLD_W),
                d.plat("p1", 340f, 415f, 120f),
                d.plat("p2", 620f, 365f, 140f),
                d.plat("p3", 860f, 425f, 120f),
                d.ceiling()
            ),
            saws = listOf(
                SawDef("saw1", 260f, 515f, 24f, endX = 520f, endY = 515f, speed = 220f),
                SawDef("saw2", 1180f, 505f, 28f, endX = 200f, endY = 505f, speed = 470f, oneShotTrigger = true, triggerRect = RectF(700f, 250f, 180f, 250f), taunt = "INCOMING!")
            ),
            doors = listOf(DoorDef("exit", 1070f, 468f))
        ),

        // 12: Conveyor trap into spikes
        LevelDef(
            number = 12, title = "EXPRESS LANE", worldThemeId = 2,
            tiles = listOf(
                d.floor("f1", 0f, 220f),
                d.plat("cv1", 240f, 540f, 340f, 40f, behavior = TileBehavior.CONVEYOR, conveyorSpeed = 240f),
                d.plat("cv2", 660f, 470f, 280f, 40f, behavior = TileBehavior.CONVEYOR, conveyorSpeed = -210f),
                d.floor("f2", 990f, 210f),
                d.ceiling()
            ),
            spikes = listOf(
                d.spikeUp("s1", 590f, y = 508f, w = 66f, taunt = "FAST!"),
                d.spikeUp("s2", 580f, y = 620f, w = 88f)
            ),
            doors = listOf(DoorDef("exit", 1065f, 468f))
        ),

        // 13: Sudden pop-up wall mid-jump
        LevelDef(
            number = 13, title = "NOPE WALL", worldThemeId = 2,
            tiles = listOf(
                d.floor("f1", 0f, 340f),
                d.plat("pop1", 390f, 280f, 46f, 220f, behavior = TileBehavior.APPEAR_ON_TRIGGER, triggerRect = RectF(280f, 330f, 120f, 220f), taunt = "DENIED!"),
                d.plat("low1", 370f, 540f, 170f, 34f, behavior = TileBehavior.SOLID),
                d.floor("f2", 640f, 560f),
                d.plat("k1", 720f, 390f, 70f, 34f, behavior = TileBehavior.KAIZO_HIDDEN, taunt = "BONK!"),
                d.plat("pop2", 900f, 380f, 46f, 160f, behavior = TileBehavior.APPEAR_ON_TRIGGER, triggerRect = RectF(820f, 380f, 100f, 160f), taunt = "JUMP!"),
                d.ceiling()
            ),
            spikes = listOf(
                d.spikeUp("s1", 550f, y = 508f, w = 80f)
            ),
            doors = listOf(DoorDef("exit", 1060f, 468f))
        ),

        // 14: Falling floor dominoes
        LevelDef(
            number = 14, title = "CRUMBLE CAKE", worldThemeId = 2,
            tiles = listOf(
                d.floor("f1", 0f, 190f),
                d.plat("d1", 210f, 540f, 95f, 40f, behavior = TileBehavior.COLLAPSE_DELAY, collapseDelay = 0.25f),
                d.plat("d2", 335f, 540f, 95f, 40f, behavior = TileBehavior.COLLAPSE_DELAY, collapseDelay = 0.22f),
                d.plat("d3", 460f, 490f, 95f, 40f, behavior = TileBehavior.VANISH_ON_TRIGGER, triggerRect = RectF(390f, 360f, 110f, 180f), taunt = "WHOOPS!"),
                d.plat("safe", 460f, 390f, 110f, 32f),
                d.plat("d4", 640f, 440f, 95f, 40f, behavior = TileBehavior.COLLAPSE_DELAY, collapseDelay = 0.2f),
                d.plat("d5", 790f, 490f, 120f, 40f, behavior = TileBehavior.FAKE_PASS, taunt = "FAKE!"),
                d.plat("d6", 790f, 375f, 120f, 34f),
                d.floor("f2", 970f, 230f),
                d.ceiling()
            ),
            doors = listOf(DoorDef("exit", 1060f, 468f))
        ),

        // 15: Chasing spike row!
        LevelDef(
            number = 15, title = "PERSONAL SPACE", worldThemeId = 2,
            tiles = listOf(
                d.floor("f1", 0f, WORLD_W),
                d.plat("p1", 340f, 415f, 130f),
                d.plat("p2", 620f, 360f, 140f),
                d.plat("p3", 860f, 410f, 120f),
                d.ceiling()
            ),
            spikes = listOf(
                d.spikeUp("ch1", 260f, w = 48f, trig = RectF(160f, 300f, 140f, 250f), chase = true, slideSpeed = 190f, taunt = "COME HERE!")
            ),
            doors = listOf(
                DoorDef("exit", 1060f, 468f, runawayPoints = listOf(665f to 288f), runawayRadius = 90f, taunt = "ALMOST!")
            )
        ),

        // 16: Skyline Vault — Switch trap!
        LevelDef(
            number = 16, title = "DO NOT PRESS", worldThemeId = 3,
            tiles = listOf(
                d.floor("f1", 0f, WORLD_W),
                d.plat("gate", 930f, 260f, 42f, 280f, behavior = TileBehavior.SLIDE_ON_TRIGGER, triggerTag = "open_gate", moveDy = -230f, moveSpeed = 300f),
                d.plat("ceil_drop", 420f, 50f, 180f, 55f, behavior = TileBehavior.FALL_ON_TRIGGER, triggerTag = "open_gate", moveDy = 380f, moveSpeed = 520f, lethalOnMove = true, taunt = "TRAP!"),
                d.plat("p1", 220f, 410f, 130f),
                d.ceiling()
            ),
            switches = listOf(
                SwitchDef("sw1", 490f, 524f, triggerTag = "open_gate", taunt = "RUN!")
            ),
            spikes = listOf(
                d.spikeUp("s1", 710f, hidden = true, tag = "open_gate", taunt = "EXTRA!")
            ),
            doors = listOf(DoorDef("exit", 1050f, 468f))
        ),

        // 17: Twin fake doors!
        LevelDef(
            number = 17, title = "PICK A DOOR", worldThemeId = 3,
            tiles = listOf(
                d.floor("f1", 0f, WORLD_W),
                d.plat("p1", 320f, 380f, 140f),
                d.plat("p2", 620f, 330f, 140f),
                d.plat("p3", 920f, 380f, 160f),
                d.ceiling()
            ),
            doors = listOf(
                DoorDef("fk1", 970f, 468f, type = DoorType.FAKE_KILL, taunt = "WRONG!"),
                DoorDef("fk2", 365f, 308f, type = DoorType.FAKE_VANISH, revealsDoorId = "real", taunt = "CLOSER!"),
                DoorDef("fk3", 665f, 258f, type = DoorType.FALL_AWAY, taunt = "BYE!"),
                DoorDef("real", 975f, 308f, type = DoorType.REAL, startsHidden = true)
            )
        ),

        // 18: Ceiling & Floor pincer crush
        LevelDef(
            number = 18, title = "PANCAKE MAKER", worldThemeId = 3,
            tiles = listOf(
                d.floor("f1", 0f, 320f),
                d.floor("f2", 320f, 240f, behavior = TileBehavior.VANISH_ON_TRIGGER, triggerRect = RectF(270f, 300f, 100f, 240f), taunt = "HOP!"),
                d.plat("cr1", 300f, 60f, 150f, 60f, behavior = TileBehavior.FALL_ON_TRIGGER, triggerRect = RectF(250f, 220f, 140f, 320f), moveDy = 410f, moveSpeed = 540f, lethalOnMove = true, taunt = "SQUISH!"),
                d.plat("cr2", 520f, 60f, 150f, 60f, behavior = TileBehavior.FALL_ON_TRIGGER, triggerRect = RectF(490f, 220f, 150f, 320f), moveDy = 410f, moveSpeed = 540f, lethalOnMove = true),
                d.plat("cr3", 740f, 60f, 150f, 60f, behavior = TileBehavior.FALL_ON_TRIGGER, triggerRect = RectF(710f, 220f, 150f, 320f), moveDy = 410f, moveSpeed = 540f, lethalOnMove = true, taunt = "RUN!"),
                d.floor("f3", 560f, 640f),
                d.ceiling()
            ),
            doors = listOf(DoorDef("exit", 1060f, 468f))
        ),

        // 19: Vertical patrol tower
        LevelDef(
            number = 19, title = "UNSAFE ELEVATOR", worldThemeId = 3,
            tiles = listOf(
                d.floor("f1", 0f, 300f),
                d.plat("lift1", 360f, 500f, 120f, 30f, behavior = TileBehavior.PATROL, moveDy = -230f, moveSpeed = 145f),
                d.plat("mid", 560f, 290f, 130f, 30f, behavior = TileBehavior.COLLAPSE_DELAY, collapseDelay = 0.3f, showCrackHint = true),
                d.plat("lift2", 770f, 260f, 120f, 30f, behavior = TileBehavior.PATROL, moveDy = 240f, moveSpeed = 175f),
                d.floor("f2", 950f, 250f, y = 340f, h = 340f),
                d.ceiling()
            ),
            spikes = listOf(
                d.spikeDown("sd1", 575f, y = 50f, w = 88f),
                d.spikeUp("s1", 360f, y = 630f, w = 520f)
            ),
            doors = listOf(DoorDef("exit", 1050f, 268f))
        ),

        // 20: Boss-lite mini gauntlet — Skyline Vault Finale
        LevelDef(
            number = 20, title = "NO CHILL", worldThemeId = 3,
            tiles = listOf(
                d.floor("f1", 0f, 230f),
                d.plat("p1", 280f, 490f, 120f, behavior = TileBehavior.FAKE_PASS, taunt = "NOPE!"),
                d.plat("p2", 290f, 385f, 110f),
                d.plat("p3", 500f, 340f, 140f, behavior = TileBehavior.VANISH_ON_TRIGGER, triggerRect = RectF(460f, 200f, 100f, 160f), taunt = "WHOA!"),
                d.plat("p4", 510f, 460f, 120f),
                d.plat("p5", 730f, 410f, 120f),
                d.floor("f2", 940f, 260f),
                d.ceiling()
            ),
            saws = listOf(
                SawDef("saw1", 670f, 150f, 26f, endX = 670f, endY = 530f, speed = 260f)
            ),
            spikes = listOf(
                d.spikeUp("s1", 980f, hidden = true, trig = RectF(890f, 340f, 120f, 210f), taunt = "LAST!")
            ),
            doors = listOf(DoorDef("exit", 1065f, 468f))
        )
    )
}
