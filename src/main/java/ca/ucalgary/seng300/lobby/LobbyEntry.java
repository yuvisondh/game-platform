package ca.ucalgary.seng300.lobby;

public class LobbyEntry {
    // ID shouldn't change after lobby creation?
    private final String id;
    private int capacity;

    public LobbyEntry(String id, int capacity){
        this.id = id;
        this.capacity = capacity;
    }

    public String getID(){
        return id;
    }

    public int getCapacity(){
        return capacity;
    }

}

