# TrailStripe 1.17.3

TrailStripe supports the 15 stable Fabric versions from 1.21.4 through 26.4.1. Install the matching Fabric API for your game. Use Java 21 for Minecraft 1.21.x and Java 25 for 26.x. Mod Menu is optional.

[Download the latest release · 1.17.3](https://github.com/Halloplayer/TrailStripe/releases/latest) · [Roadmap](ROADMAP.md) · [Changelog](CHANGELOG.md) · [Test guide](TESTING.md) · [Report an issue](https://github.com/Halloplayer/TrailStripe/issues/new)

![A focused village on the compass](docs/focus.png)

## Managing waypoints

Open **Y**, choose a dimension and narrow the list with search or **Filters**. Combine visibility, looted status, type, group and a built-in icon. **Clear all** resets the filters and search. Filters only change this list. To hide looted markers on the compass, enable **J → Waypoints → Hide looted**. It starts off. A focused destination always stays visible.

![Waypoint list filters](docs/waypoint-filters.png)

Choose **Select** and pick individual rows, or **Select all** to include every matching page in this dimension. **Actions** lets you show, hide, mark or clear looted status, change group or recolor the selection. Enter a group name or leave it empty to remove the group. Pick a swatch or type a hex color before **Set color**. Each action saves immediately. Deletion asks for confirmation.

![Bulk actions for selected waypoints](docs/waypoint-actions.png)

**Undo** restores the latest single or bulk deletion in the selected dimension until you disconnect or delete again there. Expired and recreated locations are skipped. Restored destinations do not replace your current focus.

## Try Dev’s Preset

Open **J → HUD Studio → Presets → Dev’s Preset** to apply the developer’s Midnight bar with an orange pointer, 80% scale, 420 width and player-first marker groups. The preset takes effect immediately. The eight saved slots stay yours. Only Appearance, Colors, Position & size and Marker groups change. The screenshots also use a 270-degree view and biome display, which you can adjust separately.

![Dev’s Preset in HUD Studio](docs/presets.png)

[See the compass without focus](docs/compass.png)

## Multiplayer

Open **J → Players → Social & pings**. The status line shows the active connection. Changes save automatically.

- **Share with** controls outbound distant positions, pings and shared waypoints. Everyone is the default. Friends uses the comma-separated usernames above the controls and sends those names to the relay. Team uses the scoreboard. Nobody keeps your outgoing markers local. The server still knows where you are. Other mods and ordinary Minecraft entity tracking are unaffected.
- **Restricted audiences** need TrailStripe 1.14.0 or later on the relay. On older relays a restricted client skips shared marker participation. An older host can still show players using its own world data. Use a trusted server with authenticated usernames. Changing an audience cannot retract coordinates already received.
- **Y → Players** lists other players shown in the server’s tab list, even beyond entity tracking range. Search usernames or nicknames. **Friends** also includes saved names absent from the tab list, labeled **Not listed**. Select **Add friend** or **Remove friend** to change your own list. There is no invitation. Team uses the server’s scoreboard team, which a server operator can manage with the Minecraft team command.
- **Focus** follows one player when their position is available. **Edit** sets a local nickname and marker color. Opening Players from Y saves changes immediately. Edits from **J → Players → Social & pings** also save automatically. You can also enter comma-separated usernames there. The list alone does not provide anyone’s coordinates.
- **Pings** use your local symbol, color and optional sound. Ping sound defaults to **All** for your own and incoming pings. Choose **Received** or **Off** under **J → Players → Social & pings**. Ping lifetime and reach remain in Waypoints. No menu opens and no chat message is sent.
- **Share a group** by opening Y, selecting a named group and choosing Filters → Share group → Copy group. Send the copied text privately. Each group can include up to 128 visible non-death locations from one dimension. The recipient uses Y → Import → Paste group with the matching dimension selected, reviews the list and selects Import group. TrailStripe backs up the current list and skips duplicates. Manual clipboard sharing is independent of the relay.

[Social settings](docs/social.png) · [Players](docs/players.png) · [Group preview](docs/group-transfer.png)

## Smart marker groups

Look toward overlapping players, waypoints or map markers for 300 ms to read their names and distances. Turn away to return to a compact strip. The lead icon stays on its bearing and a focused waypoint comes first. Dots mean more markers are present than fit. The focused entry can show an ETA as you approach.

Open **J → HUD Studio → Marker groups**. Choose **Smart** for automatic expansion, **Strip** for icons only with the usual lead label, or **Off** for the lead marker alone. Set priority, strip size (2–6 icons), delay (0–1,000 ms), aim tolerance (2–12°) and list size (2–8 rows). Changes save as you make them. The list uses the available space above or below the compass.

Both values of the old count-badge setting upgrade to Smart for global and local profiles and old presets. Player filters, hidden waypoints and Solo focus still apply. New presets remember your choices.

[Compact strip](docs/markers-strip.png) · [Expanded group](docs/markers-expanded.png) · [HUD Studio controls](docs/markers-groups.png)

## Added in 1.12.0

- **Draw a waypoint icon.** Open **Y → Edit** or **+ New**, select a symbol, then choose **+ → Edit**. Click squares to change pixels. Preview the design at different sizes and colors. Undo keeps the previous 64 edits. **Save icon** immediately updates all uses of that symbol in this Minecraft instance, even if you later cancel the waypoint. **Reset → Save icon** returns to the resource pack or built-in drawing.
- **Fine-tune the HUD.** In **J → HUD Studio → Position & size → Move HUD**, drag the compass into place and use the four arrows to move one HUD pixel at a time. Releasing the mouse saves the move. Try TrailStripe, Evergreen or Sunset under Appearance.
- **Choose optional shortcuts.** Use **J → Keybinds** to open HUD Studio, toggle biome display, cycle coordinates through Off, XZ and XYZ or toggle focus for waypoints and players. These are unbound until assigned.
- **Use localized controls.** Minecraft’s German and Simplified Chinese settings translate tab names, setting names, common values and shortcut labels. Some dialogs and tooltips still use English. Printable key names continue to follow the Windows keyboard layout.

![Local icon editor with a flag and three color previews](docs/icon-editor.png)

**Browse all 40 icons.** The quick row has nine symbols. Click **+** beside Heart to see Places, Travel, Gear, Nature and Symbols in your waypoint color. Find Tree under **Nature** and Crown under **Symbols**. Hover for names, select a drawing to return to the editor or use **Back** to keep your selection. The same gallery opens from **Default icon** and **Ping icon**.

**Make a new icon.** Choose **+ → Create** in the waypoint editor. Draw on the blank grid or use **Copy selected** to start with a symbol you already like. Name it and choose **Save icon**. Reuse it from **+ → Library**. Back up `config/trailstripe-icons` with your waypoints.

**Share a drawing.** Select your custom icon, open **+ → Library → Copy icon** and send the code to a friend. They can choose **+ → Library → Paste icon**, preview or edit the drawing, and save it under a new name. The code contains only the name and pixels.

Named custom icons also travel with shared waypoints and groups. Review shows the drawing before you save. Matching drawings reuse an existing icon and name conflicts get a numbered suffix. Use 1.17.0 on both clients and the host or relay for direct sharing. Older clients can read the waypoint from pasted text with a Flag fallback. Edits to the 40 built-in symbols stay local. To share one, use **+ → Create → Copy selected**.

## Misc

![The compass header with all four readouts enabled](docs/header.png)

[Misc settings preview](docs/misc.png)

Open **J → Misc** to turn on biome, dimension, chunk coordinates or block coordinates (XZ or XYZ). Biome and dimension sit on the left of the compass header, with coordinates and chunk on the right. Change **Info placement** to **Swapped** to reverse the two sides or **Own row** to keep the details above the heading. The heading stays centered. On narrow bars, details wrap above the ticks to leave room for markers below. New readouts start off and your previous coordinate choice carries over. The biome uses the player’s feet and refreshes four times a second. Chunk coordinates use the Minecraft chunk grid, including west and north of zero.

Misc also contains Idle delay and the switches for hiding the HUD in chat, inventories and other menus.

## Using the menus

Press **J** to edit settings. The line above the tabs identifies the active profile and counts settings that differ from their defaults on the current tab. **Reset tab** also restores its nested options. Orange text marks customized values, including ones saved earlier.

- Settings save immediately. Dragging saves on mouse release. Use **Apply HEX** for a typed color.
- **Back** and **Done** return to the previous menu. Custom icon drawings, waypoint edits and saving a style to a preset slot still require confirmation.
- **Y** opens your waypoint list. Saving a waypoint, accepting a discovery and changing discovery rules from this list take effect immediately. Closing settings leaves those changes intact.

## Navigate to a waypoint

Press **Y** and choose **Focus** beside a location. Under **J → Waypoints → Navigation**, choose how to highlight the active player or waypoint. **Target beacon** shows an icon and **Screen arrows** point toward targets outside your view. Both are on by default. These overlays show through terrain and use your configured field of view, so zoom can shift the marker.

**Death history** in Travel keeps five deaths per dimension by default. Turn on **Death compass** in Navigation to switch focus to your latest death automatically. Choose **Unfocus** to stop. Use **Y → Last death** for manual guidance when a visible death is saved.

In the editor, **Expires** defaults to Never. Click it for a list of durations or step through them with the arrows. Keep timer preserves the original deadline. Timed waypoints use real time, including time away from the game.

## Travel and discovery

Press **Y → Review → Discovery settings**. Discovery starts off. Turn it on and choose a rule independently for beds, portals, lodestones, bells, spawners and each structure type. Changes here save immediately to the active profile. Changes in **J → Waypoints → Discovery settings** save the same way. Use the mouse wheel or arrow buttons to browse rules or the search bar in **J** to jump directly to a rule such as Village.

| Rule | Result |
| --- | --- |
| Ignore | Skip this category. |
| Suggest | Queue a location under Y → Review. Choose Save waypoint, Save & Hide or Dismiss. Save & Hide keeps the location off the compass until you select Show. This is the default rule. |
| Auto-save | Add it directly to the Discovered group. The compass keeps its current focus. |

![Discovery controls](docs/discovery.png)

**Merge within** defaults to 5 blocks along each axis and ranges from 0 to 32. A saved waypoint within that distance blocks portal and structure suggestions and automatic saves even when renamed or hidden. An omitted Y matches any height. Death markers do not count. Up to 64 suggestions and the last 256 observations are kept in memory per dimension until you disconnect. Changing dimensions retains pending discoveries and dismissals. Saved waypoints remain.

Beds are suggested or saved only after you sleep in one or Minecraft confirms that using it set your spawn. Servers that suppress the standard spawn confirmation may require sleeping. Aim at a bell, lodestone, portal or spawner to mark it. A bell gets its own waypoint because players can place one anywhere.

**Visited structures** works in singleplayer, hosted worlds and on dedicated servers. For guests, both the guest and the host or server need TrailStripe 1.17.3 or later. Set **Discovery** and **Visited structures** to On and choose **Suggest** or **Auto-save** for the structure. Each guest opts in independently. The server checks its own record of that player's position and sends the structure type and center only to the visitor. No player tracking, chat messages or sharing permissions are needed.

Your feet must enter a generated piece such as a room or path. Walking above buried ruins or through a gap between pieces does not count. Both your chunk and the structure's starting chunk must already be loaded. A center can be underground or inside a wall. Use it as a navigation reference.

| Area | Individual rules |
| --- | --- |
| Overworld | Village, Pillager Outpost, Woodland Mansion, Igloo, Desert Temple, Jungle Temple, Swamp Hut, Trail Ruins, Ruined Portal, Abandoned Camp (26.3+) |
| Underground | Trial Chambers, Ancient City, Mineshaft, Stronghold |
| Coast and ocean | Ocean Monument, Shipwreck, Ocean Ruins, Buried Treasure |
| Nether and End | Nether Fortress, Bastion Remnant, Nether Fossil, End City |

**Map destinations** starts off, including on upgrade. Turn it on to allow suggestions and automatic saves from maps before visiting. Ordinary map icons on the compass are independent. This option also works on servers without TrailStripe. It uses markers from your configured map source, including village, mansion, monument, trial chamber, jungle temple, swamp hut and red X treasure markers. Map and visit detections share the rule for that structure type. Check the map in its home dimension.

**Travel ETA** is on by default under J → Waypoints. Focus a waypoint or player with Y. The label shows estimated time from recent closing speed when it fits. The estimate clears when you stop or move away and resets after a large jump, a target change or a dimension change. It cannot predict detours.

## Review suggestions

When a suggestion appears in the upper left, press **N** within eight seconds to review that location. The shortcut follows the newest suggestion. If the prompt disappears, open **Y → Review** for the queue. Rebind or clear **Review latest waypoint** under **J → Keybinds**.

The Review button counts pending locations across all dimensions of the current world. Each card identifies its dimension. Save and Save & Hide write to that dimension even while you are elsewhere. The main waypoint list still browses one dimension at a time. Edit the name in Review before saving. The preview also shows the icon, color and coordinates. Choosing Save waypoint or Dismiss advances the queue. A confirmation beneath the preview names the location you just handled.

![Waypoint review](docs/review.png)

## Preview a waypoint file

Use **Y → Review → Import files**. Paste the local path of a Xaero waypoint text file, a JourneyMap waypoint JSON file or a folder of those files. Preview reads the immediate folder only. Check the marker, coordinates, color and dimension before you choose Import one. Skip moves to the next entry when there are several. The selected dimension must match. A duplicate with the same name and coordinates cannot be imported twice. Unknown icons use a flag. Each import creates a separate .bak copy of the destination list next to the waypoint file.

Xaero text uses waypoint rows with indexed colors. Keep files in the original dim%0, dim%-1 or dim%1 folders where possible. If the dimension is assumed from the current world, the preview warns you. JourneyMap uses one waypoint per JSON file with RGB channels and a dimension or dimensions field. Multi-dimension entries can be imported separately in each matching dimension. Review compatibility against the [waypoint format examples](https://www.planetminecraft.com/blog/how-to-convert-voxelmap-waypoints-to-xaero-s-minimap-waypoints/).

Each preview accepts up to 512 files, 1 MiB per file, 4 MiB total and 1,024 waypoint rows. Unsupported records may be skipped. No source file is modified.

## Boss and raid bars

Open **J → General → Boss bar gap**. The default gap is 4 GUI pixels. Choose 0 for no extra space, up to 32 for more room, or Off to disable movement.

With a top anchor, the compass uses the lower of its saved position and the bottom of the last visible boss bar plus the gap. It accounts for HUD scale and stays within the screen. A bar disappearing immediately frees its space. Bottom anchors and the saved margin stay unchanged. This works with Minecraft’s standard raid, boss and server bars. Mods that replace that renderer may bypass detection.

![Raid, Wither and Ender Dragon bars above TrailStripe](docs/boss-bars.png)

## HUD Studio

Open **J → HUD Studio** to customize the bar. If you used the old Style tab, your settings and preset slots carry over. Find also opens individual Studio controls.

| Section | Controls |
| --- | --- |
| [Appearance](docs/appearance.png) | Bar theme, background, panel opacity, text shadows, label panels and idle opacity. Subtitle black uses Minecraft’s subtitle opacity. |
| [Colors](docs/colors.png) | Choose a role and a swatch, or enter a six-digit HEX color. Apply HEX validates and saves the typed color. Reset follows the theme again. |
| [Position & size](docs/sliders.png) | Adjust HUD scale from 50% to 200%, width, anchor, margin, alignment and horizontal offset. Use [Move HUD](docs/move.png) to drag the full-size bar. |
| [Presets](docs/presets.png) | Save and load styles or share visual settings through the clipboard. |

Each change saves automatically. Choose **Back to Studio** when finished.

![HUD Studio in Minecraft](docs/studio.png)

**Profiles** start global. In a world, click **Profile** to make a local copy for this save or server across all dimensions. The profile name appears above the settings tabs. Switching back to Global immediately restores global settings and removes the local override. Profile files use opaque names in config/trailstripe-profiles. Keybinds stay global. On Windows, printable key labels in TrailStripe follow the active keyboard layout. Switching layouts keeps the same physical shortcuts. Waypoint lists keep their own world and dimension storage.

**Presets** use eight local slots under config/trailstripe-presets. Click Slot to choose a number directly or use the arrows. Save style writes to an empty slot immediately. For an occupied slot, choose Replace to confirm. Load style and Import clipboard apply and save the style immediately. Export to clipboard copies the visual style only. Friends, keybinds, locations, server addresses and player visibility filters stay private.

| Where | What to adjust |
| --- | --- |
| Compass | Smoothing follows the shortest turn across north. Idle delay in Misc starts a half-second fade when you stop moving and turning. Smoothing starts at 50 ms and idle delay starts off. |
| Appearance | Idle opacity sets the remaining visibility. During a fade, simple colored symbols replace skin and map textures. |
| General | Icon size sets the upper size. Boss bar gap keeps the compass clear of raid bars. |
| HUD Studio → Marker groups | Adjust how overlapping icons appear and how long to look before names and distances open. |
| Maps | Shrink by sets the distance at which markers reach Far size. This affects all ordinary markers. Waypoint pixel art keeps at least nine pixels. |
| Travel | Choose Flash, Sound or Both on entering the focused waypoint radius. Leave and re-enter after the cooldown to trigger again. |

**Resource packs** can replace each waypoint symbol with a 9 by 9 monochrome design. Put nine rows of nine characters in a file such as `assets/trailstripe/icons/flag.txt`. A # draws a colored pixel and a dot leaves it empty. Use the lowercase English icon name as the filename, for example `boat.txt` or `crown.txt`. Open Studio after a pack reload to refresh the previews. Missing or invalid symbols use built-in art.

## Player visibility

**J → Players → Range** defaults to **No Limit**. Reset restores this value. Older Loaded settings migrate automatically and existing numeric limits are preserved. The host of an integrated world can track participating guests who share with them in the same dimension beyond normal entity range.

**Share markers** is on by default. When you host, TrailStripe sends the names, UUIDs, positions, team colors, team relationship and sneaking state of participating players to other participating guests in that dimension twice per second. Turn it off on the host to stop the relay for everyone. Turn it off as a guest to stop sending your participation flag and receiving distant markers. The host still knows the positions of all players. Ordinary nearby player tracking is unchanged.

Install 1.10.1 or later on the host and each participating guest. Invisible players, spectators and dead players are excluded from broadcasts. Friends, Range and Hide sneaking filter what you see locally. They do not control what other players receive. Without a compatible relay, only normally tracked players are available to remote clients.

**Dedicated Fabric servers.** Install the matching TrailStripe JAR (1.15.0 or later for direct waypoint sharing) and matching Fabric API on the server to relay player positions, pings and shared waypoints. Clients can join without TrailStripe. Installing the relay permits participants to see each other anywhere in the same dimension, including beyond normal tracking distance. Tell players before enabling it. Share markers defaults to On, including on compatible older clients. Leave the JAR off the server if this would interfere with your server rules. The compass and local waypoints work without it.

**Hide sneaking** defaults to **Off**. Turn it on to hide crouching players. Saved preferences are preserved. Invisible players and spectators stay hidden. Friends, marker priority, off-screen behavior and Max players still apply.

## Organizing and sharing

**Organize locations with Y.** In the editor, enter a group name or use the arrows to cycle between Bases, Farms, Villages, Portals and existing custom groups. Use **All groups** to cycle filters. With a group selected, open **Filters**. **Hide group** or **Show group** changes visibility for all members, including those outside the search results. Hiding a focused location clears its focus.

Click **Mark Looted** beside **Focus** or **Unfocus** in the waypoint list. Visible looted names turn muted blue-gray and their original icons gain a small minus badge. Hidden names stay gray. The button reads **Looted**. Click it again to clear the status. Both changes save immediately. Search for **looted** to find these locations. Old names ending in (Looted) convert automatically.

Type a name, group, icon or coordinate to filter as you type. Clear the field to see all results. **Priority** puts the focused waypoint first, followed by visible and then hidden waypoints. Within each group, the nearest entries come first. Newer entries win distance ties. Click to cycle through **Nearest**, **Newest** and **Priority**. The dimension button switches the list you edit. Create, import, edit, hide, focus, share or delete locations without traveling. Choosing a player, waypoint or death replaces the previous focus across dimensions. Remote entries omit direct distance. Nearest uses the 8:1 coordinate conversion between the Overworld and Nether. Other dimensions use your current coordinates.

The list adapts to your GUI scale. Scroll over the rows to change pages, or click **Previous** and **Next**. On narrow screens, hover over **Focus** or **Share** to read the full name, coordinates and group.

![Managing waypoints in the Overworld](docs/manager.png)

**Send a waypoint.** Open **Y → Share → Send waypoint**. Choose **Everyone**, **Friends** or **Send** beside one online player. Search by username or nickname. Each send stays within your saved **Share with** audience and reaches eligible recipients in your current dimension without using chat. The waypoint itself can be in another vanilla dimension. Enable **Share markers** on the sender and integrated host. Choosing recipients requires a 1.17.3+ sender and host or dedicated relay. Recipients can use 1.15.0 or later. Older compatible relays only offer your saved audience.

**Dismiss a discovery permanently.** In Review, check **Never suggest this location again** and click **Dismiss**. TrailStripe remembers that discovery type in this world and dimension using the current **Merge within** distance. This also prevents automatic saves there. Leaving the box unchecked dismisses the current suggestion. Saving a waypoint never creates an exclusion.

**Receive waypoints** defaults to On under **J → Waypoints**. Press **N** within eight seconds of a share or open **Y → Review** later. Check the sender, name, dimension, coordinates, color and icon, then choose **Save waypoint**, **Save & Hide** or **Dismiss**. Discovery can stay off. TrailStripe stores up to 64 pending shares per world or server across reconnects. A sender cannot change or revoke your saved copy.

![A received waypoint in the review inbox](docs/inbox.png)

**Toggle focus** keeps your existing shortcut. Assign it under **J → Keybinds** if unbound. For a group, line up the compass pointer with the icon you want. A short underline shows which player or waypoint will receive focus. Press the shortcut to focus it without moving it within the group. Outside grouped icons, an eligible player under the crosshair takes priority. Otherwise aim within 10 degrees of a player or waypoint on the compass. The closest direction wins, with distance breaking ties. Press again on the same target to unfocus. When aiming at neither, press to clear focus or, if already clear, restore the last available target from this session.

**Share a location.** Choose **Share** and review the coordinates. **Copy** puts a readable message on the clipboard. **Chat draft** opens Minecraft chat. Only press Enter if everyone in that chat should see the coordinates. No group, world name or server address is included.

Example message

    [TS1] minecraft:overworld | -16, 62, 250 | #FF5454 | Heart | Red Tower

**Receive a location.** TrailStripe adds a local **[Open waypoint]** button below recognized chat messages by default. Click it to check the name, coordinates, dimension, icon and color. Choose **Save waypoint** to keep your current focus, **Save & focus** to start navigating, or **Back to chat** to leave without saving. The location must match your dimension. Players without the mod see the original message. Turn off **Chat links** under Navigation to hide new buttons.

![Shared waypoint preview](docs/shared.png)

**Import a location.** Open **Y → Import**, paste the message, press Enter or click **Preview**, then choose **Save waypoint**, **Save & Hide** or **Dismiss**. A tilde means the height was omitted. The name, icon, coordinates and color transfer. The location is saved in this world only. An existing name at the same coordinates blocks a duplicate. Select **Edit** to move an imported marker into a group or delete it.

![A waypoint ready for review](docs/import.png)

**Ping a block.** Assign Temporary ping in **J → Keybinds** and aim at a block. The key places a temporary marker immediately. It never opens a menu or sends a chat message. In hosted worlds and on compatible dedicated servers, clients running 1.10.6 or later send the target block through the TrailStripe ping channel to other participating players in your dimension. The host and recipients need support for ping_v1 and **J → Players → Share markers** enabled. Turn off Share markers to keep pings local and stop sharing player positions. Shared pings are limited to two per second.

Without a compatible relay, pings stay local. Players on 1.10.4 or 1.10.5 can still send public messages from their own clients until they update. The separate waypoint sharing screen still lets you draft a chat message manually.

Up to eight pings can be active. A repeated ping refreshes its timer. They expire after 15 seconds by default and clear on dimension change or disconnect. Change lifetime (5–120 seconds) under **J → Waypoints**. Pings and quick waypoints target the first block under the crosshair in loaded terrain. Aiming at empty sky creates nothing. For pings beyond the old reach limit, update the sender and host or dedicated relay to 1.15.1 or later. This tab also controls saved marker visibility, labels, range, arrival hiding and the default icon. Arrival hiding preserves the saved location.

**Choose friends.** Open **J → Players → Social & pings**. Enter comma-separated Minecraft usernames, press Enter or Back, then set Players to Friends. Matching ignores case. Choosing Friends as your outgoing audience sends your list to the relay. Visibility, range and sneaking rules still apply. Reset tab on Players clears the list when saved.

**Search settings.** Type a keyword in the top-left search field in J. Pick a result to open its tab. A chevron marks the matching option.

![Navigation settings](docs/navigation.png)


## Travel

- Press **Y** and select **Focus**. A gold outline marks the active target. Choose **Unfocus** to end navigation. The list shows the estimated X/Z in the paired dimension. The compass keeps your target’s icon and shows its dimension. A bearing is available between the Overworld and Nether.
- In **J → Waypoints → Navigation**, choose Dim, Priority or Solo and adjust Focus distance. In **J → Travel**, configure Dimension guide and Death history. Enable Clear deaths within only if you want automatic removal. This uses distance, not item pickup. Save a death marker with Keep permanently to protect it.
- Press **J → Keybinds** and assign **Quick waypoint** to save the block under your crosshair as a cyan marker. **New waypoint** opens the full editor. Key changes save immediately. On narrow displays the tab is labeled Keys.
- Death markers use the position observed by the client when it detects death. A server that respawns players instantly may skip this state. Portal targets assume standard Overworld and Nether scaling. Actual portal links can vary.


## Saved waypoints

Press Y and select + New to add a waypoint. The editor starts with the block you occupy. Give it a name and enter X and Z as whole numbers. Keep Y for elevation and three-dimensional distance or clear it for horizontal distance. Choose an icon and a swatch, or type a six-digit RGB color. Select Add waypoint to save. The Use current button fills all three coordinates again.

Press Y to open the waypoint manager, or use the Manage button in J settings while in a world. You can hide, show, edit, or delete each location. Deleting takes two clicks. Waypoints work independently of inventory maps. Choose **HUD Studio → Marker groups → Priority → Waypoints** to give saved marks priority. Off screen controls edge arrows. Label rows defaults to 3. Choose 0 to hide ordinary labels or 1–10 to stack them. Smart groups expand when you aim at any displayed icon.

Waypoints are local to the profile in config/trailstripe-waypoints. Each singleplayer save folder or multiplayer server address and dimension has its own file. Renaming a save folder or changing the address can select a different list. Back up this directory before transferring profiles. Waypoints stay local unless you choose to share them.

## Controls and display

Press J for settings. Toggle HUD, New waypoint, Quick waypoint and Temporary ping are unbound by default. Open Keybinds to change all eleven shortcuts. Select an action and press a key or mouse button. Esc cancels capture, and Clear unbinds the action. An asterisk warns of shared shortcuts. Changes update Minecraft Controls immediately. Use the left and right arrows to cycle through choices. Hover over an arrow to preview its value. Click the middle label to choose directly from a list showing the current and default values. Reset restores the default. Settings save automatically. Done and Escape close the screen.

![General settings](docs/layout.png)

![Choose a HUD scale directly](docs/picker.png)

Maps > Map source defaults to Inventory. It scans the main 36 slots and the offhand every five ticks. Hotbar includes offhand, Held covers both hands, and Off leaves the tooltip setting independent. Only destinations with coordinates on the map item can be tracked. Container contents, hand-drawn markings and player dots rendered only on the map are outside that data. Map center needs the map scale, which may require holding a new map once. Map coordinates are interpreted in the current dimension. Repeated copies of the same destination share one marker.

Player visibility offers All, Friends or Off. Older Team and Others filters migrate to All. The sharing audience and marker color preferences are preserved. The preview uses a listed player when available and a labeled placeholder otherwise. The full HUD follows Minecraft's Hide GUI control.

Narrow windows split longer tabs into two pages. General always fits on one page.

Existing Wayfinder HUD profiles keep using config/wayfinder-hud.json and config/wayfinder-waypoints if those paths exist and their TrailStripe equivalents do not. Replace the old JAR when installing TrailStripe.

## Downloads and automated builds

Download the 1.17.3 Fabric JAR from the [latest release](https://github.com/Halloplayer/TrailStripe/releases/latest). The source ZIP is for development. SHA256SUMS.txt lists checksums for both downloads and the release notes.

[Build and release](https://github.com/Halloplayer/TrailStripe/actions/workflows/build.yml) runs on pushes to main, pull requests to main and manual runs. Successful runs keep a downloadable TrailStripe artifact for 14 days.

To publish a release, update the version in resources/fabric.mod.json and add a matching heading at the top of CHANGELOG.md. Commit and push the changes, then push a new vMAJOR.MINOR.PATCH tag at the tested commit. Only a tag push publishes a release. The workflow checks the version, tests the JAR and verifies the downloads before publishing.

## Building

Use JDK 25 with java and javac on PATH, curl and Python 3.11 or newer. Run python rebuild.py from the extracted directory. The script downloads the pinned build dependencies from Mojang, Fabric and TerraformersMC, verifies their SHA-256 hashes, prepares the 1.21.x intermediary clients, then compiles all adapters and packs the JAR. Allow about 2 GB for the local cache. No game code or dependency JARs are bundled with the source. Start with a fresh cache when changing dependencies or removing classes.

The shared renderer and settings live in src/Dial.java and src/Settings.java. Edit src/Client.java.in to change the game integration. gen.py emits matching Java source for each release. The common entrypoint selects just the current version. LegacyPlugin enables a compatibility hook only for the local Map Locator 1.2.0+mc1.21.4.local1 build. The tests folder contains the renderer and settings test, runnable with Java assertions enabled and the compiled core and Gson on the classpath.

## License

TrailStripe by Halloplayer is licensed under [Creative Commons Attribution-NonCommercial-ShareAlike 4.0 International](LICENSE) (CC BY-NC-SA 4.0).

You can share TrailStripe in free, noncommercial modpacks and publish noncommercial forks. Credit Halloplayer, link to [TrailStripe](https://github.com/Halloplayer/TrailStripe) and the [license](https://creativecommons.org/licenses/by-nc-sa/4.0/), and indicate any changes. Share adaptations under the same or a compatible license. Third-party materials retain their own licenses.
