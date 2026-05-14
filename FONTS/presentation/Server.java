/**
 * @author Alvaro Franco
 */
package presentation;

import java.awt.Desktop;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.net.URI;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;

import presentation.CtrlPresentation.ApiResponse;
import presentation.CtrlPresentation.ClusterActionRequest;
import presentation.CtrlPresentation.ClusterCreateRequest;
import presentation.CtrlPresentation.ControllerResult;
import presentation.CtrlPresentation.CreateQuestionRequest;
import presentation.CtrlPresentation.CreateSurveyRequest;
import presentation.CtrlPresentation.DeleteSurveyRequest;
import presentation.CtrlPresentation.ImportContentRequest;
import presentation.CtrlPresentation.LoginRequest;
import presentation.CtrlPresentation.ModifySurveyRequest;
import presentation.CtrlPresentation.RespondAnswerRequest;
import presentation.CtrlPresentation.SelectSurveyRequest;
import presentation.CtrlPresentation.UpdateWeightRequest;

/**
 * @file Server.java
 * @class Server
 * @brief Minimal HTML + REST server that reuses the same domain calls performed in the
 *        console presentation layer. Intended for quick manual tests.
 * @author Alvaro Franco
 */
public class Server {
    private static final Path WEB_ROOT = Paths.get("FONTS", "presentation", "web").toAbsolutePath().normalize();
    private final CtrlPresentation presentation;
    private final Gson gson;
    private HttpServer httpServer;
    private ExecutorService executor;
    private volatile boolean shuttingDown;

    /**
     * @brief Creates a new Server instance with initialized presentation controller and JSON serializer.
     */
    public Server() {
        presentation = new CtrlPresentation();
        gson = new GsonBuilder().setPrettyPrinting().create();
    }

    /**
     * @brief Starts the HTTP server on the default port 8080.
     * @throws IOException if the server cannot be started or the port is already in use.
     */
    public void start() throws IOException {
        start(8080);
    }

