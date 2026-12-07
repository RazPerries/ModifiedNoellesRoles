package org.agmas.noellesroles.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.item.ModelPredicateProviderRegistry;
import net.minecraft.item.Item;
import net.minecraft.util.Identifier;
import org.agmas.noellesroles.Noellesroles;
import org.agmas.noellesroles.trapper.TrapperPlayerComponent;
import org.jetbrains.annotations.NotNull;

public class ItemExtraModel {

    public static Identifier getTrackedPlayer() {
        return Identifier.of(Noellesroles.MOD_ID, "tracked_player");
    }

    public static void registerExtraModel(@NotNull Item item) {
        ModelPredicateProviderRegistry.register(item, getTrackedPlayer(), (itemStack, world, entity, seed) -> {
            if (MinecraftClient.getInstance().player == null) return 0.0F;
            return !TrapperPlayerComponent.KEY.get(MinecraftClient.getInstance().player).getTrackedPlayer().equals(MinecraftClient.getInstance().player.getUuid()) ? 1.0F : 0.0F;
        });
    }
}
