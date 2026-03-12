package ca.ucalgary.seng300.database;

public abstract class DataEntry<T extends DataEntry<T>> {
    public abstract String toJson();
    public abstract T fromJson(String json);
}
