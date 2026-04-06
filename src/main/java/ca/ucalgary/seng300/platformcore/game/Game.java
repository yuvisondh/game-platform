package ca.ucalgary.seng300.platformcore.game;

import ca.ucalgary.seng300.platformcore.GameType;
import ca.ucalgary.seng300.platformcore.Lobby;
import ca.ucalgary.seng300.platformcore.LobbyState;
import ca.ucalgary.seng300.platformcore.Player;
import ca.ucalgary.seng300.platformcore.PlayerState;

public abstract class Game {
    private GameType gameType;
    private final int ROW_SIZE;
    private final int COL_SIZE;
    protected Board board;
    protected final Player[] players;

    protected Game(GameType gameType, int rowSize, int colSize, Player p1, Player p2) {
        this.gameType = gameType;
        ROW_SIZE = rowSize;
        COL_SIZE = colSize;
        players = new Player[]{p1, p2};
        this.board = new Board(rowSize, colSize);
    }

    public int getColSize() {
        return COL_SIZE;
    }

    public int getRowSize() {
        return ROW_SIZE;
    }

    public abstract MoveResult makeMove(GameMove move, Player player);

    public abstract Player getNextPlayer();

    public void gameOver(Lobby lobby) {
        lobby.setState(LobbyState.GAME_OVER);
        for (Player player : lobby.getPlayers()) {
            player.setState(PlayerState.POST_GAME);
            // TODO: Show results to player, rematch or return to dashboard options
        }
    }
}
