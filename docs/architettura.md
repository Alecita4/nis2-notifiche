# Architettura

L'applicazione è un **monolite Spring Boot** organizzato a **livelli**: ogni livello ha un compito
preciso e usa solo il livello sotto di sé. Le stesse funzioni sono raggiungibili sia dalle
**pagine web** (Thymeleaf) sia dalle **API REST** (JSON), che condividono la stessa logica.

## Vista d'insieme

```mermaid
flowchart TB
    utente["Browser<br/>(referente)"]
    client["Altri sistemi<br/>(client REST)"]

    subgraph app["Applicazione Spring Boot"]
        direction TB
        web["controller<br/>pagine web (Thymeleaf)"]
        api["api<br/>API REST (JSON, Problem Details)"]
        svc["service<br/>logica: valutazione, scadenze, trasmissione,<br/>riclassificazione, traccia, PDF"]
        val["validazione<br/>campi obbligatori per adempimento"]
        repo["repository<br/>Spring Data JPA"]
        model["model<br/>entità JPA"]
    end

    db[("PostgreSQL 16")]
    flyway["Flyway<br/>migrazioni V1–V5"]
    csv["tassonomia/tc-acn_v2.0.csv"]

    utente --> web
    client --> api
    web --> svc
    api --> svc
    svc --> val
    svc --> repo
    repo --> model
    repo --> db
    flyway --> db
    csv -->|caricata all'avvio| svc
```

## I livelli e i package

| Package | Livello | Classi principali | Compito |
|---|---|---|---|
| `controller` | Presentazione web | `IncidenteController`, `AdempimentoController`, `RiclassificazioneController`, `GestoreErrori`, `ConfigurazioneModuli` | Ricevono i moduli, chiamano i service, scelgono la pagina da mostrare |
| `api` | Presentazione REST | `IncidenteApiController`, `ApiGestoreErrori`, record `IncidenteSintesi`, `DocumentoSintesi`, `RichiestaRiclassificazione` | Stesse operazioni in JSON; errori nel formato Problem Details (RFC 9457) |
| `service` | Logica applicativa | `IncidenteService`, `TrasmissioneService`, `RiclassificazioneService`, `ValutatoreSignificativita`, `TassonomiaService`, `CaricatoreTassonomia`, `PdfService`, `TracciaService` | Tutte le regole: significatività, scadenze, ordine degli adempimenti, immutabilità |
| `validazione` | Logica applicativa | `ValidatoreAdempimenti`, gruppi `ControlliPreNotifica` / `ControlliNotifica` / `ControlliRelazioneFinale`, `GeneratoreMatrice` | Campi obbligatori per ciascun adempimento e matrice dei campi |
| `repository` | Accesso ai dati | `IncidenteRepository`, `DocumentoRepository`, `RiclassificazioneRepository`, ... | Lettura e scrittura nel database tramite Spring Data JPA |
| `model` | Dominio | `Incidente`, `Documento`, `Riclassificazione`, `VoceTassonomia`, enum | Entità che corrispondono alle tabelle (vedi [database](database.md)) |

**Regola principale:** le regole che contano stanno **nel service**, non nei controller.
Così valgono allo stesso modo per le pagine web e per le API (vedi ADR-012).

## Flusso di una trasmissione

Cosa succede quando l'operatore preme **Salva e trasmetti**:

```mermaid
sequenceDiagram
    actor Op as Operatore
    participant C as AdempimentoController
    participant I as IncidenteService
    participant T as TrasmissioneService
    participant V as ValidatoreAdempimenti
    participant R as DocumentoRepository
    participant DB as PostgreSQL

    Op->>C: Salva e trasmetti (modulo)
    C->>I: salvaBozza(dati)
    I->>DB: aggiorna incidente
    C->>T: trasmetti(incidente, tipo)
    T->>T: incidente significativo?
    T->>T: adempimento precedente già trasmesso?
    T->>V: verifica campi obbligatori
    alt mancano campi
        V-->>C: DocumentoIncompletoException
        C-->>Op: pagina con l'elenco dei campi mancanti
    else tutto completo
        T->>T: crea ContenutoDocumento, serializza in JSON
        T->>T: calcola impronta SHA-256
        T->>R: salva Documento (immutabile)
        R->>DB: INSERT documento
        C-->>Op: dettaglio con il documento trasmesso
    end
```

## Aspetti trasversali

| Aspetto | Come è gestito |
|---|---|
| **Transazioni** | `@Transactional` sui service: un'operazione riesce tutta o non lascia tracce |
| **Struttura del database** | Flyway applica le migrazioni all'avvio; Hibernate si limita a verificarla (`ddl-auto=validate`) |
| **Integrità dei documenti** | JSON congelato + impronta SHA-256 + entità `@Immutable` |
| **Gestione degli errori** | `GestoreErrori` per le pagine, `ApiGestoreErrori` per le API (400, 409, 422 con l'elenco dei campi mancanti) |
| **Dati di riferimento** | Tassonomia caricata da CSV all'avvio; regole di significatività nel database |
| **Test** | 44 test automatici su database H2 in memoria (profilo `test`), compreso lo scenario simulato completo |

## Limiti noti
- **Nessuna autenticazione**: chiunque raggiunga l'applicazione può usarla, e lo storico non registra *chi*
  ha fatto un'operazione. In un uso reale si aggiungerebbe Spring Security con utenti e ruoli.
- **Nessun invio reale** al CSIRT: la trasmissione è simulata.
- **Ambiente di sviluppo**: password di default e database locale in Docker, non adatti alla produzione.