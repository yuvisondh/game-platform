package ca.ucalgary.seng300.platformcore;

import ca.ucalgary.seng300.platformcore.game.*;
import ca.ucalgary.seng300.platformcore.game.connectfour.ConnectFourPiece;
import ca.ucalgary.seng300.platformcore.game.tictactoe.TicTacToePiece;
import ca.ucalgary.seng300.validation.account.records.UserID;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Objects;

public class Bot extends Player {
  private UserID ID;
  private GameState gameState;
  private GameType gameType;
  private Piece piece;
  private GamePossibilityNode possibilityTree;
  private int difficulty;

  public Bot(UserID ID) {
    super(ID);
    this.ID = ID;
  }

  /**
   * chooses game move based on current game state
   * @param state state of the game
   * @return move the bot chooses
   */
  public GameMove makeMove(GameState state) {
    updateGameState(state, true);
    piece = state.getPlayerIDToPiece().get(ID);

    return possibilityTree.getBestMove();
  }

  public void setDifficulty(int difficulty) {
    this.difficulty = difficulty;
  }

  public void updateGameState(GameState state, boolean botTurn) {
    gameState = state;
    gameType = gameState.getGameType();
    piece = state.getPlayerIDToPiece().get(ID);
    if (possibilityTree == null) {
      setPossibilityTree();
    }
    GamePossibilityNode newTree = possibilityTree.getChild(state);
    Player human = new Player(getOpponentID(state));
    Player player = botTurn ? this : human;
    Player opponent = botTurn ? human : this;

    possibilityTree = Objects.requireNonNullElseGet(newTree, () -> new GamePossibilityNode(gameState, null, player, opponent, -1));
  }

  private UserID getOpponentID(GameState state) {
    for (UserID ID : state.getPlayerIDs()) {
      if (!ID.equals(this.ID)) {
        return ID;
      }
    }
    return null;
  }

  private GameMove getMoveEasy() { //plays random move unless move is required to win or prevent losing
    GameMove forcedMove = playForcedMove();
    if (forcedMove != null) {
      return forcedMove;
    }
    ArrayList<GameMove> possibleMoves = getPossibleMoves(gameState, piece);
    return possibleMoves.get(Misc.random(0, possibleMoves.size())); //returns random available move
  }

  private GameMove playForcedMove() {
    int targetPieces = gameState.getGameType() == GameType.TICTACTOE ? 3 : 4;
    GameMove winMove = findForcedMove(gameState.getGameBoard(), piece, targetPieces); //finds move that wins game
    if (winMove != null) { //game winning move found
      return winMove;
    }
    return findForcedMove(gameState.getGameBoard(), piece.opposite(), targetPieces); //returns move needed to block opponent win, null if none exists
  }
  public static ArrayList<GameMove> getPossibleMoves(GameState gameState, Piece piece) {
    Piece[][] gameBoard = gameState.getGameBoard();
    GameType game = gameState.getGameType();
    ArrayList<Integer[]> openSpaces;
    if (game == GameType.TICTACTOE) {
      openSpaces = openTTTSpaces(gameBoard);
    }
    else {
      openSpaces = openC4Spaces(gameBoard);
    }
    ArrayList<GameMove> possibleMoves = new ArrayList<>();
    for (Integer[] space : openSpaces) {
      possibleMoves.add(new GameMove(new GridSpace(space[0], space[1]), piece));
    }
    return possibleMoves;
  }
  private static ArrayList<Integer[]> openTTTSpaces(Piece[][] board) {
    ArrayList<Integer[]> spaces = new ArrayList<>();
    for (int i = 0; i < board.length; i++) {
      for (int j = 0; j < board[0].length; j++) {
        if (board[i][j] == null) { //empty space found, available move
          spaces.add(new Integer[]{i, j});
        }
      }
    }
    return spaces;
  }
  private static ArrayList<Integer[]> openC4Spaces(Piece[][] board) {
    ArrayList<Integer[]> spaces = new ArrayList<>();
    for (int col = 0; col < board.length; col++) {
      for (int row = board[0].length-1; row >= 0; row--) { //starts from bottom of column until empty space is found, only lowest space of each column is available due to gravity
        if (board[row][col] == null) { //empty space found
          spaces.add(new Integer[]{row, col});
          break;
        }
      }
    }
    return spaces;
  }
  public static GameMove findForcedMove(Piece[][] board, Piece checkPiece, int target) {
    for (int i = board.length-1; i >= 0; i--) { //starts in bottom left corner, more efficient for C4
      for (int j = 0; j < board[0].length; j++) {
        //checks each grid space for forced moves to complete line or block opponent's line
        int[] result = checkCell(board, new int[]{i,j}, checkPiece, 0, null, true, target-1);
        if (result[2] >= target-1) { //forced move found
          if (target == 3 || validGravity(board, new int[]{result[0],result[1]})) {
            return new GameMove(new GridSpace(result[0], result[1]));
          }
        }
      }
    }
    return null; //no forced moves
  }

