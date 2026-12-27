package com.francobm.magicosmetics.nms.v1_18_R1;

import com.francobm.magicosmetics.nms.NPC.ItemSlot;
import com.francobm.magicosmetics.nms.NPC.NPC;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.authlib.GameProfile;
import com.mojang.authlib.properties.Property;
import com.mojang.datafixers.util.Pair;
import io.netty.buffer.Unpooled;
import net.minecraft.core.Rotations;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.game.ClientboundAddMobPacket;
import net.minecraft.network.protocol.game.ClientboundAddPlayerPacket;
import net.minecraft.network.protocol.game.ClientboundMoveEntityPacket;
import net.minecraft.network.protocol.game.ClientboundPlayerInfoPacket;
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
import org.bukkit.craftbukkit.v1_18_R1.CraftServer;
import org.bukkit.craftbukkit.v1_18_R1.CraftWorld;
import org.bukkit.craftbukkit.v1_18_R1.entity.CraftArmorStand;
import org.bukkit.craftbukkit.v1_18_R1.entity.CraftPlayer;
import org.bukkit.craftbukkit.v1_18_R1.inventory.CraftItemStack;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.scheduler.BukkitRunnable;

import java.io.IOException;
import java.io.InputStreamReader;
import java.net.URL;
import java.util.*;

public class NPCHandler extends NPC {
    private ArmorStand balloon;
    private LivingEntity leashed;

    @Override
    public void spawnPunch(Player player, Location location) {
        ServerPlayer entityPlayer = ((CraftPlayer)player).getHandle();
        ArmorStand entityPunch = ((CraftArmorStand)this.punch).getHandle();
        entityPunch.moveTo(location.getX(), location.getY(), location.getZ(), location.getYaw(), location.getPitch());
        float yaw = location.getYaw() * 256.0F / 360.0F;
        entityPlayer.connection.send(new ClientboundAddMobPacket(entityPunch));
        entityPlayer.connection.send(new ClientboundRotateHeadPacket(entityPunch, (byte) yaw));
        entityPlayer.connection.send(new ClientboundSetEntityDataPacket(entityPunch.getId(), entityPunch.getEntityData(), true));
        entityPlayer.connection.send(new ClientboundSetCameraPacket(entityPunch));
    }

