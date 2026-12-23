package br.ufrn.imd.gestao_vagas.modules.company.usecases;

import br.ufrn.imd.gestao_vagas.security.PasswordPolicy;

import br.ufrn.imd.gestao_vagas.exceptions.UserFoundException;
import br.ufrn.imd.gestao_vagas.modules.company.entities.CompanyEntity;
import br.ufrn.imd.gestao_vagas.modules.company.repositories.CompanyRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class CreateCompanyUseCase {

    @Autowired
    private CompanyRepository companyRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    public CompanyEntity execute(CompanyEntity companyEntity) {
        companyEntity.setId(null);
        PasswordPolicy.check(companyEntity.getPassword());
        this.companyRepository.findByUsernameOrEmail(companyEntity.getUsername(), companyEntity.getEmail()).ifPresent(user -> {
            throw new UserFoundException();
        });

        var password = passwordEncoder.encode(companyEntity.getPassword());
        companyEntity.setPassword(password);

        return this.companyRepository.save(companyEntity);
    }
}
