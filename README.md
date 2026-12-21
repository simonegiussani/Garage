# Officina JKR

REST API built with Quarkus to manage the vehicles in a repair garage: which vehicles are present,
the status of their repair, the history of each vehicle and an Excel export.
A simple web dashboard uses the API from the browser.

## Technologies

Java 21, Quarkus 3.40, Hibernate ORM with Panache, PostgreSQL 16, Flyway, Apache POI, Docker.

## Run with Docker

Only Docker is required. This command builds the application and starts it with its database:

```bash
docker compose up --build
```

Open the dashboard at <http://localhost:8080>. The tables are created automatically.

To load some sample data, run this once in another terminal:

```bash
docker compose exec -T db psql -U officina -d officina < sample-data.sql
```

To stop everything, press `Ctrl+C`. To also delete the data, run `docker compose down -v`.

## Run without Docker

You need Java 21 or later and PostgreSQL.

1. Create the database: `createdb officina`
2. Copy `.env.example` to `.env` and enter your PostgreSQL user and password.
3. Start the application: `./mvnw quarkus:dev`
4. Optionally load the sample data: `psql -d officina -f sample-data.sql`
5. Open the dashboard at <http://localhost:8080>

## Dashboard

The home page shows how many vehicles are in each status, what to do next for each of them, the last 7 days,
the history of a vehicle and a link to the Excel file. The board has one column for each
status, now or on a chosen day. Two more pages list vehicles and owners. It also has forms to add owners, vehicles and arrivals, and each vehicle can be moved to
another status with its button or by dragging it to another column. The page is in Italian, while the API is in
English. It is plain HTML, CSS and JavaScript and only calls the API described below.

## API

| Method | Path | Description |
|---|---|---|
| GET | `/vehicles/present` | Vehicles in the garage right now |
| GET | `/vehicles/present?date=2026-12-18` | Vehicles that were in the garage on that day |
| GET | `/vehicles/present/excel` | Excel file with the vehicles in the garage today |
| GET | `/vehicles/{licensePlate}/history` | Every visit of a vehicle, from the most recent |
| GET, POST | `/vehicles` | List or register vehicles |
| GET, POST | `/owners` | List or register owners |
| POST | `/visits` | Register the arrival of a vehicle |
| PUT | `/visits/{id}/status` | Move a visit to the next status |

A day includes the vehicles that arrived or were collected during that day, in Italian time.
Dates in JSON are in UTC, the Excel file is in Italian and uses Italian time.

### Status

A visit goes through these statuses, one at a time and in this order. Until the vehicle is collected,
a visit that is `IN_PROGRESS` or `READY` can go back to `ACCEPTED`, which clears its start and finish dates.

| Status | Meaning | Date saved |
|---|---|---|
| `ARRIVED` | The vehicle is in the garage | `arrivedAt` |
| `ACCEPTED` | The repair has been accepted | |
| `IN_PROGRESS` | The repair has started | `startedAt` |
| `READY` | The repair is finished | `finishedAt` |
| `COLLECTED` | The owner has collected the vehicle | `collectedAt` |

### Example

Use the `id` returned by each request in the next one.

```bash
curl -H "Content-Type: application/json" localhost:8080/owners \
  -d '{"taxCode":"NREPLA75D04F205W","firstName":"Paola","lastName":"Neri","phone":"3335556666"}'

curl -H "Content-Type: application/json" localhost:8080/vehicles \
  -d '{"licensePlate":"XY987ZW","brand":"Opel","model":"Corsa","ownerId":1}'

curl -H "Content-Type: application/json" localhost:8080/visits \
  -d '{"licensePlate":"XY987ZW","description":"Oil change"}'

curl -X PUT -H "Content-Type: application/json" localhost:8080/visits/1/status \
  -d '{"status":"ACCEPTED"}'
```

### Errors

| Code | Reason |
|---|---|
| 400 | Missing or invalid data |
| 404 | Owner, vehicle or visit not found |
| 409 | Duplicate data, vehicle already in the garage or status not allowed |

## Structure

```text
src/main/java/it/giussani/officina
├── web           endpoints
├── service       garage rules and Excel export
└── persistence
    ├── model        tables as Java classes
    └── repository   database queries

src/main/resources
├── db/migration         Flyway scripts that create the tables
└── META-INF/resources   dashboard (HTML, CSS, JavaScript)
```

There are three tables: `owner`, `vehicle` and `visit`. Each visit is one stay of a vehicle in the garage,
so the visits of a vehicle are its history.

## Tests

The tests use a separate database, which is emptied at every run:

```bash
createdb officina_test
./mvnw test
```
