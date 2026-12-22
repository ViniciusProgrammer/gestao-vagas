package br.ufrn.imd.gestao_vagas.web;

import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import br.ufrn.imd.gestao_vagas.modules.candidate.CandidateEntity;
import br.ufrn.imd.gestao_vagas.modules.candidate.CandidateRepository;
import br.ufrn.imd.gestao_vagas.modules.candidate.repository.ApplyJobRepository;
import br.ufrn.imd.gestao_vagas.modules.candidate.service.CandidateTokenReader;
import br.ufrn.imd.gestao_vagas.modules.company.entities.JobEntity;
import br.ufrn.imd.gestao_vagas.modules.company.repositories.JobRepository;
import br.ufrn.imd.gestao_vagas.modules.company.service.CompanyTokenReader;
import jakarta.validation.Validator;
import lombok.RequiredArgsConstructor;

/** Editar e excluir: cada acao confere se o registro pertence a quem esta logado. */
@Controller
@RequiredArgsConstructor
public class ManageWebController {

    private final JobRepository jobs;
    private final ApplyJobRepository applications;
    private final CandidateRepository candidates;
    private final CompanyTokenReader companyTokens;
    private final CandidateTokenReader candidateTokens;
    private final Validator validator;
    private final br.ufrn.imd.gestao_vagas.modules.company.repositories.CompanyRepository companies;
    private final org.springframework.security.crypto.password.PasswordEncoder encoder;

    @GetMapping("/company/jobs/{id}/edit")
    @PreAuthorize("hasRole('COMPANY')")
    public String editJob(@PathVariable("id") UUID id, Model model, Authentication auth) {
        model.addAttribute("job", ownJob(id, auth));
        return "company/edit";
    }

    @PostMapping("/company/jobs/{id}/edit")
    @PreAuthorize("hasRole('COMPANY')")
    public String updateJob(@PathVariable("id") UUID id, @RequestParam("description") String description,
            @RequestParam("level") String level, @RequestParam("benefits") String benefits,
            Authentication auth, RedirectAttributes redirect) {
        var job = ownJob(id, auth);
        job.setDescription(description);
        job.setLevel(level);
        job.setBenefits(benefits);
        var errors = validator.validate(job);
        if (!errors.isEmpty() || benefits.length() > 1000 || description.length() > 255 || level.length() > 255) {
            redirect.addFlashAttribute("message", "Preencha todos os campos dentro do limite de tamanho.");
            return "redirect:/company/jobs/" + id + "/edit";
        }
        jobs.save(job);
        redirect.addFlashAttribute("message", "Vaga atualizada.");
        return "redirect:/company/jobs/list";
    }

    @PostMapping("/company/jobs/{id}/delete")
    @PreAuthorize("hasRole('COMPANY')")
    @Transactional
    public String deleteJob(@PathVariable("id") UUID id, Authentication auth, RedirectAttributes redirect) {
        var job = ownJob(id, auth);
        applications.deleteByJobId(id);
        jobs.delete(job);
        redirect.addFlashAttribute("message", "Vaga excluída.");
        return "redirect:/company/jobs/list";
    }

    @PostMapping("/candidate/applications/{id}/cancel")
    @PreAuthorize("hasRole('CANDIDATE')")
    public String cancel(@PathVariable("id") UUID id, Authentication auth, RedirectAttributes redirect) {
        var candidateId = candidateTokens.candidateId(token(auth));
        var application = applications.findById(id)
                .filter(a -> a.getCandidateId().equals(candidateId))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        applications.delete(application);
        redirect.addFlashAttribute("message", "Candidatura cancelada.");
        return "redirect:/candidate/applications";
    }

    @GetMapping("/candidate/profile/edit")
    @PreAuthorize("hasRole('CANDIDATE')")
    public String editProfile(Model model, Authentication auth) {
        model.addAttribute("user", me(auth));
        return "candidate/edit";
    }

    @PostMapping("/candidate/profile/edit")
    @PreAuthorize("hasRole('CANDIDATE')")
    public String updateProfile(@RequestParam("name") String name, @RequestParam("email") String email,
            @RequestParam("description") String description,
            @RequestParam(name = "curriculum", defaultValue = "") String curriculum,
            Authentication auth, RedirectAttributes redirect) {
        var user = me(auth);
        String error = null;
        if (name.isBlank() || name.length() > 255 || description.length() > 1000) {
            error = "Informe o nome e respeite o limite de tamanho.";
        } else if (!validator.validateValue(CandidateEntity.class, "email", email).isEmpty()) {
            error = "Informe um e-mail válido.";
        } else if (candidates.existsByEmailAndIdNot(email, user.getId())) {
            error = "Este e-mail já está em uso.";
        }
        if (!curriculum.isBlank() && (!curriculum.startsWith("https://") || curriculum.length() > 255)) {
            error = "O link do currículo deve começar com https://";
        }
        if (error != null) {
            redirect.addFlashAttribute("message", error);
            return "redirect:/candidate/profile/edit";
        }
        user.setName(name);
        user.setEmail(email);
        user.setDescription(description);
        user.setCurriculum(curriculum);
        candidates.save(user);
        return "redirect:/candidate/profile";
    }

