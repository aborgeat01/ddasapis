package com.motorcalculo.AplicacionPayroll.common.exception;

/**
 * Excepción base para errores ocurridos en el hub de integraciones.
 */
public class IntegrationException extends RuntimeException {

    public IntegrationException(String message) {
        super(message);
    }

    public IntegrationException(String message, Throwable cause) {
        super(message, cause);
    }
}
