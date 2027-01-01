# Changelog

## 1.17.3

- Detect structure visits for guests on updated hosts and dedicated servers. Only the visitor gets the result. Player sharing can stay off. Discovery settings explain when a remote server lacks support.
- Added Abandoned Camp discovery for all 18 variants on Minecraft 26.3 and later.

- Choose Everyone, Friends or an individual player from Send waypoint. Search usernames and nicknames. Your saved sharing limit still applies. Private selection needs a 1.17.3+ host or server.
- Check **Never suggest this location again** before dismissing a discovery to keep it out of future suggestions and automatic saves in that world and dimension.

## 1.17.2

- Toggle focus now targets the underlined icon in a group, including players with nicknames. Grouped icons and detail rows keep their order when focus changes.

## 1.17.1

- Save settings and keybinds immediately. HUD drags and sliders save on release. Icon drawings and waypoint drafts still have explicit saves.
- Aim Toggle focus at a player on the compass even when looking above or below them. Direct player hits take priority.

- Keep Keybinds the same width as the other settings tabs. All 11 shortcuts stay on one screen.

## 1.17.0

- Select waypoints across pages and change visibility, looted status, group or color together. Confirm before deleting a selection.
- Filter by visibility, looted status, type and icon alongside search, group and dimension. Group sharing and visibility controls now live in Filters.
- Undo the latest single or bulk deletion per dimension during the current session.
- Optionally hide looted waypoints on the compass while keeping the focused destination visible.

- Use + beside the nine quick icons to browse 40 built-in symbols, including Tree and Crown, or open Library, Create and Edit.
- Create named waypoint icons and share the drawing by itself, with a waypoint or in a group. Preview incoming art before saving.
- Find every shortcut on one Keybinds page and scroll through discovery rules without changing pages.
- Use Toggle focus to switch directly to an aimed player or waypoint, clear focus or restore the previous target.
- Spot looted destinations by the small minus badge and muted name. The focused label also says Looted.
- Upgrade profiles using two detail rows to three once. You can switch back to two and keep that choice.

## 1.16.3

- Open J > HUD Studio > Presets > Dev’s Preset to preview the developer’s compass style. Save & close applies it without replacing your eight preset slots.
- Refresh the in-game screenshots with the developer’s HUD settings.

## 1.16.2

- Ping sound now defaults to All for both your own and incoming pings. Existing Received settings stay in place. Profiles using the previous Off default switch to All. Select Off again to keep pings silent.

## 1.16.1

- Mark or unmark a location as looted directly in the waypoint list. Changes save immediately.
- Replace the small check mark with a gray Looted label. Dim looted names and icons while keeping the focused destination highlighted.

## 1.16.0

- Focus one player, waypoint or death at a time across dimensions. Navigation settings apply to both players and waypoints. Remote targets keep their icon and show their dimension.
- Show ETA on the target icon and expanded group when closing speed supports an estimate. Remove the physical beam and group divider.
- Rename suggestions and shares during review. Save, save hidden or dismiss a received location from any dimension.
- Mark locations looted in the editor and search for looted entries. Existing (Looted) suffixes convert to check marks.
- Keep five deaths per dimension by default. Enable screen arrows, the target icon and 50 ms smoothing by default. Save default values with profiles so updates can preserve overrides. Older files cannot distinguish an explicit choice equal to an old default from an untouched setting.

## 1.15.1

- Aim at any icon in a Smart group to see the names and distances, including icons offset from the original bearing.
- Label rows now defaults to 3 and supports 0–10. Existing selections are preserved.
- Priority sorting keeps focus first and sorts visible and hidden waypoints separately by distance.
- Quick waypoint saves the first targeted block. Pings use the same targeting across loaded terrain. Neither action creates a marker when aimed at empty sky.
- Update the sender and host or dedicated relay for long-range pings. Existing sharing rules and the ping format are unchanged.

## 1.15.0

- Replace Live Waypoints with one-time sends. Receiving defaults to On. Press N to review or use the persistent inbox under Y → Review. Direct sends require a 1.15+ host or relay and participating clients.
- Open Y → Players to search the server list, manage friends, focus a player and customize markers. Saved friends absent from the server list appear separately under Friends.
- Manage waypoints across dimensions and toggle waypoint focus with an optional keybind.
- Simplify player visibility to All, Friends or Off. Old Team and Others views migrate to All. The outgoing sharing audience stays unchanged.
- Filter settings and waypoints as you type. Remove fictional names from player previews and field hints.

## 1.14.0

- Choose who receives distant positions, live waypoints and pings. Friends, Team and Nobody require a 1.14.0 relay. Friends sends listed names to the relay. Default Everyone retains older ping compatibility.
- Focus a moving player, set local nicknames and colors, check relay status and customize ping symbols and optional sounds under Players → Social & pings.
- Preview a named group and copy visible non-death waypoints for private sharing. Import with a backup and duplicate protection.
- Refresh the sharing subscription on reconnect and respawn. Respect guest permissions in the host's distant-player list.
- Correct localized HUD Studio marker group labels.

