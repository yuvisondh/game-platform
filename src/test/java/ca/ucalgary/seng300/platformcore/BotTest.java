package ca.ucalgary.seng300.platformcore;

import ca.ucalgary.seng300.platformcore.game.GameMove;
import ca.ucalgary.seng300.platformcore.game.GameState;
import ca.ucalgary.seng300.platformcore.game.GridSpace;
import ca.ucalgary.seng300.platformcore.game.Piece;
import ca.ucalgary.seng300.platformcore.game.connectfour.ConnectFourPiece;
import ca.ucalgary.seng300.platformcore.game.tictactoe.TicTacToePiece;
import ca.ucalgary.seng300.validation.account.records.UserID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.HashMap;

import static ca.ucalgary.seng300.platformcore.game.tictactoe.TicTacToePiece.X;
import static ca.ucalgary.seng300.platformcore.game.tictactoe.TicTacToePiece.O;
import static ca.ucalgary.seng300.platformcore.game.connectfour.ConnectFourPiece.RED;
import static ca.ucalgary.seng300.platformcore.game.connectfour.ConnectFourPiece.YELLOW;


import static org.junit.jupiter.api.Assertions.*;


class BotTest {
  Bot bot = new Bot(new UserID("Bot"));

  GameState createGameState(GameType gameType, Piece[][] board) {
    Piece piece;
    if (gameType == GameType.TICTACTOE) {
      piece = X;
    }
    else {
      piece = RED;
    }
    HashMap<UserID, Piece> pieceMap = new HashMap<>();
    pieceMap.put(bot.getID(), piece);
    return new GameState(gameType, new UserID[]{new UserID(bot.getID().toString())}, pieceMap, board);
  }

  @BeforeEach
  void updateBot() {
    bot = new Bot(new UserID("Bot"));
  }

  @Test
  void testDetectWinningTTTMoveVertical() {
    Piece[][] board = {
            {null, null, O},
            {null, X,    null},
            {O,    X,    null}
    };
    GameState state = createGameState(GameType.TICTACTOE, board);
    bot.updateGameState(state);

    GameMove expected = new GameMove(new GridSpace(0,1), X);
    GameMove actual = bot.findForcedMove(bot.getPiece(), 3);
    assertEquals(expected, actual);
  }

  @Test
  void testDetectWinningTTTMoveHorizontal() {
    Piece[][] board = {
            {null, null, O},
            {X,    null, X},
            {null, O,    null}
    };
    GameState state = createGameState(GameType.TICTACTOE, board);
    bot.updateGameState(state);

    GameMove expected = new GameMove(new GridSpace(1,1), X);
    GameMove actual = bot.findForcedMove(bot.getPiece(), 3);
    assertEquals(expected, actual);
  }

  @Test
  void testDetectWinningTTTMoveLDiag() {
    Piece[][] board = {
            {X,    null, O},
            {null, null, O},
            {null, null, X}
    };
    GameState state = createGameState(GameType.TICTACTOE, board);
    bot.updateGameState(state);

    GameMove expected = new GameMove(new GridSpace(1,1), X);
    GameMove actual = bot.findForcedMove(bot.getPiece(), 3);
    assertEquals(expected, actual);
  }

  @Test
  void testDetectWinningTTTMoveRDiag() {
    Piece[][] board = {
            {null, null, X},
            {O,    X,    null},
            {null, O,    null}
    };
    GameState state = createGameState(GameType.TICTACTOE, board);
    bot.updateGameState(state);

    GameMove expected = new GameMove(new GridSpace(2,0), X);
    GameMove actual = bot.findForcedMove(bot.getPiece(), 3);
    assertEquals(expected, actual);
  }

  @Test
  void testDetectSurvivalTTTMoveVertical() {
    Piece[][] board = {
            {X,    null, O},
            {null, null, O},
            {X, null, null}
    };
    GameState state = createGameState(GameType.TICTACTOE, board);
    bot.updateGameState(state);

    GameMove expected = new GameMove(new GridSpace(2, 2), X);
    GameMove actual = bot.findForcedMove(bot.getPiece().opposite(), 3);
    assertEquals(expected, actual);
  }

  @Test
  void testDetectSurvivalTTTMoveHorizontal() {
    Piece[][] board = {
            {O,    null, O},
            {null, null, X},
            {X, null, null}
    };
    GameState state = createGameState(GameType.TICTACTOE, board);
    bot.updateGameState(state);

    GameMove expected = new GameMove(new GridSpace(0, 1), X);
    GameMove actual = bot.findForcedMove(bot.getPiece().opposite(), 3);
    assertEquals(expected, actual);
  }

  @Test
  void testDetectSurvivalTTTMoveLDiag() {
    Piece[][] board = {
            {null, null, null},
            {null, O,    null},
            {X,    X,    O}
    };
    GameState state = createGameState(GameType.TICTACTOE, board);
    bot.updateGameState(state);

    GameMove expected = new GameMove(new GridSpace(0, 0), X);
    GameMove actual = bot.findForcedMove(bot.getPiece().opposite(), 3);
    assertEquals(expected, actual);
  }

  @Test
  void testDetectSurvivalTTTMoveRDiag() {
    Piece[][] board = {
            {X,    null, O},
            {null, null, X},
            {O,    null, null}
    };
    GameState state = createGameState(GameType.TICTACTOE, board);
    bot.updateGameState(state);

    GameMove expected = new GameMove(new GridSpace(1, 1), X);
    GameMove actual = bot.findForcedMove(bot.getPiece().opposite(), 3);
    assertEquals(expected, actual);
  }

  @Test
  void testRandomTTTMoveValid() {
    for (int i = 0; i < 1000; i++) { //tests randomness repeatedly
      Piece[][] board = {
              {O,    null, null},
              {null, null, X},
              {X,    O,    null}
      };
      GameState state = createGameState(GameType.TICTACTOE, board);

      GameMove move = bot.makeMove(state);
      GridSpace space = move.getPos();

      assertNull(board[space.row][space.column]);
    }
  }
}