package ca.ucalgary.seng300.network.handler.server;

import ca.ucalgary.seng300.network.message.Payload.Game.Res;
import ca.ucalgary.seng300.network.message.Payload.Game.Req;
import ca.ucalgary.seng300.network.message.Payload.Error;
import ca.ucalgary.seng300.network.message.Payload.Compound;
import ca.ucalgary.seng300.platformcore.LobbyRoom;
import ca.ucalgary.seng300.platformcore.Bot;
import ca.ucalgary.seng300.platformcore.GameType;
import ca.ucalgary.seng300.platformcore.LobbyManager;
import ca.ucalgary.seng300.platformcore.LobbyState;
import ca.ucalgary.seng300.platformcore.Player;
import ca.ucalgary.seng300.platformcore.PlayerState;
import ca.ucalgary.seng300.platformcore.game.GameAbstract;
import ca.ucalgary.seng300.platformcore.game.GameMove;
import ca.ucalgary.seng300.platformcore.game.MoveResult;
import ca.ucalgary.seng300.platformcore.game.connectfour.ConnectFourMove;
import ca.ucalgary.seng300.platformcore.game.connectfour.ConnectFourPiece;
import ca.ucalgary.seng300.platformcore.game.tictactoe.TicTacToeMove;
import ca.ucalgary.seng300.database.LobbyDatabase;
import ca.ucalgary.seng300.network.ClientData;

public class GameHandler extends ServerHandler<Req, Res> {
    private final LobbyDatabase lobbyDatabase;

    public GameHandler(LobbyDatabase lobbyDatabase) {
        this.lobbyDatabase = lobbyDatabase;
    }
    
    @Override
    public Res handle(Req req, ClientData clientData) {
        return switch (req) {
            case Req.State r    -> handleState(r, clientData);
            case Req.Move r     -> handleMove(r, clientData);
            case Req.Chat r     -> chatMessageHandler(r, clientData);
        };
    }

    private Res chatMessageHandler(Req.Chat chat, ClientData clientData) {
        Player player = clientData.getPlayer();
        if (player == null) {
            return new Error("Player not found.");
        }
        return new Res.Chat(player.getID(), chat.message());
    }

    public Res handleMove(Req.Move req, ClientData clientData) {
        Player player = clientData.getPlayer();
        LobbyManager manager = lobbyDatabase.getData();
        LobbyRoom lobby = manager.getLobby(player.getLobbyId());
        GameAbstract<?> lobbyGame = lobby.getGame();
        
        if (lobbyGame == null) {
            return new Error("Game has not started yet");
        }
        MoveResult result = lobbyGame.makeMove(req.move(), player);
        if (!result.isAccepted()){
            return new Error("Invalid move");
        }
        Player nextPlayer = lobbyGame.getNextPlayer();

        if (result.hasWinner() || result.isDraw()) {
            lobby.setState(LobbyState.GAME_OVER);
            for (Player p : lobby.getPlayers()) {
                p.setState(PlayerState.POST_GAME);
            }
        }

        lobbyDatabase.save();

        GameMove moveToSend = req.move();
        switch (lobbyGame.getGameType()) {
            case TICTACTOE      -> moveToSend = new TicTacToeMove(req.move().getPos());
            case CONNECTFOUR    -> {
                moveToSend = new ConnectFourMove(req.move().getPos(), (ConnectFourPiece) req.move().getServerAssignedPiece());
            }
        }

        Res.Move moveResult = new Res.Move(
            player.getID(),
            moveToSend,
            nextPlayer.getID(),
            result
        );


        Res.Move botRes = null;
        if (nextPlayer.isBot()) {
            GameMove botMove = ((Bot)nextPlayer).makeMove(lobbyGame.getGameState());
            MoveResult botResult = lobbyGame.makeMove(botMove, nextPlayer);
            if (botResult.isAccepted()) {
                botRes = new Res.Move(
                    nextPlayer.getID(),
                    botMove,
                    lobbyGame.getNextPlayer().getID(),
                    botResult
                );
            }
        }
        if (botRes != null) {
            return new Compound(new Res[] { moveResult, botRes });
        }
        return moveResult;
    }

    public Res handleState(Req.State req, ClientData clientData) {
        Player player = clientData.getPlayer();
        LobbyManager manager = lobbyDatabase.getData();
        LobbyRoom lobby = manager.getLobby(player.getLobbyId());
        GameAbstract<?> lobbyGame = lobby.getGame();

        if (lobbyGame == null) {
            return new Error("Game has not started yet");
        }

        return new Res.State(lobbyGame);
    }
}
