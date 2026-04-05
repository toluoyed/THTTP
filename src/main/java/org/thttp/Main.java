package org.thttp;

import org.thttp.server.THttpServer;

import java.io.IOException;

public class Main {
    public static void main(String[] args) throws IOException {

        System.out.println("Starting the server");
        THttpServer httpServer = new THttpServer(8080);
        httpServer.start();



    }
}