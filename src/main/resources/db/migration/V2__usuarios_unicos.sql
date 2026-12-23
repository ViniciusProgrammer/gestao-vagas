-- bancos criados pelo ddl-auto podem ter colunas menores
alter table candidate alter column description type varchar(1000);
alter table company alter column description type varchar(1000);
alter table job alter column benefits type varchar(1000);

alter table candidate add constraint uk_candidate_username unique (username);
alter table candidate add constraint uk_candidate_email unique (email);
alter table company add constraint uk_company_username unique (username);
alter table company add constraint uk_company_email unique (email);
