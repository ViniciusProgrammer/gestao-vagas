package br.ufrn.imd.gestao_vagas.web;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.authentication;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.RequestPostProcessor;

import br.ufrn.imd.gestao_vagas.modules.company.entities.CompanyEntity;
import br.ufrn.imd.gestao_vagas.modules.company.entities.JobEntity;
import br.ufrn.imd.gestao_vagas.modules.company.repositories.CompanyRepository;
import br.ufrn.imd.gestao_vagas.modules.company.repositories.JobRepository;
import br.ufrn.imd.gestao_vagas.utils.TestUtils;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
public class OwnershipTest {

    @Autowired
    private MockMvc mvc;
    @Autowired
    private CompanyRepository companies;
    @Autowired
    private JobRepository jobs;

    @Test
    public void companyCannotDeleteJobOfAnotherCompany() throws Exception {
        var owner = companies.saveAndFlush(CompanyEntity.builder()
                .username("dona").email("dona@teste.com").password("1234567890").build());
        var job = jobs.saveAndFlush(JobEntity.builder()
                .description("Vaga").benefits("VR").level("JUNIOR").companyId(owner.getId()).build());

        mvc.perform(post("/company/jobs/{id}/delete", job.getId())
                        .with(companySession(UUID.randomUUID())).with(csrf()))
                .andExpect(status().isNotFound());
        assertTrue(jobs.existsById(job.getId()));

        mvc.perform(post("/company/jobs/{id}/delete", job.getId())
                        .with(companySession(owner.getId())).with(csrf()))
                .andExpect(status().is3xxRedirection());
        assertTrue(jobs.findById(job.getId()).isEmpty());
    }

    private RequestPostProcessor companySession(UUID companyId) {
        var auth = new UsernamePasswordAuthenticationToken(null, null,
                List.of(new SimpleGrantedAuthority("ROLE_COMPANY")));
        auth.setDetails(TestUtils.generateToken(companyId, "test-only-secret-not-used-in-production"));
        return authentication(auth);
    }


}
