package ca.ucalgary.seng300.network;

import ca.ucalgary.seng300.Config;
import java.io.*;
import java.net.*;
import java.util.concurrent.atomic.AtomicReference;
import java.util.logging.Logger;

import ca.ucalgary.seng300.logger.Logging;

public class Client {
    private Socket socket;
    private PrintWriter out;
    private final static Logger logger = Logging.getLogger("NetworkClient");

    public InetAddress discoverServerBroadcast() throws IOException {
        // We need to find the server ip
        try (DatagramSocket udp = new DatagramSocket()) {
            udp.setBroadcast(true);
            udp.setSoTimeout(3000);

            byte[] msg = Config.CLIENT_DISCOVERY_MESSAGE.getBytes();
            DatagramPacket request =
                new DatagramPacket(msg, msg.length, InetAddress.getByName("255.255.255.255"), Config.DISCOVERY_PORT);

            byte[] buf = new byte[256];
            DatagramPacket reply = new DatagramPacket(buf, buf.length);

            for (int i = 0; i < Config.MAX_RETRY_ATTEMPTS; i++) {
                logger.info("Attempting discovery... (" + (i + 1) + "/" + Config.MAX_RETRY_ATTEMPTS + ")");
                // Yells any server out here?
                udp.send(request);
                try {
                    udp.receive(reply);
                    String response = new String(reply.getData(), 0, reply.getLength()).trim();
                    // Is this the server I want
                    if (response.equals(Config.SERVER_REPLY_DISCOVERY)) {
                        logger.info("Received discovery reply from " + reply.getAddress());
                        return reply.getAddress();
                    }
                } catch (SocketTimeoutException e) {
                    logger.warning("No discovery response, retrying...");
                }
            }
            throw new IOException("Invalid discovery response");
        }
    }

    public InetAddress discoverServerSubnetScan() throws IOException {
        try (DatagramSocket udp = new DatagramSocket()) {
            udp.setSoTimeout(5000);

            AtomicReference<InetAddress> found = new AtomicReference<>(null);

            // Listen if anyone tried to reply back
            Thread listener = new Thread(() -> {
                byte[] buf = new byte[256];
                try {
                    while (found.get() == null) {
                        DatagramPacket reply = new DatagramPacket(buf, buf.length);
                        udp.receive(reply);
                        String resp = new String(reply.getData(), 0, reply.getLength()).trim();
                        if (resp.equals(Config.SERVER_REPLY_DISCOVERY)) {
                            found.set(reply.getAddress());
                        }
                    }
                } catch (SocketTimeoutException | SocketException ignored) {
                } catch (IOException e) {
                    e.printStackTrace();
                    return;
                }
            }, "udp-discovery-listener-subnet");

            listener.setDaemon(true);
            listener.start();

            // Brute force scan the subnet for any servers (pls dont ban me)
            String[] localIP = Util.getLocalIP().split("\\.");
            byte[] msg = Config.CLIENT_DISCOVERY_MESSAGE.getBytes();
            for (int c = 0; c < 256 && found.get() == null; c++) {
                logger.info("Scanning subnet... (" + c + "/255)");
                for (int d = 1; d < 255 && found.get() == null; d++) {
                    String A = localIP[0];
                    String B = localIP[1];
                    String target = String.format("%s.%s.%d.%d", A, B, c, d);
                    InetAddress addr = InetAddress.getByName(target);
                    udp.send(new DatagramPacket(msg, msg.length, addr, Config.DISCOVERY_PORT));
                }
                // Relax
                Thread.sleep(10);
            }

            listener.join(5000);

            if (found.get() != null) return found.get();
            throw new IOException("Server not found");

        } catch (InterruptedException e) {
            throw new IOException("Discovery interrupted", e);
        }
    }

    public void connect(InetAddress serverAddr) throws IOException {
        socket = new Socket(serverAddr, Config.GAME_PORT);
        out = new PrintWriter(socket.getOutputStream(), true);
        logger.info("Connected to server at " + serverAddr);

        // lets see what server has to say
        new Thread(() -> {
            try {
                BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                String line;
                while ((line = in.readLine()) != null) {
                    logger.info("Server: " + line);
                }
            } catch (IOException e) {
                logger.warning("Disconnected from server");
            }
        }, "tcp-listener").start();
    }

    public void send(String msg) { out.println(msg); }

    public static void main(String[] args) throws Exception {
        Client client = new Client();
        InetAddress server;

        // Can do 127.0.0.1 or localhost for running the same machine
        if (args.length > 0) {
            server = InetAddress.getByName(args[0]);
        } else {
            server = client.discoverServerSubnetScan();
        }
        client.connect(server);

        BufferedReader stdin = new BufferedReader(new InputStreamReader(System.in));
        String line;
        while ((line = stdin.readLine()) != null) {
            client.send(line);
        }
    }
}
