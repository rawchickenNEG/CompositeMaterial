package io.github.rcneg.compositematerial.common.mixin;

import io.github.rcneg.compositematerial.common.accessor.IVanitatiumReplaceable;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraftforge.items.ItemHandlerHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;

@Mixin(ItemStack.class)
public abstract class ItemStackMixin {

    private boolean cm$hasEtheriteUnbreakableTag() {
        ItemStack self = (ItemStack)(Object)this;
        var tag = self.getTag();
        return tag != null && tag.getBoolean("CMEtheriteUnbreakable");
    }

    private boolean cm$hasVanitasTag() {
        ItemStack self = (ItemStack)(Object)this;
        var tag = self.getTag();
        return tag != null && tag.getBoolean("CMVanitas");
    }

    @Inject(
            method = "hurt",
            at = @At("RETURN"),
            cancellable = true,
            require = 0
    )
    private void cm$handleVanitatiumArmor(int amount, RandomSource random, ServerPlayer player, CallbackInfoReturnable<Boolean> cir) {
        ItemStack self = (ItemStack) (Object) this;
        // 少量耐久损失不破坏装备
        if (cm$hasEtheriteUnbreakableTag()
                || (self.getItem() instanceof IVanitatiumReplaceable && amount < 20)) {

            self.setDamageValue(0);
            cir.setReturnValue(false);
            return;
        }
        // 幻灭退化
        if (!(self.getItem() instanceof IVanitatiumReplaceable replaceable)) {
            return;
        }

        if (player == null) {
            cir.setReturnValue(true);
            return;
        }
        EquipmentSlot slot = null;

        for (EquipmentSlot equipmentSlot : EquipmentSlot.values()) {
            if (player.getItemBySlot(equipmentSlot) == self) {
                slot = equipmentSlot;
                break;
            }
        }
        ItemStack replacement = new ItemStack(replaceable.getReplaceItem());

        if (self.hasTag()) {
            replacement.setTag(self.getTag().copy());
        }
        replacement.setDamageValue(0);
        self.shrink(1);

        if (slot != null && slot.isArmor()) {
            player.setItemSlot(slot, replacement);
        } else {
            if (!player.getInventory().add(replacement)) {
                player.drop(replacement, false);
            }
        }
        if (slot != null) {
            player.broadcastBreakEvent(slot);
        }
        CompoundTag tag = player.getPersistentData();
        if(tag.contains("CMVanitatiumConsumedCount")){
            tag.putInt("CMVanitatiumConsumedCount", tag.getInt("CMVanitatiumConsumedCount") + 1);
        }
        player.getInventory().setChanged();
        player.inventoryMenu.broadcastChanges();

        cir.setReturnValue(false);
    }

    @Inject(
            method = "getTooltipLines",
            at = @At("RETURN"),
            cancellable = true,
            require = 0
    )
    private void cm$addCMLines(Player player, TooltipFlag flag, CallbackInfoReturnable<List<Component>> cir) {
        List<Component> original = cir.getReturnValue();
        List<Component> out = new ArrayList<>(original);
        if (cm$hasEtheriteUnbreakableTag()){
            out.add(Component.translatable("tooltip.composite_material.etherite_unbreakable")
                    .withStyle(ChatFormatting.BLUE));
        }
        if (cm$hasVanitasTag()){
            out.add(Component.translatable("tooltip.composite_material.vanitas")
                    .withStyle(ChatFormatting.DARK_RED));
        }
        cir.setReturnValue(out);
    }
}
