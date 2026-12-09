package org.agmas.noellesroles.client.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import dev.doctor4t.wathe.api.Role;
import dev.doctor4t.wathe.cca.GameWorldComponent;
import dev.doctor4t.wathe.cca.PlayerInstinctComponent;
import dev.doctor4t.wathe.client.WatheClient;
import dev.doctor4t.wathe.entity.PlayerBodyEntity;
import dev.doctor4t.wathe.util.InstinctUseC2SPayload;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import org.agmas.harpymodloader.component.WorldModifierComponent;
import org.agmas.noellesroles.Noellesroles;
import org.agmas.noellesroles.bartender.BartenderPlayerComponent;
import org.agmas.noellesroles.chameleon.ChameleonPlayerComponent;
import org.agmas.noellesroles.coroner.BodyDeathReasonComponent;
import org.agmas.noellesroles.executioner.ExecutionerPlayerComponent;
import org.agmas.noellesroles.trapper.TrapperPlayerComponent;
import org.agmas.noellesroles.voodoo.VoodooPlayerComponent;
import org.jetbrains.annotations.NotNull;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.awt.*;

@Mixin(WatheClient.class)
public abstract class InstinctMixin {


    @Shadow public static KeyBinding instinctKeybind;

    @Shadow
    public static GameWorldComponent gameComponent;

    @ModifyReturnValue(method = "isInstinctEnabled", at = @At("RETURN"))
    private static boolean b(boolean original) {
        GameWorldComponent gameWorldComponent = GameWorldComponent.KEY.get(MinecraftClient.getInstance().player.getWorld());
        if (gameWorldComponent.isRole(MinecraftClient.getInstance().player, Noellesroles.CONSPIRATOR)) {
            PlayerInstinctComponent instinctComponent = PlayerInstinctComponent.KEY.get(MinecraftClient.getInstance().player);
            if (instinctComponent.ticksSinceLastUse == -1) instinctComponent.ticksSinceLastUse = 0;

            if (!instinctKeybind.isPressed()) {
                ClientPlayNetworking.send(new InstinctUseC2SPayload(false));
            }

            // If instinct is being held
            if (instinctKeybind.isPressed() && instinctComponent.ticksSinceLastUse == 0) {
                return instinctComponent.getCharge() > 0;

                // If instinct is pressed
            } else if (instinctKeybind.isPressed() && instinctComponent.ticksSinceLastUse > 0) {
                if (instinctComponent.getCharge() >= instinctComponent.ACTIVATION_THRESHOLD) {
                    ClientPlayNetworking.send(new InstinctUseC2SPayload(true));
                    return true;
                } else {MinecraftClient.getInstance().player.sendMessage(Text.literal("You must have over 10% instinct to use.").formatted(Formatting.DARK_RED), true);}
            }
        }
        return original;
    }

