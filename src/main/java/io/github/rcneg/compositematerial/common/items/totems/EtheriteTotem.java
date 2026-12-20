package io.github.rcneg.compositematerial.common.items.totems;

import io.github.rcneg.compositematerial.common.config.Config;
import io.github.rcneg.compositematerial.common.items.magicitems.MagicItems;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

import javax.annotation.Nullable;
import java.util.List;

public class EtheriteTotem extends MagicItems implements TotemItems {
    public EtheriteTotem(Properties properties) {
        super(properties);
    }

    @Override
    public ItemStack resultItem(ItemStack item){
        CompoundTag tag = item.getTag();
        if ((tag != null && !tag.getBoolean("CMEtheriteUnbreakable"))){
            item.setDamageValue(0);
            tag.remove("Unbreakable");
            tag.putBoolean("CMEtheriteUnbreakable", true);
            return item;
        }
        return ItemStack.EMPTY;
    }

    public ItemStack getConsumedTotemItem(ItemStack stack, LivingEntity livingEntity){
        if(livingEntity instanceof Player player){
            int cooldown = Config.TOTEM_COOLDOWN.get();
            if (!player.getCooldowns().isOnCooldown(this)) {
                player.getCooldowns().addCooldown(this, cooldown);
                return stack;
            }else{
                return ItemStack.EMPTY;
            }
        }
        return stack;
    }

    public boolean shouldApplyByStack(){
        return false;
    }

    @OnlyIn(Dist.CLIENT)
    public void appendHoverText(ItemStack stack, @Nullable Level worldIn, List<Component> tooltip, TooltipFlag flagIn)
    {
        if(Config.TOTEM_UNBREAKING.get()) {
            tooltip.add(Component.translatable("tooltip.composite_material.etherite_totem").withStyle(ChatFormatting.DARK_PURPLE));
        }
        if(Config.TOTEM_UNBREAKING.get()) {
        tooltip.add(Component.translatable("tooltip.composite_material.etherite_totem_1").withStyle(ChatFormatting.DARK_PURPLE));
        }
    }
}
