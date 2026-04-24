package com.daggersmp.util;

import org.bukkit.damage.DamageSource;
import org.bukkit.damage.DamageType;
import org.bukkit.entity.Entity;
import org.bukkit.entity.LivingEntity;

public final class DamageHelper {
    private DamageHelper() {}

    public static void dealExact(LivingEntity target, double amount, Entity source) {
        if (target == null || amount <= 0.0) return;
        DamageSource.Builder b = DamageSource.builder(DamageType.GENERIC_KILL);
        if (source != null) {
            b.withDirectEntity(source);
            b.withCausingEntity(source);
        }
        target.damage(amount, b.build());
    }
}
