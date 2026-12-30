package mod.crend.dynamiccrosshair.style;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.util.ResourceLocation;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.Arrays;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

/**
 * Resolves built-in crosshair textures and optional custom PNGs from config/dynamiccrosshair/crosshairs.
 */
public class CrosshairStyleManager {
    public static final CrosshairStyleManager INSTANCE = new CrosshairStyleManager();

    private static final Set<String> BUILTIN = new HashSet<String>(Arrays.asList(
            "crosshair", "cross-open", "cross-open-diagonal", "circle", "circle-large",
            "square", "square-large", "diamond", "diamond-large", "caret", "dot",
            "cross-diagonal-small", "brackets", "brackets-bottom", "brackets-top",
            "brackets-round", "lines", "line-bottom", "empty"
    ));

    private final Map<String, ResourceLocation> customTextures = new LinkedHashMap<String, ResourceLocation>();
    private boolean initialized = false;

    private CrosshairStyleManager() {
    }

    public boolean isBuiltin(String identifier) {
        return BUILTIN.contains(identifier);
    }

    public void init(File configDirectory) {
        customTextures.clear();
        File directory = new File(new File(configDirectory, "dynamiccrosshair"), "crosshairs");
        if (!directory.exists()) {
            directory.mkdirs();
        }
        File[] files = directory.listFiles();
        if (files == null) return;
        for (File file : files) {
            if (!file.isFile() || !file.getName().toLowerCase().endsWith(".png")) continue;
            String name = file.getName().substring(0, file.getName().length() - 4);
            String identifier = "custom-" + name;
            try {
                BufferedImage image = ImageIO.read(file);
                if (image == null) continue;
                ResourceLocation location = new ResourceLocation("dynamiccrosshair", "textures/gui/sprites/crosshair/" + identifier + ".png");
                Minecraft.getMinecraft().getTextureManager().loadTexture(location, new DynamicTexture(image));
                customTextures.put(identifier, location);
            } catch (Throwable ignored) {
                // Ignore invalid custom crosshair images instead of failing the mod.
            }
        }
        initialized = true;
    }

    public ResourceLocation getTexture(String identifier) {
        if (customTextures.containsKey(identifier)) {
            return customTextures.get(identifier);
        }
        // Custom textures are already loaded with this exact resource path under the custom- prefix.
        if (identifier != null && identifier.startsWith("custom-")) {
            return new ResourceLocation("dynamiccrosshair", "textures/gui/sprites/crosshair/" + identifier + ".png");
        }
        String builtin = identifier != null && BUILTIN.contains(identifier) ? identifier : "crosshair";
        return new ResourceLocation("dynamiccrosshair", "textures/gui/sprites/crosshair/" + builtin + ".png");
    }

    public boolean isInitialized() {
        return initialized;
    }
}
