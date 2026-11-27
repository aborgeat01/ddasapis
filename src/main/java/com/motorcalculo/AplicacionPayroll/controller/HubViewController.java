package com.motorcalculo.AplicacionPayroll.controller;

import com.motorcalculo.AplicacionPayroll.common.exception.ResourceNotFoundException;
import com.motorcalculo.AplicacionPayroll.domain.model.ExternalSystem;
import com.motorcalculo.AplicacionPayroll.domain.model.enums.AuthType;
import com.motorcalculo.AplicacionPayroll.domain.model.enums.SystemType;
import com.motorcalculo.AplicacionPayroll.integration.core.ConnectionResult;
import com.motorcalculo.AplicacionPayroll.integration.registry.ConnectorRegistry;
import com.motorcalculo.AplicacionPayroll.service.ExternalSystemService;
import com.motorcalculo.AplicacionPayroll.service.IntegrationOrchestratorService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Collections;
import java.util.List;

/**
 * Controlador MVC para las vistas Thymeleaf del Hub de Integraciones.
 * Separa responsabilidad de la capa REST (ExternalSystemController / IntegrationController).
 */
@Slf4j
@Controller
@RequestMapping("/hub")
@RequiredArgsConstructor
public class HubViewController {

    private final ExternalSystemService systemService;
    private final IntegrationOrchestratorService orchestratorService;
    private final ConnectorRegistry connectorRegistry;

    // ==================== DASHBOARD ====================

    @GetMapping
    public String dashboard(Model model) {
        List<ExternalSystem> allSystems = systemService.getAllSystems();
        List<ExternalSystem> activeSystems = systemService.getAllActiveSystems();

        model.addAttribute("systems", allSystems);
        model.addAttribute("activeCount", activeSystems.size());
        model.addAttribute("totalCount", allSystems.size());
        model.addAttribute("supportedConnectors", connectorRegistry.getSupportedSystemTypes());
        return "hub/dashboard";
    }

    // ==================== DETALLE DE SISTEMA ====================

    @GetMapping("/systems/{code}")
    public String systemDetail(@PathVariable String code, Model model) {
        ExternalSystem system = systemService.getSystemByCode(code.toUpperCase());
        boolean hasConnector = connectorRegistry.hasConnector(system.getSystemType());

        model.addAttribute("system", system);
        model.addAttribute("hasConnector", hasConnector);
        return "hub/system-detail";
    }

    // ==================== FORMULARIO NUEVO SISTEMA ====================

    @GetMapping("/systems/new")
    public String newSystemForm(Model model) {
        model.addAttribute("systemTypes", SystemType.values());
        model.addAttribute("authTypes", AuthType.values());
        return "hub/system-form";
    }

    @PostMapping("/systems")
    public String createSystem(
            @RequestParam String code,
            @RequestParam SystemType systemType,
            @RequestParam String name,
            @RequestParam(required = false) String description,
            @RequestParam String baseUrl,
            @RequestParam AuthType authType,
            RedirectAttributes redirectAttributes) {

        try {
            ExternalSystem system = ExternalSystem.builder()
                    .code(code.toUpperCase().trim())
                    .systemType(systemType)
                    .name(name)
                    .description(description)
                    .baseUrl(baseUrl)
                    .authType(authType)
                    .isActive(true)
                    .build();

            ExternalSystem saved = systemService.saveSystem(system);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Sistema '" + saved.getName() + "' registrado exitosamente.");
            return "redirect:/hub/systems/" + saved.getCode();
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            return "redirect:/hub/systems/new";
        }
    }

    // ==================== CONFIGURACIONES ====================

    @PostMapping("/systems/{code}/configs")
    public String addConfig(
            @PathVariable String code,
            @RequestParam String configKey,
            @RequestParam String configValue,
            @RequestParam(required = false, defaultValue = "false") Boolean isSecret,
            RedirectAttributes redirectAttributes) {

        try {
            systemService.setSystemConfig(code.toUpperCase(), configKey.trim(), configValue, isSecret);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Configuración '" + configKey + "' guardada exitosamente.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/hub/systems/" + code.toUpperCase();
    }

    @PostMapping("/systems/{code}/geovictoria-credentials")
    public String setGeoVictoriaCredentials(
            @PathVariable String code,
            @RequestParam String user,
            @RequestParam String password,
            RedirectAttributes redirectAttributes) {

        try {
            systemService.setSystemConfig(code.toUpperCase(), "User", user.trim(), false);
            systemService.setSystemConfig(code.toUpperCase(), "Password", password.trim(), true);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Credenciales de GeoVictoria ('User' y 'Password') guardadas exitosamente.");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/hub/systems/" + code.toUpperCase();
    }

    // ==================== ACCIONES DE INTEGRACIÓN ====================

    @PostMapping("/systems/{code}/test")
    public String testConnection(@PathVariable String code, RedirectAttributes redirectAttributes) {
        try {
            ConnectionResult result = orchestratorService.testConnection(code.toUpperCase());
            if (result.isSuccess()) {
                redirectAttributes.addFlashAttribute("successMessage",
                        String.format("Conexión exitosa (HTTP %d) en %d ms: %s",
                                result.getHttpStatusCode(), result.getExecutionTimeMs(), result.getMessage()));
            } else {
                redirectAttributes.addFlashAttribute("errorMessage",
                        String.format("Fallo de conexión (HTTP %d) en %d ms: %s",
                                result.getHttpStatusCode(), result.getExecutionTimeMs(), result.getMessage()));
            }
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Error: " + e.getMessage());
        }
        return "redirect:/hub/systems/" + code.toUpperCase();
    }

    @PostMapping("/systems/{code}/actions/{action}")
    public String executeAction(
            @PathVariable String code,
            @PathVariable String action,
            RedirectAttributes redirectAttributes) {

        try {
            ConnectionResult result = orchestratorService.executeAction(
                    code.toUpperCase(), action.toUpperCase(), Collections.emptyMap());

            if (result.isSuccess()) {
                redirectAttributes.addFlashAttribute("successMessage",
                        String.format("Acción [%s] exitosa (HTTP %d) en %d ms: %s",
                                action, result.getHttpStatusCode(), result.getExecutionTimeMs(), result.getMessage()));
                redirectAttributes.addFlashAttribute("actionAttributes", result.getAttributes());
            } else {
                redirectAttributes.addFlashAttribute("errorMessage",
                        String.format("Acción [%s] falló (HTTP %d) en %d ms: %s",
                                action, result.getHttpStatusCode(), result.getExecutionTimeMs(), result.getMessage()));
            }
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Error ejecutando acción: " + e.getMessage());
        }
        return "redirect:/hub/systems/" + code.toUpperCase();
    }
}
