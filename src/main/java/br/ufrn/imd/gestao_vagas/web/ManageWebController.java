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
            @RequestParam("description") String description, Authentication auth, RedirectAttributes redirect) {
        var user = me(auth);
        String error = null;
        if (name.isBlank() || name.length() > 255 || description.length() > 1000) {
            error = "Informe o nome e respeite o limite de tamanho.";
        } else if (!validator.validateValue(CandidateEntity.class, "email", email).isEmpty()) {
            error = "Informe um e-mail válido.";
        } else if (candidates.existsByEmailAndIdNot(email, user.getId())) {
            error = "Este e-mail já está em uso.";
        }
        if (error != null) {
            redirect.addFlashAttribute("message", error);
            return "redirect:/candidate/profile/edit";
        }
        user.setName(name);
        user.setEmail(email);
        user.setDescription(description);
        candidates.save(user);
        return "redirect:/candidate/profile";
    }

    private String token(Authentication auth) {
        return auth.getDetails().toString();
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