## 1.13.0

- Show overlapping waypoint icons, player heads and map symbols together. Aim at a group for 300 ms to see names and distances. Turn away to collapse it.
- Customize priority, icon count, look delay, aim tolerance and list size under HUD Studio → Marker groups. Choose Smart, Strip or Off.
- Upgrade existing profiles and presets to Smart whether the previous count badges were enabled or disabled. Keep focused markers first and respect visibility filters.

## 1.12.0

- Redraw any of the ten waypoint symbols on a local 9×9 grid. Preview, undo, clear and restore the original art. Existing saved and shared waypoint identifiers stay compatible.
- Add TrailStripe, Evergreen and Sunset palettes and one-pixel controls in Move HUD.
- Add unbound shortcuts for HUD Studio, biome display and coordinate mode on the second Keybinds page.
- Translate setting names, common values, tabs and shortcut labels into German and Simplified Chinese. Some dialogs and help text remain in English.

## 1.11.0

- Install the same JAR on a dedicated Fabric server to relay distant players and silent pings. The compass still works without a server install. Share markers is on by default and shares positions across your dimension on compatible servers.
- Exchange silent pings with 1.10.6 players using the existing ping channel. Unsupported hosts keep pings local.
- Enable Live waypoints under Waypoints, then use Share live to broadcast one temporary location to opted-in players in the same dimension. Requires 1.11.0 on the relay and participating clients. No chat or automatic saves.
- Choose Header, Swapped or Own row under Misc → Info placement.
- Use actual icon sizes for collision spacing, group overlaps with the closest visible marker and reduce repeated work when drawing crowded compasses.

## 1.10.6

- Attach biome and dimension to the left of the compass header and coordinates and chunk to the right. Narrow bars wrap details above the compass. Marker labels stay below.

- Remove the first-ping menu and all outgoing chat from Temporary ping. The shortcut places a star immediately.
- Send pings silently to participating players in the same dimension through a compatible host with Share markers enabled. Without a compatible host, pings stay local. Use 1.10.6 on the host and participating clients.

## 1.10.5

- Add optional biome, dimension and chunk readouts under the compass. Open J → Misc to choose what appears.
- Move block coordinates, idle delay and HUD visibility in menus to Misc. Existing preferences carry over.

## 1.10.4

- Choose public chat or local pings on the first multiplayer ping of a session. Updated clients show temporary stars in the same dimension. Older clients with chat links can open the shared target. Pre-1.10.4 ping keys remain local.
- Review pending discoveries across dimensions without leaving your current world. Save, Save & Hide and Dismiss act on the displayed dimension. Main waypoint browsing and file imports are unchanged.

## 1.10.3

- Detect visits inside individual generated structure pieces. Walking through the empty space between rooms or buildings no longer counts.
- Map destinations now requires opting in, including on upgrade. Inventory maps still show compass markers without suggesting or saving unvisited locations.

## 1.10.2

- Move the discovery prompt to the upper left, away from Minecraft’s action bar. Account for the compass and active raid or boss bars.
- Choose Save & Hide when reviewing a suggested waypoint to keep it in your list without showing it on the compass. Use Show to bring it back.

## 1.10.1

- Add Share markers for long-distance tracking between TrailStripe players in hosted worlds. Enabled by default. The host can disable the relay and guests can opt out under Players. Install the update on both ends.
- Show printable key labels using the active Windows keyboard layout in Keybinds and review prompts. Correct default shortcut codes on Minecraft 26.3 and later.
- Open Waypoints in Priority order with focused, visible and hidden waypoints grouped in that order. Cycle to Nearest and Newest.
- Use the Merge within distance to suppress portal and structure rediscovery, including renamed and hidden waypoints. Clear matching pending suggestions when a waypoint is saved.

## 1.10.0

- Set Ignore, Suggest or Auto-save separately for 21 structure types, bells and spawners. Discovery remains off by default.
- Detect structures you enter in singleplayer and locally hosted worlds using loaded chunks. Remote players can use map destinations and blocks under the crosshair.
- Browse five discovery pages or jump to a matching rule with Find. Existing map preferences carry over to the original six destinations.

## 1.9.1

- Maps and Waypoints now offer the same Hide within distances. Each keeps its saved value and defaults to Off.
- Include the CC BY-NC-SA 4.0 license in the JAR and source archive.

## 1.9.0

- HUD Studio now contains Appearance, Colors, Position & size and Presets. The separate Style tab is gone. Existing preferences, profiles and preset files still work.
- General fits on one page. Scale, width and placement live in Studio. The Discovery switch lives with its rules.
- Find opens the matching Studio section. Manage opens the waypoint list, while the Waypoints tab configures it.
- Enter a HEX color and choose Apply once. Invalid input keeps the color editor open.
- Hover over a waypoint icon in the editor to see whether it comes from a resource pack.

## 1.8.0

