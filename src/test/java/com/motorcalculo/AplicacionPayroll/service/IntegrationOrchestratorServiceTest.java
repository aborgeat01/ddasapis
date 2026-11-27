package com.motorcalculo.AplicacionPayroll.service;

import com.motorcalculo.AplicacionPayroll.common.exception.SystemConfigurationException;
import com.motorcalculo.AplicacionPayroll.domain.model.ExternalSystem;
import com.motorcalculo.AplicacionPayroll.domain.model.IntegrationLog;
import com.motorcalculo.AplicacionPayroll.domain.model.enums.AuthType;
import com.motorcalculo.AplicacionPayroll.domain.model.enums.IntegrationStatus;
import com.motorcalculo.AplicacionPayroll.domain.model.enums.SystemType;
import com.motorcalculo.AplicacionPayroll.domain.repository.IntegrationLogRepository;
import com.motorcalculo.AplicacionPayroll.integration.core.ConnectionResult;
import com.motorcalculo.AplicacionPayroll.integration.core.IntegrationConnector;
import com.motorcalculo.AplicacionPayroll.integration.registry.ConnectorRegistry;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class IntegrationOrchestratorServiceTest {

    @Mock
    private ExternalSystemService externalSystemService;

    @Mock
    private ConnectorRegistry connectorRegistry;

    @Mock
    private IntegrationLogRepository logRepository;

    @Mock
    private IntegrationConnector connector;

    private IntegrationOrchestratorService orchestratorService;

    @BeforeEach
    void setUp() {
        orchestratorService = new IntegrationOrchestratorService(
                externalSystemService,
                connectorRegistry,
                logRepository
        );
    }

    @Test
    @DisplayName("Debe orquestar testConnection y registrar auditoría en BD")
    void testConnectionSuccessWithAudit() {
        ExternalSystem system = ExternalSystem.builder()
                .id(1L)
                .code("GEOVICTORIA")
                .systemType(SystemType.GEOVICTORIA)
                .name("GeoVictoria Test")
                .baseUrl("https://api.geovictoria.com")
                .authType(AuthType.API_KEY)
                .isActive(true)
                .build();

        when(externalSystemService.getSystemByCode("GEOVICTORIA")).thenReturn(system);
        when(connectorRegistry.getConnector(SystemType.GEOVICTORIA)).thenReturn(connector);
        when(externalSystemService.getResolvedConfigs(system)).thenReturn(Map.of("api_key", "secret123"));
        when(connector.testConnection(any())).thenReturn(ConnectionResult.ok(200, "Conexión OK", 50, "OK"));

        ConnectionResult result = orchestratorService.testConnection("GEOVICTORIA");

        assertTrue(result.isSuccess());
        assertEquals(200, result.getHttpStatusCode());

        ArgumentCaptor<IntegrationLog> logCaptor = ArgumentCaptor.forClass(IntegrationLog.class);
        verify(logRepository, times(1)).save(logCaptor.capture());

        IntegrationLog savedLog = logCaptor.getValue();
        assertEquals("TEST_CONNECTION", savedLog.getAction());
        assertEquals(IntegrationStatus.SUCCESS, savedLog.getStatus());
        assertEquals(200, savedLog.getHttpStatus());
    }

    @Test
    @DisplayName("Debe rechazar ejecución si el sistema está inactivo")
    void testExecutionFailsWhenSystemInactive() {
        ExternalSystem system = ExternalSystem.builder()
                .id(2L)
                .code("GEO_INACTIVE")
                .systemType(SystemType.GEOVICTORIA)
                .isActive(false)
                .build();

        when(externalSystemService.getSystemByCode("GEO_INACTIVE")).thenReturn(system);

        assertThrows(SystemConfigurationException.class, () ->
                orchestratorService.testConnection("GEO_INACTIVE")
        );

        verifyNoInteractions(connectorRegistry);
        verifyNoInteractions(logRepository);
    }
}
