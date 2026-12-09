package org.agmas.noellesroles.client.mixin.coroner;

import dev.doctor4t.wathe.api.Role;
import dev.doctor4t.wathe.api.WatheRoles;
import dev.doctor4t.wathe.cca.GameWorldComponent;
import dev.doctor4t.wathe.cca.PlayerMoodComponent;
import dev.doctor4t.wathe.client.WatheClient;
import dev.doctor4t.wathe.client.gui.RoleNameRenderer;
import dev.doctor4t.wathe.entity.PlayerBodyEntity;
import dev.doctor4t.wathe.game.GameFunctions;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.entity.projectile.ProjectileUtil;
import net.minecraft.text.Text;
import net.minecraft.util.Colors;
import net.minecraft.util.Formatting;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;
import org.agmas.harpymodloader.Harpymodloader;
import org.agmas.harpymodloader.component.WorldModifierComponent;
import org.agmas.harpymodloader.modifiers.HMLModifiers;
import org.agmas.harpymodloader.modifiers.Modifier;
import org.agmas.noellesroles.AbilityPlayerComponent;
import org.agmas.noellesroles.Noellesroles;
import org.agmas.noellesroles.client.NoellesrolesClient;
import org.agmas.noellesroles.coroner.BodyDeathReasonComponent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(RoleNameRenderer.class)
public abstract class CoronerHudMixin {

    @Shadow private static float nametagAlpha;

    @Shadow private static Text nametag;


