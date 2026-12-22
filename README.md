# Gestão de Vagas

Aplicação web em Spring Boot que conecta empresas e candidatos: a empresa publica vagas e avalia inscritos, e o candidato busca oportunidades e acompanha o status de cada candidatura.

## Telas

### Vagas disponíveis
![Lista de vagas com busca](docs/vagas.png)

### Perfil do candidato
![Perfil do candidato](docs/perfil.png)

### Minhas candidaturas
![Candidaturas com status](docs/candidaturas.png)

## Funcionalidades

**Empresa**
- Cadastro, login, edição de perfil e troca de senha
- Publicação, edição e exclusão de vagas
- Lista de inscritos por vaga, com aprovação ou recusa

**Candidato**
- Cadastro, login, edição de perfil e troca de senha
- Link para currículo
- Busca por título, nível ou benefícios
- Candidatura, cancelamento e acompanhamento do status

## Tecnologias

- Java 21 e Spring Boot 3.4 (Web, Data JPA, Security, Validation)
- Thymeleaf e Tailwind CSS
- PostgreSQL (H2 nos testes)
- JWT, BCrypt e proteção CSRF nas páginas
- JUnit, Mockito e MockMvc
- Docker, GitHub Actions, Prometheus e Grafana

## Como rodar

Requer Java 21 e Docker.

```bash
git clone https://github.com/ViniciusProgrammer/gestao-vagas.git
cd gestao-vagas

export DATABASE_PASSWORD=sua_senha
docker compose up -d postgres

export DATABASE_URL=jdbc:postgresql://localhost:5433/gestao_vagas
export DATABASE_USERNAME=postgres
export SECURITY_TOKEN_SECRET=um_segredo_longo
export SECURITY_TOKEN_SECRET_CANDIDATE=outro_segredo_longo

./mvnw spring-boot:run
```

| Área | Endereço |
|---|---|
| Candidato | http://localhost:8080/candidate/login |
| Empresa | http://localhost:8080/company/login |
| Swagger | http://localhost:8080/swagger-ui/index.html |

Para testar os dois perfis ao mesmo tempo, use uma janela anônima para um deles.

## API REST

| Método | Rota | Descrição |
|---|---|---|
| POST | `/candidate/` | Cadastra candidato |
| POST | `/candidate/auth` | Gera o token do candidato |
| GET | `/candidate/` | Perfil do candidato |
| GET | `/candidate/job?filter=java` | Busca vagas |
| POST | `/candidate/job/apply` | Candidata-se a uma vaga |
| POST | `/company/` | Cadastra empresa |
| POST | `/company/auth` | Gera o token da empresa |
| GET | `/company/job/` | Lista as vagas da empresa |
| POST | `/company/job/` | Publica uma vaga |

As rotas protegidas usam o cabeçalho `Authorization: Bearer <token>`.

## Testes

```bash
./mvnw test
```

## Autor

[Vinicius](https://github.com/ViniciusProgrammer), estudante da UFRN.
