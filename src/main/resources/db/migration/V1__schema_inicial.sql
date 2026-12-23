create table candidate (
    id uuid primary key,
    name varchar(255),
    username varchar(255),
    email varchar(255),
    password varchar(255),
    description varchar(1000),
    curriculum varchar(255),
    create_at timestamp(6)
);

create table company (
    id uuid primary key,
    username varchar(255),
    email varchar(255),
    password varchar(255),
    website varchar(255),
    name varchar(255),
    description varchar(1000),
    create_at timestamp(6)
);

create table job (
    id uuid primary key,
    description varchar(255),
    benefits varchar(1000),
    level varchar(255),
    company_id uuid not null references company (id),
    create_at timestamp(6)
);

create table apply_jobs (
    id uuid primary key,
    candidate_id uuid references candidate (id),
    job_id uuid references job (id),
    status varchar(255),
    local_date_time timestamp(6)
);
