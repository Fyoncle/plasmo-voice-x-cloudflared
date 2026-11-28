package net.fyoncle.cloudflared_pv_compat;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import su.plo.voice.api.addon.ServerAddonsLoader;

public final class PvBridgeMod implements ModInitializer {

    public static final String MOD_ID = "cloudflared_pv_compat";

    @Override
    public void onInitialize() {
        BridgeConfig.load();

        PayloadTypeRegistry.playC2S().register(BridgePayload.ID, BridgePayload.CODEC);
        PayloadTypeRegistry.playS2C().register(BridgePayload.ID, BridgePayload.CODEC);

        ServerPlayNetworking.registerGlobalReceiver(BridgePayload.ID,
                (payload, ctx) -> ServerBridge.fromPlayer(ctx.player(), payload.data()));
        ServerPlayConnectionEvents.DISCONNECT.register(
                (handler, server) -> ServerBridge.remove(handler.getPlayer().getUuid()));
        ServerLifecycleEvents.SERVER_STOPPING.register(server -> ServerBridge.closeAll());

        ServerAddonsLoader.INSTANCE.load(new ServerAddon());
    }
}
