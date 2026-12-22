# Gestão de Vagas

Plataforma em Spring Boot que conecta empresas e candidatos.

- Empresa: cadastro, perfil, publicação, edição e exclusão de vagas, aprovação de candidatos.
- Candidato: cadastro, perfil com link de currículo, busca, candidatura e acompanhamento do status.

Requer Java 21 e Docker.

1. Crie um arquivo `.env` com `DATABASE_PASSWORD=sua_senha`.
2. `docker compose up -d`
3. Defina as variáveis e rode `./mvnw spring-boot:run`:

```
DATABASE_URL=jdbc:postgresql://localhost:5433/gestao_vagas
DATABASE_USERNAME=postgres
DATABASE_PASSWORD=sua_senha
SECURITY_TOKEN_SECRET=um_segredo_longo
SECURITY_TOKEN_SECRET_CANDIDATE=outro_segredo_longo
MANAGEMENT_ENDPOINTS=health,prometheus
```

Acesse http://localhost:8080.

Banco criado antes desta versão:

```sql
ALTER TABLE candidate ALTER COLUMN description TYPE varchar(1000);
ALTER TABLE company ALTER COLUMN description TYPE varchar(1000);
ALTER TABLE job ALTER COLUMN benefits TYPE varchar(1000);
```
