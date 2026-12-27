package com.francobm.magicosmetics.nms.v1_20_R4;

import com.francobm.magicosmetics.nms.NPC.ItemSlot;
import com.francobm.magicosmetics.nms.NPC.NPC;
import com.mojang.authlib.GameProfile;
import com.mojang.authlib.properties.Property;
import com.mojang.datafixers.util.Pair;
import io.netty.buffer.Unpooled;
import net.minecraft.core.Rotations;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.network.protocol.game.ClientboundMoveEntityPacket;
import net.minecraft.network.protocol.game.ClientboundPlayerInfoRemovePacket;
import net.minecraft.network.protocol.game.ClientboundPlayerInfoUpdatePacket;
import net.minecraft.network.protocol.game.ClientboundRemoveEntitiesPacket;
import net.minecraft.network.protocol.game.ClientboundRotateHeadPacket;
import net.minecraft.network.protocol.game.ClientboundSetCameraPacket;
import net.minecraft.network.protocol.game.ClientboundSetEntityDataPacket;
import net.minecraft.network.protocol.game.ClientboundSetEntityLinkPacket;
import net.minecraft.network.protocol.game.ClientboundSetEquipmentPacket;
import net.minecraft.network.protocol.game.ClientboundSetPassengersPacket;
import net.minecraft.network.protocol.game.ClientboundTeleportEntityPacket;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ClientInformation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.Pufferfish;
import net.minecraft.world.entity.decoration.ArmorStand;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.craftbukkit.v1_20_R4.CraftServer;
import org.bukkit.craftbukkit.v1_20_R4.CraftWorld;
import org.bukkit.craftbukkit.v1_20_R4.entity.CraftArmorStand;
import org.bukkit.craftbukkit.v1_20_R4.entity.CraftLivingEntity;
import org.bukkit.craftbukkit.v1_20_R4.entity.CraftPlayer;
import org.bukkit.craftbukkit.v1_20_R4.inventory.CraftItemStack;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.scheduler.BukkitRunnable;

import java.util.*;

public class NPCHandler extends NPC {
    private ArmorStand balloon;
    private LivingEntity leashed;

    @Override
    public void spawnPunch(Player player, Location location) {
        ServerPlayer entityPlayer = ((CraftPlayer)player).getHandle();
        LivingEntity entityPunch = ((CraftLivingEntity)this.punch).getHandle();
        entityPunch.moveTo(location.getX(), location.getY(), location.getZ(), location.getYaw(), location.getPitch());
        float yaw = location.getYaw() * 256.0F / 360.0F;
        entityPlayer.connection.send(new ClientboundAddEntityPacket(entityPunch));
        entityPlayer.connection.send(new ClientboundRotateHeadPacket(entityPunch, (byte) yaw));
        entityPlayer.connection.send(new ClientboundSetEntityDataPacket(entityPunch.getId(), entityPunch.getEntityData().getNonDefaultValues()));
        entityPlayer.connection.send(new ClientboundSetCameraPacket(entityPunch));
    }

    @Override
    public void addNPC(Player player) {
        MinecraftServer server = ((CraftServer) Bukkit.getServer()).getServer();
        ServerLevel world = ((CraftWorld) player.getWorld()).getHandle();
        GameProfile gameProfile = new GameProfile(UUID.randomUUID(), player.getName());
        ServerPlayer npc = new ServerPlayer(server, world, gameProfile, ClientInformation.createDefault());

        ArmorStand armorStand = new ArmorStand(EntityType.ARMOR_STAND, world);
        armorStand.moveTo(player.getLocation().getX(), player.getLocation().getY(), player.getLocation().getZ(), player.getLocation().getYaw(), 0);
        armorStand.setInvisible(true); //Invisible
        armorStand.setInvulnerable(true); //Invulnerable
        npc.moveTo(player.getLocation().getX(), player.getLocation().getY(), player.getLocation().getZ(), player.getLocation().getYaw(), 0);
        //balloon
        balloon = new ArmorStand(EntityType.ARMOR_STAND, world);
        balloon.setInvulnerable(true); //invulnerable true
        balloon.setInvisible(true); //Invisible true

        ArmorStand entityPunch = new ArmorStand(EntityType.ARMOR_STAND, world);
        entityPunch.setInvulnerable(true);
        entityPunch.setInvisible(true);
        entityPunch.moveTo(player.getLocation().getX(), player.getLocation().getY(), player.getLocation().getZ(), player.getLocation().getYaw(), player.getLocation().getPitch());
        leashed = new Pufferfish(EntityType.PUFFERFISH, world);
        ((Pufferfish)leashed).setLeashedTo(npc, true);
        leashed.setInvulnerable(true);
        leashed.setInvisible(true);
        leashed.setOnGround(true); //silent true
        //balloon
        //skin
        try {
            String[] skin = getFromPlayer(player);

            npc.getBukkitEntity().getProfile().getProperties().put("textures", new Property("textures", skin[0], skin[1]));
        }catch (NoSuchElementException ignored){

        }
        //skin
        // The client settings.
        ((CraftPlayer)player).getHandle().connection.send(new ClientboundSetEntityDataPacket(armorStand.getId(), armorStand.getEntityData().getNonDefaultValues()));

        //
        this.entity = npc.getBukkitEntity();
        this.punch = entityPunch.getBukkitEntity();
        this.armorStand = armorStand.getBukkitEntity();
        addNPC(this, player);
    }

