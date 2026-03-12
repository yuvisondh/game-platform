package ca.ucalgary.seng300.database;

/**
 * Abstract class representing a data entry that can be serialized to and from JSON.
 * @param <T> The type of the data entry, which must extend DataEntry.
 */
public abstract class DataEntry<T extends DataEntry<T>> {
    public abstract String toJson();
    public abstract T fromJson(String json);
}
