package org.thttp.http;

import java.io.IOException;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;

public class HttpResponseWriter {
    public void write(Writer writer, HttpResponse response) throws IOException {
        byte[] responseBodyBytes = response.getBody().getBytes(StandardCharsets.UTF_8);
        Map<String, String> headersToWrite = buildHeaders(response, responseBodyBytes.length);

        writer.write("HTTP/1.1 " + response.getStatusCode() + " " + response.getReasonPhrase() + "\r\n");
        System.out.println("Response: HTTP/1.1 " + response.getStatusCode() + " " + response.getReasonPhrase());

        for (Map.Entry<String, String> header : headersToWrite.entrySet()) {
            System.out.println("Response Header: " + header.getKey() + ": " + header.getValue());
            writer.write(header.getKey() + ": " + header.getValue() + "\r\n");
        }

        writer.write("\r\n");
        writer.write(response.getBody());
        writer.flush();
    }

    private Map<String, String> buildHeaders(HttpResponse response, int contentLength) {
        Map<String, String> headersToWrite = new LinkedHashMap<>();
        headersToWrite.put("Content-Type", response.getContentType());
        headersToWrite.put("Content-Length", Integer.toString(contentLength));
        headersToWrite.put("Connection", "close");
        headersToWrite.putAll(response.getHeaders());
        return headersToWrite;
    }
}
