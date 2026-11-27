package com.motorcalculo.AplicacionPayroll.service;

import com.motorcalculo.AplicacionPayroll.common.exception.ResourceNotFoundException;
import com.motorcalculo.AplicacionPayroll.common.exception.SystemConfigurationException;
import com.motorcalculo.AplicacionPayroll.domain.model.ExternalSystem;
import com.motorcalculo.AplicacionPayroll.domain.model.ExternalSystemConfig;
import com.motorcalculo.AplicacionPayroll.domain.repository.ExternalSystemConfigRepository;
import com.motorcalculo.AplicacionPayroll.domain.repository.ExternalSystemRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Slf4j
@Service
@RequiredArgsConstructor
public class ExternalSystemService {

    private final ExternalSystemRepository systemRepository;
    private final ExternalSystemConfigRepository configRepository;

    @Transactional(readOnly = true)
    public List<ExternalSystem> getAllActiveSystems() {
        return systemRepository.findByIsActiveTrue();
    }

    @Transactional(readOnly = true)
    public List<ExternalSystem> getAllSystems() {
        return systemRepository.findAll();
    }

    @Transactional(readOnly = true)
    public ExternalSystem getSystemByCode(String code) {
        return systemRepository.findByCodeWithConfigs(code)
                .orElseThrow(() -> new ResourceNotFoundException(
                        String.format("Sistema externo con código '%s' no encontrado.", code)
                ));
    }

    @Transactional
    public ExternalSystem saveSystem(ExternalSystem system) {
        if (system.getId() == null && systemRepository.existsByCodeIgnoreCase(system.getCode())) {
            throw new SystemConfigurationException(
                    String.format("Ya existe un sistema registrado con el código '%s'.", system.getCode())
            );
        }
        return systemRepository.save(system);
    }

    @Transactional
    public ExternalSystemConfig setSystemConfig(String systemCode, String key, String value, Boolean isSecret) {
        ExternalSystem system = getSystemByCode(systemCode);

        Optional<ExternalSystemConfig> existingOpt = configRepository.findBySystemIdAndConfigKey(system.getId(), key);

        ExternalSystemConfig config;
        if (existingOpt.isPresent()) {
            config = existingOpt.get();
            config.setConfigValue(value);
            if (isSecret != null) {
                config.setIsSecret(isSecret);
            }
        } else {
            boolean secretFlag = Boolean.TRUE.equals(isSecret) || isLikelySecret(key);
            config = ExternalSystemConfig.builder()
                    .system(system)
                    .configKey(key)
                    .configValue(value)
                    .isSecret(secretFlag)
                    .build();
            system.addConfig(config);
        }

        return configRepository.save(config);
    }

    @Transactional(readOnly = true)
    public Map<String, String> getResolvedConfigs(ExternalSystem system) {
        Map<String, String> resolved = new HashMap<>();
        if (system.getConfigs() != null) {
            for (ExternalSystemConfig cfg : system.getConfigs()) {
                resolved.put(cfg.getConfigKey(), cfg.getConfigValue());
            }
        }
        return resolved;
    }

    private boolean isLikelySecret(String key) {
        String lower = key.toLowerCase();
        return lower.contains("key") ||
               lower.contains("secret") ||
               lower.contains("token") ||
               lower.contains("password") ||
               lower.contains("pwd");
    }
}
