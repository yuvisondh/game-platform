package ca.ucalgary.seng300.network;

import ca.ucalgary.seng300.Config;
import ca.ucalgary.seng300.database.AccountDatabase;
import ca.ucalgary.seng300.database.Database;
import ca.ucalgary.seng300.database.LeaderboardDatabase;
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
import ca.ucalgary.seng300.network.handler.server.ProfileHandler;
import ca.ucalgary.seng300.network.handler.server.GameHandler;
import ca.ucalgary.seng300.network.handler.server.LeaderboardHandler;
import ca.ucalgary.seng300.network.message.ServerRouter;
import ca.ucalgary.seng300.platformcore.LobbyManager;
import ca.ucalgary.seng300.platformcore.Player;
import ca.ucalgary.seng300.network.message.Payload.Request;
import ca.ucalgary.seng300.network.message.Payload.Broadcast;
import ca.ucalgary.seng300.network.message.Payload.Protected;
import ca.ucalgary.seng300.network.message.Payload.Response;

public class Server {
    private final Set<ClientData> clients = ConcurrentHashMap.newKeySet();
    private final static Logger logger = Logging.getLogger("NetworkServer");
    private final ServerRouter router = new ServerRouter();

    private final AccountDatabase accountDatabase           = Database.getInstance(AccountDatabase.class);
    private final LeaderboardDatabase leaderboardDatabase   = Database.getInstance(LeaderboardDatabase.class);
    private final LobbyDatabase lobbyDatabase               = Database.getInstance(LobbyDatabase.class);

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

        accountDatabase.connect();
        lobbyDatabase.connect();
        leaderboardDatabase.connect();

        router.register(new AuthHandler(accountDatabase, leaderboardDatabase));
        router.register(new LobbyHandler(lobbyDatabase));
        router.register(new ErrorHandler());
        router.register(new ProfileHandler(accountDatabase));
        router.register(new GameHandler());
        router.register(new LeaderboardHandler(leaderboardDatabase));
    }
    public void start() throws Exception {
        start(null);
    }

    public void start(Runnable onReady) throws Exception {
        new Thread(this::runDiscovery, "udp-discovery").start();
        runGameServer(onReady);
    }

    public void send(ObjectOutputStream out, Response res) throws IOException {
        out.writeObject(res);
        out.flush();
    }

    private void broadcast(String lobbyId, Response payload, ObjectOutputStream exclude) {
        LobbyManager lobbyManager = Database.getInstance(LobbyDatabase.class).getData();
        for (ClientData client : clients) {
            if (
                client.getOutStream() != exclude &&
                lobbyManager.IsPlayerInLobby(lobbyId, client.getPlayer().getID())
            ) {
                try { send(client.getOutStream(), payload); }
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

    private void runGameServer(Runnable onReady) throws IOException {
        ExecutorService pool = Executors.newCachedThreadPool();

        // Main thread for accepting clients to join network
        try (ServerSocket server = new ServerSocket(Config.GAME_PORT)) {
            logger.info("Game server listening on TCP port: " + Config.GAME_PORT);
            if (onReady != null) {
                onReady.run();
            }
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
        ObjectOutputStream out = null;
        ObjectInputStream in = null;
        try {
            in = new ObjectInputStream(client.getInputStream());
            out = new ObjectOutputStream(client.getOutputStream());
            ClientData clientData = new ClientData(out);
            AuthHandler authHandler = router.getHandler(AuthHandler.class);
            authHandler.setOnLogin((player, token) -> {
                clientData.setPlayer(player);
                clientData.setSessionToken(token);
            });
            clients.add(clientData);

            Object obj;
            while ((obj = in.readObject()) != null) {
                if (!(obj instanceof Request req)){
                    logger.warning("Received invalid payload from client: " + obj.getClass());
                    continue;
                }
                logger.info("Received: " + req);
                if (req instanceof Protected && clientData.getPlayer() == null) {
                    logger.warning("User is not authenticated, rejecting request");
                    send(out, new Response.Error("Authentication required"));
                    continue;
                }
                Response res = router.route(req, clientData);
                logger.info("Responding with: " + res);
                send(out, res);
                if (req instanceof Broadcast<?>) {
                    Player player = clientData.getPlayer();
                    if (player == null) {
                        logger.info("User is not authenticated before broadcasting");
                        continue;
                    }
                    String lobbyId = player.getLobbyId();
                    if (lobbyId == null) {
                        logger.info("User is not in a lobby, cannot broadcast, userID: " + player.getID());
                        continue;
                    }
                    logger.info("Detected broadcast request, forwarding to other clients in the lobby...");

                    @SuppressWarnings("unchecked")
                    Broadcast<Response> b = (Broadcast<Response>) req;
                    broadcast(lobbyId, b.toOthersPayload(res), out);
                }
            }
        } catch (EOFException e) {
            logger.info("Client disconnected: " + client.getInetAddress());
        } catch (Exception e) {
            e.printStackTrace();
        } finally {
            if (out != null) {
                final ObjectOutputStream outFinal = out;
                clients.removeIf(c -> c.getOutStream() == outFinal);
            }
            try { client.close(); } catch (IOException e) {}
        }
    }

    public static void main(String[] args) throws Exception { 
        Server server = new Server();
        server.start();
    }
}
