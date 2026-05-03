package net.satisfy.nethervinery.core.effect;

import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;

public class ImprovedHearthstoneEffect extends HearthstoneEffect {

    @Override
    public boolean applyEffectTick(LivingEntity entity, int amplifier) {
        if (!entity.level().isClientSide()) {
            entity.addEffect(new MobEffectInstance(MobEffects.REGENERATION, 200, 1));
            entity.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, 600, 1));
        }
        return super.applyEffectTick(entity, amplifier);
    }
}
