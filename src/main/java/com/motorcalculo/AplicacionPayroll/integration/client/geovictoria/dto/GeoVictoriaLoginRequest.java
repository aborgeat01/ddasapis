package com.motorcalculo.AplicacionPayroll.integration.client.geovictoria.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Payload JSON exacto requerido por customerapi.geovictoria.com/api/v1/Login:
 * {
 *   "User": "...",
 *   "Password": "..."
 * }
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class GeoVictoriaLoginRequest {

    @JsonProperty("User")
    private String user;

    @JsonProperty("Password")
    private String password;
}
