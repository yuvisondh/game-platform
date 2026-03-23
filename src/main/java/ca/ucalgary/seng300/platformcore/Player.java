package ca.ucalgary.seng300.platformcore;

import java.io.Serializable;

// Serializable just temporarily for account database
// Tends to change
public class Player implements Serializable {
    private PlayerState state;
    private String ID;

    public String getID() {
		return ID;
	}

	public void setID(String iD) {
		ID = iD;
	}

	public Player() {
        this.state = PlayerState.DASHBOARD;
    }

    public PlayerState getState() {
        return state;
    }

    public boolean isReadyForMatch() {
        return state == PlayerState.READY_FOR_MATCH;
    }

    public void playGame(){
        this.state = PlayerState.IN_GAME;
    }

    public void readyForMatch() {
        assert state == PlayerState.IN_LOBBY : "Player must be in lobby to be ready for match";
        state = PlayerState.READY_FOR_MATCH;
    }

    public void redirectToDashboard() {
        this.state = PlayerState.DASHBOARD;
        // TODO: Redirect player to dashboard
    }

    public void setState(PlayerState state) {
        assert state != PlayerState.READY_FOR_MATCH : "Use method readyForMatch() to set state to READY_FOR_MATCH";
        this.state = state;
    }
}
