package ca.ucalgary.seng300.platformcore;

import ca.ucalgary.seng300.platformcore.game.*;
import ca.ucalgary.seng300.platformcore.game.connectfour.ConnectFourPiece;
import ca.ucalgary.seng300.platformcore.game.tictactoe.TicTacToePiece;
import ca.ucalgary.seng300.validation.account.records.UserID;

import java.util.ArrayList;
import java.util.Arrays;

public class Bot extends Player{
  private UserID ID;
  private int ELO;
  private LobbyID lobbyID;
  private GameState gameState;
  private Piece piece;

  public Bot(UserID ID) {
    super(ID);
    this.ID = ID;
    this.ELO = 400;
  }

  public GameMove makeMove(GameState state) {
    gameState = state;
    GameType game = state.getGameType();
    piece = state.getPlayerIDToPiece().get(ID);

    return new GameMove(new GridSpace(0, 0));
  }

  private GameMove getMoveEasy() {
    int targetPieces = gameState.getGameType() == GameType.TICTACTOE ? 3 : 4;
    GameMove forcedMove = playForcedMove();
    if (forcedMove != null) {
      return forcedMove;
    }
    ArrayList<GameMove> possibleMoves = getPossibleMoves();
    return possibleMoves.get(Misc.random(0, possibleMoves.size())); //returns random available move
  }

  private GameMove playForcedMove() {
    int targetPieces = gameState.getGameType() == GameType.TICTACTOE ? 3 : 4;
    GameMove winMove = findForcedMove(piece, targetPieces);
    if (winMove != null) {
      return winMove;
    }
    GameMove survivalMove = findForcedMove(piece.opposite(), targetPieces);
    if (survivalMove != null) {
      return survivalMove;
    }
    return null;
  }

  private ArrayList<GameMove> getPossibleMoves() {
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
      possibleMoves.add(new GameMove(new GridSpace(space[0], space[1])));
    }
    return possibleMoves;
  }
  private static ArrayList<Integer[]> openTTTSpaces(Piece[][] board) {
    ArrayList<Integer[]> spaces = new ArrayList<>();
    for (int i = 0; i < board.length; i++) {
      for (int j = 0; j < board[0].length; j++) {
        if (board[i][j] == null) {
          spaces.add(new Integer[]{i, j});
        }
      }
    }
    return spaces;
  }
  private static ArrayList<Integer[]> openC4Spaces(Piece[][] board) {
    ArrayList<Integer[]> spaces = new ArrayList<>();
    for (int col = 0; col < board.length; col++) {
      for (int row = board[0].length-1; row >= 0; row--) {
        if (board[row][col] == null) {
          spaces.add(new Integer[]{row, col});
          break;
        }
      }
    }
    return spaces;
  }
  private GameMove findForcedMove(Piece piece, int target) {
    Piece[][] board = gameState.getGameBoard();
    for (int i = board.length-1; i >= 0; i--) { //starts in bottom left corner, more efficient for C4
      for (int j = 0; j < board[0].length; j++) {
        int[] result = checkCell(new int[]{i,j}, piece, 0, null, true, target-1);
        if (result[2] >= target-1) {
          return new GameMove(new GridSpace(result[0], result[1]));
        }
      }
    }
    return null;
  }

  private int[] checkCell(int[] coord, Piece piece, int line, Direction dir, boolean continuous, int target) {
    Piece[][] board = gameState.getGameBoard();
    if (dir == null) {
      if (board[coord[0]][coord[1]] != piece) {
        return new int[]{0,0,-1};
      }
      ArrayList<Direction> directions = new ArrayList<>(Arrays.asList(Direction.values()));

      for (Direction direction : directions) {
        if (!Misc.inBounds(board, direction.move(coord))) {
          continue;
        }
        int[] result = checkCell(direction.move(coord), piece, 1, direction, continuous, target);
        if (result[2] >= target) {
          return result;
        }
      }
      return new int[]{0,0,-1};
    }
    if (board[coord[0]][coord[1]] == piece) {
      if (Misc.inBounds(board, dir.move(coord))) {
        return checkCell(dir.move(coord), piece, line+1, dir, continuous, target);
      }
      return new int[]{-1,-1,line};
    }
    else if (board[coord[0]][coord[1]] == null) {
      if (continuous && Misc.inBounds(board, dir.move(coord))) {
        return new int[]{coord[0], coord[1], checkCell(dir.move(coord), piece, line, dir, false, target)[2]};
      }
      return new int[]{coord[0],coord[1],line};
    }
    return new int[]{0,0,-1};
  }

  public UserID getID() {
    return ID;
  }
  public void setID(UserID ID) {
    this.ID = ID;
  }

  public LobbyID getLobbyID() {
    return lobbyID;
  }

  public PlayerState getState() {
    return PlayerState.READY_FOR_MATCH;
  }

  public boolean isReadyForMatch() {
    return true;
  }
}
