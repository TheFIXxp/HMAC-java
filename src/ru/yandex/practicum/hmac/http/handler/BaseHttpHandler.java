package ru.yandex.practicum.hmac.http.handler;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import ru.yandex.practicum.hmac.http.ErrorCodes;
import ru.yandex.practicum.hmac.http.StatusCode;
import ru.yandex.practicum.hmac.http.response.ErrorResponse;
import ru.yandex.practicum.hmac.util.GsonConstant;
import ru.yandex.practicum.hmac.util.HMACLogger;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Optional;
import java.util.logging.Level;
import java.util.logging.Logger;

public abstract class BaseHttpHandler implements HttpHandler {
    private static final String JSON_MIME_TYPE = "application/json;charset=utf-8";
    private static final String APPLICATION_JSON = "application/json";
    protected final Logger log = HMACLogger.getLogger(getClass());

    protected void sendResponse(HttpExchange exchange, StatusCode statusCode, String message) throws IOException {
        byte[] resp = message.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", JSON_MIME_TYPE);
        exchange.sendResponseHeaders(statusCode.getCode(), resp.length);
        exchange.getResponseBody().write(resp);
        exchange.close();
    }

    protected void sendErrorResponse(HttpExchange exchange, StatusCode statusCode, String message) throws IOException {
        ErrorResponse errorResponse = new ErrorResponse(message);
        sendResponse(exchange, statusCode, errorResponse);
        log.warning("HTTP " + statusCode.getCode() + " - " + message);
    }

    protected void sendResponse(HttpExchange exchange, StatusCode code, Object object) throws IOException {
        String json = GsonConstant.normal().toJson(object);
        sendResponse(exchange, code, json);
    }

    protected void sendResponse(HttpExchange exchange, Object object) throws IOException {
        sendResponse(exchange, StatusCode.OK, object);
    }

    protected void sendBadRequest(HttpExchange exchange, String message) throws IOException {
        sendErrorResponse(exchange, StatusCode.BAD_REQUEST, message);
    }

    protected void sendUnsupportedMediaType(HttpExchange exchange, String message) throws IOException {
        sendErrorResponse(exchange, StatusCode.UNSUPPORTED_MEDIA_TYPE, message);
    }

    protected void sendPayloadTooLarge(HttpExchange exchange, String message) throws IOException {
        sendErrorResponse(exchange, StatusCode.PAYLOAD_TOO_LARGE, message);
    }

    protected void sendMethodNotAllowed(HttpExchange exchange, String message) throws IOException {
        sendErrorResponse(exchange, StatusCode.METHOD_NOT_ALLOWED, message);
    }

    protected <T> T getBody(HttpExchange exchange, Class<T> clazz) throws IOException {
        return GsonConstant.normal().fromJson(new String(exchange.getRequestBody().readAllBytes(), StandardCharsets.UTF_8), clazz);
    }

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        String requestMethod = exchange.getRequestMethod();
        String contentType = Optional.ofNullable(exchange.getRequestHeaders().getFirst("Content-Type")).orElse("");
        if (!contentType.toLowerCase().startsWith(APPLICATION_JSON)) {
            sendUnsupportedMediaType(exchange, ErrorCodes.INVALID_MEDIA_TYPE);
            return;
        }

        try {
            log.info("Request: " + requestMethod + " " + exchange.getRequestURI().getPath());
            switch (requestMethod) {
                case "POST":
                    handlePost(exchange);
                    break;
                default:
                    sendMethodNotAllowed(exchange, ErrorCodes.METHOD_NOT_ALLOWED);
                    break;
            }
        } catch (IllegalArgumentException e) {
            sendBadRequest(exchange, e.getMessage());
            log.log(Level.INFO, "Bad request: %s".formatted(e.getMessage()));
        } catch (Exception e) {
            sendResponse(exchange, StatusCode.INTERNAL_SERVER_ERROR, "internal");
            log.log(Level.SEVERE, "Internal error handling request", e);
        }
    }


    public abstract void handlePost(HttpExchange exchange) throws IOException;


}
