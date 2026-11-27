package com.motorcalculo.AplicacionPayroll.web.controller;

import com.motorcalculo.AplicacionPayroll.domain.model.ExternalSystem;
import com.motorcalculo.AplicacionPayroll.domain.model.ExternalSystemConfig;
import com.motorcalculo.AplicacionPayroll.service.ExternalSystemService;
import com.motorcalculo.AplicacionPayroll.web.dto.request.CreateExternalSystemRequest;
import com.motorcalculo.AplicacionPayroll.web.dto.request.SetConfigRequest;
import com.motorcalculo.AplicacionPayroll.web.dto.response.ExternalSystemResponse;
import com.motorcalculo.AplicacionPayroll.web.dto.response.SystemConfigSummaryResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Controlador REST para administración de sistemas externos y sus configuraciones.
 */
@RestController
@RequestMapping("/api/v1/systems")
@RequiredArgsConstructor
public class ExternalSystemController {

    private final ExternalSystemService systemService;

    @GetMapping
    public ResponseEntity<List<ExternalSystemResponse>> listActiveSystems() {
        List<ExternalSystemResponse> responses = systemService.getAllActiveSystems().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
        return ResponseEntity.ok(responses);
    }

    @GetMapping("/{code}")
    public ResponseEntity<ExternalSystemResponse> getSystemByCode(@PathVariable String code) {
        ExternalSystem system = systemService.getSystemByCode(code);
        return ResponseEntity.ok(mapToResponse(system));
    }

    @PostMapping
    public ResponseEntity<ExternalSystemResponse> createSystem(@RequestBody CreateExternalSystemRequest request) {
        ExternalSystem system = ExternalSystem.builder()
                .code(request.getCode().toUpperCase().trim())
                .systemType(request.getSystemType())
                .name(request.getName())
                .description(request.getDescription())
                .baseUrl(request.getBaseUrl())
                .authType(request.getAuthType())
                .isActive(true)
                .build();

        ExternalSystem saved = systemService.saveSystem(system);
        final String systemCode = saved.getCode();

        if (request.getInitialConfigs() != null) {
            request.getInitialConfigs().forEach((key, val) ->
                    systemService.setSystemConfig(systemCode, key, val, null)
            );
            saved = systemService.getSystemByCode(systemCode);
        }

        return ResponseEntity.status(HttpStatus.CREATED).body(mapToResponse(saved));
    }

    @PutMapping("/{code}/configs/{key}")
    public ResponseEntity<SystemConfigSummaryResponse> setConfig(
            @PathVariable String code,
            @PathVariable String key,
            @RequestBody SetConfigRequest request) {

        ExternalSystemConfig config = systemService.setSystemConfig(
                code,
                key,
                request.getValue(),
                request.getIsSecret()
        );

        return ResponseEntity.ok(SystemConfigSummaryResponse.builder()
                .key(config.getConfigKey())
                .value(Boolean.TRUE.equals(config.getIsSecret()) ? "******" : config.getConfigValue())
                .isSecret(Boolean.TRUE.equals(config.getIsSecret()))
                .updatedAt(config.getUpdatedAt())
                .build());
    }

    private ExternalSystemResponse mapToResponse(ExternalSystem system) {
        List<SystemConfigSummaryResponse> configs = system.getConfigs() != null
                ? system.getConfigs().stream()
                    .map(c -> SystemConfigSummaryResponse.builder()
                            .key(c.getConfigKey())
                            .value(Boolean.TRUE.equals(c.getIsSecret()) ? "******" : c.getConfigValue())
                            .isSecret(Boolean.TRUE.equals(c.getIsSecret()))
                            .updatedAt(c.getUpdatedAt())
                            .build())
                    .collect(Collectors.toList())
                : Collections.emptyList();

        return ExternalSystemResponse.builder()
                .id(system.getId())
                .code(system.getCode())
                .systemType(system.getSystemType())
                .name(system.getName())
                .description(system.getDescription())
                .baseUrl(system.getBaseUrl())
                .authType(system.getAuthType())
                .isActive(system.getIsActive())
                .createdAt(system.getCreatedAt())
                .updatedAt(system.getUpdatedAt())
                .configs(configs)
                .build();
    }
}
