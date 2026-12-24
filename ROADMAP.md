# TrailStripe roadmap

TrailStripe keeps directions, players and destinations in a narrow compass bar. The design goal is to let players navigate without opening a map or keeping a minimap on screen.

## Release plan

| Version | Status | What players will be able to do |
| --- | --- | --- |
| 1.2.2 | Baseline | Customize the compass, track nearby players and inventory maps, save waypoints and rebind shortcuts |
| 1.3.0 | Implemented | Focus a destination, mark the current block instantly, retrace a death and estimate portal coordinates |
| 1.4.0 | Implemented | Find, organize and share places, ping a target and filter players |
| 1.4.1 | Implemented | Track distant guests in hosted worlds with No Limit range |
| 1.5.0 | Implemented | Adjust the HUD in place and keep it readable in crowded areas |
| 1.5.1 | Implemented | Move the compass below visible boss and raid bars |
| 1.6.0 | Implemented | Estimate travel time, remember useful places and import other waypoint collections |
| 1.6.1 | Implemented | Find discovery rules, review locations, confirm preset replacements and keep focused icons visible |

No further feature release has been scheduled. Release numbers describe the intended order. There are no scheduled publication dates.

## Design rules

- Keep navigation client-side. Players can use the compass without a server plugin.
- Leave additional keybinds unbound until the player assigns them. Keep individual resets and gold text for changed values.
- Keep locations local by default. Require an explicit action to share coordinates. Never publish a world, server address or options file with a release.
- Keep the bar usable at small GUI sizes. Give the active destination first choice of space. Test the smallest window and a crowded multiplayer view.
- Preserve saved locations across upgrades. Test old files before shipping any format change.

## 1.3.0 • Navigation

| Feature | How to use it | Expected behavior |
| --- | --- | --- |
| Focus | Press Y and choose Focus beside a saved location | One target per dimension survives reloads. Unfocus, hide or delete it to stop tracking it. Dim softens other markers, Priority keeps them visible, Solo shows only the target. |
| Quick waypoint | Assign Quick waypoint under J → Keybinds | Save the current block with a cyan flag without opening an editor. Focus quick marks can select it automatically. |
| Death history | Under J → Travel, choose 1, 3, 5 or 10 | Record a red skull on an observed death. History is local to the current world and dimension. Off stops recording. A new death enforces the selected limit. |
| Recovery | Choose Clear deaths within | Approaching within 2, 4, 8 or 16 blocks in three dimensions removes automatic death markers. Keep permanently in the editor protects a marker from cleanup. Recording and recovery both default to Off. |
| Portal guide | Focus a destination and look below the list in Y | Show the approximate X/Z in the paired dimension. When visiting that dimension, show a projected portal target if there is no local focus. The End has no projection. |

Example: a base at Overworld X −81, Z 120 corresponds to Nether X −11, Z 15. Divide by eight and round down when entering the Nether. Multiply by eight in the other direction. Y is omitted. This is a travel estimate, not a prediction of which portal will link.

## 1.4.0 • Managing places and players

- **Share a waypoint.** Copy a plain-text location or paste one into a preview. Show name, coordinates and dimension before saving. Offer an explicit chat action for other TrailStripe users and a readable fallback for vanilla players. Validate lengths and coordinate limits. Never execute commands from chat.
- **Temporary pings.** Mark the block under the crosshair with a configurable lifetime. Expire the marker on time or disconnect. Keep temporary pings separate from permanent saves.
- **Groups and search.** Filter by name, dimension, icon or group. Start with Bases, Farms, Villages and Portals and allow custom folders. Support group visibility, sorting by distance and moving a marker between groups.
- **Friends.** Add a player allowlist alongside scoreboard teams. Keep the existing visibility rules and the server's tracking limits.
- **Waypoint settings.** Collect marker visibility, default icon, label format, distance and arrival preferences together. Include a search field across all settings.

Release check: an imported location must stay in the selected world, duplicate imports must be reversible, and a ping must expire without writing to the permanent waypoint file.

## 1.5.0 • HUD and settings

Implemented. See [HUD Studio](README.md#hud-studio) for the controls.

- **Motion and contrast.** Add optional compass smoothing across north, an adjustable fade when idle and screen-specific hiding. Keep instantaneous movement available.
- **Crowded bearings.** Collapse overlapping markers into a count, preserve focus and scale distant markers between adjustable limits. Add optional arrival flashes and sounds with a cooldown.
- **Visual editor.** Drag the preview to position the bar, snap to edges or center, and use sliders for scale, width and opacity. Add a color picker with HEX input and preview custom icons from resource packs. Fall back to built-in icons when a pack is absent.
- **Presets.** Save, export and import HUD styles. Offer per-world and per-server overrides with a clear way to return to global settings. Exclude keybinds, locations and server addresses from shared styles.

Release check: walk through north repeatedly, test extreme HUD scales and small screens, verify a cluster never hides focus, then export a preset and inspect its contents.

## 1.6.0 • Travel estimates and integrations

See [Travel and discovery](README.md#travel-and-discovery) for the controls. Each discovery source supports Ignore, Suggest and Auto-save.

- **Smart navigation.** Offer a compact focused label such as “Main Base · 1,247 m · ↑32 · ETA 2:14”. Estimate time from recent progress toward the target. Adapt when walking, sprinting, boating or flying with elytra. Hide the estimate when stationary or moving away, and reset on teleport or dimension change.
- **Optional discovery.** Offer to remember observed portals, beds, lodestones and selected structures. Deduplicate nearby observations and let players review or dismiss them. Use only locations available to the client.
- **Imports.** Start with read-only previews of Xaero’s Minimap and JourneyMap waypoint files. Preserve names, colors, dimensions and coordinates. Flag unsupported icons and duplicates. Back up the destination list and leave source files untouched.

Release check: compare estimates across travel modes, test malformed imports, and confirm discovery remains disabled until selected.

## Moving to GitHub later

1. Review the local repository, choose an owner and visibility, and decide on licensing before publishing.
2. Create an empty repository and add its URL as the remote. Push the main branch and reviewed version tags. Keep caches, local game files and private test data out of Git.
3. Add a manual build check using Python 3.11+, JDK 25 and curl. Run the core tests and verify metadata, the icon and the supported game versions. Keep publishing separate from testing.
4. For a release, attach the mod JAR, source archive, checksum and changelog. Link the project page to the issue tracker. Ask bug reporters for Minecraft, Java, Fabric Loader and Fabric API versions and a redacted log.

No GitHub project or external release is needed for local play.