  /**
   * recursively finds empty square at the end of lines of a certain piece of target length from start square
   * @param coord current coordinate
   * @param piece piece being checked
   * @param line length of line of adjacent pieces
   * @param dir direction the line is going
   * @param continuous true if no empty spaces encountered yet
   * @param target target length of line (2 for Tic-tac-toe, 3 for connect four)
   * @return coordinate of square found
   */
  public static int[] checkCell(Piece[][] board, int[] coord, Piece piece, int line, Direction dir, boolean continuous, int target) {
    if (dir == null) {
      if (board[coord[0]][coord[1]] != piece) {
        return new int[]{0,0,-1};
      }
      ArrayList<Direction> directions = new ArrayList<>(Arrays.asList(Direction.values()));

      for (Direction direction : directions) {
        if (!Misc.inBounds(board, direction.move(coord))) {
          continue;
        }
        int[] result = checkCell(board, direction.move(coord), piece, 1, direction, continuous, target);
        if (result[2] >= target) {
          return result;
        }
      }
      return new int[]{0,0,-1};
    }
    if (board[coord[0]][coord[1]] == piece) {
      if (Misc.inBounds(board, dir.move(coord))) {
        return checkCell(board, dir.move(coord), piece, line+1, dir, continuous, target);
      }
      if (continuous) {
        return new int[]{0, 0,-1};
      }
      return new int[]{-1,-1,line+1};
    }
    else if (board[coord[0]][coord[1]] == null) {
      if (continuous && Misc.inBounds(board, dir.move(coord))) {
        if (line < target) { //target length not found, check if more on other side of empty space
          return new int[]{coord[0], coord[1], checkCell(board, dir.move(coord), piece, line, dir, false, target)[2]};
        }
        return new int[]{coord[0], coord[1], line}; //target space found
      }
      if (continuous) {
        return new int[]{coord[0], coord[1], line};
      }
      return new int[]{0, 0, -1};
    }
    if (continuous) {
      return new int[]{0,0,-1};
    }
    return new int[]{0,0,line};
  }

  public static boolean validGravity(Piece[][] board, int[] coord) {
    if (coord[0] == 5) {
      return true;
    }
    return board[coord[0]+1][coord[1]] != null;
  }

  private void setPossibilityTree() {
    Player human = new Player(getOpponentID(gameState));
    possibilityTree = new GamePossibilityNode(gameState, null, this, human, -1);
  }

  public GamePossibilityNode getPossibilityTree() {
    return possibilityTree;
  }

  public UserID getID() {
    return ID;
  }
  public void setID(UserID ID) {
    this.ID = ID;
  }

  public boolean isReadyForMatch() {
    return true;
  }

  public void setPiece(Piece piece) {
    this.piece = piece;
  }
  public Piece getPiece() {
    return piece;
  }
}
