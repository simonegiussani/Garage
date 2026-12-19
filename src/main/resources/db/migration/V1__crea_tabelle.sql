create table proprietario (
    id             bigint generated always as identity primary key,
    codice_fiscale varchar(16)  not null unique,
    nome           varchar(80)  not null,
    cognome        varchar(80)  not null,
    telefono       varchar(20),
    email          varchar(120)
);

create table veicolo (
    id              bigint generated always as identity primary key,
    targa           varchar(10) not null unique,
    marca           varchar(50) not null,
    modello         varchar(50) not null,
    proprietario_id bigint      not null references proprietario (id),

    constraint targa_normalizzata check (targa = upper(targa) and targa not like '% %')
);

-- Una riga per ogni permanenza in officina: l'insieme delle righe di un veicolo e' il suo storico.
create table ingresso (
    id                      bigint generated always as identity primary key,
    veicolo_id              bigint      not null references veicolo (id),
    stato                   varchar(20) not null default 'ARRIVATO',
    descrizione             text,
    data_ingresso           timestamptz not null default now(),
    data_inizio_lavorazione timestamptz,
    data_fine_lavorazione   timestamptz,
    data_ritiro             timestamptz,

    constraint stato_valido check (stato in ('ARRIVATO', 'ACCETTATO', 'IN_LAVORAZIONE', 'PRONTO', 'RITIRATO')),
    constraint ritiro_coerente check ((stato = 'RITIRATO') = (data_ritiro is not null)),
    constraint inizio_dopo_ingresso check (data_inizio_lavorazione >= data_ingresso),
    constraint fine_dopo_inizio check (
        data_fine_lavorazione is null
        or (data_inizio_lavorazione is not null and data_fine_lavorazione >= data_inizio_lavorazione)),
    constraint ritiro_dopo_ingresso check (data_ritiro >= coalesce(data_fine_lavorazione, data_inizio_lavorazione, data_ingresso))
);

-- Un veicolo non puo' essere in officina due volte nello stesso momento.
create unique index ingresso_aperto_unico on ingresso (veicolo_id) where data_ritiro is null;

create index ingresso_per_periodo on ingresso (data_ingresso, data_ritiro);
