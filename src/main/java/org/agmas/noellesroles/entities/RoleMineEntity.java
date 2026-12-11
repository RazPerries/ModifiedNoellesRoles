package org.agmas.noellesroles.entities;

import dev.doctor4t.wathe.api.WatheRoles;
import dev.doctor4t.wathe.cca.GameWorldComponent;
import dev.doctor4t.wathe.game.GameFunctions;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.data.DataTracker;
import net.minecraft.entity.data.TrackedData;
import net.minecraft.entity.data.TrackedDataHandlerRegistry;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;
import net.minecraft.world.World;
import org.agmas.noellesroles.Noellesroles;
import org.agmas.noellesroles.trapper.TrapperPlayerComponent;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class RoleMineEntity extends Entity {
    public RoleMineEntity(EntityType<?> type, World world) {
        super(type, world);
    }

    private static final TrackedData<String> mineOwner = DataTracker.registerData(RoleMineEntity.class, TrackedDataHandlerRegistry.STRING);
    private static final TrackedData<String> trackedPlayer = DataTracker.registerData(RoleMineEntity.class, TrackedDataHandlerRegistry.STRING);

    public ArrayList<UUID> previouslyCaught = new ArrayList<>();

    @Override
    public void tick() {
        super.tick();
        if (this.getOwner() == null) {
            this.discard();
            return;
        }
        if (this.getTrackedPlayer() == null) this.setTrackedPlayer(this.getOwner());
        if (!getWorld().isClient) {
            if (GameWorldComponent.KEY.get(getWorld()).getGameStatus() == GameWorldComponent.GameStatus.STARTING
                    || GameWorldComponent.KEY.get(getWorld()).getGameStatus() == GameWorldComponent.GameStatus.STOPPING) {
                discard();
                return;
            }
            if (this.age <= 3 * 20) return;
            if (this.isSelectiveTarget()) {
                if (this.age >= 60*20) {
                    if (GameFunctions.isPlayerAliveAndSurvival(getWorld().getPlayerByUuid(getOwner()))) {
                        getWorld().getPlayerByUuid(getOwner()).sendMessage(Text.literal("A trap has expired.").withColor(Noellesroles.TRAPPER.color()), true);
                    }
                    this.discard();
                }
            } else if (!this.isSelectiveTarget()) {
                if (this.age >= 120*20) {
                    if (GameFunctions.isPlayerAliveAndSurvival(getWorld().getPlayerByUuid(getOwner()))) {
                        getWorld().getPlayerByUuid(getOwner()).sendMessage(Text.literal("A trap has expired.").withColor(Noellesroles.TRAPPER.color()), true);
                    }
                    this.discard();
                }
            }

            if (!previouslyCaught.isEmpty()) {
                discard();
                for (UUID player : previouslyCaught) {
                    PlayerEntity playerEntity = getWorld().getPlayerByUuid(player);
                    TrapperPlayerComponent trapperPlayerComponent = TrapperPlayerComponent.KEY.get(playerEntity);
                    if (this.isSelectiveTarget()) {
                        trapperPlayerComponent.setGlowTicks(20 * 20);
                    } else {
                        trapperPlayerComponent.setGlowTicks(15 * 20);
                    }
                }
                return;
            }

            List<PlayerEntity> caughtPlayers = getWorld().getEntitiesByClass(PlayerEntity.class, getBoundingBox().expand(0.5F, 1, 0.5F), (player)->{
                if (!this.isSelectiveTarget()) {
                    return !GameFunctions.isPlayerSpectatingOrCreative(player) && !player.isSneaking() && !previouslyCaught.contains(player.getUuid())
                            && !player.getUuid().equals(this.getOwner()) && hasLineofSight(player);
                } else {
                    return !GameFunctions.isPlayerSpectatingOrCreative(player) && !player.isSneaking() && !previouslyCaught.contains(player.getUuid())
                            && player.getUuid().equals(getTrackedPlayer()) && hasLineofSight(player);
                }
            });

            for (PlayerEntity caughtPlayer : caughtPlayers) {
                previouslyCaught.add(caughtPlayer.getUuid());
                if (!GameWorldComponent.KEY.get(caughtPlayer.getWorld()).isInnocent(caughtPlayer) && !this.isSelectiveTarget()) {
                    caughtPlayer.playSoundToPlayer(SoundEvent.of(Identifier.of(Noellesroles.MOD_ID, "role_mine_beep")), SoundCategory.MASTER,0.3f,1);
                    caughtPlayer.sendMessage(Text.literal("I seemed to have stepped on a trap. I should be more careful.").withColor(WatheRoles.KILLER.color()), true);
                }
                if (this.getOwner() != null) {
                    PlayerEntity ownerEntity = getWorld().getPlayerByUuid(this.getOwner());
                    if (!GameFunctions.isPlayerAliveAndSurvival(ownerEntity)) continue;
                    ownerEntity.playSoundToPlayer(SoundEvent.of(Identifier.of(Noellesroles.MOD_ID, "role_mine_beep")), SoundCategory.MASTER,0.3f,1);
                    ownerEntity.sendMessage(Text.literal("A player was caught in a trap.").withColor(Noellesroles.TRAPPER.color()), true);
                }
            }
        }
    }

    @Override
    public ActionResult interact(PlayerEntity player, Hand hand) {
        if (!player.getWorld().isClient) {
            if (!player.isSpectator() && player.getMainHandStack().isEmpty() && this.age > 8) {
                player.getWorld().playSound(this, getBlockPos(), SoundEvents.ENTITY_ZOMBIE_ATTACK_IRON_DOOR, SoundCategory.MASTER, 0.3f, 1.5f);
                this.discard();
                return ActionResult.SUCCESS;
            }
        }
        return ActionResult.PASS;
    }

    @Override
    public boolean canHit() {
        return true;
    }

    public void setOwner(UUID owner) {
        this.dataTracker.set(mineOwner, owner.toString());
    }

    public void setTrackedPlayer(UUID player) {
        this.dataTracker.set(trackedPlayer, player.toString());
    }

    public boolean hasLineofSight(PlayerEntity caughtPlayer) {
        Vec3d minePos = this.getPos();
        Vec3d playerPos = caughtPlayer.getEyePos();
        BlockHitResult hitResult = this.getWorld().raycast(new RaycastContext(minePos, playerPos, RaycastContext.ShapeType.OUTLINE, RaycastContext.FluidHandling.NONE, this));
        return hitResult == null || hitResult.getPos().equals(playerPos);
    }

    public UUID getOwner() {
        if (!this.dataTracker.get(mineOwner).isEmpty()) return UUID.fromString(this.dataTracker.get(mineOwner));
        else return null;
    }

    public UUID getTrackedPlayer() {
        if (!this.dataTracker.get(trackedPlayer).isEmpty()) return UUID.fromString(this.dataTracker.get(trackedPlayer));
        else return null;
    }

    public boolean isSelectiveTarget() {
        return !this.getTrackedPlayer().equals(this.getOwner());
    }

        @Override
    protected void initDataTracker(DataTracker.Builder builder) {
            builder.add(mineOwner, "");
            builder.add(trackedPlayer, "");
    }

    @Override
    protected void writeCustomDataToNbt(NbtCompound nbt) {
        if (this.getOwner() != null) nbt.putUuid("mineOwner", this.getOwner());
        if (this.getTrackedPlayer() != null) nbt.putUuid("trackedPlayer", this.getOwner());
    }

    @Override
    protected void readCustomDataFromNbt(NbtCompound nbt) {
        if (nbt.contains("mineOwner")) this.dataTracker.set(mineOwner, nbt.getString("mineOwner"));
        if (nbt.contains("trackedPlayer")) this.dataTracker.set(trackedPlayer, nbt.getString("trackedPlayer"));
    }
}
