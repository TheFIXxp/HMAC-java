package ru.yandex.practicum.hmac.config;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Base64;

import static org.junit.jupiter.api.Assertions.*;

public class FileConfigStorageTest {

    @TempDir
    Path tempDir;

    @Test
    @DisplayName("FileConfigStorage: read() при отсутствии файла создаёт дефолтный конфиг и файл")
    public void read_WhenFileMissing_CreatesDefaultConfigAndFile() {
        Path configPath = tempDir.resolve("config.json");
        FileConfigStorage storage = new FileConfigStorage(configPath);

        HMACConfig config = storage.read();

        assertTrue(Files.exists(configPath));
        assertNotNull(config);

        assertEquals("HmacSHA256", config.getHmacAlg());
        assertEquals(8080, config.getListenPort());
        assertEquals(1024 * 1024, config.getMaxMsgSizeBytes());

        assertNotNull(config.getSecret());
        assertFalse(config.getSecret().isBlank());

        assertDoesNotThrow(config::validate);
    }

    @Test
    @DisplayName("FileConfigStorage: write() записывает конфиг, read() читает те же данные")
    public void writeThenRead_PreservesConfig() {
        Path configPath = tempDir.resolve("config.json");
        FileConfigStorage storage = new FileConfigStorage(configPath);

        String secretBase64 = Base64.getEncoder().encodeToString(new byte[32]);
        HMACConfig original = new HMACConfig("HmacSHA512", secretBase64, 9090, 2048);

        storage.write(original);

        assertTrue(Files.exists(configPath));

        HMACConfig loaded = storage.read();

        assertEquals(original.getHmacAlg(), loaded.getHmacAlg());
        assertEquals(original.getSecret(), loaded.getSecret());
        assertEquals(original.getListenPort(), loaded.getListenPort());
        assertEquals(original.getMaxMsgSizeBytes(), loaded.getMaxMsgSizeBytes());
    }


}

