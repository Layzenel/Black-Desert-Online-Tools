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
- **"Optional skills"** — below the cell editing: skills the tracker always shows, apart from the steps (protection, buffs,
  dodges — what you use as the fight goes), in the order you set. To add a skill, right-click it in the list on the left
  or drag it into the optional skills row. The "+" button opens a search by name or activation keys.
  Use "Start input" to record a keyboard and mouse combination. Drag to reorder, or use the corner cross or right-click to remove a skill. A ready skill has a
  gold frame, one on cooldown shows seconds. Optional cells of older combos move here on their own.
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
While the game is in the foreground, the tracker counts skills only from incoming game packets through Windows PktMon.
The tracker displays “Initializing…” while it identifies your character. Skill prompts appear as soon as the character is confirmed.
If PktMon is unavailable or the skill is unconfirmed, the tracker cannot count the step automatically.

- The app processes packets locally without saving them.
- The tracker locks your character’s Actor ID and ignores skills from other actors. It identifies your actor again after a reconnect or a detected character change.
- Check `Documents\Black Desert\BDO Tools\comboAssist\watch.log` to see whether the tracker is waiting for data or actor confirmation and whether it recognizes the message format. If the format appears incompatible, the tracker pauses automatic step confirmation.
- Maintainers can use the [capture analysis tool](packetProtocol.en.md) to develop protocol profiles.

**Tracker hints**

- **"Next"** — "Now" and the next two skills, with the character's keys; if a step is on cooldown —
  "In N s" and "While you wait" with a filler;
- **"Focus"** — a large icon of the current step with its keys under it, the next two beside it, a progress bar
  below; step changes are animated;
- optional skills: under the tracker in rows of 7 in "Next", on the left in at most two rows in "Focus";
- the step note, if there is one, is shown under the tracker;
- if you used a skill out of order or another fork branch, the hint continues from it; if a chain broke, it shows how to get back in;
- if you press no combo, filler or optional skills for longer than "Combo reset" (a slider in the overlay menu, "Combo" tab;
  5 s by default, not counting cooldown waits), the combo starts over.

A separate window can show the **combo layout** — the whole combo with the current step marked, vertical or
horizontal. Skill activation keys on the layout are turned on in the overlay menu, "Combo" tab → "Combo layout"; the combo preview on hover uses the same orientation.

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
