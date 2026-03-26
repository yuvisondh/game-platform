package ca.ucalgary.seng300.network;

import java.util.concurrent.atomic.AtomicReference;
import java.util.logging.LogManager;
import org.junit.jupiter.api.*;

import ca.ucalgary.seng300.network.handler.client.GameHandler;
import ca.ucalgary.seng300.network.handler.client.LobbyHandler;
import ca.ucalgary.seng300.network.message.Payload;

public class ClientServerTest {
    private static Client client;
    private static Server server;
    private static final AtomicReference<Throwable> threadError = new AtomicReference<>();

    @BeforeAll
    static void setUp() {
        try {
            server = new Server();
            client = new Client("localhost");

            Thread serverThread = new Thread(() -> {
                try {
                    server.start();
                } catch (Exception e) {
                    threadError.set(e);
                }
            });
            serverThread.setDaemon(true);
            serverThread.start();

            Thread clientThread = new Thread(() -> {
                try {
                    // Explicity skip the check
                    // So we can test individually
                    client.connect(true);
                } catch (Exception e) {
                    threadError.set(e);
                }
            });
            clientThread.setDaemon(true);
            clientThread.start();

            Thread.sleep(1000);
        } catch (Exception e) {
            Assertions.fail("Failed to set up client-server test: " + e.getMessage());
        }
    }

    @BeforeEach
    void checkThreadErrors() {
        Throwable error = threadError.getAndSet(null);
        if (error != null) {
            Assertions.fail("Error in server/client thread: " + error.getMessage());
        }
    }

    @Test
    void testClientServerCommunication() {
        try {
            LobbyHandler lobbyHandler = client.router.getHandler(LobbyHandler.class);
            lobbyHandler.setOnError(e -> Assertions.fail("Server responded with error: " + e.message()));
            client.send(new Payload.Lobby.Req.Chat("testLobby", "Hello, Server!"));
        } catch (Exception e) {
            Assertions.fail("Client-server communication failed: " + e.getMessage());
        }
    }

    @Test
    void testMessageSynchronization() {
        try {
            final String lobbyId = "syncTestLobby";
            final String chatMessage = "Hello, Server!";

            
            Client anotherClient = new Client("localhost");
            LobbyHandler lobbyHandlerAnother = anotherClient.router.getHandler(LobbyHandler.class);
            lobbyHandlerAnother.setOnChatSync(chatSync -> {
                Assertions.assertEquals(chatMessage, chatSync.message(), "ChatSync message mismatch");
            });
            anotherClient.connect(true);

            client.send(new Payload.Lobby.Req.Chat(lobbyId, chatMessage));
        } catch (Exception e) {
            Assertions.fail("Message synchronization test failed: " + e.getMessage());
        }
    }
}


