<img src="assets/icon.png" width="128" alt="">

# OpeNLoginGUI

[![Build](https://github.com/Axenavi/OpeNLoginGUI/actions/workflows/build.yml/badge.svg)](https://github.com/Axenavi/OpeNLoginGUI/actions/workflows/build.yml)

A Paper plugin that adds an in-game password screen to servers running OpeNLogin, so players can log in and register without typing a command in chat.

## How it works

One second after a player joins, the plugin opens an anvil screen:

- **Registered players** enter their password to log in.
- **New players** choose a password, then enter it again to confirm.

Passwords are handled by OpeNLogin, so its own rules still apply: a wrong password kicks the player, and the login screen opens again when they rejoin. If a new password is refused, for example because it is too short, the player is asked again.

The screens stay closed until an admin has finished OpeNLogin's first-run setup in chat.

## Requirements

- Paper 1.21.4 or newer (tested on 1.21.4, 26.3 and 26.4.1)
- Java 21 for Paper 1.21, or Java 25 for Paper 26
- The [OpeNLogin](https://github.com/nickuc-com/OpeNLogin) plugin (tested with 1.6.7 and 2.0.0-alpha.0)

## Install

1. Download the `OpeNLoginGUI` jar from the [latest release](https://github.com/Axenavi/OpeNLoginGUI/releases/latest).
2. Copy it into your server's `plugins` folder, next to OpeNLogin.
3. Restart the server.

To build and test it yourself, run `mvn package`. The jar is created in `target`.

## Commands

| Command | Permission | Default | What it does |
| --- | --- | --- | --- |
| `/resetpassword <player>` | `openlogingui.reset` | Operators | Deletes a player's password, so they choose a new one when they next join |
| `/openlogingui reload` | `openlogingui.reload` | Operators | Applies changes to `config.yml` without a restart. If the file has a mistake, the old settings stay. |

## Configuration

Edit `plugins/OpeNLoginGUI/config.yml`, then run `/openlogingui reload`:

| Setting | Default | What it does |
| --- | --- | --- |
| `check-for-updates` | `true` | Looks for a newer version when the server starts. |

## Update notices

On startup, the plugin looks at this repository's latest release page. If there is a newer version, it says so in the console and to players with `openlogingui.update` (operators by default). It never downloads anything.

## Statistics

This plugin uses [bStats](https://bstats.org/plugin/bukkit/OpeNLoginGUI/36214) to count anonymously how many servers run it. To turn that off for all your plugins, set `enabled` to `false` in `plugins/bStats/config.yml`.

## License

[MIT](LICENSE)
