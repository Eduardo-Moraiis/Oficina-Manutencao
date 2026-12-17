CREATE TABLE cliente(
    id uuid primary key,
    nome varchar(150) not null,
    cpf varchar(11) not null unique,
    telefone varchar(11),
    email varchar(150),
    criado_em timestamptz not null default now()
);

CREATE TABLE veiculo(
    id uuid primary key,
    cliente_id uuid not null,
    placa varchar(7) not null unique,
    chassi varchar(17) not null unique,
    marca varchar(50) not null,
    modelo varchar(80) not null,
    ano integer not null,
    km_atual integer not null default 0 check (km_atual >= 0),
    criado_em timestamptz not null default now(),
    constraint fk_veiculos_clientes foreign key (cliente_id) references cliente(id)
);
