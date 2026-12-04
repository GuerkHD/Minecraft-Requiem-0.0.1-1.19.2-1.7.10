# Minecraft Requiem

Obtain and use a small selection of stands from the popular animanga series JoJo's Bizarre Adventure.
The stands use food and hunger as their main resource for their abilities.

I created this mod as a fun little add-on to a modpack I'm going to play with friends and to start learning modding
in general. Don't take it too seriously.

**Minecraft 1.7.10 · Forge 10.13.4.1614 · version 1.1.0.** A port of the 1.19.2 version 1.0.2; what changed is in
[CHANGELOG.md](CHANGELOG.md).

## Installation

Put `minecraftrequiem-1.1.0-1.7.10.jar` into the `mods` folder of every client and of the server.
The companion mod [Gastrolithic Guerk](https://github.com/GuerkHD/Minecraft-Requiem-1.7.10-Port/tree/claude/gastrolithic-guerk-1.7.10),
an edible ore that helps keeping the food bar up, is optional. Each mod works without the other.
With Thaumcraft 4, the mod's items and block have aspects, and stand users can scan stands.

## Getting a stand

| Item | Recipe | Use |
| --- | --- | --- |
| Gold Infused Obsidian | obsidian surrounded by 8 gold ingots | only for the arrow tips |
| Stand Arrow Tip | a nether star surrounded by Gold Infused Obsidian, top corners empty | |
| Requiem Arrow Tip | like the Stand Arrow Tip, with an enchanted golden apple at the bottom center | |
| Stand Arrow | tip, stick and feather in a column | right click: a random stand for the XP of 30 levels. Below level 30 it kills you. |
| Requiem Arrow | tip, stick and feather in a column | right click: a random stand, no level needed |
| Stand Remover Arrow | Requiem Arrow + milk bucket | right click: removes your stand (2 hearts of magic damage), used up |

The arrows only work for players without a stand. Dying doesn't take the stand away.

Operators can also use `/stand give <player> <stand|random>` (e.g. `the_world`, `king_crimson`; replaces the
current stand) and `/stand remove <player>`.

## Controls

- **G** summons and unsummons the stand, **V** uses its ability. Both can be changed under Controls, Minecraft Requiem.
- While the stand is out, the top left corner shows its head, its name and what the ability costs, as hunger shanks.
  They turn grey while you can't afford it and flash red when the ability fails for lack of food. Highway to Hell
  costs health instead: its hearts show the damage V deals, black if it would kill you.
- Stands and Sheer Heart Attack are half transparent, have no name tag and, like in the series, are only visible to
  players who have a stand themselves.

## Stands

| Stand | Ability | Food |
| --- | --- | --- |
| The World | teleports you up to 20 blocks where you look and stops time within 10 blocks for a second: frozen creatures can neither move nor attack | 6 |
| D4C | outside the overworld and with 17 food: back to the overworld spawn. Otherwise a random teleport like a chorus fruit. | 17 / 6 |
| Magician's Red | shoots a fireball; fire resistance while the stand is out | 5 |
| C-Moon | everything within 15 blocks floats up for 2 seconds | 7 |
| Weather Report | starts a thunderstorm; during one, strikes lightning where you look | 6 |
| Echoes Act 3 | passive: every hit you land pins the target down (3 Freeze) | 12 per hit |
| Highway to Hell | V hurts you (1 damage, with a weapon or tool its attack damage + 1); any damage you take also hits the closest creature within 20 blocks, which is marked with purple particles | health |
| Killer Queen | your next hit turns the target into a bomb, V detonates it. Sneak + V places Sheer Heart Attack, which V detonates as well. Only you can detonate your bombs. | 7 |
| King Crimson | Epitaph for 5 seconds: the next hit is skipped and you land behind the attacker, with Strength II | 9 |
| Green Day | players within 15 blocks are poisoned whenever they go below their current height, the deeper the stronger; monsters are poisoned | 12 |

Food counts half shanks, so 6 is 3 shanks. In creative mode abilities are free. V works at most once a second.

## Configuration

`config/minecraftrequiem-common.cfg`, also in the main menu under Mods, Minecraft Requiem, Config:

- `stand_ability_costs`: the food costs above and the cooldown of V (20 ticks = 1 second).
- `killer_queen_bombs`: whether the explosions break blocks.
- `stands`: `onlyStandUsersSeeStands` is a server setting and sent to every client; `standOpacity` is up to each client (1.0 = solid).
- `potion_ids`: the effect IDs 70-74 and 76. Only change them if another mod uses the same ones; client and server must match.

## Building

```
./gradlew build
```

The jar ends up in `build/libs/` (the `-dev` jar is for development only). The build uses
[RetroFuturaGradle](https://github.com/GTNewHorizons/RetroFuturaGradle) and downloads a Java 8 JDK by itself if needed.
`./gradlew runClient` starts a development client. The textures of the stands and Sheer Heart Attack come from
`tools/stand_textures.py` (needs Pillow).
