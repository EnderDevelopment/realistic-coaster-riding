# Realistic Coaster Riding — Minecraft Mod

Realistic Coaster Riding is a Minecraft Fabric mod for 1.21.11 that makes riding roller coasters feel like sitting in a real one. It adds a dedicated coaster cart entity based on vanilla rail physics, with smooth visual pitching and rolling of the cart body on slopes and banked turns, while the passenger camera stays fully player-controlled at all times. Multiple passengers each get their own fixed, non-overlapping seat, riders lean and follow the cart naturally without clipping into each other, and the game never rotates the rider's view — only the player's mouse can change the camera direction.

## Install

1. Install the Fabric Loader for Minecraft 1.21.11 (Fabric Loader 0.20.1 or newer is required).
2. Install Fabric API (any recent version compatible with 1.21.11).
3. Install Java 21 or newer.
4. Download the mod JAR file.
5. Place the JAR into your Minecraft `mods` folder:
   - Windows: `%appdata%\.minecraft\mods`
   - Linux: `~/.minecraft/mods`
   - macOS: `~/Library/Application Support/minecraft/mods`
6. Launch the game with the Fabric 1.21.11 profile.

## Use

1. Create or enter a world and build a rail track as usual (regular minecart rails, powered rails for boost, etc.).
2. Obtain a Coaster Cart:
   - If the mod or your data pack provides a spawn egg / summon item, use it; otherwise run `/summon coastermod:coaster_cart` and place it on a rail, or pick-place it using the minecart pick item it provides.
3. Right-click the cart to sit in it. You keep full camera control — moving your mouse is the only way to look around; the cart never turns your view, even in drops, banked corners, corkscrews or inversions.
4. Other players (or compatible entities) can right-click the same cart to fill the remaining seats — up to 4 riders, each at a fixed seat position (two bottom seats and two upper seats).
5. Ride the track. The cart body tilts smoothly with the track slope and banking, and passengers stay seated at their own positions without overlapping.
6. To exit, use the normal dismount key (Shift by default). You will be placed beside the cart in a free space.

Tips:
- The cart keeps vanilla minecart speed and gravity; use powered rails to design ride intensity.
- Do not modify the cart's passenger seating behavior; seats are assigned automatically in boarding order.

---

More Minecraft mod projects by EnderDevelopment: https://github.com/EnderDevelopment

Project page: https://dash.enderdevelopment.com/community/3d52cc7e-0d10-4d54-ac67-c4f9a420e9e7?utm_source=github&utm_medium=readme&utm_campaign=auto_publish&utm_content=3d52cc7e-0d10-4d54-ac67-c4f9a420e9e7
