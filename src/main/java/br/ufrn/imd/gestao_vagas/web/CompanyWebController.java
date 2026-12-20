package br.ufrn.imd.gestao_vagas.web;

import br.ufrn.imd.gestao_vagas.modules.company.dto.AuthCompanyDTO;
import br.ufrn.imd.gestao_vagas.modules.company.dto.CreateJobDTO;
import br.ufrn.imd.gestao_vagas.modules.company.entities.CompanyEntity;
import br.ufrn.imd.gestao_vagas.modules.company.entities.JobEntity;
import br.ufrn.imd.gestao_vagas.modules.company.repositories.JobRepository;
import br.ufrn.imd.gestao_vagas.modules.company.usecases.AuthCompanyUseCase;
import br.ufrn.imd.gestao_vagas.modules.company.usecases.CreateCompanyUseCase;
import br.ufrn.imd.gestao_vagas.modules.company.usecases.CreateJobsUseCase;
import br.ufrn.imd.gestao_vagas.providers.JWTprovider;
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

/** Paginas HTML da empresa. O token JWT fica na sessao e e validado a cada pagina. */
@Controller
public class CompanyWebController {

    private static final String TOKEN = "company_token";

    @Autowired
    private AuthCompanyUseCase authCompanyUseCase;
    @Autowired
    private CreateCompanyUseCase createCompanyUseCase;
    @Autowired
    private CreateJobsUseCase createJobsUseCase;
    @Autowired
    private JobRepository jobRepository;
    @Autowired
    private JWTprovider jwtProvider;

    @GetMapping("/company/login")
    public String login() {
        return "company/login";
    }

    @PostMapping("/company/signIn")
    public String signIn(@RequestParam String username, @RequestParam String password,
                         HttpSession session, Model model) {
        try {
            var token = authCompanyUseCase.execute(new AuthCompanyDTO(password, username));
            session.setAttribute(TOKEN, token.getAcess_token());
            return "redirect:/company/jobs";
        } catch (Exception e) {
            model.addAttribute("error_message", "Usuário ou senha incorretos");
            return "company/login";
        }
    }

    @GetMapping("/company/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/company/login";
    }

    @GetMapping("/company/create")
    public String createForm(Model model) {
        model.addAttribute("company", new CompanyEntity());
        return "company/create";
    }

    @PostMapping("/company/create")
    public String create(@Valid @ModelAttribute("company") CompanyEntity company,
                         BindingResult result, Model model) {
        if (result.hasErrors()) {
            model.addAttribute("error_message", result.getAllErrors().get(0).getDefaultMessage());
            return "company/create";
        }
        try {
            createCompanyUseCase.execute(company);
            return "redirect:/company/login";
        } catch (Exception e) {
            model.addAttribute("error_message", "Usuário ou e-mail já cadastrado");
            return "company/create";
        }
    }

    @GetMapping("/company/jobs")
    public String jobForm(HttpSession session, Model model) {
        if (companyId(session) == null) {
            return "redirect:/company/login";
        }
        model.addAttribute("jobs", new CreateJobDTO());
        return "company/jobs";
    }

    @PostMapping("/company/jobs")
    public String createJob(@Valid @ModelAttribute("jobs") CreateJobDTO dto, BindingResult result,
                            HttpSession session, Model model) {
        var id = companyId(session);
        if (id == null) {
            return "redirect:/company/login";
        }
        if (result.hasErrors()) {
            model.addAttribute("error_message", result.getAllErrors().get(0).getDefaultMessage());
            return "company/jobs";
        }
        try {
            createJobsUseCase.execute(JobEntity.builder()
                    .description(dto.getDescription())
                    .benefits(dto.getBenefits())
                    .level(dto.getLevel())
                    .companyId(id)
                    .build());
            return "redirect:/company/jobs/list";
        } catch (Exception e) {
            model.addAttribute("error_message", "Não foi possível cadastrar a vaga");
            return "company/jobs";
        }
    }

    @GetMapping("/company/jobs/list")
    public String list(HttpSession session, Model model) {
        var id = companyId(session);
        if (id == null) {
            return "redirect:/company/login";
        }
        model.addAttribute("jobs", jobRepository.findByCompanyId(id));
        return "company/list";
    }

    private UUID companyId(HttpSession session) {
        var token = (String) session.getAttribute(TOKEN);
        if (token == null) {
            return null;
        }
        var decoded = jwtProvider.validateToken("Bearer " + token);
        if (decoded == null) {
            session.removeAttribute(TOKEN);
            return null;
        }
        return UUID.fromString(decoded.getSubject());
    }
}
