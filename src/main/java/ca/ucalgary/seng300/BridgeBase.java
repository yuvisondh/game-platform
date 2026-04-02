package ca.ucalgary.seng300;

public interface BridgeBase {

    /**
     * Navigates the WebView to the given HTML page.
     * @param page the filename e.g. "dashboard.html"
     */
    void navigateTo(String page);

    /**
     * Logs a message from JavaScript to the Java console.
     * @param message the message to log
     */
    void log(String message);
}