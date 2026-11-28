package net.fyoncle.cloudflared_pv_compat.relay;

import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.SocketException;
import java.util.function.Consumer;

/**
 * Server side, one per bridged player.
 * Loopback UDP socket: looks like a normal remote client to Plasmo's UDP
 * server.
 * Datagrams from the player (via Minecraft connection) go out of this socket to
 * Plasmo;
 * Plasmo's replies come back in and are handed to {@code toPlayer}.
 */
public final class ServerRelay implements AutoCloseable {
    static final int MAX_DATAGRAM = 8192;

    private final DatagramSocket socket;
    private final Consumer<byte[]> toPlayer;
    private final Thread reader;

    public ServerRelay(String name, Consumer<byte[]> toPlayer) throws SocketException {
        this.socket = new DatagramSocket(0, InetAddress.getLoopbackAddress());
        this.toPlayer = toPlayer;
        this.reader = new Thread(this::readLoop, "cflared-pv-compat-server-" + name);
        this.reader.setDaemon(true);
        this.reader.start();
    }

    public void fromPlayer(byte[] data, InetSocketAddress plasmoUdp) {
        if (data.length == 0 || data.length > MAX_DATAGRAM)
            return;
        try {
            socket.send(new DatagramPacket(data, data.length, plasmoUdp));
        } catch (IOException ignored) {
            // socket closed or target unreachable; voice is lossy by nature
        }
    }

    private void readLoop() {
        byte[] buf = new byte[MAX_DATAGRAM];
        DatagramPacket p = new DatagramPacket(buf, buf.length);
        while (!socket.isClosed()) {
            try {
                p.setLength(buf.length);
                socket.receive(p);
                byte[] copy = new byte[p.getLength()];
                System.arraycopy(buf, 0, copy, 0, copy.length);
                toPlayer.accept(copy);
            } catch (IOException e) {
                if (socket.isClosed())
                    return;
            } catch (RuntimeException ignored) {
            }
        }
    }

    @Override
    public void close() {
        socket.close();
    }
}
