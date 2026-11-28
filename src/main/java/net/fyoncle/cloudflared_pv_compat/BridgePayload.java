package net.fyoncle.cloudflared_pv_compat;

import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

/**
 * One raw Plasmo UDP datagram, carried inside the Minecraft connection (both
 * directions).
 */
public record BridgePayload(byte[] data) implements CustomPayload {
    public static final Id<BridgePayload> ID = new Id<>(Identifier.of("cloudflared_pv_compat", "udp"));
    public static final PacketCodec<RegistryByteBuf, BridgePayload> CODEC = PacketCodec.of(
            (payload, buf) -> buf.writeByteArray(payload.data),
            buf -> new BridgePayload(buf.readByteArray()));

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
