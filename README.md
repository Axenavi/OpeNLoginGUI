# OpeNLoginGUI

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

1. Download `OpeNLoginGUI-1.2.jar` from the [latest release](https://github.com/Axenavi/OpeNLoginGUI/releases/latest).
2. Copy it into your server's `plugins` folder, next to OpeNLogin.
3. Restart the server.

To build it yourself, run `mvn package`. The jar is created in `target`.

## Command

| Command | Permission | Default | What it does |
| --- | --- | --- | --- |
| `/resetpassword <player>` | `openlogingui.reset` | Operators | Deletes a player's password, so they choose a new one when they next join |

## License

[MIT](LICENSE)
