package us.kattosaur.changedextras.common.freeze;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;

import java.util.UUID;

/**
 * Backwards-compatible entry point for player freezes. All freezes now use
 * {@link MovementFreezeManager}, which zeroes {@code minecraft:generic.movement_speed} instead of
 * teleport-snapping the player. The locked position passed to {@link #freezeAt} is intentionally
 * ignored.
 */
public final class PlayerFreezeManager {

    public static final int INDEFINITE = MovementFreezeManager.INDEFINITE;

    private PlayerFreezeManager() {}

    public static void freeze(ServerPlayer player, int ticks) {
        MovementFreezeManager.freeze(player, ticks);
    }

    public static void freezeAt(ServerPlayer player, Vec3 position, int ticks) {
        freeze(player, ticks);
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
