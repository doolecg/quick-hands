# Quick Hands

Load and empty a whole wall of furnaces without opening one. Press a key to free the mouse, then drag a stack across furnaces, machines or chests. It is shared out evenly. Drag with the right button to collect what the furnaces have made.

- **Mouse mode**, on `V`: the camera stands still and the cursor is free. You can still walk, use the number keys and scroll the hotbar.
- **Left-drag** with a stack in your hand to pick the blocks. Each one shows the share it will get. The items go in when you let go.
- **Right-drag** over furnaces and machines to take out what they have made. It goes to your inventory, or on the ground when that is full. You get the experience too.
- Each block ticks and shows a number: blue for items going in, orange for items coming out.
- One drag can fill a wall longer than your reach. Hold the button and walk along it.
- Works with furnaces, chests, barrels, shulker boxes, hoppers and other storage, and with machines from other mods.

The mod has to be on the server as well as on your client. In singleplayer there is nothing else to do. You can join servers without it, and players without it can join yours.

## Versions

| Minecraft | Fabric | NeoForge |
| --- | --- | --- |
| 26.4.1 | Yes | Yes |

Fabric needs loader 0.18.4 or newer and Fabric API.

## Good to know

- Ten items over four furnaces gives 3, 3, 2 and 2. The extra ones go to the blocks you picked first. With fewer items than blocks, the first ones get one each.
- What a block has no room for goes to the others. What fits nowhere stays in your hand.
- Anything that burns goes to the fuel slot, logs included. Hold sneak as you let go to put it in the input slot instead, for example to make charcoal.
- For a machine from another mod the rules are those of its own screen. An item goes only where you could put it by hand, and only output slots are emptied. Upgrades, tools and filters stay where they are. Which machines work: [FTB Evolution 2](docs/modded-blocks/ftb-evolution-2.md).
- Chests and other storage are never emptied by a right-drag. Anything with more than 64 slots counts as storage.
- `Esc` or the right button cancels a left-drag before anything moves. `Esc` or `V` leaves mouse mode.
- Only what a furnace can use goes in: something it can smelt, or fuel. Iron ingots stay in your hand.
- Your normal reach applies. A block that is too far away, or that cannot take what you hold, has a grey outline.

## For servers

Locked chests, spawn protection and claims are respected: a block a player may not right-click is skipped. A mod that checks the owner only when its own menu opens cannot be noticed that way. Put such blocks in the block tag `quickhands:ignored` and Quick Hands leaves them alone:

    data/quickhands/tags/block/ignored.json
    { "values": ["othermod:private_machine"] }

## Config

Edit `config/quickhands.json`, then restart the game. A file the mod cannot read is left alone and the defaults are used.

| Option | Default | What it does |
| --- | --- | --- |
| `enabled` | `true` | Master switch. On a server it switches the mod off for everyone. |
| `sound` | `true` | The tick for each block. |
| `numbers` | `true` | The numbers on the blocks. |
| `outlines` | `true` | The outlines in mouse mode. |

The key is in the controls under Quick Hands.

## Building

Needs JDK 25. The mod version is set in the root `gradle.properties`.

The root project builds NeoForge. Fabric is its own build in `ports` and reuses the root source:

    ./gradlew build
    ./gradlew -p ports/26.4-fabric build

Each jar is written to the `build/libs` of its build.

Tests in the game:

    ./gradlew runGameTestServer
    ./gradlew -p ports/26.4-fabric runGameTest
    ./gradlew -p ports/26.4-fabric runClientGameTest

`./gradlew runClientDrive` plays the main steps in a NeoForge client on its own. It needs a flat world in `run/drive/saves/drive`.
