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

    public static InteractionType computeFromBlock(CrosshairContext context) {
        for (CompatHandler handler : HANDLERS) {
            InteractionType result = handler.computeFromBlock(context);
            if (result != null && result != InteractionType.EMPTY) return result;
        }
        return InteractionType.EMPTY;
    }

    public static InteractionType computeFromEntity(CrosshairContext context) {
        for (CompatHandler handler : HANDLERS) {
            InteractionType result = handler.computeFromEntity(context);
            if (result != null && result != InteractionType.EMPTY) return result;
        }
        return InteractionType.EMPTY;
    }

    public static InteractionType computeFromItem(CrosshairContext context) {
        for (CompatHandler handler : HANDLERS) {
            InteractionType result = handler.computeFromItem(context);
            if (result != null && result != InteractionType.EMPTY) return result;
        }
        return InteractionType.EMPTY;
    }
}
