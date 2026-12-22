package com.badgenfc;

import com.jayway.jsonpath.JsonPath;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

// Le point de départ de tous les tests d'intégration
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test") // Charge application-test.yaml
@Import(BaseDeTestConfig.class)
public abstract class TestIntegration {
    @Autowired
    protected MockMvc mvc; // Envoi de fausses requêtes HTTP à l'API

    // Se connecte et renvoie l'en-tête à joindre aux requêtes : "Bearer eyh2uh...."
    protected String connecter() throws Exception {
        String reponse = mvc.perform(post("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        {"identifiant": "admin-test", "motDePasse": "mot-de-passe-test"}
                        """))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        String token = JsonPath.read(reponse, "$.token");
        return "Bearer " + token;
    }
}
