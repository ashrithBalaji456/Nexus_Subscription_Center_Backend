package com.example.subscription.context;

/**
 * ClientContext provides thread-local storage for the anonymous clientId.
 * This allows the service layer to retrieve the current client's identifier
 * without having to pass it explicitly through method parameters.
 */
public class ClientContext {

    // ThreadLocal allocates a separate variable instance for each active thread,
    // ensuring thread safety when processing concurrent HTTP requests.
    private static final ThreadLocal<String> currentClientId = new ThreadLocal<>();

    /**
     * Store the clientId for the duration of the current request thread.
     * @param clientId The generated or retrieved UUID client identifier.
     */
    public static void setClientId(String clientId) {
        currentClientId.set(clientId);
    }

    /**
     * Retrieve the stored clientId for the current request thread.
     * @return The UUID string representing the client session.
     */
    public static String getClientId() {
        return currentClientId.get();
    }

    /**
     * Clear the ThreadLocal context.
     * This is critical to prevent memory leaks in thread-pooled environments
     * (like Tomcat's request-processing thread pool) where threads are reused.
     */
    public static void clear() {
        currentClientId.remove();
    }
}