    @Override
    public void addNPC(Player player) {
        MinecraftServer server = ((CraftServer) Bukkit.getServer()).getServer();
        ServerLevel world = ((CraftWorld) player.getWorld()).getHandle();
        GameProfile gameProfile = new GameProfile(UUID.randomUUID(), player.getName());
        ServerPlayer npc = new ServerPlayer(server, world, gameProfile);

        ArmorStand armorStand = new ArmorStand(EntityType.ARMOR_STAND, world);
        armorStand.moveTo(player.getLocation().getX(), player.getLocation().getY(), player.getLocation().getZ(), player.getLocation().getYaw(), 0);
        armorStand.setInvisible(true); //Invisible
        armorStand.setInvulnerable(true); //Invulnerable
        npc.moveTo(player.getLocation().getX(), player.getLocation().getY(), player.getLocation().getZ(), player.getLocation().getYaw(), 0);
        //npc.b(player.getLocation().getX(), player.getLocation().getY(), player.getLocation().getZ(), player.getLocation().getYaw(), player.getLocation().getPitch());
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
        leashed.setSilent(true); //silent true
        //balloon
        //skin
        try {
            String[] skin = getFromPlayer(player);
            npc.getGameProfile().getProperties().put("textures", new Property("textures", skin[0], skin[1]));
        }catch (NoSuchElementException ignored){

        }

        //skin
        // The client settings.
        SynchedEntityData watcher = armorStand.getEntityData();
        watcher.set(new EntityDataAccessor<>(0, EntityDataSerializers.BYTE), (byte)0x20);
        ClientboundSetEntityDataPacket packet = new ClientboundSetEntityDataPacket(armorStand.getId(), watcher, true);
        ((CraftPlayer)player).getHandle().connection.send(packet);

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
        ServerPlayer npc = new ServerPlayer(server, world, gameProfile);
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
        leashed.setSilent(true); //silent true
        //balloon
        //skin
        try {
            String[] skin = getFromPlayer(player);
            npc.getGameProfile().getProperties().put("textures", new Property("textures", skin[0], skin[1]));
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
        ServerPlayer entityPlayer = ((CraftPlayer)this.entity).getHandle();
        ArmorStand armorStand = ((CraftArmorStand)this.armorStand).getHandle();
        armorStand.setInvulnerable(true); //invulnerable true
        armorStand.setInvisible(true); //Invisible true
        armorStand.setMarker(true); //Marker true
        ServerGamePacketListenerImpl connection = ((CraftPlayer)player).getHandle().connection;
        connection.send(new ClientboundPlayerInfoPacket(ClientboundPlayerInfoPacket.Action.ADD_PLAYER, entityPlayer));
        connection.send(new ClientboundAddPlayerPacket(entityPlayer));
        connection.send(new ClientboundRotateHeadPacket(entityPlayer, (byte) (player.getLocation().getYaw() * 256 / 360)));
        connection.send(new ClientboundAddMobPacket(armorStand));
        //client settings
        connection.send(new ClientboundSetEntityDataPacket(armorStand.getId(), armorStand.getEntityData(), true));
        SynchedEntityData watcher = entityPlayer.getEntityData();
        byte bitmask = ((CraftPlayer)player).getHandle().getEntityData().get(new EntityDataAccessor<>(17, EntityDataSerializers.BYTE));
        watcher.set(new EntityDataAccessor<>(17, EntityDataSerializers.BYTE), bitmask);
        connection.send(new ClientboundSetEntityDataPacket(entityPlayer.getId(), watcher, true));
        //
        new BukkitRunnable() {
            @Override
            public void run() {
                connection.send(new ClientboundPlayerInfoPacket(ClientboundPlayerInfoPacket.Action.REMOVE_PLAYER, entityPlayer));
            }
        }.runTaskLater(Objects.requireNonNull(Bukkit.getPluginManager().getPlugin("MagicCosmetics")), 20L);
        //addPassenger(player);
        addPassenger(player);
    }

    @Override
    public void lookNPC(Player player, float yaw) {
        ServerPlayer entityPlayer = ((CraftPlayer)this.entity).getHandle();
        ArmorStand armorStand = ((CraftArmorStand)this.armorStand).getHandle();

        ServerGamePacketListenerImpl connection = ((CraftPlayer)player).getHandle().connection;
        connection.send(new ClientboundRotateHeadPacket(armorStand, (byte)(yaw * 256 / 360)));
        connection.send(new ClientboundMoveEntityPacket.Rot(armorStand.getId(), (byte)(yaw * 256 / 360), (byte)0, true));

        connection.send(new ClientboundRotateHeadPacket(entityPlayer, (byte)(yaw * 256 / 360)));
        connection.send(new ClientboundMoveEntityPacket.Rot(entityPlayer.getId(), (byte)(yaw * 256 / 360), (byte)0, true));
        //connection.a(new PacketPlayOutEntityTeleport(entityPlayer));
    }

    @Override
    public void armorStandSetItem(Player player, ItemStack itemStack) {
        ArmorStand entityPlayer = ((CraftArmorStand)this.armorStand).getHandle();
        ServerGamePacketListenerImpl connection = ((CraftPlayer)player).getHandle().connection;
        ArrayList<Pair<EquipmentSlot, net.minecraft.world.item.ItemStack>> list = new ArrayList<>();
        list.add(new Pair<>(EquipmentSlot.HEAD, CraftItemStack.asNMSCopy(itemStack)));
        connection.send(new ClientboundSetEquipmentPacket(entityPlayer.getId(), list));
        /*if(itemStack == null || itemStack.getType() == Material.AIR){
            return;
        }*/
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
        ServerGamePacketListenerImpl connection = ((CraftPlayer)player).getHandle().connection;
        balloonPosition = location.clone();
        balloon.moveTo(location.getX(), location.getY()-1.2, location.getZ(), location.getYaw(), location.getPitch());

        leashed.moveTo(location.getX(), location.getY(), location.getZ(), location.getYaw(), location.getPitch());
        this.bigHead = bigHead;
        if(isBigHead()){
            balloon.setRightArmPose(new Rotations(balloon.rightArmPose.getX(), 0, 0));
        }
        connection.send(new ClientboundAddMobPacket(balloon));
        connection.send(new ClientboundAddMobPacket(leashed));
        SynchedEntityData watcher1 = balloon.getEntityData();
        watcher1.set(new EntityDataAccessor<>(0, EntityDataSerializers.BYTE), (byte)0x20);
        connection.send(new ClientboundSetEntityDataPacket(balloon.getId(), watcher1, true));
        SynchedEntityData watcher2 = leashed.getEntityData();
        watcher2.set(new EntityDataAccessor<>(4, EntityDataSerializers.BOOLEAN), leashed.isSilent());
        connection.send(new ClientboundSetEntityDataPacket(leashed.getId(), watcher2, true));
        connection.send(new ClientboundSetEntityLinkPacket(leashed, entityPlayer));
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
            return new ClientboundSetPassengersPacket(packetDataSerializer);
        });
        p.connection.send(packetPlayOutMount);
    }

    public void addPassenger(Player player, Entity entity) {
        ServerPlayer p = ((CraftPlayer)player).getHandle();
        ClientboundSetPassengersPacket packetPlayOutMount = this.createDataSerializer(packetDataSerializer -> {
            packetDataSerializer.writeVarInt(p.getId());
            packetDataSerializer.writeVarIntArray(new int[]{entity.getId()});
            return new ClientboundSetPassengersPacket(packetDataSerializer);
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
            return new ClientboundSetPassengersPacket(packetDataSerializer);
        });
        p.connection.send(packetPlayOutMount);
    }

    public void animation(Player player){
        if(isBigHead()){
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
        p.connection.send(new ClientboundSetEntityDataPacket(balloon.getId(), balloon.getEntityData(), true));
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
            balloon.setRightArmPose(new Rotations(balloon.rightArmPose.getX() - 0.5f, balloon.rightArmPose.getY(), balloon.rightArmPose.getZ() + rotate));
            //armorStand.setHeadPose(armorStand.getHeadPose().add(0, 0, rotate).subtract(0.008, 0, 0));
            if (rot > 0.20) {
                rotateLoop = true;
            }
        } else {
            rot -= 0.01;
            balloon.setRightArmPose(new Rotations(balloon.rightArmPose.getX() + 0.5f, balloon.rightArmPose.getY(), balloon.rightArmPose.getZ() + rotate));
            //armorStand.setHeadPose(armorStand.getHeadPose().add(0.008, 0, rotate));//.subtract(0.006, 0, 0));
            if (rot < -0.20) {
                rotateLoop = false;
            }
        }
        leashed.absMoveTo(balloonPosition.getX(), balloonPosition.getY(), balloonPosition.getZ(), balloonPosition.getYaw(), balloonPosition.getPitch());
        balloon.absMoveTo(balloonPosition.getX(), balloonPosition.getY() - 1.3, balloonPosition.getZ(), balloonPosition.getYaw(), balloonPosition.getPitch());
        p.connection.send(new ClientboundSetEntityDataPacket(balloon.getId(), balloon.getEntityData(), true));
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
        GameProfile profile = playerNMS.getGameProfile();

        Property property = profile.getProperties().get("textures").iterator().next();
        String texture = property.getValue();
        String signature = property.getSignature();
        return new String[] {texture, signature};
        //CustomCosmetics.getInstance().getLogger().warning("NPC Skin: Player " + playerBukkit.getName() + " not have skin!");
    }

    public String[] getFromName(String name) throws IOException {
        URL url_0 = new URL("https://api.mojang.com/users/profiles/minecraft/" + name);
        InputStreamReader reader_0 = new InputStreamReader(url_0.openStream());
        String uuid = JsonParser.parseReader(reader_0).getAsJsonObject().get("id").getAsString();

        URL url_1 = new URL("https://sessionserver.mojang.com/session/minecraft/profile/" + uuid + "?unsigned=false");
        InputStreamReader reader_1 = new InputStreamReader(url_1.openStream());
        JsonObject textureProperty = JsonParser.parseReader(reader_1).getAsJsonObject().get("properties").getAsJsonArray().get(0).getAsJsonObject();
        String texture = textureProperty.get("value").getAsString();
        String signature = textureProperty.get("signature").getAsString();

        return new String[] {texture, signature};
        //CustomCosmetics.getInstance().getLogger().severe("Could not get skin data from session servers!");
        //CustomCosmetics.getInstance().getLogger().severe("parsing to player skin..");
    }
}
