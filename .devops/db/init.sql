CREATE TABLE stations
(
    station_id UUID PRIMARY KEY,
    station_type varchar(100),
    serial_number VARCHAR(100) NOT NULL,
    status varchar(32) NOT NULL,
    firmware_version VARCHAR(50),

    free_slots INTEGER NOT NULL DEFAULT 0,
    temperature NUMERIC(5,2),

    last_seen_at TIMESTAMPTZ NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);
--комментарии для stations
COMMENT ON TABLE stations IS
'Текущая проекция состояния зарядных станций. Хранит актуальное состояние, сформированное на основе MQTT-сообщений.';
COMMENT ON COLUMN stations.station_id IS 'Уникальный внутренний идентификатор станции';
COMMENT ON COLUMN stations.station_type IS 'Тип станции, помогает определить количество пауэрбанков, health-параметры';
COMMENT ON COLUMN stations.serial_number IS 'Серийный номер оборудования, уникальный для каждой физической станции';
COMMENT ON COLUMN stations.status IS 'Текущее состояние станции (ONLINE, OFFLINE, ERROR и т.д.)';
COMMENT ON COLUMN stations.firmware_version IS 'Версия прошивки, установленная на станции';
COMMENT ON COLUMN stations.free_slots IS 'Количество свободных зарядных слотов';
COMMENT ON COLUMN stations.temperature IS 'Текущая температура станции (в градусах Цельсия)';
COMMENT ON COLUMN stations.last_seen_at IS 'Время последнего сообщения от станции (heartbeat или телеметрия)';
COMMENT ON COLUMN stations.created_at IS 'Время создания записи';
COMMENT ON COLUMN stations.updated_at IS 'Время последнего обновления состояния';

-- индексы stations

CREATE UNIQUE INDEX idx_stations_serial_number
    ON stations (serial_number);

CREATE INDEX idx_stations_last_seen_at
    ON stations (last_seen_at);

CREATE TABLE telemetry_journal
(
    id BIGSERIAL PRIMARY KEY,

    message_id UUID NOT NULL,
    station_id UUID NOT NULL,

    type VARCHAR(32) NOT NULL,
    payload JSONB NOT NULL,

    received_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    is_processed boolean DEFAULT false
);

-- комментарии telemetry

COMMENT ON TABLE telemetry_journal IS
'Журнал всех входящих MQTT-сообщений от станций. Хранит полную историю телеметрии, статусов и ответов на команды (append-only лог).';

COMMENT ON COLUMN telemetry_journal.id IS 'Внутренний идентификатор записи журнала';
COMMENT ON COLUMN telemetry_journal.message_id IS 'Идентификатор сообщения для защиты от дублей (идемпотентность)';
COMMENT ON COLUMN telemetry_journal.station_id IS 'Идентификатор станции-источника сообщения';
COMMENT ON COLUMN telemetry_journal.type IS 'Тип сообщения: telemetry, status, command_response';
COMMENT ON COLUMN telemetry_journal.payload IS 'Сырые данные сообщения в формате JSON';
COMMENT ON COLUMN telemetry_journal.received_at IS 'Время получения сообщения системой';
COMMENT ON COLUMN telemetry_journal.is_processed IS 'Признак обработки записи';

-- индексы telemetry

CREATE UNIQUE INDEX idx_telemetry_journal_message_id
    ON telemetry_journal(message_id);

CREATE INDEX idx_telemetry_journal_station_id
    ON telemetry_journal(station_id);

CREATE TABLE command_outbox
(
    id UUID PRIMARY KEY,

    station_id UUID NOT NULL,
    command_id UUID NOT NULL,
    retry_count int DEFAULT 0,
    command_type VARCHAR(64) NOT NULL,

    payload JSONB,

    status VARCHAR(32) NOT NULL DEFAULT 'PENDING',

    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    sent_at TIMESTAMPTZ,
    acked_at TIMESTAMPTZ,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

-- комментарии command_outbox

COMMENT ON TABLE command_outbox IS
'Таблица исходящих команд для станций. Реализует паттерн transactional outbox для надежной доставки команд через MQTT.';
COMMENT ON COLUMN command_outbox.id IS 'Уникальный идентификатор команды, используется для связывания запроса и ответа';
COMMENT ON COLUMN command_outbox.station_id IS 'Идентификатор станции, которой адресована команда';
COMMENT ON COLUMN command_outbox.command_id IS 'Идентификатор команды, посланной станции';
COMMENT ON COLUMN command_outbox.retry_count IS 'Количество попыток переотправить команду';
COMMENT ON COLUMN command_outbox.command_type IS 'Тип команды (REBOOT, UPDATE_FIRMWARE и т.д.)';
COMMENT ON COLUMN command_outbox.payload IS 'Дополнительные параметры команды в формате JSON';
COMMENT ON COLUMN command_outbox.status IS 'Состояние команды: PENDING, SENT, ACKED, FAILED';
COMMENT ON COLUMN command_outbox.created_at IS 'Время создания команды';
COMMENT ON COLUMN command_outbox.sent_at IS 'Время отправки команды в MQTT';
COMMENT ON COLUMN command_outbox.acked_at IS 'Время подтверждения выполнения командой станцией';
COMMENT ON COLUMN command_outbox.updated_at IS 'Время последнего обновления команды';

-- индексы command_outbox

CREATE INDEX idx_command_outbox_status_created_at
    ON command_outbox(status, created_at);

CREATE INDEX idx_command_outbox_station_id
    ON command_outbox(station_id);

CREATE UNIQUE INDEX idx_command_outbox_command_id
    ON command_outbox(command_id);
