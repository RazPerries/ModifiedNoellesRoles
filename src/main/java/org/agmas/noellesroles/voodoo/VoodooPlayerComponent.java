package org.agmas.noellesroles.voodoo;

import dev.doctor4t.wathe.game.GameFunctions;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import org.agmas.noellesroles.AbilityPlayerComponent;
import org.agmas.noellesroles.NoellesRolesConstants;
import org.agmas.noellesroles.Noellesroles;
import org.jetbrains.annotations.NotNull;
import org.ladysnake.cca.api.v3.component.ComponentKey;
import org.ladysnake.cca.api.v3.component.ComponentRegistry;
import org.ladysnake.cca.api.v3.component.sync.AutoSyncedComponent;
import org.ladysnake.cca.api.v3.component.tick.ServerTickingComponent;

import java.util.UUID;

public class VoodooPlayerComponent implements AutoSyncedComponent, ServerTickingComponent {
    public static final ComponentKey<VoodooPlayerComponent> KEY = ComponentRegistry.getOrCreate(Identifier.of(Noellesroles.MOD_ID, "voodoo"), VoodooPlayerComponent.class);
    private final PlayerEntity player;
    public UUID target;

    public int glowTicks = -1;

    public void reset() {
        this.target = this.player.getUuid();
        this.glowTicks = -1;
        this.sync();
    }

    public void serverTick() {
        if (this.glowTicks > 0 && this.hasTarget()) {
            --this.glowTicks;
            if (!GameFunctions.isPlayerAliveAndSurvival(this.player.getWorld().getPlayerByUuid(target))) {
                AbilityPlayerComponent abilityPlayerComponent = AbilityPlayerComponent.KEY.get(player);
                abilityPlayerComponent.cooldown = NoellesRolesConstants.Voodoo_AbilityUsedCooldown;
                abilityPlayerComponent.sync();
                this.glowTicks = 0;
                this.player.sendMessage(Text.literal("The connection to the tracked player has severed.").withColor(Noellesroles.VOODOO.color()), true);
            }
        }
        if (this.glowTicks == 0) {
            this.glowTicks = -1;
            this.target = this.player.getUuid();
        }
        this.sync();
    }

    public VoodooPlayerComponent(PlayerEntity player) {
        this.player = player;
    }

    public void sync() {
        KEY.sync(this.player);
    }

    public void setGlow(int glowTicks) {
        this.glowTicks = glowTicks;
        this.sync();
    }

    public void setTarget(UUID target) {
        this.target = target;
        this.sync();
    }

    public void abilityFail() {
        this.target = this.player.getUuid();
        this.sync();
    }

    public boolean hasTarget() {
        return !this.target.equals(this.player.getUuid());
    }

    public void writeToNbt(@NotNull NbtCompound tag, RegistryWrapper.WrapperLookup registryLookup) {
        tag.putInt("glowTicks", this.glowTicks);
        if (target == null) target = player.getUuid();
        tag.putUuid("target", this.target);
    }

    public void readFromNbt(@NotNull NbtCompound tag, RegistryWrapper.WrapperLookup registryLookup) {
        this.glowTicks = tag.contains("glowTicks") ? tag.getInt("glowTicks") : 0;
        this.target = tag.contains("target") ? tag.getUuid("target") : player.getUuid();
    }
}