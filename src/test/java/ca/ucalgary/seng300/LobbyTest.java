package ca.ucalgary.seng300;

import javafx.application.Platform;
import javafx.scene.web.WebEngine;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

public class LobbyTest {
    private lobbyBridge bridge;
    private WebEngine engine;

    @BeforeAll
    static void initJFX() {
        try {
            Platform.startup(() -> {});
        } catch (IllegalStateException e) {
            System.err.println("Failed to start JFX");
        }
    }

    @BeforeEach
    void setUp() {
        engine = mock(WebEngine.class);
        bridge = new lobbyBridge(engine);
    }

    @Test
    void testNavigationActions() {
        // This tests if the switch statement logic functions
        assertDoesNotThrow(() -> {
            bridge.handleNavigation("DASHBOARD");
            bridge.handleNavigation("LOBBY");
        });
    }

    @Test
    void testSetUsername() {
        String testUser = "LUCKI";
        bridge.setUsername(testUser);

        verify(engine).executeScript("updateDashboardUI('LUCKI')");
    }

    @Test
    void testHandleNavigation_UnknownAction() {
        bridge.handleNavigation("HOME");
        verify(engine, never()).load(anyString());
    }

    @Test
    void testSendLobbyData_callsRenderLobbies() {
        assertDoesNotThrow(() -> bridge.sendLobbyData());
        verify(engine).executeScript(startsWith("renderLobbies(["));
    }

    @Test
    void testJoinLobby_doesNotThrow() {
        assertDoesNotThrow(() -> bridge.joinLobby("lobby-123"));
    }
}