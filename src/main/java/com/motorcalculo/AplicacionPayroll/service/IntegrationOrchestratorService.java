package com.motorcalculo.AplicacionPayroll.service;

import com.motorcalculo.AplicacionPayroll.common.exception.SystemConfigurationException;
import com.motorcalculo.AplicacionPayroll.domain.model.ExternalSystem;
import com.motorcalculo.AplicacionPayroll.domain.model.IntegrationLog;
import com.motorcalculo.AplicacionPayroll.domain.model.enums.IntegrationStatus;
import com.motorcalculo.AplicacionPayroll.domain.repository.IntegrationLogRepository;
import com.motorcalculo.AplicacionPayroll.integration.core.ConnectionResult;
import com.motorcalculo.AplicacionPayroll.integration.core.IntegrationConnector;
import com.motorcalculo.AplicacionPayroll.integration.core.IntegrationContext;
import com.motorcalculo.AplicacionPayroll.integration.registry.ConnectorRegistry;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.Map;

/**
 * Orquestador central de integraciones.
 * Coordina la resolución del conector, la ejecución y el guardado de auditoría.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class IntegrationOrchestratorService {

    private final ExternalSystemService externalSystemService;
    private final ConnectorRegistry connectorRegistry;
    private final IntegrationLogRepository logRepository;

    /**
     * Prueba la conexión y credenciales de un sistema externo registrado.
     */
    @Transactional
    public ConnectionResult testConnection(String systemCode) {
        return execute(systemCode, "TEST_CONNECTION", Collections.emptyMap(), (connector, context) ->
                connector.testConnection(context)
        );
    }

    /**
     * Ejecuta una acción de negocio sobre un sistema externo (ej: LOGIN / INGRESAR).
     */
    @Transactional
    public ConnectionResult executeAction(String systemCode, String action, Map<String, Object> payload) {
        return execute(systemCode, action, payload, (connector, context) ->
                connector.executeAction(action, context)
        );
    }

    private ConnectionResult execute(String systemCode, String action, Map<String, Object> payload, ConnectorActionExecutor executor) {
        ExternalSystem system = externalSystemService.getSystemByCode(systemCode);

        if (Boolean.FALSE.equals(system.getIsActive())) {
            throw new SystemConfigurationException(
                    String.format("El sistema externo [%s] se encuentra desactivado.", systemCode)
            );
        }

        IntegrationConnector connector = connectorRegistry.getConnector(system.getSystemType());
        Map<String, String> configs = externalSystemService.getResolvedConfigs(system);

        IntegrationContext context = IntegrationContext.builder()
                .system(system)
                .configs(configs)
                .payload(payload != null ? payload : Collections.emptyMap())
                .build();

        log.info("Iniciando ejecución de acción [{}] sobre el sistema [{}]...", action, systemCode);

        ConnectionResult result;
        try {
            result = executor.execute(connector, context);
        } catch (Exception ex) {
            log.error("Excepción no controlada durante la integración con [{}]: {}", systemCode, ex.getMessage(), ex);
            result = ConnectionResult.error(500, "Error interno de integración: " + ex.getMessage(), 0, null);
        }

        // Auditoría obligatoria en base de datos
        auditExecution(system, action, result);

        return result;
    }

    private void auditExecution(ExternalSystem system, String action, ConnectionResult result) {
        try {
            IntegrationStatus status = result.isSuccess() ? IntegrationStatus.SUCCESS : IntegrationStatus.FAILED;
            IntegrationLog auditLog = IntegrationLog.builder()
                    .system(system)
                    .action(action)
                    .status(status)
                    .httpStatus(result.getHttpStatusCode())
                    .executionTimeMs(result.getExecutionTimeMs())
                    .errorMessage(result.isSuccess() ? null : result.getMessage())
                    .build();

            logRepository.save(auditLog);
            log.info("Auditoría de integración registrada exitosamente para [{}] - Status: {}", system.getCode(), status);
        } catch (Exception e) {
            log.error("No fue posible guardar el log de auditoría para [{}]: {}", system.getCode(), e.getMessage());
        }
    }

    @FunctionalInterface
    private interface ConnectorActionExecutor {
        ConnectionResult execute(IntegrationConnector connector, IntegrationContext context);
    }
}
