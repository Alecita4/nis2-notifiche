# Database

Il database è **PostgreSQL 16**. La struttura è creata e aggiornata da **Flyway**
con le migrazioni in `src/main/resources/db/migration`:

| Migrazione | Contenuto |
|---|---|
| V1 | Servizi, incidenti, documenti (e i 3 servizi di NuvolaPMI) |
| V2 | Versioni e voci della tassonomia TC-ACN |
| V3 | Regole di significatività e loro condizioni |
| V4 | Classificazione dell'incidente collegata alla tassonomia |
| V5 | Storico delle riclassificazioni |

Il diagramma e il dizionario sono stati ricavati **dal database reale** con le query
in [`query/struttura_database.sql`](query/struttura_database.sql), non scritti a memoria.
La tabella tecnica `flyway_schema_history`, usata da Flyway per registrare le migrazioni
eseguite, è esclusa.

## Diagramma ER

```mermaid
erDiagram
    servizio ||--o{ incidente : "è colpito da"
    incidente ||--o{ documento : "produce"
    incidente ||--o{ riclassificazione : "ha"
    documento ||--o{ riclassificazione : "notifica di riferimento"
    voce_tassonomia |o--o{ incidente : "classifica (tipo, impatto, severità)"
    voce_tassonomia |o--o{ riclassificazione : "classificazione precedente"
    voce_tassonomia ||--o{ riclassificazione : "classificazione nuova"
    tassonomia_versione ||--o{ voce_tassonomia : "contiene"
    voce_tassonomia |o--o{ voce_tassonomia : "è padre di"
    regola_significativita ||--o{ condizione_regola : "è composta da"

    servizio {
        bigint id PK
        varchar codice
        varchar nome
        int utenti_totali
    }
    incidente {
        bigint id PK
        bigint servizio_id FK
        varchar stato
        boolean significativo
        timestamp creato_il
        varchar referente_nome
        varchar referente_email
        varchar referente_telefono
        timestamp data_ora_conoscenza
        timestamp data_ora_inizio
        varchar descrizione_sintetica
        varchar sospetto_malevolo
        varchar impatto_transfrontaliero
        int minuti_indisponibilita
        int utenti_degradati
        int minuti_degrado
        boolean dati_compromessi
        int utenti_dati_compromessi
        varchar descrizione_impatto
        varchar indicatori_compromissione
        varchar descrizione_dettagliata
        varchar causa_originaria
        varchar misure_adottate
        varchar misure_in_corso
        bigint tipo_minaccia_id FK
        bigint impatto_id FK
        bigint severita_id FK
    }
    documento {
        bigint id PK
        bigint incidente_id FK
        varchar tipo
        varchar stato
        int versione
        varchar contenuto_json
        varchar hash_sha256
        timestamp trasmesso_il
    }
    riclassificazione {
        bigint id PK
        bigint incidente_id FK
        int numero
        timestamp effettuata_il
        varchar motivazione
        bigint tipo_minaccia_prec_id FK
        bigint impatto_prec_id FK
        bigint severita_prec_id FK
        bigint tipo_minaccia_nuovo_id FK
        bigint impatto_nuovo_id FK
        bigint severita_nuova_id FK
        bigint notifica_riferimento_id FK
    }
    tassonomia_versione {
        bigint id PK
        varchar nome
        varchar versione
        varchar data_pubblicazione
        date data_acquisizione
        varchar file_origine
        boolean attiva
        timestamp caricata_il
    }
    voce_tassonomia {
        bigint id PK
        bigint versione_id FK
        varchar livello
        varchar codice
        varchar nome
        varchar descrizione
        bigint padre_id FK
    }
    regola_significativita {
        bigint id PK
        varchar codice
        varchar descrizione
        varchar fonte
        boolean attiva
    }
    condizione_regola {
        bigint id PK
        bigint regola_id FK
        varchar grandezza
        varchar operatore
        numeric soglia
    }
```

