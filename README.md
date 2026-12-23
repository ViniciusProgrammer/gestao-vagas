# Gestão de Vagas

Aplicação web em Spring Boot que conecta empresas e candidatos: a empresa publica vagas e avalia os inscritos, e o candidato busca oportunidades e acompanha cada candidatura.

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
- Busca paginada por título, nível ou benefícios
- Candidatura, cancelamento e acompanhamento do status

## Tecnologias

- Java 21 e Spring Boot 3.4 (Web, Data JPA, Security, Validation)
- Thymeleaf e Tailwind CSS
- PostgreSQL com migrações Flyway (H2 nos testes)
- JWT, BCrypt, proteção CSRF e limite de tentativas de login
- JUnit, Mockito e MockMvc
- Docker, GitHub Actions, Prometheus e Grafana

## Como rodar

### Pré-requisitos

- [Git](https://git-scm.com/downloads)
- [Java 21 (JDK)](https://adoptium.net)
- [Docker](https://www.docker.com/products/docker-desktop/), aberto e em execução

### 1. Baixe o projeto

```bash
git clone https://github.com/ViniciusProgrammer/gestao-vagas.git
cd gestao-vagas
```

### 2. Crie o arquivo `.env`

Na raiz do projeto, crie um arquivo chamado `.env` com o conteúdo abaixo, trocando os valores de exemplo:

```properties
DATABASE_PASSWORD=troque_esta_senha
DATABASE_URL=jdbc:postgresql://localhost:5433/gestao_vagas
DATABASE_USERNAME=postgres
SECURITY_TOKEN_SECRET=troque_por_um_segredo_longo
SECURITY_TOKEN_SECRET_CANDIDATE=troque_por_outro_segredo_longo
```

Não use aspas nos valores. O `.env` está no `.gitignore` e não deve ser enviado ao GitHub.

### 3. Suba o banco de dados

```bash
docker compose up -d postgres
```

### 4. Inicie a aplicação

Linux, macOS ou Git Bash:

```bash
./mvnw spring-boot:run
```

Windows (PowerShell ou Prompt de Comando):

```powershell
.\mvnw.cmd spring-boot:run
```

Espere aparecer `Started GestaoVagasApplication`. As tabelas são criadas automaticamente. Para encerrar, use `Ctrl+C`.

### 5. Acesse

| Área | Endereço |
|---|---|
| Candidato | http://localhost:8080/candidate/login |
| Empresa | http://localhost:8080/company/login |
| Documentação da API (Swagger) | http://localhost:8080/swagger-ui/index.html |
| Status da aplicação | http://localhost:8080/actuator/health |

## Roteiro de uso

Use uma janela normal para a empresa e uma anônima para o candidato.

1. Cadastre uma empresa, faça login e publique uma vaga.
2. Cadastre um candidato, faça login e candidate-se à vaga.
3. Na empresa, abra **Listagem**, clique em **Ver candidatos** e aprove ou recuse.
4. No candidato, abra **Candidaturas** para ver o resultado.

As senhas precisam ter de 10 a 72 caracteres.

## API REST

| Método | Rota | Descrição | Token |
|---|---|---|---|
| POST | `/candidate/` | Cadastra candidato | Não |
| POST | `/candidate/auth` | Gera o token do candidato | Não |
| GET | `/candidate/` | Perfil do candidato | Candidato |
| GET | `/candidate/job?filter=java&page=0&size=20` | Busca vagas | Candidato |
| POST | `/candidate/job/apply` | Candidata-se a uma vaga (corpo: o ID da vaga entre aspas) | Candidato |
| POST | `/company/` | Cadastra empresa | Não |
| POST | `/company/auth` | Gera o token da empresa | Não |
| GET | `/company/job/` | Lista as vagas da empresa | Empresa |
| POST | `/company/job/` | Publica uma vaga | Empresa |

O login recebe `username` e `password` e devolve `access_token` e `expires_in`. O token vale por 2 horas e vai no cabeçalho:

```
Authorization: Bearer <token>
```

## Testes

```bash
./mvnw test
```

Os testes usam um banco em memória (H2) e não precisam do Docker.

## Problemas comuns

| Sintoma | Solução |
|---|---|
| `password authentication failed` | O banco já existia com outra senha. Rode `docker exec gestao_vagas_postgres psql -U postgres -c "ALTER USER postgres PASSWORD 'sua_senha';"` |
| A página não abre | Confira no terminal se apareceu `Started GestaoVagasApplication`. O erro pode existir mesmo com `BUILD SUCCESS` no final. |
| Porta 8080 ocupada | Adicione `PORT=8081` ao `.env` e acesse pela porta 8081. |
| Testes falham com `401` | Feche o terminal e abra outro, para limpar variáveis de ambiente exportadas antes. |
| `Muitas tentativas de login` | Aguarde um minuto. |

> O `docker-compose.yml` não define um volume para o PostgreSQL. Evite remover o container (`docker compose down`) se quiser manter os dados.

## Autor

[Vinicius Davi](https://github.com/ViniciusProgrammer)
