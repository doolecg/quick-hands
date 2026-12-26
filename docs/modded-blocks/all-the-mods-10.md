# Quick Hands in All the Mods 10

Pack version 8.8, Minecraft 1.21.1, NeoForge 21.1.268. Tested on 2026-12-26 with a trial version for 1.21.1. There is no release for 1.21.1 yet, so this list is what that port has to improve on.

Every block of the pack that has slots was placed on a server and tried by a program: common items, fuels and ingredients were put in with the same code a left-drag uses, then something was put in every slot and collected with the code a right-drag uses. Machines did not run, and nobody played the pack. Machines built from several blocks were not put together, so they are missing or shown as doing nothing. Colours of the same block count once. Storage, and the parts of storage networks, are left out: items go in, and a right-drag never empties them.

Mekanism, its add-ons, Applied Energistics 2 and its add-ons open their screens in their own way, so the mod cannot ask their slots for the rules. A new Mekanism machine also has all its sides closed. The port needs a small piece of code for each of these two.

| Kind of block | Blocks | Works | Does not, or partly |
|---|---|---|---|
| Fuel, ingredients and output | 59 | 42 | 17 |
| Ingredients and more than one output | 554 | 329 | 225 |
| Ingredients and one output | 229 | 97 | 132 |
| Fuel only (generators) | 46 | 40 | 6 |
| Output only | 69 | 61 | 8 |

## Fuel, ingredients and output

| Mod | Block | Fuel slots | Input slots | Output slots | Upgrade or special slots | What Quick Hands does |
|---|---|---|---|---|---|---|
| Cooking for Blockheads | Oven | 1 | 7 | 12 |  | fuel to the fuel slot, the rest to the input; collects all 12 outputs |
| Dyenamics and Friends | Peach Oven and 17 more | 1 | 7 | 12 |  | fuel to the fuel slot, the rest to the input; collects all 12 outputs |
| Eternal Starlight | Alloy Furnace and 2 more | 1 | 9 | 3 | 1 | fuel to the fuel slot, the rest to the input; collects all 3 outputs |
| Forbidden Arcanus | Clibano Main Part | 1 | 4 | 2 | 1 | **nothing happens: the block shows no items to other mods** |
| Handcrafted | Oven | 1 | 1 | 1 |  | fuel to the fuel slot, the rest to the input; collects the output |
| Iron Furnaces | Allthemodium Furnace | 1 | 2 | 1 | 3 | fuel to the fuel slot, the rest to the input; collects the output |
| Iron Furnaces | Copper Furnace | 1 | 2 | 1 | 3 | fuel to the fuel slot, the rest to the input; collects the output |
| Iron Furnaces | Crystal Furnace | 1 | 2 | 1 | 3 | fuel to the fuel slot, the rest to the input; collects the output |
| Iron Furnaces | Diamond Furnace | 1 | 2 | 1 | 3 | fuel to the fuel slot, the rest to the input; collects the output |
| Iron Furnaces | Emerald Furnace | 1 | 2 | 1 | 3 | fuel to the fuel slot, the rest to the input; collects the output |
| Iron Furnaces | Golden Furnace | 1 | 2 | 1 | 3 | fuel to the fuel slot, the rest to the input; collects the output |
| Iron Furnaces | Iron Furnace | 1 | 2 | 1 | 3 | fuel to the fuel slot, the rest to the input; collects the output |
| Iron Furnaces | Netherite Furnace | 1 | 2 | 1 | 3 | fuel to the fuel slot, the rest to the input; collects the output |
| Iron Furnaces | Obsidian Furnace | 1 | 2 | 1 | 3 | fuel to the fuel slot, the rest to the input; collects the output |
| Iron Furnaces | Rainbow Furnace | 1 | 2 | 1 | 3 | fuel to the fuel slot, the rest to the input; collects the output |
| Iron Furnaces | Silver Furnace | 1 | 2 | 1 | 3 | fuel to the fuel slot, the rest to the input; collects the output |
| Iron Furnaces | Unobtainium Furnace | 1 | 2 | 1 | 3 | fuel to the fuel slot, the rest to the input; collects the output |
| Iron Furnaces | Vibranium Furnace | 1 | 2 | 1 | 3 | fuel to the fuel slot, the rest to the input; collects the output |
| Mekanism | Advanced Infusing Factory | 1 | 6 | 6 | 1 | **fuel does not go in; ingredients do not go in; outputs are not collected** |
| Mekanism | Basic Infusing Factory | 1 | 4 | 4 | 1 | **fuel does not go in; ingredients do not go in; outputs are not collected** |
| Mekanism | Chemical Oxidizer | 1 | 1 | 1 | 2 | **fuel does not go in; ingredients do not go in; outputs are not collected** |
| Mekanism | Elite Infusing Factory | 1 | 8 | 8 | 1 | **fuel does not go in; ingredients do not go in; outputs are not collected** |
| Mekanism | Metallurgic Infuser | 1 | 2 | 2 | 1 | **fuel does not go in; ingredients do not go in; outputs are not collected** |
| Mekanism | Pressurized Reaction Chamber | 1 | 1 | 2 | 1 | **fuel does not go in; ingredients do not go in; outputs are not collected** |
| Mekanism | Ultimate Infusing Factory | 1 | 10 | 10 | 1 | **fuel does not go in; ingredients do not go in; outputs are not collected** |
| Mekanism: MoreMachine | Advanced Oxidizing Factory | 5 | 1 | 1 | 1 | **fuel does not go in; ingredients do not go in; outputs are not collected** |
| Mekanism: MoreMachine | Advanced Pressurised Reacting Factory | 5 | 1 | 6 | 1 | **fuel does not go in; ingredients do not go in; outputs are not collected** |
| Mekanism: MoreMachine | Basic Oxidizing Factory | 3 | 1 | 1 | 1 | **fuel does not go in; ingredients do not go in; outputs are not collected** |
| Mekanism: MoreMachine | Basic Pressurised Reacting Factory | 3 | 1 | 4 | 1 | **fuel does not go in; ingredients do not go in; outputs are not collected** |
| Mekanism: MoreMachine | Elite Oxidizing Factory | 7 | 1 | 1 | 1 | **fuel does not go in; ingredients do not go in; outputs are not collected** |
| Mekanism: MoreMachine | Elite Pressurised Reacting Factory | 7 | 1 | 8 | 1 | **fuel does not go in; ingredients do not go in; outputs are not collected** |
| Mekanism: MoreMachine | Ultimate Oxidizing Factory | 9 | 1 | 1 | 1 | **fuel does not go in; ingredients do not go in; outputs are not collected** |
| Mekanism: MoreMachine | Ultimate Pressurised Reacting Factory | 9 | 1 | 10 | 1 | **fuel does not go in; ingredients do not go in; outputs are not collected** |
| Mystical Agriculture | Furnace | 1 | 1 | 1 | 1 | fuel to the fuel slot, the rest to the input; collects the output |
| Mystical Agriculture | Seed Reprocessor | 1 | 1 | 1 | 1 | fuel to the fuel slot, the rest to the input; collects the output |
| Railcraft Reborn | Blast Furnace Bricks | 1 | 1 | 2 |  | **nothing happens: the block shows no items to other mods** |
| SecurityCraft | Passcode-protected Blast Furnace | 1 | 1 | 1 |  | fuel to the fuel slot, the rest to the input; collects the output |
| SecurityCraft | Passcode-protected Furnace | 1 | 1 | 1 |  | fuel to the fuel slot, the rest to the input; collects the output |
| SecurityCraft | Passcode-protected Smoker | 1 | 1 | 1 |  | fuel to the fuel slot, the rest to the input; collects the output |
| The Twilight Forest | Cinder Furnace | 1 | 1 | 1 |  | fuel to the fuel slot, the rest to the input; collects the output |

