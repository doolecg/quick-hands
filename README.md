<p align="center">
  <img src="docs/images/hero.jpg" alt="Quick Hands: fill and empty a wall of furnaces in one drag">
</p>

<p align="center">
  <b>Fill and empty a whole wall of furnaces and chests without opening one.</b><br>
  Drag an item over the blocks and it is shared out evenly. Look at a chest, press a key, and it is empty.
</p>

<p align="center">
  <img src="https://img.shields.io/badge/Minecraft-26.4.1-55aaff?style=flat-square&labelColor=171619" alt="Minecraft 26.4.1">
  <img src="https://img.shields.io/badge/Fabric-yes-ffaa33?style=flat-square&labelColor=171619" alt="Fabric: yes">
  <img src="https://img.shields.io/badge/NeoForge-yes-ffaa33?style=flat-square&labelColor=171619" alt="NeoForge: yes">
  <img src="https://img.shields.io/badge/licence-all%20rights%20reserved-969ca6?style=flat-square&labelColor=171619" alt="Licence: all rights reserved">
</p>

<p align="center">
  <a href="https://discord.gg/2vVK69Byt2">Discord</a> ·
  <a href="#quick-start">Quick start</a> ·
  <a href="#features">Features</a> ·
  <a href="#good-to-know">Good to know</a> ·
  <a href="#settings">Settings</a> ·
  <a href="#versions">Versions</a> ·
  <a href="#modpacks-and-servers">Modpacks and servers</a> ·
  <a href="#build-from-source">Build from source</a>
</p>

---

Loading twenty furnaces by hand means opening twenty screens. Quick Hands frees the mouse while you stand in front of them, so you can drag over the blocks themselves.

## Quick start

1. Hold some ore and press `V`. The view stands still and you get a cursor.
2. Hold the left button and drag over the furnaces. Let go, and the ore is shared among them.
3. When they are done, look at one and press `G` to take everything out. Hold `G` and look around to empty them all.

## Features

### Fill a wall in one drag

Press `V` and drag with the left button. Each block shows the share it will get, and the items go in when you let go.

<img src="docs/images/fill.gif" alt="Ore dragged over fifteen furnaces" width="100%">

### Take out what is done

Drag with the right button. Finished items and their experience come to you.

<img src="docs/images/collect.gif" alt="Iron collected from fifteen furnaces" width="100%">

### Look and press a key

No cursor needed: `G` takes everything out of the block you look at and `H` puts things in. Hold the key and look around to do it to every block you pass.

<img src="docs/images/keys.gif" alt="Barrels and furnaces emptied by looking at them" width="100%">

### Buttons on every block

Rest the cursor on a block to take or put just one part: output, input or fuel. Hold a button and drag to do the same to more blocks.

<img src="docs/images/buttons.gif" alt="The output of every furnace taken with one button" width="100%">

### Every stack you carry

All stacks of the item are used, from the hotbar and the inventory, not only the one in your hand.

<img src="docs/images/stacks.gif" alt="Fifteen stacks of coal shared among fifteen furnaces" width="100%">

### Longer than your reach

Hold the button and walk along the wall. Blocks you leave behind stay picked.

<img src="docs/images/walk.gif" alt="A drag along thirty furnaces while walking" width="100%">

### Chests and other storage

Works with chests, barrels, shulker boxes, hoppers and machines from other mods.

<img src="docs/images/storage.gif" alt="Iron shared among five barrels" width="100%">

### All the controls

| | |
| --- | --- |
| `V` | Mouse mode on and off. A small mouse beside the hotbar shows that it is on. |
| Left-drag | Shares the item in your hand among the blocks. |
| Right-drag | Takes finished items out of furnaces and machines. |
| `G` | Takes everything out of the block you look at. Hold it for more blocks. |
| `H` | Puts things into the block you look at. Hold it for more blocks. |
| `Esc` or right button | Cancels a left-drag before anything moves. |
| Sneak while letting go | A log goes in as an ingredient, for charcoal, and not as fuel. |
| Sneak with `H` | Empties your hotbar into storage as well. |

## Good to know

