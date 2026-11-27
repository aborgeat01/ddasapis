package com.motorcalculo.AplicacionPayroll.integration.registry;

import com.motorcalculo.AplicacionPayroll.common.exception.ConnectorNotFoundException;
import com.motorcalculo.AplicacionPayroll.domain.model.enums.SystemType;
import com.motorcalculo.AplicacionPayroll.integration.core.IntegrationConnector;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Registro dinámico de conectores (Registry / Dynamic Factory).
 * Utiliza Inversion of Control (IoC) para autodescubrir todas las implementaciones
 * de IntegrationConnector registradas como Spring Beans.
 */
@Slf4j
@Component
public class ConnectorRegistry {

    private final Map<SystemType, IntegrationConnector> connectors = new EnumMap<>(SystemType.class);

    public ConnectorRegistry(List<IntegrationConnector> connectorList) {
        for (IntegrationConnector connector : connectorList) {
            SystemType type = connector.getSupportedSystemType();
            if (connectors.containsKey(type)) {
                log.warn("Sobrescribiendo conector existente para el tipo de sistema: {}", type);
            }
            connectors.put(type, connector);
            log.info("Conector de integración registrado exitosamente: [{}] -> {}", type, connector.getClass().getSimpleName());
        }
    }

    /**
     * Obtiene el conector correspondiente al tipo de sistema.
     *
     * @throws ConnectorNotFoundException si no hay conector implementado para este sistema
     */
    public IntegrationConnector getConnector(SystemType systemType) {
        IntegrationConnector connector = connectors.get(systemType);
        if (connector == null) {
            throw new ConnectorNotFoundException(
                    String.format("No existe un conector registrado para el sistema tipo [%s]. Verifique la implementación.", systemType)
            );
        }
        return connector;
    }

    public boolean hasConnector(SystemType systemType) {
        return connectors.containsKey(systemType);
    }

    public Set<SystemType> getSupportedSystemTypes() {
        return connectors.keySet();
    }
}
