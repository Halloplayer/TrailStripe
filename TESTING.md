# Testing TrailStripe

## 1.17.3

- For every supported game JAR, verify that each vanilla worldgen structure ID maps to a discovery rule. Check Suggest, Ignore and Auto-save for all rules.
- With two 1.21.4 clients and player sharing disabled, enable discovery on the guest only. Visit the surface above a generated Trail Ruin, then enter a buried piece. Only the guest should receive the suggestion after entry. Recheck a Trial Chambers gap and room as host. Older hosts should show the compatibility hint in Discovery settings.

- In a hosted world with a friend and a non-friend, test each Send waypoint option, nickname search, and actual inbox contents. Check an older recipient, a restricted audience and a relay without the targeting channel. Never broadcast a private request through an older relay.
- Verify the native Minecraft checkbox starts unchecked. Click its square to toggle it on and off, then check it for one discovery. Navigate to another and back, verify each state, then dismiss. Reopen the world and revisit. Verify the same type is suppressed nearby, while other types, dimensions and worlds are unaffected. Verify unchecked dismissal, saving and shared waypoint reviews do not create exclusions.

## 1.17.2

- Stack two waypoints and a nicknamed player at the same bearing. Try Smart and Strip with rotating and north-locked compasses. Aim at each displayed icon and toggle twice. Check the underline, target identity, stable icon positions and detail order. Move away and verify direct player targeting still works.

## 1.17.1

- Read the active profile before closing settings after each toggle, reset, picker, preset, swatch and drag release. Check options.txt after rebinding. Reopen after Escape. Verify canceled custom icons and incomplete HEX text stay unchanged. Test a read-only profile and Retry save.
- Aim directly at a second player, toggle twice, then repeat with the player 45 blocks away and camera pitched down. Switch to a waypoint and check player filters.

- At 2560 × 1440 and GUI scale 3, switch from Misc to Keybinds and back. Verify the search field, tabs, Manage and footer stay aligned. Check all 11 bindings, Clear and Reset on one screen. Repeat at compact width.

## 1.17.0

- Check compact and wide list controls, Filters, Select, Actions and confirmation for clipping or overlaps, including Last death, Undo and pagination together.
- Search for more than one page of results. Select all, deselect one and page back. Mark looted, filter by status and verify unrelated rows are unchanged. Test group, color, visibility and focused destinations.
- Cancel deletion, confirm a bulk deletion and undo it. Repeat for a single deletion. Check dimension isolation, expiry during selection, a recreated waypoint, intervening edits and reload from disk.
- Toggle Hide looted independently from list filters. Verify the compass keeps a focused looted marker visible.

- At both GUI scales, verify the square + button sits immediately after Heart and opens More icons. Verify all 40 drawings fit, Back preserves the selection and choosing Boat saves it with the original color. Check the same gallery for Default icon and Ping icon.
- Verify the nine quick icons exclude Tree and Crown. Select them from Nature and Symbols, save, reopen and share. Check Library, Create and Edit from the gallery and verify Cancel returns to it. Confirm all ten color swatches remain available.
- Check every tab at compact and wide GUI scales for overlaps, clipped controls and missing shortcuts. Scroll Discovery from first to last and jump to a rule from search.
- Create a named drawing, copy and paste it in Library, then send a waypoint to another client with a different drawing of the same name. Check Review, Save & Hide, group import, restart and reuse. Reject malformed drawings and verify that preview alone leaves the library untouched.
- Upgrade global and world profiles from two detail rows. Select two again, save and reload. Other row counts should stay unchanged.

- Compare visible, hidden, focused and looted rows side by side. Hidden names should stay gray, visible looted names muted blue-gray, and focused rows gold.
- With A active, aim at B and switch directly. Clear B, then aim at A and verify A wins over restoring B. Look away to clear and restore. Verify a player in front of a waypoint wins unless filtered. Test aliases and a previous target that was deleted or left the server.

- Mark a destination looted and check the lower-right minus on its original colored icon in the waypoint list, compass and focused marker. Check the focused label, dimension changes and clearing the status.

## 1.16.3 and future releases

