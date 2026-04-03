// package ca.ucalgary.seng300.platformcore.game.connect4;
//
// import ca.ucalgary.seng300.platformcore.GameType;
// import ca.ucalgary.seng300.platformcore.game.Game;
// import ca.ucalgary.seng300.platformcore.Player;
// import ca.ucalgary.seng300.platformcore.game.connect4.connect4Piece;
// import ca.ucalgary.seng300.validation.gamevalidation.GameValidation;
// import ca.ucalgary.seng300.validation.gamevalidation.stubs.GameState;
// import ca.ucalgary.seng300.platformcore.game.connect4.State;
//
//
// import java.util.HashMap;
// import java.util.concurrent.SynchronousQueue;
//
// public class connect4Game extends Game {
//     private State state;
//     private Player current;
//     private final HashMap<Integer, connect4Piece> playerPieceMapping = new HashMap<>();
//
//     private final GameValidation validator = new GameValidation();
//     private GameState gameState;
//     private final GameType gameType = GameType.CONNECTFOUR;
//
//     // The channel between network thread and game loop
//     private final SynchronousQueue<String> moveChannel = new SynchronousQueue<>();
//
//     public connect4Game(int rowSize, int colSize, Player p1, Player p2) {
//         super(
//                 rowSize < 1 ? 6 : rowSize,
//                 colSize < 1 ? 7 : colSize,
//                 p1,
//                 p2
//         );
//         clear();
//         state = State.ONGOING;
//         current = p1;
//         playerPieceMapping.put(p1.getID(), connect4Piece.RED);
//         playerPieceMapping.put(p2.getID(), connect4Piece.YELLOW);
//         gameState = new GameState(gameType, new int[]{p1.getID(), p2.getID()}, playerPieceMapping, board); // again should be player IDs
//     }
//
//     public void start() {
//
//         while (state == State.ONGOING) {
//             current = getCurrentPlayer();
//
//             int moveCol = getMove();
//             if (moveCol == -1) {
//                 // interrupted, game was quit mid-wait
//                 break;
//             }
//
//             GridSpace destination = new GridSpace(0, moveCol);
//             GridSpace origin = new GridSpace(0, 0);
//             GameMove move = new GameMove(
//                     current, destination, origin,
//                     playerPieceMapping.get(current.getID())
//             );
//
//             MoveValidationResult mvr = validator.validateMove(gameType, gameState, current.getID(), move);
//             if (!mvr.isValid()) {
//                 handleMoveError(mvr);
//                 continue; // ask for another move, don't switch player
//             }
//
//             // Drop piece to lowest empty row in that column
//             int row = getRowSize() - 1;
//             while (row > 0 && board.getCellPiece(row, moveCol) != connect4Piece.EMPTY) {
//                 row--;
//             }
//             board.updateCell(row, moveCol, playerPieceMapping.get(current.getID()));
//
//             WinValidationResult wvr = validator.validateWin(gameState, playerPieceMapping);
//             if (wvr.hasWinner()) {
//                 finish();
//                 break;
//             }
//
//             switchPlayer();
//         }
//     }
//
//     public void handleMoveError(MoveValidationResult mvr) {
//         // forward errorCode to UI
//     }
//
//     private void clear() {
//         for (int i = 0; i < getRowSize(); i++) {
//             for (int j = 0; j < getColSize(); j++) {
//                 board.updateCell(i,j,connect4Piece.EMPTY);
//             }
//         }
//     }
//
//     public void quit() {
//         //
//     }
//
//     public void finish() {
//         //
//     }
//
//     public int getMove() { // stub, need info from ui
//         //
//     }
//
//     public Player getCurrentPlayer() {
//         return current;
//     }
//
//     private void switchPlayer() {
//         if (current == players[0]) current = players[1];
//         else current = players[0];
//     }
// }
