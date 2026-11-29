# RePlant

A Paper plugin that harvests ripe crops broken with a hoe and plants them again.

Tested on Paper 26.2 – 26.3, with Java 25.

## What it does

Break a crop while holding a hoe (any item in the `minecraft:hoes` tag, so a datapack can add more) in your main hand:
- **Ripe:** it drops what it drops in vanilla, Fortune included, and is planted again at its first stage.
- **Not ripe yet:** it does not break, and nothing is said.

Without a hoe, crops break as in vanilla. Each player can turn all of this off for themselves with `/replant toggle`;
it starts on, and the choice is saved with the player, so it lasts across reconnects and restarts.

Planting again costs one seed. It is taken from the drops first and, if they have none, from your inventory: any slot,
the off hand included, and only seeds that are not renamed or otherwise changed. With no seed, the action bar says so
and the crop is not planted again.

| Crop | Seed | Notes |
|---|---|---|
| Wheat | Wheat Seeds | |
| Carrots | Carrot | |
| Potatoes | Potato | |
| Beetroots | Beetroot Seeds | |
| Nether Wart | Nether Wart | |
| Cocoa | Cocoa Beans | Keeps the side of the log it grew on. |
| Torchflower | Torchflower Seeds | Only on farmland: a torchflower planted elsewhere is decoration and breaks as in vanilla. The flower never drops seeds, so the seed always comes from the inventory. |
| Pitcher Plant | Pitcher Pod | Planted again in its lower block, whichever half breaks. It never drops a pod when ripe, so the pod always comes from the inventory. |
| Pumpkin and melon stems | | Only protected: a hoe does not break them, attached to their fruit or not. |

RePlant does nothing for players in creative mode: a hoe breaks any crop as in vanilla. It also leaves alone a break
that another plugin cancels, such as one in a protected area, and one whose drops another plugin cancels or turns off.

## Installation

1. Put `RePlant.jar` in the server's `plugins/` folder.
2. Start the server. RePlant writes `config.yml` and `lang/` in `plugins/RePlant/`.

## Commands and permissions

| Command | What it does | Permission | Default |
|---|---|---|---|
| `/replant` | Shows the hoe gesture and the commands you can use | `replant.command.help` | everyone |
| `/replant toggle` | Turns harvesting with a hoe on or off for whoever runs it (a player, also through `/execute as`) | `replant.command.toggle` | everyone |
| `/replant reload` | Reads `config.yml` and the language file again | `replant.command.reload` | op |

`/replant` can be typed by anyone with one of the three command permissions, so a player who only has
`replant.command.toggle` still finds `/replant toggle`. Without `replant.command.help`, `/replant` alone answers that
they don't have permission instead of showing the help.

| Permission | What it allows | Default |
|---|---|---|
| `replant.harvest` | Harvesting and planting again with a hoe, and the protection of unripe crops. Without it, a hoe breaks crops as in vanilla. | everyone |

| Group | Grants |
|---|---|
| `replant.use` (everyone) | `replant.harvest`, `replant.command.help` and `replant.command.toggle` |
| `replant.admin` (op) | `replant.command.reload` |
| `replant.*` (op) | `replant.use` and `replant.admin` |

## Configuration

`config.yml`, which `/replant reload` applies:
- `language`: the file in `lang/` that messages come from, `en_US` or `es_ES`, or a copy of your own.
- `crops`: the crops RePlant takes care of, all of them by default: `wheat`, `carrots`, `potatoes`, `beetroots`,
  `nether-wart`, `cocoa`, `torchflower`, `pitcher`, `pumpkin-stem` and `melon-stem`. One left out breaks as in
  vanilla. An unknown name is reported in the console and ignored. An empty list counts as invalid: it is reported and
  every crop is on.

Messages are [MiniMessage](https://docs.advntr.dev/minimessage/format.html) in its default, non-strict mode: a tag
that is misspelled or unknown shows up as plain text. A message with a legacy `§` color code is reported in the
console when it loads, and the plugin's own text is used instead.

`/replant reload` says how many warnings it logged and how long it took. When it fails, the error is in
a hover over the message, which Bedrock players do not see: they find it in the console.

## Building

```
./gradlew build
```

The jar is `plugin/build/libs/RePlant-<version>.jar`. `./gradlew runServer` starts a Paper 26.3 test server with the
plugin, and `./gradlew runServerMinimum` a Paper 26.2 one.

## License

RePlant is licensed under the GNU General Public License v3.0 only (`GPL-3.0-only`). See [LICENSE](LICENSE).
