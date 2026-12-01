package us.kattosaur.changedextras.mixin;

import us.kattosaur.changedextras.Config;
import us.kattosaur.changedextras.ability.GrabReachAccess;
import us.kattosaur.changedextras.common.combat.AttackBoost;
import us.kattosaur.changedextras.common.combat.GrabTargets;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.ltxprogrammer.changed.Changed;
import net.ltxprogrammer.changed.ability.active.GrabEntityAbilityInstance;
import net.ltxprogrammer.changed.entity.ai.LatexAssimilationDecision;
import net.ltxprogrammer.changed.init.ChangedTags;
import net.ltxprogrammer.changed.network.packet.GrabEntityPacket;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Turns Changed's hold-to-grab into press-to-reach: a press plays the
 * {@code Attack2} strike as the reach, and the actual grab is attempted after the
 * reach finishes. If the player lets go early the reach still completes, and
 * holding the key after the grab keeps the original hold-to-release/unsuit
 * behavior. Landing the grab also applies the {@code Attack2} forward boost.
 */
@Mixin(GrabEntityAbilityInstance.class)
public abstract class GrabEntityAbilityInstanceMixin implements GrabReachAccess {
    @Unique
    private int changedextras$grabReachTicks = 0;

    @Unique
    private boolean changedextras$grabBoostPending = false;

    @Shadow(remap = false)
    int instructionTicks;

    @Override
    public int changedextras$getGrabReachTicks() {
        return this.changedextras$grabReachTicks;
    }

    @Override
    public void changedextras$setGrabReachTicks(int ticks) {
        this.changedextras$grabReachTicks = ticks;
    }

    @Inject(method = "startUsing", at = @At("HEAD"), remap = false, require = 0)
    private void changedextras$startGrabReach(CallbackInfo ci) {
        GrabEntityAbilityInstance self = (GrabEntityAbilityInstance) (Object) this;
        if (Config.latexReworkedCombat && self.grabbedEntity == null && self.entity.getLevel().isClientSide) {
            this.changedextras$grabReachTicks = GrabReachAccess.REACH_TICKS;
        }
    }

    /**
     * The original tick() grabs an entity immediately as soon as the key is held.
     * Suppress that path while nothing is grabbed; the reach timer in tickIdle()
     * decides when the grab actually happens.
     */
    @Inject(method = "tick", at = @At("HEAD"), cancellable = true, remap = false, require = 0)
    private void changedextras$suppressImmediateGrab(CallbackInfo ci) {
        GrabEntityAbilityInstance self = (GrabEntityAbilityInstance) (Object) this;
        if (Config.latexReworkedCombat && self.grabbedEntity == null) {
            ci.cancel();
        }
    }

    @Inject(method = "tickIdle", at = @At("HEAD"), remap = false, require = 0)
    private void changedextras$tickGrabReach(CallbackInfo ci) {
        GrabEntityAbilityInstance self = (GrabEntityAbilityInstance) (Object) this;

        if (!Config.latexReworkedCombat) {
            this.changedextras$grabReachTicks = 0;
            return;
        }

        if (self.grabbedEntity != null) {
            this.changedextras$grabReachTicks = 0;
            return;
        }

        if (this.changedextras$grabReachTicks <= 0 || !self.entity.getLevel().isClientSide) {
            return;
        }

        if (--this.changedextras$grabReachTicks == 0) {
            this.changedextras$finishGrab(self);
        }
    }

    @Unique
    private void changedextras$finishGrab(GrabEntityAbilityInstance self) {
        LivingEntity target = self.getHoveredEntity(self.entity);
        if (target == null) {
            return;
        }

        if (target instanceof Player && !(Boolean) Changed.config.server.isGrabEnabled.get()) {
            return;
        }

        if (!self.entity.getEntity().getBoundingBox().inflate(0.5, 0.0, 0.5).intersects(target.getBoundingBox())) {
            return;
        }

        if (!self.grabEntity(target)) {
            return;
        }

        if (self.entity.getEntity() instanceof Player player) {
            Changed.PACKET_HANDLER.sendToServer(GrabEntityPacket.initialGrab(player, target));
        }

        this.instructionTicks = 180;
    }

    /**
     * Changed refuses to target a player that is already transfurred. When the
     * server allows it, pretend the target is not transfurred so the grab can
     * still land on them.
     */
    @ModifyExpressionValue(method = "getHoveredEntity", at = @At(value = "INVOKE",
            target = "Lnet/ltxprogrammer/changed/process/ProcessTransfur;isPlayerTransfurred(Lnet/minecraft/world/entity/player/Player;)Z"),
            remap = false, require = 0)
    private boolean changedextras$allowTransfurredGrabTarget(boolean original) {
        return Config.allowGrabbingTransfurredEntities ? false : original;
    }

