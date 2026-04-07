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

  public Bot(UserID ID) {
    super(ID);
    this.ID = ID;
    this.ELO = 400;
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

  private static ArrayList<GameMove> getPossibleMoves(Board board, Player player, GameType game) {
    Piece piece;
    if (game == GameType.TICTACTOE) {
      piece = TicTacToePiece.O;
    }
    else {
      piece = ConnectFourPiece.RED;
    }
    ArrayList<Integer[]> openSpaces;
    if (game == GameType.TICTACTOE) {
      openSpaces = openTTTSpaces(board);
    }
    else {
      openSpaces = openC4Spaces(board);
    }
    ArrayList<GameMove> possibleMoves = new ArrayList<>();
    for (Integer[] space : openSpaces) {
      possibleMoves.add(new GameMove(new GridSpace(space[0], space[1])));
    }
    return possibleMoves;
  }
  private static ArrayList<Integer[]> openTTTSpaces(Board board) {
    ArrayList<Integer[]> spaces = new ArrayList<>();
    for (int i = 0; i < board.getRowSize(); i++) {
      for (int j = 0; j < board.getColSize(); j++) {
        if (board.getCellPiece(i,j) == null) {
          spaces.add(new Integer[]{i, j});
        }
      }
    }
    return spaces;
  }
  private static ArrayList<Integer[]> openC4Spaces(Board board) {
    ArrayList<Integer[]> spaces = new ArrayList<>();
    for (int col = 0; col < board.getColSize(); col++) {
      for (int row = board.getRowSize()-1; row >= 0; row--) {
        if (board.getCellPiece(row, col) == null) {
          spaces.add(new Integer[]{row, col});
          break;
        }
      }
    }
    return spaces;
  }
  private static int[] findForcedMove(Board board, Piece piece, int target) {
    for (int i = board.getRowSize()-1; i >= 0; i--) { //starts in bottom left corner, more efficient for C4
      for (int j = 0; j < board.getColSize(); j++) {
        int[] result = checkCell(board, new int[]{i,j}, piece, 0, null, true, target-1);
        if (result[2] >= target-1) {
          return new int[]{result[0], result[1]};
        }
      }
    }
    return new int[]{-1, -1};
  }

  private static int[] checkCell(Board board, int[] coord, Piece piece, int line, Direction dir, boolean continuous, int target) {
    if (dir == null) {
      if (board.getCellPiece(coord[0], coord[1]) != piece) {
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
    if (board.getCellPiece(coord[0], coord[1]) == piece) {
      if (Misc.inBounds(board, dir.move(coord))) {
        return checkCell(board, dir.move(coord), piece, line+1, dir, continuous, target);
      }
      return new int[]{-1,-1,line};
    }
    else if (board.getCellPiece(coord[0], coord[1]) == null) {
      if (continuous && Misc.inBounds(board, dir.move(coord))) {
        return new int[]{coord[0], coord[1], checkCell(board, dir.move(coord), piece, line, dir, false, target)[2]};
      }
      return new int[]{coord[0],coord[1],line};
    }
    return new int[]{0,0,-1};
  }
}
