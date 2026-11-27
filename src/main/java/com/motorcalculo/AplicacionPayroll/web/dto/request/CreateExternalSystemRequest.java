package com.motorcalculo.AplicacionPayroll.web.dto.request;

import com.motorcalculo.AplicacionPayroll.domain.model.enums.AuthType;
import com.motorcalculo.AplicacionPayroll.domain.model.enums.SystemType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreateExternalSystemRequest {

    private String code;
    private SystemType systemType;
    private String name;
    private String description;
    private String baseUrl;
    private AuthType authType;
    private Map<String, String> initialConfigs;
}
