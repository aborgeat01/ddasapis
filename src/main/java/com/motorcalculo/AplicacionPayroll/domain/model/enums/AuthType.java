package com.motorcalculo.AplicacionPayroll.domain.model.enums;

/**
 * Tipos de autenticación soportados por los sistemas externos.
 */
public enum AuthType {
    NO_AUTH,
    API_KEY,
    BASIC_AUTH,
    OAUTH2,
    CUSTOM
}
