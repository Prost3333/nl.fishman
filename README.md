# Unknown Land — Fishing

A 2D pixel-art fishing RPG written in pure Java (Swing/AWT, no game engine).
Explore an island world, catch 30+ fish species across three biomes, complete
quests, level up a skill tree and hunt for legendary catches that only bite
under the right time of day and weather.

![Java](https://img.shields.io/badge/Java-19-orange) ![Maven](https://img.shields.io/badge/build-Maven-blue)

## Features

- **Fishing minigame** — cast, wait for the bite ("!"), then reel: hit the
  moving marker inside the green zone before the line tension runs out.
  Difficulty is data-driven: fish behavior sets marker speed, rarity sets
  hits needed and escape time, your rod eases both.
- **Three biomes on one map** — the central **Lake**, the eastern **River**
  (cross it at the ford) and the southern **Sea**. Each biome has its own
  species pool, from common Roach to the secret Kraken Spawn.
- **Day/night cycle & weather** — one real second = one in-game minute.
  Many fish prefer a specific time of day and weather; storms wake legends.
- **RPG progression** — XP, levels, energy, money. Each level grants a
  **skill point** for the skill tree (press `K`):
  - *Rod Mastery* — longer bite window, wider reel zone, stronger line
  - *Fortune* — rarer fish, better sell prices, bigger fish bag
  - *Vitality* — more energy, cheaper casts, faster regen
- **Timed buffs** — Fish Frenzy pickups hidden on the map, Lucky Charm and
  Strong Coffee sold by the merchant. Active buffs show in the HUD.
- **Quests & achievements** — a quest chain from the old man by the lake,
  plus achievement popups for milestones.
- **Shop economy** — sell your catch, buy rod tiers (Old → Birch → Carbon →
  Master), bait packs and consumables.
- **A world worth exploring** — a secret grove with a hidden spring, a
  teleport to an island in the sea, ancient ruins with a healing spring and
  a trap pit, a forest maze and a hidden clearing beyond the river.

## Controls

| Key | Action |
|-----|--------|
| `W A S D` | Move |
| `F` | Cast / hook / reel (near water) |
| `Enter` | Talk to NPC, confirm |
| `I` | Inventory |
| `K` | Skill tree |
| `B` | Cycle bait |
| `P` | Pause |
| `Esc` | Close screen |

## Getting started

**Requirements:** JDK 19+, Maven.

```bash
mvn compile
java -cp "target/classes;<path-to>/jlayer-1.0.1.jar" by.RIP.Main
```

Entry point: `by.RIP.Main` (opens a 768×576 window).
The easiest way is to run `Main` straight from your IDE.

> **Note:** sound playback (`RecordPlayer`) currently uses absolute paths to
> `src/main/resources/sound`, so sounds only work when running from the
> project checkout.

## Project structure

```
src/main/java/by/RIP/
├── Main.java            # entry point
├── achievement/         # achievement tracker
├── collision/           # tile & entity collision
├── entity/              # player and NPCs (old man, merchant)
├── fishing/             # minigame, species registry, rods, bait, biomes
├── game/                # in-game clock, day/night, weather
├── object/              # world objects (pickups, hearts, ...)
├── player/              # stats (XP/energy/money) and inventory
├── quest/               # sequential quest chain
├── shop/                # merchant logic
├── skill/               # skill tree and timed buffs
├── sound/               # mp3 playback (JLayer)
├── tile/                # tile set and map rendering
├── tryer/               # engine core: GamePanel, UI, input, events
└── newGame/             # experimental jMonkeyEngine prototype (separate)

src/main/resources/
├── maps/map.txt         # 50x50 world map (tile ids)
├── tiles/ player/ npc/  # sprites
├── object/ fish/
├── sound/               # music and SFX
└── font/
```

## The world map

The map is a plain-text 50×50 grid of tile ids (`maps/map.txt`).
Water placement defines the fishing biomes:

- rows ≥ 36 → **Sea** (south coast and the island)
- columns 34–40 → **River** (the eastern river band)
- everything else → **Lake**

Points of interest: the village plaza (spawn), the central lake, the river
ford, the NE ruins (healing spring, trap, a buff pickup), the NW secret
grove (pond + teleport to the sea island) and a hidden clearing in the
eastern woods.

## Tech notes

- Pure Swing/AWT rendering at 60 FPS on a single game thread.
- Fish species are defined as data in `FishSpeciesRegistry` — spawn chance
  is a weighted lottery modified by rarity, time, weather, rod luck, bait
  attraction, skills and buffs.
- `newGame/PirateGame.java` is an unrelated jMonkeyEngine experiment and is
  not part of the fishing game.

## Roadmap

- Save/load (the title screen's LOAD GAME slot)
- Merchant sprite (currently reuses the old man)
- Splash/ripple particle sprites for fishing
- Classpath-based sound loading
