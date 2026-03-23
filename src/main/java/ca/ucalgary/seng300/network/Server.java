package ca.ucalgary.seng300.network;

import ca.ucalgary.seng300.Config;
import ca.ucalgary.seng300.database.AccountDatabase;
import ca.ucalgary.seng300.database.Database;
import ca.ucalgary.seng300.database.LobbyDatabase;

import java.io.*;
import java.net.*;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.logging.Logger;

import ca.ucalgary.seng300.logger.Logging;
import ca.ucalgary.seng300.network.handler.server.AuthHandler;
import ca.ucalgary.seng300.network.handler.server.ErrorHandler;
import ca.ucalgary.seng300.network.handler.server.LobbyHandler;
import ca.ucalgary.seng300.network.message.MessageRouter;
import ca.ucalgary.seng300.network.message.Payload.Request;
import ca.ucalgary.seng300.network.message.Payload.Broadcast;
import ca.ucalgary.seng300.network.message.Payload.Response;

public class Server {
    private final Set<ObjectOutputStream> clients = ConcurrentHashMap.newKeySet();
    private final static Logger logger = Logging.getLogger("NetworkServer");
    private final MessageRouter router = new MessageRouter();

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

        AccountDatabase accountDatabase = Database.getInstance(AccountDatabase.class);
        LobbyDatabase lobbyDatabase = Database.getInstance(LobbyDatabase.class);

        router.register(new AuthHandler(accountDatabase));
        router.register(new LobbyHandler(lobbyDatabase));
        router.register(new ErrorHandler());
    }

    public void start() throws Exception {
        new Thread(this::runDiscovery, "udp-discovery").start();
        runGameServer();
    }

    public void send(ObjectOutputStream out, Response res) throws IOException {
        out.writeObject(res);
        out.flush();
    }

    private void broadcast(String lobbyId, Response payload, ObjectOutputStream exclude) {
        for (ObjectOutputStream client : clients) {
            if (client != exclude) {
                try { send(client, payload); }
                catch (IOException e) { logger.warning("Failed to broadcast to a client"); }
            }
        }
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
        try (
            ObjectOutputStream out = new ObjectOutputStream(client.getOutputStream());
            ObjectInputStream in = new ObjectInputStream(client.getInputStream())
        ) {
            clients.add(out);
            Object obj;
            while ((obj = in.readObject()) != null) {
                if (!(obj instanceof Request req)){
                    logger.warning("Received invalid payload from client: " + obj.getClass());
                    continue;
                }
                logger.info("Received: " + req);
                Response res = router.route(req);
                send(out, res);
                if (req instanceof Broadcast) {
                    logger.info("Detected broadcast request, forwarding to other clients in the lobby...");
                    Broadcast b = (Broadcast) req;
                    broadcast(b.lobbyId(), b.toOthersPayload(), out);
                }
            }
        } catch (EOFException e) {
            logger.info("Client disconnected: " + client.getInetAddress());
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void main(String[] args) throws Exception { 
        Server server = new Server();
        server.start();
    }
}
