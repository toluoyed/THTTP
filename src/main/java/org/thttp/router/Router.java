package org.thttp.router;

import org.thttp.http.BadRequestException;
import org.thttp.http.HttpRequest;
import org.thttp.http.HttpResponse;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class Router {
    private final List<Route> routes = new ArrayList<>();

    public void addRoute(String method, String path, RouteHandler handler) {
        routes.add(new Route(method, normalizePath(path), handler));
        routes.sort(Comparator.comparingInt(Route::parameterCount));
    }

    public HttpResponse route(HttpRequest request) throws BadRequestException {
        String normalizedRequestPath = normalizePath(request.getPath());

        for (Route route : routes) {
            if (!route.getMethod().equals(request.getMethod())) {
                continue;
            }

            Map<String, String> pathParameters = matchPath(route.getPath(), normalizedRequestPath);
            if (pathParameters == null) {
                continue;
            }

            return route.getHandler().handle(request.withPathParameters(pathParameters));
        }

        return new HttpResponse(
                404,
                "Not Found",
                "text/plain; charset=UTF-8",
                "Route not found for " + request.getMethod() + " " + request.getPath()
        );
    }

    private Map<String, String> matchPath(String routePath, String requestPath) {
        List<String> routeSegments = splitPath(routePath);
        List<String> requestSegments = splitPath(requestPath);

        if (routeSegments.size() != requestSegments.size()) {
            return null;
        }

        Map<String, String> pathParameters = new LinkedHashMap<>();

        for (int index = 0; index < routeSegments.size(); index++) {
            String routeSegment = routeSegments.get(index);
            String requestSegment = requestSegments.get(index);

            if (isPathParameter(routeSegment)) {
                pathParameters.put(extractParameterName(routeSegment), requestSegment);
                continue;
            }

            if (!routeSegment.equals(requestSegment)) {
                return null;
            }
        }

        return pathParameters;
    }

    private boolean isPathParameter(String segment) {
        return segment.startsWith("{") && segment.endsWith("}") && segment.length() > 2;
    }

    private String extractParameterName(String parameterSegment) {
        return parameterSegment.substring(1, parameterSegment.length() - 1);
    }

    private List<String> splitPath(String path) {
        if ("/".equals(path)) {
            return List.of();
        }

        return List.of(path.substring(1).split("/")).stream()
                .filter(segment -> !segment.isBlank())
                .collect(Collectors.toList());
    }

    private String normalizePath(String path) {
        if (path == null || path.isBlank()) {
            return "/";
        }

        String normalizedPath = path.trim();
        if (!normalizedPath.startsWith("/")) {
            normalizedPath = "/" + normalizedPath;
        }

        while (normalizedPath.length() > 1 && normalizedPath.endsWith("/")) {
            normalizedPath = normalizedPath.substring(0, normalizedPath.length() - 1);
        }

        return normalizedPath;
    }

    private static final class Route {
        private final String method;
        private final String path;
        private final RouteHandler handler;

        private Route(String method, String path, RouteHandler handler) {
            this.method = method;
            this.path = path;
            this.handler = handler;
        }

        private String getMethod() {
            return method;
        }

        private String getPath() {
            return path;
        }

        private RouteHandler getHandler() {
            return handler;
        }

        private int parameterCount() {
            return (int) List.of(path.substring(1).split("/")).stream()
                    .filter(segment -> segment.startsWith("{") && segment.endsWith("}"))
                    .count();
        }
    }
}