- Before tagging each version, set `TRAILSTRIPE_DEV_PROFILE` to the current developer profile path and run `python test.py` after rebuilding. Compare all HUD Studio values, refresh only those fields in `resources/dev-preset.json` and update its version. Never commit the profile. CI checks the version, keys and values without needing the private profile.
- Verify Dev’s Preset from HUD Studio on an isolated profile. Verify immediate persistence and close with Done. Confirm all eight slots and non-Studio settings are untouched.

## 1.16.2

- Check Ping sound in Social & pings on fresh and upgraded profiles. Verify All for new profiles and the old Off default, preserve Received, then select Off and reopen. Reset should restore All.
- Check outgoing and incoming pings in two clients with each sound setting.

## 1.16.1

- Verify Mark Looted sits immediately after Focus or Unfocus at GUI scales 2 and 3. Click Mark Looted, then Looted to unmark the same row. Check row height, contrast, long names and focused rows.
- Verify immediate saving, looted search, clearing a filtered result, remote dimensions, hidden entries and persistence after editing. Check that the editor has no duplicate action.

## 1.16.0

- Switch focus between a remote waypoint, a player and a death. Check Solo, Dim, Unfocus, Last death, reconnect and the original icon across dimensions. Check that the End has no fabricated bearing.
- Approach a target, stop and retreat. Verify ETA on the icon and expanded group, no divider or physical beam, and legibility at compact GUI scales.
- With two clients, review and rename a remote share. Exercise Save waypoint, Save & Hide and Dismiss for inbox, chat and pasted shares. Check the destination book.
- Toggle Mark Looted, save, reopen and search. Check suffix migration twice against a backup. Record six deaths with the default limit and verify the newest five remain per dimension.
- Load an older profile and check 50 ms smoothing, screen arrows and Icon. Save custom settings, reload, and confirm overrides survive a changed baseline.

## 1.15.1

- Aim at each offset player and waypoint icon, including a waypoint-only strip. Check dwell, collapse, fixed north, small screens and GUI scales 2 and 3.
- Check 0, 3 and 10 label rows against the boss bars, hotbar and expanded lists. Verify that resetting restores 3.
- Sort focused, hidden and visible entries at different distances. Check search, grouping and dimension scaling.
- In a test world, target a block beyond 256 blocks and aim at sky. Check Quick waypoint, local ping and relay delivery. Recheck sharing permissions and both ping directions.

## 1.15.0

- With two 1.21.4 clients, test Friends and Nobody, send a waypoint with discovery disabled, check the sender and dimension, press N and save hidden. Verify duplicate suppression, inbox persistence and unchanged pings.
- Verify empty and populated player lists, add and remove a friend from both entry points, focus and unfocus, edit an alias and filter by it. Check the list against the server tab list, including a disconnect. Verify the settings draft can be canceled.
- From the Overworld, switch to Nether, add a point, focus and unfocus, hide and show, edit, switch away and back, then delete it. Confirm the Overworld list stays unchanged. Test portal projection and focus restoration.
- Check that legacy Team and Others visibility filters become All while the Team sharing audience stays unchanged.
- Check settings and waypoint search with typing, clearing, no matches and keyboard focus. Audit bounds and overlaps at GUI scales 2 and 3. Check all eleven keybinds in the three bundled locales.

## 1.14.0

- Open Social & pings at narrow and wide scales, edit friends, toggle audience and choose Player marker. Check automatic saves, nickname, color, focus, resets and reload.
- Join with Nobody already saved. Check both the guest relay frame and host snapshot. Allow a friend and verify both directions, then revoke access. Repeat with a scoreboard team and a nonmember on a dedicated test server before relying on server policy.
- Confirm that a 1.10.6 host still receives default pings and that restricted clients skip sharing on legacy hosts. Verify no chat or menu opens. Reconnect and respawn with different saved profiles.
- Verify group export omits hidden and death locations. Test malformed groups, incorrect dimensions, repeated imports, backup files and cancelling the preview.

## 1.13.0

