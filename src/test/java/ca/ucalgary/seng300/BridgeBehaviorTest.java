package ca.ucalgary.seng300;

import javafx.scene.web.WebEngine;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.mockito.ArgumentMatchers.startsWith;
import static org.mockito.Mockito.*;

class BridgeBehaviorTest {

    private WebEngine engine;
    private Bridge bridge;

    @BeforeEach
    void setUp() {
        engine = mock(WebEngine.class);
        bridge = new Bridge(engine);
    }

    @Test
    void setUsername_shouldCallUpdateDashboardUiScript() {
        bridge.setUsername("Ali");

        verify(engine).executeScript("updateDashboardUI('Ali')");
    }

    @Test
    void sendUsernames_shouldCallStartGameScript() {
        bridge.sendUsernames("playerOne", "playerTwo");

        verify(engine).executeScript("startGame('playerOne', 'playerTwo')");
    }

    @Test
    void validateMove_shouldConvertRowAndColumnToBoardIndex() {
        bridge.validateMove("ticTacToe", "state", 1, 2, "p1,p2", "p1");

        verify(engine).executeScript("applyMove(5)");
    }

    @Test
    void validateMove_topLeft_shouldMapToZero() {
        bridge.validateMove("ticTacToe", "state", 0, 0, "p1,p2", "p1");

        verify(engine).executeScript("applyMove(0)");
    }

    @Test
    void validateMove_bottomRight_shouldMapToEight() {
        bridge.validateMove("ticTacToe", "state", 2, 2, "p1,p2", "p1");

        verify(engine).executeScript("applyMove(8)");
    }

    @Test
    void sendLeaderboardData_shouldCallRenderLeaderboardScript() {
        bridge.sendLeaderboardData();

        verify(engine).executeScript(startsWith("renderLeaderboard(["));
    }

    @Test
    void sendUserStats_shouldCallSetUserStatsScript() {
        bridge.sendUserStats();

        verify(engine).executeScript(startsWith("setUserStats({"));
    }

    @Test
    void sendSeasonProgress_shouldCallSetSeasonProgressScript() {
        bridge.sendSeasonProgress();

        verify(engine).executeScript(startsWith("setSeasonProgress({"));
    }
}