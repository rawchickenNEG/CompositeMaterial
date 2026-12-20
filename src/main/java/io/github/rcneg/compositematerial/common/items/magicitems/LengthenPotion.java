package io.github.rcneg.compositematerial.common.items.magicitems;

import io.github.rcneg.compositematerial.common.config.Config;
import io.github.rcneg.compositematerial.common.helper.EffectHelper;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.PotionItem;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.alchemy.PotionUtils;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.level.Level;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;

public class LengthenPotion extends MagicItems {
    public LengthenPotion(Properties properties) {
        super(properties);
    }

    @Override
    public ItemStack resultItem(ItemStack item){
        if(item.getItem() instanceof PotionItem) {
            ItemStack newPotion = item.copy();
            List<MobEffectInstance> meis = PotionUtils.getMobEffects(newPotion);
            int color = PotionUtils.getColor(item);
            if (!meis.isEmpty()) {
                List<MobEffectInstance> newEffects = new ArrayList<>();
                boolean changed = false;
                for (MobEffectInstance mei : meis) {
                    if(EffectHelper.isInvincibleEffect(mei)) continue;
                    int dur = mei.getDuration();
                    int maxLength = Config.POTION_MAX_LENGTHEN.get();
                    if (dur < maxLength && !mei.getEffect().isInstantenous()){
                        changed = true;
                        dur = Math.min(maxLength, dur + Config.POTION_ADD_LENGTHEN.get());
                    }
                    newEffects.add(new MobEffectInstance(mei.getEffect(), dur, mei.getAmplifier(), mei.isAmbient(), mei.isVisible(), mei.showIcon()));
                }
                PotionUtils.setPotion(newPotion, Potions.EMPTY);
                PotionUtils.setCustomEffects(newPotion, newEffects);
                CompoundTag tag = newPotion.getOrCreateTag();
                tag.putInt("CustomPotionColor", color);
                return changed ? newPotion : ItemStack.EMPTY;
            }
        }
        return ItemStack.EMPTY;
    }

    @OnlyIn(Dist.CLIENT)
    public void appendHoverText(ItemStack stack, @Nullable Level worldIn, List<Component> tooltip, TooltipFlag flagIn)
    {
        String string = "tooltip.composite_material." + stack.getItem();
        double length = Config.POTION_ADD_LENGTHEN.get() / 20.0;
        double maxLength = Config.POTION_MAX_LENGTHEN.get() / 20.0;
        tooltip.add(Component.translatable(string, length, maxLength).withStyle(ChatFormatting.DARK_AQUA));
    }
}
