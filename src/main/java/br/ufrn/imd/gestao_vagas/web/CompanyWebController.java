package br.ufrn.imd.gestao_vagas.web;

import br.ufrn.imd.gestao_vagas.modules.company.usecases.AuthCompanyUseCase;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import br.ufrn.imd.gestao_vagas.modules.company.dto.CreateCompanyDTO;
import br.ufrn.imd.gestao_vagas.modules.company.dto.CreateJobsDTO;
import br.ufrn.imd.gestao_vagas.modules.company.service.CreateCompanyService;
import br.ufrn.imd.gestao_vagas.modules.company.service.CreateJobService;
import jakarta.servlet.http.HttpSession;

/**
 * Paginas HTML da empresa. Mesmo desenho do candidato: o token JWT fica no
 * SecurityContext guardado na sessao, em authentication.getDetails().
 */
@Controller
@RequestMapping("/company")
public class CompanyWebController {

    @Autowired
    private AuthCompanyUseCase authCompanyUseCase;

    @Autowired
    private CreateCompanyService createCompanyService;

    @Autowired
    private CreateJobService createJobService;

    @GetMapping("/login")
    public String login() {
        return "company/login";
    }

    @PostMapping("/signIn")
    public String signIn(RedirectAttributes redirectAttributes, HttpSession session,
            jakarta.servlet.http.HttpServletRequest request, String username, String password) {

        try {
            var account = this.authCompanyUseCase.authenticate(username, password);
            var auth = new UsernamePasswordAuthenticationToken(account.getId().toString(), null,
                    java.util.List.of(new SimpleGrantedAuthority("ROLE_COMPANY")));

            request.getSession();
            request.changeSessionId();

            SecurityContext securityContext = SecurityContextHolder.createEmptyContext();
            securityContext.setAuthentication(auth);
            SecurityContextHolder.setContext(securityContext);
            session.setAttribute("SPRING_SECURITY_CONTEXT", securityContext);

            return "redirect:/company/jobs";
        } catch (org.springframework.security.core.AuthenticationException e) {
            redirectAttributes.addFlashAttribute("error_message", "Usuário/Senha incorretos");
            return "redirect:/company/login";
        }
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        SecurityContextHolder.clearContext();
        session.invalidate();
        return "redirect:/company/login";
    }

    @GetMapping("/create")
    public String create(Model model) {
        model.addAttribute("company", new CreateCompanyDTO());
        return "company/create";
    }

    @PostMapping("/create")
    public String save(CreateCompanyDTO company, Model model) {

        try {
            this.createCompanyService.execute(company);
            return "redirect:/company/login";
        } catch (RuntimeException ex) {
            model.addAttribute("error_message", ex.getMessage());
        }

        model.addAttribute("company", company);
        return "company/create";
    }

    @GetMapping("/jobs")
    @PreAuthorize("hasRole('COMPANY')")
    public String jobs(Model model) {
        model.addAttribute("jobs", new CreateJobsDTO());
        return "company/jobs";
    }

    @PostMapping("/jobs")
    @PreAuthorize("hasRole('COMPANY')")
    public String saveJob(CreateJobsDTO jobs, Model model, Authentication auth) {

        try {
            this.createJobService.execute(jobs, id(auth));
            return "redirect:/company/jobs/list";
        } catch (RuntimeException e) {
            model.addAttribute("error_message", e.getMessage());
        }

        model.addAttribute("jobs", jobs);
        return "company/jobs";
    }

    @GetMapping("/jobs/list")
    @PreAuthorize("hasRole('COMPANY')")
    public String list(Model model, Authentication auth) {
        model.addAttribute("jobs", jobRepository.findByCompanyId(id(auth)));
        return "company/list";
    }

    @Autowired
    private br.ufrn.imd.gestao_vagas.modules.company.repositories.JobRepository jobRepository;

    @Autowired
    private br.ufrn.imd.gestao_vagas.modules.candidate.repository.ApplyJobRepository applyJobRepository;

    @GetMapping("/jobs/{id}/applicants")
    @PreAuthorize("hasRole('COMPANY')")
    public String applicants(@org.springframework.web.bind.annotation.PathVariable("id") java.util.UUID jobId,
            Model model, Authentication auth) {
        var companyId = id(auth);
        var job = jobRepository.findById(jobId).filter(j -> j.getCompanyId().equals(companyId));
        if (job.isEmpty()) {
            return "redirect:/company/jobs/list";
        }
        model.addAttribute("job", job.get());
        model.addAttribute("applications", applyJobRepository.findByJobId(jobId));
        return "company/applicants";
    }

    private java.util.UUID id(Authentication auth) {
        return java.util.UUID.fromString(auth.getName());
    }
}
