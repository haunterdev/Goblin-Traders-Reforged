# Goblin Traders Reforged

A 1.12 port of [Goblin Traders](https://www.curseforge.com/minecraft/mc-mods/goblin-traders) by MrCrayfish, with its
trading, spawning and anvil code rebuilt.

Goblins turn up near you underground and in the Nether, and sell things villagers do not. They stay for a day, grunt
at you, love a snack, and hit back when you hit them.

## What this version adds

- Every trade can be edited. Each goblin has a file per rarity in `config/goblin_traders_reforged/trades/`, and
  `/goblintraders reload` loads a change without a restart. Trade files made for the original work there too.
- Trades can wait for a time of day, dimension, biome, weather, moon phase, advancement and more. A trade that is not open
  yet is hidden, or shown with a lock and your own hint.
- Locks for modpacks: Game Stages, FTB Quests, Better Questing, Thaumcraft research, Reskillable, Scaling Health, Serene
  Seasons and Bloodmoon.
- Trades can be added and removed in CraftTweaker and GroovyScript scripts.
- Support for the modern trading screens of Better Trading Menu and Village & Pillage Backport: clicking a goblin's
  offer puts in the right enchanted book or potion.
- No library mod. The settings are a normal Forge config file.

## Features

- Goblin Trader: found in the Overworld, below Y 50.
- Vein Goblin Trader: found in the Nether.
- Trades come in five rarities, from ores and food up to tools with two enchantments above the usual top level.
- Rare trades raise an enchantment one level above its usual top, such as Efficiency VI, Fortune IV or Protection V.
- The Vein Goblin Trader also sells potions brewing cannot make, such as Haste, Absorption and Levitation.
- An anvil keeps levels above the top when you repair or combine, and their names show in light purple.
- Goblins eat their favourite food: apples for the Goblin Trader, carrots for the Vein Goblin Trader. Drop one near
  them, or hand it over.
- A named goblin stays for good.
- Spawn eggs for both.

## Config

`config/goblin_traders_reforged.cfg` has, for each goblin: how often it comes, the dimensions and heights it
comes at, how long it stays, how often it restocks, whether it hits back, and how many trades of each rarity it brings.

[TRADES.md](TRADES.md) shows how to write a trade, with every condition and script call.

## Requirements

- Forge 14.23.5.2860 or newer
- [MixinBooter](https://www.curseforge.com/minecraft/mc-mods/mixin-booter) 9.1 or newer

Needed on the client and on the server.

## Potential improvements

- Future MC compatibility: goblins could sell the newer items that
  [Future MC](https://www.curseforge.com/minecraft/mc-mods/future-mc) adds, such as netherite. A trade file can already use them.

If you play with Future MC, or another mod that adds newer items, and want goblins to sell them, open an issue.

## Building

```
./gradlew build
```

The jar lands in `build/libs/`. Requires JDK 8.

## License

MIT, the license of Goblin Traders. See [LICENSE](LICENSE).

Want a mod ported, or an old mod updated? Email me for a quote: thehaunterdev@gmail.com
