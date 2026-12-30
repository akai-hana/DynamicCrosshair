package mod.crend.dynamiccrosshair.render;

import mod.crend.dynamiccrosshair.DynamicCrosshairMod;
import mod.crend.dynamiccrosshair.component.CrosshairComponent;
import mod.crend.dynamiccrosshair.component.CrosshairHandler;
import mod.crend.dynamiccrosshair.style.CrosshairStyle;
import mod.crend.dynamiccrosshair.style.CrosshairStyleManager;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL14;

import java.util.List;

public class CrosshairRenderer {
    private static final ResourceLocation VANILLA_ICONS =
            new ResourceLocation("textures/gui/icons.png");

    private static void setColorAndBlend(int argb, boolean enableBlend) {
        float r = ((argb >> 16) & 0xFF) / 255.0f;
        float g = ((argb >> 8) & 0xFF) / 255.0f;
        float b = (argb & 0xFF) / 255.0f;
        float a = ((argb >> 24) & 0xFF) / 255.0f;
        GL11.glColor4f(r, g, b, a);
        if (enableBlend) {
            // Vanilla crosshair invert blending.
            GL14.glBlendFuncSeparate(
                    GL11.GL_ONE_MINUS_DST_COLOR,
                    GL11.GL_ONE_MINUS_SRC_COLOR,
                    GL11.GL_ONE,
                    GL11.GL_ZERO);
        } else {
            GL14.glBlendFuncSeparate(
                    GL11.GL_SRC_ALPHA,
                    GL11.GL_ONE_MINUS_SRC_ALPHA,
                    GL11.GL_ONE,
                    GL11.GL_ONE_MINUS_SRC_ALPHA);
        }
    }

    private static void drawTexture(ResourceLocation location, double x, double y,
                                    double width, double height,
                                    double u0, double v0, double u1, double v1) {
        Minecraft.getMinecraft().getTextureManager().bindTexture(location);
        GL11.glBegin(GL11.GL_QUADS);
        GL11.glTexCoord2d(u0, v0);
        GL11.glVertex2d(x, y);
        GL11.glTexCoord2d(u0, v1);
        GL11.glVertex2d(x, y + height);
        GL11.glTexCoord2d(u1, v1);
        GL11.glVertex2d(x + width, y + height);
        GL11.glTexCoord2d(u1, v0);
        GL11.glVertex2d(x + width, y);
        GL11.glEnd();
    }

    private static void drawStyle(CrosshairStyle style, double x, double y) {
        ResourceLocation location = CrosshairStyleManager.INSTANCE.getTexture(style.identifier);
        setColorAndBlend(style.color, style.enableBlend);
        drawTexture(location, x, y, 15.0, 15.0, 0.0, 0.0, 1.0, 1.0);
    }

    private static void drawVanillaCrosshair(CrosshairStyle style, double x, double y) {
        setColorAndBlend(style.color, style.enableBlend);
        double unit = 1.0 / 256.0;
        drawTexture(VANILLA_ICONS, x, y, 16.0, 16.0, 0.0, 0.0, 16.0 * unit, 16.0 * unit);
    }

    public static void render(int width, int height) {
        if (DynamicCrosshairMod.config == null) return;
        Minecraft mc = Minecraft.getMinecraft();

        GL11.glPushMatrix();
        GL11.glPushAttrib(GL11.GL_ENABLE_BIT | GL11.GL_COLOR_BUFFER_BIT | GL11.GL_DEPTH_BUFFER_BIT);
        GL11.glDisable(GL11.GL_DEPTH_TEST);
        GL11.glDisable(GL11.GL_LIGHTING);
        GL11.glEnable(GL11.GL_BLEND);
        GL11.glEnable(GL11.GL_ALPHA_TEST);
        GL11.glEnable(GL11.GL_TEXTURE_2D);

        if (DynamicCrosshairMod.config.isDynamicCrosshairStyle()) {
            int x = width / 2 - 7;
            int y = height / 2 - 7;
            if (DynamicCrosshairMod.config.isFixCenteredCrosshair()) {
                GL11.glTranslated((width - 15) / 2.0 - x, (height - 15) / 2.0 - y, 0.0);
            }
            CrosshairComponent crosshair = CrosshairHandler.getActiveCrosshair();
            renderStyles(crosshair.getStylesWithBlend(), x, y);
            renderStyles(crosshair.getStylesWithoutBlend(), x, y);
        } else {
            // 1.7.10's vanilla crosshair is drawn at width/2 - 7 with a 16x16 sprite.
            int x = width / 2 - 7;
            int y = height / 2 - 7;
            if (DynamicCrosshairMod.config.isFixCenteredCrosshair()) {
                GL11.glTranslated((width - 16) / 2.0 - x, (height - 16) / 2.0 - y, 0.0);
            }
            drawVanillaCrosshair(CrosshairHandler.getDefaultCrosshair(), x, y);
        }

        GL11.glColor4f(1.0f, 1.0f, 1.0f, 1.0f);
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        GL11.glPopAttrib();
        GL11.glPopMatrix();
    }

    private static void renderStyles(List<CrosshairStyle> styles, double x, double y) {
        for (CrosshairStyle style : styles) {
            drawStyle(style, x, y);
        }
    }
}
