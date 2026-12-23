package br.ufrn.imd.gestao_vagas.modules.company.controllers;

import br.ufrn.imd.gestao_vagas.modules.company.dto.CompanyRequestDTO;

import br.ufrn.imd.gestao_vagas.modules.company.entities.CompanyEntity;
import br.ufrn.imd.gestao_vagas.modules.company.usecases.CreateCompanyUseCase;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/company")
public class CompanyController {

    @Autowired
    private CreateCompanyUseCase createCompanyUseCase;

    @PostMapping("/")
    public ResponseEntity<Object> create(@Valid @RequestBody CompanyRequestDTO body) {
        try {
            var companyEntity = new CompanyEntity();
            companyEntity.setUsername(body.username());
            companyEntity.setEmail(body.email());
            companyEntity.setPassword(body.password());
            companyEntity.setName(body.name());
            companyEntity.setDescription(body.description());
            companyEntity.setWebsite(body.website());
            var result = this.createCompanyUseCase.execute(companyEntity);
            return ResponseEntity.ok().body(result);
        } catch (org.springframework.dao.DataIntegrityViolationException e) {
            return ResponseEntity.badRequest().body("Usuário ou e-mail já cadastrado");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}