    /**
     * @brief Starts the HTTP server on the specified port and configures all endpoints.
     * @param port the port number to listen on.
     * @throws IOException if the server cannot be started or the port is already in use.
     */
    private void start(int port) throws IOException {
        httpServer = HttpServer.create(new InetSocketAddress(port), 0);
        httpServer.createContext("/", this::handleLanding);
        httpServer.createContext("/ui/login", this::handleLoginPage);
        httpServer.createContext("/ui/surveys", this::handleSurveyPage);
        httpServer.createContext("/ui/respond", this::handleRespondPage);
        httpServer.createContext("/ui/admin", this::handleAdminPage);
        httpServer.createContext("/ui/clusters", this::handleClusterPage);
        httpServer.createContext("/static/", this::handleStaticAsset);
        httpServer.createContext("/api/login", this::handleLogin);
        httpServer.createContext("/api/surveys", this::handleSurveys);
        httpServer.createContext("/api/surveys/modify", this::handleSurveyModify);
        httpServer.createContext("/api/surveys/import-content", this::handleSurveyImportContent);
        httpServer.createContext("/api/surveys/select", this::handleSurveySelection);
        httpServer.createContext("/api/admin/context", this::handleAdminContext);
        httpServer.createContext("/api/admin/delete", this::handleAdminDelete);
        httpServer.createContext("/api/admin/questions", this::handleAdminQuestionCreate);
        httpServer.createContext("/api/admin/questions/weight", this::handleAdminQuestionWeight);
        httpServer.createContext("/api/admin/export-content", this::handleAdminExportContent);
        httpServer.createContext("/api/admin/responses", this::handleAdminResponses);
        httpServer.createContext("/api/admin/clusters", this::handleAdminClusters);
        httpServer.createContext("/api/admin/clusters/create", this::handleAdminClusterCreate);
        httpServer.createContext("/api/admin/clusters/optimal", this::handleAdminClusterOptimal);
        httpServer.createContext("/api/admin/clusters/export", this::handleAdminClusterExport);
        httpServer.createContext("/api/admin/clusters/details", this::handleAdminClusterDetails);
        httpServer.createContext("/api/admin/clusters/pca", this::handleAdminClusterPca);
        httpServer.createContext("/api/respond/context", this::handleRespondContext);
        httpServer.createContext("/api/respond/answer", this::handleRespondAnswer);
        httpServer.createContext("/api/save", this::handleSave);
        httpServer.createContext("/api/load", this::handleLoad);
        httpServer.createContext("/api/exit", this::handleExit);
        executor = Executors.newCachedThreadPool();
        httpServer.setExecutor(executor);
        httpServer.start();
        System.out.println("HTML + REST server listening on http://localhost:" + port);
        
        // Open browser
        openBrowser(port);
        
        // Add shutdown hook
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            shutdown();
        }, "shutdown-hook"));
    }

    /**
     * @brief Attempts to open the default web browser pointing to the login page.
     * @param port the port number where the server is running.
     */
    private void openBrowser(int port) {
        try {
            if (Desktop.isDesktopSupported() && Desktop.getDesktop().isSupported(Desktop.Action.BROWSE)) {
                Desktop.getDesktop().browse(new URI("http://localhost:" + port + "/ui/login"));
                System.out.println("Browser opened automatically");
            } else {
                System.out.println("Please open your browser and navigate to: http://localhost:" + port + "/ui/login");
            }
        } catch (Exception e) {
            System.err.println("Could not open browser: " + e.getMessage());
            System.out.println("Please open your browser and navigate to: http://localhost:" + port + "/ui/login");
        }
    }

    /**
     * @brief Handles requests to the root path and redirects to the login page.
     * @param exchange the HTTP exchange containing request and response information.
     * @throws IOException if an I/O error occurs during the response.
     */
    private void handleLanding(HttpExchange exchange) throws IOException {
        if (!"GET".equalsIgnoreCase(exchange.getRequestMethod())) {
            sendStatusOnly(exchange, 405);
            return;
        }
        sendRedirect(exchange, "/ui/login");
    }

    /**
     * @brief Serves the login HTML page.
     * @param exchange the HTTP exchange containing request and response information.
     * @throws IOException if an I/O error occurs during the response.
     */
    private void handleLoginPage(HttpExchange exchange) throws IOException {
        if (!"GET".equalsIgnoreCase(exchange.getRequestMethod())) {
            sendStatusOnly(exchange, 405);
            return;
        }
        serveStaticFile(exchange, "login.html", "text/html; charset=UTF-8");
    }

    /**
     * @brief Serves the surveys management HTML page.
     * @param exchange the HTTP exchange containing request and response information.
     * @throws IOException if an I/O error occurs during the response.
     */
    private void handleSurveyPage(HttpExchange exchange) throws IOException {
        if (!"GET".equalsIgnoreCase(exchange.getRequestMethod())) {
            sendStatusOnly(exchange, 405);
            return;
        }
        serveStaticFile(exchange, "surveys.html", "text/html; charset=UTF-8");
    }

    /**
     * @brief Serves the survey response HTML page.
     * @param exchange the HTTP exchange containing request and response information.
     * @throws IOException if an I/O error occurs during the response.
     */
    private void handleRespondPage(HttpExchange exchange) throws IOException {
        if (!"GET".equalsIgnoreCase(exchange.getRequestMethod())) {
            sendStatusOnly(exchange, 405);
            return;
        }
        serveStaticFile(exchange, "respond.html", "text/html; charset=UTF-8");
    }

    /**
     * @brief Serves the admin panel HTML page.
     * @param exchange the HTTP exchange containing request and response information.
     * @throws IOException if an I/O error occurs during the response.
     */
    private void handleAdminPage(HttpExchange exchange) throws IOException {
        if (!"GET".equalsIgnoreCase(exchange.getRequestMethod())) {
            sendStatusOnly(exchange, 405);
            return;
        }
        serveStaticFile(exchange, "admin.html", "text/html; charset=UTF-8");
    }

    /**
     * @brief Serves the clusters visualization HTML page.
     * @param exchange the HTTP exchange containing request and response information.
     * @throws IOException if an I/O error occurs during the response.
     */
    private void handleClusterPage(HttpExchange exchange) throws IOException {
        if (!"GET".equalsIgnoreCase(exchange.getRequestMethod())) {
            sendStatusOnly(exchange, 405);
            return;
        }
        serveStaticFile(exchange, "clusters.html", "text/html; charset=UTF-8");
    }

    /**
     * @brief Serves static assets (CSS, JS, images) from the web root directory.
     * @param exchange the HTTP exchange containing request and response information.
     * @throws IOException if an I/O error occurs during the response.
     */
    private void handleStaticAsset(HttpExchange exchange) throws IOException {
        if (!"GET".equalsIgnoreCase(exchange.getRequestMethod())) {
            sendStatusOnly(exchange, 405);
            return;
        }
        String requestPath = exchange.getRequestURI().getPath();
        String relativePath = requestPath.substring("/static/".length());
        if (relativePath.isBlank()) {
            sendStatusOnly(exchange, 404);
            return;
        }
        serveStaticFile(exchange, relativePath, null);
    }

    /**
     * @brief Handles user login requests via POST.
     * @param exchange the HTTP exchange containing request and response information.
     * @throws IOException if an I/O error occurs during request parsing or response.
     */
    private void handleLogin(HttpExchange exchange) throws IOException {
        if (!"POST".equalsIgnoreCase(exchange.getRequestMethod())) {
            sendStatusOnly(exchange, 405);
            return;
        }
        LoginRequest request = gson.fromJson(readBody(exchange), LoginRequest.class);
        sendResult(exchange, presentation.login(request));
    }

    /**
     * @brief Routes survey-related requests based on HTTP method (GET for listing, POST for creation).
     * @param exchange the HTTP exchange containing request and response information.
     * @throws IOException if an I/O error occurs during processing.
     */
    private void handleSurveys(HttpExchange exchange) throws IOException {
        switch (exchange.getRequestMethod().toUpperCase()) {
            case "GET" -> handleListSurveys(exchange);
            case "POST" -> handleCreateSurvey(exchange);
            default -> sendStatusOnly(exchange, 405);
        }
    }

    /**
     * @brief Handles GET requests to list all surveys with optional filtering and ordering.
     * @param exchange the HTTP exchange containing request and response information.
     * @throws IOException if an I/O error occurs during processing.
     */
    private void handleListSurveys(HttpExchange exchange) throws IOException {
        Map<String, String> params = parseQueryParameters(exchange.getRequestURI().getRawQuery());
        sendResult(exchange, presentation.listSurveys(params.get("filter"), params.get("order")));
    }

    /**
     * @brief Handles POST requests to create a new survey.
     * @param exchange the HTTP exchange containing request and response information.
     * @throws IOException if an I/O error occurs during request parsing or response.
     */
    private void handleCreateSurvey(HttpExchange exchange) throws IOException {
        CreateSurveyRequest request = gson.fromJson(readBody(exchange), CreateSurveyRequest.class);
        sendResult(exchange, presentation.createSurvey(request));
    }

    /**
     * @brief Handles survey selection for administration or response purposes.
     * @param exchange the HTTP exchange containing request and response information.
     * @throws IOException if an I/O error occurs during request parsing or response.
     */
    private void handleSurveySelection(HttpExchange exchange) throws IOException {
        if (!"POST".equalsIgnoreCase(exchange.getRequestMethod())) {
            sendStatusOnly(exchange, 405);
            return;
        }
        SelectSurveyRequest request = gson.fromJson(readBody(exchange), SelectSurveyRequest.class);
        sendResult(exchange, presentation.selectSurvey(request));
    }

    /**
     * @brief Handles survey modification requests (title, description, etc.).
     * @param exchange the HTTP exchange containing request and response information.
     * @throws IOException if an I/O error occurs during request parsing or response.
     */
    private void handleSurveyModify(HttpExchange exchange) throws IOException {
        if (!"POST".equalsIgnoreCase(exchange.getRequestMethod())) {
            sendStatusOnly(exchange, 405);
            return;
        }
        ModifySurveyRequest request = gson.fromJson(readBody(exchange), ModifySurveyRequest.class);
        sendResult(exchange, presentation.modifySurvey(request));
    }

    /**
     * @brief Handles import of survey content from CSV files.
     * @param exchange the HTTP exchange containing request and response information.
     * @throws IOException if an I/O error occurs during request parsing or response.
     */
    private void handleSurveyImportContent(HttpExchange exchange) throws IOException {
        if (!"POST".equalsIgnoreCase(exchange.getRequestMethod())) {
            sendStatusOnly(exchange, 405);
            return;
        }
        ImportContentRequest request = gson.fromJson(readBody(exchange), ImportContentRequest.class);
        sendResult(exchange, presentation.importContent(request));
    }

    /**
     * @brief Retrieves the current admin context including selected survey information.
     * @param exchange the HTTP exchange containing request and response information.
     * @throws IOException if an I/O error occurs during response.
     */
    private void handleAdminContext(HttpExchange exchange) throws IOException {
        if (!"GET".equalsIgnoreCase(exchange.getRequestMethod())) {
            sendStatusOnly(exchange, 405);
            return;
        }
        sendResult(exchange, presentation.adminContext());
    }

    /**
     * @brief Handles survey deletion requests from the admin panel.
     * @param exchange the HTTP exchange containing request and response information.
     * @throws IOException if an I/O error occurs during request parsing or response.
     */
    private void handleAdminDelete(HttpExchange exchange) throws IOException {
        if (!"POST".equalsIgnoreCase(exchange.getRequestMethod())) {
            sendStatusOnly(exchange, 405);
            return;
        }
        DeleteSurveyRequest request = gson.fromJson(readBody(exchange), DeleteSurveyRequest.class);
        sendResult(exchange, presentation.deleteSurvey(request));
    }

    /**
     * @brief Handles question creation for the currently selected survey.
     * @param exchange the HTTP exchange containing request and response information.
     * @throws IOException if an I/O error occurs during request parsing or response.
     */
    private void handleAdminQuestionCreate(HttpExchange exchange) throws IOException {
        if (!"POST".equalsIgnoreCase(exchange.getRequestMethod())) {
            sendStatusOnly(exchange, 405);
            return;
        }
        CreateQuestionRequest request = gson.fromJson(readBody(exchange), CreateQuestionRequest.class);
        sendResult(exchange, presentation.createQuestion(request));
    }

    /**
     * @brief Handles updates to question weights in the selected survey.
     * @param exchange the HTTP exchange containing request and response information.
     * @throws IOException if an I/O error occurs during request parsing or response.
     */
    private void handleAdminQuestionWeight(HttpExchange exchange) throws IOException {
        if (!"POST".equalsIgnoreCase(exchange.getRequestMethod())) {
            sendStatusOnly(exchange, 405);
            return;
        }
        UpdateWeightRequest request = gson.fromJson(readBody(exchange), UpdateWeightRequest.class);
        sendResult(exchange, presentation.updateQuestionWeight(request));
    }

    /**
     * @brief Exports the current survey content (questions and responses) as CSV.
     * @param exchange the HTTP exchange containing request and response information.
     * @throws IOException if an I/O error occurs during response.
     */
    private void handleAdminExportContent(HttpExchange exchange) throws IOException {
        if (!"GET".equalsIgnoreCase(exchange.getRequestMethod())) {
            sendStatusOnly(exchange, 405);
            return;
        }
        sendResult(exchange, presentation.exportContent());
    }

    /**
     * @brief Retrieves all user responses for the currently selected survey.
     * @param exchange the HTTP exchange containing request and response information.
     * @throws IOException if an I/O error occurs during response.
     */
    private void handleAdminResponses(HttpExchange exchange) throws IOException {
        if (!"GET".equalsIgnoreCase(exchange.getRequestMethod())) {
            sendStatusOnly(exchange, 405);
            return;
        }
        sendResult(exchange, presentation.adminResponses());
    }

    /**
     * @brief Lists all existing clusters for the currently selected survey.
     * @param exchange the HTTP exchange containing request and response information.
     * @throws IOException if an I/O error occurs during response.
     */
    private void handleAdminClusters(HttpExchange exchange) throws IOException {
        if (!"GET".equalsIgnoreCase(exchange.getRequestMethod())) {
            sendStatusOnly(exchange, 405);
            return;
        }
        sendResult(exchange, presentation.adminClusters());
    }

    /**
     * @brief Handles cluster creation with specified algorithm and parameters.
     * @param exchange the HTTP exchange containing request and response information.
     * @throws IOException if an I/O error occurs during request parsing or response.
     */
    private void handleAdminClusterCreate(HttpExchange exchange) throws IOException {
        if (!"POST".equalsIgnoreCase(exchange.getRequestMethod())) {
            sendStatusOnly(exchange, 405);
            return;
        }
        ClusterCreateRequest request = gson.fromJson(readBody(exchange), ClusterCreateRequest.class);
        sendResult(exchange, presentation.createCluster(request));
    }

    /**
     * @brief Calculates and returns the optimal number of clusters (k) using the elbow method.
     * @param exchange the HTTP exchange containing request and response information.
     * @throws IOException if an I/O error occurs during request parsing or response.
     */
    private void handleAdminClusterOptimal(HttpExchange exchange) throws IOException {
        if (!"POST".equalsIgnoreCase(exchange.getRequestMethod())) {
            sendStatusOnly(exchange, 405);
            return;
        }
        ClusterActionRequest request = gson.fromJson(readBody(exchange), ClusterActionRequest.class);
        sendResult(exchange, presentation.clusterOptimalK(request));
    }

    /**
     * @brief Exports cluster assignments to CSV format.
     * @param exchange the HTTP exchange containing request and response information.
     * @throws IOException if an I/O error occurs during response.
     */
    private void handleAdminClusterExport(HttpExchange exchange) throws IOException {
        if (!"GET".equalsIgnoreCase(exchange.getRequestMethod())) {
            sendStatusOnly(exchange, 405);
            return;
        }
        Map<String, String> params = parseQueryParameters(exchange.getRequestURI().getRawQuery());
        ClusterActionRequest request = new ClusterActionRequest();
        request.setUuid(params.get("id"));
        sendResult(exchange, presentation.exportCluster(request));
    }

    /**
     * @brief Retrieves detailed information about a specific cluster including member statistics.
     * @param exchange the HTTP exchange containing request and response information.
     * @throws IOException if an I/O error occurs during response.
     */
    private void handleAdminClusterDetails(HttpExchange exchange) throws IOException {
        if (!"GET".equalsIgnoreCase(exchange.getRequestMethod())) {
            sendStatusOnly(exchange, 405);
            return;
        }
        Map<String, String> params = parseQueryParameters(exchange.getRequestURI().getRawQuery());
        ClusterActionRequest request = new ClusterActionRequest();
        request.setUuid(params.get("id"));
        sendResult(exchange, presentation.clusterDetails(request));
    }

    /**
     * @brief Generates and returns a PCA visualization image of the cluster distribution.
     * @param exchange the HTTP exchange containing request and response information.
     * @throws IOException if an I/O error occurs during response.
     */
    private void handleAdminClusterPca(HttpExchange exchange) throws IOException {
        if (!"GET".equalsIgnoreCase(exchange.getRequestMethod())) {
            sendStatusOnly(exchange, 405);
            return;
        }
        Map<String, String> params = parseQueryParameters(exchange.getRequestURI().getRawQuery());
        ClusterActionRequest request = new ClusterActionRequest();
        request.setUuid(params.get("id"));
        sendResult(exchange, presentation.clusterPcaImage(request));
    }

    /**
     * @brief Retrieves the response context for the currently selected survey.
     * @param exchange the HTTP exchange containing request and response information.
     * @throws IOException if an I/O error occurs during response.
     */
    private void handleRespondContext(HttpExchange exchange) throws IOException {
        if (!"GET".equalsIgnoreCase(exchange.getRequestMethod())) {
            sendStatusOnly(exchange, 405);
            return;
        }
        sendResult(exchange, presentation.respondContext());
    }

    /**
     * @brief Handles submission of user answers to survey questions.
     * @param exchange the HTTP exchange containing request and response information.
     * @throws IOException if an I/O error occurs during request parsing or response.
     */
    private void handleRespondAnswer(HttpExchange exchange) throws IOException {
        if (!"POST".equalsIgnoreCase(exchange.getRequestMethod())) {
            sendStatusOnly(exchange, 405);
            return;
        }
        RespondAnswerRequest request = gson.fromJson(readBody(exchange), RespondAnswerRequest.class);
        sendResult(exchange, presentation.respondAnswer(request));
    }

    /**
     * @brief Saves the current application state to persistent storage.
     * @param exchange the HTTP exchange containing request and response information.
     * @throws IOException if an I/O error occurs during save operation or response.
     */
    private void handleSave(HttpExchange exchange) throws IOException {
        if (!"POST".equalsIgnoreCase(exchange.getRequestMethod())) {
            sendStatusOnly(exchange, 405);
            return;
        }
        ControllerResult result = presentation.handleSave();
        sendResult(exchange, result);
    }

    /**
     * @brief Loads previously saved application state from persistent storage.
     * @param exchange the HTTP exchange containing request and response information.
     * @throws IOException if an I/O error occurs during load operation or response.
     */
    private void handleLoad(HttpExchange exchange) throws IOException {
        if (!"POST".equalsIgnoreCase(exchange.getRequestMethod())) {
            sendStatusOnly(exchange, 405);
            return;
        }
        ControllerResult result = presentation.handleLoad();
        sendResult(exchange, result);
    }

    /**
     * @brief Handles session exit and optionally shuts down the server.
     * @param exchange the HTTP exchange containing request and response information.
     * @throws IOException if an I/O error occurs during response.
     */
    private void handleExit(HttpExchange exchange) throws IOException {
        if (!"POST".equalsIgnoreCase(exchange.getRequestMethod())) {
            sendStatusOnly(exchange, 405);
            return;
        }
        ControllerResult result = presentation.exitSession();
        sendResult(exchange, result);
        if (result.shutdown()) {
            shutdown();
        }
    }

    /**
     * @brief Deprecated asynchronous shutdown method. Use shutdown() instead.
     * @deprecated This method is deprecated and should not be used.
     */
    @Deprecated
    private void shutdownAsync() {
        if (shuttingDown) {
            return;
        }
        shuttingDown = true;
        new Thread(() -> {
            try {
                Thread.sleep(200);
            } catch (InterruptedException ignored) {
                Thread.currentThread().interrupt();
            }
            if (httpServer != null) {
                httpServer.stop(0);
            }
            if (executor != null) {
                executor.shutdownNow();
            }
            System.exit(0);
        }, "server-shutdown").start();
    }

    /**
     * @brief Gracefully shuts down the HTTP server and executor service.
     */
    private void shutdown() {
        if (shuttingDown) return;
        shuttingDown = true;

        System.out.println("Stopping HTTP server...");

        if (httpServer != null) {
            httpServer.stop(0); // libera el puerto inmediatamente
        }

        if (executor != null) {
            executor.shutdownNow();
        }

        System.out.println("Server stopped.");
    }

    /**
     * @brief Reads and returns the entire request body as a UTF-8 string.
     * @param exchange the HTTP exchange containing the request body.
     * @return the request body as a string, or empty string if no body.
     * @throws IOException if an I/O error occurs while reading the body.
    */
    private String readBody(HttpExchange exchange) throws IOException {
        InputStream input = exchange.getRequestBody();
        if (input == null) {
            return "";
        }
        try (InputStreamReader reader = new InputStreamReader(input, StandardCharsets.UTF_8)) {
            StringBuilder sb = new StringBuilder();
            char[] buffer = new char[1024];
            int read;
            while ((read = reader.read(buffer)) != -1) {
                sb.append(buffer, 0, read);
            }
            return sb.toString();
        }
    }

    /**
     * @brief Sends a JSON response with the controller result.
     * @param exchange the HTTP exchange to send the response through.
     * @param result the controller result containing status code and response body.
     * @throws IOException if an I/O error occurs during response transmission.
     */
    private void sendResult(HttpExchange exchange, ControllerResult result) throws IOException {
        if (result == null) {
            sendStatusOnly(exchange, 500);
            return;
        }
        sendJson(exchange, result.statusCode(), result.body());
    }

    /**
     * @brief Sends a JSON response with specified status code and API response object.
     * @param exchange the HTTP exchange to send the response through.
     * @param statusCode the HTTP status code to send.
     * @param response the API response object to serialize as JSON.
     * @throws IOException if an I/O error occurs during response transmission.
     */
    private void sendJson(HttpExchange exchange, int statusCode, ApiResponse response) throws IOException {
        byte[] bytes = gson.toJson(response).getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "application/json; charset=UTF-8");
        exchange.sendResponseHeaders(statusCode, bytes.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bytes);
        }
    }

    /**
     * @brief Sends an HTTP response with only a status code and no body.
     * @param exchange the HTTP exchange to send the response through.
     * @param statusCode the HTTP status code to send.
     * @throws IOException if an I/O error occurs during response transmission.
     */
    private void sendStatusOnly(HttpExchange exchange, int statusCode) throws IOException {
        exchange.sendResponseHeaders(statusCode, -1);
        OutputStream os = exchange.getResponseBody();
        os.close();
    }

    /**
     * @brief Sends an HTTP 302 redirect response to the specified location.
     * @param exchange the HTTP exchange to send the response through.
     * @param location the URL to redirect to.
     * @throws IOException if an I/O error occurs during response transmission.
     */
    private void sendRedirect(HttpExchange exchange, String location) throws IOException {
        exchange.getResponseHeaders().set("Location", location);
        exchange.sendResponseHeaders(302, -1);
        OutputStream os = exchange.getResponseBody();
        os.close();
    }

    /**
     * @brief Serves a static file from the web root directory with appropriate content type.
     * @param exchange the HTTP exchange to send the file through.
     * @param relativePath the path of the file relative to the web root.
     * @param explicitContentType the content type to use, or null to auto-detect.
     * @throws IOException if an I/O error occurs or the file doesn't exist.
     */
    private void serveStaticFile(HttpExchange exchange, String relativePath, String explicitContentType) throws IOException {
        Path resolved = WEB_ROOT.resolve(relativePath).normalize();
        if (!resolved.startsWith(WEB_ROOT) || Files.notExists(resolved) || Files.isDirectory(resolved)) {
            sendStatusOnly(exchange, 404);
            return;
        }
        byte[] body = Files.readAllBytes(resolved);
        String contentType = explicitContentType != null ? explicitContentType : guessContentType(resolved);
        exchange.getResponseHeaders().set("Content-Type", contentType);
        exchange.sendResponseHeaders(200, body.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(body);
        }
    }

    /**
     * @brief Determines the MIME content type based on file extension.
     * @param file the file path to analyze.
     * @return the appropriate MIME content type string.
     */
    private String guessContentType(Path file) {
        String filename = file.getFileName().toString().toLowerCase();
        if (filename.endsWith(".html")) {
            return "text/html; charset=UTF-8";
        }
        if (filename.endsWith(".css")) {
            return "text/css; charset=UTF-8";
        }
        if (filename.endsWith(".js")) {
            return "application/javascript; charset=UTF-8";
        }
        if (filename.endsWith(".json")) {
            return "application/json; charset=UTF-8";
        }
        return "application/octet-stream";
    }

    /**
     * @brief Parses URL query parameters into a key-value map.
     * @param rawQuery the raw query string from the URL (after '?').
     * @return a map of parameter names to their decoded values.
     */
    private Map<String, String> parseQueryParameters(String rawQuery) {
        Map<String, String> params = new HashMap<>();
        if (rawQuery == null || rawQuery.isBlank()) {
            return params;
        }
        for (String pair : rawQuery.split("&")) {
            if (pair.isBlank()) {
                continue;
            }
            int separator = pair.indexOf('=');
            try {
                if (separator < 0) {
                    String key = URLDecoder.decode(pair, StandardCharsets.UTF_8);
                    params.put(key, "");
                } else {
                    String key = URLDecoder.decode(pair.substring(0, separator), StandardCharsets.UTF_8);
                    String value = URLDecoder.decode(pair.substring(separator + 1), StandardCharsets.UTF_8);
                    params.put(key, value);
                }
            } catch (IllegalArgumentException ignored) {
                // Ignore malformed pairs and continue processing others
            }
        }
        return params;
    }
}
