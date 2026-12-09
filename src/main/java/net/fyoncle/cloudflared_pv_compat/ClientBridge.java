package net.fyoncle.cloudflared_pv_compat;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fyoncle.cloudflared_pv_compat.relay.ClientRelay;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ServerInfo;

public final class ClientBridge {
    private static volatile ClientRelay active;

    /**
     * Bridge only if the server runs this mod, and the mode (or the cloudflared://
     * address) asks for it.
     */
    static boolean shouldBridge(BridgeConfig.Mode mode) {
        if (mode == BridgeConfig.Mode.NEVER)
            return false;
        if (!ClientPlayNetworking.canSend(BridgeNet.ID))
            return false;
        if (mode == BridgeConfig.Mode.ALWAYS)
            return true;
        ServerInfo info = MinecraftClient.getInstance().getCurrentServerEntry();
        return info != null && info.address != null && info.address.startsWith("cloudflared://");
    }

    static ClientRelay open() throws java.net.SocketException {
        close();
        ClientRelay r = new ClientRelay(bytes -> {
            if (ClientPlayNetworking.canSend(BridgeNet.ID))
                ClientPlayNetworking.send(BridgeNet.ID, BridgeNet.wrap(bytes));
        });
        active = r;
        return r;
    }

    public static void fromServer(byte[] data) {
        ClientRelay r = active;
        if (r != null)
            r.fromServer(data);
    }

    public static void close() {
        ClientRelay r = active;
        active = null;
        if (r != null)
            r.close();
    }

    private ClientBridge() {
    }
}
