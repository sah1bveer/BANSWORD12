# Ban Sword (Fabric, Minecraft 26.3)

## How it plays
1. Any player who dies drops their head (with their skin).
2. Put a sword in the LEFT anvil slot and 2+ heads of the SAME player in the RIGHT slot. Output: a Ban Sword bound to that player (10 levels by default).
3. Kill that player with the Ban Sword in your main hand: they are BANNED (vanilla /ban) or cast into LIMBO (forced spectator, survives relogs). Set in config.
4. To free them, collect 2 heads of the player who banned them. Hold the heads and right-click (air, or sneak + right-click on a block). The banner's most recent victim is freed.

Config: `config/bansword.json` (created on first launch). Ledger of bans: `config/bansword_ledger.json`.

## Build
1. Install JDK 25.
2. Open this folder in IntelliJ IDEA (it will create the Gradle wrapper and sync), OR run `gradle wrapper --gradle-version 9.7.1` once, then `./gradlew build`.
3. Jar appears in `build/libs/` (use the one WITHOUT -sources). Put it in `mods/` with Fabric API for 26.3.
4. To test in dev: `./gradlew runServer` (accept the EULA in run/eula.txt).

## If the build fails
Paste me the error. Most likely spots: `Items.applySkin` (profile API), the mixin shadow field names in `AnvilMenuMixin`, or version numbers in gradle.properties.
