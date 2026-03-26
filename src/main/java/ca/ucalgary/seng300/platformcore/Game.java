package ca.ucalgary.seng300.platformcore;

import java.util.ArrayList;

public class Game {

    private ArrayList<Player> players;
    private GameType gameType;

    public Game(ArrayList<Player> players, GameType game) {
        this.players = new ArrayList<>(players);
        this.gameType = game;
    }

    public void gameOver(Lobby lobby) {
        lobby.setState(LobbyState.GAME_OVER);
        for (Player player : lobby.getPlayers()) {
            player.setState(PlayerState.POST_GAME);
            // TODO: Show results to player, rematch or return to dashboard options
        }
    }
}
