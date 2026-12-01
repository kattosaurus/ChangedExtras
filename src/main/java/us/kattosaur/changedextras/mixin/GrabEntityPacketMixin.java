package us.kattosaur.changedextras.mixin;

import us.kattosaur.changedextras.Config;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.ltxprogrammer.changed.init.ChangedTags;
import net.ltxprogrammer.changed.network.packet.GrabEntityPacket;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * The server rejects grab packets for targets that are neither players nor
 * humanoid-tagged. Transfurred latex entities are usually not in that tag, so
 * accept them when the server config allows grabbing transfurred entities.
 */
@Mixin(value = GrabEntityPacket.class, remap = false)
public abstract class GrabEntityPacketMixin {
    @WrapOperation(method = "lambda$handle$4", at = @At(value = "INVOKE",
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
}
