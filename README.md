# Corrupt Sword (Fabric 1.21.11, server-side)

UNCOMPILED / UNTESTED: written offline with no access to Minecraft/Fabric dependencies.
1. Confirm versions at https://fabricmc.net/develop and edit gradle.properties.
2. Build: install Gradle 8.14+ and JDK 21, run `gradle wrapper && ./gradlew build` -> build/libs/corrupt-sword-1.0.0.jar
3. Server: put the jar + Fabric API in `mods/`. Players need NO mod.
4. Optional looks: zip the contents of `resourcepack/` and host it via server.properties `resource-pack=` (+ `resource-pack-sha1`).
   Without it the sword appears as a glowing netherite sword named "Corrupt Sword".
5. As an OP (level 2+) run `/summoning the_corrupt_sword`. Only the summoner's own melee hits ban; bans go to vanilla banned-players.json (`/pardon` works).
If a Yarn name fails to compile on 1.21.11, check the Yarn javadoc for that class.
