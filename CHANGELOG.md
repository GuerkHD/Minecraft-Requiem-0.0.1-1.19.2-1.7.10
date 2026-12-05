# Changelog

## 1.3.0-1.7.10 (2026-12-05)

- Guerk armor (Guerkhelm, Guerkharnisch, Guerkbeinschutz, Guerkstiefel): as strong as chainmail, crafted from Guerk
  Ingots like iron armor and repaired with them.

## 1.2.0-1.7.10 (2026-12-04)

- Raw Guerk is now Guerk Dust (Guerkstaub), after its ore dictionary name `dustGuerk`; its ID is `gastrolithicguerk:guerk_dust`. Its
  texture is a dust heap, shaped like the dusts of vanilla, Thermal Foundation and Mekanism.
- Reworded config names and tooltips.
- New texture for the Guerk Block: the drawing of the vanilla gold and diamond blocks in the Guerk Block's colors.

## 1.1.0-1.7.10 (2026-12-04)

- The config can be changed in the main menu: Mods, Gastrolithic Guerk, Config. The ore settings apply to newly generated
  chunks; potion ID and Tinkers' material ID need a restart.
- Immersive Engineering is listed: its Crusher, Arc Furnace and Engineer's Hammer already handle Guerk through the ore
  dictionary.

## 1.0.1-1.7.10 (2026-12-01)

- Tinkers' Construct: the Guerk parts' three effects (Food Leech, Snack, Constipation on hit) became one ability,
  Hungry. Every Guerk part is a 1/3 chance that a hit steals half a shank and that a mined ore restores half a shank.
  Like Tinkers' own abilities, the tooltip only says Hungry.

## 1.0.0-1.7.10 (2026-11-28)

First release for Minecraft 1.7.10 / Forge 10.13.4.1614. It is the Guerk part of the 1.19.2 version 1.0.2; the stands
became their own mod, Minecraft Requiem. Worlds can't be carried over between Minecraft versions, and the items use the
mod ID `gastrolithicguerk` now (earlier 1.7.10 test versions used `minecraftrequiem` and `guerk`).

### New

- Support for Tinkers' Construct, IndustrialCraft 2, Mekanism, Thermal Expansion, Ender IO, Applied Energistics 2,
  Railcraft and Thaumcraft 4 (see the README).
- Food Leech is shown like the vanilla attributes in the tooltip: `+1 Food Leech` below `+5 Attack Damage`.
- A logo in the mod list: the Guerk Ingot.

### Changed because 1.7.10 lacks something

- **Deepslate** doesn't exist, so there is no Deepslate Guerk Ore.
- **Ore generation:** the ore generates in every dimension that has stone (1.19: overworld biomes). Its height range
  was squeezed from the 1.19 world height onto the 1.7.10 one.
- **Raw ores** came in 1.17. Like iron and gold in 1.7.10, Guerk Ore drops itself (no Fortune bonus) and smelts into an
  ingot. Raw Guerk is what ore crushers make out of it: 2 per ore, each smelting into an ingot.
- **Blasting** doesn't exist, only the furnace recipes are left. Item tags became ore dictionary names.
- **Enchanted golden apples** still have their vanilla recipe (8 gold blocks + apple), so the Edible Block of Gold and
  its recipe were dropped.
- **Potion IDs:** Constipation uses the configurable ID 75, because 1.7.10 has no effect registry.
- The config is a Forge `.cfg` file, `config/gastrolithicguerk-common.cfg`.

### Fixed 1.19 bugs

- The ore config values are used. 1.19 always used the defaults.
- Constipation is a harmful effect (1.19 registered it as beneficial, which matters for mods that cure bad effects),
  and it also stops eating cake.
