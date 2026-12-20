package io.github.rcneg.compositematerial.common.items.totems;

import io.github.rcneg.compositematerial.common.items.magicitems.MagicItems;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import javax.annotation.Nullable;
import java.util.HashMap;
import java.util.List;

public class VanitatiumTotem extends MagicItems {
    public VanitatiumTotem(Properties properties) {
        super(properties);
    }

    @Override
    public ItemStack resultItem(ItemStack item){
        CompoundTag tag = item.getOrCreateTag();
        if ((item.isDamageableItem() || tag.getBoolean("Unbreakable")) && !tag.getBoolean("CMVanitas")){
            if (item.isEnchanted()){
                EnchantmentHelper.setEnchantments(new HashMap<>(), item);
            }
            item.getOrCreateTag().putBoolean("CMVanitas", true);
            return item;
        }
        return ItemStack.EMPTY;
    }

    public boolean shouldApplyByStack(){
        return false;
    }

    @OnlyIn(Dist.CLIENT)
    public void appendHoverText(ItemStack stack, @Nullable Level worldIn, List<Component> tooltip, TooltipFlag flagIn)
    {
        tooltip.add(Component.translatable("tooltip.composite_material.vanitatium_totem").withStyle(ChatFormatting.DARK_PURPLE));
        tooltip.add(Component.translatable("tooltip.composite_material.vanitatium_totem_1").withStyle(ChatFormatting.DARK_PURPLE));
        tooltip.add(Component.translatable("tooltip.composite_material.vanitatium_totem_2").withStyle(ChatFormatting.DARK_PURPLE));
        tooltip.add(Component.translatable("tooltip.composite_material.vanitatium_totem_3").withStyle(ChatFormatting.DARK_PURPLE));
        tooltip.add(Component.translatable("tooltip.composite_material.vanitatium_totem_4").withStyle(ChatFormatting.DARK_PURPLE));
    }
}
