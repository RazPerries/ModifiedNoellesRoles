package org.agmas.noellesroles.mixin.framing;

import dev.doctor4t.wathe.cca.GameWorldComponent;
import dev.doctor4t.wathe.cca.PlayerPoisonComponent;
import dev.doctor4t.wathe.cca.PlayerShopComponent;
import dev.doctor4t.wathe.game.GameFunctions;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Colors;
import org.agmas.noellesroles.NoellesRolesConstants;
import org.agmas.noellesroles.Noellesroles;
import org.agmas.noellesroles.jester.JesterPlayerComponent;
import org.jetbrains.annotations.NotNull;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.UUID;

@Mixin(PlayerPoisonComponent.class)
public abstract class DelusionPlayerApplyMixin {

    @Shadow @Final private PlayerEntity player;

    @Inject(method = "setPoisonTicks", at = @At("HEAD"))
    private void jesterPoisonCheck(int ticks, UUID poisoner, boolean isFakePoison, CallbackInfo ci) {
        if (poisoner == null || player.getUuid().equals(poisoner)) return;
        if (player.getWorld().getPlayerByUuid(poisoner) == null) return;
        GameWorldComponent gameWorldComponent = GameWorldComponent.KEY.get(player.getWorld());
        if (gameWorldComponent.canUseKillerFeatures(player) || Noellesroles.KILLER_SIDED_NEUTRALS.contains(gameWorldComponent.getRole(player))) return;
        if (Noellesroles.KILLER_SIDED_NEUTRALS.contains(gameWorldComponent.getRole(poisoner))) {
            PlayerEntity poisonerEntity = player.getWorld().getPlayerByUuid(poisoner);
            if (isFakePoison) {
                if (GameFunctions.isPlayerAliveAndSurvival(poisonerEntity)) {
                    PlayerShopComponent playerShopComponent = PlayerShopComponent.KEY.get(poisonerEntity);
                    if (!gameWorldComponent.isRole(poisoner, Noellesroles.JESTER)) {
                        poisonerEntity.sendMessage(Text.translatable("tip.conspirator.delusion_reimbursement").withColor(Colors.LIGHT_GRAY), true);
                    }
                    playerShopComponent.addToBalance(50);

                    if (gameWorldComponent.isRole(poisoner, Noellesroles.JESTER)) {
                        JesterPlayerComponent jesterPlayerComponent = JesterPlayerComponent.KEY.get(poisonerEntity);
                        poisonerEntity.sendMessage(Text.translatable("tip.jester.delusion_poisoned").withColor(Noellesroles.JESTER.color()), true);
                        jesterPlayerComponent.jestCount += NoellesRolesConstants.Jester_MajorActivity;
                        jesterPlayerComponent.sync();
                    }
                    if (gameWorldComponent.isRole(poisoner, Noellesroles.CONSPIRATOR)) {
                        playerShopComponent.addToBalance(25);
                    }
                }
            }
        }
    }
}