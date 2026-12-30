package mod.crend.dynamiccrosshair.compat;

import mod.crend.dynamiccrosshair.component.InteractionType;
import mod.crend.dynamiccrosshair.impl.CrosshairContext;

/**
 * Extension point for add-on mods that know how to classify their blocks, entities and items.
 * Returning {@link InteractionType#EMPTY} (or {@code false}) means "not handled" and lets the
 * vanilla logic continue.
 */
public interface CompatHandler {
    String getNamespace();

    default boolean isAlwaysInteractableBlock(CrosshairContext context) {
        return false;
    }

    default InteractionType computeFromBlock(CrosshairContext context) {
        return InteractionType.EMPTY;
    }

    default InteractionType computeFromEntity(CrosshairContext context) {
        return InteractionType.EMPTY;
    }

    default InteractionType computeFromItem(CrosshairContext context) {
        return InteractionType.EMPTY;
    }
}
