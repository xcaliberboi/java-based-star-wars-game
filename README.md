# Star Wars: Galactic Rebellion (16-Bit)

A 16-bit Star Wars-themed 2D/3D-perspective arcade space shooter built in Java (Swing / Java2D) as a college Java mini-project.

## Screenshots

### Rebel Hangar (Ship Selection)
![Rebel Hangar Ship Selection](images/startscreen.png?raw=true "Rebel Hangar Ship Selection")

### Sector 1: Tatooine Orbit (Millennium Falcon)
![Sector 1 Gameplay](images/game.png?raw=true "Sector 1 Gameplay")

### Sector 6: Death Star Boss Battle (X-Wing)
![Death Star Boss Battle](images/deathstar-boss.png?raw=true "Death Star Boss Battle")

### Pause & Game Over Screens
| Pause Menu | Game Over |
| :---: | :---: |
| ![Pause Menu](images/pausmenu.png?raw=true "Pause Menu") | ![Game Over](images/gameover.png?raw=true "Game Over") |

## Features
- **3 Playable Rebel Starships** (selectable in the Hangar):
  - **Millennium Falcon**: Balanced freighter with *Deflector Pulse* (clears enemy lasers + brief shield)
  - **X-Wing Starfighter**: Twin wingtip lasers with *Proton Torpedo* (twin piercing heavy bolts)
  - **A-Wing Interceptor**: Ultra-fast rapid-fire ship with *Hyper-Burst* (5-way spread + speed boost)
- **9 Star Wars Sectors & Boss Battles**: Battle TIE Fighters, TIE Interceptors, and Star Destroyers across 9 sectors, including **Darth Vader's TIE Advanced** (Sector 3), **The Death Star** (Sector 6), and **Death Star Overlord** (Sector 9).
- **3D-Perspective Space Environment**: Z-projected 3D starfield with hyperspace trails, volumetric 3D-shaded planets with tilted rings, rotating asteroids, and a 3D perspective trench grid.
- **16-Bit Pixel Art & Synthesized Retro Audio**: Custom programmatic 16-bit pixel-art sprites and synthesized sound effects (`javax.sound.sampled`) with zero external audio dependencies.

## Controls
- `W A S D` / `Arrow Keys`: Move (moving left/right flips ship direction to shoot forward or backward)
- `Space`: Fire lasers
- `E` / `Shift`: Activate ship Special Ability
- `P`: Pause / Resume
- `M`: Pause Menu
- `S`: Mute / Unmute sound effects

## Compile & Run
From the project root (`space-adventure-main`):

```powershell
$files = Get-ChildItem -Recurse -Filter *.java src | ForEach-Object { $_.FullName }
javac -d bin $files
Copy-Item -Path src/sprites -Destination bin/ -Recurse -Force
java -cp bin game.SpaceAdventure
```