- See the active profile and the number of customized settings on each tab. Reset tab includes nested options and stays disabled at defaults.
- Adjust HUD Studio sliders with arrows or by dragging. Apply returns edits to the preview. Cancel and Escape discard the adjustment.
- Choose waypoint timers, preset slots and color roles directly or with arrows. Group selection works in both directions.
- Keep your page and filters when editing a waypoint. Focused rows have a gold edge. Wide lists show remaining time alongside distance.
- Use the same location preview in chat, sharing, discovery and imports. Press Enter in a search field to find matches or in an import field to preview.
- Add layout regression checks for narrow and wide interfaces. Existing configuration and waypoint files remain compatible.

## 1.7.2

- Use the left and right arrows in Settings, Navigation and Discovery. Hover to preview the next choice in either direction.
- Click the setting label to choose a value directly. The picker shows your current value and the default.
- Cycle numeric choices in ascending order, with the original defaults preserved. Use both arrows to switch color roles in HUD Studio.
- Add automated setting checks and a recurring visual review to the release checklist.

## 1.7.1

- Keep target labels clear of the compass when the bar shifts for bosses or raids.
- Beds now require sleep or a confirmed spawn change for suggestions and auto-save.
- See more waypoints at once. The list grows with your screen height and the mouse wheel changes pages. Hover over Focus or Share to check details on smaller screens.
- Press **N** within eight seconds of a discovery suggestion to review it. Change the shortcut under **J → Keybinds → Review suggestion**. Existing saved bindings are preserved.
- Toggle HUD and New waypoint remain unbound by default.

## 1.7.0

- Press **M** within eight seconds of a discovery suggestion to review it immediately. Rebind it in **J → Keybinds**. Older suggestions stay in **Y → Review**.
- Click **Open waypoint** in chat to inspect a shared location. Choose **Save waypoint** or **Save & focus**. Players without TrailStripe see the plain message.
- Choose **J → Waypoints → Navigation** for target icons, beams, screen arrows, death recovery and chat links.
- Set an expiration timer in the waypoint editor, from five minutes to one day. Permanent waypoints remain the default.
- Use **Y → Import → Paste & preview** for a copied message.
- Build in a fresh classes directory to exclude obsolete code.

## 1.6.1

- Open discovery rules from Waypoints or Find. Changes made through settings respect Save & close and Cancel.
- Show a pending count, waypoint icon, color and action confirmations in Review. Reject blank import paths and simplify single-item previews.
- Confirm preset replacement, retain unsaved edits when switching between profile previews and show failed settings saves.
- Preserve the focused waypoint icon when grouping markers. Compact long coordinates on narrow screens and adjust dragged margins from their current values.
- Skip marker work on a fully faded HUD and avoid sorting empty or single-marker lists.

## 1.6.0

- Added travel estimates for focused waypoints based on recent progress.
- Added optional discovery with Ignore, Suggest or Auto-save for each source and adjustable duplicate suppression. Discovery starts off.
- Added a review inbox and local file preview for Xaero and JourneyMap waypoints. Imports back up the destination list.

## 1.5.1

- Top-anchored compasses now clear visible boss and raid bars automatically. Choose the gap under Layout or turn it off.
- Group markers moved to Waypoints to make room. Its saved value is unchanged.
- Older style presets retain your current boss bar gap when imported.

## 1.5.0

- Added HUD Studio with drag positioning, snap guides, sliders, HEX colors and resource pack icon previews.
- Added eight style slots, clipboard exchange and world or server overrides.
- Added optional smoothing, idle fading, menu visibility controls, marker counts, distance scaling and focused arrival alerts.
- Hide sneaking now defaults to Off. Reset restores Off. Existing saves keep their choice. Range still defaults to No Limit.

## 1.4.1

- Range now defaults to No Limit. When hosting a world, same-dimension guests remain eligible beyond normal entity tracking distance. The previous Loaded value migrates automatically.
- Existing sneaking, invisibility, team, friends and display filters are unchanged.

## 1.4.0

- Added waypoint sharing through the clipboard or an editable chat draft, with preview, dimension checks and duplicate prevention on import.
- Added custom groups, batch visibility, search, distance sorting and cross-dimension browsing.
- Added local temporary pings with configurable reach and lifetime. The key starts unbound.
- Added the Friends player filter, a dedicated Waypoints settings tab and a global settings search.
- Older saves load into Ungrouped. Back up waypoint files before downgrading, since earlier versions discard group names when saving.

## 1.3.0

- Added the Travel tab and a Focus button in the waypoint manager.
- Added optional death history, proximity cleanup and permanent retention through the waypoint editor.
- Added Quick waypoint as a separate, initially unbound action. New waypoint still opens the editor.
- Added Overworld and Nether projection for focused targets, including negative coordinates.
- Saved locations from earlier versions load without conversion. New focus and automatic-death fields default to inactive when absent.

## 1.2.2

- Made Toggle HUD and New waypoint unbound by default. Kept J for settings and Y for waypoints.

## 1.2.1

- Added rebinding, clearing, conflict warnings and resets in the Keybinds tab.

## 1.2.0

- Renamed Wayfinder HUD to TrailStripe. Added HUD scaling, subtitle-style black backgrounds, clearer setting labels and individual resets.
