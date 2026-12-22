package br.ufrn.imd.gestao_vagas.modules.candidate.service;

import br.ufrn.imd.gestao_vagas.modules.candidate.dto.JobDTO;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.List;

@Service
public class FindJobsService {
    public List<JobDTO> execute(String token, String filter) {

        RestTemplate rt = new RestTemplate();

        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(token);

        HttpEntity<Void> request = new HttpEntity<>(headers);

        UriComponentsBuilder builder = UriComponentsBuilder.fromHttpUrl("http://localhost:8080/candidate/job")
                .queryParam("filter", filter);

        ParameterizedTypeReference<List<JobDTO>> responseType =
                new ParameterizedTypeReference<List<JobDTO>>() {};

        var result = rt.exchange(
                builder.toUriString(),
                HttpMethod.GET,
                request,
                responseType
        );

        return result.getBody();
    }
}
