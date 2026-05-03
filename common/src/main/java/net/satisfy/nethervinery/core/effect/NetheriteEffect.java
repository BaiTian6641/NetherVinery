package net.satisfy.nethervinery.core.effect;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.entity.LivingEntity;

public class NetheriteEffect extends MobEffect {

    public NetheriteEffect() {
        super(MobEffectCategory.BENEFICIAL, 0x7E4C3C);
    }

    @Override
    public boolean shouldApplyEffectTickThisTick(int duration, int amplifier) {
        return true;
    }

    @Override
    public boolean applyEffectTick(LivingEntity entity, int amplifier) {
        entity.invulnerableTime = Math.max(entity.invulnerableTime, 20);
        return true;
    }
}
