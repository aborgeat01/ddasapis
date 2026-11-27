package com.motorcalculo.AplicacionPayroll.controller;

import com.motorcalculo.AplicacionPayroll.domain.model.ExternalSystem;
import com.motorcalculo.AplicacionPayroll.domain.model.enums.AuthType;
import com.motorcalculo.AplicacionPayroll.domain.model.enums.SystemType;
import com.motorcalculo.AplicacionPayroll.integration.core.ConnectionResult;
import com.motorcalculo.AplicacionPayroll.integration.registry.ConnectorRegistry;
import com.motorcalculo.AplicacionPayroll.service.ExternalSystemService;
import com.motorcalculo.AplicacionPayroll.service.IntegrationOrchestratorService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Set;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(HubViewController.class)
class HubViewControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ExternalSystemService systemService;

    @MockitoBean
    private IntegrationOrchestratorService orchestratorService;

    @MockitoBean
    private ConnectorRegistry connectorRegistry;

    @Test
    @DisplayName("GET /hub debe renderizar el dashboard con estadísticas y lista de sistemas")
    void testDashboardView() throws Exception {
        ExternalSystem sys = ExternalSystem.builder()
                .id(1L)
                .code("GEOVICTORIA")
                .name("GeoVictoria Test")
                .systemType(SystemType.GEOVICTORIA)
                .authType(AuthType.API_KEY)
                .baseUrl("https://api.geovictoria.com")
                .isActive(true)
                .build();

        when(systemService.getAllSystems()).thenReturn(List.of(sys));
        when(systemService.getAllActiveSystems()).thenReturn(List.of(sys));
        when(connectorRegistry.getSupportedSystemTypes()).thenReturn(Set.of(SystemType.GEOVICTORIA));

        mockMvc.perform(get("/hub"))
                .andExpect(status().isOk())
                .andExpect(view().name("hub/dashboard"))
                .andExpect(model().attributeExists("systems", "activeCount", "totalCount", "supportedConnectors"));
    }

    @Test
    @DisplayName("GET /hub/systems/new debe renderizar el formulario de registro")
    void testNewSystemFormView() throws Exception {
        mockMvc.perform(get("/hub/systems/new"))
                .andExpect(status().isOk())
                .andExpect(view().name("hub/system-form"))
                .andExpect(model().attributeExists("systemTypes", "authTypes"));
    }

    @Test
    @DisplayName("POST /hub/systems debe registrar el sistema y redirigir al detalle")
    void testCreateSystem() throws Exception {
        ExternalSystem saved = ExternalSystem.builder()
                .id(1L)
                .code("GEOVICTORIA")
                .name("GeoVictoria")
                .systemType(SystemType.GEOVICTORIA)
                .authType(AuthType.API_KEY)
                .baseUrl("https://api.geovictoria.com")
                .isActive(true)
                .build();

        when(systemService.saveSystem(any())).thenReturn(saved);

        mockMvc.perform(post("/hub/systems")
                        .param("code", "GEOVICTORIA")
                        .param("systemType", "GEOVICTORIA")
                        .param("name", "GeoVictoria")
                        .param("baseUrl", "https://api.geovictoria.com")
                        .param("authType", "API_KEY"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/hub/systems/GEOVICTORIA"))
                .andExpect(flash().attributeExists("successMessage"));
    }

    @Test
    @DisplayName("POST /hub/systems/{code}/test debe ejecutar el test y redirigir con feedback")
    void testConnectionExecution() throws Exception {
        when(orchestratorService.testConnection("GEOVICTORIA"))
                .thenReturn(ConnectionResult.ok(200, "Conexión exitosa", 120, "OK"));

        mockMvc.perform(post("/hub/systems/GEOVICTORIA/test"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/hub/systems/GEOVICTORIA"))
                .andExpect(flash().attributeExists("successMessage"));
    }
}
