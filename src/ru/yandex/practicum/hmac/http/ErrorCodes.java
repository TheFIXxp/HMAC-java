package ru.yandex.practicum.hmac.http;

public class ErrorCodes {
    public static final String INVALID_MSG = "invalid_msg";
    public static final String MSG_TOO_LONG = "msg_too_long";
    public static final String INVALID_SIGNATURE = "invalid_signature";
    public static final String INVALID_SIGNATURE_FORMAT = "invalid_signature_format";
    public static final String INVALID_MEDIA_TYPE = "invalid_media_type";
    public static final String METHOD_NOT_ALLOWED = "method_not_allowed";

    private ErrorCodes() {
    }
}
