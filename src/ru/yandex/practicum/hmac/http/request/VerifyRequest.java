package ru.yandex.practicum.hmac.http.request;

public class VerifyRequest {

    private final String msg;
    private final String signature;

    public VerifyRequest(String msg, String signature) {
        this.msg = msg;
        this.signature = signature;
    }

    public String getMsg() {
        return msg;
    }

    public String getSignature() {
        return signature;
    }

}

