package ca.ucalgary.seng300.game;

public interface GameService {
    MoveResult makeMove(int gameId, String playerId, int column);
    QuitResult quitGame(int gameId, String playerId);
}