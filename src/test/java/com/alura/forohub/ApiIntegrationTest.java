package com.alura.forohub;

import com.alura.forohub.repository.UsuarioRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;

import java.util.HashMap;
import java.util.Map;

@SpringBootTest
@AutoConfigureMockMvc
class ApiIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UsuarioRepository usuarioRepository;

    private String obtenerTokenJwt() throws Exception {
        Map<String, String> login = new HashMap<>();
        login.put("email", "admin@forohub.com");
        login.put("password", "admin123");

        MvcResult result = mockMvc.perform(
                        MockMvcRequestBuilders.post("/login")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(login))
                )
                .andExpect(MockMvcResultMatchers.status().isOk())
                .andExpect(MockMvcResultMatchers.jsonPath("$.token").isNotEmpty())
                .andReturn();

        String body = result.getResponse().getContentAsString();
        JsonNode json = objectMapper.readTree(body);
        return json.get("token").asText();
    }

    @Test
    @DisplayName("GET /topicos sin token debe devolver 403")
    void getTopicosSinTokenDebeDevolver403() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.get("/topicos"))
                .andExpect(MockMvcResultMatchers.status().isForbidden());
    }

    @Test
    @DisplayName("POST /login debe devolver 200 y un token JWT")
    void postLoginDebeDevolverTokenJwt() throws Exception {
        obtenerTokenJwt();
    }

    @Test
    @DisplayName("GET y POST /topicos con token debe devolver 200 y 201 respectivamente")
    void topicosConTokenDebeFuncionar() throws Exception {
        String token = obtenerTokenJwt();

        // Aseguramos que existe el autor
        var usuario = usuarioRepository.findByEmail("admin@forohub.com")
                .orElseThrow(() -> new IllegalStateException("Usuario admin@forohub.com no encontrado"));

        Long autorId = usuario.getId();

        // GET /topicos con token -> 200
        mockMvc.perform(
                        MockMvcRequestBuilders.get("/topicos")
                                .header("Authorization", "Bearer " + token)
                )
                .andExpect(MockMvcResultMatchers.status().isOk());

        // POST /topicos con token -> 201
        Map<String, Object> nuevoTopico = new HashMap<>();
        nuevoTopico.put("titulo", "Tópico de prueba");
        nuevoTopico.put("mensaje", "Mensaje de prueba");
        nuevoTopico.put("autorId", autorId);
        nuevoTopico.put("curso", "Spring Boot");

        mockMvc.perform(
                        MockMvcRequestBuilders.post("/topicos")
                                .header("Authorization", "Bearer " + token)
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(nuevoTopico))
                )
                .andExpect(MockMvcResultMatchers.status().isCreated());
    }
}

