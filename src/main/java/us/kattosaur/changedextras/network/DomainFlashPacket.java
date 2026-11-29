package us.kattosaur.changedextras.network;

import us.kattosaur.changedextras.client.tracker.ClientDomainTracker;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/**
 * Sent to players inside a domain whenever it swaps to a new scenario.
 * Triggers the short fullscreen white flash and shows the three character cards
 * in the order chosen by the server for this swap.
 */
public class DomainFlashPacket {

    private final int[] cardOrder;

    public DomainFlashPacket() {
        this(new int[] {0, 1, 2});
    }

    public DomainFlashPacket(int[] cardOrder) {
        this.cardOrder = cardOrder != null && cardOrder.length == 3
                ? cardOrder.clone()
                : new int[] {0, 1, 2};
    }

    public int[] getCardOrder() {
        return cardOrder.clone();
    }

    public static void encode(DomainFlashPacket msg, FriendlyByteBuf buf) {
        buf.writeByte(msg.cardOrder[0]);
        buf.writeByte(msg.cardOrder[1]);
        buf.writeByte(msg.cardOrder[2]);
    }

    public static DomainFlashPacket decode(FriendlyByteBuf buf) {
        return new DomainFlashPacket(new int[] {
                buf.readByte(),
                buf.readByte(),
                buf.readByte()
        });
    }

    public static void handle(DomainFlashPacket msg, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() -> {
            DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> ClientDomainTracker.triggerFlash(msg.getCardOrder()));
        });
        ctx.get().setPacketHandled(true);
    }
}
