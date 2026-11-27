package com.motorcalculo.AplicacionPayroll.web.dto.response;

import com.motorcalculo.AplicacionPayroll.domain.model.enums.AuthType;
import com.motorcalculo.AplicacionPayroll.domain.model.enums.SystemType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ExternalSystemResponse {

    private Long id;
    private String code;
    private SystemType systemType;
    private String name;
    private String description;
    private String baseUrl;
    private AuthType authType;
    private Boolean isActive;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private List<SystemConfigSummaryResponse> configs;
}
