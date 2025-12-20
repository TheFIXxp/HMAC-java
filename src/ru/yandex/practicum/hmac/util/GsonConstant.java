package ru.yandex.practicum.hmac.util;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

public class GsonConstant {
    private static final Gson GSON = new GsonBuilder()
            .setPrettyPrinting()
            .create();


    private static final Gson GSON_NO_PRETTY = new GsonBuilder()
            .create();

    public static Gson pretty() {
        return GSON;
    }

    public static Gson normal() {
        return GSON_NO_PRETTY;
    }
}
