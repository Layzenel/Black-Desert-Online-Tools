[← BDO Tools](../README.en.md) · [Русский](comboAssist.md) · **English**

# Combo Assist

Your own combo for a class and an in-game hint showing which skill to press next.

The tool is in the Windows app only; the website does not have it. For the in-game hint, see [Overlay](overlay.en.md).

## Editor

In training, click each step to advance through your combo. Under "Activation", select or record a key combination to display as a hint for that step.

Dropdown lists have a pinned search field that receives focus when opened. Class selection uses this search inside the list.
Removing a Black Spirit's Rage combo requires confirmation.

- On the left — "Choose class" and "Saved combos". A combo belongs to a class and fits all of its characters. The pencil in the "Saved combos" field makes the open combo name editable, the check mark or Enter applies and saves it right away; clicking the field opens the list: combos are grouped by class (collapsed at first), combos and whole classes are reordered by dragging.
- A combo without a name is not saved: the "Combo name" window asks for it. The "Discard changes" button in the toolbar drops all unsaved edits.
- The buttons above the editor and Ctrl+Z / Ctrl+Y (Ctrl+Shift+Z) undo and redo combo edits; a dragged cell moves
  under the others, and a blue pointer at a cell edge shows where it will go; deleting a combo asks for confirmation. At the bottom of the menu — "How the tracker works" and removing the rage combo.
- "Skills" — the class skills with search (by name or keys: "shift lmb") and the "Succession" or "Awakening" stances; for Seraph —
  "Sacramentum" (without "Purga:" skills), "Purgatum" (without "Sacra:" skills).
- **Black Spirit Rage combo** — above the combo, switch between "Regular combo" and "Under Black Spirit Rage"
  ("Add Black Spirit Rage combo" if there is none yet; Seraph gets one right away); on the Rage tab, "Copy the normal
  combo" copies the steps, fillers and optional skills so you only change the differences. When the three Black Spirit Rage
  buffs appear in the buff list with a 59-second timer, the tracker follows the Rage combo for one minute on
  a black-and-red panel with fire, then goes back to the regular combo. The tracker has to see the Rage start: if the
  app was opened mid-Rage, it waits for the next one. The timer is read in the Russian game client.
- The keyboard button in the skill search ("Search by keys") records a key combination, for example Shift + F, and finds skills with those keys.
- A skill from the list can be dragged onto the combo canvas.
- Select a cell and left-click a skill in the list on the left. A new step appears, and "Can follow" above the list
  suggests follow-up skills and marks chains.
- Drag an icon to an edge of another cell: the left or right edge puts the skill before or after it, the top or
  bottom edge makes it a new fork branch above or below. A blue line shows where it goes.
  Drop a branch cell to the left or right of itself to take it out of the fork; a two-branch fork closes. Right-click a cell for "Delete cell", "Insert left",
  "Insert right".
- **"Chain"** — the skill is pressed right after the previous one, or the chain breaks.
- **"Note"** — your own text for a step ("while jumping", "3 hits"): the tracker shows it when this step is next.
- **Forks** — "Make a fork" and "+ branch": several ways to continue. The hint picks one by cooldowns, and when
  branches are ready at about the same time it takes them in turn: 1.1, then 1.2, then 1.3.
- The sidebar tooltip aligns with the top of the skill list. In the optional skill and filler pickers, it opens to the left of the window, aligned with the title bar.
  Long descriptions scroll. On the canvas, the tooltip opens next to the skill icon.
- **"Fillers"** are suggested while the next step is on cooldown. To add a filler, Shift-click a skill in the list
  on the left or drag it into the filler row. The "+" button opens a search by name or activation keys.
- **"Optional skills"** are below the cell editor. Add as many situational skills as you need, such as protection, buffs,
  and dodges. To add a skill, right-click it in the list on the left
  or drag it into the optional skills row. The "+" button opens a search by name or activation keys.
  Use "Start input" to record a keyboard and mouse combination. Drag to reorder, or use the corner cross or right-click to remove a skill.
  Optional cells of older combos move here on their own.
