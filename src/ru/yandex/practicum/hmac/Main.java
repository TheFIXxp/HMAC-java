package ru.yandex.practicum.hmac;

import ru.yandex.practicum.hmac.config.FileConfigStorage;
import ru.yandex.practicum.hmac.config.HMACConfig;
import ru.yandex.practicum.hmac.http.HMACHttpServer;
import ru.yandex.practicum.hmac.util.HMACLogger;
import ru.yandex.practicum.hmac.util.HMACUtil;

import java.io.IOException;
import java.util.logging.Logger;

public class Main {
    public static void main(String[] args) throws IOException {
        Logger log = HMACLogger.getLogger(Main.class);

        try {
            FileConfigStorage fileConfigStorage = new FileConfigStorage();

            HMACConfig config = fileConfigStorage.read();
            if (args.length > 0 && "rotate-secret".equals(args[0])) {
                rotateSecret(config, fileConfigStorage);
                log.info("Secret rotated and saved to config.json");
                return;
            }

            config.validate();

            HMACService hmacService = new HMACService(config);

            HMACHttpServer HMACHttpServer = new HMACHttpServer(config.getListenPort(), config.getMaxMsgSizeBytes());

            HMACHttpServer.registerContexts(hmacService);

            HMACHttpServer.start();
            log.info("HTTP server started on port " + config.getListenPort());
        } catch (IllegalArgumentException | IllegalStateException e) {
            log.severe("Startup failed: " + e.getMessage());
        }

    }


    private static void rotateSecret(HMACConfig config, FileConfigStorage storage) {
        String randomSecret = HMACUtil.getRandomSecretBase64();
        config.setSecret(randomSecret);
        storage.write(config);
    }

}
