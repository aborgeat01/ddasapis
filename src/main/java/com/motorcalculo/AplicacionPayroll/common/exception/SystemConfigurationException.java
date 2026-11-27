package com.motorcalculo.AplicacionPayroll.common.exception;

public class SystemConfigurationException extends IntegrationException {

    public SystemConfigurationException(String message) {
        super(message);
    }

    public SystemConfigurationException(String message, Throwable cause) {
        super(message, cause);
    }
}
