package us.kattosaur.changedextras.network;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraftforge.network.NetworkEvent;
import us.kattosaur.changedextras.client.gui.VariantChoiceScreen;

import java.util.function.Supplier;

public class ClientPacketHandler {
    public static void handleJackpot(JackpotStatePacket msg, Supplier<NetworkEvent.Context> ctx) {
        // This is ONLY called on the client side
        LocalPlayer player = Minecraft.getInstance().player;
        if (player != null) {
            // Put your logic here (e.g., updating UI, playing sounds, etc.)
        }
    }

    public static void openVariantChoice(OpenVariantChoicePacket msg) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null) return;
        minecraft.setScreen(new VariantChoiceScreen(msg.getOptions()));
    }
}