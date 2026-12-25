package network.vonix.potatohotbarguard;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.net.URL;
import java.security.MessageDigest;
import java.io.InputStream;

/**
 * Client-side crash fix for Poisonous Potato Update 0.2.02a.
 *
 * <p>The upstream mod's {@code client.GuiMixin} injects at the TAIL of
 * {@code net.minecraft.client.gui.Gui.renderItemHotbar} and calls
 * {@code getCameraPlayer().getInventory()} without a null check. Vanilla's method body is guarded by
 * its own null check, but a TAIL injector still runs when that guard skips the body, so the client
 * throws {@code NullPointerException: ... "player" is null} on frames where the camera entity is not
 * a player (disconnect/reconnect transitions, spectating a non-player entity).
 *
 * <p>This mod ships a replacement for {@code reimaginingpotatoes.mixins.json} with the unsafe
 * {@code client.GuiMixin} entry removed, and a null-safe reimplementation of the same HOVERED flag
 * update in {@code ClientGuiMixin}. The mod id is hash-tuned so FML's root-resource lookup always
 * picks this mod's copy of {@code reimaginingpotatoes.mixins.json} first.
 */
@Mod(PotatoHotbarGuard.MODID)
public final class PotatoHotbarGuard {

    public static final String MODID = "potatohotbarguardbqa4";
    private static final Logger LOGGER = LoggerFactory.getLogger(MODID);
    private static final String SHADOWED_CONFIG = "reimaginingpotatoes.mixins.json";

    public PotatoHotbarGuard(IEventBus modBus, ModContainer container) {
        String resolved = resolveShadowedConfig();
        LOGGER.info("[{}] active for Poisonous Potato Update 0.2.02a: null camera player in Gui.renderItemHotbar is guarded (shadowed config from: {})", MODID, resolved);
    }

    /**
     * Logs where FML resolves the shadowed mixin config from, so a boot test can prove the
     * replacement copy (not the upstream jar's) is the one being read. The upstream
     * {@code client.GuiMixin} entry is what crashes; if this resolves to the upstream jar the fix
     * is not in effect.
     */
    private static String resolveShadowedConfig() {
        ClassLoader loader = PotatoHotbarGuard.class.getClassLoader();
        URL url = loader.getResource(SHADOWED_CONFIG);
        if (url == null) {
            return "NOT FOUND";
        }
        String source = url.toString();
        boolean ours = source.contains(MODID);
        try (InputStream in = url.openStream()) {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] buffer = new byte[8192];
            int read;
            while ((read = in.read(buffer)) != -1) {
                digest.update(buffer, 0, read);
            }
            byte[] hash = digest.digest();
            StringBuilder hex = new StringBuilder();
            for (byte b : hash) {
                hex.append(String.format("%02x", b));
            }
            String sha = hex.substring(0, 16);
            LOGGER.info("[{}] {} resolves to {} ({}, sha256[:16]={})", MODID, SHADOWED_CONFIG, source, ours ? "ours" : "UPSTREAM - FIX NOT IN EFFECT", sha);
        } catch (Exception e) {
            LOGGER.warn("[{}] could not hash {}: {}", MODID, SHADOWED_CONFIG, e.toString());
        }
        return source;
    }
}
