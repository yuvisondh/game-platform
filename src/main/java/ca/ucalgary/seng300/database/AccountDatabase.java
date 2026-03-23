package ca.ucalgary.seng300.database;

import java.io.Serializable;

import ca.ucalgary.seng300.platformcore.Player;

// Temporarily, could change if needs to, just for placeholder for now
// MUST extends Database class
public class AccountDatabase extends Database<Player>{
	@Override
	protected Serializable getDefaultData() {
		return new Player();
	}
}
