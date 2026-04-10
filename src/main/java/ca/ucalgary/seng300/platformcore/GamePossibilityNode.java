package ca.ucalgary.seng300.platformcore;

import ca.ucalgary.seng300.platformcore.game.GameMove;
import ca.ucalgary.seng300.platformcore.game.GameState;
import ca.ucalgary.seng300.platformcore.game.Piece;
import ca.ucalgary.seng300.validation.gamevalidation.GameValidation;
import ca.ucalgary.seng300.validation.gamevalidation.results.WinValidationResult;

import java.util.ArrayList;
import java.util.Scanner;

public class GamePossibilityNode {
  private final GameState gameState;
  private final GameType gameType;
  private final Player player;
  private final Player opponent;
  private final ArrayList<GamePossibilityNode> children;
  private final GameMove move;
  private final int depth;
  private GamePossibilityNode bestChild;

  public GamePossibilityNode(GameState gameState, GameMove move, Player player, Player opponent, int depth) {
    this.gameState = gameState;
    gameType = gameState.getGameType();
    this.move = move;
    if (move != null) {
      gameState.getGameBoard()[move.getPos().row][move.getPos().column] = move.getServerAssignedPiece();
    }
    this.player = player;
    this.opponent = opponent;
    children = new ArrayList<>();
    this.depth = depth;
    bestChild = null;
    if (depth != 0) {
      createChildren();
    }
    evaluate();
  }

  public void createChildren() {
    GameValidation validation = new GameValidation();
    if (validation.validateWin(gameState, gameState.getPlayerIDToPiece()).hasWinner()) {
      return;
    }
    GameMove forcedMove = Bot.findForcedMove(gameState.getGameBoard(), getPlayerPiece(player), gameState.getGameType() == GameType.TICTACTOE ? 3 : 4);
    if (forcedMove != null) {
      forcedMove.setServerAssignedPiece(getPlayerPiece(player));
      children.add(new GamePossibilityNode(gameState, forcedMove, opponent, player, depth-1));
      return;
    }
    ArrayList<GameMove> possibleMoves = Bot.getPossibleMoves(gameState, getPlayerPiece(player));
    for (GameMove move : possibleMoves) {
      children.add(new GamePossibilityNode(new GameState(gameState), move, opponent, player, depth-1));
    }
  }

  public GamePossibilityNode getChild(GameState state) {
    for (GamePossibilityNode child : children) {
      if (child.gameState.equals(state)) {
        return child;
      }
    }
    return null;
  }

  public int evaluate() {
    if (children.isEmpty()) {
      return getTerminalScore();
    }

    int bestScore = player instanceof Bot ? Integer.MIN_VALUE : Integer.MAX_VALUE;
    GamePossibilityNode bestChild = null;

    for (GamePossibilityNode child : children) {
      int score = child.evaluate();
      if (player instanceof Bot) {
        if (score > bestScore) {
          bestScore = score;
          bestChild = child;
        }
      }
      else {
        if (score < bestScore) {
          bestScore = score;
          bestChild = child;
        }
      }
    }
    this.bestChild = bestChild;
    return bestScore;
  }

  public int getTerminalScore() {
    GameValidation validation = new GameValidation();
    WinValidationResult result = validation.validateWin(gameState, gameState.getPlayerIDToPiece());
    Player bot = player instanceof Bot ? player : opponent;

    if (result.hasWinner()) {
      if (result.getWinnerID().equals(bot.getID())) { //bot won
        return 10000;
      }
      else { //human won
        return -10000;
      }
    }
    else if (validation.isBoardFull(gameState.getGameBoard())) {
      return 0; //draw
    }
    if (gameType == GameType.CONNECTFOUR) {
      return BotWeightDetection.C4_advancedPlayerScore(gameState, getPlayerPiece(getBot(player, opponent)));
    }
    return BotWeightDetection.TTT_calculatePlayerScore(gameState, getPlayerPiece(getBot(player, opponent)));
  }

  public GameMove getBestMove() {
    return bestChild.move;
  }

  private Piece getPlayerPiece(Player player) {
    return gameState.getPlayerIDToPiece().get(player.getID());
  }

  private Player getBot(Player player1, Player player2) {
    return player1 instanceof Bot ? player1 : player2;
  }
}
