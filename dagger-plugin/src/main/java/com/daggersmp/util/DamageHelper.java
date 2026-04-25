package com.daggersmp.util;

import org.bukkit.damage.DamageSource;
import org.bukkit.damage.DamageType;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;

public final class DamageHelper {
    private DamageHelper() {}

    /**
     * Deals exactly {@code amount} damage to {@code target}, ignoring armor,
     * enchantments, resistance, absorption, totems of undying, and i-frames.
     *
     * <p>Implementation: first calls {@link LivingEntity#damage(double, DamageSource)}
     * with {@link DamageType#GENERIC_KILL} so other plugins still see a damage event
     * with proper attribution (and so the hurt animation/sounds play). Then, if the
     * resulting health drop is less than {@code amount} (e.g. because armor or a
     * totem absorbed some of it), the remainder is applied directly via
     * {@link LivingEntity#setHealth(double)} so the configured value lands exactly.
     */
    public static void dealExact(LivingEntity target, double amount, Entity source) {
        if (target == null || amount <= 0.0 || target.isDead()) return;

        double before = target.getHealth();

        DamageSource.Builder b = DamageSource.builder(DamageType.GENERIC_KILL);
        if (source != null) {
            b.withDirectEntity(source);
            b.withCausingEntity(source);
        }
        target.setNoDamageTicks(0);
        target.damage(amount, b.build());

        if (target.isDead()) return;

        double after = target.getHealth();
        double dealt = before - after;
        if (dealt + 0.001 < amount) {
            double remaining = amount - dealt;
            double newHp = Math.max(0.0, after - remaining);
            target.setHealth(newHp);
        }
    }
}
