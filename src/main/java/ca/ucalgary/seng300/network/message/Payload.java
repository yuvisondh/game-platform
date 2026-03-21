package ca.ucalgary.seng300.network.message;

import java.io.Serializable;

public sealed interface Payload extends Serializable permits
    Payload.Auth, Payload.Lobby, Payload.Error
{
    sealed interface Auth extends Payload permits Auth.Req, Auth.Res {

        sealed interface Req extends Auth permits
            Auth.Req.Login, Auth.Req.Logout, Auth.Req.Signup
        {
            record Login(String username, String password) implements Req {}
            record Logout(String token) implements Req {}
            record Signup(String username, String password) implements Req {}
        }

        sealed interface Res extends Auth permits
            Auth.Res.Login, Auth.Res.Logout, Auth.Res.Signup
        {
            record Login(String token) implements Res {}
            record Logout() implements Res {}
            record Signup() implements Res {}
        }
    }

    sealed interface Lobby extends Payload permits Lobby.Req, Lobby.Res {

        sealed interface Req extends Lobby permits
            Lobby.Req.Join, Lobby.Req.List
        {
            record Join(String lobbyId) implements Req {}
            record List() implements Req {}
        }

        sealed interface Res extends Lobby permits
            Lobby.Res.Join, Lobby.Res.List
        {
            record Join() implements Res {}
            record List(String[] lobbyIds) implements Res {}
        }
    }

    record Error(String message) implements Payload {}
}