- The editor warns about empty cells and about a chain continuation without its starter. Saving removes empty cells.

## Overlay settings

The in-game layout supports separate switches for protection and crowd control icons. Hovering over a skill in the layout opens its details. Skill cards have a frame inside the app and no frame over the game.

"Tracker settings" mode (Windows app only) lets you pick the tracker style and see it right away; below it are the
combo layout and its orientation. Clicking an icon in the layout "uses" the skill, so you can see how the hint will
behave in game.

## Import and export

- "Export combo" — a `.json` file named after the combo, to share with other players.
- "Import combos" — add combos from such files.

## In game

Run BDO Tools **as administrator**, select a combo and turn on its overlay.
In the overlay menu, "Combo" defaults to "Skill history". The app remembers your choice and tracks skills while the game is in the foreground.

Switching to "Skill history" closes the PktMon session before screen reading starts. "Hide combo" and turning off the overlay stop tracking. Showing the combo again starts the selected source.

**"Skill history"** reads icons in the history and detects when cooldown slots start cooling down. If the game has not saved the history position, select its area manually on this tab. The manual area lasts until the app restarts.

For a skill absent from both history and slots, turn off "Visible in history or on a slot" in the editor. The tracker uses keyboard and mouse events through Raw Input, the hotbar layout and resource consumption for costly skills. Input can be less accurate. The screen mode writes `history.log` next to `watch.log`.

**"Packet capture"** uses Windows PktMon. For Striker, the tracker selects among three formats. If it is waiting for character confirmation, move or use a skill. If PktMon is unavailable, you can switch to skill history manually.

- The app processes packets locally without saving them.
- The tracker locks your character’s Actor ID and ignores skills from other actors. It identifies your actor again after a reconnect or a detected character change.
- Check `Documents\Black Desert\BDO Tools\comboAssist\watch.log` to see whether the tracker is waiting for data or actor confirmation and whether it recognizes the message format. If the format appears incompatible, the tracker pauses automatic step confirmation.
- Maintainers can use the [capture analysis tool](packetProtocol.en.md) to develop protocol profiles.

**Tracker hints**

- **"Command"** shows the current skill and its keys.
- **"Ribbon"** shows the current skill and the upcoming combo steps.
- Turning off "Show skill name" narrows the tracker and hides the "Start with" and "Now" prompts.
- Hover over a style to preview it below or above its button. "Command" is narrower than "Ribbon". At a given style
  and scale, the width stays fixed as steps change. Activation keys appear on a single line.
- Between chains, the tracker waits for the next valid combo step even if you use another skill. Any available fork
  branch is valid. If another skill breaks a chain, the tracker shows how to continue the combo.
- If you use no skills for longer than "Combo reset" (a slider in the "Combo" tab of the overlay menu, 5 s by default,
  excluding cooldown waits), the combo starts over.

A separate window can show the **combo layout** — the whole combo with the current step marked, vertical or
horizontal. Skill activation keys on the layout are turned on in the overlay menu, "Combo" tab → "Combo layout"; the combo preview on hover uses the same orientation.

Optional skill cooldowns can appear in a separate movable window or at the bottom of the tracker with "In tracker".
"Keys", "Protection", and "Crowd control" are available in both placements. Hover over an icon to see its skill details.
Orientation applies to the separate window.

The tracker, the layout and the marks over cooldown slots hide while the slots are covered by a game window; marks
disappear only from the covered slots.

The app learns which character you play from the game's journal in its install folder (≈10 s after entering the
world), and without it from the cooldown slots on screen. When the character's class changes, the first combo of that
class opens; a combo picked in the overlay menu stays until the next class change, also for a character with hidden
slots.

Use Windowed Fullscreen. The app never presses keys for you.

> [!NOTE]
> The skill database comes from the open data of [bdolytics.com](https://bdolytics.com), so an internet
> connection is needed.

<details>
<summary>Where combos are kept</summary>

Combos for all accounts are stored in `Documents\Black Desert\BDO Tools\comboAssist\combos.json`.

</details>
