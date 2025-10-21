package com.eventdriven.log.common.constants;

/**
 * Kafka ile ilgili sabitler
 */
public final class KafkaConstants {

    private KafkaConstants() {
        throw new UnsupportedOperationException("This is a utility class and cannot be instantiated");
    }

    public static final String LOGS_TOPIC = "logs-topic";
    public static final String GROUP_ID = "log-processor-group";
}

