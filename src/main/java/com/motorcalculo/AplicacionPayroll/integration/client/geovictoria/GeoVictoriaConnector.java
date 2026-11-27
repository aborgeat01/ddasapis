package com.motorcalculo.AplicacionPayroll.integration.client.geovictoria;

import tools.jackson.databind.ObjectMapper;
import com.motorcalculo.AplicacionPayroll.domain.model.enums.SystemType;
import com.motorcalculo.AplicacionPayroll.integration.client.geovictoria.dto.GeoVictoriaLoginRequest;
import com.motorcalculo.AplicacionPayroll.integration.core.ConnectionResult;
import com.motorcalculo.AplicacionPayroll.integration.core.IntegrationConnector;
import com.motorcalculo.AplicacionPayroll.integration.core.IntegrationContext;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

import java.util.HashMap;
import java.util.Map;

/**
 * Conector oficial para integración con la API de GeoVictoria.
 * Realiza autenticación vía POST /api/v1/Login con JSON {"User": "...", "Password": "..."} y Auth Type No Auth.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class GeoVictoriaConnector implements IntegrationConnector {

    private final RestClient restClient;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Override
    public SystemType getSupportedSystemType() {
        return SystemType.GEOVICTORIA;
    }

    @Override
    public ConnectionResult testConnection(IntegrationContext context) {
        String user = resolveUser(context);
        String password = resolvePassword(context);

        if (user == null || user.isBlank() || password == null || password.isBlank()) {
            return ConnectionResult.error(
                    400,
                    "Configuración incompleta: GeoVictoria requiere 'User' y 'Password'. Configure estas credenciales primero.",
                    0,
                    null
            );
        }

        // Para GeoVictoria (No Auth), la verificación oficial de conectividad y credenciales se realiza invocando el endpoint de Login
        return executeLogin(context);
    }

    @Override
    public ConnectionResult executeAction(String action, IntegrationContext context) {
        if (GeoVictoriaConstants.ACTION_TEST.equalsIgnoreCase(action)) {
            return testConnection(context);
        }

        if (GeoVictoriaConstants.ACTION_LOGIN.equalsIgnoreCase(action) ||
            GeoVictoriaConstants.ACTION_INGRESAR.equalsIgnoreCase(action)) {
            return executeLogin(context);
        }

        return ConnectionResult.error(
                400,
                String.format("La acción [%s] no está soportada por el conector de GeoVictoria.", action),
                0,
                null
        );
    }

    private ConnectionResult executeLogin(IntegrationContext context) {
        long startTime = System.currentTimeMillis();
        String user = resolveUser(context);
        String password = resolvePassword(context);
        String loginUrl = buildLoginUrl(context.getSystem().getBaseUrl());

        if (user == null || user.isBlank() || password == null || password.isBlank()) {
            return ConnectionResult.error(
                    400,
                    "No se puede iniciar sesión: faltan los parámetros 'User' y/o 'Password' en la configuración del sistema.",
                    0,
                    null
            );
        }

        GeoVictoriaLoginRequest requestPayload = GeoVictoriaLoginRequest.builder()
                .user(user.trim())
                .password(password.trim())
                .build();

        try {
            log.info("Conectando con GeoVictoria (No Auth) vía POST {}", loginUrl);

            var responseEntity = restClient.post()
                    .uri(loginUrl)
                    .contentType(MediaType.APPLICATION_JSON)
                    .accept(MediaType.APPLICATION_JSON)
                    .body(requestPayload)
                    .retrieve()
                    .toEntity(String.class);

            long latency = System.currentTimeMillis() - startTime;
            int statusCode = responseEntity.getStatusCode().value();
            String responseBody = responseEntity.getBody();

            Map<String, Object> attributes = parseResponseAttributes(responseBody);
            attributes.put("status", "AUTHENTICATED");
            attributes.put("endpoint", loginUrl);

            return ConnectionResult.builder()
                    .success(true)
                    .httpStatusCode(statusCode)
                    .message("Autenticación exitosa con GeoVictoria.")
                    .executionTimeMs(latency)
                    .rawResponseSummary(responseBody != null && responseBody.length() > 500
                            ? responseBody.substring(0, 500) + "..."
                            : responseBody)
                    .attributes(attributes)
                    .build();

        } catch (RestClientResponseException ex) {
            long latency = System.currentTimeMillis() - startTime;
            String errorBody = ex.getResponseBodyAsString();
            log.warn("GeoVictoria respondió con error HTTP {}: {}", ex.getStatusCode().value(), errorBody);

            return ConnectionResult.error(
                    ex.getStatusCode().value(),
                    "Fallo de autenticación en GeoVictoria: " + (errorBody.isBlank() ? ex.getStatusText() : errorBody),
                    latency,
                    errorBody
            );
        } catch (Exception ex) {
            long latency = System.currentTimeMillis() - startTime;
            log.error("Error de comunicación con GeoVictoria: {}", ex.getMessage());
            return ConnectionResult.error(
                    503,
                    "No fue posible conectar con el servidor de GeoVictoria (" + loginUrl + "): " + ex.getMessage(),
                    latency,
                    null
            );
        }
    }

    private String buildLoginUrl(String baseUrl) {
        if (baseUrl == null || baseUrl.isBlank()) {
            return "https://customerapi.geovictoria.com/api/v1/Login";
        }
        String cleanBase = baseUrl.trim();
        if (cleanBase.toLowerCase().endsWith("/api/v1/login")) {
            return cleanBase;
        }
        if (cleanBase.endsWith("/")) {
            return cleanBase + "api/v1/Login";
        }
        return cleanBase + "/api/v1/Login";
    }

    private String resolveUser(IntegrationContext context) {
        String user = context.getConfig(GeoVictoriaConstants.CONFIG_USER);
        if (user == null || user.isBlank()) {
            user = context.getConfig(GeoVictoriaConstants.CONFIG_USER_LOWER);
        }
        if (user == null || user.isBlank()) {
            user = context.getConfig(GeoVictoriaConstants.CONFIG_USERNAME);
        }
        return user;
    }

    private String resolvePassword(IntegrationContext context) {
        String pwd = context.getConfig(GeoVictoriaConstants.CONFIG_PASSWORD);
        if (pwd == null || pwd.isBlank()) {
            pwd = context.getConfig(GeoVictoriaConstants.CONFIG_PASSWORD_LOWER);
        }
        return pwd;
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> parseResponseAttributes(String responseBody) {
        Map<String, Object> attributes = new HashMap<>();
        if (responseBody == null || responseBody.isBlank()) {
            return attributes;
        }
        try {
            String trimmed = responseBody.trim();
            if (trimmed.startsWith("{")) {
                Map<String, Object> parsed = objectMapper.readValue(trimmed, Map.class);
                if (parsed != null) {
                    attributes.putAll(parsed);
                }
            } else {
                attributes.put("token", trimmed);
            }
        } catch (Exception ignored) {
            attributes.put("response", responseBody);
        }
        return attributes;
    }
}
