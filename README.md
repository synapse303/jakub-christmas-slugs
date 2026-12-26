# Jakub and the Christmas slugs

A Christmas platform game. Jakub runs, jumps and fires his foam blaster at slugs that shoot Santa hats, collects Skittles, eats chips for power-ups and beats a boss at the end of each level.

## Play

**[▶ Click to play](https://synapse303.github.io/jakub-christmas-slugs/)** on a phone or computer.

**[Download the Android app](https://github.com/synapse303/jakub-christmas-slugs/raw/main/JakubSlugs.apk)** for a tablet or phone (Android 7 or later). It works offline. Open the downloaded file and, if asked, allow your browser to install unknown apps.

To play offline on a computer, download `index.html` and open it in a browser. There is nothing to install or build.

| Action | Keyboard | Phone |
| --- | --- | --- |
| Move | Arrow keys, or A and D | Left and right buttons |
| Jump | Space, up arrow or W | Jump |
| Fire | X, K or J (hold to keep firing) | Fire |
| Pause | P or Esc | Pause button |

## Levels

1. The living room: Baron Von Slime
2. The snowy garden: Pudding Slug
3. The sweet factory: King Slug
4. Megalodon Bay: Turbo Slug, who lives inside a giant megalodon and has a speed attack
5. The midnight rooftops: Sleigh Slug
6. The slug moon: Astro Slug, with low gravity

## Chip power-ups

- Plain chips: two extra hearts
- Ketchup chips: triple shot for 15 seconds
- Cheesy chips: nothing can hurt you for 9 seconds

Every 40 Skittles also earns an extra heart, up to six hearts.

## Changing the game

Everything is in `index.html`: plain JavaScript drawn on a canvas, with sound from Web Audio. The two display fonts come from Google Fonts, with system fonts as a fallback.

- **Level layouts:** the `S` object holds each section as a text map, with a key to the symbols above it. Every row in a section must be the same length.
- **Level order, boss names and boss health:** the `LV` array.
- **Player hearts, speed and jump:** `load()` sets the starting hearts, and `step()` holds the movement.
- **What the slugs say:** the `SAY` object. Lines appear in speech bubbles and are read aloud if the device has a voice.
- **Boss behaviour:** the `boss()` function.

Progress and best scores are saved in the browser's local storage.

## Building the Android app

`android/` holds a small app that shows `index.html` full screen, with no internet permission. `android/build.sh` builds and signs `JakubSlugs.apk`; its first lines list what it needs. Raise `VERSION` for each release and sign with the same key, or the update won't install over the old app. The key is not in this repo.
