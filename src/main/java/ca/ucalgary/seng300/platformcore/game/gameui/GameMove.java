package ca.ucalgary.seng300.game;

import ca.ucalgary.seng300.validation.account.records.UserID;

public record GameMove(
    UserID playerId
) {}
