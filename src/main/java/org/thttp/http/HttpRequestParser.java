package org.thttp.http;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;

public class HttpRequestParser {
    public HttpRequest parse(InputStream inputStream) throws IOException, BadRequestException {
        BufferedReader reader = new BufferedReader(
                new InputStreamReader(inputStream, StandardCharsets.UTF_8)
        );

        String requestLine = reader.readLine();
        System.out.println("RequestLine: " + requestLine);

        if (requestLine == null || requestLine.isBlank()) {
            throw new BadRequestException("Received an empty HTTP request");
        }

        String[] requestLineParts = requestLine.split(" ");
        if (requestLineParts.length != 3) {
            throw new BadRequestException("Invalid HTTP request line: " + requestLine);
        }

        Map<String, String> headers = new LinkedHashMap<>();
        String headerLine;

        while ((headerLine = reader.readLine()) != null && !headerLine.isEmpty()) {
            parseHeaderLine(headerLine, headers);
        }

        String requestTarget = requestLineParts[1];
        String path = extractPath(requestTarget);
        Map<String, String> queryParameters = extractQueryParameters(requestTarget);

        logRequest(requestLineParts[0], path, requestLineParts[2], headers);

        return new HttpRequest(requestLineParts[0], path, requestLineParts[2], queryParameters, headers);
    }

    private String extractPath(String requestTarget) {
        int queryStartIndex = requestTarget.indexOf('?');
        if (queryStartIndex < 0) {
            return requestTarget;
        }

        return requestTarget.substring(0, queryStartIndex);
    }

    private Map<String, String> extractQueryParameters(String requestTarget) {
        Map<String, String> queryParameters = new HashMap<>();
        int queryStartIndex = requestTarget.indexOf('?');

        if (queryStartIndex < 0 || queryStartIndex == requestTarget.length() - 1) {
            return queryParameters;
        }

        String queryString = requestTarget.substring(queryStartIndex + 1);
        String[] pairs = queryString.split("&");

        for (String pair : pairs) {
            if (pair.isBlank()) {
                continue;
            }

            String[] keyValue = pair.split("=", 2);
            String key = decode(keyValue[0]);
            String value = keyValue.length == 2 ? decode(keyValue[1]) : "";
            queryParameters.put(key, value);
        }

        return queryParameters;
    }

    private String decode(String value) {
        return URLDecoder.decode(value, StandardCharsets.UTF_8);
    }

    private void parseHeaderLine(String headerLine, Map<String, String> headers) throws BadRequestException {
        int separatorIndex = headerLine.indexOf(':');
        if (separatorIndex <= 0) {
            throw new BadRequestException("Invalid header line: " + headerLine);
        }

        String name = headerLine.substring(0, separatorIndex).trim();
        String value = headerLine.substring(separatorIndex + 1).trim();
        headers.put(name, value);
    }

    private void logRequest(String method, String path, String version, Map<String, String> headers) {
        System.out.println("Request: " + method + " " + path + " " + version);
        for (Map.Entry<String, String> header : headers.entrySet()) {
            System.out.println("Request Header: " + header.getKey() + ": " + header.getValue());
        }
    }
}
