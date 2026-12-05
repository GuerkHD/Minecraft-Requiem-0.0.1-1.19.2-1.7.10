# Changelog

## 1.2.0-1.19.2 (2026-12-05)

- Guerk armor (Guerkhelm, Guerkharnisch, Guerkbeinschutz, Guerkstiefel): as strong as chainmail, crafted from Guerk
  Ingots like iron armor and repaired with them.

## 1.1.1-1.19.2 (2026-12-05)

- Every stand is an entity type of its own, like Sheer Heart Attack: health bar mods and anything else that names
  entities by type call it by its name instead of "Stand".
- Highway to Hell's ability is a real hit with the held item on its user: the weapon works out its damage itself, as
  with any left click, attack cooldown, crits and wear included. Sweeps and other area damage hit nobody. The hit
  arrives as ordinary damage, so it also works with PvP off, and the arm swings. The HUD shows the held item instead
  of hearts.

## 1.1.0-1.19.2 (2026-12-04)

The fixes from the guide, and everything the 1.7.10 version (1.2.0) added, where 1.19.2 allows it.

### Guerk

- **Guerk Dust** (Guerkstaub), `minecraftrequiem:guerk_dust`, next to Raw Guerk, as is usual in 1.19: the ore drops
  Raw Guerk, ore crushers make Guerk Dust. Both smelt and blast into an ingot and are edible. Tags `forge:dusts/guerk`
  and `forge:raw_materials/guerk`.
- Crusher recipes, each only loaded with its mod, in the format of the mod's own metals:
  - Mekanism: Enrichment Chamber (ore to 2 dust, 3 Raw Guerk to 4 dust), Crusher (ingot to dust)
  - Thermal Expansion: Pulverizer (ore to 2 dust + 20 % gravel, Raw Guerk to 1.25 dust, ingot to dust)
  - Immersive Engineering: Crusher (ore to 2 dust, Raw Guerk to 1 dust + 33 % a second one, ingot to dust)
- Tinkers' Construct: Guerk is a tool material (stone tier, like the Guerk tools) with the trait Hungry, which the
  Guerk parts already had: every Guerk part is a 1/3 chance that a hit steals half a shank and that a mined ore
  restores half a shank. Molten Guerk melts from ore, Raw Guerk, dust, ingots, nuggets and blocks and casts into them.
- Food Leech is shown like the attack damage: `1 Food Leech` in dark green below the attack speed.
- Texture of Deepslate Guerk Ore in the Guerk palette.
- New texture for the Guerk Block: the drawing of the vanilla gold and diamond blocks in the Guerk Block's colors.
- New texture for Gold Infused Obsidian: obsidian with the veins of crying obsidian, in the gold of gilded blackstone.
- New texture for the Edible Block of Gold: the vanilla gold block, its darker half in the Guerk Block's colors.

### Stands

- A HUD instead of chat messages: the summoned stand's head, name and ability cost in the top left corner, grey while
  there isn't enough food, flashing red when the ability fails for that reason. The costs shown are the server's.
  Highway to Hell's cost is the damage its ability deals, shown as hearts, black if it would kill you.
- Getting a stand shows a menacing ゴゴゴ in the stand's color instead of its name in chat. The Stand Remover Arrow
  takes the stand with a sound and 2 hearts of magic damage. Without a stand, the summon key does nothing (it used to
  write "Skill issue." into the chat).
- Every stand is its own entity with its own skin instead of an invisible zombie in dyed leather armor; D4C, Killer
  Queen and Magician's Red have ears, cat ears or a beak, Echoes Act 3 is small. Highway to Hell, invisible before, is
  a purple bulb with four propeller-tipped stalks.
- Stands and Sheer Heart Attack are half transparent, have no name tag, and only players with a stand see them.
  Opacity (client) and visibility (server) can be configured.
- Sheer Heart Attack is its own entity instead of a baby turtle: a small tank with a skull on the front, as in the
  series. It no longer grows up after 20 minutes, isn't hunted by zombies and skeletons and shows no name.
- Highway to Hell's ability deals as much as the tooltip of the held item says, Tinkers' tools and tridents included,
  1 with an empty hand; the attack cooldown no longer matters. It works with PvP off, no longer knocks the user back
  and no longer counts as a hit with the user's own weapon (Food Leech).
- The ability key works at most once a second; the cooldown can be configured.
- Creatures frozen by The World can't attack either: no hits, arrows or fireballs.
- Killer Queen's bombs remember who placed them; only that player keeps them alive and detonates them.
- Green Day's effect shows green particles.
- `/stand give <player> <stand|random>` and `/stand remove <player>` for operators.
- Names as in the series: Echoes Act 3, 3 Freeze, Green Day Mold.

### Config

- `minecraftrequiem-common.toml`: ability costs and cooldown, Killer Queen's block damage, stand visibility.
  `minecraftrequiem-client.toml`: stand opacity. The server config and the unused ore values are gone; the ore vein
  is data (`data/minecraftrequiem/worldgen`).
- Config screen in the mod list: Mods, Minecraft Requiem, Config.
- Changes to the config file while a world runs reach the players right away, the HUD's costs included.

### Build

- The jar is called `minecraftrequiem-1.1.0-1.19.2.jar`; it used to be `minecraftrequien-...`.
