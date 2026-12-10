package app;

// HTTP classes let this Java program communicate with a web browser.
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

// Cryptography classes create and verify password hashes.
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.io.IOException;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;

public class WebServer {

    // This points to the folder that contains Phase 3's HTML, CSS, JS, and JSON files.
    private static final Path WEB_ROOT = Paths.get("web").toAbsolutePath().normalize();

    // This separate Phase 3 account store keeps registered accounts while the server is running.
    private static final Map<String, Account> accounts = new ConcurrentHashMap<>();

    // This map links a random session token to the email of the signed-in account.
    private static final Map<String, String> sessions = new ConcurrentHashMap<>();

    // A secure random generator creates session tokens that are difficult to guess.
    private static final SecureRandom RANDOM = new SecureRandom();

    public static void main(String[] args) throws IOException {
        // Create the local HTTP server on port 8080; zero means use the default request queue.
        int port = Integer.getInteger("server.port", 8080); // Use port 8080 normally, or a test port supplied with -Dserver.port.
        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);

        // Send every incoming request to one method that routes pages and API endpoints.
        server.createContext("/", WebServer::handleRequest);

        // Allow several browser requests to be processed concurrently.
        server.setExecutor(Executors.newFixedThreadPool(10));

        // Start accepting requests only after all routes have been configured.
        server.start();
        System.out.println("Smart Pharmacy Phase 3 is running at http://localhost:" + port);
    }

    private static void handleRequest(HttpExchange exchange) throws IOException {
        // Extract the URL path and HTTP method from the browser request.
        String path = exchange.getRequestURI().getPath();
        String method = exchange.getRequestMethod();

        try {
            // Route account creation requests to the signup handler.
            if (path.equals("/api/signup") && method.equals("POST")) { handleSignup(exchange); return; }
            // Route credential checks to the login handler.
            if (path.equals("/api/login") && method.equals("POST")) { handleLogin(exchange); return; }
            // Return the profile belonging to the current session.
            if (path.equals("/api/account") && method.equals("GET")) { handleAccount(exchange); return; }
            // Save profile edits only when a valid session exists.
            if (path.equals("/api/profile/update") && method.equals("POST")) { handleProfileUpdate(exchange); return; }
            // Invalidate the current session during sign-out.
            if (path.equals("/api/logout") && method.equals("POST")) { handleLogout(exchange); return; }

            // Do not treat an unknown API URL as a request for a static file.
            if (path.startsWith("/api/")) { sendJson(exchange, 404, "{\"success\":false,\"message\":\"API endpoint not found.\"}"); return; }

            // This app only serves static website files through GET requests.
            if (!method.equals("GET")) { exchange.getResponseHeaders().set("Allow", "GET"); sendJson(exchange, 405, "{\"success\":false,\"message\":\"Method not allowed.\"}"); return; }

            // Opening the root URL always starts at login unless a session already exists.
            if (path.equals("/")) { redirect(exchange, getSignedInEmail(exchange) == null ? "/login.html" : "/home.html"); return; }

            // Protected pages are inaccessible through the server without a valid session.
            if (isProtectedPage(path) && getSignedInEmail(exchange) == null) { redirect(exchange, "/login.html"); return; }

            // Signed-in users who open login or signup are sent to the home page.
            if ((path.equals("/login.html") || path.equals("/signup.html")) && getSignedInEmail(exchange) != null) { redirect(exchange, "/home.html"); return; }

            // All remaining allowed GET requests serve a file from the web folder.
            serveFile(exchange, path);
        } catch (Exception error) {
            // Keep diagnostic details in the terminal rather than exposing them to visitors.
            error.printStackTrace();
            if (exchange.getResponseCode() == -1) sendJson(exchange, 500, "{\"success\":false,\"message\":\"A server error occurred.\"}");
        }
    }

    private static boolean isProtectedPage(String path) {
        // These pages require a session; login and signup remain public.
        return path.equals("/home.html") || path.equals("/medicines.html") || path.equals("/about.html") || path.equals("/contact.html") || path.equals("/account.html");
    }

    private static void handleSignup(HttpExchange exchange) throws IOException {
        // Read submitted form fields sent as application/x-www-form-urlencoded.
        Map<String, String> data = readForm(exchange);
        String name = data.getOrDefault("fullName", "").trim();
        String phone = data.getOrDefault("phone", "").trim();
        String email = data.getOrDefault("email", "").trim().toLowerCase();
        String password = data.getOrDefault("password", "");
        String confirm = data.getOrDefault("confirmPassword", "");

        // Validate all important fields again on the server because browser checks can be bypassed.
        if (name.length() < 2 || name.length() > 80 || !email.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$") || !phone.matches("\\+?[0-9]{10,15}") || password.length() < 8 || password.length() > 128) {
            sendJson(exchange, 400, "{\"success\":false,\"message\":\"Enter a valid name, email, phone number, and password of 8–128 characters.\"}"); return;
        }
        // Do not create an account if the confirmation field differs from the password.
        if (!password.equals(confirm)) { sendJson(exchange, 400, "{\"success\":false,\"message\":\"The passwords do not match.\"}"); return; }
        // Reject email addresses that are already registered.
        if (accounts.containsKey(email)) { sendJson(exchange, 409, "{\"success\":false,\"message\":\"An account with this email already exists. Please log in.\"}"); return; }

        // Hash the password before storing the account; the original password is not retained.
        Account newAccount = new Account(name, phone, email, hashPassword(password));
        // putIfAbsent avoids overwriting an account if two requests arrive together.
        if (accounts.putIfAbsent(email, newAccount) != null) { sendJson(exchange, 409, "{\"success\":false,\"message\":\"An account with this email already exists.\"}"); return; }

        // Signup does not automatically sign the user in; they must log in next.
        sendJson(exchange, 201, "{\"success\":true,\"message\":\"Account created successfully. Please log in to continue.\"}");
    }

    private static void handleLogin(HttpExchange exchange) throws IOException {
        // Read the email and password entered on the login page.
        Map<String, String> data = readForm(exchange);
        String email = data.getOrDefault("email", "").trim().toLowerCase();
        String password = data.getOrDefault("password", "");
        Account account = accounts.get(email);

        // Return the same error for unknown email and wrong password.
        if (account == null || !verifyPassword(password, account.passwordHash)) { sendJson(exchange, 401, "{\"success\":false,\"message\":\"Invalid email or password.\"}"); return; }

        // Create a random session token and associate it with the account email.
        byte[] tokenBytes = new byte[32];
        RANDOM.nextBytes(tokenBytes);
        String token = Base64.getUrlEncoder().withoutPadding().encodeToString(tokenBytes);
        sessions.put(token, email);

        // HttpOnly blocks JavaScript from reading the token; SameSite reduces cross-site cookie sending.
        exchange.getResponseHeaders().add("Set-Cookie", "SPSESSION=" + token + "; Path=/; HttpOnly; SameSite=Strict; Max-Age=1800");
        sendJson(exchange, 200, "{\"success\":true,\"message\":\"Login successful. Welcome to Smart Pharmacy.\"}");
    }

    private static void handleAccount(HttpExchange exchange) throws IOException {
        // Resolve the current user from the session cookie rather than trusting a browser-supplied email.
        String email = getSignedInEmail(exchange);
        Account account = email == null ? null : accounts.get(email);
        if (account == null) { sendJson(exchange, 401, "{\"success\":false,\"message\":\"Please log in to view your account.\"}"); return; }

        // Return only profile fields; never return the password hash.
        String json = "{\"success\":true,\"name\":\"" + jsonEscape(account.name) + "\",\"phone\":\"" + jsonEscape(account.phone) + "\",\"email\":\"" + jsonEscape(account.email) + "\"}";
        sendJson(exchange, 200, json);
    }

    private static void handleProfileUpdate(HttpExchange exchange) throws IOException {
        // Require an authenticated session before accepting profile changes.
        String currentEmail = getSignedInEmail(exchange);
        if (currentEmail == null) { sendJson(exchange, 401, "{\"success\":false,\"message\":\"Your session has expired. Please log in again.\"}"); return; }

        // Read the edited values from the profile form.
        Map<String, String> data = readForm(exchange);
        String name = data.getOrDefault("name", "").trim();
        String phone = data.getOrDefault("phone", "").trim();
        String newEmail = data.getOrDefault("email", "").trim().toLowerCase();

        // Check the edited details on the server before changing the stored account.
        if (name.length() < 2 || name.length() > 80 || !phone.matches("\\+?[0-9]{10,15}") || !newEmail.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {
            sendJson(exchange, 400, "{\"success\":false,\"message\":\"Please enter a valid name, phone number, and email.\"}"); return;
        }
        // Do not allow the edited email to replace another user's account.
        if (!newEmail.equals(currentEmail) && accounts.containsKey(newEmail)) { sendJson(exchange, 409, "{\"success\":false,\"message\":\"That email is already used by another account.\"}"); return; }

        // Keep the existing password hash while replacing the profile information.
        Account oldAccount = accounts.get(currentEmail);
        if (oldAccount == null) { sendJson(exchange, 401, "{\"success\":false,\"message\":\"Account not found. Please log in again.\"}"); return; }
        Account updated = new Account(name, phone, newEmail, oldAccount.passwordHash);

        // Synchronize updates so the email key and session mapping stay consistent.
        synchronized (accounts) {
            if (!newEmail.equals(currentEmail) && accounts.containsKey(newEmail)) { sendJson(exchange, 409, "{\"success\":false,\"message\":\"That email is already used by another account.\"}"); return; }
            accounts.remove(currentEmail);
            accounts.put(newEmail, updated);
            sessions.replaceAll((token, email) -> email.equals(currentEmail) ? newEmail : email);
        }
        sendJson(exchange, 200, "{\"success\":true,\"message\":\"Your profile has been updated.\"}");
    }

    private static void handleLogout(HttpExchange exchange) throws IOException {
        // Remove the token from the server so it can no longer authenticate requests.
        String token = getSessionToken(exchange);
        if (token != null) sessions.remove(token);
        // Expire the browser cookie as well as invalidating the server-side session.
        exchange.getResponseHeaders().add("Set-Cookie", "SPSESSION=; Path=/; HttpOnly; SameSite=Strict; Max-Age=0");
        sendJson(exchange, 200, "{\"success\":true,\"message\":\"You have signed out.\"}");
    }

    private static String getSignedInEmail(HttpExchange exchange) {
        // Return the email associated with the session token, or null if there is no valid session.
        String token = getSessionToken(exchange);
        return token == null ? null : sessions.get(token);
    }

    private static String getSessionToken(HttpExchange exchange) {
        // Read cookies sent automatically by the browser.
        String cookieHeader = exchange.getRequestHeaders().getFirst("Cookie");
        if (cookieHeader == null) return null;
        // Find the cookie named SPSESSION without assuming it is the only cookie.
        for (String cookie : cookieHeader.split(";")) {
            String trimmed = cookie.trim();
            if (trimmed.startsWith("SPSESSION=")) return trimmed.substring("SPSESSION=".length());
        }
        return null;
    }

    private static Map<String, String> readForm(HttpExchange exchange) throws IOException {
        // Read the request body as UTF-8 text.
        String body = new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
        Map<String, String> values = new HashMap<>();
        // Decode each key=value pair sent by URLSearchParams in JavaScript.
        for (String pair : body.split("&")) {
            String[] parts = pair.split("=", 2);
            String key = URLDecoder.decode(parts[0], StandardCharsets.UTF_8);
            String value = parts.length > 1 ? URLDecoder.decode(parts[1], StandardCharsets.UTF_8) : "";
            values.put(key, value);
        }
        return values;
    }

    private static String hashPassword(String password) {
        try {
            // A unique random salt prevents identical passwords from having identical hashes.
            byte[] salt = new byte[16];
            RANDOM.nextBytes(salt);
            // PBKDF2 deliberately performs many rounds to make guessing passwords more expensive.
            PBEKeySpec spec = new PBEKeySpec(password.toCharArray(), salt, 210000, 256);
            byte[] hash = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();
            spec.clearPassword();
            // Store salt and hash together as Base64 text; never store the raw password.
            return Base64.getEncoder().encodeToString(salt) + ":" + Base64.getEncoder().encodeToString(hash);
        } catch (Exception error) {
            throw new IllegalStateException("Could not hash password.", error);
        }
    }

    private static boolean verifyPassword(String password, String storedHash) {
        try {
            // Split the stored value back into its salt and expected hash.
            String[] parts = storedHash.split(":", 2);
            byte[] salt = Base64.getDecoder().decode(parts[0]);
            byte[] expected = Base64.getDecoder().decode(parts[1]);
            // Hash the password attempt using the same salt and number of rounds.
            PBEKeySpec spec = new PBEKeySpec(password.toCharArray(), salt, 210000, 256);
            byte[] actual = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();
            spec.clearPassword();
            // Constant-time comparison reduces timing leaks while comparing hashes.
            return MessageDigest.isEqual(expected, actual);
        } catch (Exception error) {
            return false;
        }
    }

    private static void serveFile(HttpExchange exchange, String requestPath) throws IOException {
        // Normalize the requested file path and keep it inside the web directory.
        Path file = WEB_ROOT.resolve(requestPath.substring(1)).normalize();
        if (!file.startsWith(WEB_ROOT)) { sendText(exchange, 403, "Forbidden"); return; }
        if (!Files.isRegularFile(file)) { sendText(exchange, 404, "File not found"); return; }

        // Read the file bytes and choose a content type the browser understands.
        byte[] content = Files.readAllBytes(file);
        String type = "application/octet-stream";
        if (requestPath.endsWith(".html")) type = "text/html; charset=UTF-8";
        else if (requestPath.endsWith(".css")) type = "text/css; charset=UTF-8";
        else if (requestPath.endsWith(".js")) type = "text/javascript; charset=UTF-8";
        else if (requestPath.endsWith(".json")) type = "application/json; charset=UTF-8";
        else if (requestPath.endsWith(".png")) type = "image/png";
        else if (requestPath.endsWith(".jpg") || requestPath.endsWith(".jpeg")) type = "image/jpeg";
        else if (requestPath.endsWith(".svg")) type = "image/svg+xml";
        exchange.getResponseHeaders().set("Content-Type", type);
        // Prevent profile/API responses from being cached; static files can still be loaded normally.
        if (requestPath.endsWith(".html")) exchange.getResponseHeaders().set("Cache-Control", "no-store");
        exchange.sendResponseHeaders(200, content.length);
        try (var output = exchange.getResponseBody()) { output.write(content); }
    }

    private static void redirect(HttpExchange exchange, String destination) throws IOException {
        // Send a redirect response so the browser opens the requested page.
        exchange.getResponseHeaders().set("Location", destination);
        exchange.sendResponseHeaders(302, -1);
        exchange.close();
    }

    private static void sendJson(HttpExchange exchange, int status, String json) throws IOException {
        // Mark the response as JSON and stop browsers caching authentication responses.
        exchange.getResponseHeaders().set("Content-Type", "application/json; charset=UTF-8");
        exchange.getResponseHeaders().set("Cache-Control", "no-store");
        byte[] content = json.getBytes(StandardCharsets.UTF_8);
        exchange.sendResponseHeaders(status, content.length);
        try (var output = exchange.getResponseBody()) { output.write(content); }
    }

    private static void sendText(HttpExchange exchange, int status, String message) throws IOException {
        // Return a plain-text error for missing or forbidden website files.
        byte[] content = message.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "text/plain; charset=UTF-8");
        exchange.sendResponseHeaders(status, content.length);
        try (var output = exchange.getResponseBody()) { output.write(content); }
    }

    private static String jsonEscape(String value) {
        // Escape characters that could break a JSON string returned by the server.
        return value.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", "\\n").replace("\r", "\\r");
    }

    private static class Account {
        // Store profile fields separately from the Phase 1 and Phase 2 User model.
        private final String name;
        private final String phone;
        private final String email;
        private final String passwordHash;

        // Create an account record with an already-hashed password.
        private Account(String name, String phone, String email, String passwordHash) {
            this.name = name;
            this.phone = phone;
            this.email = email;
            this.passwordHash = passwordHash;
        }
    }
}
