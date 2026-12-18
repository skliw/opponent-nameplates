# Opponent Nameplates

Customizable health bars over the NPCs you fight, yourself and your party, drawn in the game world.

## Features

- **NPC nameplates** over the NPCs you're fighting, NPCs coming for you, your target only, NPCs that have been hit,
  or all attackable NPCs. Optional "only show for" / "never show for" lists (names, NPC IDs, `*` wildcards or
  `/regex/`), show on hover, hide at full HP.
- **HP**: exact for the boss on the game's boss bar; else the game's overhead health bar with RuneLite's known max
  HP. Where the max isn't known (raids), a percentage.
- **Deaths**: a dying NPC's nameplate fades out, hides at once, or stays at 0%.
- **Player nameplates**: your own, with exact HP (always, in combat, or below full HP), and other players' or only
  your RuneLite party's. Where players can be attacked, only party members get one.
- **Hide the game's HP bars** so they don't show twice, keeping the game's bar on NPCs and players without a nameplate.
- **Breakpoints**: marks at set percentages per NPC.
- **Side panel styling**: themes, shape, colours, border, text placement picker, fonts, size, anchor (game's HP bar,
  above head, middle of body, feet), offset, auto size, stacking on shared tiles, keeping clear of overhead icons,
  and a separate position and size for player nameplates.

Which NPCs get a nameplate is set in RuneLite's settings; how they look is set in the side panel.
Turn off **Show side panel** to remove its sidebar icon once they look how you want.

## Not included

- Nothing shows who an NPC is attacking, and bosses are never tracked as attacking you (plugin hub rules).
