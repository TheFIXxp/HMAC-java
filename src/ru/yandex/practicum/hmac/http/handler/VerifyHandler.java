package ru.yandex.practicum.hmac.http.handler;

import com.sun.net.httpserver.HttpExchange;
import ru.yandex.practicum.hmac.HMACService;
import ru.yandex.practicum.hmac.http.ErrorCodes;
import ru.yandex.practicum.hmac.http.request.VerifyRequest;
import ru.yandex.practicum.hmac.http.response.VerifyResponse;
import ru.yandex.practicum.hmac.util.Codec;
import ru.yandex.practicum.hmac.util.HMACLogger;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.logging.Logger;

public class VerifyHandler extends BaseHttpHandler {

    private final HMACService hmacService;
    private final int maxMsgSizeBytes;
    private final Logger logger = HMACLogger.getLogger(VerifyHandler.class);

    public VerifyHandler(HMACService hmacService, int maxMsgSizeBytes) {
        this.hmacService = hmacService;
        this.maxMsgSizeBytes = maxMsgSizeBytes;
    }

    @Override
    public void handlePost(HttpExchange exchange) throws IOException {
        VerifyRequest request = getBody(exchange, VerifyRequest.class);

        String msg = request.getMsg();
        String signature = request.getSignature();

        if (msg == null || msg.isBlank()) {
            throw new IllegalArgumentException(ErrorCodes.INVALID_MSG);
        }

        byte[] data = msg.getBytes(StandardCharsets.UTF_8);
        if (data.length > maxMsgSizeBytes) {
            sendPayloadTooLarge(exchange, ErrorCodes.MSG_TOO_LONG);
            logger.info("Verify rejected: msgLen=%s, limit=%s)".formatted(data.length, maxMsgSizeBytes));
            return;
        }

        if (signature == null || signature.isBlank()) {
            throw new IllegalArgumentException(ErrorCodes.INVALID_SIGNATURE);
        }

        if (!Codec.isBase64Url(signature)) {
            throw new IllegalArgumentException(ErrorCodes.INVALID_SIGNATURE_FORMAT);
        }

        byte[] sig = Codec.decode(signature);

        boolean isVerified = hmacService.verify(data, sig);

        sendResponse(exchange, new VerifyResponse(isVerified));
        logger.info("Verify ok: msgLen=%s, sigLen=%s, verified=%s".formatted(data.length, sig.length,isVerified));
    }
}
