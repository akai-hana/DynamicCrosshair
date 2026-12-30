package mod.crend.dynamiccrosshair.client;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import mod.crend.dynamiccrosshair.DynamicCrosshairMod;
import mod.crend.dynamiccrosshair.component.CrosshairHandler;
import mod.crend.dynamiccrosshair.render.CrosshairRenderer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraftforge.client.event.RenderGameOverlayEvent;

public class ClientEventHandler {
    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer == null || mc.theWorld == null) return;
        CrosshairHandler.tick();
    }

    @SubscribeEvent
    public void onRenderOverlay(RenderGameOverlayEvent.Pre event) {
        if (event.type != RenderGameOverlayEvent.ElementType.CROSSHAIRS) return;
        if (DynamicCrosshairMod.config == null) return;

        Minecraft mc = Minecraft.getMinecraft();
        if (mc.thePlayer == null || mc.theWorld == null || mc.gameSettings.hideGUI) {
            event.setCanceled(true);
            return;
        }

        // Keep the vanilla debug axis crosshair unless the user explicitly asks us to replace it.
        if (mc.gameSettings.showDebugInfo && !DynamicCrosshairMod.config.isDisableDebugCrosshair()) {
            return;
        }

        // In third person, vanilla only draws the crosshair if the option is enabled.
        if (mc.gameSettings.thirdPersonView != 0
                && !(mc.gameSettings.thirdPersonView == 1 && DynamicCrosshairMod.config.isThirdPersonCrosshair())) {
            event.setCanceled(true);
            return;
        }

        event.setCanceled(true);
        if (!CrosshairHandler.forceShowCrosshair && !CrosshairHandler.shouldShowCrosshair()) {
            return;
        }

        ScaledResolution resolution = event.resolution;
        if (resolution == null) {
            resolution = new ScaledResolution(mc, mc.displayWidth, mc.displayHeight);
        }
        CrosshairRenderer.render(resolution.getScaledWidth(), resolution.getScaledHeight());
    }
}