## Ingredients and more than one output

| Mod | Block | Fuel slots | Input slots | Output slots | Upgrade or special slots | What Quick Hands does |
|---|---|---|---|---|---|---|
| Actually Additions | Crusher |  | 1 | 2 |  | goes to the input; collects both outputs |
| Actually Additions | Double Crusher |  | 2 | 4 |  | goes to the input; collects all 4 outputs |
| Actually Additions | Powered Furnace |  | 2 | 2 |  | goes to the input; collects both outputs |
| Actually Additions | Ranged Collector |  | 6 | 12 |  | **outputs are not collected** |
| Ad Astra | Etrionic Blast Furnace |  | 5 | 4 |  | goes to the input; collects all 4 outputs |
| Ad Astra | Fuel Refinery |  | 3 | 2 |  | goes to the input; collects both outputs |
| Ad Astra | Oxygen Loader |  | 3 | 2 |  | **goes into the wrong slot** |
| Apotheosis | Salvaging Table |  | 12 | 6 |  | **ingredients do not go in** |
| Apotheosis | Simple Reforging Table, Reforging Table |  | 1 | 3 | 2 | **ingredients do not go in; outputs are not collected** |
| BotanyPots | Hopper Botany Pot and 15 more |  | 2 | 12 | 1 | **ingredients do not go in** |
| CC: Tweaked | Printer |  | 6 | 6 | 1 | goes to the input; collects all 6 outputs |
| Create | Schematicannon |  | 2 | 2 | 1 | **nothing happens: the block shows no items to other mods** |
| Dis-Enchanting Table | Dis-Enchanting Table |  | 1 | 2 |  | **ingredients do not go in; outputs are not collected** |
| Draconic Evolution | Disenchanter |  | 2 | 2 |  | goes to the input; collects both outputs |
| Draconic Evolution | Draconic Reactor Core |  | 1 | 6 |  | **nothing happens: the block shows no items to other mods** |
| Dyenamics and Friends | Peach Hopper Botany Pot and 53 more |  | 2 | 12 | 1 | **ingredients do not go in** |
| Ender IO | Farming Station |  | 6 | 6 | 4 | goes to the input; collects all 6 outputs |
| Ender IO | Fluid Tank |  | 2 | 2 |  | goes to the input; collects both outputs |
| Ender IO | Pressurized Fluid Tank |  | 2 | 2 |  | goes to the input; collects both outputs |
| Ender IO | SAG Mill |  | 1 | 4 | 2 | goes to the input; collects all 4 outputs |
| Ender IO | Soul Binder |  | 1 | 3 | 1 | goes to the input; collects all 3 outputs |
| EvilCraft | Spirit Furnace |  | 1 | 4 | 5 | goes to the input; collects all 4 outputs |
| Extended Industrialization | Bronze Bending Machine, Steel Bending Machine |  | 1 | 2 |  | goes to the input; collects both outputs |
| Extended Industrialization | Electric Brewery |  | 9 | 10 | 4 | goes to the input; collects all 10 outputs |
| Extended Industrialization | Electric Canning Machine, Electric Composter |  | 2 | 4 | 4 | goes to the input; collects all 4 outputs |
| Extended Industrialization | Steel Alloy Smelter |  | 2 | 2 |  | goes to the input; collects both outputs |
| Extended Industrialization | Steel Brewery |  | 9 | 11 |  | goes to the input; collects all 11 outputs |
| Extended Industrialization | Steel Canning Machine and 2 more |  | 2 | 5 |  | goes to the input; collects all 5 outputs |
| ExtendedAE | Extended Inscriber |  | 4 | 4 | 12 | **goes into the wrong slot; outputs are not collected** |
| Farmer's Delight | Cooking Pot |  | 7 | 2 |  | **1 of 2 outputs collected** |
| Farming for Blockheads | Market |  | 1 | 13 |  | **nothing happens: the block shows no items to other mods** |
| Immersive Engineering | Garden Cloche |  | 3 | 4 |  | **outputs are not collected** |
| Industrial Foregoing | Dissolution Chamber |  | 9 | 4 | 4 | goes to the input; collects all 4 outputs |
| Industrial Foregoing | Enchantment Applicator |  | 3 | 2 | 4 | goes to the input; collects both outputs |
| Industrial Foregoing | Enchantment Extractor |  | 2 | 7 | 5 | goes to the input; collects all 7 outputs |
| Industrial Foregoing | Enchantment Factory |  | 2 | 2 | 4 | goes to the input; collects both outputs |
| Industrial Foregoing | Enchantment Sorter |  | 1 | 8 | 4 | goes to the input; collects all 8 outputs |
| Industrial Foregoing | Fluid Sieving Machine |  | 5 | 2 | 4 | goes to the input; collects both outputs |
| Industrial Foregoing | Hydroponic Bed |  | 1 | 16 | 5 | goes to the input; collects all 16 outputs |
| Industrial Foregoing | Mob Crusher |  | 1 | 19 | 4 | goes to the input; collects all 19 outputs |
| Industrial Foregoing | Ore Laser Base |  | 6 | 15 | 4 | **ingredients do not go in** |
| Industrial Foregoing | Potion Brewer |  | 9 | 4 | 4 | goes to the input; collects all 4 outputs |
| Industrial Foregoing | Resourceful Furnace |  | 4 | 4 | 4 | goes to the input; collects all 4 outputs |
| Industrial Foregoing | Sewage Composter |  | 1 | 13 | 4 | goes to the input; collects all 13 outputs |
| Industrial Foregoing | Simulated Hydroponic Bed |  | 1 | 21 | 5 | goes to the input; collects all 21 outputs |
| Industrial Foregoing | Sludge Refiner |  | 1 | 16 | 4 | goes to the input; collects all 16 outputs |
| Industrial Foregoing | Spores Recreator |  | 1 | 10 | 7 | goes to the input; collects all 10 outputs |
| IntegratedDynamics | Mechanical Drying Basin |  | 1 | 4 |  | goes to the input; collects all 4 outputs |
| IntegratedDynamics | Mechanical Squeezer |  | 1 | 4 |  | goes to the input; collects all 4 outputs |
| Mekanism | Advanced Combining Factory |  | 7 | 6 | 1 | **ingredients do not go in; outputs are not collected** |
| Mekanism | Advanced Compressing Factory and 2 more |  | 6 | 6 | 2 | **ingredients do not go in; outputs are not collected** |
| Mekanism | Advanced Sawing Factory |  | 6 | 11 | 1 | **ingredients do not go in; outputs are not collected** |
| Mekanism | Advanced Smelting Factory and 2 more |  | 6 | 6 | 1 | **ingredients do not go in; outputs are not collected** |
| Mekanism | Antiprotonic Nucleosynthesizer |  | 2 | 3 | 1 | **ingredients do not go in; outputs are not collected** |
| Mekanism | Basic Combining Factory |  | 5 | 4 | 1 | **ingredients do not go in; outputs are not collected** |
| Mekanism | Basic Compressing Factory and 2 more |  | 4 | 4 | 2 | **ingredients do not go in; outputs are not collected** |
| Mekanism | Basic Sawing Factory |  | 4 | 7 | 1 | **ingredients do not go in; outputs are not collected** |
| Mekanism | Basic Smelting Factory and 2 more |  | 4 | 4 | 1 | **ingredients do not go in; outputs are not collected** |
| Mekanism | Chemical Crystallizer |  | 1 | 3 | 1 | **ingredients do not go in; outputs are not collected** |
| Mekanism | Chemical Infuser |  | 1 | 3 | 2 | **ingredients do not go in; outputs are not collected** |
| Mekanism | Chemical Injection Chamber |  | 2 | 2 | 2 | **ingredients do not go in; outputs are not collected** |
| Mekanism | Chemical Washer |  | 2 | 2 | 2 | **ingredients do not go in; outputs are not collected** |
| Mekanism | Combiner |  | 3 | 2 | 1 | **ingredients do not go in; outputs are not collected** |
| Mekanism | Crusher |  | 2 | 2 | 1 | **ingredients do not go in; outputs are not collected** |
| Mekanism | Electric Pump |  | 2 | 2 | 1 | **1 of 2 outputs collected** |
| Mekanism | Elite Combining Factory |  | 9 | 8 | 1 | **ingredients do not go in; outputs are not collected** |
| Mekanism | Elite Compressing Factory and 2 more |  | 8 | 8 | 2 | **ingredients do not go in; outputs are not collected** |
| Mekanism | Elite Sawing Factory |  | 8 | 15 | 1 | **ingredients do not go in; outputs are not collected** |
| Mekanism | Elite Smelting Factory and 2 more |  | 8 | 8 | 1 | **ingredients do not go in; outputs are not collected** |
| Mekanism | Energized Smelter |  | 2 | 2 | 1 | **ingredients do not go in; outputs are not collected** |
| Mekanism | Enrichment Chamber |  | 2 | 2 | 1 | **ingredients do not go in; outputs are not collected** |
| Mekanism | Fluidic Plenisher |  | 2 | 2 | 1 | **1 of 2 outputs collected** |
| Mekanism | Formulaic Assemblicator |  | 28 | 7 | 2 | **ingredients do not go in; outputs are not collected** |
| Mekanism | Isotopic Centrifuge |  | 1 | 2 | 2 | **ingredients do not go in; outputs are not collected** |
| Mekanism | Nutritional Liquifier |  | 3 | 3 | 1 | **ingredients do not go in; outputs are not collected** |
| Mekanism | Osmium Compressor |  | 2 | 2 | 2 | **ingredients do not go in; outputs are not collected** |
| Mekanism | Painting Machine |  | 2 | 3 | 1 | **ingredients do not go in; outputs are not collected** |
| Mekanism | Pigment Mixer |  | 1 | 3 | 2 | **ingredients do not go in; outputs are not collected** |
| Mekanism | Precision Sawmill |  | 2 | 3 | 1 | **ingredients do not go in; outputs are not collected** |
| Mekanism | Purification Chamber |  | 2 | 2 | 2 | **ingredients do not go in; outputs are not collected** |
| Mekanism | QIO Dashboard |  | 27 | 3 |  | **ingredients do not go in** |
| Mekanism | Rotary Condensentrator |  | 2 | 4 | 1 | **ingredients do not go in; outputs are not collected** |
| Mekanism | Ultimate Combining Factory |  | 11 | 10 | 1 | **ingredients do not go in; outputs are not collected** |
| Mekanism | Ultimate Compressing Factory and 2 more |  | 10 | 10 | 2 | **ingredients do not go in; outputs are not collected** |
| Mekanism | Ultimate Sawing Factory |  | 10 | 19 | 1 | **ingredients do not go in; outputs are not collected** |
| Mekanism | Ultimate Smelting Factory and 2 more |  | 10 | 10 | 1 | **ingredients do not go in; outputs are not collected** |
| Mekanism: MoreMachine | Advanced Crystallizing Factory |  | 1 | 6 | 1 | **ingredients do not go in; outputs are not collected** |
| Mekanism: MoreMachine | Advanced Lathe Factory, Advanced Rolling Mill Factory |  | 6 | 6 | 1 | **ingredients do not go in; outputs are not collected** |
| Mekanism: MoreMachine | Advanced Liquifying Factory |  | 7 | 7 | 1 | **ingredients do not go in; outputs are not collected** |
| Mekanism: MoreMachine | Advanced Painting Factory |  | 6 | 7 | 1 | **ingredients do not go in; outputs are not collected** |
| Mekanism: MoreMachine | Advanced Planting Factory |  | 6 | 12 | 1 | **ingredients do not go in; outputs are not collected** |
| Mekanism: MoreMachine | Advanced Pressing Factory |  | 2 | 6 | 7 | **ingredients do not go in; outputs are not collected** |
| Mekanism: MoreMachine | Advanced Recycling Factory |  | 1 | 6 | 6 | **ingredients do not go in; outputs are not collected** |
| Mekanism: MoreMachine | Advanced Replicating Factory |  | 6 | 6 | 2 | **ingredients do not go in; outputs are not collected** |
| Mekanism: MoreMachine | Advanced Stamping Factory |  | 6 | 6 | 2 | **ingredients do not go in; outputs are not collected** |
| Mekanism: MoreMachine | Basic Crystallizing Factory |  | 1 | 4 | 1 | **ingredients do not go in; outputs are not collected** |
| Mekanism: MoreMachine | Basic Lathe Factory, Basic Rolling Mill Factory |  | 4 | 4 | 1 | **ingredients do not go in; outputs are not collected** |
| Mekanism: MoreMachine | Basic Liquifying Factory |  | 5 | 5 | 1 | **ingredients do not go in; outputs are not collected** |
| Mekanism: MoreMachine | Basic Painting Factory |  | 4 | 5 | 1 | **ingredients do not go in; outputs are not collected** |
| Mekanism: MoreMachine | Basic Planting Factory |  | 4 | 8 | 1 | **ingredients do not go in; outputs are not collected** |
| Mekanism: MoreMachine | Basic Pressing Factory |  | 2 | 4 | 5 | **ingredients do not go in; outputs are not collected** |
| Mekanism: MoreMachine | Basic Recycling Factory |  | 1 | 4 | 4 | **ingredients do not go in; outputs are not collected** |
| Mekanism: MoreMachine | Basic Replicating Factory |  | 4 | 4 | 2 | **ingredients do not go in; outputs are not collected** |
| Mekanism: MoreMachine | Basic Stamping Factory |  | 4 | 4 | 2 | **ingredients do not go in; outputs are not collected** |
| Mekanism: MoreMachine | Basic Washing Factory and 3 more |  | 2 | 2 | 1 | **ingredients do not go in; outputs are not collected** |
| Mekanism: MoreMachine | CNC Lathe |  | 2 | 2 | 1 | **ingredients do not go in; outputs are not collected** |
| Mekanism: MoreMachine | CNC Rolling Mill |  | 2 | 2 | 1 | **ingredients do not go in; outputs are not collected** |
| Mekanism: MoreMachine | CNC Stamper |  | 2 | 2 | 2 | **ingredients do not go in; outputs are not collected** |
| Mekanism: MoreMachine | Chemical Replicator |  | 1 | 2 | 3 | **ingredients do not go in; outputs are not collected** |
| Mekanism: MoreMachine | Elite Crystallizing Factory |  | 1 | 8 | 1 | **ingredients do not go in; outputs are not collected** |
| Mekanism: MoreMachine | Elite Lathe Factory, Elite Rolling Mill Factory |  | 8 | 8 | 1 | **ingredients do not go in; outputs are not collected** |
| Mekanism: MoreMachine | Elite Liquifying Factory |  | 9 | 9 | 1 | **ingredients do not go in; outputs are not collected** |
| Mekanism: MoreMachine | Elite Painting Factory |  | 8 | 9 | 1 | **ingredients do not go in; outputs are not collected** |
| Mekanism: MoreMachine | Elite Planting Factory |  | 8 | 16 | 1 | **ingredients do not go in; outputs are not collected** |
| Mekanism: MoreMachine | Elite Pressing Factory |  | 2 | 8 | 9 | **ingredients do not go in; outputs are not collected** |
| Mekanism: MoreMachine | Elite Recycling Factory |  | 1 | 8 | 8 | **ingredients do not go in; outputs are not collected** |
| Mekanism: MoreMachine | Elite Replicating Factory |  | 8 | 8 | 2 | **ingredients do not go in; outputs are not collected** |
| Mekanism: MoreMachine | Elite Stamping Factory |  | 8 | 8 | 2 | **ingredients do not go in; outputs are not collected** |
| Mekanism: MoreMachine | Fluid Replicator |  | 4 | 2 | 2 | **ingredients do not go in; outputs are not collected** |
| Mekanism: MoreMachine | Large Antiprotonic Nucleosynthesizer |  | 2 | 3 | 1 | **ingredients do not go in; outputs are not collected** |
| Mekanism: MoreMachine | Large C. Infuser |  | 1 | 3 | 2 | **ingredients do not go in; outputs are not collected** |
| Mekanism: MoreMachine | Large Pigment Mixer |  | 1 | 3 | 2 | **ingredients do not go in; outputs are not collected** |
| Mekanism: MoreMachine | Large Rotary Condensentrator |  | 2 | 4 | 1 | **ingredients do not go in; outputs are not collected** |
| Mekanism: MoreMachine | Planting Station |  | 2 | 4 | 1 | **ingredients do not go in; outputs are not collected** |
| Mekanism: MoreMachine | Presser |  | 2 | 2 | 3 | **ingredients do not go in; outputs are not collected** |
| Mekanism: MoreMachine | Recycler |  | 1 | 2 | 2 | **ingredients do not go in; outputs are not collected** |
| Mekanism: MoreMachine | Replicator |  | 2 | 2 | 2 | **ingredients do not go in; outputs are not collected** |
| Mekanism: MoreMachine | Ultimate Crystallizing Factory |  | 1 | 10 | 1 | **ingredients do not go in; outputs are not collected** |
| Mekanism: MoreMachine | Ultimate Lathe Factory, Ultimate Rolling Mill Factory |  | 10 | 10 | 1 | **ingredients do not go in; outputs are not collected** |
| Mekanism: MoreMachine | Ultimate Liquifying Factory |  | 11 | 11 | 1 | **ingredients do not go in; outputs are not collected** |
| Mekanism: MoreMachine | Ultimate Painting Factory |  | 10 | 11 | 1 | **ingredients do not go in; outputs are not collected** |
| Mekanism: MoreMachine | Ultimate Planting Factory |  | 10 | 20 | 1 | **ingredients do not go in; outputs are not collected** |
| Mekanism: MoreMachine | Ultimate Pressing Factory |  | 2 | 10 | 11 | **ingredients do not go in; outputs are not collected** |
| Mekanism: MoreMachine | Ultimate Recycling Factory |  | 1 | 10 | 10 | **ingredients do not go in; outputs are not collected** |
| Mekanism: MoreMachine | Ultimate Replicating Factory |  | 10 | 10 | 2 | **ingredients do not go in; outputs are not collected** |
| Mekanism: MoreMachine | Ultimate Stamping Factory |  | 10 | 10 | 2 | **ingredients do not go in; outputs are not collected** |
| Mekanism: MoreMachine | Wireless Transmission Station |  | 4 | 2 | 1 | **ingredients do not go in; outputs are not collected** |
| Modern Industrialization | Assembler |  | 9 | 5 | 4 | goes to the input; collects all 5 outputs |
| Modern Industrialization | Bronze Boiler, Steel Boiler |  | 1 | 2 |  | goes to the input; collects both outputs |
| Modern Industrialization | Bronze Compressor and 4 more |  | 1 | 2 |  | goes to the input; collects both outputs |
| Modern Industrialization | Bronze Cutting Machine and 2 more |  | 1 | 3 |  | goes to the input; collects all 3 outputs |
| Modern Industrialization | Bronze Macerator, Steel Macerator |  | 1 | 5 |  | goes to the input; collects all 5 outputs |
| Modern Industrialization | Bronze Mixer, Steel Mixer |  | 4 | 7 |  | goes to the input; collects all 7 outputs |
| Modern Industrialization | Centrifuge, Electrolyzer |  | 1 | 9 | 4 | goes to the input; collects all 9 outputs |
| Modern Industrialization | Chemical Reactor |  | 3 | 9 | 4 | goes to the input; collects all 9 outputs |
| Modern Industrialization | Electric Cutting Machine, Electric Unpacker |  | 1 | 2 | 4 | goes to the input; collects both outputs |
| Modern Industrialization | Electric Macerator |  | 1 | 4 | 4 | goes to the input; collects all 4 outputs |
| Modern Industrialization | Electric Mixer |  | 4 | 6 | 4 | goes to the input; collects all 6 outputs |
| Modern Industrialization | Nuclear Item Hatch |  | 1 | 2 |  | goes to the input; collects both outputs |
| Modern Industrialization | Replicator |  | 1 | 2 | 1 | goes to the input; collects both outputs |
| Modern Industrialization | Steel Packer |  | 3 | 2 |  | goes to the input; collects both outputs |
| Modular Force Field System | Interdiction Matrix |  | 1 | 9 | 10 | **ingredients do not go in; outputs are not collected** |
| ModularBees | Bee Extractor |  | 1 | 3 | 4 | **2 of 3 outputs collected** |
| MrCrayfish's Furniture Mod: Refurbished | Light Stove, Dark Stove |  | 3 | 3 |  | goes to the input; collects all 3 outputs |
| Neo Vitae | Athanor |  | 8 | 5 | 1 | goes to the input; collects all 5 outputs |
| Neo Vitae | Sanguine Crafter |  | 18 | 9 | 2 | goes to the input; collects all 9 outputs |
| Occultism | Dimensional Battlefield |  | 1 | 25 | 2 | goes to the input; collects all 25 outputs |
| Oritech | Centrifuge |  | 1 | 2 |  | goes to the input; collects both outputs |
| Oritech | Fragment Forge |  | 1 | 3 |  | goes to the input; collects all 3 outputs |
| Oritech | Pulverizer |  | 1 | 2 |  | goes to the input; collects both outputs |
| Productive Bees | Advanced Canvas Beehive |  | 1 | 10 |  | goes to the input; collects all 10 outputs |
| Productive Bees | Advanced Pine Beehive and 32 more |  | 1 | 10 |  | goes to the input; collects all 10 outputs |
| Productive Bees | Breeding Chamber |  | 2 | 3 | 5 | goes to the input; collects all 3 outputs |
| Productive Bees | Dragon Egg Hive |  | 1 | 10 |  | goes to the input; collects all 10 outputs |
| Productive Trees | Advanced Alder Beehive and 159 more |  | 1 | 10 |  | goes to the input; collects all 10 outputs |
| Productive Trees | Sawmill |  | 1 | 3 | 4 | goes to the input; collects all 3 outputs |
| Productive Trees | Stripper |  | 1 | 2 | 5 | goes to the input; collects both outputs |
| Railcraft Reborn | Advanced Item Unloader, Item Unloader |  | 9 | 9 | 2 | **ingredients do not go in** |
| Railcraft Reborn | Coke Oven Bricks |  | 2 | 3 |  | **nothing happens: the block shows no items to other mods** |
| Railcraft Reborn | Crusher |  | 9 | 9 |  | **nothing happens: the block shows no items to other mods** |
| Railcraft Reborn | Manual Rolling Machine |  | 9 | 2 |  | **nothing happens: the block shows no items to other mods** |
| Railcraft Reborn | Powered Rolling Machine |  | 9 | 2 |  | **1 of 2 outputs collected** |
| Railcraft Reborn | Steam Oven |  | 9 | 9 |  | **nothing happens: the block shows no items to other mods** |
| Railcraft Reborn | Water Tank Siding |  | 1 | 2 |  | **nothing happens: the block shows no items to other mods** |
| Railcraft Reborn | White Iron Tank Gauge and 2 more |  | 1 | 2 |  | **nothing happens: the block shows no items to other mods** |
| Railcraft Reborn | White Steel Tank Gauge and 2 more |  | 1 | 2 |  | **nothing happens: the block shows no items to other mods** |
| RFToolsStorage | Modular Storage |  | 1 | 141 | 372 | **ingredients do not go in; outputs are not collected** |
| RFToolsStorage | Storage Scanner |  | 1 | 2 |  | **ingredients do not go in** |
| RFToolsUtility | Crafter Tier 1 and 2 more |  | 27 | 4 | 1 | goes to the input; collects all 4 outputs |
| SecurityCraft | Secure Trading Station |  | 5 | 2 |  | **ingredients do not go in** |
| Silent Gear | Alloy Forge |  | 6 | 2 |  | **1 of 2 outputs collected** |
| Silent Gear | Crude Mixer |  | 4 | 2 |  | **1 of 2 outputs collected** |
| Silent Gear | Material Grader |  | 1 | 4 | 1 | goes to the input; collects all 4 outputs |
| Silent Gear | Recrystallizer |  | 6 | 2 |  | **1 of 2 outputs collected** |
| Silent Gear | Refabricator |  | 6 | 2 |  | **1 of 2 outputs collected** |
| Silent Gear | Salvager |  | 1 | 18 |  | goes to the input; collects all 18 outputs |
| Silent Gear | Super Mixer |  | 8 | 2 |  | **1 of 2 outputs collected** |
| Sophisticated Storage | %s%sBarrel |  | 3 | 24 |  | goes to the input; collects all 24 outputs |
| Sophisticated Storage | %s%sChest |  | 3 | 24 |  | goes to the input; collects all 24 outputs |
| Sophisticated Storage | %s%sCopper Barrel |  | 4 | 41 |  | goes to the input; collects all 41 outputs |
| Sophisticated Storage | %s%sCopper Chest |  | 4 | 41 |  | goes to the input; collects all 41 outputs |
| Sophisticated Storage | %s%sIron Barrel |  | 5 | 49 |  | goes to the input; collects all 49 outputs |
| Sophisticated Storage | %s%sIron Chest |  | 5 | 49 |  | goes to the input; collects all 49 outputs |
| Sophisticated Storage | Copper Shulker Box |  | 4 | 41 |  | goes to the input; collects all 41 outputs |
| Sophisticated Storage | Iron Shulker Box |  | 5 | 49 |  | goes to the input; collects all 49 outputs |
| Sophisticated Storage | Limited %s%sBarrel III and 5 more |  | 1 | 2 |  | goes to the input; collects both outputs |
| Sophisticated Storage | Limited %s%sBarrel IV and 5 more |  | 1 | 3 |  | goes to the input; collects all 3 outputs |
| Sophisticated Storage | Shulker Box |  | 3 | 24 |  | goes to the input; collects all 24 outputs |
| Sophisticated Storage | Tank and 5 more |  | 2 | 2 |  | **nothing happens: the block shows no items to other mods** |
| StevesCarts2 | Liquid Manager |  | 8 | 4 |  | goes to the input; collects all 4 outputs |
| XyCraft Machines | Collector |  | 9 | 9 |  | **outputs are not collected** |

