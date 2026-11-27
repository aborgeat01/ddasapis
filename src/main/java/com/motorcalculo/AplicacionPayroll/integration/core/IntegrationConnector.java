package com.motorcalculo.AplicacionPayroll.integration.core;

import com.motorcalculo.AplicacionPayroll.domain.model.enums.SystemType;

/**
 * Contrato base (Strategy) que debe implementar cualquier conector con un sistema externo.
 * Cumple con Open/Closed Principle (OCP) e Interface Segregation (ISP).
 */
public interface IntegrationConnector {

    /**
     * Retorna el tipo de sistema soportado por este conector.
     */
    SystemType getSupportedSystemType();

    /**
     * Valida la conectividad y las credenciales configuradas contra el sistema externo.
     */
    ConnectionResult testConnection(IntegrationContext context);

    /**
     * Ejecuta una acción de negocio o flujo específico en el sistema externo.
     *
     * @param action Identificador de la acción (ej: 'LOGIN', 'SYNC_PUNCHES', 'GET_USERS')
     * @param context Contexto con credenciales y parámetros de la llamada
     */
    ConnectionResult executeAction(String action, IntegrationContext context);
}
