package org.agmas.noellesroles.item;

import dev.doctor4t.wathe.cca.GameWorldComponent;
import dev.doctor4t.wathe.game.GameConstants;
import dev.doctor4t.wathe.util.AdventureUsable;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemUsageContext;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import org.agmas.noellesroles.NoellesRolesEntities;
import org.agmas.noellesroles.Noellesroles;
import org.agmas.noellesroles.entities.RoleMineEntity;
import org.agmas.noellesroles.trapper.TrapperPlayerComponent;
import org.jetbrains.annotations.NotNull;

public class RoleMineItem extends Item implements AdventureUsable {
    public RoleMineItem(Settings settings) {
        super(settings);
    }

    @Override
    public ActionResult useOnBlock(@NotNull ItemUsageContext context) {
        if (!context.getWorld().isClient) {
            if (context.getPlayer().getItemCooldownManager().isCoolingDown(this)) return ActionResult.PASS;
            if (GameWorldComponent.KEY.get(context.getWorld()).getGameStatus() == GameWorldComponent.GameStatus.STOPPING) return ActionResult.PASS;
            if (context.getSide().equals(Direction.UP) || context.getSide().equals(Direction.DOWN)) {
                PlayerEntity player = context.getPlayer();
                World world = player.getWorld();
                RoleMineEntity roleMineEntity = NoellesRolesEntities.ROLE_MINE_ENTITY_ENTITY_TYPE.create(world);
                Vec3d spawnPos = context.getHitPos();
                roleMineEntity.setPosition(spawnPos.getX(), spawnPos.getY(), spawnPos.getZ());
                roleMineEntity.setYaw(player.getHeadYaw());
                roleMineEntity.setOwner(player.getUuid());
                roleMineEntity.setTrackedPlayer(TrapperPlayerComponent.KEY.get(player).getTrackedPlayer());
                world.spawnEntity(roleMineEntity);
                TrapperPlayerComponent.KEY.get(player).setTrackedPlayer(player.getUuid());
                player.playSoundToPlayer(SoundEvents.BLOCK_LANTERN_PLACE, SoundCategory.PLAYERS, 0.5F, 1.0F);
                if (!player.isCreative()) {
                    player.getStackInHand(context.getHand()).decrement(1);
                    player.getItemCooldownManager().set(this, GameConstants.ITEM_COOLDOWNS.get(this));
                }
            }
            return ActionResult.SUCCESS;
        }
        return ActionResult.PASS;
    }

    @Override
    public ActionResult useOnEntity(ItemStack stack, PlayerEntity user, LivingEntity entity, Hand hand) {
        if (!user.getWorld().isClient) {
            if (entity instanceof PlayerEntity playerEntity) {
                if (user.isCreative() && user.isSneaking()) return ActionResult.PASS;
                TrapperPlayerComponent.KEY.get(user).setTrackedPlayer(playerEntity.getUuid());
                user.playSoundToPlayer(SoundEvents.BLOCK_DISPENSER_DISPENSE, SoundCategory.PLAYERS, 0.5F, 1.0F);
                user.sendMessage(Text.literal("Configured to detect selected player.").withColor(Noellesroles.TRAPPER.color()), true);
                return ActionResult.SUCCESS;
            }
        }
        return ActionResult.PASS;
    }

    @Override
    public TypedActionResult<ItemStack> use(@NotNull World world, @NotNull PlayerEntity user, Hand hand) {
        if (!world.isClient) {
            TrapperPlayerComponent trapperPlayerComponent = TrapperPlayerComponent.KEY.get(user);
            if (user.isSneaking()) {
                if (!trapperPlayerComponent.getTrackedPlayer().equals(user.getUuid())) {
                    trapperPlayerComponent.setTrackedPlayer(user.getUuid());
                    user.playSoundToPlayer(SoundEvents.BLOCK_DISPENSER_DISPENSE, SoundCategory.PLAYERS, 0.5F, 1.0F);
                    user.sendMessage(Text.literal("Cleared player selective activation").withColor(Noellesroles.TRAPPER.color()), true);
                    return TypedActionResult.success(user.getStackInHand(hand));
                }
            }
        }
        return TypedActionResult.pass(user.getStackInHand(hand));
    }
}