package ru.yandex.practicum.hmac.http.handler;

import com.sun.net.httpserver.HttpExchange;
import ru.yandex.practicum.hmac.HMACService;
import ru.yandex.practicum.hmac.http.ErrorCodes;
import ru.yandex.practicum.hmac.http.request.SignRequest;
import ru.yandex.practicum.hmac.http.response.SignResponse;
import ru.yandex.practicum.hmac.util.Codec;
import ru.yandex.practicum.hmac.util.HMACLogger;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.logging.Logger;

public class SignHandler extends BaseHttpHandler {

    private final HMACService hmacService;
    private final int maxMsgSizeBytes;
    private final Logger logger = HMACLogger.getLogger(SignHandler.class);

    public SignHandler(HMACService hmacService, int maxMsgSizeBytes) {
        this.hmacService = hmacService;
        this.maxMsgSizeBytes = maxMsgSizeBytes;
    }

    @Override
    public void handlePost(HttpExchange exchange) throws IOException {
        SignRequest request = getBody(exchange, SignRequest.class);

        String msg = request.getMsg();

        if (msg == null || msg.isBlank()) {
            throw new IllegalArgumentException(ErrorCodes.INVALID_MSG);
        }

        byte[] msgBytes = msg.getBytes(StandardCharsets.UTF_8);
        if (msgBytes.length > maxMsgSizeBytes) {
            sendPayloadTooLarge(exchange, ErrorCodes.MSG_TOO_LONG);
            logger.info("Sign rejected: msgLen=%s, limit=%s".formatted(msgBytes.length, maxMsgSizeBytes));
            return;
        }

        byte[] signature = hmacService.sign(msgBytes);

        String signatureB64Url = Codec.encode(signature);

        sendResponse(exchange, new SignResponse(signatureB64Url));
        logger.info("Sign ok: msgLen=%s, sigLen=%s".formatted(msgBytes.length, signature.length) );
    }
}
