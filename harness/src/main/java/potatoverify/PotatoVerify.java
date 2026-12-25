package potatoverify;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.TitleScreen;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.ClientTickEvent;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

/**
 * Standalone verification harness. NOT part of the fix; never ships.
 *
 * <p>After the client reaches the title screen (camera entity null, no level), it reflectively
 * invokes the real {@code net.minecraft.client.gui.Gui.renderItemHotbar(GuiGraphics, DeltaTracker)}
 * with a real {@link GuiGraphics}. Vanilla's body skips rendering when {@code getCameraPlayer()}
 * is null, but TAIL injectors still run:
 *
 * <ul>
 *   <li>With the upstream Poisonous Potato Update jar alone, its {@code client.GuiMixin} TAIL
 *       injector calls {@code getCameraPlayer().getInventory()} on null and must throw
 *       {@code NullPointerException: Cannot invoke "Player.getInventory()" because "player" is null}.</li>
 *   <li>With the guard jar present (shadowed mixin config), that injector must be absent and the
 *       call must return normally.</li>
 * </ul>
 *
 * <p>It also lists which mod-named handler methods Mixin actually wove into {@link Gui}, proving
 * which mixin config won resource lookup.
 */
@Mod(value = "potatoverify", dist = Dist.CLIENT)
@EventBusSubscriber(modid = "potatoverify", value = Dist.CLIENT, bus = EventBusSubscriber.Bus.GAME)
public final class PotatoVerify {

    private static boolean ran = false;
    private static int titleTicks = 0;

    public PotatoVerify() {
    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        if (ran) {
            return;
        }
        Minecraft mc = Minecraft.getInstance();
        if (mc == null || mc.gui == null || mc.level != null) {
            return;
        }
        if (mc.screen == null || mc.screen.getClass().getName().contains("Loading")) {
            return;
        }
        if (titleTicks++ == 0) {
            System.out.println("POTATOVERIFY_TICK screen=" + mc.screen.getClass().getName());
        }
        if (titleTicks < 20) {
            return;
        }
        ran = true;
        runProbe(mc);
    }

    private static void runProbe(Minecraft mc) {
        System.out.println("POTATOVERIFY_BEGIN");
        try {
            List<String> handlers = new ArrayList<>();
            for (Method m : Gui.class.getDeclaredMethods()) {
                String name = m.getName();
                if (name.contains("reimaginingpotatoes") || name.contains("potatohotbarguard")) {
                    handlers.add(name);
                }
            }
            System.out.println("POTATOVERIFY_GUI_HANDLERS " + handlers);

            Method target = Gui.class.getDeclaredMethod("renderItemHotbar", GuiGraphics.class, DeltaTracker.class);
            target.setAccessible(true);

            Method camera = Gui.class.getDeclaredMethod("getCameraPlayer");
            camera.setAccessible(true);
            Object cameraPlayer = camera.invoke(mc.gui);
            System.out.println("POTATOVERIFY_CAMERA_PLAYER " + (cameraPlayer == null ? "null" : cameraPlayer.getClass().getSimpleName()));

            GuiGraphics gg = new GuiGraphics(mc, mc.renderBuffers().bufferSource());
            try {
                target.invoke(mc.gui, gg, DeltaTracker.ZERO);
                System.out.println("POTATOVERIFY_RESULT renderItemHotbar outcome=RETURNED");
            } catch (InvocationTargetException e) {
                Throwable cause = e.getCause();
                System.out.println("POTATOVERIFY_RESULT renderItemHotbar outcome=THREW " + cause.getClass().getName()
                        + " message=\"" + cause.getMessage() + "\"");
                StackTraceElement[] st = cause.getStackTrace();
                for (int i = 0; i < Math.min(4, st.length); i++) {
                    System.out.println("POTATOVERIFY_FRAME " + st[i]);
                }
            }
            gg.flush();
        } catch (Throwable t) {
            System.out.println("POTATOVERIFY_RESULT harness_error=" + t);
            t.printStackTrace(System.out);
        }
        System.out.println("POTATOVERIFY_END");
        System.out.flush();
        new Thread(() -> {
            try {
                Thread.sleep(250);
            } catch (InterruptedException ignored) {
            }
            Runtime.getRuntime().halt(0);
        }, "potatoverify-exit").start();
    }
}