## Ingredients and one output

| Mod | Block | Fuel slots | Input slots | Output slots | Upgrade or special slots | What Quick Hands does |
|---|---|---|---|---|---|---|
| Actually Additions | Coffee Maker |  | 10 | 1 |  | goes to the input; collects the output |
| Actually Additions | Enervator |  | 1 | 1 |  | goes to the input; collects the output |
| Ad Astra | Compressor |  | 2 | 1 |  | goes to the input; collects the output |
| Ad Astra | Cryo Freezer |  | 3 | 1 |  | goes to the input; collects the output |
| Ad Astra | Nasa Workbench |  | 14 | 1 |  | **outputs are not collected** |
| Ad Astra | Oxygen Distributor |  | 2 | 1 |  | **goes into the wrong slot** |
| Ad Astra: Giselle Addon | Automation NASA Workbench |  | 15 | 1 |  | goes to the input; collects the output |
| Advanced AE | Reaction Chamber |  | 9 | 1 | 4 | **goes into the wrong slot; outputs are not collected** |
| Applied Energistics 2 | Inscriber |  | 1 | 1 | 6 | **goes into the wrong slot; outputs are not collected** |
| Applied Energistics 2 | Matter Condenser |  | 1 | 1 | 1 | **ingredients do not go in** |
| Ars Nouveau | Storage Lectern |  | 9 | 1 |  | **ingredients do not go in** |
| Bibliocraft Legacy | Oak Fancy Crafter and 81 more |  | 17 | 1 |  | **goes into the wrong slot; outputs are not collected** |
| Bibliocraft Legacy | Printing Table, Iron Printing Table |  | 10 | 1 |  | goes to the input; collects the output |
| Cooking for Blockheads | Cutting Board |  | 9 | 1 |  | **nothing happens: the block shows no items to other mods** |
| Draconic Evolution | Draconium Chest |  | 276 | 1 | 1 | goes to the input; collects the output |
| Draconic Evolution | Fusion Crafting Core |  | 2 | 1 |  | goes to the input; collects the output |
| Ender IO | Alloy Smelter |  | 3 | 1 | 1 | goes to the input; collects the output |
| Ender IO | Enchanter |  | 2 | 1 | 1 | **nothing happens: the block shows no items to other mods** |
| Ender IO | Niard |  | 1 | 1 | 1 | goes to the input; collects the output |
| Ender IO | Painted Crafting Table |  | 9 | 1 |  | **nothing happens: the block shows no items to other mods** |
| Ender IO | Painting Machine |  | 2 | 1 | 1 | goes to the input; collects the output |
| Ender IO | Slice'N'Splice |  | 3 | 1 | 6 | goes to the input; collects the output |
| EvilCraft | Blood Infuser |  | 2 | 1 | 4 | goes to the input; collects the output |
| EvilCraft | Spirit Reanimator |  | 2 | 1 | 5 | goes to the input; collects the output |
| Extended Industrialization | Electric Alloy Smelter |  | 2 | 1 | 4 | goes to the input; collects the output |
| Extended Industrialization | Electric Bending Machine |  | 1 | 1 | 4 | goes to the input; collects the output |
| Extended Industrialization | LV Solar Panel and 2 more |  | 1 | 1 | 1 | goes to the input; collects the output |
| ExtendedAE | Circuit Slicer |  | 1 | 1 | 4 | goes to the input; collects the output |
| ExtendedAE | Crystal Assembler |  | 9 | 1 | 5 | goes to the input; collects the output |
| ExtendedAE | ME Canner |  | 1 | 1 |  | goes to the input; collects the output |
| FramedBlocks | Powered Framing Saw |  | 3 | 1 | 1 | goes to the input; collects the output |
| Ice And Fire Community Edition | Dragonforge Fire Core and 2 more |  | 2 | 1 |  | goes to the input; collects the output |
| Immersive Engineering | Engineer's Crafting Table |  | 27 | 1 |  | goes to the input; collects the output |
| Industrial Foregoing | Animal Rancher |  | 16 | 1 | 4 | goes to the input; collects the output |
| Industrial Foregoing | Bioreactor |  | 10 | 1 | 4 | goes to the input; collects the output |
| Industrial Foregoing | Fermentation Station |  | 1 | 1 | 4 | goes to the input; collects the output |
| Industrial Foregoing | Fluid Collector |  | 1 | 1 | 4 | goes to the input; collects the output |
| Industrial Foregoing | Fluid Extractor |  | 1 | 1 | 4 | goes to the input; collects the output |
| Industrial Foregoing | Fluid Laser Base |  | 2 | 1 | 4 | goes to the input; collects the output |
| Industrial Foregoing | Fluid Placer |  | 1 | 1 | 4 | goes to the input; collects the output |
| Industrial Foregoing | Latex Processing Unit |  | 10 | 1 | 4 | goes to the input; collects the output |
| Industrial Foregoing | Material StoneWork Factory |  | 11 | 1 | 4 | goes to the input; collects the output |
| Industrial Foregoing | Mechanical Dirt |  | 1 | 1 | 4 | goes to the input; collects the output |
| Industrial Foregoing | Mob Duplicator |  | 1 | 1 | 5 | goes to the input; collects the output |
| Industrial Foregoing | Mob Slaughter Factory |  | 1 | 1 | 4 | goes to the input; collects the output |
| Industrial Foregoing | Plant Gatherer |  | 16 | 1 | 4 | goes to the input; collects the output |
| Industrial Foregoing | Sewer |  | 1 | 1 | 4 | goes to the input; collects the output |
| Industrial Foregoing | Washing Factory |  | 2 | 1 | 4 | goes to the input; collects the output |
| Industrial Foregoing | Water Condensator |  | 1 | 1 | 4 | goes to the input; collects the output |
| Iron's Spells 'n Spellbooks | Scroll Forge |  | 2 | 1 | 1 | **nothing happens: the block shows no items to other mods** |
| Mekanism | Basic Fluid Tank and 4 more |  | 1 | 1 |  | goes to the input; collects the output |
| Mekanism | Chemical Dissolution Chamber |  | 2 | 1 | 3 | **ingredients do not go in; outputs are not collected** |
| Mekanism | Digital Miner |  | 28 | 1 | 1 | **nothing happens: the block shows no items to other mods** |
| Mekanism | Dimensional Stabilizer |  | 1 | 1 | 1 | **outputs are not collected** |
| Mekanism | Electrolytic Separator |  | 2 | 1 | 3 | **ingredients do not go in; outputs are not collected** |
| Mekanism | Pigment Extractor |  | 2 | 1 | 2 | **ingredients do not go in; outputs are not collected** |
| Mekanism | Resistive Heater |  | 1 | 1 | 1 | **outputs are not collected** |
| Mekanism | Teleporter |  | 1 | 1 | 1 | **outputs are not collected** |
| Mekanism: MoreMachine | Advanced Dissolving Factory |  | 6 | 1 | 2 | **ingredients do not go in; outputs are not collected** |
| Mekanism: MoreMachine | Advanced Pigment Extracting Factory |  | 6 | 1 | 1 | **ingredients do not go in; outputs are not collected** |
| Mekanism: MoreMachine | Ambient Gas Collector |  | 1 | 1 | 2 | **outputs are not collected** |
| Mekanism: MoreMachine | Basic Centrifuging Factory and 3 more |  | 1 | 1 | 1 | **ingredients do not go in; outputs are not collected** |
| Mekanism: MoreMachine | Basic Dissolving Factory |  | 4 | 1 | 2 | **ingredients do not go in; outputs are not collected** |
| Mekanism: MoreMachine | Basic Pigment Extracting Factory |  | 4 | 1 | 1 | **ingredients do not go in; outputs are not collected** |
| Mekanism: MoreMachine | Elite Dissolving Factory |  | 8 | 1 | 2 | **ingredients do not go in; outputs are not collected** |
| Mekanism: MoreMachine | Elite Pigment Extracting Factory |  | 8 | 1 | 1 | **ingredients do not go in; outputs are not collected** |
| Mekanism: MoreMachine | Large Electrolytic Separator |  | 2 | 1 | 3 | **ingredients do not go in; outputs are not collected** |
| Mekanism: MoreMachine | Ultimate Dissolving Factory |  | 10 | 1 | 2 | **ingredients do not go in; outputs are not collected** |
| Mekanism: MoreMachine | Ultimate Pigment Extracting Factory |  | 10 | 1 | 1 | **ingredients do not go in; outputs are not collected** |
| Modern Industrialization | Electric Compressor and 2 more |  | 1 | 1 | 4 | goes to the input; collects the output |
| Modern Industrialization | Electric Packer |  | 3 | 1 | 4 | goes to the input; collects the output |
| Modern Industrialization | Polarizer |  | 2 | 1 | 4 | goes to the input; collects the output |
| ModularBees | Modular Dragon Hive |  | 1 | 1 |  | goes to the input; collects the output |
| MrCrayfish's Furniture Mod: Refurbished | Light Freezer, Dark Freezer |  | 1 | 1 |  | goes to the input; collects the output |
| MrCrayfish's Furniture Mod: Refurbished | Light Microwave, Dark Microwave |  | 1 | 1 |  | goes to the input; collects the output |
| MrCrayfish's Furniture Mod: Refurbished | Workbench |  | 12 | 1 |  | **outputs are not collected** |
| Mystical Agriculture | Enchanter |  | 3 | 1 |  | **nothing happens: the block shows no items to other mods** |
| Neo Vitae | Hellfire Forge |  | 4 | 1 | 1 | goes to the input; collects the output |
| Neo Vitae | Tabula Vitae |  | 6 | 1 | 1 | goes to the input; collects the output |
| Occultism | Dimensional Storage Actuator and 3 more |  | 10 | 1 |  | **ingredients do not go in** |
| Occultism | Stable Wormhole, Dark Stable Wormhole |  | 10 | 1 |  | **nothing happens: the block shows no items to other mods** |
| Oritech | Assembler |  | 4 | 1 |  | goes to the input; collects the output |
| Oritech | Atomic Forge |  | 3 | 1 |  | goes to the input; collects the output |
| Oritech | Foundry |  | 2 | 1 |  | goes to the input; collects the output |
| Oritech | Fuel Generator |  | 1 | 1 |  | **nothing happens: the block shows no items to other mods** |
| Oritech | Lava Generator |  | 1 | 1 |  | **nothing happens: the block shows no items to other mods** |
| Oritech | Particle Accelerator |  | 1 | 1 |  | goes to the input; collects the output |
| Oritech | Portable Tank, Creative Tank |  | 2 | 1 |  | goes to the input; collects the output |
| Oritech | Powered Furnace |  | 1 | 1 |  | goes to the input; collects the output |
| Oritech | Refinery |  | 1 | 1 |  | goes to the input; collects the output |
| Oritech | Stabilized Enchanter |  | 1 | 1 |  | goes to the input; collects the output |
| Oritech | Tainted Refinery |  | 1 | 1 |  | goes to the input; collects the output |
| PneumaticCraft: Repressurized | Advanced Liquid Compressor |  | 1 | 1 | 4 | goes to the input; collects the output |
| PneumaticCraft: Repressurized | Huge Fluid Tank |  | 1 | 1 | 4 | goes to the input; collects the output |
| PneumaticCraft: Repressurized | Kerosene Lamp |  | 1 | 1 |  | goes to the input; collects the output |
| PneumaticCraft: Repressurized | Large Fluid Tank |  | 1 | 1 | 4 | goes to the input; collects the output |
| PneumaticCraft: Repressurized | Liquid Compressor |  | 1 | 1 | 4 | goes to the input; collects the output |
| PneumaticCraft: Repressurized | Medium Fluid Tank |  | 1 | 1 | 4 | goes to the input; collects the output |
| PneumaticCraft: Repressurized | Small Fluid Tank |  | 1 | 1 | 4 | goes to the input; collects the output |
| PneumaticCraft: Repressurized | Tag Workbench |  | 2 | 1 |  | goes to the input; collects the output |
| Productive Bees | BaBee Incubator |  | 1 | 1 | 5 | goes to the input; collects the output |
| Silent Gear | Metal Press |  | 1 | 1 |  | goes to the input; collects the output |
| Silent Gear | Paint Mixer |  | 8 | 1 |  | goes to the input; collects the output |
| Silent Gear | Starlight Charger |  | 1 | 1 | 1 | goes to the input; collects the output |
| Sophisticated Storage | Limited %s%sBarrel II and 5 more |  | 1 | 1 |  | goes to the input; collects the output |
| StevesCarts2 | Upgrade: Thermal Engine |  | 1 | 1 |  | goes to the input; collects the output |
| Sushi Go Crafting | Fermentation Barrel |  | 1 | 1 |  | goes to the input; collects the output |
| The Aether | Altar |  | 1 | 1 | 1 | goes to the input; collects the output |
| The Aether | Freezer |  | 1 | 1 | 1 | goes to the input; collects the output |
| The Bumblezone | Crystalline Flower |  | 2 | 1 |  | **nothing happens: the block shows no items to other mods** |
| The Undergarden | Infuser |  | 1 | 1 | 2 | goes to the input; collects the output |

