package us.kattosaur.changedextras.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

public class OpenVariantChoicePacket {
    private final List<Option> options;

    public OpenVariantChoicePacket(List<Option> options) {
        this.options = List.copyOf(options);
    }

    public List<Option> getOptions() {
        return options;
    }

    public static void encode(OpenVariantChoicePacket msg, FriendlyByteBuf buf) {
        buf.writeVarInt(msg.options.size());
        for (Option option : msg.options) {
            buf.writeUtf(option.formId());
            buf.writeUtf(option.displayName());
            buf.writeVarInt(option.items().size());
            for (ItemIcon item : option.items()) {
                buf.writeUtf(item.itemId());
                buf.writeVarInt(item.count());
            }
        }
    }

    public static OpenVariantChoicePacket decode(FriendlyByteBuf buf) {
        int size = buf.readVarInt();
        List<Option> options = new ArrayList<>(size);
        for (int i = 0; i < size; i++) {
            String formId = buf.readUtf(32767);
            String displayName = buf.readUtf(32767);
            int itemCount = buf.readVarInt();
            List<ItemIcon> items = new ArrayList<>(itemCount);
            for (int j = 0; j < itemCount; j++) {
                items.add(new ItemIcon(buf.readUtf(32767), buf.readVarInt()));
            }
            options.add(new Option(formId, displayName, items));
        }
        return new OpenVariantChoicePacket(options);
    }

    public static void handle(OpenVariantChoicePacket msg, Supplier<NetworkEvent.Context> ctxSupplier) {
        NetworkEvent.Context ctx = ctxSupplier.get();
        ctx.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> ClientPacketHandler.openVariantChoice(msg)));
        ctx.setPacketHandled(true);
    }

    public record Option(String formId, String displayName, List<ItemIcon> items) {
        public Option(String formId, String displayName) {
            this(formId, displayName, List.of());
        }
    }

    public record ItemIcon(String itemId, int count) { }
}
