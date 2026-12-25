# Poisonous Potato Update: Hotbar Crash Fix

A tiny **client-only companion fix** for **Poisonous Potato Update**
([reimagining-potatoes](https://www.curseforge.com/minecraft/mc-mods/reimagining-potatoes)) that
stops a crash in its hotbar mixin, so a player can fix it on their own client without the server
changing anything. It is not a fork or a replacement — Poisonous Potato Update is never bundled or
modified.

| | |
| --- | --- |
| **Mod id** | `potatohotbarguardbqa4` (the suffix is deliberate — see below) |
| **Version** | 1.0.0 (release `v1.21.1-1.0.0`) |
| **Artifact** | `potatohotbarguardbqa4-1.21.1-1.0.0.jar` |
| **Minecraft** | 1.21.1 |
| **Loader** | NeoForge 21.1.x |
| **Host mod** | Poisonous Potato Update 0.2.02a (NeoForge 1.21.1 build, required dependency, never bundled) |
| **Side** | Client-only — servers never need this jar |
| **License** | LGPL-3.0-or-later |
| **Made for** | The [Integrated Boogaloo](https://www.curseforge.com/minecraft/modpacks/integrated-boogaloo) modpack |

## The crash

```
java.lang.NullPointerException: Cannot invoke "net.minecraft.world.entity.player.Player.getInventory()" because "player" is null
  at net.minecraft.client.gui.Gui.handler$kba000$reimaginingpotatoes$renderItemHotbar(Gui.java:12506)
  at net.minecraft.client.gui.Gui.renderItemHotbar(Gui.java:655)
  at net.minecraft.client.gui.Gui.renderHotbar(Gui.java:555)
  ...
  at net.minecraft.client.Minecraft.runTick(Minecraft.java:1195)
```

It fires on the render thread while the HUD draws the hotbar — typically while the client is
leaving or joining a server (the camera entity is briefly not a player), or while spectating a
non-player entity. The crash report lists `Client Player Logout` counters climbing right before it.
**The server is fine** — it is a purely client-side crash, which is why a client-side patch can fix
it completely.

## Why it happens

Poisonous Potato Update 0.2.02a ships a client mixin
(`com.nine.reimaginingpotatoes.mixin.client.GuiMixin`) that injects at the **TAIL** of
`Gui.renderItemHotbar` and then does:

```java
Player player = this.getCameraPlayer();   // @Nullable
for (int m = 0; m < 9; m++) {
    ItemStack stack = player.getInventory().items.get(m);   // no null check
    ...
}
```

`Gui.getCameraPlayer()` returns `null` whenever the camera entity is not a player. Vanilla's own
method body guards against that with `if (player != null) { ... }`, so the body is simply skipped —
but a TAIL injector runs at the method's `return` instruction, **after** the skipped body, and
still filters on nothing. So every frame where the camera entity is null ends in a
NullPointerException on the render thread, and the client crashes.

## The fix

`potatohotbarguardbqa4` ships a replacement for the upstream mod's
`reimaginingpotatoes.mixins.json` with the unsafe `client.GuiMixin` entry **removed**, and
reimplements the same hotbar `HOVERED` flag refresh safely in its own mixin
(`ClientGuiMixin`), which returns early when `getCameraPlayer()` is null:

- The crashing injector is never applied — no TAIL handler runs with a null player.
- The feature the mixin existed for (marking the held hotbar stack with the mod's `HOVERED` data
  component) still works while a player is present.
- Every other Poisonous Potato Update mixin (client and common) stays exactly as the upstream
  config lists it; the shadow JSON differs from the upstream file only by that one removed entry.
- Nothing from Poisonous Potato Update is copied into this jar.

### Why the mod id is `potatohotbarguardbqa4`

FML's module class loader resolves a root resource such as `reimaginingpotatoes.mixins.json` by
walking its resolved modules in `HashMap` bucket order. To guarantee this jar's copy of the config
is the one read, the mod id is chosen so its spread hash lands in bucket 0
(`(h ^ (h >>> 16)) & 0xFFFF == 0`). The suffix is not cosmetic and must not be renamed without
re-running the boot test below. At startup the mod logs where the config resolved from, so a log
now proves whether the shadow is in effect:

```
[potatohotbarguardbqa4] reimaginingpotatoes.mixins.json resolves to .../potatohotbarguardbqa4-1.21.1-1.0.0.jar!/reimaginingpotatoes.mixins.json (ours, sha256[:16]=14cd7c1975edf356)
```

## Install

1. Drop `potatohotbarguardbqa4-1.21.1-1.0.0.jar` into the **client's** `mods/` folder.
2. Keep Poisonous Potato Update **0.2.02a** installed — this jar is inert without it and pins the
   dependency to `[0.2.02a, 0.2.03)` so FML refuses to load after an upstream update instead of
   silently missing new mixins.
3. Do not install it on the server; it is client-only and does nothing there.

## Do not update Poisonous Potato Update while this is installed

The shadow config replaces the upstream mixin list. If Poisonous Potato Update releases a new
build, remove this jar and check whether the null check was fixed upstream first. The pinned
dependency range will block the load with a clear missing-dependency error rather than let a later
build's mixins go missing silently.

## Verification

Reproduced and fixed in a real NeoForge 21.1 client (`xvfb` + Mesa llvmpipe), invoking the real
`Gui.renderItemHotbar` with a null camera player:

- **Without this jar:** `NullPointerException: Cannot invoke "...Player.getInventory()" because "player" is null`
  at `Gui.handler$...$reimaginingpotatoes$renderItemHotbar` → `Gui.renderItemHotbar` — the same
  exception and line as the crash report.
- **With this jar:** the injected handlers on `Gui` are `handler$...$potatohotbarguardbqa4$potatohotbarguard$refreshHovered`
  only (no `reimaginingpotatoes` handler), and the call returns normally.

Full logs: [`docs/ACCEPTANCE.md`](docs/ACCEPTANCE.md) and [`docs/evidence/`](docs/evidence).

## What this mod is not

- **Not a rewrite of Poisonous Potato Update.** No upstream code or assets are replaced or
  repackaged. One mixin config entry is shadowed with a null-safe replacement.
- **Not affiliated with or supported by the Poisonous Potato Update author.** This is an unofficial
  community patch made for the Integrated Boogaloo modpack.
- **Not a server mod.** The crash never happens on a dedicated server.

## Credits

Poisonous Potato Update by **nNined** — all of its content belongs to that project. This patch
exists only to guard one of its client mixins against a null camera player.
