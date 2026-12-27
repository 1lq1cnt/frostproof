## 1.0.0

Initial release of **Frostproof** for Minecraft **26.4.1** (Fabric).

### Added
- **Frost Torch (`frostproof:frost_torch`)**: Floor- and wall-mountable cold light source (light level 14) with cold blue flame particles that never melts ice or snow and never triggers overhead icicles to fall. Crafted from 4× Torch around 1× Snow Block (yields 4× Frost Torch); listed under Functional Blocks.
- **Hand Warmer (`frostproof:hand_warmer`)**: Rechargeable pocket warmer with 240 charges (4 min of continuous warming). Right-click to toggle ON/OFF with an active glint, status tooltip, and charge bar; clears `ticksFrozen` and the `Freezing` effect once per second while cold (0 charge spent when warm; at most 1 warmer drains per tick); refuel right in your inventory by right-clicking Coal/Charcoal (+60) or Blaze Powder (+240, full) onto it. Crafted from 4× Copper Ingot around 1× Campfire (starts fully charged); listed under Tools & Utilities.
- **Ice Cleats (`frostproof:ice_cleats`)**: 1-level boots enchantment available in Enchanting Tables, loot chests, and Librarian trades, compatible with Frost Walker, Depth Strider, Soul Speed, and Feather Falling. Prevents Brittle Ice from cracking or collapsing underfoot and removes sliding on all ice blocks.
- **DataGen Assets & Localization**: Generated blockstates, block/item models, crafting recipes, block loot tables, data-driven enchantment definitions and tags, plus English (`en_us`) and Russian (`ru_ru`) translations.

### Compatibility
- Supports **Minecraft 26.4.1** on **Fabric Loader 0.20.1+** (Java 25+) with **Fabric API** as the sole dependency.
- Required on both client and server in multiplayer.
