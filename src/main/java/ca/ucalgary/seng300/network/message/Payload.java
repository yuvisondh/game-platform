package ca.ucalgary.seng300.network.message;

import java.io.Serializable;
import java.util.ArrayList;

import ca.ucalgary.seng300.platformcore.GameType;
import ca.ucalgary.seng300.platformcore.LeaderboardExport;
import ca.ucalgary.seng300.platformcore.LobbyJoinResponse;
import ca.ucalgary.seng300.platformcore.PlayerStats;
import ca.ucalgary.seng300.validation.account.records.UserID;
import ca.ucalgary.seng300.validation.account.stubs.SessionToken;
import ca.ucalgary.seng300.validation.account.stubs.UserProfile;
import ca.ucalgary.seng300.platformcore.game.GameMove;
import ca.ucalgary.seng300.platformcore.game.MoveResult;

/**
 * An interface for all payloads sent between client and server.
 * Organized into nested interfaces for different categories of messages.
 *
 * Payload types are categorized into Auth, Lobby, Game
 * Each category has its own nested Request and Response interfaces (use the interface of payload.request and payload.response for type safety)
 * There's an extra broadcast interface for requests that should be forwarded to other clients in the same lobby (e.g. game moves)
 */
public sealed interface Payload extends Serializable permits
    Payload.Auth, Payload.Lobby, Payload.Game,
    Payload.Request, Payload.Response, Payload.Profile,
    Payload.Leaderboard
{
    non-sealed interface Request extends Payload {}
    interface Broadcast<R extends Response> extends Request {
        Response toOthersPayload(R serverResponse);
    }
    interface Protected extends Request {}
    interface Sync extends Response {}

    non-sealed interface Response extends Payload {}
    

    /*
     * Auth payloads for login/logout/signup
    */
    sealed interface Auth extends Payload permits Auth.Req, Auth.Res {

        sealed interface Req extends Auth, Request permits
            Auth.Req.Login, Auth.Req.Logout, 
            Auth.Req.Signup, Auth.Req.LoginToken
        {
            record Login(String username, String password) implements Req {}
            record Logout(String token) implements Req {}
            record Signup(String username, String password) implements Req {}
            record LoginToken(SessionToken token) implements Req {}
        }

        sealed interface Res extends Auth, Response permits
            Auth.Res.Login, Auth.Res.Logout, Auth.Res.LoginToken,
            Auth.Res.Signup, Error
        {
            record Login(SessionToken token) implements Res {}
            record Logout() implements Res {}
            record Signup() implements Res {}
            record LoginToken() implements Res {}
        }
    }


    /*
     * Lobby payloads for creating/joining/listing game lobbies
    */
    sealed interface Lobby extends Payload permits Lobby.Req, Lobby.Res {

        sealed interface Req extends Lobby, Protected permits
            Lobby.Req.Join,     Lobby.Req.List, 
            Lobby.Req.Create,   Lobby.Req.Chat
        {
            record Create(GameType gameType) implements Req {}
            record Join(String lobbyId, GameType gameType, String joinCode) implements Req {}
            record List() implements Req {}
            record Chat(String message) implements Req, Broadcast<Res.Chat> {
                @Override
                public Response toOthersPayload(Res.Chat serverResponse) {
                    return new Res.ChatSync(message);
                }
            }
        }

        sealed interface Res extends Lobby, Response permits
            Lobby.Res.Join,     Lobby.Res.List, 
            Lobby.Res.Create,   Lobby.Res.ChatSync, Lobby.Res.Chat,
            Error
        {
            record Create(String lobbyId, String joinCode) implements Res {}
            record Join(LobbyJoinResponse joinRes) implements Res {}
            record List(String[] lobbyIds) implements Res {}
            record Chat() implements Res {}
            record ChatSync(String message) implements Res, Sync {}
        }
    }

    /*
     * Game payloads for handling game moves, states, and validation
    */
    sealed interface Game extends Payload permits Game.Req, Game.Res {
        sealed interface Req extends Game, Protected permits
            Game.Req.Move
        {
            record Move(GameMove move) implements Req, Broadcast<Res.Move> {
                @Override
                public Response toOthersPayload(Res.Move serverResponse) {
                    return new Res.MoveSync(
                        move, 
                        serverResponse.newCurrentPlayer(),
                        serverResponse.result()
                    );
                }
            }
        }

        sealed interface Res extends Game, Response permits
            Game.Res.Move, Game.Res.MoveSync, Error
        {
            record Move(UserID newCurrentPlayer, MoveResult result) implements Res {}
            record MoveSync(GameMove move, UserID newCurrentPlayer, MoveResult result) implements Res, Sync {}
        }
    }

    /*
     * Profile payloads for fetching user profile information
     */
    sealed interface Profile extends Payload permits Profile.Req, Profile.Res {
        sealed interface Req extends Profile, Protected permits
            Profile.Req.Get, Profile.Req.Stats
        {
            record Get() implements Req {}
            record Stats() implements Req {}
        }

        sealed interface Res extends Profile, Response permits
            Profile.Res.Get, Profile.Res.Stats,
            Error
        {
            record Get(UserProfile profile) implements Res {}
            record Stats(PlayerStats stat) implements Res {}
        }
    }

    /*
     * Leaderboard payloads for fetching leaderboard information
     */
    sealed interface Leaderboard extends Payload permits Leaderboard.Req, Leaderboard.Res {
        sealed interface Req extends Leaderboard, Protected permits
            Leaderboard.Req.Get
        {
            record Get(GameType gameType) implements Req {}
        }

        sealed interface Res extends Leaderboard, Response permits
            Leaderboard.Res.Get, Error
        {
            record Get(ArrayList<LeaderboardExport> entries) implements Res {}
        }
    }


    /*
     * Generic error response for any request that fails
     */
    record Error(String message) implements 
        Auth.Res, Lobby.Res, Game.Res, 
        Profile.Res, Leaderboard.Res, Request {}
}
