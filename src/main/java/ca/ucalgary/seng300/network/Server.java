package ca.ucalgary.seng300.network;

import ca.ucalgary.seng300.Config;
import java.io.*;
import java.net.*;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.logging.Logger;

import ca.ucalgary.seng300.logger.Logging;
import ca.ucalgary.seng300.network.handler.AuthHandler;
import ca.ucalgary.seng300.network.handler.ErrorHandler;
import ca.ucalgary.seng300.network.handler.LobbyHandler;
import ca.ucalgary.seng300.network.message.MessageRouter;
import ca.ucalgary.seng300.network.message.Payload.Request;
import ca.ucalgary.seng300.network.message.Payload.Response;

public class Server {
    private final Set<PrintWriter> clients = ConcurrentHashMap.newKeySet();
    private final static Logger logger = Logging.getLogger("NetworkServer");
    private final static MessageRouter router = new MessageRouter();

    public Server() {
        try {
            String ip = Util.getLocalIP();
            if (!ip.isEmpty()) {
                logger.info("Server public IP: " + ip);
            } else {
                logger.warning("Could not determine server IP address");
            }
        } catch (IOException e) {
            logger.warning("Error determining server IP address: " + e.getMessage());
        }

        router.register(new AuthHandler());
        router.register(new LobbyHandler());
        router.register(new ErrorHandler());
    }

    public Response processMessage(Request payload) {
        return router.route(payload);
    }

    public void start() throws Exception {
        new Thread(this::runDiscovery, "udp-discovery").start();
        runGameServer();
    }

    private void runDiscovery() {
        // Listen if anyone yells at me then imma yell back im here
        try (DatagramSocket socket = new DatagramSocket(Config.DISCOVERY_PORT)) {
            socket.setBroadcast(true);
            byte[] buf = new byte[256];
            logger.info("UDP Discovery listening on port: " + Config.DISCOVERY_PORT);

            while (true) {
                DatagramPacket packet = new DatagramPacket(buf, buf.length);
                socket.receive(packet);

                String msg = new String(packet.getData(), 0, packet.getLength()).trim();
                if (msg.equals(Config.CLIENT_DISCOVERY_MESSAGE)) {
                    byte[] reply = Config.SERVER_REPLY_DISCOVERY.getBytes();
                    socket.send(new DatagramPacket(reply, reply.length, packet.getAddress(), packet.getPort()));
                    logger.info("Received discovery from " + packet.getAddress() + ", replied with server info");
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void runGameServer() throws IOException {
        ExecutorService pool = Executors.newCachedThreadPool();

        // Main thread for accepting clients to join network
        try (ServerSocket server = new ServerSocket(Config.GAME_PORT)) {
            logger.info("Game server listening on TCP port: " + Config.GAME_PORT);
            while (true) {
                Socket client = server.accept();
                logger.info("Client connected: " + client.getInetAddress());
                pool.execute(() -> {
                    Thread.currentThread().setName("client-" + client.getInetAddress());
                    handleClient(client);
                });
            }
        }
    }

    private void handleClient(Socket client) {
        PrintWriter out = null;
        try {
            BufferedReader in = new BufferedReader(new InputStreamReader(client.getInputStream()));
            out = new PrintWriter(client.getOutputStream(), true);
            clients.add(out);

            // Tell the rest people what that guy just said
            String line;
            while ((line = in.readLine()) != null) {
                logger.info("Received from " + client.getInetAddress() + ": " + line);
                broadcast(line, out);
            }
        } catch (IOException e) {
            e.printStackTrace();
        } finally {
            if (out != null)
                clients.remove(out);
            try {
                client.close();
            } catch (IOException e) {
            }
            logger.info("Client disconnected: " + client.getInetAddress());
        }
    }

    private void broadcast(String msg, PrintWriter sender) {
        for (PrintWriter client : clients) {
            if (client != sender) {
                client.println(msg);
            }
        }
    }

    public static void main(String[] args) throws Exception { 
        Server server = new Server();
        server.start();
    }
}
