# Powerbank Station Service

[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.2.9-blue.svg)](https://spring.io/projects/spring-boot)
[![Java](https://img.shields.io/badge/Java-17-green.svg)](https://www.oracle.com/java/)

> Система управления сетью станций проката Powerbank с MQTT-интеграцией, обработкой телеметрии и надежной доставкой команд.

---

## О проекте

`powerbank-station-service` — это распределенная система, которая:

- **Получает телеметрию** от станций через MQTT в реальном времени
- **Обновляет состояние станций** (количество свободных слотов, температура, онлайн-статус)
- **Доставляет команды** станциям (перезагрузка, выдача Powerbank) с гарантией доставки
- **Мониторит здоровье станций** на основе пороговых значений температуры

Сервис реализован по принципам **Domain-Driven Design** и использует паттерны **CQRS**, **Outbox** и **Event Sourcing** для обеспечения согласованности данных в распределенной среде.

---

## Архитектура

### Доменные модули

```
src/main/java/dev/powerbank/
├── stations/              # Домен станций (CQRS, DDD)
│   ├── command/          # Обработчики команд (StationCommandService, ACK-процессор)
│   ├── model/            # Доменные модели (StationEntity, StationType, StationStatus)
│   ├── persistence/      # JPA репозитории
│   ├── processing/       # Проекции read-модели (StationStateProjectionService)
│   └── service/          # Доменные сервисы (StationHealthCheckService)
├── telemetry/            # Домен телеметрии (получение → обработка)
│   ├── ingestion/        # Обработка MQTT-сообщений (идемпотентно)
│   ├── processing/       # TelemetryProjectionWorker (scheduled пакетная обработка)
│   ├── model/            # Модели телеметрии (TelemetryType, TelemetryPayload)
│   └── persistence/      # TelemetryJournalEntity (журнал событий)
├── outbox/               # Надежная доставка событий (паттерн Outbox)
│   ├── model/            # CommandOutboxEntity, CommandStatus
│   ├── persistance/      # CommandOutboxRepository
│   └── processing/       # OutboxPublisherWorker, CommandOutboxProcessor
├── integration/          # Интеграции с внешними системами
│   └── mqtt/             # MQTT клиент (Eclipse Paho), слушатели команд/ответов
└── shared/               # Общие entity-модели (BaseEntity, TimeEntity)
```
---

## Основной функционал

### 1. Пайплайн получения телеметрии

```
Мqtt станция → TelemetryIngestionService → TelemetryJournalEntity → PostgreSQL
                                     ↓
                           TelemetryProjectionWorker
                                     ↓
                           Обновление StationEntity
```

- **Идемпотентная обработка**: Проверка дубликатов по `message_id` через уникальное ограничение БД
- **Пакетная обработка**: `TelemetryProjectionWorker` обрабатывает события каждые 2 сек (настраивается)
- **Логика проекции**: Обновление состояния станции (`freeSlots`, `temperature`, `lastSeenAt`, `status`)

### 2. Доставка команд с гарантией

```
Внутренний вызов → CommandOutbox (PENDING) → MQTT → Ответ станции → ACK/FAILED
```

- **Двухфазная коммит**: Команда сохраняется в `command_outbox` перед публикацией в MQTT
- **Механизм повторов**: До 5 повторов (`outbox.worker.max-retries`) перед статусом FAILED
- **Обработка ACK**: `StationResponseListener` слушает `station/+/response` и обновляет статус

### 3. Мониторинг здоровья

`StationHealthCheckService` оценивает состояние станций на основе конфигурации:

```yaml
station:
  config:
    SMALL: { max-temperature: 70, count-slots: 4 }
    MEDIUM: { max-temperature: 80, count-slots: 8 }
    LARGE: { max-temperature: 89, count-slots: 12 }
```

- **ONLINE**: Температура в норме, телеметрия свежая
- **ERROR**: Температура превышает `max-temperature`

---

## Конфигурация

### Переменные окружения

| Переменная | По умолчанию | Описание |
|------------|--------------|----------|
| `POSTGRES_PORT` | `5432` | Порт PostgreSQL |
| `POSTGRES_DB` | `station_db` | Имя базы данных |
| `POSTGRES_USER` | `station_tech_user` | Пользователь БД |
| `POSTGRES_PASSWORD` | `station_tech_user_password` | Пароль БД |
| `MQTT_PORT` | `1883` | Порт MQTT брокера |
| `MQTT_WS_PORT` | `9001` | Порт WebSocket MQTT |
| `TELEMETRY_WORKER_BATCH_SIZE` | `100` | Размер пакета телеметрии |
| `TELEMETRY_WORKER_FIXED_DELAY_MS` | `2000` | Интервал worker телеметрии |
| `OUTBOX_WORKER_BATCH_SIZE` | `100` | Размер пакета команд |
| `OUTBOX_WORKER_FIXED_DELAY_MS` | `100` | Интервал poll команд |
| `OUTBOX_WORKER_MAX_RETRIES` | `5` | Макс. количество повторов |

### Пример application.yml

```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:${POSTGRES_PORT}/${POSTGRES_DB}
    username: ${POSTGRES_USER}
    password: ${POSTGRES_PASSWORD}
  jpa:
    hibernate:
      ddl-auto: none  # Используйте Flyway/Liquibase для миграций

mqtt:
  broker-url: tcp://localhost:${MQTT_PORT}
  client-id: powerbank-backend
  topic:
    station: station/+/telemetry  # Входящая телеметрия
    command: station/+/command    # Исходящие команды

outbox:
  worker:
    batch-size: 100
    fixed-delay-ms: 100
    max-retries: 5
```

---

## Модели данных

### Сущность Station

| Колонка | Тип | Описание |
|---------|-----|----------|
| `station_id` | UUID | Первичный ключ (UUID) |
| `serial_number` | VARCHAR(100) | Уникальный идентификатор станции |
| `station_type` | ENUM | SMALL, MEDIUM, LARGE |
| `status` | ENUM | ONLINE, ERROR |
| `firmware_version` | VARCHAR(50) | Версия прошивки (опционально) |
| `free_slots` | INT | Количество свободных Powerbank |
| `temperature` | DOUBLE | Текущая температура |
| `last_seen_at` | TIMESTAMPTZ | Время получения последней телеметрии |

### Сущность Command Outbox

| Колонка | Тип | Описание |
|---------|-----|----------|
| `id` | UUID | Первичный ключ |
| `command_id` | UUID | ID команды (для сопоставления с ACK) |
| `station_id` | UUID | Целевая станция |
| `command_type` | ENUM | REBOOT, DISPENSE_POWERBANK |
| `status` | ENUM | PENDING, SENT, ACKED, FAILED |
| `retry_count` | INT | Количество попыток |
| `created_at` | TIMESTAMPTZ | Время создания |
| `sent_at` | TIMESTAMPTZ | Время публикации в MQTT |
| `acked_at` | TIMESTAMPTZ | Время получения ACK |

### Сущность Telemetry Journal

| Колонка | Тип | Описание                                        |
|---------|-----|-------------------------------------------------|
| `id` | BIGINT | Первичный ключ (автоинкремент)                  |
| `message_id` | UUID | Уникальный ID сообщения телеметрии              |
| `station_id` | UUID | Источник телеметрии                             |
| `type` | ENUM | TELEMETRY, STATUS, COMMAND_RESPONSE             |
| `payload` | JSON | TelemetryPayload (температура, свободные слоты) |
| `is_processed` | BOOLEAN | Статус проекции                                 |
| `received_at` | TIMESTAMPTZ | Время получения                                 |

---
### Требования

- Java 17+
- Maven 3.8+
- PostgreSQL 16
- MQTT брокер (Eclipse Mosquitto)
