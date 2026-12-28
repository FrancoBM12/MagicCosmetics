package com.francobm.magicosmetics.nms.v1_18_R2;

import com.francobm.magicosmetics.nms.IRangeManager;
import com.francobm.magicosmetics.nms.v1_18_R2.cache.*;
import com.francobm.magicosmetics.nms.v1_18_R2.models.PacketReaderHandler;
import com.francobm.magicosmetics.nms.NPC.ItemSlot;
import com.francobm.magicosmetics.nms.NPC.NPC;
import com.francobm.magicosmetics.nms.version.Version;
import com.francobm.magicosmetics.nms.bag.EntityBag;
import com.francobm.magicosmetics.nms.bag.PlayerBag;
import com.francobm.magicosmetics.nms.balloon.EntityBalloon;
import com.francobm.magicosmetics.nms.balloon.PlayerBalloon;
import com.francobm.magicosmetics.nms.spray.CustomSpray;
import com.google.common.collect.Lists;
import com.mojang.datafixers.util.Pair;
import io.netty.buffer.Unpooled;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.TranslatableComponent;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.network.protocol.game.ClientboundGameEventPacket;
import net.minecraft.network.protocol.game.ClientboundOpenScreenPacket;
import net.minecraft.network.protocol.game.ClientboundPlayerInfoPacket;
import net.minecraft.network.protocol.game.ClientboundRemoveEntitiesPacket;
import net.minecraft.network.protocol.game.ClientboundSetCameraPacket;
import net.minecraft.network.protocol.game.ClientboundSetEntityDataPacket;
import net.minecraft.network.protocol.game.ClientboundSetEntityLinkPacket;
import net.minecraft.network.protocol.game.ClientboundSetEquipmentPacket;
import net.minecraft.network.protocol.game.ClientboundSetPassengersPacket;
import net.minecraft.network.protocol.game.ClientboundTeleportEntityPacket;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ChunkMap;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.world.entity.AreaEffectCloud;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.animal.Pufferfish;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.level.GameType;
import org.bukkit.Bukkit;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.block.BlockFace;
import org.bukkit.craftbukkit.v1_18_R2.CraftWorld;
import org.bukkit.craftbukkit.v1_18_R2.entity.CraftEntity;
import org.bukkit.craftbukkit.v1_18_R2.entity.CraftLivingEntity;
import org.bukkit.craftbukkit.v1_18_R2.entity.CraftPlayer;
import org.bukkit.craftbukkit.v1_18_R2.inventory.CraftItemStack;
import org.bukkit.entity.*;
import org.bukkit.event.inventory.InventoryType;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.SkullMeta;
import org.bukkit.map.MapView;
import org.bukkit.profile.PlayerProfile;
import org.bukkit.profile.PlayerTextures;

import java.lang.reflect.Field;
import java.net.MalformedURLException;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

public class VersionHandler extends Version {

    public VersionHandler() {
        this.packetReader = new PacketReaderHandler();
    }

