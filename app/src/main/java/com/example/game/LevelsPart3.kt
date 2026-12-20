package com.example.game

internal object LevelsPart3 {
    private val d = LevelDsl

    val levels: List<LevelDef> = listOf(
        // 41: Shadow Keep — Darkness drama & sudden spikes
        LevelDef(
            number = 41, title = "LIGHTS OUT", worldThemeId = 8,
            tiles = listOf(
                d.ceiling(),
                d.floor("f1", 0f, 380f),
                d.floor("f2", 380f, 130f, behavior = TileBehavior.VANISH_ON_TRIGGER, triggerRect = RectF(310f, 360f, 110f, 180f), taunt = "GONE!"),
                d.floor("f3", 510f, 690f),
                d.plat("p1", 660f, 390f, 140f),
                d.plat("p2", 890f, 310f, 150f)
            ),
            spikes = listOf(
                d.spikeUp("s1", 590f, hidden = true, trig = RectF(520f, 350f, 120f, 200f), taunt = "BOO!"),
                d.spikeUp("s2", 780f, w = 88f, hidden = true, trig = RectF(700f, 350f, 120f, 200f))
            ),
            doors = listOf(DoorDef("exit", 940f, 238f))
        ),

        // 42: Shadow Keep — Switch double-cross
        LevelDef(
            number = 42, title = "BAD IDEA", worldThemeId = 8,
            tiles = listOf(
                d.ceiling(),
                d.floor("f1", 0f, WORLD_W),
                d.plat("gate", 940f, 240f, 44f, 300f, behavior = TileBehavior.SLIDE_ON_TRIGGER, triggerTag = "sk_gate", moveDy = -210f, moveSpeed = 300f),
                d.plat("ceil", 300f, 50f, 210f, 60f, behavior = TileBehavior.FALL_ON_TRIGGER, triggerTag = "sk_gate", moveDy = 390f, moveSpeed = 540f, lethalOnMove = true, taunt = "RUN!"),
                d.plat("step", 720f, 415f, 130f)
            ),
            switches = listOf(SwitchDef("sw", 390f, 524f, triggerTag = "sk_gate", taunt = "OH NO!")),
            saws = listOf(
                SawDef("saw", 1140f, 510f, 26f, endX = 120f, endY = 510f, speed = 380f, oneShotTrigger = true, triggerTag = "sk_gate", taunt = "CHASE!")
            ),
            doors = listOf(DoorDef("exit", 1060f, 468f))
        ),

        // 43: Shadow Keep — Vertical shaft flip
        LevelDef(
            number = 43, title = "FALL UP", worldThemeId = 8,
            tiles = listOf(
                d.ceiling(h = 75f),
                d.floor("f1", 0f, 280f),
                d.plat("p1", 340f, 420f, 110f),
                d.plat("p2", 520f, 290f, 120f),
                d.plat("p3", 730f, 180f, 120f),
                d.plat("drop", 920f, 540f, 280f, 140f)
            ),
            zones = listOf(
                ZoneDef("fl", RectF(460f, 160f, 120f, 220f), ZoneType.GRAVITY_FLIP, taunt = "UP!"),
                ZoneDef("nm", RectF(850f, 70f, 120f, 220f), ZoneType.GRAVITY_NORMAL, taunt = "DROP!")
            ),
            spikes = listOf(
                d.spikeDown("sd1", 590f, y = 75f, w = 88f),
                d.spikeUp("s1", 300f, y = 635f, w = 620f)
            ),
            doors = listOf(DoorDef("exit", 1050f, 468f))
        ),

        // 44: Shadow Keep — Rapid spring gauntlet
        LevelDef(
            number = 44, title = "NO FLOOR", worldThemeId = 8,
            tiles = listOf(
                d.ceiling(),
                d.floor("f1", 0f, 190f),
                d.plat("p1", 260f, 500f, 95f),
                d.plat("p2", 470f, 500f, 95f),
                d.plat("p3", 680f, 500f, 95f),
                d.floor("f2", 910f, 290f, y = 370f, h = 320f)
            ),
            springs = listOf(
                SpringDef("sp1", 285f, 482f, launchVy = -720f, launchVx = 240f),
                SpringDef("sp2", 495f, 482f, launchVy = -1040f, isTroll = true, taunt = "NOT THAT ONE!"),
                SpringDef("sp3", 705f, 482f, launchVy = -780f, launchVx = 230f)
            ),
            spikes = listOf(
                d.spikeDown("sd1", 440f, y = 50f, w = 150f),
                d.spikeUp("s1", 200f, y = 635f, w = 700f)
            ),
            doors = listOf(DoorDef("exit", 1060f, 298f))
        ),

        // 45: Shadow Keep Finale — Speedrun panic!
        LevelDef(
            number = 45, title = "PURE CHAOS", worldThemeId = 8,
            tiles = listOf(
                d.ceiling(),
                d.floor("f1", 0f, 200f),
                d.plat("c1", 230f, 510f, 100f, 34f, behavior = TileBehavior.COLLAPSE_DELAY, collapseDelay = 0.2f),
                d.plat("c2", 380f, 450f, 100f, 34f, behavior = TileBehavior.COLLAPSE_DELAY, collapseDelay = 0.2f),
                d.plat("c3", 530f, 390f, 100f, 34f, behavior = TileBehavior.FAKE_PASS, taunt = "FAKE!"),
                d.plat("c4", 530f, 510f, 110f, 34f),
                d.plat("c5", 710f, 450f, 110f, 34f, behavior = TileBehavior.COLLAPSE_DELAY, collapseDelay = 0.22f),
                d.floor("f2", 900f, 300f)
            ),
            saws = listOf(
                SawDef("s1", 670f, 130f, 25f, endX = 670f, endY = 530f, speed = 320f)
            ),
            spikes = listOf(
                d.spikeUp("sp1", 960f, hidden = true, trig = RectF(860f, 380f, 120f, 170f), taunt = "HEH!")
            ),
            doors = listOf(DoorDef("exit", 1070f, 468f))
        ),

        // 46: Devil's Throne — Entering the citadel
        LevelDef(
            number = 46, title = "ABANDON HOPE", worldThemeId = 9,
            tiles = listOf(
                d.ceiling(),
                d.floor("f1", 0f, 320f),
                d.floor("f2", 320f, 140f, behavior = TileBehavior.VANISH_ON_TRIGGER, triggerRect = RectF(260f, 340f, 110f, 210f), taunt = "WELCOME!"),
                d.floor("f3", 460f, 240f),
                d.plat("p1", 730f, 420f, 120f, behavior = TileBehavior.COLLAPSE_DELAY, collapseDelay = 0.22f),
                d.floor("f4", 930f, 270f)
            ),
            spikes = listOf(
                d.spikeUp("s1", 560f, hidden = true, trig = RectF(480f, 360f, 110f, 190f), taunt = "OOPS!"),
                d.spikeDown("sd1", 460f, y = 50f, w = 88f, hidden = true, trig = RectF(440f, 180f, 140f, 300f), slideDy = 270f)
            ),
            doors = listOf(
                DoorDef("exit", 1060f, 468f, runawayPoints = listOf(560f to 468f), runawayRadius = 85f, taunt = "NOPE!")
            )
        ),

        // 47: Devil's Throne — Headwind + Reverse!
        LevelDef(
            number = 47, title = "DEVIL'S BREATH", worldThemeId = 9,
            tiles = listOf(
                d.ceiling(),
                d.floor("f1", 0f, 280f),
                d.plat("p1", 350f, 470f, 120f),
                d.plat("p2", 590f, 420f, 120f),
                d.plat("p3", 820f, 470f, 110f),
                d.floor("f2", 970f, 230f)
            ),
            zones = listOf(
                ZoneDef("w1", RectF(260f, 120f, 700f, 450f), ZoneType.WIND, forceX = -150f, taunt = "WHOOSH!", oneShot = false),
                ZoneDef("rv", RectF(560f, 260f, 140f, 220f), ZoneType.REVERSE_CONTROLS, taunt = "CURSED!")
            ),
            spikes = listOf(
                d.spikeUp("s1", 290f, y = 635f, w = 670f)
            ),
            doors = listOf(DoorDef("exit", 1065f, 468f))
        ),

        // 48: Devil's Throne — Moving Spike Parade
        LevelDef(
            number = 48, title = "SPIKE SYMPHONY", worldThemeId = 9,
            tiles = listOf(
                d.ceiling(),
                d.floor("f1", 0f, WORLD_W),
                d.plat("p1", 260f, 405f, 110f),
                d.plat("p2", 540f, 340f, 120f),
                d.plat("p3", 820f, 405f, 110f)
            ),
            spikes = listOf(
                d.spikeUp("ch1", 200f, w = 44f, trig = RectF(130f, 320f, 120f, 230f), chase = true, slideSpeed = 230f, taunt = "RUN!"),
                d.spikeUp("sl1", 920f, w = 66f, trig = RectF(660f, 260f, 160f, 280f), slideDx = -300f, slideSpeed = 420f),
                d.spikeDown("sd1", 560f, y = 50f, w = 88f, hidden = true, trig = RectF(510f, 160f, 140f, 220f), slideDy = 170f)
            ),
            doors = listOf(DoorDef("exit", 1065f, 468f))
        ),

        // 49: Devil's Throne — Pre-boss Gauntlet
        LevelDef(
            number = 49, title = "ALMOST THERE", worldThemeId = 9,
            hintText = "One more room before HIM.",
            tiles = listOf(
                d.ceiling(),
                d.floor("f1", 0f, 220f),
                d.plat("p1", 270f, 490f, 100f, behavior = TileBehavior.COLLAPSE_DELAY, collapseDelay = 0.2f),
                d.plat("p2", 440f, 415f, 110f, behavior = TileBehavior.FAKE_PASS, taunt = "SIKE!"),
                d.plat("p3", 440f, 315f, 110f),
                d.plat("p4", 660f, 380f, 110f, behavior = TileBehavior.COLLAPSE_DELAY, collapseDelay = 0.2f),
                d.floor("f2", 890f, 310f)
            ),
            saws = listOf(
                SawDef("s1", 820f, 130f, 26f, endX = 820f, endY = 530f, speed = 340f)
            ),
            doors = listOf(
                DoorDef("fake", 1060f, 468f, type = DoorType.FAKE_VANISH, revealsDoorId = "real", taunt = "NOPE! BOSS NEXT!"),
                DoorDef("real", 105f, 468f, type = DoorType.REAL, startsHidden = true)
            )
        ),

        // 50: FINAL BOSS — THE TRAP DEVIL!
        LevelDef(
            number = 50, title = "THE TRAP DEVIL", worldThemeId = 9,
            hintText = "Hit the glowing GOLD button 4 times!",
            spawnX = 95f, spawnY = 490f,
            bossConfig = BossConfig(maxHp = 4, startX = 600f, startY = 175f),
            tiles = listOf(
                d.ceiling(h = 46f),
                d.floor("arena_floor", 0f, WORLD_W, y = 540f, h = 150f),
                // Side elevated ledges (easy double-jump or spring!)
                d.plat("left_ledge", 130f, 365f, 190f, 28f),
                d.plat("right_ledge", 880f, 365f, 190f, 28f),
                // Center elevated bridge
                d.plat("center_bridge", 495f, 415f, 210f, 28f)
            ),
            springs = listOf(
                SpringDef("boss_sp_l", 355f, 522f, launchVy = -840f),
                SpringDef("boss_sp_r", 797f, 522f, launchVy = -840f)
            ),
            doors = listOf(
                // Hidden until boss HP reaches 0, then does ONE last cheeky runaway!
                DoorDef(
                    id = "boss_exit",
                    x = 1045f, y = 468f,
                    type = DoorType.REAL,
                    startsHidden = true,
                    runawayPoints = listOf(110f to 468f),
                    runawayRadius = 90f,
                    runawaySpeed = 680f,
                    taunt = "ONE LAST TROLL!"
                )
            )
        )
    )
}
