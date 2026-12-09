package net.fyoncle.cloudflared_pv_compat;

import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.SocketException;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fyoncle.cloudflared_pv_compat.relay.ServerRelay;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import su.plo.voice.api.server.PlasmoVoiceServer;
import su.plo.voice.api.server.socket.UdpServer;

/**
 * Server side glue: one loopback relay per bridged player, all pointing at
 * Plasmo's real UDP server.
 */
public final class ServerBridge {
    static volatile PlasmoVoiceServer voice;
    private static final Map<UUID, ServerRelay> RELAYS = new ConcurrentHashMap<>();

    /**
     * Where Plasmo's UDP server is actually bound; wildcard binds are reached via
     * loopback.
     */
    private static InetSocketAddress plasmoTarget() {
        PlasmoVoiceServer v = voice;
        if (v == null)
            return null;
        return v.getUdpServer()
                .flatMap(UdpServer::getRemoteAddress)
                .map(a -> {
                    InetAddress ip = a.getAddress();
                    if (ip == null || ip.isAnyLocalAddress())
                        ip = InetAddress.getLoopbackAddress();
                    return new InetSocketAddress(ip, a.getPort());
                })
                .orElse(null);
    }

    public static void fromPlayer(ServerPlayerEntity player, byte[] data) {
        InetSocketAddress target = plasmoTarget();
        if (target == null)
            return;
        MinecraftServer server = player.getServer();
        UUID id = player.getUuid();
        ServerRelay relay = RELAYS.computeIfAbsent(id, k -> {
            try {
                return new ServerRelay(player.getGameProfile().getName(), bytes -> {
                    // look the player up again each time: the entity object changes on respawn
                    ServerPlayerEntity p = server.getPlayerManager().getPlayer(id);
                    if (p != null)
                        ServerPlayNetworking.send(p, BridgeNet.ID, BridgeNet.wrap(bytes));
                });
            } catch (SocketException e) {
                return null;
            }
        });
        if (relay != null)
            relay.fromPlayer(data, target);
    }

    public static void remove(UUID id) {
        ServerRelay r = RELAYS.remove(id);
        if (r != null)
            r.close();
    }

    public static void closeAll() {
        RELAYS.values().forEach(ServerRelay::close);
        RELAYS.clear();
    }

    private ServerBridge() {
    }
}
