package ru.yandex.practicum.hmac.http;

import com.sun.net.httpserver.HttpServer;
import ru.yandex.practicum.hmac.HMACService;
import ru.yandex.practicum.hmac.http.handler.SignHandler;
import ru.yandex.practicum.hmac.http.handler.VerifyHandler;

import java.io.IOException;
import java.net.InetSocketAddress;

public class HMACHttpServer {
    private final HttpServer httpServer;
    private final int maxMsgSizeBytes;

    public HMACHttpServer(int port, int maxMsgSizeBytes) throws IOException {
        this.httpServer = HttpServer.create(new InetSocketAddress(port), 0);
        this.maxMsgSizeBytes = maxMsgSizeBytes;
    }

    public void registerContexts(HMACService hmacService) {
        httpServer.createContext("/verify", new VerifyHandler(hmacService, maxMsgSizeBytes));
        httpServer.createContext("/sign", new SignHandler(hmacService, maxMsgSizeBytes));
    }

    public void start() {
        httpServer.start();
    }

    public void stop() {
        httpServer.stop(0);
    }

}

