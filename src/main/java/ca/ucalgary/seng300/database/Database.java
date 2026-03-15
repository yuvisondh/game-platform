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
 * Abstract class representing a generic database 
 * This class provides basic functionality for handling file based databases
 */
public abstract class Database <T extends Serializable> {
    private static final HashMap<Class<? extends Database<?>>, Database<?>> instances = new HashMap<>();
    
    protected final Class<T> type;
    protected String databaseName;
    public ObjectInputStream reader;
    public ObjectOutputStream writer;

    private T data;

    protected Database(Class<T> type, String databaseName) {
        this.type = type;
        this.databaseName = databaseName;
    }
    private T deserialize(File file) {
        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(file))) {
            Object obj = in.readObject();
            if (!type.isInstance(obj)) {
                throw new RuntimeException("Expected " + type.getName() + ", got " + obj.getClass().getName());
            }
            return type.cast(obj);
        } catch (IOException | ClassNotFoundException e) {
            throw new RuntimeException("Failed to read " + this.databaseName, e);
        }
    }

    private void serialize(T data, File file) {
        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(file))) {
            out.writeObject(data);
        } catch (IOException e) {
            throw new RuntimeException("Failed to write " + this.databaseName, e);
        }
    }

    protected abstract T getDefaultData();

    protected T readDatabase() {
        if (this.data == null) {
            throw new IllegalStateException("Database not connected. Please connect to the database before reading.");
        }
        return this.data;
    }

    protected void saveDatabase() {
        serialize(this.data, this.getDatabaseFile());
    }

    /**
     * Retrieves the singleton instance of the specified database class.
     * If an instance does not already exist, it will create a new one and store it in the instances map.
     * @param dbClass The class of the database to retrieve an instance of.
     * @return The singleton instance of the specified database class.
     */
    public static <D extends Database<?>> D getInstance(Class<D> dbClass) {
        if (!instances.containsKey(dbClass)) {
            try {
                instances.put(dbClass, dbClass.getDeclaredConstructor().newInstance());
            } catch (Exception e) {
                throw new RuntimeException("Failed to create instance of " + dbClass.getName(), e);
            }
        }
        return dbClass.cast(instances.get(dbClass));
    }

    private File getDatabaseFile() {
        File folder = new File(Config.DATABASE_FOLDER);
        if (!folder.exists()) folder.mkdirs();
        File file = new File(folder, this.databaseName);
        try {
            if (!file.exists()) file.createNewFile();
        } catch (IOException e) {
            throw new RuntimeException("Cannot create database file: " + this.databaseName, e);
        }
        return file;
    }
    
    public void connect() {
        File file = this.getDatabaseFile();
        if (file.length() > 0) {
            this.data = deserialize(file);
        } else {
            this.data = this.getDefaultData();
            this.saveDatabase();
        }
    }
}
