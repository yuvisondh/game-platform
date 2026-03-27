package ca.ucalgary.seng300.lobby;
import java.util.List;

public class LobbyStubData {
    private LobbyStubData(){

    }
    public static List<LobbyEntry> getLobbyEntries(){
        return List.of(
                new LobbyEntry("1", 2),
                new LobbyEntry("2", 4),
                new LobbyEntry("3", 6)
        );
    }
}
