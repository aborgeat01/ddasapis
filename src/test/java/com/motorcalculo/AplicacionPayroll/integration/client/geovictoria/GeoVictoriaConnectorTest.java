package com.motorcalculo.AplicacionPayroll.integration.client.geovictoria;

import tools.jackson.databind.ObjectMapper;
import com.motorcalculo.AplicacionPayroll.domain.model.ExternalSystem;
import com.motorcalculo.AplicacionPayroll.domain.model.enums.AuthType;
import com.motorcalculo.AplicacionPayroll.domain.model.enums.SystemType;
import com.motorcalculo.AplicacionPayroll.integration.client.geovictoria.dto.GeoVictoriaLoginRequest;
import com.motorcalculo.AplicacionPayroll.integration.core.ConnectionResult;
import com.motorcalculo.AplicacionPayroll.integration.core.IntegrationContext;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.*;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

class GeoVictoriaConnectorTest {

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Test
    @DisplayName("Debe serializar el payload con las claves exactas 'User' y 'Password' en PascalCase")
    void testRequestPayloadSerialization() throws Exception {
        GeoVictoriaLoginRequest request = GeoVictoriaLoginRequest.builder()
                .user("e28a08")
                .password("ca7c46de")
                .build();

        String json = objectMapper.writeValueAsString(request);

        assertTrue(json.contains("\"User\":\"e28a08\""), "El JSON debe contener 'User' con mayúscula");
        assertTrue(json.contains("\"Password\":\"ca7c46de\""), "El JSON debe contener 'Password' con mayúscula");
        assertFalse(json.contains("\"username\""), "No debe contener 'username' en minúscula");
    }

    @Test
    @DisplayName("Debe invocar POST https://customerapi.geovictoria.com/api/v1/Login con el JSON exacto y procesar la respuesta")
    void testExecuteLoginSuccess() {
        RestClient.Builder builder = RestClient.builder();
        MockRestServiceServer mockServer = MockRestServiceServer.bindTo(builder).build();
        RestClient restClient = builder.build();

        GeoVictoriaConnector connector = new GeoVictoriaConnector(restClient);

        ExternalSystem system = ExternalSystem.builder()
                .code("GEOVICTORIA")
                .systemType(SystemType.GEOVICTORIA)
                .name("GeoVictoria")
                .baseUrl("https://customerapi.geovictoria.com")
                .authType(AuthType.NO_AUTH)
                .build();

        IntegrationContext context = IntegrationContext.builder()
                .system(system)
                .configs(Map.of(
                        "User", "e28a08",
                        "Password", "ca7c46de"
                ))
                .build();

        mockServer.expect(requestTo("https://customerapi.geovictoria.com/api/v1/Login"))
                .andExpect(method(HttpMethod.POST))
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(content().json("{\"User\":\"e28a08\",\"Password\":\"ca7c46de\"}"))
                .andRespond(withSuccess("{\"Token\":\"jwt-token-geovictoria-xyz\",\"Expires\":3600}", MediaType.APPLICATION_JSON));

        ConnectionResult result = connector.executeAction("LOGIN", context);

        mockServer.verify();

        assertTrue(result.isSuccess());
        assertEquals(200, result.getHttpStatusCode());
        assertEquals("jwt-token-geovictoria-xyz", result.getAttributes().get("Token"));
        assertEquals("AUTHENTICATED", result.getAttributes().get("status"));
    }

    @Test
    @DisplayName("testConnection debe ejecutar login con No Auth y validar credenciales")
    void testConnectionExecutesLogin() {
        RestClient.Builder builder = RestClient.builder();
        MockRestServiceServer mockServer = MockRestServiceServer.bindTo(builder).build();
        RestClient restClient = builder.build();

        GeoVictoriaConnector connector = new GeoVictoriaConnector(restClient);

        ExternalSystem system = ExternalSystem.builder()
                .code("GEOVICTORIA")
                .systemType(SystemType.GEOVICTORIA)
                .name("GeoVictoria")
                .baseUrl("https://customerapi.geovictoria.com")
                .authType(AuthType.NO_AUTH)
                .build();

        IntegrationContext context = IntegrationContext.builder()
                .system(system)
                .configs(Map.of(
                        "User", "e28a08",
                        "Password", "ca7c46de"
                ))
                .build();

        mockServer.expect(requestTo("https://customerapi.geovictoria.com/api/v1/Login"))
                .andExpect(method(HttpMethod.POST))
                .andRespond(withSuccess("{\"Token\":\"token123\"}", MediaType.APPLICATION_JSON));

        ConnectionResult result = connector.testConnection(context);

        mockServer.verify();
        assertTrue(result.isSuccess());
    }
}
