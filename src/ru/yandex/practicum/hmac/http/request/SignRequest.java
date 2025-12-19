package ru.yandex.practicum.hmac.http.request;

import java.util.Objects;

public class SignRequest {

    private final String msg;

    public SignRequest(String msg) {
        this.msg = msg;
    }

    public String getMsg() {
        return msg;
    }
}
