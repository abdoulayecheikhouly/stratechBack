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
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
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
    @org.springframework.transaction.annotation.Transactional
    void firstLoginRequiresPasswordChange(@Autowired org.springframework.jdbc.core.JdbcTemplate db,
            @Autowired org.springframework.security.crypto.password.PasswordEncoder encoder) throws Exception {
        db.update("insert into admin_user(email,full_name,password_hash,password_change_required,role) values(?,?,?,?,?)",
                "first@example.org", "Test", encoder.encode("temporary"), true, "ADMIN");
        String url = "/api/v1/auth/login";
        String credentials = """
                {"email":"first@example.org","password":"temporary"}
                """.trim();
        var result = mvc.perform(post(url).with(csrf()).contentType(MediaType.APPLICATION_JSON).content(credentials))
                .andExpect(status().isOk()).andExpect(jsonPath("$.passwordChangeRequired").value(true)).andReturn();
        var session = result.getRequest().getSession(false);
        if (session != null) {
            org.junit.jupiter.api.Assertions.assertNull(session.getAttribute("SPRING_SECURITY_CONTEXT"));
        }
        String activation = """
                {"email":"first@example.org","password":"temporary","newPassword":"new-password-for-tests"}
                """;
        for (String invalid : new String[]{activation.replace("new-password-for-tests", "            "),
                activation.replace("new-password-for-tests", "short")}) {
            mvc.perform(post(url).with(csrf()).contentType(MediaType.APPLICATION_JSON).content(invalid))
                    .andExpect(status().is4xxClientError());
        }
        mvc.perform(post(url).with(csrf()).contentType(MediaType.APPLICATION_JSON).content(activation))
                .andExpect(status().isOk()).andExpect(jsonPath("$.role").value("ADMIN"));
        mvc.perform(post(url).with(csrf()).contentType(MediaType.APPLICATION_JSON).content(credentials))
                .andExpect(status().isUnauthorized());
        mvc.perform(post(url).with(csrf()).contentType(MediaType.APPLICATION_JSON)
                .content(credentials.replace("temporary", "new-password-for-tests")))
                .andExpect(status().isOk()).andExpect(jsonPath("$.role").value("ADMIN"));
    }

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

    @Test
    void homeSectionIsPublic() throws Exception {
        mvc.perform(get("/api/v1/site")).andExpect(status().isOk())
                .andExpect(jsonPath("$.home.cards", hasSize(3)))
                .andExpect(jsonPath("$.home.cards[0].image").value("/accueil/informatique.webp"))
                .andExpect(jsonPath("$.home.cards[0].categorySlug").value("ordinateurs-et-accessoires"));
    }

    @Test
    @org.springframework.transaction.annotation.Transactional
    @WithMockUser(roles = "ADMIN")
    void adminReplacesHomeSection() throws Exception {
        String url = "/api/v1/admin/settings/home";
        String body = """
                {"title":"Nos métiers","cards":[
                  {"title":"Serveurs","text":"","image":"/media/abc-1.webp","categoryId":null},
                  {"title":"Logiciels","text":"Gestion","image":null,"categoryId":null}]}
                """;
        mvc.perform(put(url).with(csrf()).contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isOk()).andExpect(jsonPath("$.cards", hasSize(2)));
        mvc.perform(get("/api/v1/site"))
                .andExpect(jsonPath("$.home.title").value("Nos métiers"))
                .andExpect(jsonPath("$.home.cards", hasSize(2)))
                .andExpect(jsonPath("$.home.cards[0].title").value("Serveurs"));
        mvc.perform(put(url).with(csrf()).contentType(MediaType.APPLICATION_JSON)
                .content(body.replace("/media/abc-1.webp", "https://exemple.test/x.png")))
                .andExpect(status().isBadRequest());
    }

    @Test
    @WithMockUser(roles = "EDITOR")
    void editorCannotChangeHomeSection() throws Exception {
        mvc.perform(get("/api/v1/admin/settings/home")).andExpect(status().isForbidden());
    }
}
