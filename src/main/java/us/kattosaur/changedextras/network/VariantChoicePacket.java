package us.kattosaur.changedextras.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;
import us.kattosaur.changedextras.common.player.VariantAssignmentHandler;

import java.util.function.Supplier;

public class VariantChoicePacket {
    private final boolean accept;
    private final String formId;

    public VariantChoicePacket(boolean accept, String formId) {
        this.accept = accept;
        this.formId = formId == null ? "" : formId;
    }

    public static void encode(VariantChoicePacket msg, FriendlyByteBuf buf) {
        buf.writeBoolean(msg.accept);
        buf.writeUtf(msg.formId);
    }

    public static VariantChoicePacket decode(FriendlyByteBuf buf) {
        return new VariantChoicePacket(buf.readBoolean(), buf.readUtf(32767));
    }

    public static void handle(VariantChoicePacket msg, Supplier<NetworkEvent.Context> ctxSupplier) {
        NetworkEvent.Context ctx = ctxSupplier.get();
        ctx.enqueueWork(() -> {
            ServerPlayer player = ctx.getSender();
            if (player != null) {
                VariantAssignmentHandler.handleChoice(player, msg.accept, msg.formId);
            }
        });
        ctx.setPacketHandled(true);
    }
}
