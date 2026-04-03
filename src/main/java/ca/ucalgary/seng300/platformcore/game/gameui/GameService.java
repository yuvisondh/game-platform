package ca.ucalgary.seng300.platformcore.game.gameui;

public interface GameService {
    MoveResult makeMove(int gameId, String playerId, int column);
    QuitResult quitGame(int gameId, String playerId);
}