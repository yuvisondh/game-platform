package ca.ucalgary.seng300.platformcore;

public class Game {

    public void gameOver(Lobby lobby) {
        lobby.setState(LobbyState.GAME_OVER);
        for (Player player : lobby.getPlayers()) {
            player.setState(PlayerState.POST_GAME);
            // TODO: Show results to player, rematch or return to dashboard options
        }
    }
}
