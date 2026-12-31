# Editing the trades

Every trade of the goblins is in a file you can change:

```
config/goblin_traders_reforged/trades/goblin_trader/common.json
config/goblin_traders_reforged/trades/vein_goblin_trader/rare.json
```

Each goblin has a folder, and each folder a file for `common`, `uncommon`, `rare`, `epic` and `legendary` trades. The
files are written the first time the game starts. Delete one to get the original trades of that rarity back.

After a change, run `/goblintraders reload` in the game. It reads the files again, gives the goblins that are around new
trades, and lists what is wrong with a file, down to the trade. A trade with a mistake is left out and the others work.

How many trades of each rarity a goblin has, how often it restocks and which dimensions it spawns in are in
`config/goblin_traders_reforged.cfg`.

Trades can also be changed in [CraftTweaker](#crafttweaker) and [GroovyScript](#groovyscript) scripts.

Trade files from a data pack for the original Goblin Traders on newer versions work here too: copy them over these files. A
trade with an item that is not in your game is named in the list of mistakes and left out. Items from other mods work, so
with a mod that adds newer items, such as Future MC, write the name that mod gives them.

## A trade

```json
{
  "trades": [
    {
      "offer_item": { "item": "minecraft:diamond", "count": 2 },
      "payment_item": { "ore": "ingotGold", "count": 16 },
      "secondary_payment_item": "minecraft:ender_pearl",
      "max_trades": 4,
      "experience": 10
    }
  ]
}
```

| Key | What it is |
| --- | --- |
| `offer_item` | What the goblin gives |
| `payment_item` | What it wants |
| `secondary_payment_item` | What it wants on top |
| `max_trades` | How often it trades before it has to restock. 12 when left out |
| `experience` | The experience the player gets. 0 when left out |
| `price_multiplier` | How demand moves the price in newer versions. Prices stay put here |
| `enchantments` | Enchantments on the offer: `[{ "id": "minecraft:sharpness", "level": 6 }]` |
| `potion_effects` | Effects of an offered potion: `[{ "id": "minecraft:speed", "duration": 600, "amplifier": 1 }]`, the duration in ticks |
| `conditions` | When the trade is on offer, see [below](#conditions) |
| `show_locked` | `true` shows the trade while its conditions are not met, with a red cross and a "Locked" tooltip. Otherwise it is hidden |
| `locked_text` | A line for that tooltip, such as `"Beat the Ender Dragon first"`. A translation key works too |

### Items

An item is its name, or an object with:

| Key | What it is |
| --- | --- |
| `item` | The name, such as `minecraft:wool` |
| `ore` | An ore dictionary name in place of `item`. Every item under that name pays. For payments only |
| `count` | How many, 1 when left out |
| `data` | The variant or damage, such as `14` for red wool. A payment can say `"any"` |
| `nbt` | The rest of the item, as in the `/give` command |

`/goblintraders hand` writes the item in your hand this way, with its ore dictionary names. Click the line to copy it from
the chat, or take it from the log.

A payment with enchantments also takes an enchanted book that is better than the one asked for.

## Conditions

A trade with conditions is on offer while all of them are met:

```json
"conditions": { "time": "night", "dimension": "overworld", "stages": "goblin_friend" }
```

Every player sees the trades that are open to them. Conditions are checked again while the trade screen is open.

| Condition | Met when |
| --- | --- |
| `"time": "night"` | It is `day` or `night` |
| `"time": { "from": 18000, "to": 20000 }` | The time of day is between the two, 0 to 24000. A span can run past midnight |
| `"dimension": ["the_nether", 7]` | The goblin is in one of these dimensions, by name or id |
| `"biome": "minecraft:swampland"` | The goblin is in one of these biomes |
| `"biome_type": ["FOREST", "JUNGLE"]` | The biome is of one of these Forge types |
| `"weather": "thunder"` | The weather is `clear`, `rain` or `thunder` |
| `"moon_phase": "full"` | The moon is `full`, `waning_gibbous`, `last_quarter`, `waning_crescent`, `new`, `waxing_crescent`, `first_quarter` or `waxing_gibbous` |
| `"height": { "max": 40 }` | The goblin stands at this height |
| `"day": 100` | The world is at least this many days old |
| `"level": 30` | The player has at least this many levels |
| `"advancements": "minecraft:end/kill_dragon"` | The player has all of these advancements |
| `"player_tag": "vip"` | The player has all of these tags, given with `/scoreboard players tag` |
| `"mods": "thermalfoundation"` | These mods are installed. The items of the trade can be from them |
| `"any": [{ "time": "night" }, { "weather": "rain" }]` | One of these sets of conditions is met |
| `"not": { "biome_type": "OCEAN" }` | These conditions are not met |

`height`, `day` and `level` take a number, which is the least that will do, or `{ "min": 10, "max": 20 }`.

### Conditions of other mods

| Condition | Mod | Met when |
| --- | --- | --- |
| `"stages": ["one", "two"]` | Game Stages | The player has all of these stages |
| `"ftb_quests": "3f2a10bc"` | FTB Quests | The player's team has finished all of these quests, chapters or tasks, by the id the quest editor copies |
| `"better_questing": [12, 13]` | Better Questing | The player has finished all of these quests, by number |
| `"thaumcraft_research": "INFUSION"` | Thaumcraft 6 | The player knows all of this research |
| `"reskillable": { "mining": 5 }` | Reskillable | The player's skills are at least this high |
| `"scaling_health_difficulty": 50` | Scaling Health | The player's difficulty is at least this high |
| `"season": "winter"` | Serene Seasons | It is one of these seasons. `late_winter`, `dry` and `mid_wet` work as well |
| `"blood_moon": true` | Bloodmoon | There is a blood moon, or none for `false` |

A condition whose mod is not installed is a mistake, and its trade is left out. Give the trade `"mods"` as well to have it
skipped quietly.

## How a goblin picks its trades

A goblin rolls how many trades of a rarity it has, by the `.cfg` file, and takes that many from the shuffled list. A trade
that is hidden for a player does not use up a place: they see the next one of that rarity.

Goblins keep their trades until they leave, so a change reaches a goblin that is already in the world with
`/goblintraders reload`.

## CraftTweaker

```
import mods.goblintraders.Trades;

// trader, rarity, offer, payment, second payment, options
Trades.add("goblin_trader", "common", <minecraft:diamond>, <ore:ingotGold> * 16);
Trades.add("vein_goblin_trader", "rare", <minecraft:nether_star>, <minecraft:diamond_block> * 4, <minecraft:skull:1>,
    {max_trades: 1, conditions: {time: "night", stages: "wither_slayer"}, show_locked: true});

// goods, trader, rarity
Trades.remove(<minecraft:iron_ingot>);
Trades.remove(<minecraft:iron_ingot>, "goblin_trader", "common");
Trades.removeAll("goblin_trader", "legendary");
```

Options are the keys of the first table except the items. Without a trader or a rarity, trades are removed from all of
them. Problems are in `crafttweaker.log`.

## GroovyScript

```groovy
mods.goblintraders.trades.add('goblin_trader', 'common', item('minecraft:diamond'), ore('ingotGold') * 16)
mods.goblintraders.trades.add('vein_goblin_trader', 'rare', item('minecraft:nether_star'), item('minecraft:diamond_block') * 4,
    item('minecraft:skull', 1), [max_trades: 1, conditions: [time: 'night', stages: 'wither_slayer'], show_locked: true])

mods.goblintraders.trades.remove(item('minecraft:iron_ingot'))
mods.goblintraders.trades.remove(item('minecraft:iron_ingot'), 'goblin_trader', 'common')
mods.goblintraders.trades.removeAll('goblin_trader', 'legendary')
```

Goes in the `postInit` folder. Problems are in `groovy.log`. After a change, run `/gs reload`, then `/goblintraders reload`
for the goblins that are already around.

## For other mods

`TradeConditions.register("my_condition", value -> context -> ...)` adds a condition, in `init` or before.
