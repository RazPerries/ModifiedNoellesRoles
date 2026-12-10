package org.agmas.noellesroles.mixin;

import dev.doctor4t.wathe.cca.GameTimeComponent;
import dev.doctor4t.wathe.cca.GameWorldComponent;
import dev.doctor4t.wathe.cca.PlayerOutsideComponent;
import dev.doctor4t.wathe.cca.PlayerShopComponent;
import dev.doctor4t.wathe.game.GameConstants;
import dev.doctor4t.wathe.game.GameFunctions;
import dev.doctor4t.wathe.game.gamemode.MurderGameMode;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;
import org.agmas.harpymodloader.component.WorldModifierComponent;
import org.agmas.noellesroles.Noellesroles;
import org.jetbrains.annotations.NotNull;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;
import java.util.UUID;

@Mixin(MurderGameMode.class)
public abstract class ProximityMoneyMixin {

    @Inject(method = "tickServerGameLoop", at = @At("TAIL"))
    public void setCelebrityIncome(@NotNull ServerWorld serverWorld, @NotNull GameWorldComponent gameComponent, CallbackInfo ci) {
        if (!gameComponent.isRunning()) return;
        WorldModifierComponent modifierComponent = WorldModifierComponent.KEY.get(serverWorld);
        List<UUID> celebrityPlayers = modifierComponent.getAllWithModifier(Noellesroles.CELEBRITY);
        if (celebrityPlayers.isEmpty()) return;
        if (GameTimeComponent.KEY.get(serverWorld).getElaspedTime() < GameConstants.getInTicks(0, 15)) return;

        for (UUID playerUUID : celebrityPlayers) {
            PlayerEntity player = serverWorld.getPlayerByUuid(playerUUID);
            if (player == null || player.isSpectator() || !modifierComponent.isModifier(player, Noellesroles.CELEBRITY)
                    || PlayerOutsideComponent.KEY.get(player).getOutsideTicks() >= GameConstants.OUTSIDE_PENALTY_MINOR) continue;

            int nearbyPlayers = 0;
            for (ServerPlayerEntity closePlayer : serverWorld.getPlayers()) {
                if (player.squaredDistanceTo(closePlayer) > 5.0 * 5.0 || !GameFunctions.isPlayerAliveAndSurvival(closePlayer)) continue;
                if (!gameComponent.canUseKillerFeatures(closePlayer) && !Noellesroles.KILLER_SIDED_NEUTRALS.contains(gameComponent.getRole(closePlayer))) {
                    if (checkLOS(serverWorld, player, closePlayer)) {
                        nearbyPlayers++;
                    }
                }
            }
            if (nearbyPlayers > 2) {
                int addGoldPerPlayer = Math.min(nearbyPlayers - 2, 3);
                PlayerShopComponent.KEY.get(player).addToBalance(GameConstants.PASSIVE_MONEY_TICKER.apply(serverWorld.getTime()) * addGoldPerPlayer);
            }
        }
    }

    @Inject(method = "tickServerGameLoop", at = @At("TAIL"))
    public void setConspiratorIncome(@NotNull ServerWorld serverWorld, @NotNull GameWorldComponent gameComponent, CallbackInfo ci) {
        if (!gameComponent.isRunning()) return;
        List<UUID> conspiratorPlayers = gameComponent.getAllWithRole(Noellesroles.CONSPIRATOR);
        if (conspiratorPlayers.isEmpty()) return;
        if (GameTimeComponent.KEY.get(serverWorld).getElaspedTime() < GameConstants.getInTicks(0, 15)) return;

        for (UUID playerUUID : conspiratorPlayers) {
            PlayerEntity player = serverWorld.getPlayerByUuid(playerUUID);
            if (player == null || player.isSpectator() || !gameComponent.isRole(player, Noellesroles.CONSPIRATOR)
                    || PlayerOutsideComponent.KEY.get(player).getOutsideTicks() >= GameConstants.OUTSIDE_PENALTY_MINOR) continue;

            int nearbyPlayers = 0;
            for (ServerPlayerEntity closePlayer : serverWorld.getPlayers()) {
                if (player.squaredDistanceTo(closePlayer) > 5.0 * 5.0 || !GameFunctions.isPlayerAliveAndSurvival(closePlayer)) continue;
                if (!gameComponent.canUseKillerFeatures(closePlayer) && !Noellesroles.KILLER_SIDED_NEUTRALS.contains(gameComponent.getRole(closePlayer))) {
                    if (checkLOS(serverWorld, player, closePlayer)) {
                        nearbyPlayers++;
                    }
                }
            }
            if (nearbyPlayers > 1) {
                int addGoldPerPlayer = Math.min(nearbyPlayers - 1, 4);
                PlayerShopComponent.KEY.get(player).addToBalance(GameConstants.PASSIVE_MONEY_TICKER.apply(serverWorld.getTime()) * addGoldPerPlayer);
            }
        }
    }

    @Unique
    public boolean checkLOS(ServerWorld serverWorld, PlayerEntity player, ServerPlayerEntity otherPlayer) {
        Vec3d playerPos = player.getEyePos();
        Vec3d closePlayerPos = otherPlayer.getEyePos();
        BlockHitResult hitResult = serverWorld.raycast(new RaycastContext(playerPos, closePlayerPos, RaycastContext.ShapeType.OUTLINE, RaycastContext.FluidHandling.NONE, player));
        return hitResult == null || hitResult.getPos().equals(closePlayerPos);
    }
}