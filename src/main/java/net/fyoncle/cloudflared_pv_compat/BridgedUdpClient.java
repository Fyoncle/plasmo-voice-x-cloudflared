package net.fyoncle.cloudflared_pv_compat;

import java.net.InetSocketAddress;
import java.util.Optional;
import java.util.UUID;

import org.jetbrains.annotations.NotNull;

import net.fyoncle.cloudflared_pv_compat.relay.ClientRelay;
import su.plo.voice.api.client.event.socket.UdpClientClosedEvent;
import su.plo.voice.api.client.socket.UdpClient;
import su.plo.voice.proto.packets.Packet;

/**
 * Decorator around Plasmo's default netty UdpClient. Everything is delegated;
 * only connect() changes: when bridging, Plasmo's client is pointed at a local
 * loopback relay.
 */
public final class BridgedUdpClient implements UdpClient {
    private final UdpClient delegate;
    private final BridgeConfig.Mode mode;

    public BridgedUdpClient(UdpClient delegate, BridgeConfig.Mode mode) {
        this.delegate = delegate;
        this.mode = mode;
    }

    @Override
    public void connect(@NotNull String ip, int port) {
        if (!ClientBridge.shouldBridge(mode)) {
            delegate.connect(ip, port);
            return;
        }
        try {
            ClientRelay relay = ClientBridge.open();
            delegate.connect("127.0.0.1", relay.port());
        } catch (java.net.SocketException e) {
            delegate.connect(ip, port); // relay failed, fall back to plain UDP
        }
    }

    @Override
    public void close(@NotNull UdpClientClosedEvent.Reason reason) {
        ClientBridge.close();
        delegate.close(reason);
    }

    @Override
    public void sendPacket(Packet<?> packet) {
        delegate.sendPacket(packet);
    }

    @Override
    public @NotNull UUID getSecret() {
        return delegate.getSecret();
    }

    @Override
    public Optional<InetSocketAddress> getRemoteAddress() {
        return delegate.getRemoteAddress();
    }

    @Override
    public boolean isClosed() {
        return delegate.isClosed();
    }

    @Override
    public boolean isConnected() {
        return delegate.isConnected();
    }

    @Override
    public boolean isTimedOut() {
        return delegate.isTimedOut();
    }

    @Override
    public long getKeepAlive() {
        return delegate.getKeepAlive();
    }
}
