package com.francobm.magicosmetics.cache.cosmetics.balloons;

import com.francobm.magicosmetics.MagicCosmetics;
import com.francobm.magicosmetics.api.Cosmetic;
import com.francobm.magicosmetics.api.CosmeticType;
import com.francobm.magicosmetics.cache.RotationType;
import com.francobm.magicosmetics.nms.balloon.BalloonMotion;
import com.francobm.magicosmetics.nms.balloon.EntityBalloon;
import com.francobm.magicosmetics.nms.balloon.PlayerBalloon;
import org.bukkit.Color;
import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.*;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffectType;
import org.bukkit.util.Vector;

public class Balloon extends Cosmetic {
    private ArmorStand armorStand;
    private PufferFish leashed;
    // Updated from an async task and removed from the main thread.
    private volatile PlayerBalloon playerBalloon;
    private volatile EntityBalloon entityBalloon;
    private BalloonMotion motion = new BalloonMotion();
    private double space;
    private boolean rotation;
    private RotationType rotationType;
    private BalloonEngine balloonEngine;
    private BalloonIA balloonIA;
    protected double distance;
    private double SQUARED_WALKING;
    private boolean bigHead;
    private boolean invisibleLeash;
    private boolean instantFollow;

    public Balloon(String id, String name, ItemStack itemStack, int modelData, boolean colored, double space, CosmeticType cosmeticType, Color color, boolean rotation, RotationType rotationType, BalloonEngine balloonEngine, BalloonIA balloonIA, double distance, String permission, boolean texture, boolean bigHead, boolean hideMenu, boolean invisibleLeash, boolean useEmote, boolean instantFollow, NamespacedKey namespacedKey) {
        super(id, name, itemStack, modelData, colored, cosmeticType, color, permission, texture, hideMenu, useEmote, namespacedKey);
        this.space = space;
        this.rotation = rotation;
        this.rotationType = rotationType;
        this.distance = distance;
        this.balloonEngine = balloonEngine;
        this.balloonIA = balloonIA;
        this.SQUARED_WALKING = 5.5 * space;
        this.bigHead = bigHead;
        this.invisibleLeash = invisibleLeash;
        this.instantFollow = instantFollow;
    }

    @Override
    protected void updateCosmetic(Cosmetic cosmetic) {
        super.updateCosmetic(cosmetic);
        Balloon balloon = (Balloon) cosmetic;
        this.space = balloon.space;
        this.rotation = balloon.rotation;
        this.rotationType = balloon.rotationType;
        this.distance = balloon.distance;
        this.balloonEngine = balloon.balloonEngine;
        this.balloonIA = balloon.balloonIA;
        this.SQUARED_WALKING = 5.5 * space;
        this.bigHead = balloon.bigHead;
        this.invisibleLeash = balloon.invisibleLeash;
        this.instantFollow = balloon.instantFollow;
    }

    public double getSpace() {
        return space;
    }

    public boolean isRotation() {
        return rotation;
    }

    public boolean isInstantFollow() {
        return instantFollow;
    }

    public RotationType getRotationType() {
        return rotationType;
    }

    public BalloonEngine getBalloonEngine() {
        return balloonEngine;
    }

