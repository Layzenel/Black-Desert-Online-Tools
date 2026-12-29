[← BDO Tools](../README.en.md) · [Русский](overlay.md) · **English**

# Overlay

BDO Tools windows on top of the game: the combo tracker and layout, skill details over cooldown slots, the ping and FPS,
an offer to edit a new screenshot.
Windows app only.

- The overlay shows only while the game is in front. Use Windowed Fullscreen.
- Clicks on the combo hint and skill details go through to the game, and overlay windows never take focus.
- The overlay reads screen resolution from `GameOption.txt`, and element positions and UI scale from `gamevariable.xml`.
- The overlay reads the screen and cursor position. In "Combo", choose PktMon packet capture or skill history with keyboard and mouse input. The app never presses keys for you.

## Button and menu

The BDO Tools icon on top of the game opens the "BDO Tools overlay" menu. The icon can be dragged, and its place
is remembered.
Right-click the icon to turn the overlay on or off: when it is off, the icon is faded and overlay windows are hidden,
but the icon stays. A shield inside the icon instead of the diamond means the game is running as administrator.
The shield in the app's top bar shows whether it runs as administrator. These rights enable PktMon, input from an elevated game, exact ping and the FPS counter.
Any overlay window (tracker, layout, ping) can be dragged with the left mouse button, and its place is remembered.
While the game hides the cursor (combat mode), the button and windows pass clicks to the game.

Drag menu tabs to reorder them; the order is saved.

**"Display"**

- "Skill tooltip over a slot" — the skill's name, effects and description next
  to the slot in game.
- "Skill protection on slots" — shields in the top-right corner of the icon: yellow — Super
  Armor, blue — Forward Guard, red — Invincible. Protection against monsters only (PvE) is not shown.
  Shields are shown only in combat mode, while the game hides the cursor: with the cursor, game windows are open and may cover the slots.
  Tooltips disappear from slots covered by a game window (skills, settings, hidden UI), each slot on its own;
  when all are covered, the tracker and the layout hide too.
- "Crowd controls on slots" — crowd control icons (stun, knockdown and so on) at the
  bottom of the icon, as in game. Crowd controls against monsters only are not shown; they hide together with the shields.

**"Settings"**

- "Background style" — "Dark" restores the earlier dark tooltip-style backdrop and appears first; "Neutral" keeps the game's graphite backdrop; "Theme" tints the tracker, combo layout and info panel backgrounds and borders using the selected window theme. The choice is saved between launches.
- "Show grid" and "Grid step (game UI units)" (10, 25 or 50) and a "Grid opacity" slider (20 to 100 %) — a grid over the game screen to line windows up, measured from the crosshair (the screen center). It assumes the game is fullscreen or windowed fullscreen on the primary monitor; resolution comes from `GameOption.txt`, and UI scale from `gamevariable.xml`.

**"Combo"** — saved combos: "Show combo" (the schema of the combo under the cursor appears next to the menu), "Hide
combo" (game watching stops too) and "Edit combo" (opens the app). In the right half of the screen the menu opens to
the left, and overlay windows stay inside the screen.
Combos are grouped by class (classes without combos are hidden). The menu lets you pick any combo, even one that does not fit the character's class, and combos can be reordered by dragging.
How to build a combo — [Combo Assist](comboAssist.en.md).

- Under "Tracker", choose "Command" or "Ribbon". Hover over either button to see a preview below or above it.
- The "Packet capture" tab shows PktMon status. The "Skill history" tab shows history visibility and lets you select the capture area. The app remembers your choice.
- Optional skill cooldowns can appear in a separate window or at the bottom of the tracker. Combo layout and cooldown options appear when the corresponding panel is enabled. Hover over a switch for help.
- Under "Combo layout", enable the layout and the indicators you want, then choose "Horizontal" or "Vertical". This orientation also applies to the combo preview on hover.
- Skill protection and crowd controls on the layout can be enabled separately from cooldown slot icons. Hover over a skill in the actual layout to see its details.
- "Overlay size" (20 to 100 %) and "Overlay opacity" — for the tracker and the layout.

**"Info"** — "Show game ping", "Show FPS", "Show time" (the PC time), "Show day/night cycle" (current and upcoming phases with 🌞 for day and 🌚 for night and an HH:MM:SS countdown based on the Moscow time schedule), "Info panel size" (20 to 100 %) and "Info panel opacity".

The panel supports a vertical layout with centered values. Each metric has a separate overlay window option next to its switch; separate windows can be moved independently from the shared panel.

## Ping

Latency to the game server in milliseconds, as in Windows Resource Monitor. The server is looked up again when you
change channel or reconnect.

> [!IMPORTANT]
> After a loading screen the game reconnects, and Windows lets only an administrator turn on latency tracking for
> the new connection. Without it the ping shows "— ms" — run BDO Tools as administrator.

## FPS

How many frames per second the game puts on screen — to the right of the ping, in the same window. The app counts
frames by Windows system events about frame output, like Xbox Game Bar, and does not touch the game.

The panel shows the number of frames over the last second.

> [!IMPORTANT]
> Windows shares these events with administrators only, so "Show FPS" can be turned on only when BDO Tools runs as
> administrator. Without the rights the switch is unavailable.

## New screenshot

When you take a screenshot in the game, "New screenshot" appears on the right over the game for 8 seconds: "Edit" opens
it in the [Screenshot Editor](screenshotEditor.en.md), "Copy" puts it on the clipboard, "Crop" lets you select a part
and put it on the clipboard. The buttons can be clicked while the cursor is shown.
To turn it off — "Offer to edit screenshots" in the overlay menu's "Settings" tab.

## Tray

When you close the window, the app asks: "Minimize to tray" or "Close". In the tray it keeps running and the
overlay stays on top of the game. Click the tray icon to open the window.
