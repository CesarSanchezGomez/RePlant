# RePlant

A Paper plugin that harvests ripe crops broken with a hoe and plants them again.

Tested on Paper 26.2 – 26.3, with Java 25.

## Installation

1. Put `RePlant.jar` in the server's `plugins/` folder.
2. Start the server. RePlant writes `config.yml` and `lang/` in `plugins/RePlant/`.

## Commands and permissions

| Command | What it does | Permission | Default |
|---|---|---|---|
| `/replant` | Shows the commands you can use | `replant.command.help` | everyone |
| `/replant reload` | Reads `config.yml` and the language file again | `replant.command.reload` | op |

| Group | Grants |
|---|---|
| `replant.use` (everyone) | `replant.command.help` |
| `replant.admin` (op) | `replant.command.reload` |
| `replant.*` (op) | `replant.use` and `replant.admin` |

## Configuration

`config.yml`:
- `language`: the file in `lang/` that messages come from, `en_US` or `es_ES`, or a copy of your own.

Messages are [MiniMessage](https://docs.advntr.dev/minimessage/format.html) in its default, non-strict mode: a tag
that is misspelled or unknown shows up as plain text. A message with a legacy `§` color code is reported in the
console when it loads, and the plugin's own text is used instead.

`/replant reload` says how many values fell back to their default and how long it took. When it fails, the error is in
a hover over the message, which Bedrock players do not see: they find it in the console.

## Building

```
./gradlew build
```

The jar is `plugin/build/libs/RePlant-<version>.jar`. `./gradlew runServer` starts a Paper 26.3 test server with the
plugin, and `./gradlew runServerMinimum` a Paper 26.2 one.

## License

RePlant is licensed under the GNU General Public License v3.0 only (`GPL-3.0-only`). See [LICENSE](LICENSE).