### Come si legge
- `PK` (*primary key*): chiave primaria, identifica la riga. `FK` (*foreign key*): chiave esterna, punta a un'altra tabella.
- I simboli alle estremità delle linee indicano la **cardinalità**:
  `||` = esattamente uno, `|o` = zero o uno, `o{` = zero o più.
  Esempio: `servizio ||--o{ incidente` → ogni incidente riguarda **un** servizio; un servizio può avere **zero o più** incidenti.
- Per leggibilità, i collegamenti multipli verso `voce_tassonomia` sono raggruppati in una sola linea:
  `incidente` ha 3 chiavi esterne (tipo di minaccia, impatto, severità), `riclassificazione` ne ha 3
  per la classificazione precedente e 3 per quella nuova.

### Gruppi di tabelle
| Gruppo | Tabelle | Caratteristica |
|---|---|---|
| Dati di riferimento | `servizio`, `tassonomia_versione`, `voce_tassonomia`, `regola_significativita`, `condizione_regola` | Caricati dalle migrazioni o all'avvio; cambiano raramente |
| Dati operativi | `incidente` | Compilato progressivamente dall'operatore |
| Dati storici | `documento`, `riclassificazione` | **Immutabili**: una volta scritti non si modificano (`@Immutable`) |

---

## Dizionario dei dati

Legenda: **Obbl.** = la colonna non può essere vuota (`NOT NULL`).
`varchar(n)` = testo di al massimo *n* caratteri.

### servizio
I servizi offerti da NuvolaPMI che possono essere colpiti da un incidente. Contiene 3 righe (S1, S2, S3).

| Colonna | Tipo | Obbl. | Descrizione |
|---|---|:---:|---|
| id | bigint | ✔ | Identificativo (PK) |
| codice | varchar(10) | ✔ | Codice breve del servizio (es. `S2`) |
| nome | varchar(100) | ✔ | Nome del servizio (es. *Posta elettronica aziendale*) |
| utenti_totali | integer | ✔ | Numero di utenti del servizio; serve a calcolare le percentuali delle regole R2 e R3 |

### incidente
Il fascicolo dell'incidente: contiene tutti i dati inseriti dall'operatore nelle varie fasi.

| Colonna | Tipo | Obbl. | Descrizione |
|---|---|:---:|---|
| id | bigint | ✔ | Identificativo (PK) |
| servizio_id | bigint | ✔ | Servizio colpito (FK → `servizio`) |
| stato | varchar(30) | ✔ | Stato dell'incidente (enum `StatoIncidente`, es. `SIGNIFICATIVO`, `NON_SIGNIFICATIVO`, `CHIUSO`) |
| significativo | boolean | | Esito della valutazione di significatività |
| creato_il | timestamp | ✔ | Momento della registrazione nell'applicazione |
| referente_nome | varchar(100) | | Nome e cognome del referente per il CSIRT |
| referente_email | varchar(150) | | E-mail del referente |
| referente_telefono | varchar(30) | | Telefono del referente |
| data_ora_conoscenza | timestamp | ✔ | Momento in cui l'azienda è venuta a conoscenza dell'incidente; da qui decorrono le scadenze di 24 e 72 ore |
| data_ora_inizio | timestamp | | Momento di inizio dell'incidente, se noto |
| descrizione_sintetica | varchar(1000) | | Descrizione breve (pre-notifica) |
| sospetto_malevolo | varchar(10) | | Sospetto di atto illegittimo o malevolo (enum `Risposta`) |
| impatto_transfrontaliero | varchar(10) | | Possibile impatto transfrontaliero (enum `Risposta`) |
| minuti_indisponibilita | integer | | Minuti di indisponibilità totale (regola R1) |
| utenti_degradati | integer | | Utenti con servizio degradato (regola R2) |
| minuti_degrado | integer | | Durata del degrado in minuti (regola R2) |
| dati_compromessi | boolean | | Presenza di dati compromessi (regola R3) |
| utenti_dati_compromessi | integer | | Utenti con dati compromessi (regola R3) |
| descrizione_impatto | varchar(4000) | | Descrizione dell'impatto (notifica) |
| indicatori_compromissione | varchar(4000) | | Indicatori di compromissione, se disponibili (notifica) |
| descrizione_dettagliata | varchar(4000) | | Descrizione dettagliata (relazione finale) |
| causa_originaria | varchar(4000) | | Tipo di minaccia o causa originaria (relazione finale) |
| misure_adottate | varchar(4000) | | Misure di attenuazione adottate (relazione finale) |
| misure_in_corso | varchar(4000) | | Misure di attenuazione in corso (relazione finale) |
| tipo_minaccia_id | bigint | | Classificazione: tipo di minaccia, prefisso `TT:` (FK → `voce_tassonomia`) |
| impatto_id | bigint | | Classificazione: impatto, prefisso `BC:IM_` (FK → `voce_tassonomia`) |
| severita_id | bigint | | Classificazione: severità, prefisso `BC:SE_` (FK → `voce_tassonomia`) |