    @Override
    public void addNPC(Player player, Location location) {
        MinecraftServer server = ((CraftServer) Bukkit.getServer()).getServer();
        ServerLevel world = ((CraftWorld) player.getWorld()).getHandle();
        GameProfile gameProfile = new GameProfile(UUID.randomUUID(), player.getName());
        ServerPlayer npc = new ServerPlayer(server, world, gameProfile, ClientInformation.createDefault());

        ArmorStand armorStand = new ArmorStand(EntityType.ARMOR_STAND, world);
        armorStand.moveTo(player.getLocation().getX(), player.getLocation().getY(), player.getLocation().getZ(), player.getLocation().getYaw(), 0);
        npc.moveTo(location.getX(), location.getY(), location.getZ(), location.getYaw(), 0);
        //balloon
        balloon = new ArmorStand(EntityType.ARMOR_STAND, world);
        balloon.setInvulnerable(true); //invulnerable true
        balloon.setInvisible(true); //Invisible true
        ArmorStand entityPunch = new ArmorStand(EntityType.ARMOR_STAND, world);
        entityPunch.setInvulnerable(true);
        entityPunch.setInvisible(true);
        entityPunch.moveTo(player.getLocation().getX(), player.getLocation().getY(), player.getLocation().getZ(), player.getLocation().getYaw(), player.getLocation().getPitch());
        leashed = new Pufferfish(EntityType.PUFFERFISH, world);
        ((Pufferfish)leashed).setLeashedTo(npc, true);
        leashed.setInvulnerable(true);
        leashed.setInvisible(true);
        leashed.setOnGround(true); //silent true
        //balloon
        //skin
        try {
            String[] skin = getFromPlayer(player);
            npc.getBukkitEntity().getProfile().getProperties().put("textures", new Property("textures", skin[0], skin[1]));
        }catch (NoSuchElementException ignored){

        }
        //skin

        // The client settings.

        //
        this.entity = npc.getBukkitEntity();
        this.punch = entityPunch.getBukkitEntity();
        this.armorStand = armorStand.getBukkitEntity();

        addNPC(this, player);
    }

    @Override
    public void removeNPC(Player player) {
        ServerGamePacketListenerImpl connection = ((CraftPlayer)player).getHandle().connection;
        connection.send(new ClientboundRemoveEntitiesPacket(armorStand.getEntityId(), entity.getEntityId(), punch.getEntityId(), balloon.getId(), leashed.getId()));
    }

    @Override
    public void removeBalloon(Player player) {
        ServerGamePacketListenerImpl connection = ((CraftPlayer)player).getHandle().connection;
        connection.send(new ClientboundRemoveEntitiesPacket(balloon.getId(), leashed.getId()));
    }

