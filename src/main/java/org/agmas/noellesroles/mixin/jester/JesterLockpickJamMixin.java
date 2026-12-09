package org.agmas.noellesroles.mixin.jester;

import dev.doctor4t.wathe.block.SmallDoorBlock;
import dev.doctor4t.wathe.block_entity.SmallDoorBlockEntity;
import dev.doctor4t.wathe.cca.GameWorldComponent;
import dev.doctor4t.wathe.item.LockpickItem;
import net.minecraft.block.BlockState;
import net.minecraft.block.enums.DoubleBlockHalf;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemUsageContext;
import net.minecraft.util.ActionResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import org.agmas.noellesroles.NoellesRolesConstants;
import org.agmas.noellesroles.Noellesroles;
import org.agmas.noellesroles.jester.JesterPlayerComponent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LockpickItem.class)
public abstract class JesterLockpickJamMixin {

    @Inject(method = "useOnBlock", at = @At("HEAD"))
    private void jesterPryCheck(ItemUsageContext context, CallbackInfoReturnable<ActionResult> cir) {
        World world = context.getWorld();
        if (!context.getWorld().isClient) {
            BlockPos pos = context.getBlockPos();
            BlockState state = world.getBlockState(pos);
            PlayerEntity player = context.getPlayer();
            if (state.getBlock() instanceof SmallDoorBlock) {
                BlockPos lowerPos = state.get(SmallDoorBlock.HALF) == DoubleBlockHalf.LOWER ? pos : pos.down();
                if (world.getBlockEntity(lowerPos) instanceof SmallDoorBlockEntity) {
                    if (player.isSneaking()) {
                        GameWorldComponent gameWorldComponent = GameWorldComponent.KEY.get(player.getWorld());
                        if (gameWorldComponent.isRole(player, Noellesroles.JESTER)) {
                            JesterPlayerComponent jesterPlayerComponent = JesterPlayerComponent.KEY.get(player);
                            jesterPlayerComponent.addJestCount(NoellesRolesConstants.Jester_MajorActivity);
                        }
                    }
                }
            }
        }
    }
}