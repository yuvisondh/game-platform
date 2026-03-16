package ca.ucalgary.seng300.network;

import ca.ucalgary.seng300.Config;
import java.io.*;
import java.net.*;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.Enumeration;

public class Server {
    private final Set<PrintWriter> clients = ConcurrentHashMap.newKeySet();

    public void start() throws Exception {
        new Thread(this::runDiscovery, "udp-discovery").start();
        runGameServer();
    }

    private void runDiscovery() {
        // Listen if anyone yells at me then imma yell back im here
        try (DatagramSocket socket = new DatagramSocket(Config.DISCOVERY_PORT)) {
            socket.setBroadcast(true);
            byte[] buf = new byte[256];
            System.out.println("UDP Discovery listening on port: " + Config.DISCOVERY_PORT);

            while (true) {
                DatagramPacket packet = new DatagramPacket(buf, buf.length);
                socket.receive(packet);

                String msg = new String(packet.getData(), 0, packet.getLength()).trim();
                if (msg.equals(Config.CLIENT_DISCOVERY_MESSAGE)) {
                    byte[] reply = Config.SERVER_REPLY_DISCOVERY.getBytes();
                    socket.send(new DatagramPacket(reply, reply.length, packet.getAddress(), packet.getPort()));
                    System.out.println("Discovery reply -> " + packet.getAddress());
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
            System.out.println("Game server listening on TCP " + Config.GAME_PORT);
            while (true) {
                Socket client = server.accept();
                System.out.println("Client connected: " + client.getInetAddress());
                pool.execute(() -> handleClient(client));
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
                System.out.println(client.getInetAddress() + ": " + line);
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
            System.out.println("Client disconnected: " + client.getInetAddress());
        }
    }

    private void broadcast(String msg, PrintWriter sender) {
        for (PrintWriter client : clients) {
            if (client != sender) {
                client.println(msg);
            }
        }
    }

    private String getServerPublicIP() throws IOException {
        try (final DatagramSocket socket = new DatagramSocket()) {
            socket.connect(InetAddress.getByName("8.8.8.8"), Config.DISCOVERY_PORT);
            return socket.getLocalAddress().getHostAddress();
        } catch (Exception e) {
            return "";
        }
    }

    public static void main(String[] args) throws Exception { 
        Server server = new Server();
        String ip = server.getServerPublicIP();
        if (!ip.isEmpty()) {
            System.out.println("Server public IP: " + ip);
        } else {
            System.out.println("Running in discover mode");
        }
        server.start();
    }
}