    @PostMapping("/company/applications/{id}/status")
    @PreAuthorize("hasRole('COMPANY')")
    public String decide(@PathVariable("id") UUID id, @RequestParam("status") String status,
            Authentication auth, RedirectAttributes redirect) {
        if (!status.equals("APROVADA") && !status.equals("RECUSADA")) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        }
        var application = applications.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        ownJob(application.getJobId(), auth);
        application.setStatus(status);
        applications.save(application);
        redirect.addFlashAttribute("message", "Status atualizado.");
        return "redirect:/company/jobs/" + application.getJobId() + "/applicants";
    }

    @GetMapping("/company/profile")
    @PreAuthorize("hasRole('COMPANY')")
    public String companyProfile(Model model, Authentication auth) {
        model.addAttribute("company", myCompany(auth));
        return "company/profile";
    }

    @PostMapping("/company/profile")
    @PreAuthorize("hasRole('COMPANY')")
    public String updateCompany(@RequestParam("name") String name, @RequestParam("email") String email,
            @RequestParam("website") String website, @RequestParam("description") String description,
            Authentication auth, RedirectAttributes redirect) {
        var company = myCompany(auth);
        if (name.isBlank() || name.length() > 255 || website.length() > 255 || description.length() > 1000
                || email.isBlank() || !validator.validateValue(
                        br.ufrn.imd.gestao_vagas.modules.company.entities.CompanyEntity.class, "email", email).isEmpty()) {
            redirect.addFlashAttribute("message", "Revise os campos.");
        } else if (companies.existsByEmailAndIdNot(email, company.getId())) {
            redirect.addFlashAttribute("message", "Este e-mail já está em uso.");
        } else {
            company.setName(name);
            company.setEmail(email);
            company.setWebsite(website);
            company.setDescription(description);
            companies.save(company);
            redirect.addFlashAttribute("message", "Perfil atualizado.");
        }
        return "redirect:/company/profile";
    }

    @GetMapping({"/company/password", "/candidate/password"})
    @PreAuthorize("hasAnyRole('COMPANY', 'CANDIDATE')")
    public String passwordPage(jakarta.servlet.http.HttpServletRequest request, Model model) {
        var company = request.getRequestURI().startsWith("/company");
        model.addAttribute("action", company ? "/company/password" : "/candidate/password");
        model.addAttribute("back", company ? "/company/jobs/list" : "/candidate/profile");
        return "password";
    }

    @PostMapping("/company/password")
    @PreAuthorize("hasRole('COMPANY')")
    public String companyPassword(@RequestParam("current") String current, @RequestParam("password") String password,
            Authentication auth, RedirectAttributes redirect) {
        var company = myCompany(auth);
        if (validPassword(current, company.getPassword(), password, redirect)) {
            company.setPassword(encoder.encode(password));
            companies.save(company);
        }
        return "redirect:/company/password";
    }

    @PostMapping("/candidate/password")
    @PreAuthorize("hasRole('CANDIDATE')")
    public String candidatePassword(@RequestParam("current") String current, @RequestParam("password") String password,
            Authentication auth, RedirectAttributes redirect) {
        var user = me(auth);
        if (validPassword(current, user.getPassword(), password, redirect)) {
            user.setPassword(encoder.encode(password));
            candidates.save(user);
        }
        return "redirect:/candidate/password";
    }

    private boolean validPassword(String current, String hash, String password, RedirectAttributes redirect) {
        var valid = encoder.matches(current, hash) && password.length() >= 10 && password.length() <= 72;
        redirect.addFlashAttribute("message",
                valid ? "Senha alterada." : "Senha atual incorreta ou nova senha fora de 10 a 72 caracteres.");
        return valid;
    }

    private br.ufrn.imd.gestao_vagas.modules.company.entities.CompanyEntity myCompany(Authentication auth) {
        return companies.findById(companyTokens.companyId(token(auth)))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    private String token(Authentication auth) {
        return org.springframework.security.core.context.SecurityContextHolder
                .getContext().getAuthentication().getDetails().toString();
    }

    private JobEntity ownJob(UUID id, Authentication auth) {
        var companyId = companyTokens.companyId(token(auth));
        return jobs.findById(id).filter(j -> j.getCompanyId().equals(companyId))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    private CandidateEntity me(Authentication auth) {
        return candidates.findById(candidateTokens.candidateId(token(auth)))
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }
}
