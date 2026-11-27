package com.motorcalculo.AplicacionPayroll.web.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class IntegrationActionResponse {

    private boolean success;
    private Integer httpStatusCode;
    private String message;
    private long executionTimeMs;
    private String action;
    private Map<String, Object> attributes;
}
