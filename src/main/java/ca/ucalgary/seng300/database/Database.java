package ca.ucalgary.seng300.database;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.File;
import java.io.IOException;

public abstract class Database {
    public static final String DATABASE_FOLDER = "database";
    public String databaseName;
    public BufferedReader reader;
    
    public void connect() {
        if (this.databaseName == null || this.databaseName.isEmpty()) {
            System.err.println("Database name is not set. Cannot connect to the database.");
            return;
        }
        File folder = new File(DATABASE_FOLDER);
        if (!folder.exists()) {
            folder.mkdir();
        }
        File file = new File(folder, this.databaseName + ".txt");
        try {
            if (!file.exists()) {
                file.createNewFile();
            }
            this.reader = new BufferedReader(new FileReader(file));
        } catch (IOException e) {
            System.err.println("Error connecting to the leaderboard database: " + e.getMessage());
        }
    }
    public void disconnect(){
        if (this.reader == null) {
            System.err.println("Database reader is already null, cannot disconnect.");
            return;
        }
        try {
            this.reader.close();
        } catch (IOException e) {
            System.err.println("Error closing the database reader: " + e.getMessage());
        }
    }
}
