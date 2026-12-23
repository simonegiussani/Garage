# Officina JKR

API REST con Quarkus per gestire i veicoli di un'officina: quali sono presenti, a che punto è la lavorazione,
lo storico di ogni veicolo e l'export in Excel. Una semplice pagina web usa l'API dal browser.

## Avvio rapido con Docker

Serve solo [Docker Desktop](https://www.docker.com/products/docker-desktop/), installato e **aperto**.
Java e PostgreSQL non servono: sono già dentro i container.

**1. Scarica il progetto**

```bash
git clone https://github.com/simonegiussani/Garage.git
cd Garage
```

**2. Avvia applicazione e database**

```bash
docker compose up --build
```

La prima volta ci vuole un po', perché Docker scarica le immagini e compila il progetto.
È pronto quando nel terminale compare `Listening on: http://0.0.0.0:8080`.

**3. Apri la pagina**

<http://localhost:8080>

Le tabelle vengono create da sole, ma il database all'inizio è vuoto.

**4. Carica i dati di esempio** (facoltativo, una volta sola)

Lascia aperto il primo terminale e, in un secondo terminale nella cartella `Garage`, esegui:

```bash
docker compose exec -T db psql -U officina -d officina < sample-data.sql
```

Su Windows, con PowerShell:

```powershell
Get-Content sample-data.sql | docker compose exec -T db psql -U officina -d officina
```

Poi ricarica la pagina.

**5. Ferma tutto**

Premi `Ctrl+C` nel primo terminale. I dati restano salvati per la volta dopo.
Per cancellare anche quelli: `docker compose down -v`.

### Se qualcosa non va

| Problema | Soluzione |
|---|---|
| `Cannot connect to the Docker daemon` | Docker Desktop è chiuso: aprilo e riprova |
| `port is already allocated` | La porta 8080 è occupata: usa `APP_PORT=8090 docker compose up --build` (in PowerShell: `$env:APP_PORT=8090; docker compose up --build`) e apri <http://localhost:8090> |
| `duplicate key value` caricando i dati | I dati di esempio ci sono già |

## Tecnologie

Java 21, Quarkus 3.40, Hibernate ORM con Panache, PostgreSQL 16, Flyway, Apache POI, Docker.

## Avvio senza Docker

Servono Java 21 o successivo e PostgreSQL.

1. Crea il database: `createdb officina`
2. Copia `.env.example` in `.env` e inserisci utente e password del tuo PostgreSQL
3. Avvia l'applicazione: `./mvnw quarkus:dev`
4. Se vuoi, carica i dati di esempio: `psql -d officina -f sample-data.sql`
5. Apri <http://localhost:8080>

## Pagina web

La Home mostra quanti veicoli sono in officina, gli ultimi 7 giorni, quanti sono in ogni stato e cosa fare per
ciascuno. Da lì si cerca lo storico di un veicolo e si scarica l'Excel.

La Lavagna ha una colonna per ogni stato, adesso o in un giorno scelto. Un veicolo cambia stato con il suo
pulsante o trascinandolo in un'altra colonna. Altre due pagine elencano veicoli e proprietari:
i veicoli si possono cercare per targa, modello o proprietario.

È fatta con HTML, CSS e JavaScript semplici e usa solo l'API descritta qui sotto.

## API

| Metodo | Indirizzo | Cosa fa |
|---|---|---|
| GET | `/vehicles/present` | Veicoli in officina adesso |
| GET | `/vehicles/present?date=2026-12-18` | Veicoli in officina in quel giorno |
| GET | `/vehicles/present/excel` | File Excel dei veicoli in officina oggi |
| GET | `/vehicles/{licensePlate}/history` | Storico di un veicolo, dal più recente |
| GET, POST | `/vehicles` | Elenca o registra i veicoli |
| GET, POST | `/owners` | Elenca o registra i proprietari |
| POST | `/visits` | Registra l'arrivo di un veicolo |
| PUT | `/visits/{id}/status` | Cambia lo stato di una lavorazione |

Un giorno comprende anche i veicoli arrivati o ritirati durante quel giorno, in ora italiana.
Le date nel JSON sono in UTC, quelle nel file Excel in ora italiana.

### Stati

Gli stati si seguono uno alla volta, in quest'ordine. Finché il veicolo non è ritirato, da `IN_PROGRESS` o `READY`
si può tornare ad `ACCEPTED`: in quel caso le date di inizio e fine lavorazione vengono cancellate.

| Stato | Significato | Data salvata |
|---|---|---|
| `ARRIVED` | Arrivato | `arrivedAt` |
| `ACCEPTED` | Accettato | |
| `IN_PROGRESS` | In lavorazione | `startedAt` |
| `READY` | Pronto | `finishedAt` |
| `COLLECTED` | Ritirato | `collectedAt` |

### Esempio

Usa l'`id` restituito da ogni richiesta in quella successiva.

```bash
curl -H "Content-Type: application/json" localhost:8080/owners \
  -d '{"taxCode":"NREPLA75D04F205W","firstName":"Paola","lastName":"Neri","phone":"3335556666"}'

curl -H "Content-Type: application/json" localhost:8080/vehicles \
  -d '{"licensePlate":"XY987ZW","brand":"Opel","model":"Corsa","ownerId":1}'

curl -H "Content-Type: application/json" localhost:8080/visits \
  -d '{"licensePlate":"XY987ZW","description":"Cambio olio"}'

curl -X PUT -H "Content-Type: application/json" localhost:8080/visits/1/status \
  -d '{"status":"ACCEPTED"}'
```

### Errori

| Codice | Motivo |
|---|---|
| 400 | Dati mancanti o non validi |
| 404 | Proprietario, veicolo o lavorazione non trovati |
| 409 | Dati già presenti, veicolo già in officina o cambio di stato non permesso |

## Struttura

```text
src/main/java/it/giussani/officina
├── web           endpoint
│   ├── model        dati ricevuti (Request) e restituiti (DTO)
│   └── mapper       da classi del database a DTO, da errori a risposte HTTP
├── service       regole dell'officina ed export Excel
└── persistence
    ├── model        tabelle come classi Java
    └── repository   query sul database

src/main/resources
├── db/migration         script Flyway che creano le tabelle
└── META-INF/resources   pagina web (HTML, CSS, JavaScript)
```

Ogni richiesta passa da `web` a `service` a `persistence`. Quando un'operazione può fallire, il service
restituisce un `Result`: contiene i dati se è andata bene, altrimenti il tipo di errore e il messaggio.

Le tabelle sono tre: `owner`, `vehicle` e `visit`. Ogni riga di `visit` è una permanenza in officina,
quindi le righe di un veicolo sono il suo storico.

## Test

I test usano un database separato, che viene svuotato a ogni esecuzione:

```bash
createdb officina_test
./mvnw test
```
