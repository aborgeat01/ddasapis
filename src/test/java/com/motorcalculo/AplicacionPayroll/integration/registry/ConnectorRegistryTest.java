package com.motorcalculo.AplicacionPayroll.integration.registry;

import com.motorcalculo.AplicacionPayroll.common.exception.ConnectorNotFoundException;
import com.motorcalculo.AplicacionPayroll.domain.model.enums.SystemType;
import com.motorcalculo.AplicacionPayroll.integration.core.ConnectionResult;
import com.motorcalculo.AplicacionPayroll.integration.core.IntegrationConnector;
import com.motorcalculo.AplicacionPayroll.integration.core.IntegrationContext;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ConnectorRegistryTest {

    private ConnectorRegistry registry;
    private MockGeoVictoriaConnector geoConnector;

    @BeforeEach
    void setUp() {
        geoConnector = new MockGeoVictoriaConnector();
        registry = new ConnectorRegistry(List.of(geoConnector));
    }

    @Test
    @DisplayName("Debe registrar y resolver el conector de GeoVictoria correctamente")
    void testGetRegisteredConnector() {
        assertTrue(registry.hasConnector(SystemType.GEOVICTORIA));
        IntegrationConnector connector = registry.getConnector(SystemType.GEOVICTORIA);
        assertNotNull(connector);
        assertEquals(SystemType.GEOVICTORIA, connector.getSupportedSystemType());
    }

    @Test
    @DisplayName("Debe lanzar ConnectorNotFoundException para sistemas no registrados")
    void testGetUnregisteredConnectorThrows() {
        assertFalse(registry.hasConnector(SystemType.BUK));
        assertThrows(ConnectorNotFoundException.class, () -> registry.getConnector(SystemType.BUK));
    }

    private static class MockGeoVictoriaConnector implements IntegrationConnector {
        @Override
        public SystemType getSupportedSystemType() {
            return SystemType.GEOVICTORIA;
        }

        @Override
        public ConnectionResult testConnection(IntegrationContext context) {
            return ConnectionResult.ok(200, "OK", 10, "Success");
        }

        @Override
        public ConnectionResult executeAction(String action, IntegrationContext context) {
            return ConnectionResult.ok(200, "Action executed", 15, "Action Success");
        }
    }
}
