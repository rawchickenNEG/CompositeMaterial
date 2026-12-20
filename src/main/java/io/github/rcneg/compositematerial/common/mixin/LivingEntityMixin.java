package io.github.rcneg.compositematerial.common.mixin;

import io.github.rcneg.compositematerial.common.helper.EntityHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
public class LivingEntityMixin {

    @Inject(
            method = "getDamageAfterMagicAbsorb",
            at = @At("HEAD"),
            cancellable = true
    )
    private void lmd$atomAnnihilationEffectIgnoreMagic(DamageSource source, float amount, CallbackInfoReturnable<Float> cir) {
        if(source.getEntity() instanceof LivingEntity living && EntityHelper.isVanitasActive(living)){
            ItemStack stack = living.getItemInHand(InteractionHand.MAIN_HAND);
            CompoundTag tag = stack.getTag();
            if(tag != null && tag.contains("CMVanitas")){
                cir.setReturnValue(amount);
            }
        }
    }
}
