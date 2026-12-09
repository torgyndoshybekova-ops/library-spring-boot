package kz.library.controller;

import kz.library.dto.AuthorRequest;
import kz.library.dto.AuthorResponse;
import kz.library.service.AuthorService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AuthorController.class)
class AuthorControllerTest {
    private final MockMvc mockMvc;

    @MockitoBean
    private AuthorService authors;

    @Autowired
    AuthorControllerTest(MockMvc mockMvc) {
        this.mockMvc = mockMvc;
    }

    @Test
    void createsAnAuthorWithValidInput() throws Exception {
        AuthorRequest request = new AuthorRequest("Ursula Le Guin", 1929);
        when(authors.create(request)).thenReturn(new AuthorResponse(1L, "Ursula Le Guin", 1929));

        mockMvc.perform(post("/api/authors")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"fullName":"Ursula Le Guin","birthYear":1929}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.fullName").value("Ursula Le Guin"))
                .andExpect(jsonPath("$.birthYear").value(1929));
    }

    @Test
    void rejectsABlankNameWithTheStandardValidationError() throws Exception {
        mockMvc.perform(post("/api/authors")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"fullName":"   ","birthYear":1929}
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.timestamp").exists())
                .andExpect(jsonPath("$.error").isNotEmpty())
                .andExpect(jsonPath("$.message").isNotEmpty())
                .andExpect(jsonPath("$.path").value("/api/authors"));

        verifyNoInteractions(authors);
    }
}