- Load global and world profiles and presets with the old count badges on and off. Verify Smart in each case. Save Strip, reload and verify the new choice persists.
- Check **J → HUD Studio → Marker groups** at small and large GUI scales. Verify search, arrows, picker, changed text, reset, Cancel and Apply. Check the sample strip against the icon limit.
- Align two players and two nearby waypoints with a distant marker. Check the focused outline, name, individual distances, overflow dots, distance divider and expansion after the configured delay. Look away and back. Cross north with camera and north-locked rotation.
- Check top and bottom placement, narrow bars, long names, boss bars, off-screen arrows, Solo, zero label rows and hidden players. Confirm no overlap with adjacent labels, lists or hotbar.

## 1.12.0

1. Open a new waypoint, enter a name and edit the selected icon. Test empty art, undo, toggling a pixel, cancel and save. Check the original waypoint draft survives. Restart with and without a resource pack and verify Reset returns to the current fallback. Ensure built-in icon overrides stay local and custom drawings can be shared.
2. Check both Keybinds pages at GUI scales 2 and 3. Assign three free shortcuts on page two and test each after saving. Check conflict warnings, Find navigation, reset and cancellation. Keep N assigned to Review suggestion.
3. In Appearance select each new theme. In Move HUD click each direction, confirm one pixel of movement away from the bounds, and check Cancel and Apply. Test the smallest width, full width, a bottom anchor and GUI scaling.
4. Switch Minecraft between English, German and Simplified Chinese. Verify tab widths, labels, controls, search and settings values. Check that changing the Windows input layout still updates key labels.

## 1.11.0

- Test 1.10.6 and 1.11.0 together, alternating host versions. Ping in both directions. Check for one star, no chat and no menu.
- On 1.11.0, check that Live waypoints defaults off. Enable on both clients. Share one location, stop, change dimension, edit and disconnect in separate runs. Check remote expiration within eight seconds, no file writes and no automatic restart. Verify that other dimensions only offer manual sharing.
- Start a Fabric dedicated server with the same JAR, verify channel registration and no client class loading. On an authorized test world, check opt-out, spectators, invisible players, two distant players and vanilla joins.
- Check Players, Waypoints and Misc in both column layouts. Verify that Edit friends, Live waypoints, Navigation and Discovery settings have distinct slots. Check each header layout with long names, narrow widths and bottom anchoring.

## 1.10.6

Compare a single biome with all four readouts at widths 140 and 420. Check the center heading remains clear, the left and right edges align with the compass, and the marker count does not move the header. Check top and bottom alignment with and without a heading.

Test both directions on two clients with Chat links disabled. Aim at a block and ping once. Assert that no screen opens, no TS1 chat line appears, and one temporary star arrives on the peer. Check that disabled Share markers, another dimension, an unsupported host and a missing receiver channel never cause chat fallback. Test manual waypoint sharing separately.

## 1.10.5

Check J → Misc on narrow and wide layouts, including the second page on narrow screens. Toggle each readout, check negative chunk boundaries, save and reset. Confirm that existing coordinates survive an upgrade. Test top and bottom alignment with label rows and boss bars.

## 1.10.4

- With two clients, try both session choices. Check the target in chat, same-dimension temporary star, expiry, disabled chat links and a legacy client opening the TS1 link. Confirm no automatic waypoint save and no cross-dimension star.
- Queue suggestions in the Overworld and Nether. Press N on a fresh suggestion, cycle through both dimensions, save one hidden and dismiss the other. Check the destination files and ordinary list separately, then disconnect and check the queue is empty.


From the repository root, use Python 3.11 or later with JDK 25 and curl on PATH.

    python rebuild.py
    python test.py

The second command checks the packaged resources and version adapters, then compiles and runs the Java assertions against the JAR. The core suite exercises 12,000 HUD layouts, settings resets, marker filtering, world separation, legacy files, death retention, recovery distance, quick marks, focus priority negative portal coordinates, share parsing, groups, friends and ping expiry. It writes its test configuration in a temporary directory.

## Interface consistency on every release

Run these checks on **every version**, including hotfixes. Record the version, GUI scales, screens tested, failures and any untested cases in the release notes or test log.

Starting with 1.17.0, check that each settings tab keeps all options on one page at GUI scales 2 and 3. Verify that Toggle focus is reachable in Keybinds without switching pages. If scrolling is needed, check the scrollbar, mouse wheel and keyboard access to the first and last controls.

