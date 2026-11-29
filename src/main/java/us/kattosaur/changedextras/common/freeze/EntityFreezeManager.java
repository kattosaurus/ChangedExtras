package us.kattosaur.changedextras.common.freeze;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

import java.util.UUID;

/**
 * Backwards-compatible entry point for entity freezes. All freezes now use
 * {@link MovementFreezeManager}, which zeroes {@code minecraft:generic.movement_speed} instead of
 * teleport-snapping the entity. The locked position passed to {@link #freezeAt} is intentionally
 * ignored. Players are still handled by {@link PlayerFreezeManager}.
 */
public final class EntityFreezeManager {

    public static final int INDEFINITE = MovementFreezeManager.INDEFINITE;

    private EntityFreezeManager() {}

    public static void freeze(Entity entity, int ticks) {
        // Players are handled by PlayerFreezeManager.
        if (entity instanceof ServerPlayer) return;
        if (entity instanceof LivingEntity living) {
            MovementFreezeManager.freeze(living, ticks);
        }
    }

    public static void freezeAt(Entity entity, Vec3 position, int ticks) {
        freeze(entity, ticks);
    }

    public static void setRemaining(UUID id, int ticks) {
        MovementFreezeManager.setRemaining(id, ticks);
    }

    public static void unfreeze(UUID id) {
        MovementFreezeManager.unfreeze(id);
    }

    public static boolean isFrozen(UUID id) {
        return MovementFreezeManager.isFrozen(id);
    }
}
