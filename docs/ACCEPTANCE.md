# Acceptance evidence

Date: 2026-12-24. Environment: Linux, NeoForge **21.1.267** dedicated server and NeoForge
**21.1.219** dev client, Minecraft **1.21.1**, Java 21 (Adoptium). Client runs headless via
`xvfb-run` with Mesa llvmpipe. Every result below is a copy of a real log line.

Artifact under test: `potatohotbarguardbqa4-1.21.1-1.0.0.jar` (the GitHub release asset downloaded from
`Vonix-Network/potatohotbarguard` tag `v1.21.1-1.0.0`), sha256
`198ebc4fc13b063fd70a21b8cdca34ef3843bab23be635e2e0635ffe9370ff96`.
A local `./gradlew build` produces a byte-identical jar payload with different zip timestamps
(`03e3138a…`); the release asset is canonical.

Note on the upstream jar: the public CurseForge NeoForge file for 0.2.02a does not construct on
NeoForge 21.1.267 in a standalone boot (it references `SpawnPlacementRegisterEvent`, the NeoForge
21.0 event renamed in 21.1, and its access transformer makes `Structure.settings` public in a way
NeoForge's `ReplaceFieldWithGetterAccess` coremod rejects). The crash report proves the pack runs
a loadable repack of 0.2.02a. For the harness, the test copy was made loadable with two surgical
changes only — that one event type remapped on `ReimaginingPotatoes.class` and that one
accesstransformer line dropped. `GuiMixin.class` and `reimaginingpotatoes.mixins.json` in the
test copy are byte-identical to the CurseForge jar, which is what the fix targets.

---

## Gate 1 — the crash reproduces without the fix (control)

`harness/run/mods/`: upstream test copy only. `./gradlew runClient` under xvfb, harness invokes
the real `Gui.renderItemHotbar(GuiGraphics, DeltaTracker)` reflectively at the first non-loading
screen (camera entity null, no level):

```
POTATOVERIFY_BEGIN
POTATOVERIFY_GUI_HANDLERS [handler$zci000$reimaginingpotatoes$renderItemHotbar]
POTATOVERIFY_CAMERA_PLAYER null
POTATOVERIFY_RESULT renderItemHotbar outcome=THREW java.lang.NullPointerException message="Cannot invoke "net.minecraft.world.entity.player.Player.getInventory()" because "player" is null"
POTATOVERIFY_FRAME TRANSFORMER/minecraft@1.21.1/net.minecraft.client.gui.Gui.handler$zci000$reimaginingpotatoes$renderItemHotbar(Gui.java:1506)
POTATOVERIFY_FRAME TRANSFORMER/minecraft@1.21.1/net.minecraft.client.gui.Gui.renderItemHotbar(Gui.java:655)
POTATOVERIFY_END
```

Same exception, same message and same vanilla frame (`Gui.renderItemHotbar(Gui.java:655)`) as the
crash report. The bug is reproduced on demand. Log: `evidence/harness-without-guard.log`.

## Gate 2 — the fix removes it

Same client, same upstream jar, plus `potatohotbarguardbqa4-1.21.1-1.0.0.jar`:

```
[potatohotbarguardbqa4] reimaginingpotatoes.mixins.json resolves to union:.../potatohotbarguardbqa4-1.21.1-1.0.0.jar!/reimaginingpotatoes.mixins.json (ours, sha256[:16]=14cd7c1975edf356)
POTATOVERIFY_BEGIN
POTATOVERIFY_GUI_HANDLERS [handler$zcn000$potatohotbarguardbqa4$potatohotbarguard$refreshHovered]
POTATOVERIFY_CAMERA_PLAYER null
POTATOVERIFY_RESULT renderItemHotbar outcome=RETURNED
POTATOVERIFY_END
```

- The upstream handler is gone from `Gui`; the guard's null-safe handler is woven instead.
- The call returns normally with a null camera player, where it threw before.
- The shadow config resolved from this jar and its sha256[:16] (`14cd7c1975edf356`) equals the
  jar's `reimaginingpotatoes.mixins.json` entry.
- The upstream mod's other mixins still applied: `reimaginingpotatoes.mixins.json:client.BeaconScreenMixin`
  warns and loads, and all `defaultRequire: 1` injectors satisfied their targets.
Log: `evidence/harness-with-guard.log`.

## Gate 3 — shadow config diff

The jar's `reimaginingpotatoes.mixins.json` parsed equal to the upstream jar's config with exactly
one change: `client.GuiMixin` removed from the `client` list. All other 22 common and 12 client
entries identical, as is `defaultRequire: 1` and `minVersion`. Asserted programmatically and in
`.github/workflows/release.yml`.

## Gate 4 — dedicated server boot with the released jar

NeoForge 21.1.267 dedicated server, `mods/` = upstream test copy + the guard jar:

```
[modloading-worker-0/INFO] [potatohotbarguardbqa4/]: ... reimaginingpotatoes.mixins.json resolves to .../potatohotbarguardbqa4-1.21.1-1.0.0.jar!/reimaginingpotatoes.mixins.json (ours, sha256[:16]=14cd7c1975edf356)
[Server thread/INFO] [minecraft/DedicatedServer]: Done (4.899s)! For help, type "help"
```

The common-side mixins in the shadowed config all applied and the server started cleanly; the
guard jar is inert on a dedicated server. Log: `evidence/dedicated-server-boot.log`.

## Not covered

The full 200-mod Integrated Boogaloo client was not launched here; the probe exercises the exact
crashing vanilla method, handler and call path in an otherwise clean NeoForge client.
