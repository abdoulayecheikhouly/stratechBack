package com.stratech.site;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.startsWith;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("dev")
@Testcontainers
class ApiIT {

    @Container
    @ServiceConnection
    static PostgreSQLContainer postgres = new PostgreSQLContainer("postgres:17-alpine");

    @Autowired
    MockMvc mvc;

    @Test
    void catalogIsPublicAndHidesDrafts() throws Exception {
        mvc.perform(get("/api/v1/categories")).andExpect(status().isOk()).andExpect(jsonPath("$", hasSize(7)));
        mvc.perform(get("/api/v1/products")).andExpect(status().isOk()).andExpect(jsonPath("$.totalElements").value(9));
        mvc.perform(get("/api/v1/products").param("q", "RÉSEAU")).andExpect(jsonPath("$.totalElements").value(1));
        mvc.perform(get("/api/v1/products/logiciel-de-gestion")).andExpect(status().isNotFound());
    }

    @Test
    void administrationIsClosedToVisitors() throws Exception {
        mvc.perform(get("/api/v1/admin/products")).andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser(roles = "SALES")
    void salesCannotChangeSettings() throws Exception {
        mvc.perform(get("/api/v1/admin/quotes")).andExpect(status().isOk());
        mvc.perform(get("/api/v1/admin/settings")).andExpect(status().isForbidden());
    }

    @Test
    void aVisitorCanAskForAQuote() throws Exception {
        mvc.perform(post("/api/v1/quotes").with(csrf()).contentType(MediaType.APPLICATION_JSON).content("""
                        {"customerName":"Client test","email":"client@example.com","message":"Deux sites à relier","items":[]}
                        """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.number", startsWith("DEV-")));
    }

    @Test
    void anIncompleteRequestExplainsWhatToFix() throws Exception {
        mvc.perform(post("/api/v1/quotes").with(csrf()).contentType(MediaType.APPLICATION_JSON).content("""
                        {"customerName":"","email":"client@","items":[]}
                        """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.customerName").exists())
                .andExpect(jsonPath("$.errors.email").exists());
    }
}
