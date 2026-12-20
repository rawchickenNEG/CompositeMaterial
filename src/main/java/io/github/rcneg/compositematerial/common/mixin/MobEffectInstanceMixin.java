package io.github.rcneg.compositematerial.common.mixin;

import io.github.rcneg.compositematerial.common.helper.EntityHelper;
import io.github.rcneg.compositematerial.common.init.AttributeRegistry;
import io.github.rcneg.compositematerial.common.init.ItemRegistry;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(MobEffectInstance.class)
public abstract class MobEffectInstanceMixin {

    @Redirect(
            method = "tick",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/effect/MobEffectInstance;tickDownDuration()I"
            )
    )
    private int cm$extraTickDown(MobEffectInstance instance, LivingEntity entity, Runnable runnable) {
        int result = instance.tickDownDuration();
        double value = EntityHelper.getAttributeValue(entity, AttributeRegistry.EFFECT_VOLATILIZE.get());
        if(entity.level().getGameTime() % 5L == 0L){
            for(int i = 0; i < value; i++){
                instance.tickDownDuration();
            }
        }
        return result;
    }
}
