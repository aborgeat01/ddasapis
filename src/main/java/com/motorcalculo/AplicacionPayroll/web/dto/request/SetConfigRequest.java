package com.motorcalculo.AplicacionPayroll.web.dto.request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SetConfigRequest {

    private String value;
    private Boolean isSecret;
}
