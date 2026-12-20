-- Renames tables, columns, constraints and statuses to English. Existing data is kept.

alter table proprietario rename to owner;
alter table owner rename column codice_fiscale to tax_code;
alter table owner rename column nome to first_name;
alter table owner rename column cognome to last_name;
alter table owner rename column telefono to phone;
alter table owner rename constraint proprietario_pkey to owner_pkey;
alter table owner rename constraint proprietario_codice_fiscale_key to owner_tax_code_key;
alter sequence proprietario_id_seq rename to owner_id_seq;

alter table veicolo rename to vehicle;
alter table vehicle rename column targa to license_plate;
alter table vehicle rename column marca to brand;
alter table vehicle rename column modello to model;
alter table vehicle rename column proprietario_id to owner_id;
alter table vehicle rename constraint veicolo_pkey to vehicle_pkey;
alter table vehicle rename constraint veicolo_targa_key to vehicle_license_plate_key;
alter table vehicle rename constraint veicolo_proprietario_id_fkey to vehicle_owner_id_fkey;
alter table vehicle rename constraint targa_normalizzata to license_plate_normalized;
alter sequence veicolo_id_seq rename to vehicle_id_seq;

-- One row for every stay in the garage: all the rows of a vehicle are its history.
alter table ingresso rename to visit;
alter table visit rename column veicolo_id to vehicle_id;
alter table visit rename column stato to status;
alter table visit rename column descrizione to description;
alter table visit rename column data_ingresso to arrived_at;
alter table visit rename column data_inizio_lavorazione to started_at;
alter table visit rename column data_fine_lavorazione to finished_at;
alter table visit rename column data_ritiro to collected_at;
alter table visit rename constraint ingresso_pkey to visit_pkey;
alter table visit rename constraint ingresso_veicolo_id_fkey to visit_vehicle_id_fkey;
alter table visit rename constraint inizio_dopo_ingresso to started_after_arrival;
alter table visit rename constraint fine_dopo_inizio to finished_after_start;
alter table visit rename constraint ritiro_dopo_ingresso to collected_after_arrival;
alter index ingresso_aperto_unico rename to visit_one_open_per_vehicle;
alter index ingresso_per_periodo rename to visit_period;
alter sequence ingresso_id_seq rename to visit_id_seq;

alter table visit drop constraint stato_valido;
alter table visit drop constraint ritiro_coerente;

update visit set status = case status
    when 'ARRIVATO' then 'ARRIVED'
    when 'ACCETTATO' then 'ACCEPTED'
    when 'IN_LAVORAZIONE' then 'IN_PROGRESS'
    when 'PRONTO' then 'READY'
    when 'RITIRATO' then 'COLLECTED'
end;

alter table visit alter column status set default 'ARRIVED';
alter table visit add constraint status_valid
    check (status in ('ARRIVED', 'ACCEPTED', 'IN_PROGRESS', 'READY', 'COLLECTED'));
alter table visit add constraint collected_consistent
    check ((status = 'COLLECTED') = (collected_at is not null));
