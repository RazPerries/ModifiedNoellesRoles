package org.agmas.noellesroles.client;

import com.google.common.collect.Maps;
import dev.doctor4t.ratatouille.util.TextUtils;
import dev.doctor4t.wathe.cca.GameWorldComponent;
import dev.doctor4t.wathe.client.WatheClient;
import dev.doctor4t.wathe.client.util.WatheItemTooltips;
import dev.doctor4t.wathe.entity.PlayerBodyEntity;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;
import org.agmas.noellesroles.ModItems;
import org.agmas.noellesroles.NoellesRolesEntities;
import org.agmas.noellesroles.Noellesroles;
import org.agmas.noellesroles.client.renderer.RoleMineEntityRenderer;
import org.agmas.noellesroles.packet.AbilityC2SPacket;
import org.agmas.noellesroles.packet.CoronerAbilityC2SPacket;
import org.agmas.noellesroles.packet.VoodooTrackC2SPacket;
import org.agmas.noellesroles.packet.VultureEatC2SPacket;
import org.lwjgl.glfw.GLFW;

import java.util.*;

public class NoellesrolesClient implements ClientModInitializer {


    public static int insanityTime = 0;
    public static KeyBinding abilityBind;
    public static PlayerEntity target;
    public static PlayerBodyEntity targetBody;

    public static Map<UUID, UUID> SHUFFLED_PLAYER_ENTRIES_CACHE = Maps.newHashMap();


    @Override
    public void onInitializeClient() {
        abilityBind = KeyBindingHelper.registerKeyBinding(new KeyBinding("key." + Noellesroles.MOD_ID + ".ability", InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_G, "category.wathe.keybinds"));


        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            insanityTime++;
            if (insanityTime >= 20*6) {
                insanityTime = 0;
                List<UUID> keys = new ArrayList<UUID>(WatheClient.PLAYER_ENTRIES_CACHE.keySet());
                List<UUID> originalkeys = new ArrayList<UUID>(WatheClient.PLAYER_ENTRIES_CACHE.keySet());
                Collections.shuffle(keys);
                int i = 0;
                for (UUID o : originalkeys) {
                    SHUFFLED_PLAYER_ENTRIES_CACHE.put(o, keys.get(i));
                    i++;
                }
            }
            if (abilityBind.wasPressed()) {
                PacketByteBuf data = PacketByteBufs.create();
                client.execute(() -> {
                    if (MinecraftClient.getInstance().player == null) return;
                    GameWorldComponent gameWorldComponent = (GameWorldComponent) GameWorldComponent.KEY.get(MinecraftClient.getInstance().player.getWorld());

                    if (gameWorldComponent.isRole(MinecraftClient.getInstance().player, Noellesroles.VULTURE)) {
                        if (targetBody == null) return;
                        ClientPlayNetworking.send(new VultureEatC2SPacket(targetBody.getUuid()));
                        return;
                    }

                    if (gameWorldComponent.isRole(MinecraftClient.getInstance().player, Noellesroles.CORONER)) {
                        if (targetBody == null) return;
                        ClientPlayNetworking.send(new CoronerAbilityC2SPacket(targetBody.getUuid()));
                        return;
                    }

                    if (gameWorldComponent.isRole(MinecraftClient.getInstance().player, Noellesroles.VOODOO)) {
                        if (client.crosshairTarget.getType() == HitResult.Type.ENTITY) {
                            Entity entity = ((EntityHitResult) client.crosshairTarget).getEntity();
                            if (entity instanceof PlayerEntity targetPlayer && targetPlayer != MinecraftClient.getInstance().player) {
                                ClientPlayNetworking.send(new VoodooTrackC2SPacket(targetPlayer.getUuid()));
                            }
                        }
                        else {
                            ClientPlayNetworking.send(new VoodooTrackC2SPacket(MinecraftClient.getInstance().player.getUuid()));
                        }
                        return;
                    }
                    ClientPlayNetworking.send(new AbilityC2SPacket());
                });
            }
        });
        EntityRendererRegistry.register(NoellesRolesEntities.ROLE_MINE_ENTITY_ENTITY_TYPE, RoleMineEntityRenderer::new);

        ItemTooltipCallback.EVENT.register(((itemStack, tooltipContext, tooltipType, list) -> {
            WatheItemTooltips.addTooltipForItem(ModItems.DEFENSE_VIAL, itemStack, list);
            WatheItemTooltips.addTooltipForItem(ModItems.ROLE_MINE, itemStack, list);
            WatheItemTooltips.addTooltipForItem(ModItems.DELUSION_VIAL, itemStack, list);
            WatheItemTooltips.addTooltipForItem(ModItems.FAKE_KNIFE, itemStack, list);
            WatheItemTooltips.addTooltipForItem(ModItems.FAKE_REVOLVER, itemStack, list);
            WatheItemTooltips.addTooltipForItem(ModItems.MASTER_KEY, itemStack, list);
            WatheItemTooltips.addTooltipForItem(ModItems.MODIFIER_STEALER, itemStack, list);
            WatheItemTooltips.addTooltipForItem(ModItems.JESTER_VEST, itemStack, list);

            WatheItemTooltips.addCooldownText(ModItems.ROLE_MINE, list, itemStack);
            WatheItemTooltips.addCooldownText(ModItems.FAKE_REVOLVER, list, itemStack);
            WatheItemTooltips.addCooldownText(ModItems.MODIFIER_STEALER, list, itemStack);
            WatheItemTooltips.addCooldownText(ModItems.MASTER_KEY, list, itemStack);
        }));
        ItemExtraModel.registerExtraModel(ModItems.ROLE_MINE);
    }

}
