package com.badgenfc.auth;

import com.badgenfc.TestIntegration;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

class AuthentificationTest extends TestIntegration {
    @Test
    void bonMotDePasse_renvoieUnToken() throws Exception {
        mvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"identifiant": "admin-test", "motDePasse": "mot-de-passe-test"}
                        """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty());
    }

    @Test
    void mauvaisMotDePasse_estRefuse() throws Exception {
        mvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                        {"identifiant": "admin-test", "motDePasse": "mot-de-passe-mauvaise-test"}
                        """))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void sansToken_routeProtegeeRefusee() throws Exception {
        mvc.perform(get("/api/auth/moi"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void avecToken_renvoieLAdminConnecte() throws Exception {
        mvc.perform(get("/api/auth/moi").header("Authorization", connecter()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.identifiant").value("admin-test"));
    }
}
