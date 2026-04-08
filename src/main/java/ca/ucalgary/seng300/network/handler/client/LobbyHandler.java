package ca.ucalgary.seng300.network.handler.client;

import ca.ucalgary.seng300.platformcore.LobbyID;
import java.util.Objects;
import java.util.function.Consumer;

import ca.ucalgary.seng300.network.message.Payload.Lobby.Res;
import ca.ucalgary.seng300.platformcore.GameType;
import ca.ucalgary.seng300.network.message.Payload.Lobby.Req;

public class LobbyHandler extends ClientHandler<Res>{
    private Consumer<Res.Chat>          onChat;
    private Consumer<Res.Create>        onCreate;
    private Consumer<Res.Join>          onJoin;
    private Consumer<Res.List>          onList;
    private Consumer<Res.Start>         onStart;
    private Consumer<Res.Error>         onError;

    public void setOnChat       (Consumer<Res.Chat> cb)         { this.onChat = cb; }
    public void setOnCreate     (Consumer<Res.Create> cb)       { this.onCreate = cb; }
    public void setOnJoin       (Consumer<Res.Join> cb)         { this.onJoin = cb; }
    public void setOnList       (Consumer<Res.List> cb)         { this.onList = cb; }
    public void setOnStart      (Consumer<Res.Start> cb)        { this.onStart = cb; }
    public void setOnError      (Consumer<Res.Error> cb)        { this.onError = cb; }
    
	@Override
	public void handle(Res serverResponse) {
		switch (serverResponse) {
		    case Res.Chat r         -> onChat.accept(r);
		    case Res.Create r       -> onCreate.accept(r);
		    case Res.Join r         -> onJoin.accept(r);
		    case Res.List r         -> onList.accept(r);
		    case Res.Start r        -> onStart.accept(r);
		    case Res.Error e        -> onError.accept(e);
        }
	}

	public void joinLobby(LobbyID lobbyId, String joinCode) {
        Req.Join req = new Req.Join(lobbyId, joinCode);
        this.sender.accept(req);
    }

    public void createLobby(GameType gameType) {
        Req.Create req = new Req.Create(gameType);
        this.sender.accept(req);
    }

    public void startGame() {
        Req.Start req = new Req.Start();
        this.sender.accept(req);
    }

	@Override
	public void validate() {
	    Objects.requireNonNull(onChat,      "LobbyHandler: onChat not set");
	    Objects.requireNonNull(onCreate,    "LobbyHandler: onCreate not set");
	    Objects.requireNonNull(onJoin,      "LobbyHandler: onJoin not set");
	    Objects.requireNonNull(onList,      "LobbyHandler: onList not set");
	    Objects.requireNonNull(onCreate,    "LobbyHandler: onCreate not set");
	    Objects.requireNonNull(onError,     "LobbyHandler: onError not set");
	}
}


