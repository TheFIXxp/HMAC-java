package ru.yandex.practicum.hmac.config;


public class HMACConfig {
    private String hmacAlg = "HmacSHA256";
    private String secret = "";
    private int listenPort = 8080;
    private int maxMsgSizeBytes;

    public HMACConfig(String hmacAlg, String secret, int listenPort, int maxMsgSizeBytes) {
        this.hmacAlg = hmacAlg;
        this.secret = secret;
        this.listenPort = listenPort;
        this.maxMsgSizeBytes = maxMsgSizeBytes;
    }

    public String getHmacAlg() {
        return hmacAlg;
    }

    public void setHmacAlg(String hmacAlg) {
        this.hmacAlg = hmacAlg;
    }

    public String getSecret() {
        return secret;
    }

    public void setSecret(String secret) {
        this.secret = secret;
    }

    public int getListenPort() {
        return listenPort;
    }

    public void setListenPort(int listenPort) {
        this.listenPort = listenPort;
    }

    public int getMaxMsgSizeBytes() {
        return maxMsgSizeBytes;
    }

    public void setMaxMsgSizeBytes(int maxMsgSizeBytes) {
        this.maxMsgSizeBytes = maxMsgSizeBytes;
    }


    public void validate() {
        if (secret == null || secret.isBlank()) {
            throw new IllegalArgumentException("Config error: 'secret' must not be empty");
        }

        byte[] keyBytes;
        try {
            keyBytes = java.util.Base64.getDecoder().decode(secret);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Config error: 'secret' must be a valid Base64 string", e);
        }

        if (keyBytes.length < 16) {
            throw new IllegalArgumentException("Config error: 'secret' is too short; provide at least 16 bytes (128 bits)");
        }

        if (listenPort <= 0 || listenPort > 65535) {
            throw new IllegalArgumentException("Config error: 'listenPort' must be within 1..65535");
        }
        if (maxMsgSizeBytes <= 0) {
            throw new IllegalArgumentException("Config error: 'maxMsgSizeBytes' must be > 0");
        }
    }
}