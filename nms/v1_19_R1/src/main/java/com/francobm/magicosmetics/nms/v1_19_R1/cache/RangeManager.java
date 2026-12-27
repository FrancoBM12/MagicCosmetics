package com.francobm.magicosmetics.nms.v1_19_R1.cache;

import com.francobm.magicosmetics.nms.IRangeManager;
import net.minecraft.server.level.ChunkMap;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import org.bukkit.craftbukkit.v1_19_R1.entity.CraftPlayer;
import org.bukkit.entity.Player;

import java.util.HashSet;
import java.util.Set;

public class RangeManager implements IRangeManager {

    private final ChunkMap.TrackedEntity tracked;

    public RangeManager(ChunkMap.TrackedEntity tracked) {
        this.tracked = tracked;
    }

    @Override
    public void addPlayer(Player player) {
        tracked.seenBy.add(((CraftPlayer) player).getHandle().connection);
    }

    @Override
    public void removePlayer(Player player) {
        tracked.seenBy.remove(((CraftPlayer) player).getHandle().connection);
    }

    @Override
    public Set<Player> getPlayerInRange() {
        Set<Player> list = new HashSet<>();
        if(tracked == null) return list;
        // getPlayer() has a different obfuscated name in 1.19 and 1.19.1+; the field has the same one.
        tracked.seenBy.forEach(serverPlayerConnection -> list.add(((ServerGamePacketListenerImpl) serverPlayerConnection).player.getBukkitEntity()));
        return list;
    }
}
