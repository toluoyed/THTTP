package org.thttp.server;

import org.thttp.http.BadRequestException;
import org.thttp.http.HttpRequest;
import org.thttp.http.HttpRequestParser;
import org.thttp.http.HttpResponse;
import org.thttp.http.HttpResponseWriter;
import org.thttp.router.Router;

import java.io.BufferedWriter;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStreamWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.nio.charset.StandardCharsets;
import java.util.Set;

public class THttpServer {
    private static final Set<String> ALLOWED_SORT_FIELDS = Set.of("name", "price", "createdAt");
    private static final Set<String> ALLOWED_ORDER_VALUES = Set.of("asc", "desc");

    private final int port;
    private final HttpRequestParser requestParser;
    private final HttpResponseWriter responseWriter;
    private final Router router;
    private boolean running;
    private ServerSocket serverSocket;

    public THttpServer(int port) {
        this.port = port;
        this.requestParser = new HttpRequestParser();
        this.responseWriter = new HttpResponseWriter();
        this.router = new Router();
        registerRoutes();
    }

    public void start() throws IOException {
        serverSocket = new ServerSocket(port);
        running = true;

        System.out.println("THttpServer listening on port " + port);

        while (running) {
            try {
                Socket clientSocket = serverSocket.accept();
                handleClient(clientSocket);
            } catch (IOException exception) {
                if (running) {
                    throw exception;
                }
            }
        }
    }

    public void stop() throws IOException {
        running = false;

        if (serverSocket != null && !serverSocket.isClosed()) {
            System.out.println("Closing Socket at port: " + port);
            serverSocket.close();
        }
    }

    private void handleClient(Socket clientSocket) throws IOException {
        try (InputStream inputStream = clientSocket.getInputStream();
             BufferedWriter writer = new BufferedWriter(
                     new OutputStreamWriter(clientSocket.getOutputStream(), StandardCharsets.UTF_8))) {
            HttpResponse response;

            try {
                HttpRequest request = requestParser.parse(inputStream);
                response = router.route(request);
            } catch (BadRequestException exception) {
                response = badRequestResponse(exception.getMessage());
            }

            responseWriter.write(writer, response);
        } finally {
            clientSocket.close();
        }
    }

    private void registerRoutes() {
        router.addRoute(
                "GET",
                "/",
                request -> new HttpResponse(200, "OK", "text/plain; charset=UTF-8", "Welcome to THttpServer")
        );
        router.addRoute(
                "GET",
                "/hello",
                request -> new HttpResponse(200, "OK", "text/plain; charset=UTF-8", "Hello from THttpServer")
        );
        router.addRoute(
                "GET",
                "/products",
                request -> {
                    String sortBy = request.getQueryParameter("sortBy");
                    String order = request.getQueryParameter("order");
                    String limit = request.getQueryParameter("limit");
                    validateProductsQuery(sortBy, order, limit);

                    String responseBody = "Products endpoint\n"
                            + "sortBy=" + defaultValue(sortBy, "createdAt") + "\n"
                            + "order=" + defaultValue(order, "asc") + "\n"
                            + "limit=" + defaultValue(limit, "20");

                    return new HttpResponse(200, "OK", "text/plain; charset=UTF-8", responseBody);
                }
        );
        router.addRoute(
                "GET",
                "/products/{productId}",
                request -> new HttpResponse(
                        200,
                        "OK",
                        "text/plain; charset=UTF-8",
                        "Product details for productId=" + request.getPathParameter("productId")
                )
        );
        router.addRoute(
                "GET",
                "/products/{productId}/reviews/{reviewId}",
                request -> new HttpResponse(
                        200,
                        "OK",
                        "text/plain; charset=UTF-8",
                        "Review details for productId="
                                + request.getPathParameter("productId")
                                + ", reviewId="
                                + request.getPathParameter("reviewId")
                )
        );
    }

    private String defaultValue(String value, String defaultValue) {
        if (value == null || value.isBlank()) {
            return defaultValue;
        }

        return value;
    }

    private void validateProductsQuery(String sortBy, String order, String limit) throws BadRequestException {
        if (sortBy != null && !sortBy.isBlank() && !ALLOWED_SORT_FIELDS.contains(sortBy)) {
            throw new BadRequestException("Invalid sortBy value. Allowed values: " + ALLOWED_SORT_FIELDS);
        }

        if (order != null && !order.isBlank() && !ALLOWED_ORDER_VALUES.contains(order)) {
            throw new BadRequestException("Invalid order value. Allowed values: " + ALLOWED_ORDER_VALUES);
        }

        if (limit == null || limit.isBlank()) {
            return;
        }

        try {
            int parsedLimit = Integer.parseInt(limit);
            if (parsedLimit <= 0) {
                throw new BadRequestException("limit must be a positive integer");
            }
        } catch (NumberFormatException exception) {
            throw new BadRequestException("limit must be a positive integer");
        }
    }

    private HttpResponse badRequestResponse(String message) {
        return new HttpResponse(400, "Bad Request", "text/plain; charset=UTF-8", message);
    }
}
