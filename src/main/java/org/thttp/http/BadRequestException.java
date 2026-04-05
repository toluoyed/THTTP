package org.thttp.http;

public class BadRequestException extends Exception {
    public BadRequestException(String message) {
        super(message);
    }
}
