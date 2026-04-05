package org.thttp.router;

import org.junit.jupiter.api.Test;
import org.thttp.http.BadRequestException;
import org.thttp.http.HttpRequest;
import org.thttp.http.HttpResponse;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class RouterTest {

    @Test
    void shouldRouteExactMethodAndPathMatch() throws BadRequestException {
        Router router = new Router();
        router.addRoute("GET", "/hello", request -> responseWithBody("hello"));

        HttpResponse response = router.route(request("GET", "/hello"));

        assertEquals(200, response.getStatusCode());
        assertEquals("hello", response.getBody());
    }

    @Test
    void shouldReturn404WhenMethodDoesNotMatch() throws BadRequestException {
        Router router = new Router();
        router.addRoute("GET", "/hello", request -> responseWithBody("hello"));

        HttpResponse response = router.route(request("POST", "/hello"));

        assertEquals(404, response.getStatusCode());
        assertEquals("Route not found for POST /hello", response.getBody());
    }

    @Test
    void shouldPreferStaticRouteOverParameterizedRoute() throws BadRequestException {
        Router router = new Router();
        router.addRoute("GET", "/products/{productId}", request -> responseWithBody("parameter"));
        router.addRoute("GET", "/products/special", request -> responseWithBody("static"));

        HttpResponse response = router.route(request("GET", "/products/special"));

        assertEquals(200, response.getStatusCode());
        assertEquals("static", response.getBody());
    }

    @Test
    void shouldExtractSinglePathParameter() throws BadRequestException {
        Router router = new Router();
        router.addRoute(
                "GET",
                "/products/{productId}",
                request -> responseWithBody(request.getPathParameter("productId"))
        );

        HttpResponse response = router.route(request("GET", "/products/123"));

        assertEquals(200, response.getStatusCode());
        assertEquals("123", response.getBody());
    }

    @Test
    void shouldExtractHierarchicalPathParameters() throws BadRequestException {
        Router router = new Router();
        router.addRoute(
                "GET",
                "/products/{productId}/reviews/{reviewId}",
                request -> responseWithBody(
                        request.getPathParameter("productId") + ":" + request.getPathParameter("reviewId")
                )
        );

        HttpResponse response = router.route(request("GET", "/products/123/reviews/9"));

        assertEquals(200, response.getStatusCode());
        assertEquals("123:9", response.getBody());
    }

    @Test
    void shouldNormalizeTrailingSlashWhenMatchingRoutes() throws BadRequestException {
        Router router = new Router();
        router.addRoute(
                "GET",
                "/products/{productId}",
                request -> responseWithBody(request.getPathParameter("productId"))
        );

        HttpResponse response = router.route(request("GET", "/products/123/"));

        assertEquals(200, response.getStatusCode());
        assertEquals("123", response.getBody());
    }

    @Test
    void shouldReturn404WhenNoRouteMatches() throws BadRequestException {
        Router router = new Router();
        router.addRoute("GET", "/hello", request -> responseWithBody("hello"));

        HttpResponse response = router.route(request("GET", "/unknown"));

        assertEquals(404, response.getStatusCode());
        assertEquals("Route not found for GET /unknown", response.getBody());
    }

    private HttpRequest request(String method, String path) {
        return new HttpRequest(method, path, "HTTP/1.1", Map.of(), Map.of());
    }

    private HttpResponse responseWithBody(String body) {
        return new HttpResponse(200, "OK", "text/plain; charset=UTF-8", body);
    }
}
