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
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionUtils;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ReinforcedPotion extends MagicItems {
    private final boolean hasLimit;
    public ReinforcedPotion(Properties properties, boolean hasLimit) {
        super(properties);
        this.hasLimit = hasLimit;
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
                    int amp = mei.getAmplifier();
                    if (this.hasLimit){
                        if(amp < Config.POTION_MAX_REINFORCE.get() - 1 && !Config.resistanceEffects.contains(mei.getEffect()) || amp < 3){
                            changed = true;
                            amp++;
                        }
                    }else{
                        changed = true;
                        amp++;
                    }
                    newEffects.add(new MobEffectInstance(mei.getEffect(), mei.getDuration(), amp, mei.isAmbient(), mei.isVisible(), mei.showIcon()));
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
        tooltip.add(Component.translatable(string, Config.POTION_MAX_REINFORCE.get()).withStyle(ChatFormatting.DARK_AQUA));
    }
}
