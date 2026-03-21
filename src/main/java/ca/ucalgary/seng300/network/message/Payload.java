package ca.ucalgary.seng300.network.message;

import java.io.Serializable;

public sealed interface Payload extends Serializable permits
    Payload.Auth, Payload.Lobby, Payload.Game,
    Payload.Request, Payload.Response
{
    non-sealed interface Request extends Payload {}
    interface Broadcast extends Request {
        String lobbyId();
        Response toOthersPayload();
    }

    non-sealed interface Response extends Payload {}
    
    sealed interface Auth extends Payload permits Auth.Req, Auth.Res {

        sealed interface Req extends Auth, Request permits
            Auth.Req.Login, Auth.Req.Logout, Auth.Req.Signup
        {
            record Login(String username, String password) implements Req {}
            record Logout(String token) implements Req {}
            record Signup(String username, String password) implements Req {}
        }

        sealed interface Res extends Auth, Response permits
            Auth.Res.Login, Auth.Res.Logout, Auth.Res.Signup
        {
            record Login(String token) implements Res {}
            record Logout() implements Res {}
            record Signup() implements Res {}
        }
    }

    sealed interface Lobby extends Payload permits Lobby.Req, Lobby.Res {

        sealed interface Req extends Lobby, Request permits
            Lobby.Req.Join, Lobby.Req.List
        {
            record Join(String lobbyId) implements Req {}
            record List() implements Req {}
        }

        sealed interface Res extends Lobby, Response permits
            Lobby.Res.Join, Lobby.Res.List
        {
            record Join() implements Res {}
            record List(String[] lobbyIds) implements Res {}
        }
    }

    sealed interface Game extends Payload permits Game.Req, Game.Res {
        sealed interface Req extends Game, Request permits
            Game.Req.Move
        {
            record Move(String lobbyId, String move) implements Req, Broadcast {
                @Override
                public Response toOthersPayload() {
                    return new Res.MoveSync(move);
                }
            }
        }

        sealed interface Res extends Game, Response permits
            Game.Res.Move, Game.Res.MoveSync
        {
            record Move() implements Res {}
            record MoveSync(String move) implements Res {}
        }
    }

    record Error(String message) implements Request, Response {}
}
