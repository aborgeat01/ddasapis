package com.motorcalculo.AplicacionPayroll.integration.client.geovictoria.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class GeoVictoriaLoginResponse {

    private String token;
    private String tokenType;
    private Long expiresIn;
    private String status;
    private String message;
}
