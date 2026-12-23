package br.ufrn.imd.gestao_vagas.web;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import br.ufrn.imd.gestao_vagas.modules.company.repositories.JobRepository;
import br.ufrn.imd.gestao_vagas.utils.TestUtils;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
public class JobSizeTest {

    @Autowired
    private MockMvc mvc;
    @Autowired
    private JobRepository jobs;

    @Test
    public void apiRejectsDescriptionLongerThanColumn() throws Exception {
        var companyId = UUID.randomUUID();
        var token = TestUtils.generateToken(companyId, "test-only-secret-not-used-in-production");
        var body = "{\"description\":\"" + "a".repeat(256) + "\",\"benefits\":\"VR\",\"level\":\"JUNIOR\"}";

        mvc.perform(post("/company/job/")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest());

        assertTrue(jobs.findByCompanyId(companyId).isEmpty());
    }
}
