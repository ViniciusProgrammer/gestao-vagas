package br.ufrn.imd.gestao_vagas.web;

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
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import br.ufrn.imd.gestao_vagas.modules.candidate.dto.CreateCandidateDTO;
import br.ufrn.imd.gestao_vagas.modules.candidate.service.ApplyJobService;
import br.ufrn.imd.gestao_vagas.modules.candidate.service.CandidateService;
import br.ufrn.imd.gestao_vagas.modules.candidate.service.CreateCandidateService;
import br.ufrn.imd.gestao_vagas.modules.candidate.service.CandidateTokenReader;
import br.ufrn.imd.gestao_vagas.modules.candidate.service.ProfileCandidateService;
import jakarta.servlet.http.HttpSession;

/**
 * Paginas HTML do candidato (parte "front" do curso). O token JWT fica no
 * SecurityContext guardado na sessao, em authentication.getDetails().
 */
@Controller
@RequestMapping("/candidate")
public class CandidateWebController {

    @Autowired
    private CandidateService candidateService;

    @Autowired
    private ProfileCandidateService profileCandidateService;

    @Autowired
    private br.ufrn.imd.gestao_vagas.modules.candidate.usecases.ListAllByJobsFilterUseCase listJobs;

    @Autowired
    private CandidateTokenReader tokenReader;

    @Autowired
    private br.ufrn.imd.gestao_vagas.modules.candidate.repository.ApplyJobRepository applyJobRepository;

    @Autowired
    private ApplyJobService applyJobService;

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
            var token = this.candidateService.login(username, password);
            var grants = token.getRoles().stream()
                    .map(role -> new SimpleGrantedAuthority("ROLE_" + role.toString().toUpperCase())).toList();

            UsernamePasswordAuthenticationToken auth = new UsernamePasswordAuthenticationToken(null, null, grants);
            auth.setDetails(token.getAccess_token());

            request.getSession();
            request.changeSessionId();

            SecurityContext securityContext = SecurityContextHolder.createEmptyContext();
            securityContext.setAuthentication(auth);
            SecurityContextHolder.setContext(securityContext);
            session.setAttribute("SPRING_SECURITY_CONTEXT", securityContext);
            session.setAttribute("token", token);

            return "redirect:/candidate/profile";

        } catch (HttpClientErrorException e) {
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
    public String profile(Model model) {

        try {
            var user = this.profileCandidateService.execute(getToken());

            model.addAttribute("user", user);

            return "candidate/profile";
        } catch (HttpClientErrorException e) {
            return "redirect:/candidate/login";
        }
    }

    @GetMapping("/jobs")
    @PreAuthorize("hasRole('CANDIDATE')")
    public String jobs(Model model, String filter) {

        try {
            var id = tokenReader.candidateId(getToken());
            model.addAttribute("appliedIds", applyJobRepository.findByCandidateId(id).stream().map(a -> a.getJobId()).toList());
        } catch (HttpClientErrorException e) {
            return "redirect:/candidate/login";
        }
        model.addAttribute("jobs", listJobs.execute(filter == null ? "" : filter));
        return "candidate/jobs";
    }

    @GetMapping("/applications")
    @PreAuthorize("hasRole('CANDIDATE')")
    public String applications(Model model) {
        try {
            var id = tokenReader.candidateId(getToken());
            model.addAttribute("applications", applyJobRepository.findByCandidateId(id));
            return "candidate/applications";
        } catch (HttpClientErrorException e) {
            return "redirect:/candidate/login";
        }
    }

    @PostMapping("/jobs/apply")
    @PreAuthorize("hasRole('CANDIDATE')")
    public String applyJob(@RequestParam("jobId") UUID jobId, RedirectAttributes redirect) {
        try {
            this.applyJobService.execute(getToken(), jobId);
            redirect.addFlashAttribute("message", "Candidatura enviada!");
        } catch (HttpClientErrorException e) {
            return "redirect:/candidate/login";
        } catch (RuntimeException e) {
            redirect.addFlashAttribute("message", e.getMessage());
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

    private String getToken() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return authentication.getDetails().toString();
    }
}
