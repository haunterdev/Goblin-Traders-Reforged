# Goblin Traders Reforged

A 1.12.2 port of [Goblin Traders](https://www.curseforge.com/minecraft/mc-mods/goblin-traders) by MrCrayfish. The
original starts at Minecraft 1.15.2. This is a backport, rebuilt on the 1.12.2 merchant, spawning and anvil code.

Goblins turn up near you underground and in the Nether, and sell things villagers do not. They stay for a day, grunt
at you, love a snack, and hit back when you hit them.

## What this version adds

- Minecraft 1.12.2, which the original has no version for.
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

`config/goblin_traders_reforged.cfg` has, for each goblin: how often it comes, the heights it comes at, how long it
stays, how often it restocks, whether it hits back, and how many trades of each rarity it brings.

## Requirements

- Minecraft 1.12.2
- Forge 14.23.5.2860 or newer
- [MixinBooter](https://www.curseforge.com/minecraft/mc-mods/mixin-booter) 9.1 or newer

Needed on the client and on the server.

## Changes from the original

- Trades for items that came after 1.12.2 (copper, turtle eggs, pufferfish buckets, amethyst, blue ice, netherite)
  and the Slow Falling and Dolphin's Grace potions are left out.
- The trades are part of the mod. Data packs came after 1.12.2.

## Building

```
./gradlew build
```

The jar lands in `build/libs/`. Requires JDK 8.

## License

MIT, the license of Goblin Traders. See [LICENSE](LICENSE).

Want a mod ported, or an old mod updated? Email me for a quote: thehaunterdev@gmail.com
