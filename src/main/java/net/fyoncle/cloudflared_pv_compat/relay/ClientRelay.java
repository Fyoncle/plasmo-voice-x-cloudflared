package net.fyoncle.cloudflared_pv_compat.relay;

import java.io.IOException;
import java.net.DatagramPacket;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.net.SocketAddress;
import java.net.SocketException;
import java.util.function.Consumer;

/**
 * Client side. Plasmo's own UDP client is pointed at this loopback socket
 * instead of the server.
 * Whatever Plasmo sends is handed to {@code toServer} (Minecraft connection);
 * whatever arrives from the server is sent back to Plasmo's socket.
 */
public final class ClientRelay implements AutoCloseable {
    private final DatagramSocket socket;
    private final Consumer<byte[]> toServer;
    private final Thread reader;
    private volatile SocketAddress plasmoPeer;

    public ClientRelay(Consumer<byte[]> toServer) throws SocketException {
        this.socket = new DatagramSocket(0, InetAddress.getLoopbackAddress());
        this.toServer = toServer;
        this.reader = new Thread(this::readLoop, "cflared-pv-compat-client");
        this.reader.setDaemon(true);
        this.reader.start();
    }

    public int port() {
        return socket.getLocalPort();
    }

    public void fromServer(byte[] data) {
        SocketAddress peer = plasmoPeer;
        if (peer == null || data.length == 0 || data.length > ServerRelay.MAX_DATAGRAM)
            return;
        try {
            socket.send(new DatagramPacket(data, data.length, peer));
        } catch (IOException ignored) {
        }
    }

    private void readLoop() {
        byte[] buf = new byte[ServerRelay.MAX_DATAGRAM];
        DatagramPacket p = new DatagramPacket(buf, buf.length);
        while (!socket.isClosed()) {
            try {
                p.setLength(buf.length);
                socket.receive(p);
                plasmoPeer = p.getSocketAddress();
                byte[] copy = new byte[p.getLength()];
                System.arraycopy(buf, 0, copy, 0, copy.length);
                toServer.accept(copy);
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
