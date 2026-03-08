package ca.ucalgary.seng300.platformcore;

public class Player {
    private PlayerState state;

    public Player() {
        this.state = PlayerState.DASHBOARD;
    }

    public PlayerState getState() {
        return state;
    }

    public void setState(PlayerState state) {
        this.state = state;
    }
}
