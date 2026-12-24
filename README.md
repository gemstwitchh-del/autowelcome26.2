# Auto Welcome (Fabric, Minecraft 26.2, client-side)

## Build
1. Install JDK 25.
2. In this folder run `gradlew.bat build` (Windows) or `./gradlew build` (Mac/Linux). The first run downloads Minecraft.
3. Copy `build/libs/autowelcome-1.0.0.jar` into your `mods` folder, along with Fabric API for 26.2.

## Use
- `/autowelcome` shows the status; `/autowelcome on` and `off` toggle it.
- `config/autowelcome.json`: `enabled`, `servers` (default `toxiss.net`; `[]` = all), `debug`.
  Run `/autowelcome reload` after editing.
- `config/autowelcome-welcomed.txt` lists who has been welcomed. Each name is welcomed once per server address.

## If it doesn't fire
Set `debug` to true, reload, wait for a new player, then search `logs/latest.log` for `Server message:`.
Those lines show exactly what the server sends.