    public void active(Entity entity){
        if(entity == null) {
            remove();
            return;
        }
        if(balloonIA != null) {
            if(invisibleLeash){
                if(balloonIA.getCustomEntity() == null) {
                    if(entity.isDead()) return;
                    remove();
                    balloonIA.spawn(entity.getLocation().clone().add(0, space, 0).add(entity.getLocation().clone().getDirection().normalize().multiply(-1)));
                    balloonIA.detectPlayers(leashed, entity);
                    if (isColored()) {
                        balloonIA.paintBalloon(getColor());
                    }
                }
                balloonIA.detectPlayers(leashed, entity);
                update(entity);
                return;
            }
            if(balloonIA.getCustomEntity() == null) {
                if(entity.isDead()) return;
                remove();
                balloonIA.spawn(entity.getLocation().clone().add(0, space, 0).add(entity.getLocation().clone().getDirection().normalize().multiply(-1)));
                leashed = balloonIA.spawnLeash(balloonIA.getLeashBone().getLocation());
                balloonIA.detectPlayers(leashed, entity);
                if (isColored()) {
                    balloonIA.paintBalloon(getColor());
                }
            }
            balloonIA.detectPlayers(leashed, entity);
            update(entity);
            return;
        }
        if(balloonEngine != null){
            if(invisibleLeash) {
                if(balloonEngine.getBalloonUniqueId() == null){
                    if(entity.isDead()) return;
                    remove();
                    armorStand = balloonEngine.spawnModel(entity.getLocation().clone().add(0, space, 0).add(entity.getLocation().clone().getDirection().normalize().multiply(-1)));
                    if (isColored()) {
                        balloonEngine.tintModel(getColor());
                    }
                }
                update(entity);
                return;
            }
            if(balloonEngine.getBalloonUniqueId() == null){
                if(entity.isDead()) return;
                remove();
                armorStand = balloonEngine.spawnModel(entity.getLocation().clone().add(0, space, 0).add(entity.getLocation().clone().getDirection().normalize().multiply(-1)));
                balloonEngine.spawnLeash(entity);
                if (isColored()) {
                    balloonEngine.tintModel(getColor());
                }
            }
            update(entity);
            return;
        }
        EntityBalloon current = entityBalloon;
        if(current == null){
            if(entity.isDead()) return;

            remove();
            current = MagicCosmetics.getInstance().getVersion().createEntityBalloon(entity, space, distance, bigHead, invisibleLeash);
            entityBalloon = current;
            current.spawn(false);
        }
        if(entity instanceof Player){
            current.setItem(getItemColor((Player) entity));
        }else {
            current.setItem(getItemColor());
        }
        current.rotate(rotation, rotationType, (float) MagicCosmetics.getInstance().balloonRotation);
        current.update();
        if(entityBalloon == current) current.spawn(true);
        if(entityBalloon != current) current.remove();
    }

    @Override
    public void lendToEntity() {
        if(balloonIA != null) {
            if(invisibleLeash) {
                if(balloonIA.getCustomEntity() == null) {
                    if(lendEntity.isDead()) return;
                    remove();
                    balloonIA.spawn(lendEntity.getLocation().clone().add(0, space, 0).add(lendEntity.getLocation().clone().getDirection().normalize().multiply(-1)));
                    if (isColored()) {
                        balloonIA.paintBalloon(getColor());
                    }
                }
                update(player);
                return;
            }
            if(balloonIA.getCustomEntity() == null){
                if(lendEntity.isDead()) return;
                remove();
                balloonIA.spawn(lendEntity.getLocation().clone().add(0, space, 0).add(lendEntity.getLocation().clone().getDirection().normalize().multiply(-1)));
                leashed = balloonIA.spawnLeash(balloonIA.getLeashBone().getLocation());
                balloonIA.detectPlayers(leashed, player);
                if (isColored()) {
                    balloonIA.paintBalloon(getColor());
                }
            }
            balloonIA.detectPlayers(leashed, player);
            update(player);
            return;
        }
        if(balloonEngine != null){
            if(invisibleLeash) {
                if(balloonEngine.getBalloonUniqueId() == null){
                    if(lendEntity.isDead()) return;
                    remove();

                    armorStand = balloonEngine.spawnModel(lendEntity.getLocation().clone().add(0, space, 0).add(lendEntity.getLocation().clone().getDirection().normalize().multiply(-1)));
                    if (isColored()) {
                        balloonEngine.tintModel(getColor());
                    }
                }
                update(player);
                return;
            }
            if(balloonEngine.getBalloonUniqueId() == null){
                if(lendEntity.isDead()) return;
                remove();
                armorStand = balloonEngine.spawnModel(lendEntity.getLocation().clone().add(0, space, 0).add(lendEntity.getLocation().clone().getDirection().normalize().multiply(-1)));
                balloonEngine.spawnLeash(lendEntity);
                if (isColored()) {
                    balloonEngine.tintModel(getColor());
                }
            }
            update(player);
            return;
        }
        PlayerBalloon current = playerBalloon;
        if(current == null){
            if(lendEntity.isDead()) return;
            remove();
            current = MagicCosmetics.getInstance().getVersion().createPlayerBalloon(player, space, distance, bigHead, invisibleLeash);
            playerBalloon = current;
            current.spawn(false);
        }
        current.setItem(getItemColor(player));
        current.rotate(rotation, rotationType, (float) MagicCosmetics.getInstance().balloonRotation);
        current.update(instantFollow);
        if(playerBalloon == current) current.spawn(true);
        // Removed by the main thread in the meantime: do not leave it floating around.
        if(playerBalloon != current) current.remove();
    }