    /**
     * Changed only allows grabbing humanoid-tagged entities. Transfurred mobs
     * are usually in the latex/partial latex tags rather than the humanoid tag,
     * so let the hover check accept them when the server allows it.
     */
    @WrapOperation(method = "getHoveredEntity", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/EntityType;is(Lnet/minecraft/tags/TagKey;)Z", remap = true),
            remap = false, require = 0)
    private boolean changedextras$allowTransfurredEntityTarget(EntityType<?> instance, TagKey<EntityType<?>> tag,
            Operation<Boolean> original) {
        if (original.call(instance, tag)) {
            return true;
        }
        return Config.allowGrabbingTransfurredEntities
                && (original.call(instance, ChangedTags.EntityTypes.LATEX)
                || original.call(instance, ChangedTags.EntityTypes.PARTIAL_LATEX));
    }

    /**
     * A grabbed transfurred player would normally invalidate the grab and be
     * released immediately. Keep the grab alive for player grabbers when the
     * config is enabled; this only skips the transfur check, so the regular
     * dead/removed/spectator checks still release the target. Non-player
     * transfurred entities have no equivalent invalidation check.
     */
    @ModifyExpressionValue(method = "isGrabbedInvalid", at = @At(value = "INVOKE",
            target = "Lnet/ltxprogrammer/changed/process/ProcessTransfur;isPlayerTransfurred(Lnet/minecraft/world/entity/player/Player;)Z"),
            remap = false, require = 0)
    private boolean changedextras$keepTransfurredGrabValid(boolean original) {
        if (!Config.allowGrabbingTransfurredEntities) {
            return original;
        }

        GrabEntityAbilityInstance self = (GrabEntityAbilityInstance) (Object) this;
        if (self.entity.getEntity() instanceof Player) {
            return false;
        }
        return original;
    }

    /**
     * Grabbing an already transfurred entity must not transfur it a second
     * time. Both of Changed's grab-transfur paths go through progressTransfur
     * in tickIdle, so skip the call entirely for any transfurred target.
     * Non-player transfurred targets are only protected for player grabbers so
     * latex mobs keep their own assimilation behavior.
     */
    @WrapOperation(method = "tickIdle", at = @At(value = "INVOKE",
            target = "Lnet/ltxprogrammer/changed/process/ProcessTransfur;progressTransfur(Lnet/minecraft/world/entity/LivingEntity;Lnet/ltxprogrammer/changed/entity/ai/LatexAssimilationDecision;)Z"),
            remap = false, require = 0)
    private boolean changedextras$preventReTransfur(LivingEntity target, LatexAssimilationDecision<?> decision,
            Operation<Boolean> original) {
        if (Config.allowGrabbingTransfurredEntities && GrabTargets.isTransfurred(target)) {
            GrabEntityAbilityInstance self = (GrabEntityAbilityInstance) (Object) this;
            if (target instanceof Player || self.entity.getEntity() instanceof Player) {
                return false;
            }
        }
        return original.call(target, decision);
    }

    @Inject(method = "grabEntity", at = @At("HEAD"), remap = false, require = 0)
    private void changedextras$markGrabBoost(LivingEntity target, CallbackInfoReturnable<Boolean> cir) {
        GrabEntityAbilityInstance self = (GrabEntityAbilityInstance) (Object) this;
        this.changedextras$grabBoostPending = Config.latexReworkedCombat && self.grabbedEntity != target;
    }

    /**
     * The grab uses the same {@code Attack2} strike as the combo finisher, so a
     * successful new grab also gets its forward boost. Targeting the same entity
     * again (hold ticks/suiting) does not boost twice.
     */
    @Inject(method = "grabEntity", at = @At("RETURN"), remap = false, require = 0)
    private void changedextras$applyGrabBoost(LivingEntity target, CallbackInfoReturnable<Boolean> cir) {
        boolean pending = this.changedextras$grabBoostPending;
        this.changedextras$grabBoostPending = false;

        if (!pending || !Boolean.TRUE.equals(cir.getReturnValue())) {
            return;
        }

        GrabEntityAbilityInstance self = (GrabEntityAbilityInstance) (Object) this;
        AttackBoost.applyForwardBoost(self.entity.getEntity());
    }
}
