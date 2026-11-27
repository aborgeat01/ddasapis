package com.motorcalculo.AplicacionPayroll.domain.repository;

import com.motorcalculo.AplicacionPayroll.domain.model.ExternalSystemConfig;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ExternalSystemConfigRepository extends JpaRepository<ExternalSystemConfig, Long> {

    List<ExternalSystemConfig> findBySystemId(Long systemId);

    Optional<ExternalSystemConfig> findBySystemIdAndConfigKey(Long systemId, String configKey);
}
