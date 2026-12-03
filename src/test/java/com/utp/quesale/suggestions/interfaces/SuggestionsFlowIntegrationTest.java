package com.utp.quesale.suggestions.interfaces;

import com.utp.quesale.suggestions.domain.repositories.SuggestionRepository;
import com.utp.quesale.suggestions.domain.services.SuggestionNotifier;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import static org.junit.jupiter.api.Assertions.assertNull;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:suggestions;MODE=MySQL;DB_CLOSE_DELAY=-1",
        "spring.datasource.username=sa", "spring.datasource.password=",
        "spring.datasource.driver-class-name=org.h2.Driver", "spring.jpa.hibernate.ddl-auto=create-drop",
        "app.auth.jwt-secret=a-secret-with-at-least-32-bytes-long"
})
class SuggestionsFlowIntegrationTest {
    @Autowired
    WebApplicationContext context;
    @Autowired
    com.utp.quesale.iam.infrastructure.security.JwtService jwt;
    @Autowired
    SuggestionRepository suggestions;
    @MockitoBean
    SuggestionNotifier notifier;

    @Test
    @DisplayName("Sin sesión se acepta y no se puede hacer pasar por otro con X-Student-Id; texto vacío da 400")
    void anonymousCannotSpoofAuthor() throws Exception {
        MockMvc mvc = MockMvcBuilders.webAppContextSetup(context)
                .addFilters(new com.utp.quesale.iam.infrastructure.security.JwtHttpFilter(jwt, true)).build();
        mvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get("/api/v1/notifications")).andExpect(status().isUnauthorized());
        String response = mvc.perform(post("/api/v1/suggestions").header("X-Student-Id", 7).contentType("application/json")
                        .content("{\"text\":\"Agreguen un juego de trivia\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").exists())
                .andReturn().getResponse().getContentAsString();
        Long id = new com.fasterxml.jackson.databind.ObjectMapper().readTree(response).get("id").asLong();
        assertNull(suggestions.findById(id).orElseThrow().getAuthorId());
        mvc.perform(post("/api/v1/suggestions").contentType("application/json").content("{\"text\":\"\"}"))
                .andExpect(status().isBadRequest());
    }
}
