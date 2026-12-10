package org.agmas.noellesroles.mixin.jester;

import dev.doctor4t.wathe.cca.GameWorldComponent;
import dev.doctor4t.wathe.game.GameFunctions;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import org.agmas.noellesroles.Noellesroles;
import org.agmas.noellesroles.jester.JesterPlayerComponent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GameFunctions.class)
public abstract class JesterVestCheckMixin {

    @Inject(method = "killPlayer(Lnet/minecraft/entity/player/PlayerEntity;ZLnet/minecraft/entity/player/PlayerEntity;Lnet/minecraft/util/Identifier;)V", at = @At("HEAD"))
    private static void jesterVestCheck(PlayerEntity victim, boolean spawnBody, PlayerEntity killer, Identifier deathReason, CallbackInfo ci) {
        JesterPlayerComponent jesterPlayerComponent = JesterPlayerComponent.KEY.get(victim);
        if (killer == null || !GameWorldComponent.KEY.get(victim.getWorld()).isRole(victim, Noellesroles.JESTER)) {
            if (jesterPlayerComponent.jestVestTicks > 0) jesterPlayerComponent.setJestVestTicks(0);
            return;
        }

        if (jesterPlayerComponent.jestVestTicks > 0) {
            GameWorldComponent gameWorldComponent = GameWorldComponent.KEY.get(victim.getWorld());
            if (!gameWorldComponent.canUseKillerFeatures(killer) && !Noellesroles.KILLER_SIDED_NEUTRALS.contains(gameWorldComponent.getRole(killer))) {
                jesterPlayerComponent.jestShankPrank();
            } else {
                victim.sendMessage(Text.literal("That guy is a lunatic like me! Why'd they attack me?").withColor(Noellesroles.JESTER.color()), true);
                jesterPlayerComponent.setJestVestTicks(0);
            }
        }
    }
}
