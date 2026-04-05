package org.thttp.http;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

public class HttpRequest {
    private final String method;
    private final String path;
    private final String version;
    private final Map<String, String> queryParameters;
    private final Map<String, String> headers;
    private final Map<String, String> pathParameters;

    public HttpRequest(
            String method,
            String path,
            String version,
            Map<String, String> queryParameters,
            Map<String, String> headers
    ) {
        this(method, path, version, queryParameters, headers, Map.of());
    }

    public HttpRequest(
            String method,
            String path,
            String version,
            Map<String, String> queryParameters,
            Map<String, String> headers,
            Map<String, String> pathParameters
    ) {
        this.method = method;
        this.path = path;
        this.version = version;
        this.queryParameters = Collections.unmodifiableMap(new LinkedHashMap<>(queryParameters));
        this.headers = Collections.unmodifiableMap(new LinkedHashMap<>(headers));
        this.pathParameters = Collections.unmodifiableMap(new LinkedHashMap<>(pathParameters));
    }

    public String getMethod() {
        return method;
    }

    public String getPath() {
        return path;
    }

    public String getVersion() {
        return version;
    }

    public Map<String, String> getQueryParameters() {
        return queryParameters;
    }

    public String getQueryParameter(String key) {
        return queryParameters.get(key);
    }

    public Map<String, String> getHeaders() {
        return headers;
    }

    public String getHeader(String key) {
        return headers.get(key);
    }

    public Map<String, String> getPathParameters() {
        return pathParameters;
    }

    public String getPathParameter(String key) {
        return pathParameters.get(key);
    }

    public HttpRequest withPathParameters(Map<String, String> pathParameters) {
        return new HttpRequest(method, path, version, queryParameters, headers, pathParameters);
    }
}
