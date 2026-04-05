package org.thttp.router;

import org.thttp.http.BadRequestException;
import org.thttp.http.HttpRequest;
import org.thttp.http.HttpResponse;

@FunctionalInterface
public interface RouteHandler {
    HttpResponse handle(HttpRequest request) throws BadRequestException;
}