    @Override
    public void spawnNPC(Player player) {
        ServerPlayer entityPlayer = ((CraftPlayer)player).getHandle();
        ServerPlayer npc = ((CraftPlayer)this.entity).getHandle();
        ArmorStand armorStand = ((CraftArmorStand)this.armorStand).getHandle();
        armorStand.setInvulnerable(true); //invulnerable true
        armorStand.setInvisible(true); //Invisible true
        npc.connection = entityPlayer.connection;
        entityPlayer.connection.send(new ClientboundPlayerInfoUpdatePacket(Enum.valueOf(ClientboundPlayerInfoUpdatePacket.Action.class, "ADD_PLAYER"), npc));
        entityPlayer.connection.send(new ClientboundAddEntityPacket(npc));
        entityPlayer.connection.send(new ClientboundRotateHeadPacket(npc, (byte) (player.getLocation().getYaw() * 256 / 360)));
        entityPlayer.connection.send(new ClientboundAddEntityPacket(armorStand));
        //client settings
        entityPlayer.connection.send(new ClientboundSetEntityDataPacket(armorStand.getId(), armorStand.getEntityData().getNonDefaultValues()));
        //
        SynchedEntityData watcher = npc.getEntityData();
        byte bitmask = ((CraftPlayer)player).getHandle().getEntityData().get(new EntityDataAccessor<>(17, EntityDataSerializers.BYTE));
        watcher.set(new EntityDataAccessor<>(17, EntityDataSerializers.BYTE), bitmask);
        entityPlayer.connection.send(new ClientboundSetEntityDataPacket(npc.getId(), watcher.getNonDefaultValues()));
        new BukkitRunnable() {
            @Override
            public void run() {
                entityPlayer.connection.send(new ClientboundPlayerInfoRemovePacket(Collections.singletonList(npc.getBukkitEntity().getUniqueId())));
            }
        }.runTaskLater(Objects.requireNonNull(Bukkit.getPluginManager().getPlugin("MagicCosmetics")), 20L);
        addPassenger(player);
    }

    @Override
    public void lookNPC(Player player, float yaw) {
        ServerPlayer entityPlayer = ((CraftPlayer)this.entity).getHandle();
        ArmorStand armorStand = ((CraftArmorStand)this.armorStand).getHandle();
        armorStand.setInvulnerable(true); //invulnerable true
        armorStand.setInvisible(true); //Invisible true
        ServerGamePacketListenerImpl connection = ((CraftPlayer)player).getHandle().connection;
        connection.send(new ClientboundRotateHeadPacket(armorStand, (byte)(yaw * 256 / 360)));
        connection.send(new ClientboundMoveEntityPacket.Rot(armorStand.getId(), (byte)(yaw * 256 / 360), (byte)0, true));

        connection.send(new ClientboundRotateHeadPacket(entityPlayer, (byte)(yaw * 256 / 360)));
        connection.send(new ClientboundMoveEntityPacket.Rot(entityPlayer.getId(), (byte)(yaw * 256 / 360), (byte)0, true));
        //connection.b(new PacketPlayOutEntityTeleport(entityPlayer));
    }

    @Override
    public void armorStandSetItem(Player player, ItemStack itemStack) {
        ArmorStand entityPlayer = ((CraftArmorStand)this.armorStand).getHandle();
        ServerGamePacketListenerImpl connection = ((CraftPlayer)player).getHandle().connection;
        ArrayList<Pair<EquipmentSlot, net.minecraft.world.item.ItemStack>> list = new ArrayList<>();
        list.add(new Pair<>(EquipmentSlot.HEAD, CraftItemStack.asNMSCopy(itemStack)));
        connection.send(new ClientboundSetEquipmentPacket(entityPlayer.getId(), list));
    }

    @Override
    public void balloonSetItem(Player player, ItemStack itemStack) {
        ServerGamePacketListenerImpl connection = ((CraftPlayer)player).getHandle().connection;
        ArrayList<Pair<EquipmentSlot, net.minecraft.world.item.ItemStack>> list = new ArrayList<>();
        if(isBigHead()){
            list.add(new Pair<>(EquipmentSlot.MAINHAND, CraftItemStack.asNMSCopy(itemStack)));
        }else {
            list.add(new Pair<>(EquipmentSlot.HEAD, CraftItemStack.asNMSCopy(itemStack)));
        }
        connection.send(new ClientboundSetEquipmentPacket(balloon.getId(), list));
    }

    @Override
    public void balloonNPC(Player player, Location location, ItemStack itemStack, boolean bigHead){
        removeBalloon(player);
        //balloon
        ServerPlayer entityPlayer = ((CraftPlayer)this.entity).getHandle();
        ServerPlayer realPlayer = ((CraftPlayer)player).getHandle();
        balloonPosition = location.clone();
        balloon.moveTo(location.getX(), location.getY()-1.3, location.getZ(), location.getYaw(), location.getPitch());

        leashed.moveTo(location.getX(), location.getY(), location.getZ(), location.getYaw(), location.getPitch());
        this.bigHead = bigHead;
        if(isBigHead()){
            balloon.setRightArmPose(new Rotations(balloon.getRightArmPose().getX(), 0, 0));
        }
        realPlayer.connection.send(new ClientboundAddEntityPacket(balloon));
        realPlayer.connection.send(new ClientboundAddEntityPacket(leashed));
        realPlayer.connection.send(new ClientboundSetEntityDataPacket(balloon.getId(), balloon.getEntityData().getNonDefaultValues()));
        realPlayer.connection.send(new ClientboundSetEntityDataPacket(leashed.getId(), leashed.getEntityData().getNonDefaultValues()));
        realPlayer.connection.send(new ClientboundSetEntityLinkPacket(leashed, entityPlayer));
        balloonSetItem(player, itemStack);
    }