- Ten items over four furnaces gives 3, 3, 2 and 2. The extra ones go to the blocks you picked first.
- What a block has no room for goes to the others. What fits nowhere stays with you.
- When your inventory is full, a right-drag drops the rest on the ground. The buttons and `G` leave it in the block.
- `H` and **Put all** give furnaces what they can smelt and coal, charcoal, coal blocks, blaze rods or dried kelp blocks as fuel. Other things that burn go in only from your hand, so your planks are safe.
- `H` and **Put all** fill storage with your inventory and the item in your hand. The rest of the hotbar stays, unless you sneak.
- A right-drag never empties chests and other storage. The buttons and `G` do.
- For a machine from another mod the rules are those of its own screen. An item goes only where you could put it by hand. Which machines work: [FTB Evolution 2](docs/modded-blocks/ftb-evolution-2.md).
- With [Lootr](https://www.curseforge.com/minecraft/mc-mods/lootr), **Take all** gives you your own loot. Nothing can be put into those chests, because it would be lost when the loot is renewed.
- Your normal reach applies. A block that is too far away, or that cannot take what you hold, has a grey outline.

## Settings

Open Quick Hands in the list of mods and press Config. On Fabric that needs Mod Menu. The three keys can be changed there too, or in the controls under Quick Hands.

You can also edit `config/quickhands.json` and restart the game. A file the mod cannot read is left alone and the defaults are used. If you then save from the settings screen, the old file is kept as `quickhands.json.broken`.

| Option | Default | What it does |
| --- | --- | --- |
| `enabled` | `true` | Master switch. On a server it switches the mod off for everyone. |
| `leaveAfterDrag` | `true` | Letting go after a drag leaves mouse mode. |
| `buttons` | `true` | The take and put buttons beside a block. |
| `keyHints` | `true` | The keys under the crosshair when you look at a block they work on. |
| `sound` | `true` | The tick for each block. |
| `numbers` | `true` | The numbers on the blocks. |
| `outlines` | `true` | The outlines in mouse mode. |

## Versions

| Minecraft | Fabric | NeoForge | Java | Branch |
| --- | --- | --- | --- | --- |
| 26.4.1 | Yes | Yes | 25 | [`main`](https://github.com/doolecg/quick-hands/tree/main) |
| 26.3 | Yes | Yes | 25 | [`port/26.3`](https://github.com/doolecg/quick-hands/tree/port/26.3) |
| 26.2 | Yes | Yes | 25 | [`port/26.2`](https://github.com/doolecg/quick-hands/tree/port/26.2) |
| 26.1.2 | Yes | Yes | 25 | [`port/26.1.2`](https://github.com/doolecg/quick-hands/tree/port/26.1.2) |
| 1.21.1 | Yes | Yes | 21 | [`port/1.21.1`](https://github.com/doolecg/quick-hands/tree/port/1.21.1) |

Every version has the same features. This branch is for 26.4.1.

Fabric needs loader 0.18.4 or newer and Fabric API.

## Modpacks and servers

You may put the unmodified mod in any modpack.

The mod has to be on the server as well as on your client. In singleplayer there is nothing else to do. You can join servers without it, and players without it can join yours.

Locked chests, spawn protection and claims are respected: a block a player may not right-click is skipped. A mod that checks the owner only when its own menu opens cannot be noticed that way. Put such blocks in the block tag `quickhands:ignored` and Quick Hands leaves them alone:

    data/quickhands/tags/block/ignored.json
    { "values": ["othermod:private_machine"] }

The item tag `quickhands:furnace_fuel` holds what `H` and **Put all** use as fuel without being asked.

## Build from source

Needs JDK 25. The mod version is set in the root `gradle.properties`.

    git clone https://github.com/doolecg/quick-hands.git
    cd quick-hands
    ./gradlew build
    ./gradlew -p ports/26.4-fabric build

The first build is NeoForge, the second Fabric. Each jar is written to the `build/libs` of its build.

Tests in the game:

    ./gradlew runGameTestServer
    ./gradlew -p ports/26.4-fabric runGameTest
    ./gradlew -p ports/26.4-fabric runClientGameTest

`./gradlew runClientDrive` plays the main steps in a NeoForge client on its own. It needs a flat world in `run/drive/saves/drive`.

## Report a problem

[Open an issue](https://github.com/doolecg/quick-hands/issues) with the version of the mod and the loader, what you did, and the game log.

For questions and help, join the [Discord](https://discord.gg/2vVK69Byt2).

## Licence

Copyright © 2026 doolecg. All rights reserved. You can read the code here, but it is not open source: apart from [use in modpacks](#modpacks-and-servers), nothing may be copied, changed or shared again without written permission. The full text is in [LICENSE](LICENSE).

Quick Hands is not an official Minecraft product and is not approved by or associated with Mojang or Microsoft.
