package ru.yandex.practicum.hmac.config;

import ru.yandex.practicum.hmac.util.GsonConstant;
import ru.yandex.practicum.hmac.util.HMACUtil;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;

public record FileConfigStorage(Path configPath) {


    public FileConfigStorage() {
        this(Paths.get("config.json"));
    }

    public void write(HMACConfig config) {
        try {
            String jsonConfig = GsonConstant.pretty().toJson(config);
            Files.writeString(configPath, jsonConfig, StandardOpenOption.CREATE);
        } catch (IOException e) {
            throw new RuntimeException("Failed to save config", e);
        }
    }

    public HMACConfig read() {
        try {
            if (!Files.exists(configPath)) {
                String randomSecret = HMACUtil.getRandomSecretBase64();

                HMACConfig defaultConfig = new HMACConfig("HmacSHA256",
                                                          randomSecret,
                                                          8080,
                                                          1024 * 1024);
                write(defaultConfig);
                return defaultConfig;
            }
            String jsonConfig = Files.readString(configPath);
            return GsonConstant.pretty().fromJson(jsonConfig, HMACConfig.class);
        } catch (IOException e) {
            throw new RuntimeException("Failed to load config", e);
        }
    }
}
