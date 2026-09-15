package org.agmas.noellesroles.client.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import dev.doctor4t.wathe.cca.GameWorldComponent;
import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.BlockPos;
import org.agmas.noellesroles.Noellesroles;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(PlayerEntity.class)
public abstract class StepSoundMixin {


    @WrapMethod(method = "playStepSound")
    private void b(BlockPos pos, BlockState state, Operation<Void> original) {
        if (MinecraftClient.getInstance().player != null) {
            GameWorldComponent gameWorldComponent = (GameWorldComponent) GameWorldComponent.KEY.get(MinecraftClient.getInstance().player.getWorld());
            if (gameWorldComponent.isRole(((PlayerEntity) (Object) this), Noellesroles.PHANTOM) && ((PlayerEntity) (Object) this).isInvisible() && !((PlayerEntity) (Object) this).isSprinting()) {
                return;
            }
        }
        original.call(pos,state);
    }

}