package mod.crend.dynamiccrosshair.impl;

import cpw.mods.fml.common.registry.GameRegistry;
import mod.crend.dynamiccrosshair.DynamicCrosshairMod;
import mod.crend.dynamiccrosshair.config.BlockCrosshairPolicy;
import mod.crend.dynamiccrosshair.config.CrosshairPolicy;
import mod.crend.dynamiccrosshair.config.UsableCrosshairPolicy;
import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MovingObjectPosition;
import net.minecraft.util.Vec3;
import net.minecraft.world.World;

/**
 * Snapshot of everything the vanilla 1.7.10 interaction logic needs.
 */
public class CrosshairContext {
    public final Minecraft mc;
    public final EntityPlayer player;
    public final World world;
    public final MovingObjectPosition hit;
    public final ItemStack stack;

    public final boolean withBlock;
    public final boolean withEntity;
    public final boolean withMiss;

    public final int x;
    public final int y;
    public final int z;
    public final int side;
    public final Block block;
    public final int metadata;
    public final Entity entity;

    public CrosshairContext(Minecraft mc, EntityPlayer player, MovingObjectPosition hit, ItemStack stack) {
        this.mc = mc;
        this.player = player;
        this.world = mc.theWorld;
        this.hit = hit;
        this.stack = stack;

        this.withBlock = hit != null && hit.typeOfHit == MovingObjectPosition.MovingObjectType.BLOCK;
        this.withEntity = hit != null && hit.typeOfHit == MovingObjectPosition.MovingObjectType.ENTITY && hit.entityHit != null;
        this.withMiss = hit == null || hit.typeOfHit == MovingObjectPosition.MovingObjectType.MISS;

        if (withBlock) {
            this.x = hit.blockX;
            this.y = hit.blockY;
            this.z = hit.blockZ;
            this.side = hit.sideHit;
            this.block = world.getBlock(x, y, z);
            this.metadata = world.getBlockMetadata(x, y, z);
        } else {
            this.x = 0;
            this.y = 0;
            this.z = 0;
            this.side = -1;
            this.block = null;
            this.metadata = 0;
        }
        this.entity = withEntity ? hit.entityHit : null;
    }

    public boolean isEmptyHanded() {
        return stack == null;
    }

    public boolean shouldInteract() {
        // 1.7.10 has no offhand. Sneaking suppresses block interaction while holding an item,
        // but an empty hand can still interact with blocks.
        return !player.isSneaking() || stack == null;
    }

    public boolean isCoolingDown() {
        // 1.7.10 has no attack/use cooldown for items. Keeping this hook makes the policy logic clear.
        return false;
    }

    public boolean isUsingItem() {
        return player.isUsingItem();
    }

    public MovingObjectPosition rayTraceFluid() {
        Vec3 eye = Vec3.createVectorHelper(player.posX, player.posY + player.getEyeHeight(), player.posZ);
        Vec3 look = player.getLookVec();
        double reach = mc.playerController.getBlockReachDistance();
        Vec3 end = eye.addVector(look.xCoord * reach, look.yCoord * reach, look.zCoord * reach);
        return world.rayTraceBlocks(eye, end, true);
    }

    public int[] placementPosition() {
        if (!withBlock) return null;
        int sx = side == 4 ? -1 : side == 5 ? 1 : 0;
        int sy = side == 0 ? -1 : side == 1 ? 1 : 0;
        int sz = side == 2 ? -1 : side == 3 ? 1 : 0;
        return new int[]{x + sx, y + sy, z + sz};
    }

    public boolean canPlaceItemAsBlock() {
        if (!withBlock) return false;
        if (stack == null || !(stack.getItem() instanceof ItemBlock)) return true;
        return ((ItemBlock) stack.getItem()).func_150936_a(world, x, y, z, side, player, stack);
    }

    public boolean includeUsableItem() {
        UsableCrosshairPolicy policy = DynamicCrosshairMod.config.dynamicCrosshairHoldingUsableItem();
        if (policy == UsableCrosshairPolicy.Disabled) return false;
        if (policy == UsableCrosshairPolicy.Always) return true;
        return !isCoolingDown();
    }

    public boolean includeThrowable() {
        UsableCrosshairPolicy policy = DynamicCrosshairMod.config.dynamicCrosshairHoldingThrowable();
        if (policy == UsableCrosshairPolicy.Disabled) return false;
        if (policy == UsableCrosshairPolicy.Always) return true;
        return !isCoolingDown();
    }

    public boolean includeRangedWeapon() {
        return DynamicCrosshairMod.config.dynamicCrosshairHoldingRangedWeapon() != UsableCrosshairPolicy.Disabled;
    }

    public boolean includeMeleeWeapon() {
        return stack != null && DynamicCrosshairMod.config.dynamicCrosshairHoldingMeleeWeapon();
    }

    public boolean includeTool() {
        if (stack == null) return false;
        CrosshairPolicy policy = DynamicCrosshairMod.config.dynamicCrosshairHoldingTool();
        if (policy == CrosshairPolicy.Disabled) return false;
        if (policy == CrosshairPolicy.IfTargeting) return withBlock || withEntity;
        return true;
    }

    public boolean includeHoldingBlock() {
        if (stack == null) return false;
        BlockCrosshairPolicy policy = DynamicCrosshairMod.config.dynamicCrosshairHoldingBlock();
        if (policy == BlockCrosshairPolicy.Disabled) return false;
        if (policy == BlockCrosshairPolicy.Always) return true;
        if (policy == BlockCrosshairPolicy.IfTargeting) return withBlock || withEntity;
        // IfInteractable: blocks need a valid placement position; other placeable items (buckets, seeds, boats...)
        // need a block target to act on.
        if (stack.getItem() instanceof ItemBlock) return canPlaceItemAsBlock();
        return withBlock;
    }

    public boolean canUseWeaponAsTool() {
        return withBlock && DynamicCrosshairMod.config.dynamicCrosshairHoldingTool() != CrosshairPolicy.Disabled;
    }

    public static String itemId(Item item) {
        if (item == null) return "";
        String id = uniqueId(item);
        return id == null ? "" : id;
    }

    public static String itemId(ItemStack stack) {
        return stack == null ? "" : itemId(stack.getItem());
    }

    public static String blockId(Block block) {
        if (block == null) return "";
        String id = uniqueId(block);
        return id == null ? "" : id;
    }

    private static String uniqueId(Object object) {
        GameRegistry.UniqueIdentifier unique;
        if (object instanceof Block) {
            unique = GameRegistry.findUniqueIdentifierFor((Block) object);
        } else if (object instanceof Item) {
            unique = GameRegistry.findUniqueIdentifierFor((Item) object);
        } else {
            return null;
        }
        if (unique == null) return null;
        return unique.modId + ":" + unique.name;
    }
}