On two clients, verify the existing shortcut survives the rename. Aim directly at a player with a waypoint behind them and test focus, unfocus and switching from an active or paused waypoint. Confirm filtered players are skipped and waypoint controls still work when aiming away.

1. Run `python test.py`. The core suite checks every registered setting for unique choices, numeric order, both directions, wrapping, label formatting, picker capacity and the original default after Reset.
2. In a disposable world at 960 x 720, compare GUI scales 2 and 3. Resize while a menu is open. Check alignment, readable values and units, hit areas, tooltips, and no overlapping or unreachable controls.
3. Compare General, HUD Studio, Navigation and Discovery side by side. Use both arrows, choose a value directly, cancel a choice, and reset. Verify orange text for changes and a disabled Reset at the default. Check that long labels reveal their full text on hover.
4. Verify Tab, Enter, Escape, Back, Cancel and Save. Confirm changes from J and Y save immediately. Reopen to check persistence.
5. Check keybinds, HUD Studio, waypoint lists and editor, review, sharing and import. Exercise empty, crowded, long-name and error states. Check focused markers with boss bars visible. Update screenshots when layouts change.

## 1.10.3 structure entry

In a disposable Minecraft 1.21.4 world at 960 × 720, GUI scale 3, seed 32, the test kept the generated trial chamber and sample chunks loaded. The gap at (-445, -23, -227) inside the overall structure bounds returned no visit. The room at (-455, -23, -217) returned a Trial Chambers suggestion. No extra chunks are loaded by the shipped detector. Other structures were not individually tested in-game. Core tests cover opt-in map suggestions and migration from the old default.

## 1.10.2 suggestion review

On Minecraft 1.21.4 at 960 × 720, GUI scales 2 and 3 passed the N shortcut, Save & Hide, queue removal, widget bounds and Show checks. The core suite checks hidden waypoint persistence and prompt placement with top and bottom anchors and different boss bar heights.

## 1.10.1 hosted markers and hotfixes

Two local Minecraft 1.21.4 clients on Fabric Loader 0.20.1 passed the host and guest checks more than 3,600 blocks apart on loopback. The guest received the host marker while only its own player was loaded, then opted out and cleared the remote list. At 960 × 720, Players and Keybinds passed bounds checks at scales 2 and 3. The host cycled Priority, Nearest and Newest at scale 2. A separate Windows test checked English and Russian key translations. Other Minecraft versions were compiled but not played.

For future tests, switch keyboard layouts with Keybinds open, review numbered portal and structure waypoints, and verify marker expiry, dimension changes, sneaking and the host relay toggle. Check that clients without TrailStripe can join normally.

## 1.10.0 discovery

Local verification passed on 1.21.4 with Fabric Loader 0.20.1. At 960 × 720, GUI scales 2 and 3 passed widget bounds and overlap checks across five pages, village Auto-save, navigation and End City search. A separate generated plains village test at scale 2 verified the structure ID and center from a position inside its bounds. Remote servers, live resizing and the other structure types in-game remain untested. Core tests cover all 21 rules and their variants.

1. Open Discovery settings from both Y and J. Scroll through the rules in both directions. Search for End City, change its rule and verify persistence after Escape.
2. With Discovery on, enter a generated village in a local world. Check the center waypoint, dismiss it and verify repeated checks stay quiet. Test Ignore and Auto-save with fresh locations.
3. Disable Visited structures and verify that map destinations and aimed bells still follow their own rules. Join a remote world and check that local visits cannot carry over.
4. Load a profile with the old Map structures rule and check the migrated settings. Check the review prompt, individual resets, group reset and profile reload.

## 1.9.0 controls and compatibility

- Check that the Style tab is gone and General has six controls on one page. Open each Studio section and find Bar theme from the main search. Check that the search opens Appearance directly.
- Verify that Discovery has one master switch alongside its rules. Check both ways into the same screen from Waypoints and Review.
- In Colors, type an invalid HEX value and press Apply. The editor must stay open. Correct the value, apply once and reopen Colors to verify it. Leave a partial HEX value and use Back. Check the previous selection.
- In Position & size, change scale, press Escape and reopen. Verify the new scale persisted. Check drag placement and the slider controls. Save and reload a preset in a disposable profile.
- The core suite checks that all 90 existing settings have unique registrations and that old settings and exported presets retain their values.

