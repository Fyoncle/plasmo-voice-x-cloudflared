package net.fyoncle.cloudflared_pv_compat;

import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.minecraft.network.PacketByteBuf;
import net.minecraft.util.Identifier;

/** Channel id + buffer helper. 1.20.1 has no CustomPayload, raw buffers only. */
public final class BridgeNet {
    public static final Identifier ID = new Identifier("cloudflared_pv_compat", "udp");

    public static PacketByteBuf wrap(byte[] data) {
        PacketByteBuf buf = PacketByteBufs.create();
        buf.writeByteArray(data);
        return buf;
    }

    private BridgeNet() {
    }
}
