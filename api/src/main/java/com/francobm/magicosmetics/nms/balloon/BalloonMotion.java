package com.francobm.magicosmetics.nms.balloon;

import org.bukkit.Location;

/** How a balloon trails behind its owner, turns towards it and sways. One instance per balloon, advanced every tick. */
public class BalloonMotion {
    /** Fraction of the remaining distance covered every tick: it speeds up and slows down gradually. */
    private static final double HORIZONTAL = 0.25;
    private static final double VERTICAL = 0.13;
    private static final double SNEAKING = 0.13;

    // Sway: size and duration (in ticks) of each wave.
    private static final double FLOAT = 0.105, FLOAT_TICKS = 44;
    private static final double PITCH = 10, PITCH_TICKS = 82;
    private static final double ROLL = 9, ROLL_TICKS = 88;
    /** Degrees it leans back when it is still, and forward when it is being pulled. */
    private static final double LEAN = 8;

    private final Spring turn = new Spring(0.03);
    private final Spring lean = new Spring(0.012);
    private int ticks;
    /** Kept here because Bukkit reports the head rotation, which is another one. */
    private double yaw = Double.NaN;
    private double pulled;
    private double leaned;
    private float pitch;
    private float roll;

    /**
     * Follows the owner without swaying, for models that have their own animations.
     *
     * @param walkingSquared squared distance from which the owner is considered to be walking away
     * @return the position of the balloon for this tick
     */
    public Location trail(Location owner, Location balloon, double space, double walkingSquared, boolean sneaking) {
        double x = owner.getX() - balloon.getX();
        double z = owner.getZ() - balloon.getZ();
        double gap = Math.sqrt(x * x + z * z);
        // The leash is loose up to here.
        double loose = 0.9 * Math.sqrt(Math.max(0, walkingSquared - space * space));
        double pull = gap > loose ? (gap - loose) / gap * HORIZONTAL : 0;
        double y = (owner.getY() + space - balloon.getY()) * VERTICAL;
        if (sneaking) y -= SNEAKING;

        Location next = balloon.clone().add(x * pull, y, z * pull);
        // Too close to tell where the owner is: keep looking at the same place.
        double target = gap < 0.1 ? yaw : Math.toDegrees(Math.atan2(-x, z));
        if (Double.isNaN(yaw)) yaw = Double.isNaN(target) ? owner.getYaw() : target;
        else yaw = wrap(yaw + turn.step(wrap(target - yaw)));
        next.setYaw((float) yaw);
        next.setPitch(0);
        pulled = Math.min(1, Math.max(0, gap - loose) / 0.5);
        return next;
    }

    /** Like {@link #trail}, but also sways: updates {@link #pitch()} and {@link #roll()}. */
    public Location follow(Location owner, Location balloon, double space, double walkingSquared, boolean sneaking) {
        Location next = trail(owner, balloon, space, walkingSquared, sneaking);
        sway(next);
        double step = lean.step(LEAN - 2 * LEAN * pulled - leaned);
        leaned += step;
        pitch += (float) step;
        return next;
    }

    /** Floats in place: moves the location and updates {@link #pitch()} and {@link #roll()}. */
    public void sway(Location location) {
        location.add(0, -change(FLOAT, FLOAT_TICKS), 0);
        pitch = (float) -change(PITCH, PITCH_TICKS);
        roll = (float) -change(ROLL, ROLL_TICKS);
        ticks++;
    }

    /** Degrees to add to the current pitch. */
    public float pitch() {
        return pitch;
    }

    /** Degrees to add to the current roll. */
    public float roll() {
        return roll;
    }

    private double change(double size, double duration) {
        double speed = 2 * Math.PI / duration;
        return size * (Math.sin((ticks + 1) * speed) - Math.sin(ticks * speed));
    }

    private static double wrap(double degrees) {
        degrees %= 360;
        if (degrees > 180) return degrees - 360;
        return degrees < -180 ? degrees + 360 : degrees;
    }

    /** Reaches its target without sudden starts or stops, and without overshooting. */
    private static final class Spring {
        private final double strength;
        private final double damping;
        private double speed;

        private Spring(double strength) {
            this.strength = strength;
            this.damping = 2 * Math.sqrt(strength);
        }

        private double step(double remaining) {
            speed += strength * remaining - damping * speed;
            return speed;
        }
    }
}
