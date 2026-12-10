package org.agmas.noellesroles.item;

import dev.doctor4t.wathe.cca.GameWorldComponent;
import dev.doctor4t.wathe.cca.PlayerArmorComponent;
import dev.doctor4t.wathe.game.GameConstants;
import dev.doctor4t.wathe.util.AdventureUsable;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Colors;
import net.minecraft.util.Hand;
import net.minecraft.util.TypedActionResult;
import net.minecraft.world.World;
import org.agmas.noellesroles.NoellesRolesConstants;
import org.agmas.noellesroles.Noellesroles;
import org.agmas.noellesroles.jester.JesterPlayerComponent;
import org.jetbrains.annotations.NotNull;

public class JesterVestItem extends Item implements AdventureUsable {
    public JesterVestItem(Settings settings) {
        super(settings);
    }

    public TypedActionResult<ItemStack> use(World world, @NotNull PlayerEntity user, Hand hand) {
        if (!world.isClient) {
            if (!GameWorldComponent.KEY.get(world).isRole(user, Noellesroles.JESTER)) {
                PlayerArmorComponent playerArmorComponent = PlayerArmorComponent.KEY.get(user);
                playerArmorComponent.giveArmorTicks(GameConstants.getInTicks(0,15));
                user.playSoundToPlayer(SoundEvents.ITEM_WOLF_ARMOR_REPAIR, SoundCategory.MASTER, 0.2F, 1F);
                user.sendMessage(Text.literal("This armor is crudely made and won't last long.").withColor(Colors.LIGHT_GRAY), true);
                user.getStackInHand(Hand.MAIN_HAND).decrementUnlessCreative(1, user);
                return TypedActionResult.success(user.getStackInHand(hand));
            }
            if (JesterPlayerComponent.KEY.get(user).hasShank) {
                user.sendMessage(Text.literal("I already have a shank.").withColor(Noellesroles.JESTER.color()), true);
                return TypedActionResult.success(user.getStackInHand(hand));
            }
            PlayerArmorComponent playerArmorComponent = PlayerArmorComponent.KEY.get(user);
            if (playerArmorComponent.getArmorTicks() == -1) {
                user.sendMessage(Text.literal("Time to prank some fools.").withColor(Noellesroles.JESTER.color()), true);
            } else {
                user.sendMessage(Text.literal("Refreshed Armor.").withColor(Noellesroles.JESTER.color()), true);
            }
            playerArmorComponent.giveArmorTicks(GameConstants.getInTicks(0,15));
            JesterPlayerComponent jesterPlayerComponent = JesterPlayerComponent.KEY.get(user);
            jesterPlayerComponent.setJestVestTicks(GameConstants.getInTicks(0,15));
            user.playSoundToPlayer(SoundEvents.ITEM_WOLF_ARMOR_REPAIR, SoundCategory.MASTER, 0.2F, 1F);
            jesterPlayerComponent.addJestCount(NoellesRolesConstants.Jester_MajorActivity);
            user.getStackInHand(Hand.MAIN_HAND).decrementUnlessCreative(1, user);
        }
        return TypedActionResult.success(user.getStackInHand(hand));
    }
}
