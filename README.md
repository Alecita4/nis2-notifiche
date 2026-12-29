# Gestione delle notifiche di incidenti significativi NIS2

Applicazione web per **preparare, validare e conservare** le notifiche di incidenti significativi
che un soggetto NIS2 deve trasmettere al **CSIRT Italia**, secondo il D.Lgs. 138/2024 e la
tassonomia cyber dell'ACN (TC-ACN v2.0).

Project work di tesi – Corso di laurea in Informatica per le Aziende Digitali (L-31).
Contesto simulato: **NuvolaPMI S.r.l.**, fornitore fittizio di servizi cloud per PMI.

> ⚠️ Tutti i dati presenti nel progetto (persone, email, telefoni, indirizzi IP) sono **fittizi**.
> L'applicazione **non** invia nulla al CSIRT: prepara e conserva i documenti.

## Funzionalità principali
- Registrazione dell'incidente e **valutazione automatica della significatività** (Reg. UE 2024/2690, art. 7)
- **Scadenze** calcolate in automatico: pre-notifica (24 ore), notifica (72 ore), relazione finale (1 mese)
- **Classificazione** con la tassonomia TC-ACN v2.0 (caricata da file, 263 voci)
- **Validazione** dei campi obbligatori per ciascun adempimento
- Documenti trasmessi **immutabili**, con impronta **SHA-256** e verifica di integrità
- Esportazione in **JSON** e **PDF**
- **Riclassificazione** dopo la notifica, con storico e traccia di esecuzione
- **API REST** per l'integrazione con altri sistemi

## Tecnologie
| Componente | Tecnologia |
|---|---|
| Linguaggio | Java 21 |
| Framework | Spring Boot 4.1 (Spring MVC, Spring Data JPA, Bean Validation) |
| Interfaccia | Thymeleaf |
| Database | PostgreSQL 16 (in Docker), migrazioni con Flyway |
| PDF | OpenPDF |
| Test | JUnit 5, database H2 in memoria |
| Build | Maven (tramite Maven Wrapper) |

## Prerequisiti
Su Windows servono:
1. **Java 21** (JDK). Verifica: `java -version` → deve comparire `21`
2. **Docker Desktop**, avviato. Verifica: `docker --version`
3. **Git**. Verifica: `git --version`

Maven **non** va installato: il progetto contiene il *Maven Wrapper* (`mvnw.cmd`), che lo scarica da solo al primo avvio.

## Avvio passo per passo

### 1. Scarica il progetto
```powershell
git clone https://github.com/Alecita4/nis2-notifiche.git
cd nis2-notifiche
```

### 2. Avvia il database
```powershell
docker compose up -d
```
Avvia PostgreSQL in un container, sulla porta **5433**.
Verifica con `docker ps`: deve comparire il container di PostgreSQL con stato `Up`.

### 3. Avvia l'applicazione
```powershell
.\mvnw.cmd spring-boot:run
```
Al primo avvio:
- Flyway crea le tabelle (migrazioni da V1 a V5);
- l'applicazione carica la tassonomia dal file CSV.

L'avvio è completato quando nel terminale compare `Started Nis2NotificheApplication`.

### 4. Apri il browser
**http://localhost:8080**

### 5. Spegni tutto
- Applicazione: **Ctrl + C** nel terminale
- Database: `docker compose down` (i dati restano salvati)

## Eseguire i test
```powershell
.\mvnw.cmd clean test
```
Risultato atteso: `Tests run: 44, Failures: 0, Errors: 0`.
I test usano un database H2 in memoria: **non** serve avviare Docker.

## Comandi utili
| Comando | A cosa serve |
|---|---|
| `docker compose down -v` | Cancella il database (con tutti i dati) |
| `docker compose up -d` | Lo ricrea vuoto; le tabelle si ricreano al successivo avvio dell'app |
| `docker compose logs` | Mostra i messaggi del database | 


## Configurazione
Le impostazioni sono in `src/main/resources/application.properties`.
La password del database si può cambiare con la variabile d'ambiente `DB_PASSWORD`
(se non è impostata vale `nis2`, solo per l'ambiente di sviluppo).

## Problemi frequenti
| Problema | Causa | Soluzione |
|---|---|---|
| `password authentication failed` | Un PostgreSQL installato sul PC occupa la porta 5432 | Il progetto usa già la porta **5433**: controlla di non averla cambiata |
| `Connection refused` all'avvio | Il database non è acceso | Avvia Docker Desktop e poi `docker compose up -d` |
| `Port 8080 was already in use` | Un'altra applicazione usa la porta 8080 | Chiudila, oppure aggiungi `server.port=8081` in `application.properties` |
| `missing table` | Migrazioni non trovate | Controlla che i file `V*.sql` siano in `src/main/resources/db/migration` |

## API REST (principali)
| Metodo | Indirizzo | Descrizione |
|---|---|---|
| GET | `/api/incidenti` | Elenco degli incidenti |
| GET | `/api/incidenti/{id}` | Dettaglio di un incidente |
| POST | `/api/incidenti/{id}/{fase}/trasmissione` | Trasmissione di un adempimento |
| POST | `/api/incidenti/{id}/riclassificazione` | Riclassificazione dopo la notifica |
| GET | `/api/incidenti/{id}/traccia` | Traccia di esecuzione |
| GET | `/api/documenti/{id}/pdf` | PDF di un documento |
| GET | `/api/matrice-campi` | Matrice dei campi obbligatori |

Gli errori sono restituiti nel formato standard *Problem Details* (RFC 9457).

## Struttura del progetto
```
nis2-notifiche/
├── docs/                    documentazione (analisi, decisioni, scenario, guide)
├── src/main/java/.../
│   ├── api/                 API REST
│   ├── controller/          pagine web
│   ├── model/               entità del database
│   ├── repository/          accesso ai dati
│   ├── service/             logica dell'applicazione
│   └── validazione/         regole sui campi obbligatori
├── src/main/resources/
│   ├── db/migration/        script del database (Flyway)
│   ├── tassonomia/          tassonomia TC-ACN v2.0 in CSV
│   └── templates/           pagine Thymeleaf
├── src/test/                test automatici
├── docker-compose.yml       database PostgreSQL
└── tools/                   script di supporto (estrazione della tassonomia)
```

## Documentazione
- [Contesto](docs/01-contesto.md)
- [Analisi dei requisiti](docs/02-analisi.md)
- [Decisioni progettuali](docs/03-decisioni.md)
- [Matrice dei campi obbligatori](docs/matrice-campi.md)
- [Scenario simulato](docs/scenario/scenario-nuvolapmi.md)
- [Guida utente](docs/guida-utente.md)
- [Database: diagramma ER e dizionario dei dati](docs/database.md)
- Architettura: *in preparazione*
## Fonti normative
- Direttiva (UE) 2022/2555 (NIS2)
- D.Lgs. 4 settembre 2024, n. 138, art. 25
- Regolamento di esecuzione (UE) 2024/2690, art. 7
- ACN, Tassonomia Cyber TC-ACN v2.0 (novembre 2025)

## Autrice
Alessia Citarella – Project work di tesi, anno accademico 2026/2027