package io.github.rcneg.compositematerial.common.helper;

import io.github.rcneg.compositematerial.common.config.Config;
import net.minecraft.world.effect.MobEffectInstance;

public class EffectHelper {
    public static boolean isInvincibleEffect(MobEffectInstance mobEffectInstance) {
        //抗性类效果大于等于5级视为无敌效果
        if(Config.resistanceEffects.contains(mobEffectInstance.getEffect()) && mobEffectInstance.getAmplifier() >= 4) return true;
        return Config.invincibleEffects.contains(mobEffectInstance.getEffect());
    }
}
