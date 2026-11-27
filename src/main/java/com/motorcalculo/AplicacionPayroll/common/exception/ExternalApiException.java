package com.motorcalculo.AplicacionPayroll.common.exception;

import lombok.Getter;

/**
 * Excepción disparada cuando la API remota responde con error o falla la conexión.
 */
@Getter
public class ExternalApiException extends IntegrationException {

    private final Integer httpStatusCode;
    private final String externalSystemCode;

    public ExternalApiException(String externalSystemCode, Integer httpStatusCode, String message) {
        super(String.format("Error en API externa [%s] (HTTP %s): %s", externalSystemCode, httpStatusCode, message));
        this.externalSystemCode = externalSystemCode;
        this.httpStatusCode = httpStatusCode;
    }

    public ExternalApiException(String externalSystemCode, String message, Throwable cause) {
        super(String.format("Fallo de comunicación con API externa [%s]: %s", externalSystemCode, message), cause);
        this.externalSystemCode = externalSystemCode;
        this.httpStatusCode = null;
    }
}
