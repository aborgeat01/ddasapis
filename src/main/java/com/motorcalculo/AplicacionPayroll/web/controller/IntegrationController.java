package com.motorcalculo.AplicacionPayroll.web.controller;

import com.motorcalculo.AplicacionPayroll.integration.core.ConnectionResult;
import com.motorcalculo.AplicacionPayroll.service.IntegrationOrchestratorService;
import com.motorcalculo.AplicacionPayroll.web.dto.request.ExecuteActionRequest;
import com.motorcalculo.AplicacionPayroll.web.dto.response.IntegrationActionResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;

/**
 * Endpoint de ejecución para probar conexión y disparar acciones sobre sistemas externos ("Ingresar", etc.).
 */
@RestController
@RequestMapping("/api/v1/integrations")
@RequiredArgsConstructor
public class IntegrationController {

    private final IntegrationOrchestratorService orchestratorService;

    @PostMapping("/{systemCode}/test")
    public ResponseEntity<IntegrationActionResponse> testConnection(@PathVariable String systemCode) {
        ConnectionResult result = orchestratorService.testConnection(systemCode);
        return mapToResponse("TEST_CONNECTION", result);
    }

    @PostMapping("/{systemCode}/actions/{action}")
    public ResponseEntity<IntegrationActionResponse> executeAction(
            @PathVariable String systemCode,
            @PathVariable String action,
            @RequestBody(required = false) ExecuteActionRequest request) {

        var payload = (request != null && request.getPayload() != null)
                ? request.getPayload()
                : Collections.<String, Object>emptyMap();

        ConnectionResult result = orchestratorService.executeAction(systemCode, action, payload);
        return mapToResponse(action, result);
    }

    private ResponseEntity<IntegrationActionResponse> mapToResponse(String action, ConnectionResult result) {
        IntegrationActionResponse response = IntegrationActionResponse.builder()
                .success(result.isSuccess())
                .httpStatusCode(result.getHttpStatusCode())
                .message(result.getMessage())
                .executionTimeMs(result.getExecutionTimeMs())
                .action(action)
                .attributes(result.getAttributes())
                .build();

        HttpStatus httpStatus = result.isSuccess() ? HttpStatus.OK : HttpStatus.BAD_GATEWAY;
        return ResponseEntity.status(httpStatus).body(response);
    }
}
