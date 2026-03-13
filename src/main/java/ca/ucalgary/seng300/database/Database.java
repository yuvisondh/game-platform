package ca.ucalgary.seng300.database;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.File;
import java.io.IOException;

import ca.ucalgary.seng300.Config;

/**
 * Abstract class representing a generic database that can be connected to, read from, and disconnected from.
 * This class provides basic functionality for handling file based databases, such as connecting to a JSON file, reading its contents, and disconnecting by closing the reader.
 */
public abstract class Database {
    public String databaseName;
    public BufferedReader reader;
    
    /**
     * Connects to the database by initializing the reader for the specified database file.
     * If the database name is not set, it will print an error message and return without connecting.
     * If the database file does not exist, it will create a new file for it.
     */
    public void connect() {
        if (this.databaseName == null || this.databaseName.isEmpty()) {
            System.err.println("Database name is not set. Cannot connect to the database.");
            return;
        }
        File folder = new File(Config.DATABASE_FOLDER);
        if (!folder.exists()) {
            folder.mkdir();
        }
        File file = new File(folder, this.databaseName + ".json");
        try {
            if (!file.exists()) {
                file.createNewFile();
            }
            this.reader = new BufferedReader(new FileReader(file));
        } catch (IOException e) {
            System.err.println("Error connecting to the leaderboard database: " + e.getMessage());
        }
    }

    /**
     * Reads the contents of the database file and returns it as a JSON string.
     * @return A JSON string representing the contents of the database, or null if there was an error.
     */
    public String readDatabase(){
        if (this.reader == null) {
            System.err.println("Database reader is not initialized. Cannot read from the database.");
            return null;
        }
        StringBuilder jsonBuilder = new StringBuilder();
        String line;
        try {
            while ((line = this.reader.readLine()) != null) {
                jsonBuilder.append(line);
            }
        } catch (IOException e) {
            System.err.println("Error reading from the database: " + e.getMessage());
            return null;
        }
        return jsonBuilder.toString();
    }

    /**
     * Disconnects from the database by closing the reader.
     */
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
