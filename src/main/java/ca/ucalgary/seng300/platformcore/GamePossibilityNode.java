package ca.ucalgary.seng300.platformcore;

import ca.ucalgary.seng300.platformcore.game.GameMove;
import ca.ucalgary.seng300.platformcore.game.Piece;

import java.util.ArrayList;

public class GamePossibilityNode {
  private Piece[][] board;
  private double playerEval;
  private double opponentEval;
  private ArrayList<GamePossibilityNode> children;

  public GamePossibilityNode(Piece[][] board, GameMove move) {
    this.board = board;
    if (move != null) {
      board[move.getPos().row][move.getPos().column] = move.getServerAssignedPiece();
    }
  }
}
