package net.fyoncle.cloudflared_pv_compat;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import su.plo.voice.api.addon.ClientAddonsLoader;

public final class PvBridgeClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ClientPlayNetworking.registerGlobalReceiver(BridgeNet.ID,
                (client, handler, buf, sender) -> ClientBridge.fromServer(buf.readByteArray()));
        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> ClientBridge.close());

        ClientAddonsLoader.INSTANCE.load(new ClientAddon());
    }
}
