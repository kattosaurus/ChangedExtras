package us.kattosaur.changedextras.common.freeze;

import us.kattosaur.changedextras.ChangedExtras;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Shared movement lock for every freeze in the mod.
 *
 * <p>Instead of snapping an entity back to a fixed position every tick, this zeroes the effective
 * value of {@code minecraft:generic.movement_speed} with a transient
 * {@link AttributeModifier.Operation#MULTIPLY_TOTAL} modifier. Removing the modifier restores
 * whatever the entity's normal speed was, including potion effects and attribute modifiers from
 * other mods. No teleport, sprint change, camera rotation or FOV modification is performed.</p>
 */
@Mod.EventBusSubscriber(modid = ChangedExtras.MODID)
public final class MovementFreezeManager {

    public static final int INDEFINITE = -1;

    private static final UUID SPEED_MODIFIER_ID =
            UUID.fromString("6a3f2c18-9d4b-4e2a-8f31-5c7d0b9e2a44");
    private static final AttributeModifier ZERO_SPEED = new AttributeModifier(
            SPEED_MODIFIER_ID, "ChangedExtras movement lock", -1.0D,
            AttributeModifier.Operation.MULTIPLY_TOTAL);

    private static final Map<UUID, Lock> LOCKS = new ConcurrentHashMap<>();

    private MovementFreezeManager() {}

    private static final class Lock {
        private final LivingEntity entity;
        private int ticksRemaining;

        private Lock(LivingEntity entity, int ticksRemaining) {
            this.entity = entity;
            this.ticksRemaining = ticksRemaining;
        }
    }

    /** Zeroes movement speed without touching position, sprint state, camera rotation or FOV. */
    public static void freeze(LivingEntity entity, int ticks) {
        if (entity == null || entity.level().isClientSide() || !entity.isAlive()) return;

        AttributeInstance speed = entity.getAttribute(Attributes.MOVEMENT_SPEED);
        if (speed == null) return;

        if (speed.getModifier(SPEED_MODIFIER_ID) == null) {
            speed.addTransientModifier(ZERO_SPEED);
        }
        LOCKS.put(entity.getUUID(), new Lock(entity, ticks));
    }

    /**
     * Overrides how many ticks are left for an already locked entity. Does nothing if the lock was
     * already released (for example by a successful parry).
     */
    public static void setRemaining(UUID id, int ticks) {
        if (id == null) return;
        Lock lock = LOCKS.get(id);
        if (lock != null) {
            lock.ticksRemaining = ticks;
        }
    }

    /** Removes the zero-speed modifier, restoring the entity's normal movement speed. */
    public static void unfreeze(UUID id) {
        if (id == null) return;
        Lock lock = LOCKS.remove(id);
        if (lock != null) {
            release(lock.entity);
        }
    }

    public static boolean isFrozen(UUID id) {
        return id != null && LOCKS.containsKey(id);
    }

    @SubscribeEvent
    public static void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        if (LOCKS.isEmpty()) return;

        LOCKS.entrySet().removeIf(entry -> {
            Lock lock = entry.getValue();
            LivingEntity entity = lock.entity;
            if (entity == null || entity.isRemoved() || !entity.isAlive()) {
                release(entity);
                return true;
            }

            // Another system could have cleared attributes mid-freeze; keep the lock effective.
            AttributeInstance speed = entity.getAttribute(Attributes.MOVEMENT_SPEED);
            if (speed != null && speed.getModifier(SPEED_MODIFIER_ID) == null) {
                speed.addTransientModifier(ZERO_SPEED);
            }

            if (lock.ticksRemaining == INDEFINITE) {
                return false;
            }
            if (lock.ticksRemaining <= 0) {
                release(entity);
                return true;
            }
            lock.ticksRemaining--;
            return false;
        });
    }

    @SubscribeEvent
    public static void onLivingDeath(LivingDeathEvent event) {
        unfreeze(event.getEntity().getUUID());
    }

    @SubscribeEvent
    public static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        unfreeze(event.getEntity().getUUID());
    }

    private static void release(LivingEntity entity) {
        if (entity == null) return;
        AttributeInstance speed = entity.getAttribute(Attributes.MOVEMENT_SPEED);
        if (speed != null && speed.getModifier(SPEED_MODIFIER_ID) != null) {
            speed.removeModifier(SPEED_MODIFIER_ID);
        }
    }
}
