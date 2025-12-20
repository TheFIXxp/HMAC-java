# HMAC HTTP-сервис (учебный проект)

Минималистичный HTTP‑сервис на Java для подписи сообщений и проверки подписи с помощью HMAC.

## Требования

- Java 17+
- IntelliJ IDEA

## Быстрый старт

Запуск в IntelliJ IDEA
- Откройте проект в IDEA.
- Найдите класс `ru.yandex.practicum.hmac.Main` и запустите его как Java‑приложение.
- При первом запуске автоматически создастся файл `config.json` c дефолтными значениями, и сервер стартует на порту 8080.

После старта сервер слушает порт из `config.json` (по умолчанию 8080).

## Ротация секрета

Чтобы сгенерировать новый секрет и сохранить его в `config.json`:

Запуск в IntelliJ IDEA:
- В параметрах запуска `Main` добавьте Program arguments: `rotate-secret` и выполните запуск.

## Конфигурация (config.json)

Файл создаётся автоматически при первом запуске, если отсутствует. Пример и значения по умолчанию:

```
{
  "hmacAlg": "HmacSHA256",
  "secret": "<base64-строка>",
  "listenPort": 8080,
  "maxMsgSizeBytes": 1048576
}
```

## API

Общий формат:
- Все запросы — `POST` с `Content-Type: application/json`.
- Кодировки строк — UTF‑8.
- Ответы — JSON.

1) POST /sign
- Request: { "msg": "строка" }
- Response: { "signature": "<base64url>" }
- Коды ошибок:
  - 400 + { "error": "invalid_msg" } — msg отсутствует/пустой;
  - 413 + { "error": "msg_too_long" } — сообщение превышает лимит из конфига;
  - 415 + { "error": "invalid_media_type" } — неверный Content-Type.

2) POST /verify
- Request: { "msg": "строка", "signature": "<base64url>" }
- Response: { "ok": true|false }
- Коды ошибок:
  - 400 + { "error": "invalid_msg" } — msg отсутствует/пустой;
  - 400 + { "error": "invalid_signature" } — signature отсутствует/пустая;
  - 400 + { "error": "invalid_signature_format" } — подпись не соответствует строгой base64url;
  - 413 + { "error": "msg_too_long" } — сообщение превышает лимит;
  - 415 + { "error": "invalid_media_type" } — неверный Content-Type.

    
## Примеры запросов

curl:

```
curl -sS -X POST http://localhost:8080/sign \
  -H 'Content-Type: application/json' \
  -d '{"msg":"hello"}'

# Ответ:
# {"signature":"<base64url>"}

curl -sS -X POST http://localhost:8080/verify \
  -H 'Content-Type: application/json' \
  -d '{"msg":"hello","signature":"<скопировать из /sign>"}'

# Ответ:
# {"ok":true}
```

HTTP‑файл `hmac.http` также содержит готовые примеры для IDE.




## Ограничения учебной реализации

- HMAC — не является асимметричной электронной подписью.
- Отсутствует многоключевая валидация.
- Ротация секрета — простая.
- Проект предназначен для демонстрации принципов работы HMAC и построения HTTP-сервиса, а не для промышленного использования.