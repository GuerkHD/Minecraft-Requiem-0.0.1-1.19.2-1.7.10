# Minecraft Requiem (combined, Minecraft 1.7.10)

This mod adds two things.

1. A new ore which ties in to the food system, by being edible, making other things edible and introducing tools
   related to hunger and food.
2. The possibility to obtain and use a small selection of stand abilities from the popular animanga series
   JoJo's Bizarre Adventure.

These both tie in together, because the stands use food and hunger as their main resource for their abilities.
The new ore and its corresponding items help with that.

I created this mod as a fun little add-on to a modpack I'm going to play with friends and to start learning modding
in general. Don't take it too seriously.

**Minecraft 1.7.10 · Forge 10.13.4.1614 · version 1.3.0.** A port of the 1.19.2 version 1.0.2.

## Which version to use

The two parts are also released as separate mods, and those are the recommended download:

- [Gastrolithic Guerk](https://github.com/GuerkHD/Minecraft-Requiem-1.7.10-Port/tree/claude/gastrolithic-guerk-1.7.10): the ore, its food, tools, armor and support for other mods
- [Minecraft Requiem](https://github.com/GuerkHD/Minecraft-Requiem-1.7.10-Port/tree/claude/minecraft-requiem-1.7.10): the stands

This branch has both in one jar, like the 1.19 mod, with the same content and fixes as the separate mods
(Gastrolithic Guerk 1.3.0, Minecraft Requiem 1.2.1). Their READMEs explain the content; [CHANGELOG.md](CHANGELOG.md) lists what changed compared to 1.19.2.

Don't mix the two: put either `minecraftrequiem-combined-1.3.0-1.7.10.jar` or both separate jars into the `mods`
folder of every client and of the server. The item IDs differ (`minecraftrequiem:guerk_ingot` here,
`gastrolithicguerk:guerk_ingot` in Gastrolithic Guerk), so a world keeps its Guerk items only with the version it was
started with.

## Configuration

Everything is in `config/minecraftrequiem-common.cfg`, also in the main menu under Mods, Minecraft Requiem, Config:
stand costs and the cooldown of the ability key, Killer Queen's block damage, how stands are shown, the potion IDs
(70-76), Guerk Ore spawn and the Tinkers' Construct material ID (218).

## Building

```
./gradlew build
```

The jar ends up in `build/libs/` (the `-dev` jar is for development only). The build uses
[RetroFuturaGradle](https://github.com/GTNewHorizons/RetroFuturaGradle) and downloads a Java 8 JDK by itself if needed.
`./gradlew runClient` starts a development client. `tools/guerk_palette.py` checks the Guerk textures against the
ingot's five colors and generates Molten Guerk, `tools/stand_textures.py` draws the stands and Sheer Heart Attack (both need Pillow).
