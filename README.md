# YU+

**YU+** is a client-side utility and PvP modification for **Minecraft 1.8.9 (Minecraft Forge)**.

This project is a rebranded and maintained continuation of the Raven B++ KV Edition codebase. It preserves the original project's history and contributor attribution; see [LICENSE](LICENSE) for the applicable license terms.

## Project status

YU+ is under active maintenance. The current development branch is focused on a safe rebrand, build reproducibility, compatibility, stability, and targeted performance improvements. Features are not considered verified until they have been built and tested in-game.

## Requirements

- Minecraft 1.8.9
- Minecraft Forge 1.8.9-11.15.1.2318
- Java 8 (required by the legacy ForgeGradle toolchain)

## Build from source

1. Clone this repository.
2. Install a 64-bit JDK 8 and make sure `JAVA_HOME` points to it.
3. Open a terminal in the repository root.
4. Run the Gradle wrapper:

   **Windows**
   ```bat
   gradlew.bat build
   ```

   **Linux / macOS**
   ```bash
   ./gradlew build
   ```

5. Find the generated JAR in `build/libs/`.

The project currently uses the legacy ForgeGradle 2.1 / Gradle 4.7 toolchain. Do not use a modern Gradle installation in place of the wrapper. A successful build still needs to be confirmed in a Java 8 environment.

## Install

1. Install Minecraft Forge for 1.8.9.
2. Build YU+ from source (or use a release once one is published).
3. Place the generated YU+ JAR in your Minecraft `mods` directory.
4. Launch the Forge 1.8.9 profile.

No YU+ release artifact is published by this development change yet.

## Upstream and attribution

YU+ is derived from the [Raven B++ KV Edition repository](https://github.com/Eccys/raven-bplus-kv). Original project contributors and license notices are retained. The upstream community link is [Raven B++ Discord](https://discord.gg/UqJ8ngteud).

## Contributing

Please include the Minecraft/Forge version, Java version, reproduction steps, and a relevant crash log when reporting a bug. Stability fixes should avoid changing module behavior unless the change is intentional and documented.

## License

See [LICENSE](LICENSE).
