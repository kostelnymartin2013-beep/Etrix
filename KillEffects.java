package me.visuals;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

/** Watches the things you hit and plays an effect when one of them dies. */
public final class KillEffects {
    private static final Map<LivingEntity, Integer> HIT = new HashMap<>();

    public static void onHit(LivingEntity target) {
        HIT.put(target, 100); // counts for 5 seconds after your last hit
    }

    public static void tick(Minecraft mc) {
        if (mc.level == null) {
            HIT.clear();
            return;
        }
        Iterator<Map.Entry<LivingEntity, Integer>> it = HIT.entrySet().iterator();
        while (it.hasNext()) {
            var e = it.next();
            LivingEntity target = e.getKey();
            if (target.level() == mc.level && target.isDeadOrDying()) {
                play(mc.level, target);
                it.remove();
            } else if (target.isRemoved() || e.getValue() <= 0) {
                it.remove();
            } else {
                e.setValue(e.getValue() - 1);
            }
        }
    }

    private static void play(ClientLevel level, LivingEntity t) {
        double x = t.getX(), y = t.getY(), z = t.getZ();
        var dust = new DustParticleOptions(Config.COLORS[Config.color], 1.5f);
        var random = t.getRandom();
        switch (Config.kill) {
            case 1 -> {
                level.addParticle(ParticleTypes.EXPLOSION, x, y + 1, z, 0, 0, 0);
                for (int i = 0; i < 80; i++) {
                    level.addParticle(ParticleTypes.END_ROD, x, y + 1, z,
                            random.nextGaussian() * 0.15, random.nextGaussian() * 0.15,
                            random.nextGaussian() * 0.15);
                }
                sound(level, x, y, z, SoundEvents.FIREWORK_ROCKET_LARGE_BLAST);
            }
            case 2 -> {
                for (int i = 0; i < 25; i++) {
                    level.addParticle(ParticleTypes.HEART,
                            x + random.nextGaussian() * 0.6, y + random.nextDouble() * 2,
                            z + random.nextGaussian() * 0.6, 0, 0.1, 0);
                }
                sound(level, x, y, z, SoundEvents.PLAYER_LEVELUP);
            }
            case 3 -> {
                for (int i = 0; i < 120; i++) {
                    double a = i * 0.3;
                    double px = x + Math.cos(a) * 0.8, pz = z + Math.sin(a) * 0.8, py = y + i * 0.025;
                    level.addParticle(dust, px, py, pz, 0, 0, 0);
                    if (i % 6 == 0) level.addParticle(ParticleTypes.SOUL, px, py, pz, 0, 0.05, 0);
                }
                sound(level, x, y, z, SoundEvents.TOTEM_USE);
            }
            default -> {
            }
        }
    }

    private static void sound(ClientLevel level, double x, double y, double z,
                              net.minecraft.sounds.SoundEvent s) {
        level.playLocalSound(x, y, z, s, SoundSource.PLAYERS, 0.7f, 1f, false);
    }
}
