# TrailStripe roadmap

TrailStripe keeps directions, players and destinations in a narrow compass bar. The design goal is to let players navigate without opening a map or keeping a minimap on screen.

## 1.17.3 - Latest release

[Download TrailStripe 1.17.3](https://github.com/Halloplayer/TrailStripe/releases/tag/v1.17.3). Choose waypoint recipients, dismiss discoveries permanently, and discover structures as a guest on updated hosts.

## 1.17.2 - Grouped marker focus

[Download TrailStripe 1.17.2](https://github.com/Halloplayer/TrailStripe/releases/tag/v1.17.2). Aim at an underlined player or waypoint in a group and toggle focus without moving its icon.

## 1.17.1 - Automatic saving and player focus

[Download TrailStripe 1.17.1](https://github.com/Halloplayer/TrailStripe/releases/tag/v1.17.1). Settings save automatically, Keybinds keeps the same width as the other tabs, and Toggle focus can target player markers on the compass.

## 1.17.0 - Waypoint management, focus and custom icons

- Select waypoints across pages and change visibility, looted status, group or color together. Confirm before deleting a selection.
- Filter by visibility, looted status, type and icon alongside search, group and dimension. Group sharing and visibility controls now live in Filters.
- Undo the latest single or bulk deletion per dimension during the current session.
- Optionally hide looted waypoints on the compass while keeping the focused destination visible.

- Create named waypoint icons and share the drawing by itself, with a waypoint or in a group. Preview incoming art before saving.
- Find every shortcut on one Keybinds page and scroll through discovery rules without changing pages.
- Use Toggle focus to switch directly to an aimed player or waypoint, clear focus or restore the previous target.
- Spot looted destinations by the small minus badge and muted name. The focused label also says Looted.
- Upgrade profiles using two detail rows to three once. You can switch back to two and keep that choice.

## 1.16.1 — Looted waypoints

Mark a waypoint as looted directly in the list. A muted Looted label replaces the check mark. Click it again to clear the status.

## 1.16.0 — Focus and waypoint management

One active target across players, waypoints and deaths, dimension-aware guidance, ETA on icons and groups, editable reviews, looted status and migration of profile defaults.

## 1.15.1 — Marker targeting and ordering

- [x] Expand Smart groups from any displayed icon.
- [x] Offer up to ten label rows and default to three.
- [x] Sort each Priority tier by distance.
- [x] Use the targeted block for quick waypoints and pings across loaded terrain.

## 1.15.0 — Waypoint inbox and player management

- [x] Send a copy for review, with receiving on by default and no automatic chat.
- [x] Replace the single player picker with a searchable server list and a Friends view.
- [x] Edit waypoints across dimensions, toggle focus with a shortcut and filter settings and waypoints while typing.

## 1.14.0 — Multiplayer and social

- [x] Add an outbound audience and relay status for multiplayer markers.
- [x] Focus moving players and personalize local names and colors.
- [x] Customize temporary pings and preview named waypoint groups for clipboard sharing.

## 1.13.0 — Smart marker groups

- [x] Replace count badges with compact icons and a list that opens on aim.
- [x] Add HUD Studio controls, preset support and an upgrade path for old profiles.

## Next task — verify approved downloads

[GitHub release 1.15.0](https://github.com/Halloplayer/TrailStripe/releases/tag/v1.15.0) is public. [CurseForge file 10657239](https://www.curseforge.com/minecraft/mc-mods/trailstripe/files/10657239) and [Modrinth version 1.15.0](https://modrinth.com/mod/trailstripe/version/1.15.0) were submitted for review. Both descriptions now show the waypoint inbox, player directory and cross-dimension manager.

The Modrinth CDN download matched the GitHub JAR checksum `42930c70ff8cec9357a6c37298b2e3f6794a6ed7ff7e2be027a2d467950b66d3`. Recheck both listings anonymously after moderation.

- [x] Confirm the distribution license and project ownership for both listings.
- [x] Prepare the description, [icon](resources/assets/trailstripe/icon.png), [screenshots](docs), installation steps and links to the source and issue tracker.
- [x] Submit TrailStripe to CurseForge.
- [x] Submit TrailStripe to Modrinth.
- [x] Verify GitHub release checksums and test the published JAR in two clean Minecraft 1.21.4 Fabric profiles. Both clients passed checks for sharing, pings and player controls. A guest with marker sharing disabled saved a Nether waypoint while both players stayed in the Overworld.
- [ ] Verify both public storefront downloads against the GitHub release checksums.
- [ ] Add both verified listing links to the README.

From 1.11.0 use the same Fabric JAR for both platforms and identify the optional server relay. List Fabric API as required and Mod Menu as optional. Match the Minecraft versions to the [release metadata](https://github.com/Halloplayer/TrailStripe/blob/v1.15.0/resources/fabric.mod.json).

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
| 1.7.0 | Implemented | Review the newest suggestion, open shared waypoints in chat, follow a target beacon, recover after death and set waypoint timers |
| 1.7.1 | Implemented | Expand the waypoint list, scroll through pages and review suggestions with N. Only discover used beds |
| 1.7.2 | Implemented | Step backward and forward through settings or pick a value directly |
| 1.8.0 | Implemented | Use consistent controls and previews across the interface and safely cancel HUD adjustments |
| 1.12.0 | Implemented | Draw local icons, choose three more themes, nudge the HUD and bind three new actions. Use localized settings and key names |
| 1.13.0 | Implemented | Inspect overlapping markers by looking at them and configure grouping in HUD Studio |
| 1.16.1 | Implemented | Toggle looted status in the waypoint list |
| 1.16.0 | Implemented | Use a single focus across dimensions, rename shares and track looted locations |
| 1.15.1 | Implemented | Target grouped icons and ping distant blocks |
| 1.15.0 | Implemented | Review shared waypoints, manage players, edit across dimensions and toggle focus |
| 1.14.0 | Implemented | Control outbound sharing, follow players, customize pings and exchange named groups |
| 1.11.0 | Implemented | Opt into live waypoint sharing, run an optional dedicated relay and choose readout placement |
| 1.10.6 | Implemented | Compass header readouts and silent hosted pings with local fallback |
| 1.10.5 | Implemented | Misc tab with biome, dimension, coordinates and chunk readouts |
| 1.10.4 | Implemented | Share temporary pings in chat and review discoveries across dimensions |
| 1.10.3 | Implemented | Discover structures inside individual pieces and opt into map suggestions |
| 1.10.2 | Implemented | Save a suggested waypoint without displaying it on the compass |
| 1.10.1 | Implemented | See distant players in hosted worlds, sort by priority, and avoid repeat discoveries |
| 1.10.0 | Implemented | Discover visited structures with individual waypoint rules |
| 1.9.0 | Implemented | Customize the HUD in one place and find every setting without duplicate tabs |

## Standalone task — interface consistency

**Implemented in 1.8.0.** The audit covered settings, keybinds, HUD Studio, discovery, waypoints, imports, sharing and confirmations. The menus now share selection controls, waypoint previews and feedback. HUD positioning and sizing use Apply and Cancel. Changes made from the waypoint list still save immediately.

Compare the [previous settings](https://github.com/Halloplayer/TrailStripe/blob/v1.7.2/docs/layout.png) and [previous chat preview](https://github.com/Halloplayer/TrailStripe/blob/v1.7.2/docs/shared.png) with the [1.8.0 settings](https://github.com/Halloplayer/TrailStripe/blob/v1.8.0/docs/layout.png) and [updated preview](docs/shared.png). Repeat the [interface checks](TESTING.md#interface-consistency-on-every-release) for every later release.

## Design rules

- Keep all options in each settings tab on one page in every release. Preserve readable labels and accessible controls at large GUI scales.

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

## GitHub

[Halloplayer/TrailStripe](https://github.com/Halloplayer/TrailStripe) hosts the source on the main branch. Version tags identify the source used for each build. Keep game saves, personal settings and build caches out of Git.

GitHub Actions builds and tests main, pull requests and manual runs. New version tags publish the JAR, source, release notes and checksums after verification. See [downloads and automation](README.md#downloads-and-automated-builds).

### Bug reports

Ask bug reporters for Minecraft, Java, Fabric Loader and Fabric API versions and a redacted log.
