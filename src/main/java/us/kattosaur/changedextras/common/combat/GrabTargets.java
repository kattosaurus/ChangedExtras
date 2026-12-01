package us.kattosaur.changedextras.common.combat;

import net.ltxprogrammer.changed.entity.ChangedEntity;
import net.ltxprogrammer.changed.process.ProcessTransfur;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

/**
 * Identifies entities that are already in a transfurred form.
 *
 * <p>Changed tracks transfurred players through their variant instance, while
 * transfurred mobs are replaced by a {@link ChangedEntity}. Both count as
 * transfurred for the grab ability, so the config can treat them the same
 * way.</p>
 */
public final class GrabTargets {
    private GrabTargets() {
    }

    public static boolean isTransfurred(LivingEntity entity) {
        if (entity instanceof Player player) {
            return ProcessTransfur.isPlayerTransfurred(player);
        }
        return entity instanceof ChangedEntity;
    }
}
