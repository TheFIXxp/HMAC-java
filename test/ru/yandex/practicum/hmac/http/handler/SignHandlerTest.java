package ru.yandex.practicum.hmac.http.handler;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.yandex.practicum.hmac.http.ErrorCodes;
import ru.yandex.practicum.hmac.http.StatusCode;
import ru.yandex.practicum.hmac.http.request.SignRequest;
import ru.yandex.practicum.hmac.http.response.SignResponse;
import ru.yandex.practicum.hmac.util.Codec;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.*;

public class SignHandlerTest extends HanderTest {

    @Test
    @DisplayName("Sign: корректный msg -> возвращается подпись, которую можно проверить")
    public void sign_ValidMessage_ReturnsValidSignature() {
        String msg = "hello, world";

        HttpResponse<String> response = post(BASE_URL + "sign", new SignRequest(msg));

        assertEquals(StatusCode.OK.getCode(), response.statusCode());

        SignResponse body = getBody(response.body(), SignResponse.class);
        String signatureB64 = body.getSignature();

        assertNotNull(signatureB64);
        assertFalse(signatureB64.isBlank());

        byte[] sig = Codec.decode(signatureB64);
        byte[] data = msg.getBytes(StandardCharsets.UTF_8);

        boolean verified = hmacService.verify(data, sig);
        assertTrue(verified);
    }

    @Test
    @DisplayName("Sign: сообщение превышает максимальный размер -> 413 и msg_too_long")
    public void sign_MessageTooLong_ReturnsPayloadTooLargeWithError() {
        int limit = 1024 * 1024;
        String msg = "x".repeat(limit + 1);

        HttpResponse<String> response = post(BASE_URL + "sign", new SignRequest(msg));

        assertEquals(StatusCode.PAYLOAD_TOO_LARGE.getCode(), response.statusCode());
        String responseBody = response.body();
        assertTrue(responseBody.contains(ErrorCodes.MSG_TOO_LONG));
    }

    @Test
    @DisplayName("Sign: msg == null -> 400 и invalid_msg")
    public void sign_MissingMsg_ReturnsBadRequestWithInvalidMsg() {
        HttpResponse<String> response = post(BASE_URL + "sign", new SignRequest(null));

        assertEquals(StatusCode.BAD_REQUEST.getCode(), response.statusCode());
        String responseBody = response.body();
        assertTrue(responseBody.contains(ErrorCodes.INVALID_MSG));
    }

    @Test
    @DisplayName("Sign: msg пустой / blank -> 400 и invalid_msg")
    public void sign_BlankMsg_ReturnsBadRequestWithInvalidMsg() {
        String msg = "   ";

        HttpResponse<String> response = post(BASE_URL + "sign", new SignRequest(msg));

        assertEquals(StatusCode.BAD_REQUEST.getCode(), response.statusCode());
        String responseBody = response.body();
        assertTrue(responseBody.contains(ErrorCodes.INVALID_MSG));
    }

    @Test
    @DisplayName("Sign: неверный Content-Type -> 415 и invalid_media_type")
    public void sign_InvalidMediaType_ReturnsUnsupportedMediaType() throws IOException, InterruptedException {
        String msg = "hello";

        String body = """
                {
                  "msg": "%s"
                }
                """.formatted(msg);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + "sign"))
                .header("Content-Type", "text/plain")
                .POST(HttpRequest.BodyPublishers.ofString(body, StandardCharsets.UTF_8))
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));

        assertEquals(StatusCode.UNSUPPORTED_MEDIA_TYPE.getCode(), response.statusCode());
        String responseBody = response.body();
        assertTrue(responseBody.contains(ErrorCodes.INVALID_MEDIA_TYPE));
    }
}