    @Override
    public void equipNPC(Player player, ItemSlot itemSlot, ItemStack itemStack) {
        ServerPlayer entityPlayer = ((CraftPlayer)this.entity).getHandle();
        ServerGamePacketListenerImpl connection = ((CraftPlayer)player).getHandle().connection;
        ArrayList<Pair<EquipmentSlot, net.minecraft.world.item.ItemStack>> list = new ArrayList<>();
        switch (itemSlot){
            case MAIN_HAND:
                list.add(new Pair<>(EquipmentSlot.MAINHAND, CraftItemStack.asNMSCopy(itemStack)));
                connection.send(new ClientboundSetEquipmentPacket(entityPlayer.getId(), list));
                break;
            case OFF_HAND:
                list.add(new Pair<>(EquipmentSlot.OFFHAND, CraftItemStack.asNMSCopy(itemStack)));
                connection.send(new ClientboundSetEquipmentPacket(entityPlayer.getId(), list));
                break;
            case BOOTS:
                list.add(new Pair<>(EquipmentSlot.FEET, CraftItemStack.asNMSCopy(itemStack)));
                connection.send(new ClientboundSetEquipmentPacket(entityPlayer.getId(), list));
                break;
            case LEGGINGS:
                list.add(new Pair<>(EquipmentSlot.LEGS, CraftItemStack.asNMSCopy(itemStack)));
                connection.send(new ClientboundSetEquipmentPacket(entityPlayer.getId(), list));
                break;
            case CHESTPLATE:
                list.add(new Pair<>(EquipmentSlot.CHEST, CraftItemStack.asNMSCopy(itemStack)));
                connection.send(new ClientboundSetEquipmentPacket(entityPlayer.getId(), list));
                break;
            case HELMET:
                list.add(new Pair<>(EquipmentSlot.HEAD, CraftItemStack.asNMSCopy(itemStack)));
                connection.send(new ClientboundSetEquipmentPacket(entityPlayer.getId(), list));
                break;
        }
    }

    @Override
    public void addPassenger(Player player) {
        if(entity == null) return;
        ArmorStand armorStand = ((CraftArmorStand)this.armorStand).getHandle();
        ServerPlayer p = ((CraftPlayer)player).getHandle();
        ServerPlayer entityPlayer = ((CraftPlayer)this.entity).getHandle();
        ClientboundSetPassengersPacket packetPlayOutMount = this.createDataSerializer(packetDataSerializer -> {
            packetDataSerializer.writeVarInt(entityPlayer.getId());
            packetDataSerializer.writeVarIntArray(new int[]{armorStand.getId()});
            return ClientboundSetPassengersPacket.STREAM_CODEC.decode(packetDataSerializer);
        });
        p.connection.send(packetPlayOutMount);
    }

    public void addPassenger(Player player, Entity entity1, Entity entity2) {
        if(entity1 == null) return;
        if(entity2 == null) return;
        ServerPlayer p = ((CraftPlayer)player).getHandle();
        ClientboundSetPassengersPacket packetPlayOutMount = this.createDataSerializer(packetDataSerializer -> {
            packetDataSerializer.writeVarInt(entity1.getId());
            packetDataSerializer.writeVarIntArray(new int[]{entity2.getId()});
            return ClientboundSetPassengersPacket.STREAM_CODEC.decode(packetDataSerializer);
        });
        p.connection.send(packetPlayOutMount);
    }

