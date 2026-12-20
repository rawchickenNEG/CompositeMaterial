package io.github.rcneg.compositematerial.common.items.magicitems;

import io.github.rcneg.compositematerial.common.config.Config;
import io.github.rcneg.compositematerial.common.init.ItemRegistry;
import io.github.rcneg.compositematerial.common.items.TippedItems;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.EnchantmentInstance;
import net.minecraft.world.level.Level;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.registries.ForgeRegistries;

import javax.annotation.Nullable;
import java.util.*;

public class RandomBook extends TippedItems {
    public RandomBook(Properties p_41383_) {
        super(p_41383_);
    }

    public boolean overrideStackedOnOther(ItemStack magicItem, Slot slot, ClickAction p_150735_, Player player) {
        super.overrideStackedOnOther(magicItem, slot, p_150735_, player);
        if (p_150735_ == ClickAction.SECONDARY) {
            ItemStack appliedItem = slot.getItem();
            if (appliedItem.isEnchantable()){
                List<Enchantment> enchantments = ForgeRegistries.ENCHANTMENTS.getValues().stream().filter(e -> e.canEnchant(appliedItem)).toList();
                int max = Math.min(enchantments.size(), player.getRandom().nextInt(3 ,5));
                List<Enchantment> temp = new ArrayList<>(enchantments);
                Collections.shuffle(temp);
                List<Enchantment> resultEnchants = new ArrayList<>(temp.subList(0, max));
                Map<Enchantment, Integer> resultEnchantmentsMap = new HashMap<>();
                for(Enchantment enchantment : resultEnchants){
                    int maxLevel = enchantment.getMaxLevel();
                    resultEnchantmentsMap.put(enchantment, maxLevel);
                }
                EnchantmentHelper.setEnchantments(resultEnchantmentsMap, appliedItem);
                if (!player.getAbilities().instabuild) {
                    magicItem.shrink(1);
                }
                player.level().playSound(player, player.getOnPos(), SoundEvents.ENCHANTMENT_TABLE_USE, SoundSource.PLAYERS);
                return true;
            }
        }
        return false;
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void appendHoverText(ItemStack stack, @Nullable Level worldIn, List<Component> tooltip, TooltipFlag flagIn)
    {
        String string = "tooltip.composite_material." + stack.getItem();
        tooltip.add(Component.translatable(string).withStyle(ChatFormatting.DARK_PURPLE));
    }
}
