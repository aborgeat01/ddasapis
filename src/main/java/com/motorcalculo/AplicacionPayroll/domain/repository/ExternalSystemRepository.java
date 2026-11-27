package com.motorcalculo.AplicacionPayroll.domain.repository;

import com.motorcalculo.AplicacionPayroll.domain.model.ExternalSystem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ExternalSystemRepository extends JpaRepository<ExternalSystem, Long> {

    Optional<ExternalSystem> findByCodeIgnoreCase(String code);

    boolean existsByCodeIgnoreCase(String code);

    List<ExternalSystem> findByIsActiveTrue();

    @Query("SELECT DISTINCT s FROM ExternalSystem s LEFT JOIN FETCH s.configs WHERE LOWER(s.code) = LOWER(:code)")
    Optional<ExternalSystem> findByCodeWithConfigs(@Param("code") String code);

    @Query("SELECT DISTINCT s FROM ExternalSystem s LEFT JOIN FETCH s.configs WHERE s.id = :id")
    Optional<ExternalSystem> findByIdWithConfigs(@Param("id") Long id);
}
