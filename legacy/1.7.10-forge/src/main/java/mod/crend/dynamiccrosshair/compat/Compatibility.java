package mod.crend.dynamiccrosshair.compat;

import mod.crend.dynamiccrosshair.component.InteractionType;
import mod.crend.dynamiccrosshair.impl.CrosshairContext;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Registry for optional mod compatibility handlers. The 1.7.10 backport keeps the API intentionally
 * small so add-ons can be compiled against the base mod without pulling in Forge internals.
 */
public final class Compatibility {
    private static final List<CompatHandler> HANDLERS = new CopyOnWriteArrayList<CompatHandler>();

    private Compatibility() {
    }

    public static void register(CompatHandler handler) {
        if (handler != null && !HANDLERS.contains(handler)) {
            HANDLERS.add(handler);
        }
    }

    public static boolean isAlwaysInteractableBlock(CrosshairContext context) {
        for (CompatHandler handler : HANDLERS) {
            if (handler.isAlwaysInteractableBlock(context)) return true;
        }
        return false;
    }

    public static InteractionType computeBlockInteraction(CrosshairContext context) {
        for (CompatHandler handler : HANDLERS) {
            InteractionType result = handler.computeBlockInteraction(context);
            if (result != null && result != InteractionType.EMPTY) return result;
        }
        return InteractionType.EMPTY;
    }

    public static InteractionType computeEntityInteraction(CrosshairContext context) {
        for (CompatHandler handler : HANDLERS) {
            InteractionType result = handler.computeEntityInteraction(context);
            if (result != null && result != InteractionType.EMPTY) return result;
        }
        return InteractionType.EMPTY;
    }

    public static InteractionType computeItemInteraction(CrosshairContext context) {
        for (CompatHandler handler : HANDLERS) {
            InteractionType result = handler.computeItemInteraction(context);
            if (result != null && result != InteractionType.EMPTY) return result;
        }
        return InteractionType.EMPTY;
    }
}
