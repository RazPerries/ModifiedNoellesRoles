package org.agmas.noellesroles.mixin.host;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.doctor4t.wathe.block.SmallDoorBlock;
import dev.doctor4t.wathe.block.TrainDoorBlock;
import dev.doctor4t.wathe.block_entity.SmallDoorBlockEntity;
import dev.doctor4t.wathe.cca.GameWorldComponent;
import dev.doctor4t.wathe.game.GameConstants;
import net.minecraft.block.BlockState;
import net.minecraft.block.enums.DoubleBlockHalf;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.agmas.noellesroles.ModItems;
import org.agmas.noellesroles.Noellesroles;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(TrainDoorBlock.class)
public abstract class MasterKeyTrainDoorMixin {

    @WrapOperation(method = "onUse", at = @At(value = "INVOKE", target = "Lnet/minecraft/item/ItemStack;isOf(Lnet/minecraft/item/Item;)Z"))
    private boolean conductor(ItemStack instance, Item item, Operation<Boolean> original, BlockState state, World world, BlockPos pos, PlayerEntity player) {
        BlockPos lowerPos = state.get(SmallDoorBlock.HALF) == DoubleBlockHalf.LOWER ? pos : pos.down();
        if (world.getBlockEntity(lowerPos) instanceof SmallDoorBlockEntity entity) {
            if (!entity.isOpen() && !entity.getKeyName().isEmpty() && !entity.isJammed() && !entity.isBlasted()) {
                if (instance.isOf(ModItems.MASTER_KEY) && !player.getItemCooldownManager().isCoolingDown(ModItems.MASTER_KEY)) {
                    if (!GameWorldComponent.KEY.get(player.getWorld()).isRole(player, Noellesroles.CONDUCTOR) && !player.isCreative()) {
                        player.getItemCooldownManager().set(ModItems.MASTER_KEY, GameConstants.ITEM_COOLDOWNS.get(ModItems.MASTER_KEY));
                    }
                    return true;
                }
            }
        }
        return original.call(instance,item);
    }
}
