package com.motorcalculo.AplicacionPayroll.integration.core;

import com.motorcalculo.AplicacionPayroll.domain.model.ExternalSystem;
import lombok.Builder;
import lombok.Getter;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/**
 * Contexto inmutable que contiene los metadatos del sistema externo,
 * sus configuraciones ya resueltas/descifradas y parámetros adicionales para la ejecución.
 */
@Getter
@Builder
public class IntegrationContext {

    private final ExternalSystem system;
    @Builder.Default
    private final Map<String, String> configs = new HashMap<>();
    @Builder.Default
    private final Map<String, Object> payload = new HashMap<>();

    public String getConfig(String key) {
        return configs.get(key);
    }

    public String getConfigOrDefault(String key, String defaultValue) {
        return configs.getOrDefault(key, defaultValue);
    }

    public Object getParam(String key) {
        return payload.get(key);
    }

    @SuppressWarnings("unchecked")
    public <T> T getParam(String key, Class<T> clazz) {
        Object val = payload.get(key);
        if (val != null && clazz.isInstance(val)) {
            return (T) val;
        }
        return null;
    }

    public Map<String, String> getConfigs() {
        return Collections.unmodifiableMap(configs);
    }

    public Map<String, Object> getPayload() {
        return Collections.unmodifiableMap(payload);
    }
}