Quasi tutte le colonne sono facoltative **a livello di database**, perché l'incidente si compila
un po' alla volta. L'obbligatorietà per ciascun adempimento è controllata dall'applicazione
(Bean Validation a gruppi): vedi la [matrice dei campi obbligatori](matrice-campi.md).

### documento
I documenti trasmessi (pre-notifica, notifica, relazione finale). **Immutabili.**

| Colonna | Tipo | Obbl. | Descrizione |
|---|---|:---:|---|
| id | bigint | ✔ | Identificativo (PK) |
| incidente_id | bigint | ✔ | Incidente a cui appartiene (FK → `incidente`) |
| tipo | varchar(20) | ✔ | Adempimento (enum `TipoDocumento`: `PRE_NOTIFICA`, `NOTIFICA`, `RELAZIONE_FINALE`) |
| stato | varchar(20) | ✔ | Stato del documento (enum `StatoDocumento`, es. `TRASMESSO`) |
| versione | integer | ✔ | Numero di versione del documento |
| contenuto_json | varchar(100000) | | Contenuto completo del documento in JSON, "congelato" al momento della trasmissione |
| hash_sha256 | varchar(64) | | Impronta SHA-256 del contenuto JSON, per la verifica di integrità |
| trasmesso_il | timestamp | | Momento della trasmissione |

### riclassificazione
Storico delle riclassificazioni effettuate dopo la trasmissione della notifica. **Immutabile.**
Vincolo di unicità: una sola riclassificazione per coppia (`incidente_id`, `numero`).

| Colonna | Tipo | Obbl. | Descrizione |
|---|---|:---:|---|
| id | bigint | ✔ | Identificativo (PK) |
| incidente_id | bigint | ✔ | Incidente riclassificato (FK → `incidente`) |
| numero | integer | ✔ | Numero progressivo della riclassificazione per l'incidente (1, 2, ...) |
| effettuata_il | timestamp | ✔ | Momento della riclassificazione |
| motivazione | varchar(2000) | ✔ | Motivazione del cambiamento (almeno 10 caratteri, controllo applicativo) |
| tipo_minaccia_prec_id | bigint | | Tipo di minaccia **prima** (FK → `voce_tassonomia`) |
| impatto_prec_id | bigint | | Impatto **prima** (FK → `voce_tassonomia`) |
| severita_prec_id | bigint | | Severità **prima** (FK → `voce_tassonomia`) |
| tipo_minaccia_nuovo_id | bigint | ✔ | Tipo di minaccia **dopo** (FK → `voce_tassonomia`) |
| impatto_nuovo_id | bigint | ✔ | Impatto **dopo** (FK → `voce_tassonomia`) |
| severita_nuova_id | bigint | ✔ | Severità **dopo** (FK → `voce_tassonomia`) |
| notifica_riferimento_id | bigint | ✔ | Notifica già trasmessa che la riclassificazione supera (FK → `documento`) |

### tassonomia_versione
Le versioni della tassonomia caricate nel sistema. Una sola è attiva.

