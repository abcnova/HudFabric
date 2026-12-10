# HudFabric 1.1.0 — Community Research and Product Plan

Status: initial research baseline; implementation and verification are tracked in `verification/1.1.0-development-status.md`.

## Product direction

Make HudFabric feel like a new, cohesive client-side HUD studio while preserving the familiar Minecraft type, quick access, and every 1.0.9 capability. The redesign is a visual system change, not a removal of modules or saved settings.

## What the community evidence supports

This is a qualitative sample, not a representative survey or vote count.

- **Control beats forced behavior.** In the Reddit discussion about dynamic HUDs, players disagreed about hiding full health/armor: some liked the cleaner screen, while others wanted those values always visible and asked for per-element choice and a delay. Smart Hide must therefore be opt-in per widget, offer Always visible, and expose its trigger/delay clearly. Sources: [r/MinecraftMod discussion](https://www.reddit.com/r/MinecraftMod/comments/1qlptdl/minecrafts_hud_is_too_static_my_mod_tries_to_fix/) and [r/feedthebeast discussion](https://www.reddit.com/r/feedthebeast/comments/1qlpudb/i_made_a_mod_to_make_minecrafts_hud_less_static/).
- **HUD staples are well established.** Lunar documents freely positioned/resized widgets, configurable WASD/LMB/RMB/Space, optional CPS, fade delay, colors, sizing, and armor durability. Dawn lists direction, speed, armor, inventory/item/totem counts, effects and other status widgets. Sources: [Lunar Keystrokes](https://www.lunarclient.com/news/lunar-clients-keystrokes-mod-explained), [Lunar PvP HUD modules](https://www.lunarclient.com/news/lunar-client-mods-for-the-best-pvp-experience), [Dawn modules](https://dawn.gg/community).
- **Editor recovery and layout portability recur in current mods.** HUD Designer offers live preview, per-element/full reset and import/export plans; Better Huds lists snapping, widget cards and profile import/export; HUD Mover lists safe bounds, alignment guides, undo/redo and overlap detection. These are useful precedents, not proof that every player wants every control. Sources: [HUD Designer](https://modrinth.com/mod/hud-designer), [Better Huds](https://modrinth.com/mod/better-huds), [HUD Mover](https://modrinth.com/mod/hud-mover).
- **Profiles solve repeated setup work.** PowerHUD and Better HUD Widgets document named layouts for switching between play styles. HudFabric already has settings codes and local profiles, so 1.1.0 should extend those rather than create a competing share format. Sources: [PowerHUD](https://modrinth.com/mod/powerhud), [Better HUD Widgets](https://modrinth.com/mod/hud-better-widgets).

## New visual identity: HudFabric Studio

### Screen composition

- Full-screen studio with a narrow left navigation rail: **Canvas**, **Modules**, **Profiles**, **Appearance**, **Import / Export**.
- A large central preview canvas shows the actual HUD over a dimmed Minecraft scene. A toggle switches between preview and the real live game background.
- A right inspector shows settings for the selected widget. Module list uses compact cards with icon, name, on/off state, and a short preview; selecting one opens its controls in the inspector.
- Persistent top bar shows HudFabric identity, active profile, unsaved-change state, undo/redo, and Save / Close actions.
- Responsive layout collapses the inspector into a drawer and the rail into icons for narrow windows. No mandatory scroll until content exceeds the available viewport.

### Visual language

- Keep Minecraft's readable pixel font for labels and values, but use smooth, restrained panel geometry and spacing so the UI reads as a modern studio rather than a vanilla settings page.
- Deep ink/navy surfaces, layered translucent panels where supported, one electric aqua primary accent, and a violet secondary accent for selection/focus. Semantic success/warning/danger colors are reserved for status feedback.
- Rounded panels and buttons use consistent radii; focus, hover, pressed, disabled, and selected states must remain distinct without relying on color alone.
- Short 100–160 ms ease-out transitions for navigation, panel reveal, selection, and save confirmation. No looping animation in idle screens; respect reduced-motion/accessibility option and avoid adding work to HUD render loops.
- Tooltips explain advanced options. Long translated labels wrap or use a tooltip; controls never overlap, clip, or become unreachable.

## 1.1.0 feature scope

### A. Editor foundation

- New Studio screen and cohesive controls across Canvas, module settings, color picker, and share/import pages.
- Live placement preview, snapping to screen edges/center and optional grid, visible safe bounds, overlap warning, and undo/redo for layout edits.
- Preserve the current quick drag interaction. Add explicit Save, Cancel, and Reset recovery; never silently discard edits.
- Test GUI scales 1–4, narrow and wide aspect ratios, window resize, and EN/DE/FR/ES text lengths.

### B. Profiles and local JSON

- Named profiles with create, duplicate, rename, select, delete, and reset actions. Keep existing share codes working.
- JSON import/export under `config/hudfabric/exports/`; include supported module settings, appearance, positions, and scales only.
- Strict schema/version validation, bounds clamping, unknown-field tolerance, preview-before-apply, and clear success/error feedback. A malformed file must leave the active config unchanged.
- Exports must omit server addresses, server-specific profile keys, usernames, machine paths, and other local identifiers. Profile sharing is manual by default; automatic server switching, if later added, must be opt-in and never export server identity.
- One-time 1.0.9 migration must preserve existing widget positions, colors, keybinds, note-board content, and toggles; migration must be idempotent.

### C. Modules and quality-of-life

- CPS + Keystrokes: WASD, Space, LMB/RMB, independent key/click visibility, optional left/right CPS, pressed/fade animation, colors and sizing.
- Direction/compass and movement speed, either standalone or optionally embedded in Coordinates / Biome.
- Smart Hide per module with explicit conditions, configurable delay, and Always visible mode. Default existing visibility must remain unchanged after migration.
- Improve potion/effect rows with readable duration, configurable ordering, and optional hide-when-empty.
- Note Board: reliable wrapping, cursor hit testing, keyboard navigation, scrolling, save/load, and scaling. Retain its wood/cork identity and make text remain inside its bounds.
- Preserve all existing 1.0.9 modules and behaviors, including scoreboard formatting, armor presentation/resource-pack behavior, counters, crosshair, block outline, note board, share codes, pause-menu editor access, and reset controls.

### D. Performance, compatibility, accessibility

- Cache display-ready values on the client tick; avoid repeated allocations, sorting, localization formatting, and resource lookup inside render callbacks.
- Keep rendering client-only and avoid changing network/server behavior.
- Add a simple global hide-HudFabric-HUD keybind and a reduced-motion option if they fit the existing controls model without key conflicts.
- Ensure focus navigation, clear narration labels, sufficient contrast, and no information encoded only by color.

## Delivery gates

1. Implement foundations and config model without dropping any 1.0.9 settings.
2. Port the same interaction and visual rules to all 17 supported version projects; account for GUI API differences without changing the design contract.
3. Compile and run targeted tests per version family, then verify every supported artifact. Exercise migration, import rejection/acceptance, reset, profile switching, keybind persistence, and all new widgets.
4. In client runs, inspect at GUI scales 1–4 and multiple window sizes; verify no text/control overlap, off-screen widgets, render-loop errors, or changed defaults.
5. Only mark 1.1.0 release-ready when every gate has evidence recorded in its build report. Keep 1.0.9 release artifacts intact.

## Deferred unless implementation proves safe

- Automatic profile switching by server: privacy and surprise behavior need careful opt-in design.
- Shulker/container previews, reach/combat metrics, and other gameplay-adjacent widgets: they expand scope and compatibility risk beyond the core HUD studio update.

## Research refresh — 2026-11-18

Lunar's official changelog now lists a Mouse Tracker and click-count-only Keystrokes option; its September 2026 recap lists effect-duration bars. NoRisk advertises 20+ HUD modules but does not publish an exhaustive public list. Recent community mod examples mention shulker previews, numeric ping, effect timers, low-fire positioning, and death coordinates. Treat these as product examples and individual feedback, not evidence of a majority preference. HudFabric now has configurable per-module quick-toggle keys; next low-risk experiments are effect-duration bars and low-fire positioning. Review key-layout animation, per-key positions, and Smart Hide refinements after the visual editor pass.

Sources: [Lunar Changelog](https://www.lunarclient.com/changelog), [Lunar September 2026 recap](https://www.lunarclient.com/news/lunar-client-monthly-recap-september-2026), [NoRisk Client](https://www.norisk.gg/), [Vantage community feature example](https://www.reddit.com/r/feedthebeast/comments/1wutdsp/vantage_configurable_armor_hud_shulker_previews/).