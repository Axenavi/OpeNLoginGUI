# OpeNLoginGUI

A Paper plugin that adds an in-game password screen to servers running OpeNLogin, so players can log in and register without typing a command in chat.

## How it works

One second after a player joins, the plugin opens an anvil screen:

- **Registered players** enter their password to log in.
- **New players** choose a password, then enter it again to confirm.

Passwords are handled by OpeNLogin. This plugin only provides the screens.

## Requirements

- Paper 1.21.4
- Java 21 to run the server
- The OpeNLogin plugin

## Install

1. Build the plugin with `mvn package`.
2. Copy `target/OpeNLoginGUI-1.0.jar` into your server's `plugins` folder, next to OpeNLogin.
3. Restart the server.

## Command

| Command | Permission | Default | What it does |
| --- | --- | --- | --- |
| `/resetpassword <player>` | `openlogingui.reset` | Operators | Resets a player's password |

## Known issues

- A player's XP level is set to 1 when a password screen opens.
- After a wrong password, the screen closes and does not reopen until the player rejoins.

## License

[MIT](LICENSE)
