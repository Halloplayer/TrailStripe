# TrailStripe 1.3.0

This standalone client mod supports the 15 stable Fabric versions from 1.21.4 through 26.4.1. Install the matching Fabric API for your game. Use Java 21 for Minecraft 1.21.x and Java 25 for 26.x. Mod Menu is optional.

[Roadmap](ROADMAP.md) · [Changelog](CHANGELOG.md) · [Test guide](TESTING.md)

![A focused village on the compass](docs/focus.png)

## Travel in 1.3.0

- Press **Y** and select **Focus**. A gold outline marks the active target. Choose **Unfocus** to end navigation. The list shows the estimated X/Z in the paired dimension. A purple portal marker guides you there after crossing dimensions if you have no local focus.
- Press **J → Travel**. Choose Dim, Priority or Solo for nearby markers. Portal guide and Focus distance are enabled by default. Change Death history from Off to a count to save deaths. Enable Clear deaths within only if you want automatic removal. This uses distance, not item pickup. Save a death marker with Keep permanently to protect it.
- Press **J → Keybinds** and assign **Quick waypoint** for a one-press cyan flag. **New waypoint** opens the full editor. Use **Save & close** to apply key changes. On narrow displays the tab is labeled Keys.
- Death markers use the position observed by the client when it detects death. A server that respawns players instantly may skip this state. Portal targets assume standard Overworld and Nether scaling. Actual portal links can vary.

![Focus and Nether coordinates](docs/travel.png)
![Travel settings](docs/options.png)

## Saved waypoints

Press Y and select + New to add a waypoint. The editor starts with the block you occupy. Give it a name and enter X and Z as whole numbers. Keep Y for elevation and three-dimensional distance or clear it for horizontal distance. Choose an icon and a swatch, or type a six-digit RGB color. Select Add waypoint to save. The Use current button fills all three coordinates again.

Press Y to open the waypoint manager, or use the Waypoints button in J settings while in a world. You can hide, show, edit, or delete each location. Deleting takes two clicks. Waypoints work independently of inventory maps. The compass uses the Crowding setting in Layout to prioritize markers sharing a bearing. Select Waypoints there to give saved marks priority. Off screen controls edge arrows. Set Label rows to at least one for names.

Waypoints are local to the profile in config/trailstripe-waypoints. Each singleplayer save folder or multiplayer server address and dimension has its own file. Renaming a save folder or changing the address can select a different list. Back up this directory before transferring profiles. The mod does not send waypoints to a server.

## Controls and display

Press J for settings. Toggle HUD, New waypoint and Quick waypoint are unbound by default. Open Keybinds to change all five shortcuts. Select an action and press a key or mouse button. Esc cancels capture, and Clear unbinds the action. An asterisk warns of shared shortcuts. Save & close applies the changes to Minecraft Controls. In the settings screen, click a value to advance, use the left chevron to go back and hover for descriptions. Save & close writes config/trailstripe.json. Escape discards the current edits. In the Style tab, each color follows the theme until you choose a swatch. For exact colors, close Minecraft and put a quoted #RRGGBB string in the panel, text, red, accent, person or destination field in the JSON file.

Maps > Map source defaults to Inventory. It scans the main 36 slots and the offhand every five ticks. Hotbar includes offhand, Held covers both hands, and Off leaves the tooltip setting independent. Only destinations with coordinates on the map item can be tracked. Container contents, hand-drawn markings and player dots rendered only on the map are outside that data. Map center needs the map scale, which may require holding a new map once. Map coordinates are interpreted in the current dimension. Repeated copies of the same destination share one marker.

Players are limited to living players the server sends to the client. Hidden, spectator and by default sneaking players are excluded. The Team filter uses scoreboard teams. No server mod is required. The preview uses sample targets. The full HUD follows Minecraft's Hide GUI control.

Layout > HUD scale adjusts the whole compass from 50% to 200% in steps. The settings preview is capped to the available space. Style > Background > Subtitle black uses Minecraft's subtitle background opacity. Theme uses the configurable panel tint and opacity. Changed values appear gold and their Reset buttons return them to the default. Narrow windows split longer tabs into two pages.

Existing Wayfinder HUD profiles keep using config/wayfinder-hud.json and config/wayfinder-waypoints if those paths exist and their TrailStripe equivalents do not. Replace the old JAR when installing TrailStripe.

## Building

Use JDK 25 with java and javac on PATH, curl and Python 3.11 or newer. Run python rebuild.py from the extracted directory. The script downloads the pinned build dependencies from Mojang, Fabric and TerraformersMC, verifies their SHA-256 hashes, prepares the 1.21.x intermediary clients, then compiles all adapters and packs the JAR. Allow about 2 GB for the local cache. No game code or dependency JARs are bundled with the source. Start with a fresh cache when changing dependencies or removing classes.

The shared renderer and settings live in src/Dial.java and src/Settings.java. Edit src/Client.java.in to change the game integration. gen.py emits matching Java source for each release. The common entrypoint selects just the current version. LegacyPlugin enables a compatibility hook only for the local Map Locator 1.2.0+mc1.21.4.local1 build. The tests folder contains the renderer and settings test, runnable with Java assertions enabled and the compiled core and Gson on the classpath.
