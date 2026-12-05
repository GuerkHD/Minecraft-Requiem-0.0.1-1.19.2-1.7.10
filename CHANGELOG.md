# Changelog

## 1.2.1-1.7.10 (2026-12-05)

- Every stand is an entity type of its own, like Sheer Heart Attack: health bar mods and anything else that names
  entities by type call it by its name instead of "Stand".
- Highway to Hell's ability is a real hit with the held item on its user: the weapon works out its damage itself, as
  with any left click, so every weapon counts (Tinkers' Construct, Draconic Evolution, GregTech, ...), crits and wear
  included. Area damage hits nobody. The hit arrives as ordinary damage, so it also works with PvP off, and the arm
  swings. The HUD shows the held item instead of hearts.

## 1.2.0-1.7.10 (2026-12-04)

- Highway to Hell's ability also works with PvP off and no longer counts as a hit with the user's own weapon, which
  could cost half a shank with a Guerk tool (Food Leech, Hungry). Every weapon counts, Tinkers' tools included, with
  the attack damage of its tooltip + 1; before, only swords and tools did and Tinkers' tools dealt 1.
- Reworded names and config tooltips. Green Day's effect is now Green Day Mold, C-Moon's Reversed Gravity; in German,
  Gold Infused Obsidian is now Golddurchsetzter Obsidian.
- New texture for Gold Infused Obsidian: obsidian with the veins of crying obsidian, in the gold of gilded blackstone.

## 1.1.0-1.7.10 (2026-12-04)

- The ability key works at most once a second; the cooldown can be configured. During it, the key does nothing.
- Creatures frozen by The World can't attack either: no hits, arrows or fireballs. Before, they only stood still.
- Killer Queen's bombs remember who placed them. Only that player keeps them alive and can detonate them; before,
  every Killer Queen user detonated every bomb within 50 blocks.
- The config can be changed in the main menu: Mods, Minecraft Requiem, Config. Potion IDs need a restart.

## 1.0.1-1.7.10 (2026-12-01)

- The creative tab shows the Requiem Arrow Tip instead of the Stand Arrow.
- The stand name in the HUD is no longer bold, like vanilla HUD text.
- `/stand give <player> <stand|random>` and `/stand remove <player>` for operators. They sound like the arrows,
  but removing doesn't hurt, and give replaces a stand the player already has.

## 1.0.0-1.7.10 (2026-11-28)

First release for Minecraft 1.7.10 / Forge 10.13.4.1614. It is the stand part of the 1.19.2 version 1.0.2; the Guerk
ore became its own mod, Gastrolithic Guerk. Worlds can't be carried over between Minecraft versions.

### New

- A HUD instead of chat messages: the summoned stand's head, name and ability cost in the top left corner, grey while
  there isn't enough food, flashing red when the ability fails for that reason. The costs shown are the server's.
  Highway to Hell's cost is the damage its ability deals, shown as hearts, black if it would kill you.
- Getting a stand shows a menacing ゴゴゴ in the stand's color. The Stand Remover Arrow takes the stand with a sound and
  2 hearts of magic damage. Without a stand, the summon key does nothing (1.19 wrote "Skill issue." into the chat).
- Stands and Sheer Heart Attack are half transparent, have no name tag, and only players with a stand see them.
  Transparency and visibility can be configured. In 1.19 Sheer Heart Attack showed its name and everyone saw it.
- Every stand has its own skin instead of dyed leather armor; D4C, Killer Queen and Magician's Red have ears, cat ears
  or a beak. Highway to Hell, invisible in 1.19, is a purple bulb with four propeller-tipped stalks, as in the series.
- The Stand Remover Arrow can be crafted: Requiem Arrow + milk bucket. It is used up when it removes a stand,
  otherwise one Requiem Arrow and one Remover Arrow would mean endless free rerolls.
- Green Day's effect shows green particles.
- Thaumcraft 4: the arrows, arrow tips and Gold Infused Obsidian have aspects, so they can be scanned and turned
  into essentia. Stand users can scan stands and Sheer Heart Attack.

### Changed because 1.7.10 lacks something

- **Stands** are their own entity. 1.19 used invisible zombies without AI, which 1.7.10 can't do. They aren't saved
  with the world; the stand is summoned again after joining, respawning or changing dimension.
- **Levitation** (C-Moon) came in 1.9, so the mod brings its own, including the exception from the
  "kicked for floating too long" check.
- **Glowing** (Highway to Hell's target) came in 1.9; the target is marked with purple particles instead.
- **Turtles** don't exist, so Sheer Heart Attack has its own model: a small blue-green tank with a white skull on the
  front and an orange-brown knob on the back.
- **Sounds:** the warden's emerge sound (D4C) became the nether portal, the beacon (Weather Report) became thunder.
- **Potion IDs** are configurable (70-74 and 76), because 1.7.10 has no effect registry.
- **Fire resistant items** don't exist, so the arrows can burn in lava.
- **Experience:** the Stand Arrow still takes the XP of 30 levels, which is 825 points in 1.7.10 (1395 in 1.19).
- **Attack cooldown** came in 1.9, so Highway to Hell with an empty hand always deals 1 damage.
- The config is a Forge `.cfg` file, `config/minecraftrequiem-common.cfg`. The empty client config is gone.

### Fixed 1.19 bugs

- Dying no longer takes the stand away. 1.19 meant to copy it to the respawned player, but the copy never happened.
- Magician's Red's fire resistance lasts as long as the stand is out. In 1.19 it ran out after 30 minutes, and milk
  or dying removed it.
- The arrows are handled by the server. In 1.19 the client sent a packet, and the server trusted it without checking
  whether the player held an arrow at all.
- The Stand Arrow's XP is taken on the server; 1.19 only took it on the client, so it came back after relogging.
  It only kills players without a stand, as the commented out 1.19 code intended.
- All stand data is synced with one packet instead of five.
- Killer Queen: when the bombed target dies, despawns or gets out of range, a new bomb can be placed right away.
  In 1.19 the bomb stayed marked as placed until it was detonated into nothing, which cost food.
  Losing the stand also defuses its bombs; in 1.19 they and Sheer Heart Attack stayed forever.
- Time Stop (The World) holds entities in place. 1.19 only reset them to where they currently were and cleared their
  speed, so mobs following a path kept sliding along it slowly.
- King Crimson's time skip lands 1.5 blocks behind the attacker even if it looks down. In 1.19 the distance shrank with
  the attacker's view angle, down to landing inside it.
- Green Day only ends its own poison when going back up (1.19 removed any poison), and going deeper makes the poison
  stronger right away instead of after the weaker one ran out.
- Stand names are spelled as in the series: Magician's Red, Echoes Act 3, Highway to Hell and the effect 3 Freeze
  (1.19: Magicians Red, Echos Act 3, Highway To Hell, Three Freeze).
- Highway to Hell ignores stands and Sheer Heart Attack. In 1.19 another player's stand or Sheer Heart Attack, both
  invulnerable, could be the closest entity and swallow the damage.
