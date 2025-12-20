package ru.yandex.practicum.hmac.http.handler;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import ru.yandex.practicum.hmac.http.ErrorCodes;
import ru.yandex.practicum.hmac.http.StatusCode;
import ru.yandex.practicum.hmac.http.request.VerifyRequest;
import ru.yandex.practicum.hmac.http.response.VerifyResponse;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.Base64;

import static org.junit.jupiter.api.Assertions.*;

public class VerifyHandlerTest extends HanderTest {

    private String signMessage(String msg) {
        byte[] data = msg.getBytes(StandardCharsets.UTF_8);

        byte[] sig = hmacService.sign(data);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(sig);
    }

    @Test
    @DisplayName("Verify: корректный msg и подпись -> ok=true")
    public void verify_ValidMessageAndSignature_ReturnsOkTrue() {
        String msg = "hello, world";
        String signature = signMessage(msg);

        HttpResponse<String> response = post(BASE_URL + "verify", new VerifyRequest(msg, signature));

        assertEquals(200, response.statusCode());
        VerifyResponse responseBody = getBody(response.body(), VerifyResponse.class);
        assertTrue(responseBody.isOk());
    }

    @Test
    @DisplayName("Verify: msg корректен, подпись неправильная (но валидный формат) -> ok=false")
    public void verify_InvalidSignature_ReturnsOkFalse() {
        String msg = "hello, world";
        String badSignature = signMessage(msg + "something else");

        HttpResponse<String> response = post(BASE_URL + "verify", new VerifyRequest(msg, badSignature));

        assertEquals(200, response.statusCode());
        VerifyResponse responseBody = getBody(response.body(), VerifyResponse.class);
        assertFalse(responseBody.isOk());
    }

    @Test
    @DisplayName("Verify: сообщение превышает максимальный размер -> 413 и msg_too_long")
    public void verify_MessageTooLong_ReturnsPayloadTooLargeWithError() {
        int limit = 1024 * 1024;
        String msg = "x".repeat(limit + 1);
        String signature = signMessage(msg);

        HttpResponse<String> response = post(BASE_URL + "verify", new VerifyRequest(msg, signature));

        assertEquals(StatusCode.PAYLOAD_TOO_LARGE.getCode(), response.statusCode());
        String responseBody = response.body();
        assertTrue(responseBody.contains(ErrorCodes.MSG_TOO_LONG));
    }

    @Test
    @DisplayName("Verify: msg == null / отсутствует -> 400 и invalid_msg")
    public void verify_MissingMsg_ReturnsBadRequestWithInvalidMsg() {
        String signature = signMessage("anything");

        HttpResponse<String> response = post(BASE_URL + "verify", new VerifyRequest(null, signature));

        assertEquals(StatusCode.BAD_REQUEST.getCode(), response.statusCode());
        String responseBody = response.body();
        assertTrue(responseBody.contains(ErrorCodes.INVALID_MSG));
    }

    @Test
    @DisplayName("Verify: msg пустой / blank -> 400 и invalid_msg")
    public void verify_BlankMsg_ReturnsBadRequestWithInvalidMsg() {
        String msg = "   ";
        String signature = signMessage("anything");

        HttpResponse<String> response = post(BASE_URL + "verify", new VerifyRequest(msg, signature));

        assertEquals(StatusCode.BAD_REQUEST.getCode(), response.statusCode());
        String responseBody = response.body();
        assertTrue(responseBody.contains(ErrorCodes.INVALID_MSG));
    }

    @Test
    @DisplayName("Verify: signature == null / отсутствует -> 400 и invalid_signature")
    public void verify_MissingSignature_ReturnsBadRequestWithInvalidSignature() {
        String msg = "hello";

        HttpResponse<String> response = post(BASE_URL + "verify", new VerifyRequest(msg, null));

        assertEquals(StatusCode.BAD_REQUEST.getCode(), response.statusCode());
        String responseBody = response.body();
        assertTrue(responseBody.contains(ErrorCodes.INVALID_SIGNATURE));
    }

    @Test
    @DisplayName("Verify: signature пустая / blank -> 400 и invalid_signature")
    public void verify_BlankSignature_ReturnsBadRequestWithInvalidSignature() {
        String msg = "hello";
        String signature = "   ";

        HttpResponse<String> response = post(BASE_URL + "verify", new VerifyRequest(msg, signature));

        assertEquals(StatusCode.BAD_REQUEST.getCode(), response.statusCode());
        String responseBody = response.body();
        assertTrue(responseBody.contains(ErrorCodes.INVALID_SIGNATURE));
    }

    @Test
    @DisplayName("Verify: подпись не в Base64 URL формате -> 400 и invalid_signature_format")
    public void verify_InvalidSignatureFormat_ReturnsBadRequestWithFormatError() {
        String msg = "hello";
        String badFormatSignature = "not_base64_url!!";

        HttpResponse<String> response = post(BASE_URL + "verify", new VerifyRequest(msg, badFormatSignature));

        assertEquals(StatusCode.BAD_REQUEST.getCode(), response.statusCode());
        String responseBody = response.body();
        assertTrue(responseBody.contains(ErrorCodes.INVALID_SIGNATURE_FORMAT));
    }

    @Test
    @DisplayName("Verify: неверный Content-Type -> 400 и invalid_media_type")
    public void verify_InvalidMediaType_ReturnsBadRequestWithInvalidMediaType() throws IOException, InterruptedException {
        String msg = "hello";
        String signature = signMessage(msg);

        String body = """
                {
                  "msg": "%s",
                  "signature": "%s"
                }
                """.formatted(msg, signature);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(BASE_URL + "verify"))
                .header("Content-Type", "text/plain")
                .POST(HttpRequest.BodyPublishers.ofString(body, StandardCharsets.UTF_8))
                .build();

        HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));

        assertEquals(StatusCode.UNSUPPORTED_MEDIA_TYPE.getCode(), response.statusCode());
        String responseBody = response.body();
        assertTrue(responseBody.contains(ErrorCodes.INVALID_MEDIA_TYPE));
    }
}
