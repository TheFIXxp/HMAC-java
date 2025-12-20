package ru.yandex.practicum.hmac.util;

import java.util.Base64;
import java.util.regex.Pattern;

public final class Codec {

    private static final Pattern BASE64URL_PATTERN = Pattern.compile("^[A-Za-z0-9_-]+$");

    public static String encode(byte[] sig) {
        return Base64.getUrlEncoder()
                .withoutPadding()
                .encodeToString(sig);
    }

    public static byte[] decode(String b64url) {
        return Base64.getUrlDecoder().decode(b64url);
    }

    public static boolean isBase64Url(String value) {
        if (value == null || value.isEmpty()) {
            return false;
        }

        return BASE64URL_PATTERN.matcher(value).matches();
    }


}
