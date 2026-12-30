# Dynamic Crosshair for Minecraft 1.7.10 (Forge)

This directory contains a standalone Forge 1.7.10 backport of Dynamic Crosshair. It uses the
legacy ForgeGradle 1.2 toolchain and Java 8, and is intentionally kept separate from the modern
Stonecutter multi-version build at the repository root.

## Features

- Changes the crosshair based on the targeted block/entity and the held item.
- Supports the built-in crosshair styles and custom PNG crosshairs from
  `config/dynamiccrosshair/crosshairs/`.
- Uses the `dynamiccrosshair.cfg` Forge configuration file with the same options and defaults as
  the modern mod (general visibility, crosshair policies, styles, modifiers and tweak lists).
- Hides the crosshair with open screens and filled maps, supports centered crosshair rendering,
  debug-screen handling and third-person rendering.
- Works entirely client-side.

1.7.10 does not have offhands, shields, spyglasses, or several newer blocks/items/entities; those
parts of the modern logic are naturally absent or retained only as configuration compatibility.

## Building

Requirements: JDK 8 and Gradle 2.14.1 (ForgeGradle 1.2 does not support Java 17+ or Gradle 8).

Download and extract Gradle 2.14.1, then point `GRADLE` at its `bin/gradle` executable:

```sh
cd legacy/1.7.10-forge
GRADLE=/path/to/gradle-2.14.1/bin/gradle
"$GRADLE" setupCIWorkspace
"$GRADLE" build
```

The mod jar is written to `build/libs/`.

> Note: `build.gradle` overrides the retired `s3.amazonaws.com/Minecraft.Download` URLs used by
> ForgeGradle 1.2 with Mojang's current launcher metadata/CDN URLs. If ForgeGradle asks for assets
> while setting up a development workspace, the same replacement approach applies to the
> `getAssetsIndex` task.
