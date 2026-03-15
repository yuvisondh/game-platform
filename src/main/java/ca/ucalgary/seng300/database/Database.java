package ca.ucalgary.seng300.database;

import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.io.Serializable;

import ca.ucalgary.seng300.Config;

/**
 * Abstract class representing a generic database that can be connected to, read from, and disconnected from.
 * This class provides basic functionality for handling file based databases, such as connecting to a JSON file, reading its contents, and disconnecting by closing the reader.
 */
public abstract class Database {
    private static final HashMap<Class<? extends Database>, Database> instances = new HashMap<>();
    
    protected String databaseName;
    public ObjectInputStream reader;
    public ObjectOutputStream writer;

    protected Database() {}

    protected abstract void setDatabaseName();
    private String getDatabaseName() {
        if (this.databaseName == null) {
            throw new IllegalStateException("Database name is not set. Please set the database name before connecting.");
        }
        return this.databaseName;
    }

    /**
     * Reads the serialized object from database file
     * @param type The class type of the object to be read from the database. This is used to ensure that the data read from the database is of the expected type.
     * @return The object read from the database, cast to the specified type.
    */
    public <T extends Serializable> T readDatabase(Class<T> type) {
        try {
            if (this.reader == null) {
                System.err.println("Database reader is not initialized. Please connect to the database before reading.");
                return null;
            }
            Object obj = this.reader.readObject();
            if (obj == null) {
                System.err.println("Database is empty. No data to read.");
                return null;
            }
            if (!type.isInstance(obj)) {
                System.err.println("Data read from the database is not of the expected type: " + type.getName());
                return null;
            }
            return type.cast(obj);
        } catch (IOException | ClassNotFoundException e) {
            System.err.println("Error reading from the database: " + e.getMessage());
            return null;
        }
    }
    
    public <T extends Serializable> Boolean updateDatabase(T data) {
        try {
            if (this.reader == null) {
                System.err.println("Database reader is not initialized. Please connect to the database before updating.");
                return false;
            }
            this.reader.close();
            this.writer.writeObject(data);
            this.writer.flush();
            this.writer.close();
            return true;
        } catch (IOException e) {
            System.err.println("Error updating the database: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Retrieves the singleton instance of the specified database class.
     * If an instance does not already exist, it will create a new one and store it in the instances map.
     * @param dbClass The class of the database to retrieve an instance of.
     * @return The singleton instance of the specified database class.
     */
    public static <T extends Database> T getInstance(Class<T> dbClass) {
        if (!instances.containsKey(dbClass)) {
            try {
                instances.put(dbClass, dbClass.getDeclaredConstructor().newInstance());
            } catch (Exception e) {
                throw new RuntimeException("Failed to create instance of " + dbClass.getName(), e);
            }
        }
        return dbClass.cast(instances.get(dbClass));
    }
    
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
        File file = new File(folder, this.getDatabaseName() + ".json");
        try {
            if (!file.exists()) {
                file.createNewFile();
            }
            this.reader = new ObjectInputStream(new FileInputStream(file));
            this.writer = new ObjectOutputStream(new FileOutputStream(file));
        } catch (IOException e) {
            System.err.println("Error connecting to the leaderboard database: " + e.getMessage());
        }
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
