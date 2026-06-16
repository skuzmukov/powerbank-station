package dev.powerbank.outbox.model;

public enum CommandStatus {
    PENDING,
    SENT,
    ACKED,
    FAILED;
}