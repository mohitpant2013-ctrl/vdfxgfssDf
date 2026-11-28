# CleanConnect (Minecraft Forge 1.16.5)

Lightweight, 100% automatic client-side Forge 1.16.5 mod built for low-end PCs (such as Intel Core i3-380M) to fix multiplayer and BungeeCord / Velocity / ViaVersion proxy issues.

## What It Automatically Fixes
1. **BungeeCord / Velocity Handshake Bypass:** Strips the `\0FML2\0` Forge marker on outgoing handshakes so proxy networks treat your client like vanilla 1.16.5 without stalling on mod-list or version negotiation.
2. **Overlapping Connections & Cache Bleed (MC-76663):** Automatically disconnects any leftover `NetworkManager` before opening a new connection and purges chat, boss bars, scoreboards, tab-list entries, and `ClientWorld` memory when leaving or switching servers.
3. **Stuck "Loading terrain..." Screen:** Automatically closes `DownloadTerrainScreen` after 20 ticks (1 second) so ViaVersion cross-version servers never trap you on the terrain screen.
4. **Cross-Version Packet Crash Shield (MC-185901):** Catches `DecoderException`, `IndexOutOfBoundsException`, and `NullPointerException` in `NetworkManager` so malformed packets from 1.21+ servers log a quiet warning instead of kicking or freezing your client.
5. **Memory Cleanup (MC-129057):** Clears world caches and runs `System.gc()` on disconnect to keep RAM usage low.

## How to Compile into a `.jar`
1. Make sure **Java 8 (JDK 8)** is installed (required for Forge 1.16.5 Gradle builds).
2. Extract this zip into a folder and open a terminal/Command Prompt inside that folder.
3. Run:
   - **Windows:** `gradlew.bat build`
   - **Linux/macOS:** `./gradlew build`
4. Find your compiled mod in `build/libs/cleanconnect-1.0.0.jar` and drop it into your `.minecraft/mods` folder.