    @Inject(method = "renderHud", at = @At("TAIL"))
    private static void coronerRoleNameRenderer(TextRenderer renderer, ClientPlayerEntity player, DrawContext context, RenderTickCounter tickCounter, CallbackInfo ci) {
        GameWorldComponent gameWorldComponent = GameWorldComponent.KEY.get(player.getWorld());
        WorldModifierComponent worldModifierComponent = WorldModifierComponent.KEY.get(player.getWorld());
        if (NoellesrolesClient.targetBody != null) {
            boolean isVultured = BodyDeathReasonComponent.KEY.get(NoellesrolesClient.targetBody).vultured;
            // Contains: Coroner, Graverobber, Spectator/Creative
            boolean shouldSeeInfo = (MinecraftClient.getInstance().player != null && (gameWorldComponent.isRole(MinecraftClient.getInstance().player, Noellesroles.CORONER) || worldModifierComponent.isModifier(MinecraftClient.getInstance().player, Noellesroles.GRAVEROBBER) || WatheClient.isPlayerSpectatingOrCreative()));

            if (shouldSeeInfo || gameWorldComponent.isRole(MinecraftClient.getInstance().player, Noellesroles.VULTURE) || (Noellesroles.NOISEMAKER.identifier().equals(BodyDeathReasonComponent.KEY.get(NoellesrolesClient.targetBody).playerRole) && !isVultured)) {
                context.getMatrices().push();
                context.getMatrices().translate((float)context.getScaledWindowWidth() / 2.0F, (float)context.getScaledWindowHeight() / 2.0F + 6.0F, 0.0F);
                context.getMatrices().scale(0.6F, 0.6F, 1.0F);
                PlayerMoodComponent moodComponent = (PlayerMoodComponent) PlayerMoodComponent.KEY.get(MinecraftClient.getInstance().player);
                if (moodComponent.isLowerThanMid() && WatheClient.isPlayerAliveAndInSurvival()) {
                    Text name = Text.translatable("hud.coroner.sanity_requirements");
                    context.drawTextWithShadow(renderer, name, -renderer.getWidth(name) / 2, 32, Colors.YELLOW);
                    return;
                }
                BodyDeathReasonComponent bodyDeathReasonComponent = BodyDeathReasonComponent.KEY.get(NoellesrolesClient.targetBody);
                Text name = Text.translatable("hud.coroner.death_info", NoellesrolesClient.targetBody.age/20).append(Text.translatable("death_reason." + bodyDeathReasonComponent.deathReason.getNamespace()+ "." + bodyDeathReasonComponent.deathReason.getPath()));
                if (bodyDeathReasonComponent.vultured) {
                    name = Text.literal("a".repeat(player.getRandom().nextBetween(12,26))).formatted(Formatting.OBFUSCATED);
                }
                context.drawTextWithShadow(renderer, name, -renderer.getWidth(name) / 2, 32, Colors.RED);
                Role foundRole = WatheRoles.CIVILIAN;
                for (Role role : WatheRoles.ROLES) {
                    if (role.identifier().equals(bodyDeathReasonComponent.playerRole)) foundRole =role;
                }
                if (((shouldSeeInfo || Noellesroles.NOISEMAKER.identifier().equals(BodyDeathReasonComponent.KEY.get(NoellesrolesClient.targetBody).playerRole)) && !isVultured) || (gameWorldComponent.isRole(MinecraftClient.getInstance().player, Noellesroles.CORONER) && BodyDeathReasonComponent.KEY.get(NoellesrolesClient.targetBody).isExamined)) {
                    Text roleInfo = Text.translatable("hud.coroner.role_info").withColor(Colors.RED).append(Harpymodloader.getRoleName(foundRole).withColor(foundRole.color()));
                    context.drawTextWithShadow(renderer, roleInfo, -renderer.getWidth(roleInfo) / 2, 48, Colors.WHITE);
                }
                Modifier foundModifier = null;
                for (Modifier modifier : HMLModifiers.MODIFIERS) {
                    if (modifier.identifier().equals(bodyDeathReasonComponent.playerModifier)) foundModifier = modifier;
                }
                if (((worldModifierComponent.isModifier(MinecraftClient.getInstance().player, Noellesroles.GRAVEROBBER) || WatheClient.isPlayerSpectatingOrCreative()
                        || Noellesroles.NOISEMAKER.identifier().equals(bodyDeathReasonComponent.playerRole)) && !bodyDeathReasonComponent.vultured)
                    || (gameWorldComponent.isRole(MinecraftClient.getInstance().player, Noellesroles.CORONER) && !bodyDeathReasonComponent.vultured && bodyDeathReasonComponent.isExamined)) {
                    if (foundModifier == null) {
                        Text modifierInfo = Text.translatable("hud.coroner.modifier_info_no_modifier").withColor(Colors.RED);
                        context.drawTextWithShadow(renderer, modifierInfo, -renderer.getWidth(modifierInfo) / 2, 64, Colors.WHITE);
                    } else {
                        String rawPath = bodyDeathReasonComponent.playerModifier.getPath();
                        String prettyName = rawPath.substring(0, 1).toUpperCase() + rawPath.substring(1).replace("_", " ");
                        Text modifierInfo = Text.translatable("hud.coroner.modifier_info").withColor(Colors.RED).append(Text.literal(prettyName).withColor(foundModifier.color()));
                        context.drawTextWithShadow(renderer, modifierInfo, -renderer.getWidth(modifierInfo) / 2, 64, Colors.WHITE);
                    }
                }

                if (gameWorldComponent.isRole(MinecraftClient.getInstance().player, Noellesroles.VULTURE) ) {
                    if (bodyDeathReasonComponent.vultured) {
                        Text roleInfo = Text.translatable("hud.vulture.already_consumed").withColor(Noellesroles.VULTURE.color());
                        context.drawTextWithShadow(renderer, roleInfo, -renderer.getWidth(roleInfo) / 2, 48, Colors.WHITE);
                    } else {
                        AbilityPlayerComponent abilityPlayerComponent = AbilityPlayerComponent.KEY.get(player);
                        if (abilityPlayerComponent.cooldown <= 0 && WatheClient.isPlayerAliveAndInSurvival()) {
                            if (worldModifierComponent.isModifier(MinecraftClient.getInstance().player, Noellesroles.GRAVEROBBER) || Noellesroles.NOISEMAKER.identifier().equals(BodyDeathReasonComponent.KEY.get(NoellesrolesClient.targetBody).playerRole)) {
                                Text vultureInfo = Text.translatable("hud.vulture.eat", NoellesrolesClient.abilityBind.getBoundKeyLocalizedText()).withColor(Colors.RED);
                                context.drawTextWithShadow(renderer, vultureInfo, -renderer.getWidth(vultureInfo) / 2, 80, Colors.WHITE);
                            } else {
                                Text roleInfo = Text.translatable("hud.vulture.eat", NoellesrolesClient.abilityBind.getBoundKeyLocalizedText()).withColor(Colors.RED);
                                context.drawTextWithShadow(renderer, roleInfo, -renderer.getWidth(roleInfo) / 2, 48, Colors.WHITE);
                            }
                        }
                    }
                }

                context.getMatrices().pop();
                return;
            }
        }
    }
    @Inject(method = "renderHud", at = @At(value = "INVOKE", target = "Ldev/doctor4t/wathe/game/GameFunctions;isPlayerSpectatingOrCreative(Lnet/minecraft/entity/player/PlayerEntity;)Z"))
    private static void customRaycast(TextRenderer renderer, ClientPlayerEntity player, DrawContext context, RenderTickCounter tickCounter, CallbackInfo ci) {
        float range = GameFunctions.isPlayerSpectatingOrCreative(player) ? 8.0F : 2.0F;
        HitResult line = ProjectileUtil.getCollision(player, (entity) -> entity instanceof PlayerBodyEntity, (double)range);
        NoellesrolesClient.targetBody = null;
        if (line instanceof EntityHitResult ehr) {
            if (ehr.getEntity() instanceof PlayerBodyEntity playerBodyEntity) {
                NoellesrolesClient.targetBody = playerBodyEntity;
            }
        }
    }
}
