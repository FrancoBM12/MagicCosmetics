package com.francobm.magicosmetics.nms.v26_R1;

import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.game.ClientboundRemoveEntitiesPacket;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
import org.bukkit.Location;
import org.bukkit.craftbukkit.entity.CraftEntityType;
import org.bukkit.craftbukkit.inventory.CraftItemStack;

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.Collections;
import java.util.List;

/**
 * The few things that are different between 26.1 and 26.4, or in some forks. Keeping them here lets a
 * single module support every 26.x version.
 */
public final class Compat {
    private static final Method REMOVED_IDS = findRemovedIds();
    private static final Method BUKKIT_COPY = findBukkitCopy();

    private Compat() {
    }

    /** The constants are in EntityType in 26.1 and in EntityTypes since 26.2. */
    @SuppressWarnings("unchecked")
    public static <T extends net.minecraft.world.entity.Entity> EntityType<T> type(org.bukkit.entity.EntityType type) {
        return (EntityType<T>) CraftEntityType.bukkitToMinecraft(type);
    }

    /** getEntityIds() until 26.2, entityIds() since 26.3. */
    @SuppressWarnings("unchecked")
    public static List<Integer> removedIds(ClientboundRemoveEntitiesPacket packet) {
        try {
            return (List<Integer>) REMOVED_IDS.invoke(packet);
        } catch (ReflectiveOperationException e) {
            return Collections.emptyList();
        }
    }

    /** ServerboundSwingPacket until 26.2, ServerboundPunchPacket since 26.3. */
    public static boolean isSwing(Object packet) {
        String name = packet.getClass().getSimpleName();
        return name.equals("ServerboundSwingPacket") || name.equals("ServerboundPunchPacket");
    }

    /** CraftItemStack#asBukkitCopy, whose parameter type is not the same in every fork. */
    public static org.bukkit.inventory.ItemStack bukkitCopy(ItemStack itemStack) {
        try {
            return (org.bukkit.inventory.ItemStack) BUKKIT_COPY.invoke(null, itemStack);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }

    /** Same as CraftLocation#toBlockPosition, which some forks do not have. */
    public static BlockPos blockPosition(Location location) {
        return new BlockPos(location.getBlockX(), location.getBlockY(), location.getBlockZ());
    }

    private static Method findBukkitCopy() {
        for(Method method : CraftItemStack.class.getMethods()) {
            if(!method.getName().equals("asBukkitCopy") || !Modifier.isStatic(method.getModifiers())) continue;
            if(method.getParameterCount() == 1 && method.getParameterTypes()[0].isAssignableFrom(ItemStack.class)) return method;
        }
        throw new IllegalStateException("CraftItemStack#asBukkitCopy not found");
    }

    private static Method findRemovedIds() {
        for(Method method : ClientboundRemoveEntitiesPacket.class.getMethods()) {
            if(method.getParameterCount() == 0 && List.class.isAssignableFrom(method.getReturnType())) return method;
        }
        throw new IllegalStateException("Entity ids not found in ClientboundRemoveEntitiesPacket");
    }
}