## Fuel only (generators)

| Mod | Block | Fuel slots | Input slots | Output slots | Upgrade or special slots | What Quick Hands does |
|---|---|---|---|---|---|---|
| Actually Additions | Coal Generator | 1 |  |  |  | fuel goes in |
| Applied Energistics 2 | Vibration Chamber | 1 |  |  | 3 | fuel goes in |
| Charging Gadgets | Charging Station | 1 |  |  | 1 | fuel goes in |
| Draconic Evolution | Generator | 3 | 1 |  | 1 | **ingredients do not go in** |
| Ender IO | Stirling Generator | 1 |  |  | 1 | fuel goes in |
| Generator Galore | Copper Generator and 14 more | 1 |  |  | 1 | fuel goes in |
| Industrial Foregoing | Furnace Mycelial Generator | 1 |  |  |  | fuel goes in |
| Industrial Foregoing | Pitiful Generator | 1 |  |  |  | fuel goes in |
| IntegratedDynamics | Generator | 1 |  |  |  | fuel goes in |
| Just Dire Things | Simple Coal Generator | 1 | 1 |  |  | **ingredients do not go in** |
| Mekanism | Fuelwood Heater | 1 |  |  |  | fuel goes in |
| Mekanism: Generators | Heat Generator | 1 |  | 1 | 2 | **outputs are not collected** |
| Mekanism: MoreMachine | Large Heat Generator | 1 |  | 1 | 2 | **outputs are not collected** |
| MrCrayfish's Furniture Mod: Refurbished | Light Electricity Generator, Dark Electricity Generator | 1 |  |  |  | fuel goes in |
| Mystical Agriculture | Harvester | 1 |  | 15 | 1 | fuel goes in; collects all 15 outputs |
| Mystical Agriculture | Soul Extractor | 1 | 1 |  | 2 | fuel to the fuel slot, the rest to the input |
| Mystical Agriculture | Soulium Spawner | 1 | 1 |  | 1 | fuel to the fuel slot, the rest to the input |
| PneumaticCraft: Repressurized | Advanced Air Compressor | 1 |  |  | 4 | fuel goes in |
| PneumaticCraft: Repressurized | Air Compressor | 1 |  |  | 4 | fuel goes in |
| PneumaticCraft: Repressurized | Thermopneumatic Processing Plant | 1 |  | 1 | 4 | fuel goes in; collects the output |
| Powah | Furnator (Starter) and 6 more | 1 |  |  | 1 | fuel goes in |
| Railcraft Reborn | Hobbyist's Steam Engine | 1 |  | 1 |  | **goes into the wrong slot** |
| RFToolsPower | Coal Generator | 1 | 1 |  | 1 | **ingredients do not go in** |
| StevesCarts2 | Cart Assembler | 1 |  | 29 | 1 | fuel goes in; collects all 29 outputs |
| Sushi Go Crafting | Rice Cooker | 1 |  | 1 | 4 | fuel goes in; collects the output |

