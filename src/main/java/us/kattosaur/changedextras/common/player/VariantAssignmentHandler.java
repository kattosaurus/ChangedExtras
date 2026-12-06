package us.kattosaur.changedextras.common.player;

import net.ltxprogrammer.changed.entity.variant.TransfurVariant;
import net.ltxprogrammer.changed.process.ProcessTransfur;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.registries.ForgeRegistries;
import us.kattosaur.changedextras.ChangedExtras;
import us.kattosaur.changedextras.network.ChangedExtrasNetwork;
import us.kattosaur.changedextras.network.OpenVariantChoicePacket;

import java.util.ArrayList;
import java.util.List;

public final class VariantAssignmentHandler {
    private VariantAssignmentHandler() { }

    public static boolean hasPendingChoice(ServerPlayer player) {
        if (player.getPersistentData().getBoolean(ChangedExtras.SPECIAL_CHOICE_MADE_TAG)) return false;
        return !getAssignments(player).isEmpty();
    }

    public static List<VariantAssignmentData.AssignedVariant> getAssignments(ServerPlayer player) {
        VariantAssignmentData.load(player.server);
        List<VariantAssignmentData.AssignedVariant> assignments = VariantAssignmentData.getAssignments(player.getUUID());
        if (!assignments.isEmpty()) return assignments;

        // Legacy fallback: hardcoded special players
        ChangedExtras.SpecialPlayerData legacy = ChangedExtras.SPECIAL_PLAYERS.get(player.getUUID());
        if (legacy != null) {
            String raw = legacy.variantId();
            ResourceLocation id = raw.contains(":")
                    ? ResourceLocation.tryParse(raw)
                    : ResourceLocation.fromNamespaceAndPath(ChangedExtras.MODID, raw);
            if (id != null) return List.of(new VariantAssignmentData.AssignedVariant(id, List.of()));
        }
        return List.of();
    }

    public static List<ResourceLocation> getAssignedForms(ServerPlayer player) {
        List<VariantAssignmentData.AssignedVariant> assignments = getAssignments(player);
        if (assignments.isEmpty()) return List.of();
        List<ResourceLocation> forms = new ArrayList<>(assignments.size());
        for (VariantAssignmentData.AssignedVariant assignment : assignments) {
            forms.add(assignment.formId());
        }
        return forms;
    }

    public static void openChoiceScreen(ServerPlayer player) {
        List<VariantAssignmentData.AssignedVariant> assignments = getAssignments(player);
        if (assignments.isEmpty()) return;

        List<OpenVariantChoicePacket.Option> options = new ArrayList<>(assignments.size());
        for (VariantAssignmentData.AssignedVariant assignment : assignments) {
            List<OpenVariantChoicePacket.ItemIcon> icons = new ArrayList<>();
            for (VariantAssignmentData.ItemSpec item : assignment.items()) {
                icons.add(new OpenVariantChoicePacket.ItemIcon(item.itemId().toString(), item.count()));
            }
            options.add(new OpenVariantChoicePacket.Option(assignment.formId().toString(), displayNameFor(player, assignment.formId()), icons));
        }

        ChangedExtrasNetwork.INSTANCE.send(
                PacketDistributor.PLAYER.with(() -> player),
                new OpenVariantChoicePacket(options)
        );
    }

    public static void handleChoice(ServerPlayer player, boolean accept, String formIdRaw) {
        if (!hasPendingChoice(player)) {
            return;
        }

        if (!accept) {
            player.getPersistentData().putBoolean(ChangedExtras.SPECIAL_CHOICE_MADE_TAG, true);
            player.sendSystemMessage(Component.literal("\u00A7eYou have chosen to remain human."));
            return;
        }

        List<VariantAssignmentData.AssignedVariant> assignments = getAssignments(player);
        ResourceLocation selected = ResourceLocation.tryParse(formIdRaw);
        VariantAssignmentData.AssignedVariant selectedAssignment = findAssignment(assignments, selected);
        if (selectedAssignment == null) {
            // If only one form is assigned, allow empty/invalid id to mean that form.
            if (assignments.size() == 1) {
                selectedAssignment = assignments.get(0);
                selected = selectedAssignment.formId();
            } else {
                player.sendSystemMessage(Component.literal("\u00A7cPlease select a variant."));
                openChoiceScreen(player);
                return;
            }
        } else {
            selected = selectedAssignment.formId();
        }

        TransfurVariant<?> variant = VariantAssignmentData.resolveForm(selected);
        if (variant == null) {
            player.sendSystemMessage(Component.literal("\u00A7cFailed to load transfur variant: " + selected));
            return;
        }

        ProcessTransfur.setPlayerTransfurVariant(player, variant);
        giveConfiguredItems(player, selectedAssignment);
        player.getPersistentData().putBoolean(ChangedExtras.SPECIAL_CHOICE_MADE_TAG, true);
        if (variant == us.kattosaur.changedextras.entity.ModTransfurVariants.KATT.get()) {
            player.server.execute(() -> ChangedExtras.ensureKattoJacket(player));
        }

        player.sendSystemMessage(Component.literal("\u00A7aYou have started transfurred as \u00A7b" + displayNameFor(player, selected) + "\u00A7a!"));
    }

    private static VariantAssignmentData.AssignedVariant findAssignment(List<VariantAssignmentData.AssignedVariant> assignments, ResourceLocation formId) {
        if (formId == null) return null;
        for (VariantAssignmentData.AssignedVariant assignment : assignments) {
            if (assignment.formId().equals(formId)) return assignment;
        }
        return null;
    }

    private static void giveConfiguredItems(ServerPlayer player, VariantAssignmentData.AssignedVariant assignment) {
        if (assignment == null || assignment.items().isEmpty()) return;
        for (VariantAssignmentData.ItemSpec spec : assignment.items()) {
            Item item = ForgeRegistries.ITEMS.getValue(spec.itemId());
            if (item == null) {
                ChangedExtras.LOGGER.warn("Unknown assigned item '{}' for player {}", spec.itemId(), player.getGameProfile().getName());
                continue;
            }
            ItemStack stack = new ItemStack(item, spec.count());
            if (!player.getInventory().add(stack)) {
                player.drop(stack, false);
            }
        }
    }

    public static String displayNameFor(ServerPlayer player, ResourceLocation formId) {
        ChangedExtras.SpecialPlayerData legacy = ChangedExtras.SPECIAL_PLAYERS.get(player.getUUID());
        if (legacy != null) {
            ResourceLocation legacyId = ResourceLocation.tryParse(legacy.variantId());
            if (formId.equals(legacyId) && legacy.displayName() != null && !legacy.displayName().isBlank()) {
                return legacy.displayName();
            }
        }
        return VariantAssignmentData.displayName(formId);
    }
}
