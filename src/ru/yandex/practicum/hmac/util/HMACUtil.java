package ru.yandex.practicum.hmac.util;

import java.security.SecureRandom;
import java.util.Base64;

public class HMACUtil {

    public static String getRandomSecretBase64() {
        byte[] randomSecret = getRandomSecret();
        return Base64.getEncoder().encodeToString(randomSecret);
    }


    public static byte[] getRandomSecret() {
        SecureRandom random = new SecureRandom();
        byte[] bytes = new byte[32];
        random.nextBytes(bytes);
        return bytes;
    }

}
