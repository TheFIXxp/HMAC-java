package ru.yandex.practicum.hmac.http.request;

public record VerifyRequest(String msg, String signature) {
}
