package com.gustavo.notesapi.security;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;


import java.time.Duration;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class AuthFlowIntegrationTest {

    @Autowired MockMvc mockMvc;
    ObjectMapper objectMapper = new ObjectMapper();
    @Autowired JwtService jwtService;


    @Test
    void register_login_then_access_notes_with_jwt() throws Exception {
        String username = "testuser";
        String password = "Password123!";

        // 1) REGISTER
        // Adjust the endpoint or field names if yours differ.
        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "username": "%s",
                                  "password": "%s"
                                }
                                """.formatted(username, password)))
                .andExpect(status().is2xxSuccessful()); // could be 201/200 depending on your controller

        // 2) LOGIN -> extract token
        MvcResult loginResult = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "username": "%s",
                                  "password": "%s"
                                }
                                """.formatted(username, password)))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andReturn();

        String loginJson = loginResult.getResponse().getContentAsString();
        JsonNode root = objectMapper.readTree(loginJson);

        // Adjust if your response is different (e.g., { "accessToken": "..." } )
        String token = root.path("token").asText(null);

        if (token == null || token.isBlank()) {
            throw new AssertionError("Login response did not contain a 'token' field. Response: " + loginJson);
        }

        // 3) ACCESS NOTES with Authorization header
        mockMvc.perform(get("/api/notes")
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk());
        // optionally assert response shape:
        // .andExpect(content().json("[]"));
    }

    @Test
    void getNotes_withoutToken_returns401() throws Exception {
        mockMvc.perform(get("/api/notes"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void getNotes_withInvalidToken_returns401() throws Exception {
        mockMvc.perform(get("/api/notes")
                        .header("Authorization", "Bearer not-a-real-token"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void getNotes_withExpiredToken_returns401() throws Exception {
        String expiredToken = jwtService.generateTestToken("testuser", Duration.ofMillis(-1));

        mockMvc.perform(get("/api/notes")
                        .header("Authorization", "Bearer " + expiredToken))
                .andExpect(status().isUnauthorized());
    }


}
