# Frostproof

> Conquer 26.4's Deep Freeze without ditching your armor — Frost Torches that never melt icicles, a rechargeable Hand Warmer, and Ice Cleats for Brittle Ice.

**Frostproof** is a lightweight Vanilla+ equipment mod built for **Minecraft 26.4's Deep Freeze** update. Explore Ice Caves with three focused tools that protect you from falling icicles, freezing damage, and shattering Brittle Ice — without ever forcing you to swap out your diamond or netherite armor.

## Features

### Frost Torch (`frostproof:frost_torch`)
Safe, reliable illumination for icy caverns and snowy builds.
- **Bright Cold Light:** Places on floors and walls like a regular torch, emitting **light level 14** with cold blue flame particles.
- **No Melting or Falling Icicles:** Never melts nearby ice or snow layers, and never causes overhead **Icicles** to melt and drop.
- **Crafting:** `4× Torch` around `1× Snow Block` → **4× Frost Torch**.
- **Creative Tab:** Functional Blocks.

### Hand Warmer (`frostproof:hand_warmer`)
Stay warm deep underground without wearing leather armor.
- **240 Charges (4 min of continuous warming):** Single-stack pocket warmer with a visible charge bar and a detailed tooltip showing its `ON/OFF` status and remaining charge.
- **Toggle ON/OFF:** Right-click to switch on or off; glows with an enchantment glint while active.
- **Smart Auto-Warming:** Once per second while cold, clears freeze buildup (`ticksFrozen`) and removes the `Freezing` effect (including in powder snow). Spends **0 charge** while warm, drains at most **1 warmer per tick** even if you carry extras, and switches off automatically when empty.
- **In-Inventory Refueling:** Right-click **Coal** or **Charcoal** (**+60** charges) or **Blaze Powder** (**+240**, full charge) directly onto the Hand Warmer right in your inventory. Fuel is never wasted when already full.
- **Crafting:** `4× Copper Ingot` around `1× Campfire` → **1× Hand Warmer** (starts fully charged).
- **Creative Tab:** Tools & Utilities.

### Ice Cleats (`frostproof:ice_cleats`)
Confident footing across every frozen surface in any set of boots.
- **Single-Level Boots Enchantment:** Obtainable from **Enchanting Tables**, **loot chests**, and **Librarian trades**.
- **Fully Compatible:** Works alongside **Frost Walker**, **Depth Strider**, **Soul Speed**, **Feather Falling**, and all other boots enchantments.
- **Brittle Ice Protection:** Prevents **Brittle Ice** from cracking or collapsing beneath your feet.
- **No Ice Sliding:** Removes slippery drift on all ice blocks (`Ice`, `Packed Ice`, `Blue Ice`, `Frosted Ice`, and `Brittle Ice`), restoring steady normal traction.

## Requirements & Compatibility

- **Minecraft:** 26.4.1
- **Mod Loader:** Fabric Loader `0.20.1+` (Java 25+)
- **Dependencies:** **Fabric API** only (zero third-party libraries)
- **Environment:** Client + Server (required on both client and server in multiplayer)
- **Languages:** English (`en_us`), Russian (`ru_ru`)
- **License:** MIT

<!--
=== Modrinth / CurseForge Release Metadata (copy-paste on publish) ===
Summary / Tagline:
Conquer 26.4's Deep Freeze without ditching your armor — Frost Torches that never melt icicles, a rechargeable Hand Warmer, and Ice Cleats for Brittle Ice.

Categories:
Equipment, Adventure, Utility / Vanilla+

Tags / Keywords:
deep freeze, ice caves, brittle ice, icicles, freezing, warmth, frost torch, hand warmer, vanilla+, 26.4

Side: Client and Server
License: MIT

=== Published Project Links (1.0.0) ===
Modrinth:   https://modrinth.com/mod/frostproof (ID: KlF83p2o)
CurseForge: https://www.curseforge.com/minecraft/mc-mods/frostproof (ID: 1915793)
Web icon:   docs/icon-512.png (32x32->512x512 NearestNeighbor pixel art)
JAR icon:   src/main/resources/assets/frostproof/icon.png synced to 256x256 pixel art for next release (1.0.1)
-->
