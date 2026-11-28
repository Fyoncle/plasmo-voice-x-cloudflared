package net.fyoncle.cloudflared_pv_compat;

import su.plo.voice.api.addon.AddonInitializer;
import su.plo.voice.api.addon.AddonLoaderScope;
import su.plo.voice.api.addon.InjectPlasmoVoice;
import su.plo.voice.api.addon.annotation.Addon;
import su.plo.voice.api.server.PlasmoVoiceServer;

@Addon(id = "cloudflared-pv-compat", name = "Voice Bridge", version = "0.1.0", authors = {
        "Fyoncle" }, scope = AddonLoaderScope.SERVER)
public final class ServerAddon implements AddonInitializer {
    @InjectPlasmoVoice
    private PlasmoVoiceServer voiceServer;

    @Override
    public void onAddonInitialize() {
        ServerBridge.voice = voiceServer;
    }

    @Override
    public void onAddonShutdown() {
        ServerBridge.voice = null;
        ServerBridge.closeAll();
    }
}
