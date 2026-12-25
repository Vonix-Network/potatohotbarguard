**Client crashing while the hotbar draws on a join or reconnect? This is the fix.**

**What's wrong**
Poisonous Potato Update 0.2.02a injects code at the **tail end of** Minecraft's `Gui.renderItemHotbar`. That tail grabs the "camera player" without checking it — vanilla guards its own rendering with a null check, but the tail injector runs after that guard and has none. Whenever the camera isn't a player (briefly true while connecting, leaving, or spectating a mob) it throws `NullPointerException: Cannot invoke "Player.getInventory()" because "player" is null` on the render thread and the client closes. The server never crashes.

**How the fix works**
A tiny companion mod shadows the upstream mixin config with the crashing handler (`client.GuiMixin`) removed, and reimplements the same hotbar `HOVERED` marker safely: it returns early when there's no camera player. Every other Poisonous Potato Update mixin is untouched; nothing from the mod is copied or bundled.

**Do you need to install it?**
Yes if you hit this crash — it's **client-side**. The server does not need it and players without it are unaffected.

**Install**
1. Download `potatohotbarguardbqa4-1.21.1-1.0.0.jar` (attached)
2. Drop it in your `mods` folder next to Poisonous Potato Update 0.2.02a
3. Restart the game — no config, no server change

**Requirements:** Minecraft 1.21.1 · NeoForge 21.1.x · Poisonous Potato Update 0.2.02a exactly (don't update it while this is installed — the jar pins 0.2.02a and stops with a clear error on any other build)

**Download / source:** https://github.com/Vonix-Network/potatohotbarguard/releases/tag/v1.21.1-1.0.0
**SHA-256:** `198ebc4fc13b063fd70a21b8cdca34ef3843bab23be635e2e0635ffe9370ff96`

Found a crash this doesn't cover? Open a support ticket — screenshots of the error help a lot. 💜

Minecraft 1.21.1 · NeoForge 21.1.x · client-side fix
