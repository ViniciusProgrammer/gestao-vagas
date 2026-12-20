package br.ufrn.imd.gestao_vagas.web;

import br.ufrn.imd.gestao_vagas.modules.candidate.CandidateEntity;
import br.ufrn.imd.gestao_vagas.modules.candidate.dto.AuthCandicateRequestDTO;
import br.ufrn.imd.gestao_vagas.modules.candidate.usecases.ApplyJobCandidateUseCase;
import br.ufrn.imd.gestao_vagas.modules.candidate.usecases.AuthCandidateUseCase;
import br.ufrn.imd.gestao_vagas.modules.candidate.usecases.CreateCandidateUseCase;
import br.ufrn.imd.gestao_vagas.modules.candidate.usecases.ListAllByJobsFilterUseCase;
import br.ufrn.imd.gestao_vagas.modules.candidate.usecases.ProfileCandidateUseCase;
import br.ufrn.imd.gestao_vagas.providers.JWTCandidateProvider;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.UUID;

/** Paginas HTML do candidato. O token JWT fica na sessao e e validado a cada pagina. */
@Controller
public class CandidateWebController {

    private static final String TOKEN = "candidate_token";

    @Autowired
    private AuthCandidateUseCase authCandidateUseCase;
    @Autowired
    private CreateCandidateUseCase createCandidateUseCase;
    @Autowired
    private ProfileCandidateUseCase profileCandidateUseCase;
    @Autowired
    private ListAllByJobsFilterUseCase listAllByJobsFilterUseCase;
    @Autowired
    private ApplyJobCandidateUseCase applyJobCandidateUseCase;
    @Autowired
    private JWTCandidateProvider jwtCandidateProvider;

    @GetMapping("/")
    public String home() {
        return "redirect:/candidate/login";
    }

    @GetMapping("/candidate/login")
    public String login() {
        return "candidate/login";
    }

    @PostMapping("/candidate/signIn")
    public String signIn(@RequestParam String username, @RequestParam String password,
                         HttpSession session, Model model) {
        try {
            var token = authCandidateUseCase.excute(new AuthCandicateRequestDTO(username, password));
            session.setAttribute(TOKEN, token.getAcess_token());
            return "redirect:/candidate/profile";
        } catch (Exception e) {
            model.addAttribute("error_message", "Usuário ou senha incorretos");
            return "candidate/login";
        }
    }

    @GetMapping("/candidate/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/candidate/login";
    }

    @GetMapping("/candidate/create")
    public String createForm(Model model) {
        model.addAttribute("candidate", new CandidateEntity());
        return "candidate/create";
    }

    @PostMapping("/candidate/create")
    public String create(@Valid @ModelAttribute("candidate") CandidateEntity candidate,
                         BindingResult result, Model model) {
        if (result.hasErrors()) {
            model.addAttribute("error_message", result.getAllErrors().get(0).getDefaultMessage());
            return "candidate/create";
        }
        try {
            createCandidateUseCase.execute(candidate);
            return "redirect:/candidate/login";
        } catch (Exception e) {
            model.addAttribute("error_message", "Usuário ou e-mail já cadastrado");
            return "candidate/create";
        }
    }

    @GetMapping("/candidate/profile")
    public String profile(HttpSession session, Model model) {
        var id = candidateId(session);
        if (id == null) {
            return "redirect:/candidate/login";
        }
        try {
            model.addAttribute("user", profileCandidateUseCase.execute(id));
            return "candidate/profile";
        } catch (Exception e) {
            session.invalidate();
            return "redirect:/candidate/login";
        }
    }

    @GetMapping("/candidate/jobs")
    public String jobs(@RequestParam(defaultValue = "") String filter, HttpSession session, Model model) {
        if (candidateId(session) == null) {
            return "redirect:/candidate/login";
        }
        model.addAttribute("jobs", listAllByJobsFilterUseCase.execute(filter));
        return "candidate/jobs";
    }

    @PostMapping("/candidate/jobs/apply")
    public String apply(@RequestParam UUID jobId, HttpSession session) {
        var id = candidateId(session);
        if (id == null) {
            return "redirect:/candidate/login";
        }
        try {
            applyJobCandidateUseCase.execute(id, jobId);
        } catch (Exception ignored) {
            // vaga inexistente: volta para a lista
        }
        return "redirect:/candidate/jobs";
    }

    private UUID candidateId(HttpSession session) {
        var token = (String) session.getAttribute(TOKEN);
        if (token == null) {
            return null;
        }
        var decoded = jwtCandidateProvider.validateToken("Bearer " + token);
        if (decoded == null) {
            session.removeAttribute(TOKEN);
            return null;
        }
        return UUID.fromString(decoded.getSubject());
    }
}
