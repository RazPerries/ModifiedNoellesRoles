package org.agmas.noellesroles.mixin.modifiers.bellringer;

import dev.doctor4t.wathe.cca.GameWorldComponent;
import dev.doctor4t.wathe.cca.PlayerShopComponent;
import dev.doctor4t.wathe.game.GameFunctions;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.Identifier;
import org.agmas.harpymodloader.component.WorldModifierComponent;
import org.agmas.noellesroles.Noellesroles;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GameFunctions.class)
public class BellringerKillerMixin {
    @Inject(method = "killPlayer(Lnet/minecraft/entity/player/PlayerEntity;ZLnet/minecraft/entity/player/PlayerEntity;Lnet/minecraft/util/Identifier;)V", at = @At("TAIL"))
    private static void BellringerincreaseMoney(PlayerEntity victim, boolean spawnBody, PlayerEntity killer, Identifier identifier, CallbackInfo ci) {
        if (killer != null) {
            GameWorldComponent gameWorldComponent = GameWorldComponent.KEY.get(killer.getWorld());
            WorldModifierComponent worldModifierComponent = WorldModifierComponent.KEY.get(killer.getWorld());
            if (worldModifierComponent.isModifier(killer, Noellesroles.BELLRINGER) && !gameWorldComponent.isInnocent(killer)) {
                PlayerShopComponent component = PlayerShopComponent.KEY.get(killer);
                component.addToBalance(20);
            }
        }
    }
}
