package org.agmas.noellesroles.packet;

import net.minecraft.network.PacketByteBuf;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;
import org.agmas.noellesroles.Noellesroles;

import java.util.UUID;

public record CoronerAbilityC2SPacket(UUID playerBody) implements CustomPayload {
    public static final Identifier CORONER_PAYLOAD_ID = Identifier.of(Noellesroles.MOD_ID, "coroner");
    public static final Id<CoronerAbilityC2SPacket> ID = new Id<>(CORONER_PAYLOAD_ID);
    public static final PacketCodec<RegistryByteBuf, CoronerAbilityC2SPacket> CODEC;

    public CoronerAbilityC2SPacket(UUID playerBody) {
        this.playerBody = playerBody;
    }

    public Id<? extends CustomPayload> getId() {
        return ID;
    }

    public void write(PacketByteBuf buf) {
        buf.writeUuid(this.playerBody);
    }

    public static CoronerAbilityC2SPacket read(PacketByteBuf buf) {
        return new CoronerAbilityC2SPacket(buf.readUuid());
    }


    public UUID playerBody() {
        return this.playerBody;
    }


    static {
        CODEC = PacketCodec.of(CoronerAbilityC2SPacket::write, CoronerAbilityC2SPacket::read);
    }
}