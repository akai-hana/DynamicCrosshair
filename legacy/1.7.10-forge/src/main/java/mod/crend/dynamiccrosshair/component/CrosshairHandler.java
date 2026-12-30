package mod.crend.dynamiccrosshair.component;

import mod.crend.dynamiccrosshair.DynamicCrosshairMod;
import mod.crend.dynamiccrosshair.impl.CrosshairContext;
import mod.crend.dynamiccrosshair.impl.VanillaLogic;
import mod.crend.dynamiccrosshair.style.CrosshairStyle;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraft.item.ItemMap;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MovingObjectPosition;

public class CrosshairHandler {
    private static CrosshairComponent activeCrosshair =
            new CrosshairComponent(new Crosshair());
    private static CrosshairStyle defaultCrosshair;
    private static boolean shouldShowCrosshair = false;
    public static boolean forceShowCrosshair = false;

    public static CrosshairComponent getActiveCrosshair() {
        return activeCrosshair;
    }

    public static CrosshairStyle getDefaultCrosshair() {
        if (defaultCrosshair == null && DynamicCrosshairMod.config != null) {
            defaultCrosshair = DynamicCrosshairMod.config.getDefaultStyle();
        }
        return defaultCrosshair;
    }

    public static boolean shouldShowCrosshair() {
        return shouldShowCrosshair;
    }

    private static boolean isBlockInteractable(CrosshairContext context) {
        if (context.withBlock && context.shouldInteract()) {
            return VanillaLogic.isAlwaysInteractableBlock(context);
        }
        return false;
    }

    private static Crosshair buildCrosshairAdvancedByHand(CrosshairContext context) {
        Crosshair crosshair = null;
        if (context.withEntity) {
            InteractionType type = VanillaLogic.computeEntityInteraction(context);
            if (type != InteractionType.EMPTY) {
                crosshair = new Crosshair(type);
            }
        } else if (context.withBlock && context.shouldInteract()
                && DynamicCrosshairMod.config.dynamicCrosshairOnInteractableBlock()) {
            InteractionType type = VanillaLogic.computeBlockInteraction(context);
            if (type != InteractionType.EMPTY) {
                crosshair = new Crosshair(type);
            }
        }
        Crosshair fromItem = VanillaLogic.computeItemCrosshair(context);
        return Crosshair.combine(crosshair, fromItem);
    }

    private static boolean checkShowCrosshair() {
        Minecraft mc = Minecraft.getMinecraft();
        if (DynamicCrosshairMod.config == null) return false;
        EntityPlayerSP player = mc.thePlayer;
        if (player == null || mc.theWorld == null) {
            activeCrosshair = new CrosshairComponent(new Crosshair());
            return false;
        }

        if (DynamicCrosshairMod.config.isHideWithScreen() && mc.currentScreen != null) {
            return false;
        }

        if (DynamicCrosshairMod.config.isHideWithMap()) {
            ItemStack held = player.getCurrentEquippedItem();
            if (held != null && held.getItem() instanceof ItemMap) {
                return false;
            }
        }

        MovingObjectPosition hitResult = mc.objectMouseOver;
        if (hitResult == null) {
            activeCrosshair = new CrosshairComponent(new Crosshair());
            return false;
        }

        ItemStack stack = player.getCurrentEquippedItem();
        CrosshairContext context = new CrosshairContext(mc, player, hitResult, stack);
        Crosshair targetCrosshair = null;

        if (hitResult.typeOfHit == MovingObjectPosition.MovingObjectType.ENTITY) {
            if (DynamicCrosshairMod.config.dynamicCrosshairOnEntity()) {
                targetCrosshair = new Crosshair(InteractionType.TARGET_ENTITY);
            }
        } else if (hitResult.typeOfHit == MovingObjectPosition.MovingObjectType.BLOCK) {
            if (DynamicCrosshairMod.config.dynamicCrosshairOnBlock()) {
                targetCrosshair = new Crosshair(InteractionType.TARGET_BLOCK);
            } else if (DynamicCrosshairMod.config.dynamicCrosshairOnInteractableBlock()
                    && isBlockInteractable(context)) {
                targetCrosshair = new Crosshair(InteractionType.TARGET_BLOCK);
            }
        }

        Crosshair dynamic = buildCrosshairAdvancedByHand(context);
        activeCrosshair = new CrosshairComponent(Crosshair.combine(dynamic, targetCrosshair));

        if (activeCrosshair.getCrosshair().hasInteraction()) {
            return true;
        }
        if (DynamicCrosshairMod.config.isDynamicCrosshair()) {
            return false;
        }
        // Dynamic crosshair disabled, no other crosshair computed: make sure to show a crosshair.
        activeCrosshair = CrosshairComponent.FORCE_CROSSHAIR;
        return true;
    }

    public static void tick() {
        if (DynamicCrosshairMod.config == null) return;
        shouldShowCrosshair = checkShowCrosshair();
        defaultCrosshair = DynamicCrosshairMod.config.getDefaultStyle();
    }
}
