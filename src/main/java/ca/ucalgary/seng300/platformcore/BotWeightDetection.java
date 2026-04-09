package ca.ucalgary.seng300.platformcore;

/*
    This class determines the weight of the game state. It can be used to determine which moves are the best to preform
    Partly uses the following video as a basis: https://www.youtube.com/watch?v=DV5d31z1xTI
*/
public class BotWeightDetection {

    // TODO: Given a TTT board, assign a weight to a player depending on how close they are to winning
    static int TTTBoardWeight[][] = {
            {3,2,3},
            {2,4,2},
            {3,2,3},
    };

    // TODO: Given a C4 board, assign a weight to a player depending on how close they are to winning
    static int C4BoardWeight[][] = {
            {3,4,5 ,7 ,5 ,4,3},
            {4,6,8 ,10,8 ,6,4},
            {5,7,11,13,11,7,5},
            {5,7,11,13,11,7,5},
            {4,6,8 ,10,8 ,6,4},
            {3,4,5 ,7 ,5 ,4,3},
    };
}
