# Frame Governor (Minecraft 1.21.11, Fabric) - untested source

## Build on your PC
1. Install JDK 21 and Gradle 9.2.1.
2. In this folder run: gradle build
3. Copy build/libs/framegovernor-1.0.0.jar (not the -sources one) into mods.

## Build on GitHub
Upload the folder contents to a new repository, including the hidden .github folder.
Open Actions, wait for "build", and download the "framegovernor" artifact.

## Settings
config/framegovernor.properties (created on first launch; restart after editing).
Set targetFps no higher than your FPS limit or monitor refresh rate with VSync.
