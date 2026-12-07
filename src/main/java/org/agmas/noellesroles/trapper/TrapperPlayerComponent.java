package org.agmas.noellesroles.trapper;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.registry.RegistryWrapper;
import net.minecraft.util.Identifier;
import org.agmas.noellesroles.Noellesroles;
import org.jetbrains.annotations.NotNull;
import org.ladysnake.cca.api.v3.component.ComponentKey;
import org.ladysnake.cca.api.v3.component.ComponentRegistry;
import org.ladysnake.cca.api.v3.component.sync.AutoSyncedComponent;
import org.ladysnake.cca.api.v3.component.tick.ServerTickingComponent;

import java.util.UUID;

public class TrapperPlayerComponent implements AutoSyncedComponent, ServerTickingComponent {
    public static final ComponentKey<TrapperPlayerComponent> KEY = ComponentRegistry.getOrCreate(Identifier.of(Noellesroles.MOD_ID, "trapper"), TrapperPlayerComponent.class);
    private final PlayerEntity player;
    public UUID trackedPlayer;
    public int glowTicks;

    public void reset() {
        this.trackedPlayer = this.player.getUuid();
        this.glowTicks = 0;
        this.sync();
    }

    public void serverTick() {
        if (this.glowTicks > 0) {
            this.glowTicks--;
            this.sync();
        }
    }

    public void setGlowTicks(int ticks) {
        this.glowTicks = ticks;
        this.sync();
    }

    public void setTrackedPlayer(UUID player) {
        this.trackedPlayer = player;
        this.sync();
    }

    public int getGlowTicks() {
        return this.glowTicks;
    }

    public UUID getTrackedPlayer() {
        return this.trackedPlayer;
    }

    public TrapperPlayerComponent(PlayerEntity player) {
        this.player = player;
    }

    public void sync() {
        KEY.sync(this.player);
    }

    public void writeToNbt(@NotNull NbtCompound tag, RegistryWrapper.WrapperLookup registryLookup) {
        tag.putInt("glowTicks", this.glowTicks);
        if (trackedPlayer == null) trackedPlayer = player.getUuid();
        tag.putUuid("trackedPlayer", this.trackedPlayer);
    }

    public void readFromNbt(@NotNull NbtCompound tag, RegistryWrapper.WrapperLookup registryLookup) {
        this.glowTicks = tag.contains("glowTicks") ? tag.getInt("glowTicks") : 0;
        this.trackedPlayer = tag.contains("trackedPlayer") ? tag.getUuid("trackedPlayer") : player.getUuid();
    }
}