| Colonna | Tipo | Obbl. | Descrizione |
|---|---|:---:|---|
| id | bigint | ✔ | Identificativo (PK) |
| nome | varchar(100) | ✔ | Nome della tassonomia (es. *Tassonomia Cyber ACN*) |
| versione | varchar(20) | ✔ | Versione (es. `2.0`) |
| data_pubblicazione | varchar(30) | | Data di pubblicazione come indicata nel documento ACN (es. *Novembre 2025*); è testo perché la fonte non riporta il giorno |
| data_acquisizione | date | ✔ | Data in cui la versione è stata acquisita nel progetto |
| file_origine | varchar(200) | ✔ | File CSV da cui sono state caricate le voci |
| attiva | boolean | ✔ | Indica la versione in uso |
| caricata_il | timestamp | ✔ | Momento del caricamento nel database |

### voce_tassonomia
Le voci della tassonomia TC-ACN v2.0: 263 righe (4 macro, 21 predicati, 19 sotto-predicati, 219 valori).

| Colonna | Tipo | Obbl. | Descrizione |
|---|---|:---:|---|
| id | bigint | ✔ | Identificativo (PK) |
| versione_id | bigint | ✔ | Versione della tassonomia (FK → `tassonomia_versione`) |
| livello | varchar(20) | ✔ | Livello nell'albero (enum `LivelloTassonomia`: `MACRO`, `PREDICATO`, `SOTTOPREDICATO`, `VALORE`) |
| codice | varchar(40) | ✔ | Codice ufficiale ACN (es. `TT:MA_RA`) |
| nome | varchar(150) | ✔ | Nome della voce (es. *Ransomware*) |
| descrizione | varchar(2000) | | Definizione della voce |
| padre_id | bigint | | Voce di livello superiore (FK → `voce_tassonomia`, relazione ricorsiva); vuoto per le macro |

### regola_significativita
Le regole per stabilire se un incidente è significativo (Reg. UE 2024/2690, art. 7).

| Colonna | Tipo | Obbl. | Descrizione |
|---|---|:---:|---|
| id | bigint | ✔ | Identificativo (PK) |
| codice | varchar(10) | ✔ | Codice della regola (`R1`, `R2`, `R3`) |
| descrizione | varchar(500) | ✔ | Descrizione della regola |
| fonte | varchar(200) | ✔ | Riferimento normativo |
| attiva | boolean | ✔ | Indica se la regola è applicata |

### condizione_regola
Le condizioni che compongono una regola. Una regola è soddisfatta se **tutte** le sue condizioni sono vere
(es. R2: utenti degradati > 5% **e** minuti di degrado > 60).

| Colonna | Tipo | Obbl. | Descrizione |
|---|---|:---:|---|
| id | bigint | ✔ | Identificativo (PK) |
| regola_id | bigint | ✔ | Regola a cui appartiene (FK → `regola_significativita`) |
| grandezza | varchar(40) | ✔ | Grandezza da confrontare (enum `Grandezza`, es. minuti di indisponibilità) |
| operatore | varchar(20) | ✔ | Operatore di confronto (enum `Operatore`, es. maggiore di) |
| soglia | numeric | ✔ | Valore soglia |

---

## Scelte di progettazione
- **Enum salvati come testo** (`varchar`) e non come numeri: nel database si legge `NOTIFICA`
  invece di `1`, e aggiungere un valore all'enum non sposta quelli esistenti.
- **Tassonomia e regole come dati**, non nel codice: una nuova versione della tassonomia
  o una soglia diversa non richiedono di modificare il programma (ADR-004, ADR-005).
- **Documenti e riclassificazioni immutabili**: conservano la prova di cosa è stato comunicato
  e quando (ADR-003, ADR-011).
- **Integrità referenziale**: tutti i collegamenti sono chiavi esterne controllate dal database,
  quindi non può esistere, per esempio, un documento di un incidente inesistente.

## Possibili miglioramenti
- `documento.contenuto_json`, `hash_sha256` e `trasmesso_il` sono facoltativi nel database,
  ma nell'applicazione attuale un documento è sempre trasmesso: potrebbero diventare `NOT NULL`
  con una nuova migrazione.
- `incidente.significativo` ripete un'informazione che si ricava anche da `stato`:
  si potrebbe valutare di tenerne una sola.