    public void animation(Player player){
        if(isBigHead()) {
            animationBigHead(player);
            return;
        }
        ServerPlayer p = ((CraftPlayer)player).getHandle();
        //
        if(balloonPosition == null) return;
        if (!floatLoop) {
            y += 0.01;
            balloonPosition.add(0, 0.01, 0);
            //standToLoc.setYaw(standToLoc.getYaw() - 3F);
            if (y > 0.10) {
                floatLoop = true;
            }
        } else {
            y -= 0.01;
            balloonPosition.subtract(0, 0.01, 0);
            //standToLoc.setYaw(standToLoc.getYaw() + 3F);
            if (y < (-0.11 + 0)) {
                floatLoop = false;
                rotate *= -1;
            }
        }
        if (!rotateLoop) {
            rot += 0.01;
            balloon.setHeadPose(new Rotations(balloon.getHeadPose().getX() - 0.5f, balloon.getHeadPose().getY(), balloon.getHeadPose().getZ() + rotate));
            //armorStand.setHeadPose(armorStand.getHeadPose().add(0, 0, rotate).subtract(0.008, 0, 0));
            if (rot > 0.20) {
                rotateLoop = true;
            }
        } else {
            rot -= 0.01;
            balloon.setHeadPose(new Rotations(balloon.getHeadPose().getX() + 0.5f, balloon.getHeadPose().getY(), balloon.getHeadPose().getZ() + rotate));
            //armorStand.setHeadPose(armorStand.getHeadPose().add(0.008, 0, rotate));//.subtract(0.006, 0, 0));
            if (rot < -0.20) {
                rotateLoop = false;
            }
        }
        leashed.absMoveTo(balloonPosition.getX(), balloonPosition.getY(), balloonPosition.getZ(), balloonPosition.getYaw(), balloonPosition.getPitch());
        balloon.absMoveTo(balloonPosition.getX(), balloonPosition.getY() - 1.3, balloonPosition.getZ(), balloonPosition.getYaw(), balloonPosition.getPitch());
        p.connection.send(new ClientboundSetEntityDataPacket(balloon.getId(), balloon.getEntityData().getNonDefaultValues()));
        p.connection.send(new ClientboundTeleportEntityPacket(leashed));
        p.connection.send(new ClientboundTeleportEntityPacket(balloon));
    }

    public void animationBigHead(Player player){
        ServerPlayer p = ((CraftPlayer)player).getHandle();
        //
        if(balloonPosition == null) return;
        if (!floatLoop) {
            y += 0.01;
            balloonPosition.add(0, 0.01, 0);
            //standToLoc.setYaw(standToLoc.getYaw() - 3F);
            if (y > 0.10) {
                floatLoop = true;
            }
        } else {
            y -= 0.01;
            balloonPosition.subtract(0, 0.01, 0);
            //standToLoc.setYaw(standToLoc.getYaw() + 3F);
            if (y < (-0.11 + 0)) {
                floatLoop = false;
                rotate *= -1;
            }
        }
        if (!rotateLoop) {
            rot += 0.01;
            balloon.setRightArmPose(new Rotations(balloon.getRightArmPose().getX() - 0.5f, balloon.getRightArmPose().getY(), balloon.getRightArmPose().getZ() + rotate));
            //armorStand.setHeadPose(armorStand.getHeadPose().add(0, 0, rotate).subtract(0.008, 0, 0));
            if (rot > 0.20) {
                rotateLoop = true;
            }
        } else {
            rot -= 0.01;
            balloon.setRightArmPose(new Rotations(balloon.getRightArmPose().getX() + 0.5f, balloon.getRightArmPose().getY(), balloon.getRightArmPose().getZ() + rotate));
            //armorStand.setHeadPose(armorStand.getHeadPose().add(0.008, 0, rotate));//.subtract(0.006, 0, 0));
            if (rot < -0.20) {
                rotateLoop = false;
            }
        }
        leashed.absMoveTo(balloonPosition.getX(), balloonPosition.getY(), balloonPosition.getZ(), balloonPosition.getYaw(), balloonPosition.getPitch());
        balloon.absMoveTo(balloonPosition.getX(), balloonPosition.getY() - 1.3, balloonPosition.getZ(), balloonPosition.getYaw(), balloonPosition.getPitch());
        p.connection.send(new ClientboundSetEntityDataPacket(balloon.getId(), balloon.getEntityData().getNonDefaultValues()));
        p.connection.send(new ClientboundTeleportEntityPacket(leashed));
        p.connection.send(new ClientboundTeleportEntityPacket(balloon));
    }

    @Override
    public NPC getNPC(Player player) {
        return npcs.get(player.getUniqueId());
    }

    private <T> T createDataSerializer(UnsafeFunction<FriendlyByteBuf, T> callback) {
        FriendlyByteBuf data = new FriendlyByteBuf(Unpooled.buffer());
        T result = null;
        try {
            result = callback.apply(data);
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            data.release();
        }
        return result;
    }

    @FunctionalInterface
    private interface UnsafeFunction<K, T> {
        T apply(K k) throws Exception;
    }

    public String[] getFromPlayer(Player playerBukkit) throws NoSuchElementException{
        ServerPlayer playerNMS = ((CraftPlayer) playerBukkit).getHandle();
        GameProfile profile = playerNMS.getBukkitEntity().getProfile();

        Property property = profile.getProperties().get("textures").iterator().next();
        String texture = property.value();
        String signature = property.signature();
        return new String[] {texture, signature};
    }
}
