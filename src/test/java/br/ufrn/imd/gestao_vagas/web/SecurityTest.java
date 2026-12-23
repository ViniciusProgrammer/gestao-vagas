package br.ufrn.imd.gestao_vagas.web;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest(properties = "security.login.max-attempts=3")
@AutoConfigureMockMvc
@ActiveProfiles("test")
public class SecurityTest {

    @Autowired
    private MockMvc mvc;

    @Test
    public void blocksTooManyLoginAttempts() throws Exception {
        for (int i = 0; i < 3; i++) {
            mvc.perform(post("/candidate/auth").contentType(MediaType.APPLICATION_JSON)
                    .content("{\"username\":\"x\",\"password\":\"y\"}"))
                    .andExpect(status().isUnauthorized());
        }
        mvc.perform(post("/candidate/auth").contentType(MediaType.APPLICATION_JSON)
                .content("{\"username\":\"x\",\"password\":\"y\"}"))
                .andExpect(status().isTooManyRequests());
    }

    @Test
    public void rejectsPasswordLongerThanBcryptLimit() throws Exception {
        mvc.perform(post("/candidate/").contentType(MediaType.APPLICATION_JSON)
                .content("{\"username\":\"longa\",\"email\":\"longa@teste.com\",\"password\":\""
                        + "a".repeat(73) + "\"}"))
                .andExpect(status().isBadRequest());
    }
}
