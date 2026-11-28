package net.fyoncle.cloudflared_pv_compat;

import su.plo.voice.api.addon.AddonLoaderScope;
import su.plo.voice.api.addon.annotation.Addon;
import su.plo.voice.api.client.event.socket.UdpClientConnectEvent;
import su.plo.voice.api.event.EventSubscribe;

@Addon(id = "cloudflared-pv-compat-client", name = "Voice Bridge", version = "0.1.0", authors = {
        "Fyoncle" }, scope = AddonLoaderScope.CLIENT)
public final class ClientAddon {
    // Plasmo auto-registers @EventSubscribe methods of the addon object.
    @EventSubscribe
    public void onUdpClientConnect(UdpClientConnectEvent event) {
        if (BridgeConfig.mode() == BridgeConfig.Mode.NEVER)
            return;
        event.setClient(new BridgedUdpClient(event.getClient(), BridgeConfig.mode()));
    }
}
