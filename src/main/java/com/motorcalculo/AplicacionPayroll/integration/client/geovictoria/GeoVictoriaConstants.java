package com.motorcalculo.AplicacionPayroll.integration.client.geovictoria;

/**
 * Constantes y claves de configuración estándar para la API de GeoVictoria.
 */
public final class GeoVictoriaConstants {

    private GeoVictoriaConstants() {}

    // Parámetros JSON esperados por customerapi.geovictoria.com/api/v1/Login
    public static final String CONFIG_USER = "User";
    public static final String CONFIG_PASSWORD = "Password";

    // Claves alternativas aceptadas por flexibilidad
    public static final String CONFIG_USER_LOWER = "user";
    public static final String CONFIG_USERNAME = "username";
    public static final String CONFIG_PASSWORD_LOWER = "password";

    // Endpoint oficial
    public static final String DEFAULT_LOGIN_PATH = "/api/v1/Login";

    public static final String ACTION_LOGIN = "LOGIN";
    public static final String ACTION_INGRESAR = "INGRESAR";
    public static final String ACTION_TEST = "TEST_CONNECTION";
}