    @Override
    public void hide(Player player) {
        if(balloonIA != null){
            return;
        }
        if(balloonEngine != null) {
            balloonEngine.hideModel(player);
            return;
        }
        PlayerBalloon current = playerBalloon;
        if(current != null) current.addHideViewer(player);
    }

    @Override
    public void show(Player player) {
        if(balloonIA != null){
            return;
        }
        if(balloonEngine != null) {
            balloonEngine.showModel(player);
            return;
        }
        PlayerBalloon current = playerBalloon;
        if(current != null) current.removeHideViewer(player);
    }

    @Override
    public void update() {
        if(isHideCosmetic()) {
            remove();
            return;
        }
        if(!removedLendEntity && player.isInvisible() || !removedLendEntity && player.isGliding() || !removedLendEntity && player.hasPotionEffect(PotionEffectType.INVISIBILITY)){
            remove();
            return;
        }
        if(player == null) {
            return;
        }
        if(balloonIA != null) {
            if(invisibleLeash) {
                if(balloonIA.getCustomEntity() == null) {
                    if(player.isDead()) return;
                    if(player.getGameMode() == GameMode.SPECTATOR) return;
                    remove();
                    balloonIA.spawn(player.getLocation().clone().add(0, space, 0).add(player.getLocation().clone().getDirection().normalize().multiply(-1)));
                    if (isColored()) {
                        balloonIA.paintBalloon(getColor());
                    }
                }
                update(player);
                return;
            }
            if(balloonIA.getCustomEntity() == null){
                if(player.isDead() || !player.isValid()) return;
                if(player.getGameMode() == GameMode.SPECTATOR) return;
                remove();
                balloonIA.spawn(player.getLocation().clone().add(0, space, 0).add(player.getLocation().clone().getDirection().normalize().multiply(-1)));
                leashed = balloonIA.spawnLeash(balloonIA.getLeashBone().getLocation());
                balloonIA.detectPlayers(leashed, player);
                if (isColored()) {
                    balloonIA.paintBalloon(getColor());
                }
            }
            balloonIA.detectPlayers(leashed, player);
            update(player);
            return;
        }
        if(balloonEngine != null){
            if(invisibleLeash) {
                if(balloonEngine.getBalloonUniqueId() == null){
                    if(player.isDead()) return;
                    remove();

                    armorStand = balloonEngine.spawnModel(player.getLocation().clone().add(0, space, 0).add(player.getLocation().clone().getDirection().normalize().multiply(-1)));
                    if (isColored()) {
                        balloonEngine.tintModel(getColor());
                    }
                }
                update(player);
                return;
            }
            if(balloonEngine.getBalloonUniqueId() == null){
                if(player.isDead()) return;
                remove();
                armorStand = balloonEngine.spawnModel(player.getLocation().clone().add(0, space, 0).add(player.getLocation().clone().getDirection().normalize().multiply(-1)));
                balloonEngine.spawnLeash(player);
                if (isColored()) {
                    balloonEngine.tintModel(getColor());
                }
            }
            update(player);
            return;
        }
        PlayerBalloon current = playerBalloon;
        if(current == null){
            if(player.isDead()) return;
            if(player.getGameMode() == GameMode.SPECTATOR) return;
            remove();
            current = MagicCosmetics.getInstance().getVersion().createPlayerBalloon(player, space, distance, bigHead, invisibleLeash);
            playerBalloon = current;
            current.spawn(false);
        }
        if(removedLendEntity && !player.isInvisible())
            removedLendEntity = false;
        current.setItem(getItemColor(player));
        current.rotate(rotation, rotationType, (float) MagicCosmetics.getInstance().balloonRotation);
        current.update(instantFollow);
        if(playerBalloon == current) current.spawn(true);
        // Removed by the main thread in the meantime: do not leave it floating around.
        if(playerBalloon != current) current.remove();
    }

