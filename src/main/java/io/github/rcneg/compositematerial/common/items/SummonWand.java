package io.github.rcneg.compositematerial.common.items;

import io.github.rcneg.compositematerial.common.entities.Battlay;
import io.github.rcneg.compositematerial.common.entities.DungeonZombie;
import io.github.rcneg.compositematerial.common.init.EntityTypeRegistry;
import io.github.rcneg.compositematerial.common.init.ItemRegistry;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.item.Vanishable;
import net.minecraft.world.level.Level;

public class SummonWand extends TippedItems implements Vanishable {
    public SummonWand(Properties p_41383_) {
        super(p_41383_);
    }

    public ItemStack finishUsingItem(ItemStack itemStack, Level level, LivingEntity entity) {
        if(entity instanceof Player player){
            DungeonZombie dungeonZombie = EntityTypeRegistry.DUNGEON_ZOMBIE.get().create(level);
            dungeonZombie.setPos(entity.getX(), entity.getY() + entity.getEyeHeight(), entity.getZ());
            dungeonZombie.setOwner(player);
            dungeonZombie.setEquipments(
                    player.getItemBySlot(EquipmentSlot.OFFHAND).copy(),
                    player.getItemBySlot(EquipmentSlot.HEAD).copy(),
                    player.getItemBySlot(EquipmentSlot.CHEST).copy(),
                    player.getItemBySlot(EquipmentSlot.LEGS).copy(),
                    player.getItemBySlot(EquipmentSlot.FEET).copy()
            );
            dungeonZombie.setLimitedLife(3600);
            level.addFreshEntity(dungeonZombie);

            if(!player.getAbilities().instabuild){
                Inventory inventory = player.getInventory();
                for (int i = 0; i < inventory.getContainerSize(); i++) {
                    ItemStack stack = inventory.getItem(i);
                    if (stack.is(ItemRegistry.DUNGEON_STEEL_INGOT.get())) {
                        stack.shrink(1);
                        inventory.setChanged();
                        break;
                    }
                }
                itemStack.hurtAndBreak(1, entity, (p_40665_) -> {
                    p_40665_.broadcastBreakEvent(entity.getUsedItemHand());
                });
            }

            player.awardStat(Stats.ITEM_USED.get(this));
            player.getCooldowns().addCooldown(this, 20);
            level.playSound((Player)null, player.getX(), player.getY(), player.getZ(), SoundEvents.ENCHANTMENT_TABLE_USE, SoundSource.PLAYERS, 1.0F, 1.0F);
        }
        return itemStack;
    }

    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack itemstack = player.getItemInHand(hand);
        if (!player.getCooldowns().isOnCooldown(itemstack.getItem())){
            if(player.getAbilities().instabuild) ItemUtils.startUsingInstantly(level, player, hand);

            Inventory inventory = player.getInventory();
            for (int i = 0; i < inventory.getContainerSize(); i++) {
                ItemStack stack = inventory.getItem(i);
                if (stack.is(ItemRegistry.DUNGEON_STEEL_INGOT.get())) {
                    return ItemUtils.startUsingInstantly(level, player, hand);
                }
            }
        }
        return InteractionResultHolder.pass(itemstack);
    }

    public int getUseDuration(ItemStack p_42933_) {
        return 32;
    }

    public UseAnim getUseAnimation(ItemStack p_42931_) {
        return UseAnim.BOW;
    }
}
