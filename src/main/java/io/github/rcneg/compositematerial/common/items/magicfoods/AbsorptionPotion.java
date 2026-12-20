package io.github.rcneg.compositematerial.common.items.magicfoods;

import io.github.rcneg.compositematerial.common.items.TippedItems;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.*;
import net.minecraft.world.item.alchemy.PotionUtils;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gameevent.GameEvent;

import java.util.ArrayList;
import java.util.List;

public class AbsorptionPotion extends TippedItems {
    public AbsorptionPotion(Properties p_41383_) {
        super(p_41383_);
    }

    public ItemStack finishUsingItem(ItemStack p_42984_, Level p_42985_, LivingEntity p_42986_) {
        Player player = p_42986_ instanceof Player ? (Player)p_42986_ : null;
        ItemStack newPotion = new ItemStack(Items.GLASS_BOTTLE);

        if (!p_42985_.isClientSide) {
            List<MobEffectInstance> list = new ArrayList<>(player.getActiveEffects());
            if(!list.isEmpty()){
                MobEffectInstance mei = list.get(player.getRandom().nextInt(list.size()));
                player.removeEffect(mei.getEffect());
                if (player.hasEffect(mei.getEffect())) {
                    player.getActiveEffectsMap().remove(mei.getEffect());
                }
                newPotion = new ItemStack(Items.POTION);
                List<MobEffectInstance> meis = List.of(mei);
                PotionUtils.setCustomEffects(newPotion, meis);
                CompoundTag tag = newPotion.getOrCreateTag();
                tag.putInt("CustomPotionColor", mei.getEffect().getColor());
            }
        }

        if (player != null) {
            player.awardStat(Stats.ITEM_USED.get(this));
            if (!player.getAbilities().instabuild) {
                p_42984_.shrink(1);
            }
        }

        if (newPotion.getItem() instanceof PotionItem || player == null || !player.getAbilities().instabuild) {
            if (p_42984_.isEmpty()) {
                return newPotion;
            }
            if (player != null) {
                player.getInventory().add(newPotion);
            }
        }
        p_42986_.gameEvent(GameEvent.DRINK);
        return p_42984_;
    }

    public int getUseDuration(ItemStack p_43001_) {
        return 32;
    }

    public UseAnim getUseAnimation(ItemStack p_42997_) {
        return UseAnim.DRINK;
    }

    public InteractionResultHolder<ItemStack> use(Level p_42993_, Player p_42994_, InteractionHand p_42995_) {
        return ItemUtils.startUsingInstantly(p_42993_, p_42994_, p_42995_);
    }
}
