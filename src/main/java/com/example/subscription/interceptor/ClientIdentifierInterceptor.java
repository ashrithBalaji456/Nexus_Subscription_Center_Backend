package com.example.subscription.interceptor;

import com.example.subscription.context.ClientContext;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.util.UUID;

/**
 * ClientIdentifierInterceptor intercepts incoming HTTP requests to ensure
 * an anonymous clientId exists in the request cookies. If not, it generates
 * a new identifier and sends it back to the client as a persistent cookie.
 */
@Component
public class ClientIdentifierInterceptor implements HandlerInterceptor {

    // Logger instance for tracing anonymous user session allocations
    private static final Logger log = LoggerFactory.getLogger(ClientIdentifierInterceptor.class);

    // Cookie name constant
    private static final String COOKIE_NAME = "clientId";

    // Expiration duration: 1 year in seconds (365 days * 24h * 60m * 60s)
    private static final int COOKIE_MAX_AGE_SECONDS = 365 * 24 * 60 * 60;

    /**
     * Executes before passing the request to the target controller.
     */
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        
        // Handle preflight OPTIONS requests gracefully (CORS check)
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }

        String clientId = null;

        // Retrieve all cookies from the incoming servlet request
        Cookie[] cookies = request.getCookies();

        // Scan cookies for the "clientId" key
        if (cookies != null) {
            for (Cookie cookie : cookies) {
                if (COOKIE_NAME.equals(cookie.getName())) {
                    clientId = cookie.getValue();
                    break;
                }
            }
        }

        // If the cookie is missing or empty, generate a new anonymous session identifier
        if (clientId == null || clientId.trim().isEmpty()) {
            
            // Generate a random UUID string as the unique client identifier
            clientId = UUID.randomUUID().toString();
            log.info("Client identifier cookie not found. Generating new clientId: {}", clientId);

            // Create a new persistent cookie containing the generated UUID
            Cookie clientCookie = new Cookie(COOKIE_NAME, clientId);
            
            // Set the cookie path to "/" so it is sent for all routes in the domain
            clientCookie.setPath("/");
            
            // Configure the persistent expiration time of 1 year
            clientCookie.setMaxAge(COOKIE_MAX_AGE_SECONDS);

            // Add the cookie to the HttpServletResponse so it gets stored in the client's browser
            response.addCookie(clientCookie);
        } else {
            log.debug("Found existing client identifier: {}", clientId);
        }

        // Store the client ID in ThreadLocal for use in backend service queries
        ClientContext.setClientId(clientId);

        // Return true to proceed with executing the controller request
        return true;
    }

    /**
     * Executes after the request processing and rendering are complete.
     */
    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler, Exception ex) throws Exception {
        // Clear the ThreadLocal context to prevent memory leaks in reused worker threads
        ClientContext.clear();
    }
}