## 1.8.0 interface audit

The Java suite checks panel geometry at ten widths from 320 to 1280 GUI units, including both sides of the 466-unit breakpoint, for every height from 240 through 1080. It also checks the waypoint list footer, customized counts and nested resets.

For the release candidate, disposable Fabric 1.21.4 worlds passed at 960 x 720 with GUI scales 2 and 3 and at 1398 x 720 with scale 3. Widget bounds and intersections were checked on the screens exercised. Repeat the following on later builds.

- Enter a settings search using Enter. Change a choice, open the value picker and save. Check the profile and customized count. Verify the keybinds tab and both settings pages at narrow sizes.
- Open an empty list. Add a timed waypoint, then test a list with 41 entries including a long name. Scroll, edit on page two and check that Previous is still available after saving.
- Preview a valid and invalid import. Compare the card with Review, Share and the chat preview. Confirm the chat preview requires an explicit save. The release test simulated an incoming chat message locally.
- Adjust a slider, press Escape and reopen to verify the change was discarded. Check Apply, Cancel in Move HUD, color role switching and direct preset selection. Test Cancel from Friends and the settings screen.

The client checks used separate launches for each size. Live resizing, physical keyboard traversal and remote multiplayer were not verified in this run.

## In-game release checks

Use a separate profile with Fabric API, matching game and Java versions and a disposable world. Keep personal profiles and locations outside the repository.

1. Open settings with J. Check the Travel and Keybinds tabs at two GUI scales. Confirm J and Y work, with Toggle HUD, New waypoint and Quick waypoint unbound on fresh installs.
2. Assign a shortcut for Quick waypoint. Press it twice on the same block. Confirm one cyan flag appears under Y. Move and create a second flag. Check that selecting Focus highlights exactly one location after a reload.
3. Put two locations at the same bearing. Test Dim, Priority and Solo. Turn away and check the focused arrow. Hide the target and confirm focus clears.
4. Focus an Overworld marker at X −81, Z 120. Verify the list shows Nether X −11, Z 15. Travel to the Nether. Test the portal projection with and without a local target. Confirm the End has no projection.
5. In a disposable world, set Death history to 3, then test death and respawn. Check the skull coordinates. Keep one marker permanently. Enable proximity cleanup and return to it. Only automatic markers should be removed.
6. On a private test server, confirm player filters, key conflicts and per-server separation. A server may immediately respawn the client, so test that case separately.

## 1.4.1 range hotfix

In a disposable Minecraft 1.21.4 integrated world, two simulated server players were placed 2,332 blocks away without corresponding client entities. The host showed the standing guest with Hide sneaking enabled, both with it disabled and neither with Range set to 512. Repeat on a live hosted session with a real guest to check remote skin rendering, dimension changes and disconnects.

## 1.4.0 verification scope

Two disposable 1.21.4 worlds at GUI scales 2 and 3 exercised a block ping, group editing, visibility, filtering, focus, chat draft opening, import preview, duplicate prevention, settings search and saving friend names. No chat messages were sent. The multiplayer allowlist still needs testing against actual remote players.

For manual checks, import the sample from README twice. The second preview should block saving. Change the dimension and verify the preview refuses to save. Filter the list by icon, hide a match and confirm the correct location changed. Reopen the list after leaving a dimension and confirm that pings have disappeared. Confirm that Friends excludes unknown names and does not reveal invisible or spectator players.

## 1.3.0 verification scope

The local release build passed 15 headless Fabric checks and the core suite. A Minecraft 1.21.4 singleplayer test exercised quick-save logic, the manager, focus, the travel and keybind screens, and a simulated client health drop. The focus screenshot is from that test. Live multiplayer, an actual portal crossing and server-driven respawn remain manual checks.

## 1.5.0 checks

