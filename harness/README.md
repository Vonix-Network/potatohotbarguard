# Verification harness

Throwaway NeoForge client harness used for `docs/ACCEPTANCE.md`. Never ships, not part of the fix.

It boots a real NeoForge 21.1.219 client under `xvfb`, waits for the first non-loading screen
(camera entity null, no level), then reflectively calls the real
`net.minecraft.client.gui.Gui.renderItemHotbar(GuiGraphics, DeltaTracker)` and reports which
mod-named handler methods Mixin wove into `Gui`, whether `getCameraPlayer()` is null, and whether
the call throws or returns.

## Run

Place the mods under test in `run/mods/`:

- `reimaginingpotatoes-1.21-0.2.02a-neoforge.jar` — the upstream jar (see `docs/ACCEPTANCE.md`
  for the load-fix test copy note)
- optionally `potatohotbarguardbqa4-1.21.1-1.0.0.jar` (from `../build/libs/`)

Then:

```
JAVA_HOME=<jdk21> xvfb-run -a -s "-screen 0 1280x720x24" ./gradlew runClient --no-daemon
```

Expected without the guard:

```
POTATOVERIFY_GUI_HANDLERS [handler$...$reimaginingpotatoes$renderItemHotbar]
POTATOVERIFY_RESULT renderItemHotbar outcome=THREW java.lang.NullPointerException ...
```

Expected with the guard:

```
POTATOVERIFY_GUI_HANDLERS [handler$...$potatohotbarguardbqa4$potatohotbarguard$refreshHovered]
POTATOVERIFY_RESULT renderItemHotbar outcome=RETURNED
```
