package com.francobm.magicosmetics.nms.balloon;

import org.bukkit.Location;

/** How a balloon trails behind its owner. */
public final class BalloonMotion {
    /** Fraction of the remaining distance covered every tick: it speeds up and slows down gradually. */
    private static final double HORIZONTAL = 0.25;
    private static final double VERTICAL = 0.13;
    private static final double SNEAKING = 0.13;

    private BalloonMotion() {
    }

    /**
     * @param walkingSquared squared distance from which the owner is considered to be walking away
     * @return the position of the balloon for the next tick
     */
    public static Location follow(Location owner, Location balloon, double space, double walkingSquared, boolean sneaking) {
        double x = owner.getX() - balloon.getX();
        double z = owner.getZ() - balloon.getZ();
        double gap = Math.sqrt(x * x + z * z);
        // The leash is loose up to here. A bit less than the walking distance, so a stopped owner is not "walking".
        double loose = 0.9 * Math.sqrt(Math.max(0, walkingSquared - space * space));
        double pull = gap > loose ? (gap - loose) / gap * HORIZONTAL : 0;
        double y = (owner.getY() + space - balloon.getY()) * VERTICAL;
        if (sneaking) y -= SNEAKING;
        return balloon.clone().add(x * pull, y, z * pull);
    }
}
