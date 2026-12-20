package io.github.rcneg.compositematerial.common.events;

import io.github.rcneg.compositematerial.CompositeMaterial;
import io.github.rcneg.compositematerial.common.init.AttributeRegistry;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraftforge.event.entity.EntityAttributeModificationEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.RegistryObject;

@Mod.EventBusSubscriber(modid = CompositeMaterial.MODID, bus = Mod.EventBusSubscriber.Bus.MOD)
public class CMEvents {
    @SubscribeEvent
    public static void onAttributeModification(EntityAttributeModificationEvent event) {
        for (EntityType<? extends LivingEntity> type : event.getTypes()) {
            for (RegistryObject<Attribute> attribute : AttributeRegistry.ATTRIBUTES.getEntries()) {
                if (!event.has(type, attribute.get())) {
                    event.add(type, attribute.get());
                }
            }
        }
    }
}
