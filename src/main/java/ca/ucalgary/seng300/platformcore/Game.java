package ca.ucalgary.seng300.platformcore;

public class Game {

    public void gameOver(Lobby lobby) {
        lobby.setState(LobbyState.GAME_OVER);
        for (Player player : lobby.getPlayers()) {
            player.setState(PlayerState.POST_GAME);
            // Show results to player
        }
    }
}
