# Team Ping 26.2 port workspace

This is a migration workspace reconstructed from the supplied Team Ping 1.3.0 / Minecraft 1.21.11 JAR and its decompiler ZIP. No original Git repository was required.

## Target toolchain

- Minecraft 26.2
- Fabric Loader 0.19.3
- Fabric API 0.161.2+26.2
- Fabric Loom 1.17.21
- Gradle 9.5.1 or newer compatible 9.6.x
- Java 25

## Important: this is not yet a working mod JAR

The Java files are decompiler output from the 1.21.11 binary. They still contain intermediary identifiers such as `net.minecraft.class_310` and `method_1551`. Minecraft 26.2 uses unobfuscated named game classes, so these identifiers must be migrated to the 26.2 API. The five mixins also need their target classes, methods, descriptors, and injection points revalidated. Merely changing `fabric.mod.json` would create a broken mod, so no falsely labelled JAR is included.

## Preserved

- All decompiled Java source files from the supplied archive
- All original Team Ping textures, language resources, sound metadata, and icon
- Original package structure and feature implementation
- Updated target metadata and a 26.2 Fabric Loom project configuration

## Required before a real JAR can be built

1. Migrate every `class_*`, `method_*`, and `field_*` reference in the Java source to the named 26.2 Minecraft API.
2. Update any changed Fabric API imports and event signatures.
3. Rebuild and validate the five mixins against 26.2 bytecode.
4. Compile with Java 25 / Loom 1.17 and resolve compiler errors.
5. Launch a 26.2 Fabric client and test team invites, pings, HUD, wheel, markers, sounds, settings, and disconnect/reconnect behavior.

## Build

Use Java 25 and Gradle 9.5.1+ compatible with Loom 1.17.21. Run `gradle build` after completing the migration above. The current source is intentionally preserved for migration and is expected to fail compilation until those mappings and API changes are completed.