    @Override
    public void setSpectator(Player player) {
        player.setGameMode(GameMode.SPECTATOR);
        ServerPlayer p = ((CraftPlayer)player).getHandle();
        ClientboundPlayerInfoPacket packet = new ClientboundPlayerInfoPacket(ClientboundPlayerInfoPacket.Action.UPDATE_GAME_MODE, p);
        try {
            Field packetField = packet.getClass().getDeclaredField("b"); // Mojang: passengers (strings are not remapped)
            packetField.setAccessible(true);
            ArrayList<ClientboundPlayerInfoPacket.PlayerUpdate> list = Lists.newArrayList();
            list.add(new ClientboundPlayerInfoPacket.PlayerUpdate(p.getGameProfile(), 0, GameType.CREATIVE, p.getTabListDisplayName()));
            packetField.set(packet, list);
            p.connection.send(packet);
            ClientboundGameEventPacket packetPlayOutGameStateChange = new ClientboundGameEventPacket(ClientboundGameEventPacket.CHANGE_GAME_MODE, 3f);
            p.connection.send(packetPlayOutGameStateChange);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void createNPC(Player player) {
        NPC npc = new NPCHandler();
        npc.addNPC(player);
        npc.spawnNPC(player);
    }

    @Override
    public void createNPC(Player player, Location location) {
        NPC npc = new NPCHandler();
        npc.addNPC(player, location);
        npc.spawnNPC(player);
    }

    @Override
    public NPC getNPC(Player player) {
        return NPC.npcs.get(player.getUniqueId());
    }

    @Override
    public void removeNPC(Player player) {
        NPC npc = NPC.npcs.get(player.getUniqueId());
        if(npc == null) return;
        npc.removeNPC(player);
        NPC.npcs.remove(player.getUniqueId());
    }

    @Override
    public NPC getNPC() {
        return new NPCHandler();
    }

    @Override
    public PlayerBag createPlayerBag(Player player, double distance, float height, ItemStack backPackItem, ItemStack backPackItemForMe, boolean isDisplay) {
        return new PlayerBagHandler(player, createRangeManager(player), distance, height, backPackItem, backPackItemForMe);
    }

    @Override
    public EntityBag createEntityBag(Entity entity, double distance) {
        return new EntityBagHandler(entity, distance);
    }

    @Override
    public PlayerBalloon createPlayerBalloon(Player player, double space, double distance, boolean bigHead, boolean invisibleLeash) {
        return new PlayerBalloonHandler(player, space, distance, bigHead, invisibleLeash);
    }

    @Override
    public EntityBalloon createEntityBalloon(Entity entity, double space, double distance, boolean bigHead, boolean invisibleLeash) {
        return new EntityBalloonHandler(entity, space, distance, bigHead, invisibleLeash);
    }

    @Override
    public CustomSpray createCustomSpray(Player player, Location location, BlockFace blockFace, ItemStack itemStack, MapView mapView, int rotation) {
        return new CustomSprayHandler(player, location, blockFace, itemStack, mapView, rotation);
    }

    @Override
    public void equip(LivingEntity livingEntity, ItemSlot itemSlot, ItemStack itemStack) {
        //for(Player p : Bukkit.getOnlinePlayers()){
        ArrayList<Pair<EquipmentSlot, net.minecraft.world.item.ItemStack>> list = new ArrayList<>();
        switch (itemSlot){
            case MAIN_HAND:
                list.add(new Pair<>(EquipmentSlot.MAINHAND, CraftItemStack.asNMSCopy(itemStack)));
                break;
            case OFF_HAND:
                list.add(new Pair<>(EquipmentSlot.OFFHAND, CraftItemStack.asNMSCopy(itemStack)));
                break;
            case BOOTS:
                list.add(new Pair<>(EquipmentSlot.FEET, CraftItemStack.asNMSCopy(itemStack)));
                break;
            case LEGGINGS:
                list.add(new Pair<>(EquipmentSlot.LEGS, CraftItemStack.asNMSCopy(itemStack)));
                break;
            case CHESTPLATE:
                list.add(new Pair<>(EquipmentSlot.CHEST, CraftItemStack.asNMSCopy(itemStack)));
                break;
            case HELMET:
                list.add(new Pair<>(EquipmentSlot.HEAD, CraftItemStack.asNMSCopy(itemStack)));
                break;
        }
        for(Player p : Bukkit.getOnlinePlayers()){
            ServerGamePacketListenerImpl connection = ((CraftPlayer)p).getHandle().connection;
            connection.send(new ClientboundSetEquipmentPacket(livingEntity.getEntityId(), list));
            /*Bukkit.getScheduler().runTaskAsynchronously(Bukkit.getPluginManager().getPlugin("MagicCosmetics"), () -> {
                connection.a(new PacketPlayOutEntityEquipment(livingEntity.getEntityId(), list));
            });*/
        }
    }

    @Override
    public void updateTitle(Player player, String title) {
        ServerPlayer entityPlayer = ((CraftPlayer)player).getHandle();
        if(player.getOpenInventory().getTopInventory().getType() != InventoryType.CHEST) return;
        ClientboundOpenScreenPacket packet = null;
        switch (player.getOpenInventory().getTopInventory().getSize()/9){
            case 1:
                packet = new ClientboundOpenScreenPacket(entityPlayer.containerMenu.containerId, MenuType.GENERIC_9x1, new TranslatableComponent(title));
                break;
            case 2:
                packet = new ClientboundOpenScreenPacket(entityPlayer.containerMenu.containerId, MenuType.GENERIC_9x2, new TranslatableComponent(title));
                break;
            case 3:
                packet = new ClientboundOpenScreenPacket(entityPlayer.containerMenu.containerId, MenuType.GENERIC_9x3, new TranslatableComponent(title));
                break;
            case 4:
                packet = new ClientboundOpenScreenPacket(entityPlayer.containerMenu.containerId, MenuType.GENERIC_9x4, new TranslatableComponent(title));
                break;
            case 5:
                packet = new ClientboundOpenScreenPacket(entityPlayer.containerMenu.containerId, MenuType.GENERIC_9x5, new TranslatableComponent(title));
                break;
            case 6:
                packet = new ClientboundOpenScreenPacket(entityPlayer.containerMenu.containerId, MenuType.GENERIC_9x6, new TranslatableComponent(title));
                break;
        }
        if(packet == null) return;
        entityPlayer.connection.send(packet);
        entityPlayer.containerMenu.sendAllDataToRemote();
    }

    public void testBackPackFake(Player player, int clouds) {
        ServerPlayer entityPlayer = ((CraftPlayer)player).getHandle();
        Location location = player.getLocation();
        List<Integer> list = new ArrayList<>();
        net.minecraft.world.entity.decoration.ArmorStand entityArmorStand = new net.minecraft.world.entity.decoration.ArmorStand(EntityType.ARMOR_STAND, ((CraftWorld)player.getWorld()).getHandle());
        entityArmorStand.moveTo(location.getX(), location.getY(), location.getZ(), location.getYaw(), location.getPitch());
        entityPlayer.connection.send(new ClientboundAddEntityPacket(entityArmorStand));
        entityPlayer.connection.send(new ClientboundSetEntityDataPacket(entityArmorStand.getId(), entityArmorStand.getEntityData(), true));

        for(int i = 0; i < clouds; i++) {
            AreaEffectCloud entityAreaEffectCloud = new AreaEffectCloud(EntityType.AREA_EFFECT_CLOUD, ((CraftWorld)player.getWorld()).getHandle());
            entityAreaEffectCloud.setRadius(0f);
            entityAreaEffectCloud.moveTo(location.getX(), location.getY(), location.getZ(), location.getYaw(), location.getPitch());
            entityPlayer.connection.send(new ClientboundAddEntityPacket(entityAreaEffectCloud));
            entityPlayer.connection.send(new ClientboundSetEntityDataPacket(entityAreaEffectCloud.getId(), entityAreaEffectCloud.getEntityData(), true));
            list.add(entityAreaEffectCloud.getId());
            //Bukkit.getLogger().info("bounding-box: " + entityAreaEffectCloud.cw().e);
        }
        for(int i = 0; i < clouds; i++) {
            if(i == 0){
                mount(entityPlayer, player.getEntityId(), list.get(i));
                continue;
            }
            mount(entityPlayer, list.get(i - 1), list.get(i));
        }
        mount(entityPlayer, list.get(list.size() - 1), entityArmorStand.getId());
    }

    public void mount(ServerPlayer entityPlayer, int entity, int passenger) {
        ClientboundSetPassengersPacket packetPlayOutMount = this.createDataSerializer(packetDataSerializer -> {
            packetDataSerializer.writeVarInt(entity);
            packetDataSerializer.writeVarIntArray(new int[]{passenger});
            return new ClientboundSetPassengersPacket(packetDataSerializer);
        });
        entityPlayer.connection.send(packetPlayOutMount);
    }

    @Override
    public void setCamera(Player player, Entity entity) {
        net.minecraft.world.entity.Entity e = ((CraftEntity)entity).getHandle();
        ServerPlayer entityPlayer = ((CraftPlayer)player).getHandle();
        entityPlayer.connection.send(new ClientboundSetCameraPacket(e));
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

    public ArmorStand createArmor(Player player) {
        net.minecraft.world.entity.decoration.ArmorStand entityArmorStand = new net.minecraft.world.entity.decoration.ArmorStand(EntityType.ARMOR_STAND, ((CraftWorld)player.getWorld()).getHandle());
        entityArmorStand.moveTo(player.getLocation().getX(), player.getLocation().getY(), player.getLocation().getZ(), player.getLocation().getYaw(), player.getLocation().getPitch());
        ((CraftPlayer)player).getHandle().connection.send(new ClientboundAddEntityPacket(entityArmorStand));
        ((CraftPlayer)player).getHandle().connection.send(new ClientboundSetEntityDataPacket(entityArmorStand.getId(), entityArmorStand.getEntityData(), true));
        return (ArmorStand) entityArmorStand.getBukkitEntity();
    }

    @Override
    public ItemStack setNBTCosmetic(ItemStack itemStack, String key) {
        if(itemStack == null) return null;
        net.minecraft.world.item.ItemStack itemCosmetic = CraftItemStack.asNMSCopy(itemStack);
        itemCosmetic.getOrCreateTag().putString("magic_cosmetic", key);
        return CraftItemStack.asBukkitCopy(itemCosmetic);
    }

    @Override
    public String isNBTCosmetic(ItemStack itemStack) {
        if(itemStack == null) return null;
        net.minecraft.world.item.ItemStack itemCosmetic = CraftItemStack.asNMSCopy(itemStack);
        return itemCosmetic.getOrCreateTag().getString("magic_cosmetic");
    }

    @Override
    public PufferFish spawnFakePuffer(Location location) {
        Pufferfish entityPufferFish = new Pufferfish(EntityType.PUFFERFISH, ((CraftWorld)location.getWorld()).getHandle());
        entityPufferFish.moveTo(location.getX(), location.getY(), location.getZ(), location.getYaw(), location.getPitch());
        return (PufferFish) entityPufferFish.getBukkitEntity();
    }

    @Override
    public ArmorStand spawnArmorStand(Location location) {
        net.minecraft.world.entity.decoration.ArmorStand entityPufferFish = new net.minecraft.world.entity.decoration.ArmorStand(EntityType.ARMOR_STAND, ((CraftWorld)location.getWorld()).getHandle());
        entityPufferFish.moveTo(location.getX(), location.getY(), location.getZ(), location.getYaw(), location.getPitch());
        return (ArmorStand) entityPufferFish.getBukkitEntity();
    }

    @Override
    public void showEntity(LivingEntity entity, Player... viewers) {
        net.minecraft.world.entity.LivingEntity entityClient = ((CraftLivingEntity) entity).getHandle();
        entityClient.setInvisible(true);
        SynchedEntityData dataWatcher = entityClient.getEntityData();
        ClientboundAddEntityPacket packet = new ClientboundAddEntityPacket(entityClient);
        ClientboundSetEntityDataPacket metadata = new ClientboundSetEntityDataPacket(entity.getEntityId(), dataWatcher, true);
        for(Player viewer : viewers) {
            ServerPlayer view = ((CraftPlayer)viewer).getHandle();
            view.connection.send(packet);
            view.connection.send(metadata);
        }
    }

    @Override
    public void despawnFakeEntity(Entity entity, Player... viewers) {
        ClientboundRemoveEntitiesPacket packet = new ClientboundRemoveEntitiesPacket(entity.getEntityId());
        for(Player viewer : viewers) {
            ServerPlayer view = ((CraftPlayer)viewer).getHandle();
            view.connection.send(packet);
        }
    }

    @Override
    public void attachFakeEntity(Entity entity, Entity leashed, Player... viewers) {
        ServerPlayer entityPlayer = ((CraftPlayer) entity).getHandle();
        ClientboundSetEntityLinkPacket packet = new ClientboundSetEntityLinkPacket(((CraftEntity)leashed).getHandle(), entityPlayer);
        for(Player viewer : viewers) {
            ServerPlayer view = ((CraftPlayer)viewer).getHandle();
            view.connection.send(packet);
        }
    }

    @Override
    public void updatePositionFakeEntity(Entity leashed, Location location) {
        net.minecraft.world.entity.Entity entity = ((CraftEntity)leashed).getHandle();
        entity.moveTo(location.getX(), location.getY(), location.getZ(), location.getYaw(), location.getPitch());
    }

    @Override
    public void teleportFakeEntity(Entity leashed, Set<Player> viewers) {
        net.minecraft.world.entity.Entity entity = ((CraftEntity)leashed).getHandle();
        ClientboundTeleportEntityPacket packet = new ClientboundTeleportEntityPacket(entity);
        for(Player viewer : viewers) {
            ServerPlayer view = ((CraftPlayer)viewer).getHandle();
            view.connection.send(packet);
        }
    }

    @Override
    public ItemStack getItemWithNBTsCopy(ItemStack itemToCopy, ItemStack cosmetic) {
        net.minecraft.world.item.ItemStack copy = CraftItemStack.asNMSCopy(itemToCopy);
        if(!copy.hasTag()) return cosmetic;
        net.minecraft.world.item.ItemStack cosmeticItem = CraftItemStack.asNMSCopy(cosmetic);
        for(String key : copy.getTag().getAllKeys()){
            if(key.equals("display") || key.equals("CustomModelData")) continue;
            if(key.equals("PublicBukkitValues")) {
                CompoundTag compound = copy.getTag().getCompound(key);
                CompoundTag realCompound = cosmeticItem.getTag().getCompound(key);
                Set<String> keys = compound.getAllKeys();
                for (String compoundKey : keys){
                    realCompound.put(compoundKey, compound.get(compoundKey));
                }
                cosmeticItem.getOrCreateTag().put(key, realCompound);
                continue;
            }
            cosmeticItem.getOrCreateTag().put(key, copy.getTag().get(key));
        }
        return CraftItemStack.asBukkitCopy(cosmeticItem);
    }

    public ItemStack getItemSavedWithNBTsUpdated(ItemStack itemCombined, ItemStack itemStack) {
        net.minecraft.world.item.ItemStack copy = CraftItemStack.asNMSCopy(itemCombined);
        if(!copy.hasTag()) return itemStack;
        net.minecraft.world.item.ItemStack realItem = CraftItemStack.asNMSCopy(itemStack);
        if(!realItem.hasTag()) return itemStack;
        for(String key : copy.getTag().getAllKeys()){
            if(key.equals("display") || key.equals("CustomModelData")) continue;
            if(key.equals("PublicBukkitValues")) {
                CompoundTag compound = copy.getTag().getCompound(key);
                CompoundTag realCompound = realItem.getTag().getCompound(key);
                Set<String> keys = compound.getAllKeys();
                for (String compoundKey : keys){
                    if(!realCompound.contains(compoundKey)) continue;
                    realCompound.put(compoundKey, compound.get(compoundKey));
                }
                realItem.getTag().put(key, realCompound);
                continue;
            }
            if(!realItem.getTag().contains(key)) continue;
            realItem.getTag().put(key, copy.getTag().get(key));
        }
        return CraftItemStack.asBukkitCopy(realItem);
    }

    public ItemStack getCustomHead(ItemStack itemStack, String texture){
        if(itemStack == null) return null;
        if(texture.isEmpty()){
            return itemStack;
        }
        PlayerProfile profile = Bukkit.createPlayerProfile(RANDOM_UUID);
        PlayerTextures textures = profile.getTextures();
        URL urlObject;
        try {
            urlObject = new URL(texture);
        } catch (MalformedURLException exception) {
            try {
                urlObject = getUrlFromBase64(texture);
            } catch (MalformedURLException e) {
                throw new RuntimeException(e);
            }
        }
        textures.setSkin(urlObject);
        profile.setTextures(textures);
        SkullMeta skullMeta = (SkullMeta) itemStack.getItemMeta();
        if(skullMeta == null) return itemStack;
        skullMeta.setOwnerProfile(profile);
        itemStack.setItemMeta(skullMeta);
        return itemStack;
    }

    @Override
    public IRangeManager createRangeManager(Entity entity) {
        ServerLevel level = ((CraftWorld)entity.getWorld()).getHandle();
        ChunkMap.TrackedEntity trackedEntity = level.getChunkSource().chunkMap.entityMap.get(entity.getEntityId());
        return new RangeManager(trackedEntity);
    }
}
