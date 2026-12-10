package org.agmas.noellesroles.mixin.jester;

import dev.doctor4t.wathe.cca.GameWorldComponent;
import dev.doctor4t.wathe.cca.PlayerArmorComponent;
import dev.doctor4t.wathe.game.GameConstants;
import dev.doctor4t.wathe.item.ArmorVestItem;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.world.World;
import org.agmas.noellesroles.Noellesroles;
import org.agmas.noellesroles.jester.JesterPlayerComponent;
import org.jetbrains.annotations.NotNull;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ArmorVestItem.class)
public abstract class JesterArmorVestMixin {

    @Inject(method = "use", at = @At(value = "HEAD"))
    private void jesterUsedCheck (@NotNull World world, PlayerEntity user, Hand hand, CallbackInfoReturnable<ActionResult> cir) {
        if (!world.isClient) {
            if (!GameWorldComponent.KEY.get(user.getWorld()).isRole(user, Noellesroles.JESTER) || PlayerArmorComponent.KEY.get(user).hasArmorVest) return;

            JesterPlayerComponent jesterPlayerComponent = JesterPlayerComponent.KEY.get(user);
            if (jesterPlayerComponent.hasShank) {
                user.sendMessage(Text.literal("This vest will do nicely to protect me when I go for a stab.").withColor(Noellesroles.JESTER.color()), true);
                jesterPlayerComponent.setJestVestTicks(jesterPlayerComponent.jestVestTicks + GameConstants.getInTicks(1, 0));
            } else {
                user.sendMessage(Text.literal("This vest is so much better! Time to surprise somebody.").withColor(Noellesroles.JESTER.color()), true);
                jesterPlayerComponent.setJestVestTicks(GameConstants.getInTicks(16, 0));
            }
        }
    }
}
