package ca.ucalgary.seng300.network;

import ca.ucalgary.seng300.Config;
import java.io.*;
import java.net.*;

public class Client {
    private Socket socket;
    private PrintWriter out;

    public InetAddress discoverServer() throws IOException {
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
                System.out.println("Attempting discovery... (" + (i + 1) + "/" + Config.MAX_RETRY_ATTEMPTS + ")");
                // Yells any server out here?
                udp.send(request);
                try {
                    udp.receive(reply);
                    String response = new String(reply.getData(), 0, reply.getLength()).trim();
                    // Is this the server I want
                    if (response.equals(Config.SERVER_REPLY_DISCOVERY)) {
                        System.out.println("Found server at " + reply.getAddress());
                        return reply.getAddress();
                    }
                } catch (SocketTimeoutException e) {
                    System.out.println("No response, retrying...");
                }
            }
            throw new IOException("Invalid discovery response");
        }
    }

    public void connect(InetAddress serverAddr) throws IOException {
        socket = new Socket(serverAddr, Config.GAME_PORT);
        out = new PrintWriter(socket.getOutputStream(), true);
        System.out.println("Connected to server");

        // lets see what server has to say
        new Thread(() -> {
            try {
                BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                String line;
                while ((line = in.readLine()) != null) {
                    System.out.println("Server: " + line);
                }
            } catch (IOException e) {
                System.out.println("Disconnected from server");
            }
        }, "tcp-listener").start();
    }

    public void send(String msg) { out.println(msg); }

    public static void main(String[] args) throws Exception {
        Client client = new Client();
        InetAddress server;

        // Can do 127.0.0.1 for running the same machine
        if (args.length > 0) {
            server = InetAddress.getByName(args[0]);
        } else {
            server = client.discoverServer();
        }
        client.connect(server);

        BufferedReader stdin = new BufferedReader(new InputStreamReader(System.in));
        String line;
        while ((line = stdin.readLine()) != null) {
            client.send(line);
        }
    }
}