## Output only

| Mod | Block | Fuel slots | Input slots | Output slots | Upgrade or special slots | What Quick Hands does |
|---|---|---|---|---|---|---|
| Actually Additions | Energizer |  |  | 1 | 1 | collects the output |
| Actually Additions | Experience Solidifier |  |  | 1 | 1 | collects the output |
| Applied Energistics 2 | ME IO Port |  |  | 6 | 9 | **goes into the wrong slot** |
| Applied Energistics 2 | Molecular Assembler |  |  | 1 | 6 | **goes into the wrong slot** |
| Easy Villagers | Converter |  |  | 4 | 4 | collects all 4 outputs |
| Easy Villagers | Incubator |  |  | 4 | 4 | collects all 4 outputs |
| Ender IO | Crafter |  |  | 10 | 1 | collects all 10 outputs |
| Ender IO | Impulse Hopper |  |  | 12 | 1 | collects all 12 outputs |
| Ender IO | Wired Charger |  |  | 1 | 2 | collects the output |
| EvilCraft | Sanguinary Environmental Acc. |  |  | 1 | 5 | collects the output |
| ExtendedAE | ME Extended IO Port |  |  | 6 | 11 | **goes into the wrong slot** |
| Generator Galore | Enchantment Generator and 2 more |  |  | 1 | 1 | collects the output |
| Hostile Neural Networks | Data Center |  |  | 20 | 25 | collects all 20 outputs |
| Hostile Neural Networks | Loot Fabricator |  |  | 16 | 1 | collects all 16 outputs |
| Hostile Neural Networks | Simulation Chamber |  |  | 3 | 1 | **2 of 3 outputs collected** |
| Immersive Engineering | Gun Turret |  |  | 1 | 1 | collects the output |
| Industrial Foregoing | Disenchantment Mycelial Generator |  |  | 1 | 1 | collects the output |
| Industrial Foregoing | Dye Mixer |  |  | 1 | 7 | collects the output |
| IntegratedDynamics | Delayer |  |  | 1 | 2 | collects the output |
| IntegratedDynamics | Materializer |  |  | 1 | 2 | collects the output |
| IntegratedDynamics | Proxy |  |  | 1 | 2 | collects the output |
| Mekanism | Laser Tractor Beam |  |  | 27 |  | collects all 27 outputs |
| Mekanism: Generators | Gas-Burning Generator |  |  | 2 | 2 | **1 of 2 outputs collected** |
| Mekanism: MoreMachine | Large Gas-Burning Generator |  |  | 2 | 2 | **1 of 2 outputs collected** |
| Mob Grinding Utils | XP Solidifier |  |  | 1 | 2 | collects the output |
| Modern Industrialization | Advanced Item Output Hatch |  |  | 4 |  | collects all 4 outputs |
| Modern Industrialization | Bronze Item Output Hatch |  |  | 1 |  | collects the output |
| Modern Industrialization | Highly Advanced Item Output Hatch |  |  | 15 |  | collects all 15 outputs |
| Modern Industrialization | Steel Item Output Hatch |  |  | 2 |  | collects both outputs |
| Modern Industrialization | Turbo Item Output Hatch |  |  | 9 |  | collects all 9 outputs |
| ModularBees | Modular Alveary |  |  | 1 | 1 | collects the output |
| Occultism | Dimensional Mineshaft |  |  | 9 | 1 | collects all 9 outputs |
| Oritech | Addon Splicer |  |  | 1 |  | collects the output |
| Oritech | Destroyer Block |  |  | 4 |  | collects all 4 outputs |
| Oritech | Enderic Laser |  |  | 3 |  | collects all 3 outputs |
| Oritech | Industrial Chiller |  |  | 1 |  | collects the output |
| Oritech | Tree Cutter |  |  | 6 |  | collects all 6 outputs |
| PneumaticCraft: Repressurized | Etching Tank |  |  | 27 |  | collects all 27 outputs |
| PneumaticCraft: Repressurized | Fluid Mixer |  |  | 1 | 4 | collects the output |
| PneumaticCraft: Repressurized | Programmable Controller |  |  | 1 | 4 | collects the output |
| PneumaticCraft: Repressurized | UV Light Box |  |  | 1 | 5 | collects the output |
| PneumaticCraft: Repressurized | Universal Sensor |  |  | 1 | 4 | collects the output |
| Powah | Ender Gate (Starter) and 6 more |  |  | 1 | 2 | collects the output |
| Powah | Player Transmitter (Starter) and 6 more |  |  | 1 |  | collects the output |
| Productive Bees | Catcher |  |  | 9 | 5 | collects all 9 outputs |
| Productive Bees | Honey Generator |  |  | 1 | 5 | collects the output |
| Productive Trees | Carpentry Bench |  |  | 3 |  | collects all 3 outputs |
| Productive Trees | Pollen Sifter |  |  | 1 | 5 | collects the output |
| Railcraft Reborn | Fluid Loader |  |  | 2 | 2 | **goes into the wrong slot** |
| Railcraft Reborn | Fluid Unloader |  |  | 2 | 2 | **goes into the wrong slot** |
| SecurityCraft | Claymore |  |  | 1 |  | collects the output |
| SecurityCraft | Laser Block |  |  | 6 |  | collects all 6 outputs |
| SecurityCraft | Security Camera |  |  | 1 |  | collects the output |
| SecurityCraft | Trophy System |  |  | 1 |  | collects the output |
| Sushi Go Crafting | Roller |  |  | 3 | 5 | collects all 3 outputs |
