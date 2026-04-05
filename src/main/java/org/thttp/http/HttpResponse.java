package org.thttp.http;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

public class HttpResponse {
    private final int statusCode;
    private final String reasonPhrase;
    private final String contentType;
    private final String body;
    private final Map<String, String> headers;

    public HttpResponse(int statusCode, String reasonPhrase, String contentType, String body) {
        this(statusCode, reasonPhrase, contentType, body, Map.of());
    }

    public HttpResponse(
            int statusCode,
            String reasonPhrase,
            String contentType,
            String body,
            Map<String, String> headers
    ) {
        this.statusCode = statusCode;
        this.reasonPhrase = reasonPhrase;
        this.contentType = contentType;
        this.body = body;
        this.headers = Collections.unmodifiableMap(new LinkedHashMap<>(headers));
    }

    public int getStatusCode() {
        return statusCode;
    }

    public String getReasonPhrase() {
        return reasonPhrase;
    }

    public String getContentType() {
        return contentType;
    }

    public String getBody() {
        return body;
    }

    public Map<String, String> getHeaders() {
        return headers;
    }
}
