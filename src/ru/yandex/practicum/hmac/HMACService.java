package ru.yandex.practicum.hmac;

import ru.yandex.practicum.hmac.config.HMACConfig;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.security.InvalidKeyException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Base64;

public class HMACService {

    private final Mac mac;

    public HMACService(String alg, byte[] secret) {
        try {
            this.mac = Mac.getInstance(alg);
            SecretKeySpec keySpec = new SecretKeySpec(secret, alg);
            this.mac.init(keySpec);
        } catch (NoSuchAlgorithmException | InvalidKeyException e) {
            throw new IllegalStateException("Failed to init HMACService", e);
        }
    }

    public HMACService(HMACConfig config) {
        this(config.getHmacAlg(), Base64.getDecoder().decode(config.getSecret()));
    }


    public byte[] sign(byte[] data) {
        return mac.doFinal(data);
    }

    public boolean verify(byte[] data, byte[] signature) {
        byte[] calculatedSignature = sign(data);
        return MessageDigest.isEqual(signature, calculatedSignature);
    }
}
