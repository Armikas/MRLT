# MRLT - Multi-channel Redstone Level Transmitter

## *Control your Create and Aeronautics contraptions from the pilot's seat or from across the world: one handheld transmitter, 15 named channels, every redstone level.*

A Minecraft mod for NeoForge that sends any of the 15 redstone levels wirelessly
from a handheld transmitter (**HTX**) to a bound receiver (**HRX**), at unlimited
distance while the receiver's chunk is loaded.

## Features

- 15 channels per HTX, one for each redstone level (1-15), each with its own
  name (up to 24 characters).
- A Quick Access channel per HTX, sent with a single key press.
- Several HTXs can control one HRX, and one HTX's settings are kept separately
  from another's.
- Server-authoritative: works in singleplayer, Open to LAN and on dedicated servers.
- Vanilla-only recipes; no other mods required.

## Requirements

- Minecraft 1.21.1
- NeoForge 21.1.219 or newer

## How to use

**Binding**
- Right-click an HRX with an unbound HTX to bind it.
- Shift + right-click with a bound HTX to unbind it (asks to confirm; channel
  names and Quick Access are cleared).

**Channel selector** (right-click with a bound HTX)
- Scroll: choose a channel
- Left-click: send the selected level
- Right-click on the highlighted channel: rename it (Enter or click outside to
  save, Esc to cancel)
- Shift + right-click on the highlighted channel: make it the Quick Access channel
  (marked with `#`)
- Space: send the Quick Access channel
- E, Esc or right-click elsewhere: close

The selector stays open after sending and does not pause the game. Results
appear in the status line at the bottom. Sending has a short cooldown: 2 seconds
for normal channels, 1 second for Quick Access.

The HRX outputs the received level as a short redstone pulse on all sides.

## Good to know

- **Chunk loading:** an HRX only receives while its chunk is loaded. MRLT does not
  load chunks itself; use a chunk loader from another mod for distant receivers.
- **Breaking an HRX:** it drops itself, but a re-placed HRX is a new receiver.
  Unbind the HTX and bind it again.
- **Copied HRXs:** HRX blocks copied with commands such as `/clone` keep the same
  identity, and all copies respond to the same HTX.

## Building from source

    gradlew build

The mod JAR is created in `build/libs`.

## License

Code is licensed under the MIT License; textures and other images are All Rights
Reserved. See [LICENSE.md](LICENSE.md). Build files from the NeoForge MDK remain
under its own license, see [TEMPLATE_LICENSE.txt](TEMPLATE_LICENSE.txt).