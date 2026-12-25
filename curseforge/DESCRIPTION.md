# Poisonous Potato Update: Hotbar Crash Fix

**A client-side companion fix for [Poisonous Potato Update](https://www.curseforge.com/minecraft/mc-mods/reimagining-potatoes) 0.2.02a.**

This mod is a companion to Poisonous Potato Update — it patches one client crash in that mod and
does nothing else. It is **not** a fork, a port, or a replacement, and it contains none of the
upstream mod's code or assets.

**Where this fix comes from:** it was made for the
[Integrated Boogaloo](https://www.curseforge.com/minecraft/modpacks/integrated-boogaloo) modpack by
Vonix Network, where this crash closed players' clients during server joins and reconnects. The
fix repairs it on the player's own client: the server does not need it. It works in any pack (or
standalone) running the same Poisonous Potato Update build on NeoForge 1.21.1.

---

## The crash

```
java.lang.NullPointerException: Cannot invoke "net.minecraft.world.entity.player.Player.getInventory()" because "player" is null
  at net.minecraft.client.gui.Gui.handler$kba000$reimaginingpotatoes$renderItemHotbar(Gui.java:12506)
  at net.minecraft.client.gui.Gui.renderItemHotbar(Gui.java:655)
  at net.minecraft.client.gui.Gui.renderHotbar(Gui.java:555)
  ...
  at net.minecraft.client.Minecraft.runTick(Minecraft.java:1195)
```

The game closes while it draws the hotbar — typically during a server join, a disconnect/reconnect
transition, or while spectating a non-player entity. Every retry while that situation repeats can
close the client again. **The server is fine**: this is purely client-side, so a client-side patch
fixes it completely.

## Why it happens

Poisonous Potato Update 0.2.02a injects code at the **tail end of** Minecraft's
`Gui.renderItemHotbar` method. That injected tail runs on every call and grabs the "camera player"
without checking it. When the camera is not a player — briefly true while connecting, leaving, or
spectating a mob — that value is `null`, and the injected code dereferences it. Vanilla guards its
own code against exactly that; the tail injection runs after that guard and has none of its own.

## What this fix does

- Ships a replacement copy of the upstream mod's mixin configuration with the crashing handler
  (`client.GuiMixin`) removed, so the null dereference is never applied.
- Reimplements the same feature safely — the held hotbar slot still gets the mod's `HOVERED`
  marker while a player is present — but returns early when there is no camera player.
- Leaves every other Poisonous Potato Update mixin untouched; the replaced configuration differs
  from the upstream file by that single removed entry.
- Copies nothing from Poisonous Potato Update and never loads server-side.

## Requirements

- **Minecraft 1.21.1**, **NeoForge 21.1.x**
- **Poisonous Potato Update 0.2.02a** (NeoForge build). The jar refuses to load without it, and
  pins that exact version range (`[0.2.02a, 0.2.03)`) on purpose.
- **Client only.** Do not install on the server.

## Do not update Poisonous Potato Update while this is installed

This fix replaces the upstream mod's mixin list. If Poisonous Potato Update releases a newer build,
remove this jar and check whether the crash was fixed upstream first. The pinned version range
makes a mismatched build stop with a clear missing-dependency error instead of silently losing
new upstream mixins.

## Installing

Drop the jar in your client's `mods/` folder next to Poisonous Potato Update 0.2.02a. Start the
game; the log will show:

```
[potatohotbarguardbqa4] reimaginingpotatoes.mixins.json resolves to ...potatohotbarguardbqa4....jar!/reimaginingpotatoes.mixins.json (ours, ...)
```

If you instead see `UPSTREAM - FIX NOT IN EFFECT`, something else is shadowing the config — report
it with your log.

## Notes

- The mod id is `potatohotbarguardbqa4`. The suffix is a deliberate technical requirement (it
  makes the mod's resource load before the upstream config); it does not affect gameplay.
- No gameplay change, no new blocks/items, no config files.

## Links

- Source: https://github.com/Vonix-Network/potatohotbarguard
- Issues: https://github.com/Vonix-Network/potatohotbarguard/issues
- Upstream mod: https://www.curseforge.com/minecraft/mc-mods/reimagining-potatoes
- Modpack: https://www.curseforge.com/minecraft/modpacks/integrated-boogaloo

## Credits

Poisonous Potato Update by **nNined**. This is an unofficial community patch, not affiliated
with or supported by the upstream author. Licensed LGPL-3.0-or-later (matching the upstream mod's
declared license).
