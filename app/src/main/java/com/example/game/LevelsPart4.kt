package com.example.game

internal object LevelsPart4 {
    private val d = LevelDsl

    val levels: List<LevelDef> = listOf(
        // 51: Magma Jungle — Adventurous lava stepping stones!
        LevelDef(
            number = 51, title = "FLOOR IS LAVA", worldThemeId = 10,
            hintText = "Don't drop your boots!",
            tiles = listOf(
                d.ceiling(),
                d.floor("f1", 0f, 190f),
                d.plat("s1", 250f, 510f, 95f, 32f, behavior = TileBehavior.COLLAPSE_DELAY, collapseDelay = 0.24f, showCrackHint = true),
                d.plat("s2", 420f, 455f, 100f, 32f, behavior = TileBehavior.VANISH_ON_TRIGGER, triggerRect = RectF(360f, 310f, 100f, 190f), taunt = "HOT!"),
                d.plat("safe", 415f, 345f, 110f, 30f),
                d.plat("s3", 610f, 415f, 105f, 32f, behavior = TileBehavior.COLLAPSE_DELAY, collapseDelay = 0.22f, showCrackHint = true),
                d.plat("s4", 785f, 480f, 100f, 32f),
                d.floor("f2", 940f, 260f)
            ),
            springs = listOf(SpringDef("lava_sp", 815f, 462f, launchVy = -760f)),
            spikes = listOf(
                d.spikeUp("lava", 200f, y = 635f, w = 730f, taunt = "CRISPY!")
            ),
            doors = listOf(DoorDef("exit", 1060f, 468f))
        ),

        // 52: Magma Jungle — Monkey Business fake door & Kaizo grin!
        LevelDef(
            number = 52, title = "MONKEY BUSINESS", worldThemeId = 10,
            tiles = listOf(
                d.ceiling(),
                d.floor("f1", 0f, WORLD_W),
                d.plat("v1", 170f, 405f, 130f),
                d.plat("v2", 450f, 330f, 140f, behavior = TileBehavior.FAKE_PASS, taunt = "BANANA!"),
                d.plat("v3", 450f, 430f, 140f),
                d.plat("k1", 670f, 290f, 68f, 36f, behavior = TileBehavior.KAIZO_HIDDEN, taunt = "BONK!"),
                d.plat("v4", 820f, 355f, 160f)
            ),
            springs = listOf(
                SpringDef("troll", 960f, 522f, launchVy = -1040f, isTroll = true, taunt = "OOH-OOH!")
            ),
            spikes = listOf(
                d.spikeDown("sd1", 920f, y = 50f, w = 132f)
            ),
            doors = listOf(
                DoorDef("fake1", 1050f, 468f, type = DoorType.FAKE_VANISH, revealsDoorId = "real", taunt = "NOPE! UP TOP!"),
                DoorDef("real", 875f, 283f, type = DoorType.REAL, startsHidden = true)
            )
        ),

        // 53: Magma Jungle — Indiana Jones giant saw boulder chase!
        LevelDef(
            number = 53, title = "BOULDER CHASE!", worldThemeId = 10,
            hintText = "RUN FOR IT!!",
            tiles = listOf(
                d.ceiling(),
                d.floor("f1", 0f, 360f),
                d.plat("b1", 400f, 540f, 100f, 36f, behavior = TileBehavior.COLLAPSE_DELAY, collapseDelay = 0.25f),
                d.plat("b2", 545f, 495f, 110f, 36f, behavior = TileBehavior.COLLAPSE_DELAY, collapseDelay = 0.25f),
                d.plat("b3", 705f, 450f, 110f, 36f, behavior = TileBehavior.COLLAPSE_DELAY, collapseDelay = 0.25f),
                d.floor("f2", 860f, 340f)
            ),
            saws = listOf(
                SawDef("boulder", 20f, 502f, 38f, endX = 1140f, endY = 502f, speed = 355f, oneShotTrigger = true, triggerRect = RectF(150f, 340f, 140f, 220f), taunt = "RUN!!")
            ),
            spikes = listOf(
                d.spikeUp("s1", 930f, hidden = true, trig = RectF(850f, 350f, 120f, 200f), taunt = "JUMP!")
            ),
            doors = listOf(DoorDef("exit", 1070f, 468f))
        ),

        // 54: Magma Jungle — Cursed Golden Idol switch trap!
        LevelDef(
            number = 54, title = "IDOL THIEF", worldThemeId = 10,
            tiles = listOf(
                d.ceiling(),
                d.floor("f1", 0f, WORLD_W),
                d.plat("gate", 955f, 240f, 44f, 300f, behavior = TileBehavior.SLIDE_ON_TRIGGER, triggerTag = "idol", moveDy = -215f, moveSpeed = 340f),
                d.plat("p1", 230f, 395f, 130f),
                d.plat("p2", 520f, 325f, 140f),
                d.plat("p3", 780f, 395f, 120f),
                d.plat("drop", 470f, 50f, 240f, 56f, behavior = TileBehavior.FALL_ON_TRIGGER, triggerTag = "idol", moveDy = 390f, moveSpeed = 520f, lethalOnMove = true, taunt = "CURSED!")
            ),
            switches = listOf(
                SwitchDef("sw_idol", 570f, 309f, triggerTag = "idol", taunt = "UH OH!")
            ),
            zones = listOf(
                ZoneDef("curse", RectF(540f, 240f, 100f, 100f), ZoneType.REVERSE_CONTROLS, taunt = "IDOL CURSE!")
            ),
            spikes = listOf(
                d.spikeLeft("wl", 940f, 440f, h = 88f, trig = RectF(760f, 370f, 150f, 170f), slideDx = -140f, taunt = "WHOA!")
            ),
            doors = listOf(DoorDef("exit", 1065f, 468f))
        ),

        // 55: Magma Jungle Finale — Volcano Updraft Escape!
        LevelDef(
            number = 55, title = "VOLCANO ESCAPE", worldThemeId = 10,
            tiles = listOf(
                d.ceiling(),
                d.floor("f1", 0f, 220f),
                d.plat("p1", 280f, 460f, 100f, 30f, behavior = TileBehavior.COLLAPSE_DELAY, collapseDelay = 0.24f),
                d.plat("p2", 470f, 390f, 110f, 30f),
                d.plat("p3", 680f, 450f, 100f, 30f, behavior = TileBehavior.COLLAPSE_DELAY, collapseDelay = 0.22f),
                d.floor("f2", 920f, 280f, y = 330f, h = 360f)
            ),
            zones = listOf(
                ZoneDef("updraft", RectF(220f, 90f, 680f, 450f), ZoneType.WIND, forceX = 145f, taunt = "BOOST!", oneShot = false)
            ),
            springs = listOf(
                SpringDef("v_sp", 705f, 432f, launchVy = -840f)
            ),
            saws = listOf(
                SawDef("vs1", 620f, 120f, 24f, endX = 620f, endY = 520f, speed = 290f)
            ),
            spikes = listOf(
                d.spikeUp("lava2", 230f, y = 635f, w = 680f)
            ),
            doors = listOf(DoorDef("exit", 1060f, 258f))
        ),

        // 56: Cosmic Carnival — Moon-gravity bounce house!
        LevelDef(
            number = 56, title = "BOUNCE HOUSE", worldThemeId = 11,
            startLowGravity = true,
            hintText = "Boing boing boing!",
            tiles = listOf(
                d.ceiling(h = 48f),
                d.floor("f1", 0f, 200f),
                d.plat("p1", 310f, 460f, 110f),
                d.plat("p2", 560f, 390f, 120f),
                d.plat("p3", 810f, 460f, 110f),
                d.floor("f2", 970f, 230f)
            ),
            springs = listOf(
                SpringDef("bs1", 340f, 442f, launchVy = -760f, taunt = "BOING!"),
                SpringDef("bs2", 595f, 372f, launchVy = -780f, isTroll = true, taunt = "WHOOPS!"),
                SpringDef("bs3", 840f, 442f, launchVy = -740f)
            ),
            spikes = listOf(
                d.spikeDown("sd1", 550f, y = 48f, w = 154f, taunt = "BONK!"),
                d.spikeUp("pit", 210f, y = 635f, w = 750f)
            ),
            doors = listOf(DoorDef("exit", 1065f, 468f))
        ),

        // 57: Cosmic Carnival — Hilarious 4-Door Clown Shell Game!
        LevelDef(
            number = 57, title = "CLOWN DOOR", worldThemeId = 11,
            tiles = listOf(
                d.ceiling(),
                d.floor("f1", 0f, WORLD_W),
                d.plat("p1", 190f, 370f, 140f),
                d.plat("p2", 530f, 290f, 140f),
                d.plat("p3", 870f, 370f, 140f)
            ),
            doors = listOf(
                DoorDef("c1", 1050f, 468f, type = DoorType.FAKE_VANISH, revealsDoorId = "c2", taunt = "HONK #1!"),
                DoorDef("c2", 230f, 298f, type = DoorType.FAKE_VANISH, revealsDoorId = "c3", startsHidden = true, taunt = "HONK #2!"),
                DoorDef("c3", 910f, 298f, type = DoorType.FAKE_VANISH, revealsDoorId = "c4", startsHidden = true, taunt = "HONK #3!"),
                DoorDef("c4", 575f, 218f, type = DoorType.REAL, startsHidden = true, runawayPoints = listOf(1050f to 468f), runawayRadius = 85f, taunt = "HAHA!")
            )
        ),

        // 58: Cosmic Carnival — Starlight Gravity Flip Slalom!
        LevelDef(
            number = 58, title = "STARLIGHT FLIP", worldThemeId = 11,
            tiles = listOf(
                d.ceiling(h = 72f),
                d.floor("f1", 0f, 260f),
                d.plat("p1", 340f, 240f, 120f),
                d.plat("p2", 590f, 175f, 120f, behavior = TileBehavior.FAKE_PASS, taunt = "POOF!"),
                d.plat("p3", 590f, 310f, 120f),
                d.floor("f2", 910f, 290f)
            ),
            zones = listOf(
                ZoneDef("fl1", RectF(200f, 260f, 110f, 280f), ZoneType.GRAVITY_FLIP, taunt = "SPACE UP!"),
                ZoneDef("nm1", RectF(820f, 70f, 120f, 280f), ZoneType.GRAVITY_NORMAL, taunt = "TOUCHDOWN!")
            ),
            saws = listOf(
                SawDef("cs1", 510f, 130f, 24f, endX = 510f, endY = 500f, speed = 280f)
            ),
            spikes = listOf(
                d.spikeDown("csd", 710f, y = 72f, w = 88f)
            ),
            doors = listOf(DoorDef("exit", 1055f, 468f))
        ),

        // 59: Cosmic Carnival — The Troll Express Conveyor Coaster!
        LevelDef(
            number = 59, title = "TROLL EXPRESS", worldThemeId = 11,
            hintText = "Hold onto your hat!",
            tiles = listOf(
                d.ceiling(),
                d.floor("f1", 0f, 160f),
                d.plat("ex1", 190f, 520f, 240f, 36f, behavior = TileBehavior.CONVEYOR, conveyorSpeed = 280f),
                d.plat("ex2", 490f, 440f, 220f, 36f, behavior = TileBehavior.CONVEYOR, conveyorSpeed = -260f),
                d.plat("ex3", 770f, 360f, 200f, 36f, behavior = TileBehavior.CONVEYOR, conveyorSpeed = 270f),
                d.plat("wall", 740f, 190f, 38f, 120f, behavior = TileBehavior.APPEAR_ON_TRIGGER, triggerRect = RectF(640f, 280f, 110f, 180f), taunt = "NOPE!"),
                d.floor("f2", 1000f, 200f, y = 410f, h = 270f)
            ),
            zones = listOf(
                ZoneDef("r_ex", RectF(480f, 260f, 120f, 200f), ZoneType.REVERSE_CONTROLS, taunt = "TWIST!")
            ),
            spikes = listOf(
                d.spikeUp("pit_ex", 435f, y = 635f, w = 555f)
            ),
            doors = listOf(
                DoorDef("exit", 1065f, 338f, runawayPoints = listOf(560f to 368f), runawayRadius = 80f, taunt = "ALMOST!")
            )
        ),

        // 60: GRAND FINALE — MEGA TRAP DEVIL (5 HP!)
        LevelDef(
            number = 60, title = "MEGA TRAP DEVIL", worldThemeId = 11,
            hintText = "Hit the glowing GOLD button 5 times!",
            spawnX = 95f, spawnY = 490f,
            bossConfig = BossConfig(maxHp = 5, startX = 600f, startY = 170f),
            tiles = listOf(
                d.ceiling(h = 46f),
                d.floor("mega_floor", 0f, WORLD_W, y = 540f, h = 150f),
                d.plat("m_left", 120f, 365f, 180f, 28f),
                d.plat("m_right", 900f, 365f, 180f, 28f),
                d.plat("m_mid", 495f, 405f, 210f, 28f),
                d.plat("m_top", 535f, 275f, 130f, 24f, behavior = TileBehavior.PATROL, moveDx = 0f, moveDy = -45f, moveSpeed = 70f)
            ),
            springs = listOf(
                SpringDef("mega_sp_l", 345f, 522f, launchVy = -880f),
                SpringDef("mega_sp_r", 807f, 522f, launchVy = -880f)
            ),
            saws = listOf(
                SawDef("mega_saw", 140f, 515f, 22f, endX = 1060f, endY = 515f, speed = 240f)
            ),
            doors = listOf(
                DoorDef(
                    id = "boss_exit",
                    x = 1045f, y = 468f,
                    type = DoorType.REAL,
                    startsHidden = true,
                    runawayPoints = listOf(110f to 468f, 575f to 333f),
                    runawayRadius = 90f,
                    runawaySpeed = 720f,
                    taunt = "ONE LAST TROLL!"
                )
            )
        )
    )
}
