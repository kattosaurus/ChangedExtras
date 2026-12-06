package us.kattosaur.changedextras.common.player;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.ltxprogrammer.changed.entity.variant.TransfurVariant;
import net.ltxprogrammer.changed.init.ChangedRegistry;
import us.kattosaur.changedextras.ChangedExtras;

import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/** Reads UUID to transfur-form assignments from data/changedextras/assign_variants.json. */
public final class VariantAssignmentData {
    private static final Map<UUID, List<AssignedVariant>> ASSIGNMENTS = new ConcurrentHashMap<>();
    private static final ResourceLocation FILE = ResourceLocation.fromNamespaceAndPath(ChangedExtras.MODID, "assign_variants.json");

    private VariantAssignmentData() { }

    public static void load(MinecraftServer server) {
        Map<UUID, List<AssignedVariant>> loaded = new ConcurrentHashMap<>();
        server.getResourceManager().getResource(FILE).ifPresent(resource -> {
            try (var reader = new InputStreamReader(resource.open(), StandardCharsets.UTF_8)) {
                JsonObject root = new JsonParser().parse(reader).getAsJsonObject();
                for (Map.Entry<String, JsonElement> entry : root.entrySet()) {
                    try {
                        UUID uuid = UUID.fromString(entry.getKey());
                        List<AssignedVariant> variants = parseVariants(entry.getValue());
                        if (!variants.isEmpty()) loaded.put(uuid, List.copyOf(variants));
                    } catch (IllegalArgumentException ex) {
                        ChangedExtras.LOGGER.warn("Invalid UUID '{}' in {}", entry.getKey(), FILE);
                    }
                }
            } catch (Exception ex) {
                ChangedExtras.LOGGER.error("Could not read {}", FILE, ex);
            }
        });
        ASSIGNMENTS.clear();
        ASSIGNMENTS.putAll(loaded);
        ChangedExtras.LOGGER.info("Loaded {} UUID transfur assignments", loaded.size());
    }

    private static List<AssignedVariant> parseVariants(JsonElement value) {
        JsonArray array;
        if (value.isJsonArray()) {
            array = value.getAsJsonArray();
        } else if (value.isJsonObject()) {
            JsonObject obj = value.getAsJsonObject();
            if (obj.has("variants") && obj.get("variants").isJsonArray()) {
                array = obj.getAsJsonArray("variants");
            } else if (obj.has("forms") && obj.get("forms").isJsonArray()) {
                array = obj.getAsJsonArray("forms");
            } else {
                return List.of();
            }
        } else {
            return List.of();
        }

        List<AssignedVariant> variants = new ArrayList<>();
        for (JsonElement element : array) {
            AssignedVariant variant = parseVariant(element);
            if (variant != null) variants.add(variant);
            else ChangedExtras.LOGGER.warn("Invalid transfur assignment entry '{}' in {}", element, FILE);
        }
        return variants;
    }

    private static AssignedVariant parseVariant(JsonElement element) {
        if (element.isJsonPrimitive()) {
            ResourceLocation id = ResourceLocation.tryParse(element.getAsString());
            return id == null ? null : new AssignedVariant(id, List.of());
        }
        if (!element.isJsonObject()) return null;

        JsonObject obj = element.getAsJsonObject();
        String formRaw = obj.has("form") ? obj.get("form").getAsString()
                : obj.has("id") ? obj.get("id").getAsString()
                : obj.has("variant") ? obj.get("variant").getAsString()
                : null;
        if (formRaw == null) return null;
        ResourceLocation formId = ResourceLocation.tryParse(formRaw);
        if (formId == null) return null;

        List<ItemSpec> items = new ArrayList<>();
        if (obj.has("items") && obj.get("items").isJsonArray()) {
            for (JsonElement itemEl : obj.getAsJsonArray("items")) {
                ItemSpec spec = parseItem(itemEl);
                if (spec != null) items.add(spec);
            }
        }
        return new AssignedVariant(formId, List.copyOf(items));
    }

    private static ItemSpec parseItem(JsonElement element) {
        if (element.isJsonPrimitive()) {
            ResourceLocation id = ResourceLocation.tryParse(element.getAsString());
            return id == null ? null : new ItemSpec(id, 1);
        }
        if (!element.isJsonObject()) return null;
        JsonObject obj = element.getAsJsonObject();
        String raw = obj.has("id") ? obj.get("id").getAsString() : obj.has("item") ? obj.get("item").getAsString() : null;
        if (raw == null) return null;
        ResourceLocation id = ResourceLocation.tryParse(raw);
        if (id == null) return null;
        int count = obj.has("count") ? Math.max(1, obj.get("count").getAsInt()) : 1;
        return new ItemSpec(id, count);
    }

    public static List<AssignedVariant> getAssignments(UUID uuid) {
        return ASSIGNMENTS.getOrDefault(uuid, List.of());
    }

    public static List<ResourceLocation> getForms(UUID uuid) {
        List<AssignedVariant> assignments = getAssignments(uuid);
        if (assignments.isEmpty()) return List.of();
        List<ResourceLocation> forms = new ArrayList<>(assignments.size());
        for (AssignedVariant assignment : assignments) {
            forms.add(assignment.formId());
        }
        return List.copyOf(forms);
    }

    public static boolean isAssigned(UUID uuid, ResourceLocation formId) {
        for (AssignedVariant assignment : getAssignments(uuid)) {
            if (assignment.formId().equals(formId)) return true;
        }
        return false;
    }

    public static AssignedVariant getAssignment(UUID uuid, ResourceLocation formId) {
        for (AssignedVariant assignment : getAssignments(uuid)) {
            if (assignment.formId().equals(formId)) return assignment;
        }
        return null;
    }

    public static TransfurVariant<?> resolve(ServerPlayer player, UUID uuid) {
        List<AssignedVariant> assignments = getAssignments(uuid);
        if (assignments.isEmpty()) return null;
        return resolveForm(assignments.get(0).formId());
    }

    public static TransfurVariant<?> resolveForm(ResourceLocation formId) {
        if (formId == null || ChangedRegistry.TRANSFUR_VARIANT.get() == null) return null;
        return ChangedRegistry.TRANSFUR_VARIANT.get().getValue(formId);
    }

    public static String displayName(ResourceLocation formId) {
        if (formId == null) return "Unknown";
        String path = formId.getPath();
        String[] parts = path.split("_");
        StringBuilder out = new StringBuilder();
        for (String part : parts) {
            if (part.isEmpty()) continue;
            if (out.length() > 0) out.append(' ');
            out.append(Character.toUpperCase(part.charAt(0)));
            if (part.length() > 1) out.append(part.substring(1));
        }
        return out.length() == 0 ? path : out.toString();
    }

    public record AssignedVariant(ResourceLocation formId, List<ItemSpec> items) { }
    public record ItemSpec(ResourceLocation itemId, int count) { }
}
