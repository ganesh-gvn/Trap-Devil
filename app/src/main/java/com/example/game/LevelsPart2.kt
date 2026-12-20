package com.example.game

internal object LevelsPart2 {
    private val d = LevelDsl

    val levels: List<LevelDef> = listOf(
        // 21: Candy Trap — Sweet lies (all fake except middle)
        LevelDef(
            number = 21, title = "SUGAR RUSH", worldThemeId = 4,
            tiles = listOf(
                d.floor("f1", 0f, 210f),
                d.plat("p1", 270f, 460f, 110f, behavior = TileBehavior.FAKE_PASS, taunt = "TASTY?"),
                d.plat("p2", 270f, 360f, 110f),
                d.plat("p3", 460f, 460f, 110f),
                d.plat("p4", 660f, 460f, 110f, behavior = TileBehavior.FAKE_PASS, taunt = "NOPE!"),
                d.plat("p5", 660f, 340f, 110f),
                d.floor("f2", 900f, 300f),
                d.ceiling()
            ),
            springs = listOf(SpringDef("sp1", 490f, 442f, launchVy = -720f)),
            doors = listOf(DoorDef("exit", 1050f, 468f))
        ),

        // 22: Spring ping-pong!
        LevelDef(
            number = 22, title = "PINBALL KID", worldThemeId = 4,
            tiles = listOf(
                d.floor("f1", 0f, 250f),
                d.floor("f2", 950f, 250f, y = 420f, h = 260f),
                d.plat("mid", 470f, 460f, 140f),
                d.plat("hi", 700f, 330f, 120f),
                d.ceiling()
            ),
            springs = listOf(
                SpringDef("sp1", 310f, 522f, launchVy = -820f, launchVx = 260f),
                SpringDef("sp2", 620f, 522f, launchVy = -1040f, isTroll = true, taunt = "TOO HIGH!")
            ),
            doors = listOf(DoorDef("exit", 1050f, 348f)),
            spikes = listOf(
                d.spikeDown("sd1", 580f, y = 50f, w = 132f),
                d.spikeUp("s1", 260f, y = 635f, w = 680f)
            )
        ),

        // 23: Disappearing staircase!
        LevelDef(
            number = 23, title = "STAIRS OF REGRET", worldThemeId = 4,
            tiles = listOf(
                d.floor("f1", 0f, 230f),
                d.plat("s1", 290f, 480f, 110f, behavior = TileBehavior.COLLAPSE_DELAY, collapseDelay = 0.25f),
                d.plat("s2", 460f, 410f, 110f, behavior = TileBehavior.VANISH_ON_TRIGGER, triggerRect = RectF(410f, 260f, 100f, 180f), taunt = "NOPE!"),
                d.plat("s3", 580f, 350f, 120f),
                d.plat("s4", 770f, 290f, 120f, behavior = TileBehavior.COLLAPSE_DELAY, collapseDelay = 0.25f),
                d.floor("f2", 950f, 250f, y = 260f, h = 420f),
                d.ceiling()
            ),
            doors = listOf(DoorDef("exit", 1060f, 188f))
        ),

        // 24: Double runaway door!
        LevelDef(
            number = 24, title = "CATCH ME!", worldThemeId = 4,
            tiles = listOf(
                d.floor("f1", 0f, WORLD_W),
                d.plat("p1", 200f, 385f, 140f),
                d.plat("p2", 520f, 330f, 150f),
                d.plat("p3", 860f, 385f, 140f),
                d.ceiling()
            ),
            spikes = listOf(
                d.spikeUp("sp1", 400f, hidden = true, trig = RectF(320f, 380f, 120f, 170f), taunt = "OOPS!"),
                d.spikeUp("sp2", 740f, hidden = true, trig = RectF(650f, 380f, 120f, 170f))
            ),
            doors = listOf(
                DoorDef(
                    "exit", 900f, 313f,
                    runawayPoints = listOf(240f to 313f, 570f to 258f, 1050f to 468f),
                    runawayRadius = 90f, runawaySpeed = 620f, taunt = "HAHA!"
                )
            )
        ),

        // 25: Candy Trap Finale — Switch & Saw Madness
        LevelDef(
            number = 25, title = "SWEET REVENGE", worldThemeId = 4,
            tiles = listOf(
                d.floor("f1", 0f, WORLD_W),
                d.plat("p1", 240f, 415f, 130f),
                d.plat("p2", 510f, 360f, 140f),
                d.plat("p3", 800f, 415f, 130f),
                d.plat("gate", 980f, 220f, 40f, 320f, behavior = TileBehavior.SLIDE_ON_TRIGGER, triggerTag = "candy_open", moveDy = -200f, moveSpeed = 320f),
                d.ceiling()
            ),
            switches = listOf(SwitchDef("sw1", 560f, 344f, triggerTag = "candy_open", taunt = "OPEN!")),
            saws = listOf(
                SawDef("s1", 440f, 515f, 24f, endX = 780f, endY = 515f, speed = 280f),
                SawDef("s2", 1120f, 360f, 26f, endX = 400f, endY = 360f, speed = 420f, oneShotTrigger = true, triggerTag = "candy_open", taunt = "DUCK!")
            ),
            doors = listOf(DoorDef("exit", 1070f, 468f))
        ),

        // 26: Gravity Well — First Gravity Flip!
        LevelDef(
            number = 26, title = "UPSIDE DOWN", worldThemeId = 5,
            startFlippedGravity = true,
            spawnX = 80f, spawnY = 95f,
            tiles = listOf(
                d.ceiling(h = 80f),
                d.floor("f1", 0f, WORLD_W, y = 580f),
                d.plat("p1", 320f, 190f, 150f),
                d.plat("p2", 680f, 220f, 150f),
                d.plat("wall", 540f, 80f, 50f, 120f)
            ),
            spikes = listOf(
                d.spikeDown("sd1", 420f, y = 80f, w = 88f, hidden = true, trig = RectF(340f, 70f, 120f, 180f), taunt = "CEILING!"),
                d.spikeDown("sd2", 860f, y = 80f, w = 88f)
            ),
            doors = listOf(DoorDef("exit", 1050f, 80f))
        ),

        // 27: Mid-level Gravity Toggle!
        LevelDef(
            number = 27, title = "FLIP FLOP", worldThemeId = 5,
            tiles = listOf(
                d.ceiling(h = 75f),
                d.floor("f1", 0f, 520f),
                d.floor("f2", 680f, 520f),
                d.plat("mid", 480f, 240f, 170f),
                d.plat("top_exit_floor", 900f, 220f, 300f, 30f)
            ),
            zones = listOf(
                ZoneDef("gz1", RectF(360f, 200f, 120f, 340f), ZoneType.GRAVITY_FLIP, taunt = "WOOAH!"),
                ZoneDef("gz2", RectF(740f, 60f, 120f, 250f), ZoneType.GRAVITY_NORMAL, taunt = "DOWN!")
            ),
            spikes = listOf(
                d.spikeDown("sd1", 520f, y = 75f, w = 88f, hidden = true, trig = RectF(460f, 60f, 140f, 150f), taunt = "BONK!")
            ),
            doors = listOf(DoorDef("exit", 1040f, 468f))
        ),

        // 28: Moon Gravity + sneaky ceiling spikes
        LevelDef(
            number = 28, title = "FLOATY PAIN", worldThemeId = 5,
            startLowGravity = true,
            hintText = "Watch your head!",
            tiles = listOf(
                d.ceiling(h = 55f),
                d.floor("f1", 0f, 260f),
                d.plat("p1", 340f, 430f, 120f),
                d.plat("p2", 560f, 350f, 120f),
                d.plat("p3", 780f, 430f, 120f),
                d.floor("f2", 950f, 250f)
            ),
            spikes = listOf(
                d.spikeDown("sd1", 260f, y = 55f, w = 220f),
                d.spikeDown("sd2", 600f, y = 55f, w = 260f),
                d.spikeUp("s1", 340f, y = 630f, w = 590f)
            ),
            doors = listOf(DoorDef("exit", 1060f, 468f))
        ),

        // 29: Reversed + Gravity Flip combo!
        LevelDef(
            number = 29, title = "BRAIN HURTS", worldThemeId = 5,
            startReversed = true,
            tiles = listOf(
                d.ceiling(h = 75f),
                d.floor("f1", 0f, WORLD_W),
                d.plat("p1", 260f, 380f, 140f),
                d.plat("p2", 580f, 280f, 150f),
                d.plat("p3", 860f, 380f, 140f)
            ),
            zones = listOf(
                ZoneDef("fl1", RectF(460f, 180f, 120f, 360f), ZoneType.GRAVITY_FLIP, taunt = "UPSIDE!"),
                ZoneDef("nm1", RectF(820f, 60f, 130f, 260f), ZoneType.GRAVITY_NORMAL, taunt = "PHEW!")
            ),
            doors = listOf(DoorDef("exit", 1060f, 468f))
        ),

        // 30: Gravity Well Finale
        LevelDef(
            number = 30, title = "ZERO MERCY", worldThemeId = 5,
            tiles = listOf(
                d.ceiling(h = 75f),
                d.floor("f1", 0f, 340f),
                d.floor("f2", 860f, 340f),
                d.plat("p1", 400f, 200f, 120f, behavior = TileBehavior.COLLAPSE_DELAY, collapseDelay = 0.25f),
                d.plat("p2", 620f, 180f, 120f, behavior = TileBehavior.FAKE_PASS, taunt = "FAKE!"),
                d.plat("p3", 620f, 300f, 120f)
            ),
            zones = listOf(
                ZoneDef("fl1", RectF(220f, 320f, 110f, 220f), ZoneType.GRAVITY_FLIP, taunt = "UP!"),
                ZoneDef("nm1", RectF(780f, 60f, 120f, 300f), ZoneType.GRAVITY_NORMAL, taunt = "DROP!")
            ),
            saws = listOf(
                SawDef("s1", 560f, 130f, 24f, endX = 560f, endY = 500f, speed = 260f)
            ),
            doors = listOf(DoorDef("exit", 1040f, 468f))
        ),

        // 31: Toxic Sewer — Wind tunnel debut!
        LevelDef(
            number = 31, title = "BIG SNEEZE", worldThemeId = 6,
            tiles = listOf(
                d.ceiling(),
                d.floor("f1", 0f, 340f),
                d.plat("p1", 410f, 490f, 140f),
                d.plat("p2", 640f, 440f, 150f),
                d.floor("f2", 900f, 300f)
            ),
            zones = listOf(
                ZoneDef("wind", RectF(280f, 100f, 660f, 480f), ZoneType.WIND, forceX = -135f, taunt = "HEADWIND!", oneShot = false)
            ),
            spikes = listOf(
                d.spikeUp("s1", 350f, y = 635f, w = 540f)
            ),
            doors = listOf(DoorDef("exit", 1050f, 468f))
        ),

        // 32: Tail wind pushing straight into spikes!
        LevelDef(
            number = 32, title = "WHOOSH OOPS", worldThemeId = 6,
            tiles = listOf(
                d.ceiling(),
                d.floor("f1", 0f, WORLD_W),
                d.plat("p1", 400f, 380f, 130f),
                d.plat("p2", 720f, 340f, 130f)
            ),
            zones = listOf(
                ZoneDef("w1", RectF(220f, 100f, 760f, 440f), ZoneType.WIND, forceX = 160f, taunt = "TAILWIND!", oneShot = false)
            ),
            spikes = listOf(
                d.spikeUp("s1", 560f, w = 88f),
                d.spikeUp("s2", 920f, w = 88f, hidden = true, trig = RectF(820f, 300f, 120f, 250f), taunt = "BRAKE!")
            ),
            doors = listOf(DoorDef("exit", 1070f, 468f))
        ),

        // 33: Twin crushing walls + vanishing floor
        LevelDef(
            number = 33, title = "CLOSE CALL", worldThemeId = 6,
            tiles = listOf(
                d.ceiling(),
                d.floor("f1", 0f, 420f),
                d.floor("f2", 420f, 140f, behavior = TileBehavior.VANISH_ON_TRIGGER, triggerRect = RectF(350f, 360f, 120f, 180f), taunt = "NOPE!"),
                d.floor("f3", 560f, 640f),
                d.plat("wL", 160f, 310f, 60f, 230f, behavior = TileBehavior.SLIDE_ON_TRIGGER, triggerRect = RectF(240f, 300f, 150f, 240f), moveDx = 200f, moveSpeed = 240f),
                d.plat("p1", 720f, 410f, 130f),
                d.plat("k1", 880f, 300f, 60f, 38f, behavior = TileBehavior.KAIZO_HIDDEN, taunt = "BONK!")
            ),
            spikes = listOf(
                d.spikeLeft("sl1", 1010f, 440f, h = 88f, trig = RectF(850f, 380f, 150f, 160f), slideDx = -120f, taunt = "SURPRISE!")
            ),
            doors = listOf(DoorDef("exit", 1070f, 468f))
        ),

        // 34: Moving conveyor gauntlet
        LevelDef(
            number = 34, title = "FACTORY ERROR", worldThemeId = 6,
            tiles = listOf(
                d.ceiling(),
                d.floor("f1", 0f, 180f),
                d.plat("c1", 210f, 520f, 220f, 36f, behavior = TileBehavior.CONVEYOR, conveyorSpeed = 250f),
                d.plat("c2", 490f, 450f, 220f, 36f, behavior = TileBehavior.CONVEYOR, conveyorSpeed = -240f),
                d.plat("c3", 770f, 380f, 200f, 36f, behavior = TileBehavior.CONVEYOR, conveyorSpeed = 260f),
                d.floor("f2", 1000f, 200f, y = 420f, h = 260f)
            ),
            spikes = listOf(
                d.spikeUp("s1", 435f, y = 635f, w = 550f),
                d.spikeDown("sd1", 560f, y = 50f, w = 88f, hidden = true, trig = RectF(500f, 240f, 140f, 220f), slideDy = 240f, taunt = "BONK!")
            ),
            doors = listOf(DoorDef("exit", 1075f, 348f))
        ),

        // 35: Toxic Sewer Finale — Pop-up spike wave!
        LevelDef(
            number = 35, title = "SLIME TIME", worldThemeId = 6,
            tiles = listOf(
                d.ceiling(),
                d.floor("f1", 0f, WORLD_W),
                d.plat("p1", 220f, 415f, 110f),
                d.plat("p2", 460f, 340f, 110f, behavior = TileBehavior.COLLAPSE_DELAY, collapseDelay = 0.25f),
                d.plat("p3", 700f, 415f, 110f),
                d.plat("p4", 930f, 340f, 130f)
            ),
            spikes = listOf(
                d.spikeUp("w1", 250f, w = 66f, hidden = true, trig = RectF(180f, 340f, 120f, 210f), taunt = "POP!"),
                d.spikeUp("w2", 440f, w = 66f, hidden = true, trig = RectF(360f, 340f, 120f, 210f)),
                d.spikeUp("w3", 620f, w = 66f, hidden = true, trig = RectF(540f, 340f, 120f, 210f)),
                d.spikeUp("w4", 820f, w = 88f, hidden = true, trig = RectF(740f, 340f, 120f, 210f))
            ),
            saws = listOf(SawDef("saw1", 590f, 200f, 24f, endX = 590f, endY = 510f, speed = 290f)),
            doors = listOf(DoorDef("exit", 975f, 268f))
        ),

        // 36: Frost Bite — Crushing icicle ceiling
        LevelDef(
            number = 36, title = "BRAIN FREEZE", worldThemeId = 7,
            tiles = listOf(
                d.ceiling(),
                d.floor("f1", 0f, WORLD_W),
                d.plat("ice1", 250f, 50f, 120f, 80f, behavior = TileBehavior.FALL_ON_TRIGGER, triggerRect = RectF(200f, 200f, 160f, 350f), moveDy = 410f, moveSpeed = 590f, lethalOnMove = true, taunt = "DROP!"),
                d.plat("ice2", 490f, 50f, 120f, 80f, behavior = TileBehavior.FALL_ON_TRIGGER, triggerRect = RectF(440f, 200f, 160f, 350f), moveDy = 410f, moveSpeed = 590f, lethalOnMove = true),
                d.plat("ice3", 730f, 50f, 120f, 80f, behavior = TileBehavior.FALL_ON_TRIGGER, triggerRect = RectF(680f, 200f, 160f, 350f), moveDy = 410f, moveSpeed = 590f, lethalOnMove = true, taunt = "CHILL!")
            ),
            spikes = listOf(
                d.spikeUp("s1", 920f, hidden = true, trig = RectF(850f, 350f, 110f, 200f), taunt = "SLIP!")
            ),
            doors = listOf(DoorDef("exit", 1070f, 468f))
        ),

        // 37: Hidden Kaizo bridge
        LevelDef(
            number = 37, title = "TRUST THE AIR", worldThemeId = 7,
            hintText = "Try jumping where nothing is.",
            tiles = listOf(
                d.ceiling(),
                d.floor("f1", 0f, 220f),
                d.plat("p1", 320f, 470f, 110f, behavior = TileBehavior.FAKE_PASS, taunt = "NOPE!"),
                d.plat("p2", 310f, 370f, 110f),
                d.plat("p3", 530f, 330f, 110f),
                d.plat("p4", 740f, 370f, 110f, behavior = TileBehavior.COLLAPSE_DELAY, collapseDelay = 0.25f),
                d.plat("k1", 530f, 470f, 90f, 30f, behavior = TileBehavior.KAIZO_HIDDEN, taunt = "OOH!"),
                d.floor("f2", 950f, 250f)
            ),
            spikes = listOf(
                d.spikeUp("s1", 230f, y = 635f, w = 700f)
            ),
            doors = listOf(DoorDef("exit", 1060f, 468f))
        ),

        // 38: Triple fake-out exit parade
        LevelDef(
            number = 38, title = "DOOR PARADE", worldThemeId = 7,
            tiles = listOf(
                d.ceiling(),
                d.floor("f1", 0f, WORLD_W),
                d.plat("p1", 260f, 390f, 120f),
                d.plat("p2", 520f, 310f, 140f),
                d.plat("p3", 820f, 390f, 120f)
            ),
            doors = listOf(
                DoorDef("d1", 1040f, 468f, type = DoorType.FAKE_VANISH, revealsDoorId = "d2", taunt = "NOPE #1!"),
                DoorDef("d2", 295f, 318f, type = DoorType.FAKE_VANISH, revealsDoorId = "d3", startsHidden = true, taunt = "NOPE #2!"),
                DoorDef("d3", 855f, 318f, type = DoorType.FAKE_VANISH, revealsDoorId = "real", startsHidden = true, taunt = "JK! TOP!"),
                DoorDef("real", 565f, 238f, type = DoorType.REAL, startsHidden = true)
            )
        ),

        // 39: Twin buzzsaw ambush
        LevelDef(
            number = 39, title = "DOUBLE SLICE", worldThemeId = 7,
            tiles = listOf(
                d.ceiling(),
                d.floor("f1", 0f, WORLD_W),
                d.plat("p1", 340f, 395f, 140f),
                d.plat("p2", 680f, 395f, 140f)
            ),
            saws = listOf(
                SawDef("s1", 60f, 510f, 28f, endX = 1140f, endY = 510f, speed = 340f),
                SawDef("s2", 1140f, 355f, 24f, endX = 60f, endY = 355f, speed = 260f)
            ),
            doors = listOf(
                DoorDef("exit", 1060f, 468f, runawayPoints = listOf(725f to 323f), runawayRadius = 85f, taunt = "WHOOP!")
            )
        ),

        // 40: Frost Bite Finale — Reversed Saw Dash
        LevelDef(
            number = 40, title = "ICE COLD TROLL", worldThemeId = 7,
            tiles = listOf(
                d.ceiling(),
                d.floor("f1", 0f, 250f),
                d.plat("p1", 320f, 470f, 110f, behavior = TileBehavior.COLLAPSE_DELAY, collapseDelay = 0.22f),
                d.plat("p2", 520f, 410f, 120f),
                d.plat("p3", 730f, 470f, 110f, behavior = TileBehavior.COLLAPSE_DELAY, collapseDelay = 0.22f),
                d.floor("f2", 920f, 280f)
            ),
            zones = listOf(
                ZoneDef("r1", RectF(460f, 220f, 120f, 260f), ZoneType.REVERSE_CONTROLS, taunt = "FROZEN! BACKWARDS!")
            ),
            saws = listOf(
                SawDef("s1", 670f, 140f, 24f, endX = 670f, endY = 540f, speed = 300f)
            ),
            doors = listOf(DoorDef("exit", 1060f, 468f))
        )
    )
}
