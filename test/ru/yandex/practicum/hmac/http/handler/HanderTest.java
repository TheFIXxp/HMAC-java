package ru.yandex.practicum.hmac.http.handler;

import com.google.gson.Gson;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import ru.yandex.practicum.hmac.HMACService;
import ru.yandex.practicum.hmac.http.HMACHttpServer;
import ru.yandex.practicum.hmac.util.GsonConstant;
import ru.yandex.practicum.hmac.util.HMACUtil;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;

public abstract class HanderTest {

    public final int PORT = 8091;
    public HMACHttpServer server;
    public HttpClient client;
    public String BASE_URL = "http://localhost:" + PORT + "/";

    public HMACService hmacService;

    @BeforeEach
    public void setUp() throws IOException {
        server = new HMACHttpServer(PORT, 1024 * 1024);

        hmacService = new HMACService("HmacSHA256", HMACUtil.getRandomSecret());
        server.registerContexts(hmacService);

        server.start();
        client = HttpClient.newHttpClient();
    }

    @AfterEach
    public void shutDown() {
        server.stop();
    }

    protected <T> T getBody(String body, Class<T> clazz) {
        return GsonConstant.normal().fromJson(body, clazz);
    }

    protected HttpResponse<String> post(String url, Object object) {
        Gson gson = GsonConstant.normal();
        return post(url, gson.toJson(object));
    }

    protected HttpResponse<String> post(String url, String jsonBody) {
        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(jsonBody, StandardCharsets.UTF_8))
                    .build();

            return client.send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