    @Override
    public void remove() {
        motion = new BalloonMotion();
        if(balloonEngine != null){
            balloonEngine.remove(armorStand);
        }
        if(balloonIA != null){
            balloonIA.remove(leashed);
        }
        if(armorStand != null){
            armorStand = null;
        }
        if(leashed != null){
            leashed = null;
        }
        PlayerBalloon oldPlayerBalloon = playerBalloon;
        playerBalloon = null;
        if(oldPlayerBalloon != null) oldPlayerBalloon.remove();
        EntityBalloon oldEntityBalloon = entityBalloon;
        entityBalloon = null;
        if(oldEntityBalloon != null) oldEntityBalloon.remove();
    }

    @Override
    public void clearClose() {
        if(balloonEngine != null){
            balloonEngine.remove(armorStand);
        }
        if(balloonIA != null){
            balloonIA.remove(leashed);
        }
        if(armorStand != null){
            armorStand = null;
        }
        if(leashed != null){
            leashed = null;
        }
        PlayerBalloon oldPlayerBalloon = playerBalloon;
        playerBalloon = null;
        if(oldPlayerBalloon != null) oldPlayerBalloon.remove();
        EntityBalloon oldEntityBalloon = entityBalloon;
        entityBalloon = null;
        if(oldEntityBalloon != null) oldEntityBalloon.remove();
    }

    private void instantUpdate(Entity entity) {
        if(balloonEngine != null && armorStand != null){
            Location playerLoc = entity.getLocation().clone().add(0, space, 0);
            Location stand = armorStand.getLocation();
            Vector standDir;
            if(entity instanceof Player){
                standDir = ((Player)entity).getEyeLocation().clone().subtract(stand).toVector();
            }else{
                standDir = entity.getLocation().clone().subtract(stand).toVector();
            }

            if (!standDir.equals(new Vector())) {
                standDir.normalize();
            }
            Location standToLoc = playerLoc.setDirection(standDir.setY(0));
            standToLoc = standToLoc.setDirection(standToLoc.getDirection().multiply(0.01));
            balloonEngine.updateTeleport(armorStand, standToLoc);
            balloonEngine.setStatePlayOn(0);
        }
    }

    public void update(Entity entity){
        if(instantFollow && balloonIA == null){
            instantUpdate(entity);
            return;
        }
        Location owner = entity.getLocation();
        if(balloonIA != null){
            Location model = balloonIA.getModelLocation();
            if(model == null) return;
            balloonIA.getCustomEntity().teleport(follow(entity, owner, model));
            balloonIA.updateTeleport(leashed);
            balloonIA.setState(owner.distanceSquared(model) > SQUARED_WALKING ? 1 : 0);
            return;
        }
        if(balloonEngine != null && armorStand != null){
            Location model = armorStand.getLocation();
            balloonEngine.updateTeleport(armorStand, follow(entity, owner, model));
            balloonEngine.setState(owner.distanceSquared(model) > SQUARED_WALKING ? 1 : 0);
        }
    }

    private Location follow(Entity entity, Location owner, Location model) {
        boolean sneaking = entity instanceof Player && ((Player) entity).isSneaking();
        return motion.trail(owner, model, space, SQUARED_WALKING, sneaking);
    }

    public double getDistance() {
        return distance;
    }

    public BalloonIA getBalloonIA() {
        return balloonIA;
    }

    public boolean isBigHead() {
        return bigHead;
    }

    public boolean isInvisibleLeash() {
        return invisibleLeash;
    }

    public void setLeashedHolder(Entity entity) {
        if(leashed == null || !leashed.isValid() || leashed.isDead()) return;
        leashed.setLeashHolder(entity);
    }

    @Override
    public void setLendEntity(LivingEntity lendEntity) {
        super.setLendEntity(lendEntity);
        PlayerBalloon current = playerBalloon;
        if(current != null) current.setLendEntity(lendEntity);
    }

    @Override
    public void spawn(Player player) {
        PlayerBalloon current = playerBalloon;
        if(current != null) current.spawn(player);
    }

    @Override
    public void despawn(Player player) {
        PlayerBalloon current = playerBalloon;
        if(current != null) current.remove(player);
    }
}
