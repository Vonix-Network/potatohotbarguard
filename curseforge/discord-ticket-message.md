Hey <@274371079655522305> — looked at your crash report. It's a null-pointer bug in **Poisonous Potato Update 0.2.02a**, not your setup: its hotbar mixin runs after Minecraft's own null check while the camera isn't a player (during connect/disconnect), and crashes the client when the hotbar draws.

I've made a small **client-side** fix jar. Put `potatohotbarguardbqa4-1.21.1-1.0.0.jar` (attached) into your `mods` folder next to Poisonous Potato Update 0.2.02a and restart the game. No server change, no gameplay change.

- Release + source: https://github.com/Vonix-Network/potatohotbarguard/releases/tag/v1.21.1-1.0.0
- SHA-256: `198ebc4fc13b063fd70a21b8cdca34ef3843bab23be635e2e0635ffe9370ff96`

Don't update Poisonous Potato Update while the fix is installed — it pins 0.2.02a and will stop with a clear error on any other build.
