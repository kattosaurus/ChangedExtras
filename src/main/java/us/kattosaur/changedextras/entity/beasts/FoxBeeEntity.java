package us.kattosaur.changedextras.entity.beasts;

import net.ltxprogrammer.changed.entity.AttributePresets;
import net.ltxprogrammer.changed.entity.beast.WingedEntity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeMap;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;

/**
 * Organic fox/bee hybrid: wolf-like movement and proportions with bee wings,
 * flight, and pollen carrying granted through its ability tree and entity tags.
 */
public class FoxBeeEntity extends AbstractWhiteCatEntity implements WingedEntity {
    public FoxBeeEntity(EntityType<? extends FoxBeeEntity> type, Level level) {
        super(type, level);
    }

    @Override
    protected void setAttributes(AttributeMap attributes) {
        AttributeInstance maxHealthAttribute = attributes.getInstance(Attributes.MAX_HEALTH);
        double configuredMaxHealth = maxHealthAttribute != null ? maxHealthAttribute.getBaseValue() : this.getMaxHealth();
        super.setAttributes(attributes);
        AttributePresets.wolfLike(attributes);
        if (maxHealthAttribute != null) {
            maxHealthAttribute.setBaseValue(configuredMaxHealth);
            this.setHealth((float) configuredMaxHealth);
        }
    }

    @Override
    public WingDesign getWingDesign() {
        return WingDesign.WEBBED_GOLDEN;
    }
}