The 1.21.4 test client exercised the editor in disposable singleplayer worlds at GUI scales 2 and 3. It used the legacy profile path with subtitle black enabled, saved a world override, verified the color and scale, then restored global settings. Audio was muted.

- The core suite checks wraparound smoothing, idle opacity, focus and counts at the same bearing, distance scaling, arrival cooldown, invalid icon fallback, preset validation and the sneaking default.
- In a disposable world open J → HUD Studio. Make a world profile, drag scale to 200%, move the bar and check snapping. Set a HEX color, save a style and load it. Save the settings and confirm the override exists. Switch to Global, save and confirm the original values return.
- Test clipboard exchange between clients and reload a pack with a custom flag. Review skin rendering and profile separation on two live servers. Check the arrival sound with game audio enabled.

## 1.5.1 checks

In a disposable client world, add one standard boss event and then two more. Check that the top of the compass follows the last row, then clear the events and verify that the original margin returns. Repeat with HUD scale at 80%, with a large saved margin, and with Boss bar gap set to Off. Core assertions cover frame isolation, clamping, bottom anchors, custom gaps and legacy style import.

## 1.6.0 checks

- Core tests simulate 4, 6, 9 and 36 blocks per second, stops, large jumps and reversals. Verify real flight and boat travel separately.
- Test Ignore, Suggest and Auto-save with the master switch on and off. Check nearby repeats, manual deletion, group assignment and dimension changes.
- Use disposable Xaero and JourneyMap files, including malformed rows and unsupported icons. Compare original bytes and the destination backup. Test real mod exports before relying on an unfamiliar format.

## 1.6.1 polish checks

1. Open a pending suggestion. Save it, preview a local waypoint file, import one item and check the confirmation and resulting list.
2. Use Find to open Lodestones, change the rule, return and cancel. Check the original rule. Open the same rule from Waypoints, save and check the new value.
3. Save a preset twice. Confirm Replace appears before the occupied slot is written. Switch profiles and check that returning restores unsaved edits.
4. Check grouped markers, long coordinates, dragged offsets, and empty input paths. Repeat the UI checks at GUI scales 2 and 3.

## 1.7.1 navigation and sharing

- Look at a bed and stand on it. Neither should add a discovery. Set spawn there, then sleep in the same bed. Expect one suggestion. Repeat with Ignore and Auto-save at new locations.
- With 41 saved locations, check the list at GUI scales 2 and 3 in a 960 × 720 window. Expect 16 and 9 visible rows respectively. Change pages with the wheel and buttons, then edit a marker on page two.

- Queue two different discoveries. Press N while the second prompt is visible. Check that the second location opens. Dismiss it, wait eight seconds and verify N does nothing. Confirm the first remains under Y → Review.
- Rebind Review suggestion, then clear it. Check the prompt and the manual review path in each case.
- Have a friend send a shared waypoint. Check the local button, Back to chat, Save waypoint and Save & focus. Verify ordinary chat links still work. Try another dimension, duplicates, disabled chat links and a client without TrailStripe.
- Focus a location and turn away. Check the beacon and edge arrow. Record a death and verify recovery restores the previous focus inside the selected radius.
- Create a timed waypoint and a permanent waypoint. Reopen the world after the timer expires and check that only the permanent one remains.

## Standard release workflow

Prepare and test each requested version and handle local installation automatically unless the maintainer requests a preview or narrower scope. Before publishing, ask the maintainer for one confirmation covering GitHub, CurseForge and Modrinth for that version. A version-specific request to publish on those platforms is confirmation. Until approved, keep changes local and do not push, tag remotely or change storefronts.

1. Update the version, changelog, documentation, screenshots and tests. Build all adapters and run the automated checks and a clean 1.21.4 smoke test.
2. Push the verified commit and matching version tag. Check GitHub Actions and verify the published JAR against SHA256SUMS.txt and the tested classes.
3. Upload the same verified release to CurseForge and Modrinth. Update descriptions and galleries for visible changes. Verify release metadata, dependencies and moderation state.
4. Back up the previous JAR and install the verified release in the maintainer's 1.21.4 Fabric profile after Minecraft exits. Keep settings and saves intact. Supersede any older queued installation.
5. Record release links, distinguish submissions from approvals and report installation status.
