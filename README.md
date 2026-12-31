<h1 align="center">Hotbar Cat</h1>

<p align="center">
  <img src="https://img.shields.io/badge/Minecraft-26.2-62B47A?style=for-the-badge">
  <img src="https://img.shields.io/badge/Fabric-client--side-DBB18C?style=for-the-badge">
  <img src="https://img.shields.io/github/v/release/milka161/hotbar-cat?style=for-the-badge&color=8b5cf6&label=release">
  <img src="https://img.shields.io/github/license/milka161/hotbar-cat?style=for-the-badge&color=blue">
</p>

A small pixel cat that lives on your hotbar. For Minecraft 26.2 (Fabric).

It is client side only. The server does not need the mod, and nobody else sees your cat.

<p align="center">
  <img src="docs/demo.gif" width="90%" alt="The cat walks to a fish, jumps when the player gets hurt and falls asleep at night">
</p>

## Install

1. Install [Fabric Loader](https://fabricmc.net/use/) and [Fabric API](https://modrinth.com/mod/fabric-api) for Minecraft 26.2.
2. Put the jar from the [latest release](../../releases/latest) into your `mods` folder.

## What it does

- Sits on top of your bars, blinks and moves its tail.
- Walks over to a fish in your hotbar when you hold one, and begs for it. It never eats it.
- Jumps up and hisses when you get hurt.
- Looks worried at 3 hearts or less.
- Yawns and goes to sleep when night comes and nothing has happened for a while.

## Coats

`gray`, `black`, `tuxedo`, `orange`, `white`, `brown` and `cream`

![The seven coats](docs/coats.png)

## Commands

| Command | What it does |
| --- | --- |
| `/hotbarcat coat <coat>` | Change the coat |
| `/hotbarcat hide` and `/hotbarcat show` | Send the cat away and call it back |
| `/hotbarcat sounds` | Switch the cat's sounds on and off |

There is also a key to hide the cat. It has no default, set one in the controls menu.

## Build

Needs Java 25 and Gradle 9.6.

```
gradle build
```

`python tools/playtest.py main bars coats` plays the test scenes in the real game. `python tools/playtest.py film` followed by `python tools/film.py` makes the GIF.

## License

MIT
