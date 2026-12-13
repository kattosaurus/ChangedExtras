package us.kattosaur.changedextras.item;

import net.ltxprogrammer.changed.data.AccessorySlotType;
import net.ltxprogrammer.changed.item.ClothingItem;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import us.kattosaur.changedextras.ChangedExtras;

public class BandagesItem extends ClothingItem {

    public BandagesItem() {
        super();
    }

    @Override
    public ResourceLocation getTexture(ItemStack stack, Entity entity) {
        return ResourceLocation.fromNamespaceAndPath(ChangedExtras.MODID, "textures/models/bandages.png");
    }

    @Override
    public boolean allowedInSlot(ItemStack stack, LivingEntity wearer, AccessorySlotType slotType) {
        // Changed clothing is rendered in the full-body accessory slot, not vanilla armor.
        return slotType.getEquivalentSlot() == EquipmentSlot.CHEST;
    }
}
