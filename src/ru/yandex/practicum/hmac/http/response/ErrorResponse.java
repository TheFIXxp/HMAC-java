package ru.yandex.practicum.hmac.http.response;

public class ErrorResponse {
    private final String error;

    public String getError() {
        return error;
    }

    public ErrorResponse(String error) {
        this.error = error;
    }
}
