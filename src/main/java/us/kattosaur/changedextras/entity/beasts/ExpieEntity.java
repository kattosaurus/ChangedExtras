package us.kattosaur.changedextras.entity.beasts;

import net.ltxprogrammer.changed.entity.AttributePresets;
import net.ltxprogrammer.changed.entity.latex.LatexType;
import net.ltxprogrammer.changed.init.ChangedLatexTypes;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeMap;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;

/**
 * Organic wolf-like experiment with digitigrade legs. Its progression comes from
 * the Organic (non-latex) and Digitigrade ability trees.
 */
public class ExpieEntity extends AbstractWhiteCatEntity {
    public ExpieEntity(EntityType<? extends ExpieEntity> type, Level level) {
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
    public LatexType getLatexType() {
        return ChangedLatexTypes.NONE.get();
    }
}
