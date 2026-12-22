package br.ufrn.imd.gestao_vagas.modules.candidate.usecases;

import br.ufrn.imd.gestao_vagas.exceptions.UserFoundException;
import br.ufrn.imd.gestao_vagas.modules.candidate.CandidateEntity;
import br.ufrn.imd.gestao_vagas.modules.candidate.CandidateRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class CreateCandidateUseCase {

    @Autowired
    private CandidateRepository candidateRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    public CandidateEntity execute(CandidateEntity candidateEntity) {

        System.out.println("Antes de salvar: " + candidateEntity.getId());

        candidateEntity.setId(null);

        this.candidateRepository
                .findByUsernameOrEmail(candidateEntity.getUsername(), candidateEntity.getEmail())
                .ifPresent((user) -> {
                    throw new UserFoundException();
                });

        var password = passwordEncoder.encode(candidateEntity.getPassword());
        candidateEntity.setPassword(password);

        var savedCandidate = candidateRepository.save(candidateEntity);

        System.out.println("Depois de salvar: " + savedCandidate.getId());

        return savedCandidate;
    }
}