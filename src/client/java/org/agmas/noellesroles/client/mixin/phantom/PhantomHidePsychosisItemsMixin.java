package org.agmas.noellesroles.client.mixin.phantom;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.render.entity.feature.HeldItemFeatureRenderer;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import org.agmas.harpymodloader.component.WorldModifierComponent;
import org.agmas.noellesroles.Noellesroles;
import org.agmas.noellesroles.chameleon.ChameleonPlayerComponent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(value = HeldItemFeatureRenderer.class, priority = 1500)
public class PhantomHidePsychosisItemsMixin {

    @WrapOperation(
            method = {"render(Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;ILnet/minecraft/entity/LivingEntity;FFFFFF)V"},
            at = {@At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/entity/LivingEntity;getMainHandStack()Lnet/minecraft/item/ItemStack;"
            )}
    )
    public ItemStack hidePsychosisItems(LivingEntity instance, Operation<ItemStack> original) {
        ItemStack orig = instance.getMainHandStack();
        if (instance.isInvisible()) return orig;
        return original.call(instance);
    }

    @WrapOperation(
            method = {"render(Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;ILnet/minecraft/entity/LivingEntity;FFFFFF)V"},
            at = {@At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/entity/LivingEntity;getMainHandStack()Lnet/minecraft/item/ItemStack;"
            )}
    )
    public ItemStack hidePsychosisItemsChameleon(LivingEntity instance, Operation<ItemStack> original) {
        if (instance instanceof PlayerEntity player) {
            ItemStack orig = player.getMainHandStack();
            WorldModifierComponent worldModifierComponent = WorldModifierComponent.KEY.get(player.getWorld());
            if (worldModifierComponent.isModifier(player, Noellesroles.CHAMELEON)) {
                ChameleonPlayerComponent chameleonPlayerComponent = ChameleonPlayerComponent.KEY.get(player);
                if (chameleonPlayerComponent.hidingTicks > 100) return orig;
            }
        }
        return original.call(instance);

    }
}