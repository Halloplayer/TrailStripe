# Testing TrailStripe

From the repository root, use Python 3.11 or later with JDK 25 and curl on PATH.

    python rebuild.py
    python test.py

The second command checks the packaged resources and version adapters, then compiles and runs the Java assertions against the JAR. The core suite exercises 12,000 HUD layouts, settings resets, marker filtering, world separation, legacy files, death retention, recovery distance, quick marks, focus priority and negative portal coordinates. It writes its test configuration in a temporary directory.

## In-game release checks

Use a separate profile with Fabric API, matching game and Java versions and a disposable world. Keep personal profiles and locations outside the repository.

1. Open settings with J. Check the Travel and Keybinds tabs at two GUI scales. Confirm J and Y work, with Toggle HUD, New waypoint and Quick waypoint unbound on fresh installs.
2. Assign a shortcut for Quick waypoint. Press it twice on the same block. Confirm one cyan flag appears under Y. Move and create a second flag. Check that selecting Focus highlights exactly one location after a reload.
3. Put two locations at the same bearing. Test Dim, Priority and Solo. Turn away and check the focused arrow. Hide the target and confirm focus clears.
4. Focus an Overworld marker at X −81, Z 120. Verify the list shows Nether X −11, Z 15. Travel to the Nether. Test the portal projection with and without a local target. Confirm the End has no projection.
5. In a disposable world, set Death history to 3, then test death and respawn. Check the skull coordinates. Keep one marker permanently. Enable proximity cleanup and return to it. Only automatic markers should be removed.
6. On a private test server, confirm player filters, key conflicts and per-server separation. A server may immediately respawn the client, so test that case separately.

## 1.3.0 verification scope

The local release build passed 15 headless Fabric checks and the core suite. A Minecraft 1.21.4 singleplayer test exercised quick-save logic, the manager, focus, the travel and keybind screens, and a simulated client health drop. The images in docs are from that test. Live multiplayer, an actual portal crossing and server-driven respawn remain manual checks.
