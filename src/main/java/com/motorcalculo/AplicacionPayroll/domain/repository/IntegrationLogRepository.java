package com.motorcalculo.AplicacionPayroll.domain.repository;

import com.motorcalculo.AplicacionPayroll.domain.model.IntegrationLog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface IntegrationLogRepository extends JpaRepository<IntegrationLog, Long> {

    List<IntegrationLog> findBySystemIdOrderByCreatedAtDesc(Long systemId);

    Page<IntegrationLog> findBySystemIdOrderByCreatedAtDesc(Long systemId, Pageable pageable);
}
