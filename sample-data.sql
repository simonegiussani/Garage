-- Sample data to try the API. Run it once, on an empty database, after the first start of the application.

insert into owner (tax_code, first_name, last_name, phone, email) values
    ('RSSMRA80A01F205X', 'Mario', 'Rossi',   '3331112222', 'mario.rossi@example.com'),
    ('BNCLRA85B41F205Y', 'Laura', 'Bianchi', '3332223333', 'laura.bianchi@example.com'),
    ('VRDLCU90C03F205Z', 'Luca',  'Verdi',   '3334445555', 'luca.verdi@example.com');

insert into vehicle (license_plate, brand, model, owner_id)
select v.license_plate, v.brand, v.model, owner.id
from (values
    ('AB123CD', 'Fiat',       'Panda',  'RSSMRA80A01F205X'),
    ('EF456GH', 'Volkswagen', 'Golf',   'RSSMRA80A01F205X'),
    ('IL789MN', 'Toyota',     'Yaris',  'BNCLRA85B41F205Y'),
    ('OP012QR', 'Ford',       'Fiesta', 'VRDLCU90C03F205Z'),
    ('ST345UV', 'Renault',    'Clio',   'VRDLCU90C03F205Z')
) as v (license_plate, brand, model, tax_code)
join owner on owner.tax_code = v.tax_code;

-- Dates are relative to now, so there are always vehicles in the garage today.
insert into visit (vehicle_id, status, description, arrived_at, started_at, finished_at, collected_at)
select vehicle.id, v.status, v.description,
       now() - v.arrived, now() - v.started, now() - v.finished, now() - v.collected
from (values
    ('AB123CD', 'COLLECTED',   'Full service',        interval '30 days', interval '29 days', interval '28 days', interval '27 days'),
    ('ST345UV', 'COLLECTED',   'Inspection',          interval '10 days', interval '9 days',  interval '8 days',  interval '7 days'),
    ('OP012QR', 'READY',       'Battery replacement', interval '4 days',  interval '3 days',  interval '2 days',  null),
    ('AB123CD', 'IN_PROGRESS', 'Brake replacement',   interval '3 days',  interval '1 day',   null,               null),
    ('IL789MN', 'ACCEPTED',    'Tyre change',         interval '1 day',   null,               null,               null),
    ('EF456GH', 'ARRIVED',     'Engine noise',        interval '1 hour',  null,               null,               null)
) as v (license_plate, status, description, arrived, started, finished, collected)
join vehicle on vehicle.license_plate = v.license_plate
order by v.arrived desc;
