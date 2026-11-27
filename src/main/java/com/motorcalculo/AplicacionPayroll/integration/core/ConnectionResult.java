package com.motorcalculo.AplicacionPayroll.integration.core;

import lombok.Builder;
import lombok.Getter;

import java.util.Collections;
import java.util.Map;

/**
 * Resultado estandarizado de una operación de integración o prueba de conexión.
 */
@Getter
@Builder
public class ConnectionResult {

    private final boolean success;
    private final Integer httpStatusCode;
    private final String message;
    private final long executionTimeMs;
    private final String rawResponseSummary;
    @Builder.Default
    private final Map<String, Object> attributes = Collections.emptyMap();

    public static ConnectionResult ok(Integer httpStatusCode, String message, long executionTimeMs, String summary) {
        return ConnectionResult.builder()
                .success(true)
                .httpStatusCode(httpStatusCode)
                .message(message)
                .executionTimeMs(executionTimeMs)
                .rawResponseSummary(summary)
                .build();
    }

    public static ConnectionResult error(Integer httpStatusCode, String message, long executionTimeMs, String summary) {
        return ConnectionResult.builder()
                .success(false)
                .httpStatusCode(httpStatusCode)
                .message(message)
                .executionTimeMs(executionTimeMs)
                .rawResponseSummary(summary)
                .build();
    }
}
