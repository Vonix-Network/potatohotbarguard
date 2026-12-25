# Root cause — `Gui.renderItemHotbar` null camera player crash

## Evidence

Crash report (Integrated Boogaloo, 2026-12-24 09:53:31, Windows, NeoForge 21.1.267, MC 1.21.1):

```
java.lang.NullPointerException: Cannot invoke "net.minecraft.world.entity.player.Player.getInventory()" because "player" is null
  at TRANSFORMER/minecraft@1.21.1/net.minecraft.client.gui.Gui.handler$kba000$reimaginingpotatoes$renderItemHotbar(Gui.java:12506)
  at TRANSFORMER/minecraft@1.21.1/net.minecraft.client.gui.Gui.renderItemHotbar(Gui.java:655)
  at TRANSFORMER/minecraft@1.21.1/net.minecraft.client.gui.Gui.renderHotbar(Gui.java:555)
  at ...GuiLayerManager.lambda$add$0
  at ...gnetum.GuiHelper... (Gnetum HUD batching)
  at ...immediatelyfast.feature.batching.BatchingBuffers.runBatched
  at ...GameRenderer.render
  at ...Minecraft.runTick
```

`AllTheLeaks` in the same report shows `Client Player Logout: 2` and a leaked `LocalPlayer` /
`ClientLevel` — the crash happens during a client logout/reconnect transition.

## The upstream code

`reimaginingpotatoes-1.21-0.2.02a-neoforge.jar` →
`com/nine/reimaginingpotatoes/mixin/client/GuiMixin.class`, decompiled from the jar bytecode
(`javap -v -p -c`):

```java
@Mixin(Gui.class)
public abstract class GuiMixin {
    @Shadow @Nullable protected abstract Player getCameraPlayer();

    @Inject(method = "renderItemHotbar", at = @At("TAIL"))
    private void renderItemHotbar(GuiGraphics guiGraphics, DeltaTracker deltaTracker, CallbackInfo ci) {
        Player player = this.getCameraPlayer();
        for (int m = 0; m < 9; m++) {
            ItemStack stack = player.getInventory().items.get(m);
            if (stack.has(DataComponentRegistry.HOVERED.get())) {
                stack.set(DataComponentRegistry.HOVERED.get(), player.getInventory().selected == m);
            }
        }
    }
}
```

The annotations are `RuntimeVisibleAnnotations` in the class file:
`@Inject(method=["renderItemHotbar"], at=[@At(value="TAIL")])`, `@Mixin(value=[class Gui])`.
`@Shadow @Nullable getCameraPlayer()` is marked `@Nullable` by upstream itself.

## The mechanism

- `Gui.getCameraPlayer()` is `@Nullable` — it returns `null` whenever
  `Minecraft.getCameraEntity()` is not a `Player` (null camera entity during connect/disconnect
  transitions, or a non-player camera target such as spectated mobs).
- Vanilla's `renderItemHotbar` body starts with `Player player = this.getCameraPlayer(); if (player != null) { ... }`,
  so the rendering work is correctly skipped when the player is null.
- A **TAIL** injection is woven in before the method's `RETURN` instruction, i.e. after that guard
  block, and has no condition. It runs on every call, including calls where the guard skipped the
  body.
- The handler re-reads `this.getCameraPlayer()` (still null) and immediately calls
  `player.getInventory()` → `NullPointerException` on the render thread → client crash.
- Gnetum and ImmediatelyFast appear in the stack only because they batch/render the HUD layers;
  they are bystanders. Gnetum's frame-cached layer rendering does make the crashing frame more
  likely during transitions, but the unsafe dereference is entirely inside the upstream mixin.

The handler name in the crash (`handler$kba000$reimaginingpotatoes$renderItemHotbar`) matches the
method name and handler body byte-for-byte against the upstream 0.2.02a jar; the mixin's
`@Inject` compiled without a descriptor (`value={"renderItemHotbar"}`), which resolves to the
single `renderItemHotbar(GuiGraphics, DeltaTracker)` method.

## The fix, and why it is shaped this way

1. **Disable the unsafe injector** by shadowing the upstream mod's own mixin config
   (`reimaginingpotatoes.mixins.json`) with a copy identical except `client.GuiMixin` is removed
   from its `client` list. The mod id is picked so FML's `ModuleClassLoader` root-resource lookup
   reads this jar's copy first (HashMap bucket 0 of the mod-name hash).
2. **Keep the feature** with a null-safe reimplementation in `network.vonix.potatohotbarguard.mixin.ClientGuiMixin`,
   which does the same HOVERED refresh after `if (player == null) return;`.
3. **Pin the upstream version** (`[0.2.02a, 0.2.03)`) so a future upstream build cannot load with a
   stale shadow config and silently lose mixins.

Alternatives rejected: an `@Overwrite` / priority mixin on `Gui.renderItemHotbar` (conflicts with
the upstream TAIL injector and depends on mixin application order); forcing `getCameraPlayer()` to
never return null (changes vanilla spectator/mob-camera HUD behaviour).
