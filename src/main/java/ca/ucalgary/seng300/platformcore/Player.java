package ca.ucalgary.seng300.platformcore;

public class Player {
    private PlayerState state;

    public Player() {
        this.state = PlayerState.DASHBOARD;
    }

    public PlayerState getState() {
        return state;
    }

    public void readyForMatch() {
        assert state == PlayerState.IN_LOBBY : "Player must be in lobby to be ready for match";
        state = PlayerState.READY_FOR_MATCH;
    }

    public void setState(PlayerState state) {
        assert state != PlayerState.READY_FOR_MATCH : "Use method readyForMatch() to set state to READY_FOR_MATCH";
        this.state = state;
    }
}
