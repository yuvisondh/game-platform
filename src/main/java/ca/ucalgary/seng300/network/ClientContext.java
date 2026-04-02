package ca.ucalgary.seng300.network;

public class ClientContext {
    private static final ThreadLocal<ClientData> current = new ThreadLocal<>();
    public static void set(ClientData data) { current.set(data); }
    public static ClientData get() { return current.get(); }
    public static void clear() { current.remove(); }
}
