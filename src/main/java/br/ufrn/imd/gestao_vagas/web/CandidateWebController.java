package br.ufrn.imd.gestao_vagas.web;

import br.ufrn.imd.gestao_vagas.modules.candidate.usecases.AuthCandidateUseCase;
import br.ufrn.imd.gestao_vagas.modules.candidate.usecases.ProfileCandidateUseCase;
import br.ufrn.imd.gestao_vagas.modules.candidate.usecases.ApplyJobCandidateUseCase;

import java.util.UUID;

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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import br.ufrn.imd.gestao_vagas.modules.candidate.dto.CreateCandidateDTO;
import br.ufrn.imd.gestao_vagas.modules.candidate.service.CreateCandidateService;
import jakarta.servlet.http.HttpSession;

/**
 * Paginas HTML do candidato (parte "front" do curso). O token JWT fica no
 * SecurityContext guardado na sessao, em authentication.getDetails().
 */
@Controller
@RequestMapping("/candidate")
public class CandidateWebController {

    @Autowired
    private AuthCandidateUseCase authCandidateUseCase;

    @Autowired
    private ProfileCandidateUseCase profileCandidateUseCase;

    @Autowired
    private br.ufrn.imd.gestao_vagas.modules.candidate.usecases.ListAllByJobsFilterUseCase listJobs;

    @Autowired
    private br.ufrn.imd.gestao_vagas.modules.candidate.repository.ApplyJobRepository applyJobRepository;

    @Autowired
    private ApplyJobCandidateUseCase applyJobCandidateUseCase;

    @Autowired
    private CreateCandidateService createCandidateService;

    @GetMapping("/login")
    public String login() {
        return "candidate/login";
    }

    @PostMapping("/signIn")
    public String signIn(RedirectAttributes redirectAttributes, HttpSession session,
            jakarta.servlet.http.HttpServletRequest request, String username, String password) {

        try {
            var account = this.authCandidateUseCase.authenticate(username, password);
            var auth = new UsernamePasswordAuthenticationToken(account.getId().toString(), null,
                    java.util.List.of(new SimpleGrantedAuthority("ROLE_CANDIDATE")));

            request.getSession();
            request.changeSessionId();

            SecurityContext securityContext = SecurityContextHolder.createEmptyContext();
            securityContext.setAuthentication(auth);
            SecurityContextHolder.setContext(securityContext);
            session.setAttribute("SPRING_SECURITY_CONTEXT", securityContext);

            return "redirect:/candidate/profile";
        } catch (org.springframework.security.core.AuthenticationException e) {
            redirectAttributes.addFlashAttribute("error_message", "Usuário/Senha incorretos");
            return "redirect:/candidate/login";
        }
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        SecurityContextHolder.clearContext();
        session.invalidate();
        return "redirect:/candidate/login";
    }

    @GetMapping("/profile")
    @PreAuthorize("hasRole('CANDIDATE')")
    public String profile(Model model, Authentication auth) {
        model.addAttribute("user", profileCandidateUseCase.execute(id(auth)));
        return "candidate/profile";
    }

    @GetMapping("/jobs")
    @PreAuthorize("hasRole('CANDIDATE')")
    public String jobs(Model model, String filter,
            @RequestParam(name = "page", defaultValue = "0") int page, Authentication auth) {
        model.addAttribute("appliedIds",
                applyJobRepository.findByCandidateId(id(auth)).stream().map(a -> a.getJobId()).toList());
        var result = listJobs.execute(filter == null ? "" : filter, page, 10);
        model.addAttribute("jobs", result.getContent());
        model.addAttribute("result", result);
        return "candidate/jobs";
    }

    @GetMapping("/applications")
    @PreAuthorize("hasRole('CANDIDATE')")
    public String applications(Model model, Authentication auth) {
        model.addAttribute("applications", applyJobRepository.findByCandidateId(id(auth)));
        return "candidate/applications";
    }

    @PostMapping("/jobs/apply")
    @PreAuthorize("hasRole('CANDIDATE')")
    public String applyJob(@RequestParam("jobId") UUID jobId, Authentication auth, RedirectAttributes redirect) {
        try {
            this.applyJobCandidateUseCase.execute(id(auth), jobId);
            redirect.addFlashAttribute("message", "Candidatura enviada!");
        } catch (IllegalStateException e) {
            redirect.addFlashAttribute("message", e.getMessage());
        } catch (br.ufrn.imd.gestao_vagas.exceptions.JobNotFoundException e) {
            redirect.addFlashAttribute("message", "Vaga não encontrada.");
        } catch (org.springframework.dao.DataIntegrityViolationException e) {
            redirect.addFlashAttribute("message", "Você já se candidatou a esta vaga");
        }
        return "redirect:/candidate/jobs";
    }

    @GetMapping("/create")
    public String create(Model model) {
        model.addAttribute("candidate", new CreateCandidateDTO());
        return "candidate/create";
    }

    @PostMapping("/create")
    public String save(CreateCandidateDTO candidate, Model model) {

        try {
            this.createCandidateService.execute(candidate);
            return "redirect:/candidate/login";
        } catch (RuntimeException ex) {
            model.addAttribute("error_message", ex.getMessage());
        }

        model.addAttribute("candidate", candidate);
        return "candidate/create";
    }

    private UUID id(Authentication auth) {
        return UUID.fromString(auth.getName());
    }
}