    @Inject(method = "getInstinctHighlight", at = @At("HEAD"), cancellable = true)
    private static void getInstinctHighlightColor(Entity target, CallbackInfoReturnable<Integer> cir) {
        GameWorldComponent gameWorldComponent = GameWorldComponent.KEY.get(MinecraftClient.getInstance().player.getWorld());
        WorldModifierComponent worldModifierComponent = WorldModifierComponent.KEY.get(MinecraftClient.getInstance().player.getWorld());

        // Sixth Sense
        if (worldModifierComponent.isModifier(MinecraftClient.getInstance().player, Noellesroles.SIXTH_SENSE) && !MinecraftClient.getInstance().player.isSpectator()) {
            if (target instanceof ItemEntity) {
                if (MinecraftClient.getInstance().player.squaredDistanceTo(target) <= (8.0 * 5.0)) {
                    cir.setReturnValue(Color.ORANGE.getRGB());
                    cir.cancel();
                }
            }
        }
        // Vulture
        if (target instanceof @NotNull PlayerBodyEntity) {
            BodyDeathReasonComponent bodyDeathReasonComponent = BodyDeathReasonComponent.KEY.get(target);
            if (gameWorldComponent.isRole(MinecraftClient.getInstance().player, Noellesroles.VULTURE) && !bodyDeathReasonComponent.vultured && !MinecraftClient.getInstance().player.isSpectator()
                    && ((!gameWorldComponent.isRole(((PlayerBodyEntity) target).getPlayerUuid(), Noellesroles.NOISEMAKER) && target.age <= 8*20)
                    || (!(gameWorldComponent.isRole(((PlayerBodyEntity) target).getPlayerUuid(), Noellesroles.NOISEMAKER) && target.age <= 60*20) && MinecraftClient.getInstance().player.squaredDistanceTo(target) <= (8.0 * 5.0)))
            ) {
                cir.setReturnValue(new Color(255, 90, 40).getRGB());
                cir.cancel();
            }
        }
        if (target instanceof PlayerEntity) {
            // Bartender
            if (!(target).isSpectator()) {
                BartenderPlayerComponent bartenderPlayerComponent = BartenderPlayerComponent.KEY.get(target);
                if (gameWorldComponent.isRole(MinecraftClient.getInstance().player, Noellesroles.BARTENDER) && bartenderPlayerComponent.glowTicks > 0) {
                    cir.setReturnValue(Noellesroles.BARTENDER.color());
                }
            }
            // Trapper
            if (!(target).isSpectator()) {
                TrapperPlayerComponent trapperPlayerComponent = TrapperPlayerComponent.KEY.get(target);
                if (gameWorldComponent.isRole(MinecraftClient.getInstance().player, Noellesroles.TRAPPER) && trapperPlayerComponent.getGlowTicks() > 0) {
                    cir.setReturnValue(Noellesroles.TRAPPER.color());
                    cir.cancel();
                }
            }
            // Voodoo
            if (!(target).isSpectator()) {
                VoodooPlayerComponent voodooPlayerComponent = VoodooPlayerComponent.KEY.get(MinecraftClient.getInstance().player);
                if (gameWorldComponent.isRole(MinecraftClient.getInstance().player, Noellesroles.VOODOO) && voodooPlayerComponent.glowTicks > 0) {
                    if (voodooPlayerComponent.target.equals(target.getUuid())) {
                        cir.setReturnValue(Noellesroles.VOODOO.color());
                        cir.cancel();
                    }
                }
            }
            // Executioner
            if (gameWorldComponent.isRole(MinecraftClient.getInstance().player, Noellesroles.EXECUTIONER)) {
                ExecutionerPlayerComponent executionerPlayerComponent = ExecutionerPlayerComponent.KEY.get(MinecraftClient.getInstance().player);
                if (executionerPlayerComponent.target.equals(target.getUuid())) {
                    cir.setReturnValue(Color.YELLOW.getRGB());
                    cir.cancel();
                }
            }
            // Conspirator
            if (gameWorldComponent.isRole(MinecraftClient.getInstance().player, Noellesroles.CONSPIRATOR) && WatheClient.isInstinctEnabled()) {
                if ((gameWorldComponent.canUseKillerFeatures((PlayerEntity) target) || Noellesroles.KILLER_SIDED_NEUTRALS.contains(gameWorldComponent.getRole((PlayerEntity) target)))) {
                    cir.setReturnValue(Color.RED.getRGB());
                    cir.cancel();
                }
            }
            if (!(target).isSpectator() && WatheClient.isInstinctEnabled()) {
                Role role = gameWorldComponent.getRole((PlayerEntity) target);
                if (role != null) {
                    if (WatheClient.isKiller() && WatheClient.isPlayerAliveAndInSurvival()) {
                        if (Noellesroles.KILLER_SIDED_NEUTRALS.contains(role)) {
                            cir.setReturnValue(new Color(255, 90, 40).getRGB());
                            cir.cancel();
                        } else if (!role.isInnocent() && !role.canUseKiller()) {
                           cir.setReturnValue(5168437);
                           cir.cancel();
                        }
                    }
                }
            }
            if (!(target).isSpectator() && WatheClient.isInstinctEnabled()) {
                if (gameWorldComponent.isRole(MinecraftClient.getInstance().player, Noellesroles.EXECUTIONER) && WatheClient.isPlayerAliveAndInSurvival()) {
                    cir.setReturnValue(Noellesroles.EXECUTIONER.color());
                    cir.cancel();
                }
            }
            // Chameleon
            if (worldModifierComponent.isModifier((PlayerEntity) target, Noellesroles.CHAMELEON)) {
                if ((!gameWorldComponent.isInnocent((PlayerEntity) target) && !gameWorldComponent.isInnocent(MinecraftClient.getInstance().player))
                || gameWorldComponent.isRole(MinecraftClient.getInstance().player, Noellesroles.EXECUTIONER)
                || gameWorldComponent.isRole(MinecraftClient.getInstance().player, Noellesroles.VOODOO)) {
                } else {
                    ChameleonPlayerComponent chameleonPlayerComponent = ChameleonPlayerComponent.KEY.get(target);
                    // Hiding for 20s
                    if (target.distanceTo(MinecraftClient.getInstance().player) >= 8 && chameleonPlayerComponent.hidingTicks > 400) {
                        cir.setReturnValue(-1);
                        cir.cancel();
                        // Hiding for 5s
                    } else if (target.distanceTo(MinecraftClient.getInstance().player) >= 30 && chameleonPlayerComponent.hidingTicks > 100) {
                        cir.setReturnValue(-1);
                        cir.cancel();
                    }
                }
            }
        }
    }

    @ModifyReturnValue(method = "isNightVisionEnabled", at = @At("RETURN"))
    private static boolean roleNightVision(boolean original) {
        if (WatheClient.isPlayerAliveAndInSurvival()) {
            GameWorldComponent gameWorldComponent = GameWorldComponent.KEY.get(MinecraftClient.getInstance().player.getWorld());
            if (gameWorldComponent.isRole(MinecraftClient.getInstance().player, Noellesroles.VULTURE)) {
                if (instinctKeybind.isPressed()) {
                    return true;
                }
            }
        }
        return original;
    }
}
