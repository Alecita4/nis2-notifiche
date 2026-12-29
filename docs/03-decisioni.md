# Decisioni progettuali

Questo documento raccoglie le decisioni architetturali prese durante lo sviluppo
(*Architecture Decision Records*, ADR). Per ognuna sono indicati il problema, le alternative
considerate, la scelta fatta e le sue conseguenze.

## Indice delle decisioni

| ADR | Decisione | Fase |
|---|---|---|
| 001 | PostgreSQL in Docker (porta 5433) | 2 |
| 002 | Migrazioni del database con Flyway | 3 |
| 003 | Incidente unico con documenti trasmessi immutabili | 3 |
| 004 | Tassonomia TC-ACN come dati caricati da CSV | 4 |
| 005 | Regole di significatività come dati | 5 |
| 006 | Lombok per getter e setter | 6 |
| 007 | Interfaccia con Thymeleaf invece di una SPA | 6 |
| 008 | API REST con record e Problem Details | 6 |
| 009 | Bean Validation a gruppi e matrice generata dai metadati | 7 |
| 010 | PDF generato a richiesta dal JSON con OpenPDF | 8 |
| 011 | Storico delle riclassificazioni con documenti immutabili | 9 |
| 012 | Regole applicative nel service, non nei controller | 10 |


## ADR-001: PostgreSQL in Docker (porta 5433)

**Contesto:** l'applicazione ha bisogno di un database relazionale. Sul computer di sviluppo
era già installato un PostgreSQL che occupava la porta standard 5432, con credenziali diverse:
l'applicazione si collegava a quello e l'autenticazione falliva.

**Alternative valutate:**
1. usare il PostgreSQL già installato: configurazione legata al singolo computer, difficile da riprodurre;
2. usare H2 su file: semplice, ma diverso dal database di un ambiente reale;
3. PostgreSQL 16 in un container Docker, descritto in `compose.yaml`.

**Decisione:** PostgreSQL 16 in Docker, esposto sulla porta **5433** per non entrare in conflitto
con installazioni locali.

**Conseguenze:** chiunque cloni il progetto ottiene lo stesso database con un solo comando
(`docker compose up -d`) e lo può ricreare da zero (`docker compose down -v`). Serve Docker Desktop.
I test usano invece H2 in memoria, così non richiedono Docker.

fatto


## ADR-002: Migrazioni del database con Flyway

**Contesto:** la struttura del database cambia durante lo sviluppo (nuove tabelle e colonne
fase dopo fase) e deve poter essere ricreata uguale su qualsiasi computer.

**Alternative valutate:**
1. far generare le tabelle a Hibernate (`ddl-auto=update`): comodo, ma non controllabile
   e senza storia delle modifiche;
2. script SQL eseguiti a mano: facile dimenticarne uno;
3. uno strumento di migrazione (Flyway o Liquibase).

**Decisione:** Flyway, con script SQL numerati (`V1__...sql`, `V2__...sql`) applicati in automatico
all'avvio. Hibernate si limita a **verificare** che le entità corrispondano al database (`ddl-auto=validate`).

**Conseguenze:** ogni modifica al database è uno script versionato con il codice; la tabella
`flyway_schema_history` registra cosa è stato applicato. Uno script già eseguito non va più
modificato: ogni cambiamento richiede una nuova migrazione (es. V4 per la classificazione, V5 per lo storico).

---

## ADR-003: Incidente unico con documenti trasmessi immutabili

**Contesto:** per ogni incidente si trasmettono tre adempimenti (pre-notifica, notifica, relazione
finale), che condividono molti dati ma vengono inviati in momenti diversi. Ciò che è stato
trasmesso deve restare dimostrabile anche se i dati dell'incidente cambiano in seguito.

**Alternative valutate:**
1. una tabella per ogni adempimento, con i dati copiati ogni volta: molta duplicazione;
2. un solo incidente modificabile, senza copie: non si saprebbe più cosa è stato inviato;
3. un incidente unico da compilare progressivamente, più un documento "congelato" per ogni trasmissione.

**Decisione:** l'**incidente** è il fascicolo di lavoro, compilato un po' alla volta. Alla trasmissione
si crea un **documento** che contiene una copia completa dei dati in JSON, con impronta SHA-256.
I documenti sono entità `@Immutable`.

**Conseguenze:** l'operatore non riscrive gli stessi dati tre volte; ogni documento trasmesso
resta identico e verificabile. Il JSON è la fonte da cui si generano PDF e traccia.

---

## ADR-004: Tassonomia TC-ACN come dati caricati da CSV

**Contesto:** la classificazione degli incidenti usa la tassonomia cyber dell'ACN (TC-ACN v2.0):
263 voci organizzate ad albero, che l'ACN può aggiornare con nuove versioni.

**Alternative valutate:**
1. scrivere le voci nel codice come enum Java: ogni aggiornamento richiede di modificare e ricompilare il programma;
2. caricare le voci da un file nel database, registrando la versione.

**Decisione:** le voci sono estratte dal documento ACN in un file CSV (`tc-acn_v2.0.csv`) e caricate
all'avvio nelle tabelle `tassonomia_versione` e `voce_tassonomia`, con versione, data e file di origine.
Le discrepanze trovate nel documento ufficiale sono documentate.

**Conseguenze:** una nuova versione della tassonomia si aggiunge con un nuovo CSV, senza toccare il codice.
I conteggi (4 macro, 21 predicati, 19 sotto-predicati, 219 valori) sono verificati da una query.
La classificazione accetta solo voci della versione attiva.

---

## ADR-005: Regole di significatività come dati

**Contesto:** un incidente è significativo se supera le soglie del Regolamento di esecuzione (UE)
2024/2690, art. 7 (regole R1, R2, R3). Le soglie potrebbero cambiare, o servirne altre per altri settori.

**Alternative valutate:**
1. scrivere le soglie nel codice con degli `if`: semplice, ma ogni modifica richiede di cambiare il programma;
2. salvare regole e condizioni nel database e valutarle con un motore generico.

**Decisione:** le regole sono nelle tabelle `regola_significativita` e `condizione_regola`
(grandezza, operatore, soglia). `ValutatoreSignificativita` le applica: una regola è soddisfatta
se tutte le sue condizioni lo sono, l'incidente è significativo se almeno una regola lo è.

**Conseguenze:** soglie e regole si cambiano con una migrazione, senza modificare il codice;
ogni regola riporta la sua fonte normativa. Le regole sono verificate da test sui casi limite
(per esempio 30 minuti non bastano, 31 sì).

---

## ADR-006: Lombok per getter e setter

**Contesto:** le entità e i DTO hanno molti campi; scrivere a mano getter e setter rende le classi
lunghe e difficili da leggere.

**Alternative valutate:**
1. getter e setter scritti a mano (o generati dall'IDE);
2. Lombok con `@Data`: genera anche `equals`, `hashCode` e `toString`;
3. Lombok con solo `@Getter` e `@Setter`.

**Decisione:** Lombok con `@Getter` e `@Setter` (e `@AllArgsConstructor` dove serve).
**Non** si usa `@Data` sulle entità JPA.

**Conseguenze:** classi più corte e leggibili. Evitando `@Data` si evitano problemi noti con JPA:
`equals`/`hashCode` basati su campi che cambiano e `toString` che segue le relazioni,
con il rischio di cicli infiniti tra entità collegate.

---

## ADR-007: Interfaccia con Thymeleaf invece di una SPA

**Contesto:** serve un'interfaccia web per l'operatore: moduli, tabelle, messaggi di errore.

**Alternative valutate:**
1. una *Single Page Application* (React, Angular) separata dal backend: più interattiva,
   ma richiede un secondo progetto, un altro linguaggio e la gestione di due applicazioni;
2. pagine generate dal server con Thymeleaf.

**Decisione:** Thymeleaf, con il modello *Post/Redirect/Get* dopo ogni invio di modulo.

**Conseguenze:** un solo progetto, un solo linguaggio, avvio con un solo comando.
L'interfaccia è meno dinamica di una SPA, ma adeguata a moduli compilati da un operatore.
Per l'integrazione con altri sistemi esistono comunque le API REST (ADR-008).

---

## ADR-008: API REST con record e Problem Details

**Contesto:** la traccia chiede che i dati siano utilizzabili anche da altri sistemi,
oltre che dall'interfaccia web.

**Alternative valutate:**
1. restituire direttamente le entità JPA in JSON: espone la struttura interna e rischia cicli
   tra entità collegate;
2. DTO dedicati come `record` Java, ed errori in un formato standard.

**Decisione:** API REST sotto `/api` con DTO `record` (`IncidenteSintesi`, `DocumentoSintesi`,
`RichiestaRiclassificazione`) ed errori nel formato **Problem Details** (RFC 9457):
400 per dati non validi, 409 per operazioni non consentite nello stato attuale,
422 con l'elenco dei campi mancanti.

**Conseguenze:** il formato delle API è stabile e indipendente dal database; gli errori sono
leggibili da qualunque client. Le API usano gli stessi service delle pagine web.

---

## ADR-009: Bean Validation a gruppi e matrice generata dai metadati

**Contesto:** ogni adempimento richiede campi obbligatori diversi, e ciascun adempimento comprende
tutti i campi di quello precedente. La traccia chiede anche una matrice dei campi obbligatori.

**Alternative valutate:**
1. controlli scritti a mano con tanti `if` per ogni adempimento: lunghi e facili da sbagliare;
2. Bean Validation con un gruppo per adempimento, e matrice scritta a mano in un documento;
3. Bean Validation a gruppi che si ereditano, e matrice **generata** dalle stesse annotazioni.

**Decisione:** gruppi `ControlliPreNotifica` ← `ControlliNotifica` ← `ControlliRelazioneFinale`
(ognuno estende il precedente) e annotazione `@Campo` con le informazioni per la matrice.
`GeneratoreMatrice` produce la matrice dalle annotazioni; un test verifica che il documento
`matrice-campi.md` coincida con quella generata.

**Conseguenze:** le regole sono dichiarate una sola volta, accanto ai campi. La matrice non può
diventare diversa dal codice senza che un test fallisca. La trasmissione con campi mancanti è
bloccata con l'elenco preciso dei campi da completare.

---

## ADR-010: PDF generato a richiesta dal JSON con OpenPDF

**Contesto:** i documenti trasmessi devono essere disponibili anche in una versione stampabile e archiviabile.

**Alternative valutate:**
1. generare il PDF alla trasmissione e salvarlo nel database: due copie dello stesso documento
   che potrebbero non coincidere;
2. generare il PDF quando viene richiesto, partendo dal JSON congelato.

Per la libreria: iText 7 (licenza AGPL, vincolante), JasperReports (potente ma pesante),
OpenPDF (licenza LGPL/MPL, semplice).

**Decisione:** PDF generato **a richiesta** dal JSON del documento con **OpenPDF**.
Il PDF riporta in fondo l'impronta SHA-256 del JSON.

**Conseguenze:** il JSON resta l'unica fonte del documento; il PDF ne è solo una rappresentazione
e si può sempre rigenerare identico nel contenuto. Il PDF non è firmato digitalmente.

---

## ADR-011: Storico delle riclassificazioni con documenti immutabili

**Contesto:** dopo la notifica, le indagini possono cambiare la classificazione dell'incidente.
La traccia chiede che i documenti già trasmessi restino immutati e che la relazione finale
esponga classificazione precedente, nuova, momento e motivazione.

**Alternative valutate:**
1. modificare la notifica già trasmessa: viola l'immutabilità e cancella la prova di quanto comunicato;
2. creare una nuova versione della notifica: la norma non prevede di ritrasmetterla;
3. registrare la riclassificazione in una tabella di storico e riportarla nella relazione finale.

**Decisione:** tabella `riclassificazione` (migrazione V5) con classificazione precedente e nuova,
momento, motivazione obbligatoria e riferimento alla notifica superata. La riclassificazione è
consentita solo tra la trasmissione della notifica e quella della relazione finale.

**Conseguenze:** quanto trasmesso resta dimostrabile (contenuto, versione, impronta); ogni cambiamento
è motivato e registrato; la traccia di esecuzione mostra la classificazione contenuta in ciascun documento.
Limiti: non si gestisce la riclassificazione dopo la relazione finale e, senza autenticazione,
non si registra *chi* l'ha effettuata.

---

## ADR-012: Regole applicative nel service, non nei controller

**Contesto:** lo scenario simulato B (Fase 10) ha mostrato che il controllo di significatività
era presente solo nell'interfaccia web: tramite le API era possibile trasmettere un documento
per un incidente non significativo.

**Alternative valutate:**
1. ripetere il controllo in ogni controller (web e API): duplicazione, e rischio di dimenticarlo
   in un nuovo punto di accesso;
2. mettere il controllo nel service che esegue l'operazione.

**Decisione:** le regole che determinano se un'operazione è consentita (significatività, ordine
degli adempimenti, campi obbligatori, finestra della riclassificazione) stanno nei service.
I controller si limitano a ricevere i dati e a mostrare il risultato.

**Conseguenze:** pagine web e API si comportano allo stesso modo; le regole sono verificabili
con test sui service. I controller possono ancora nascondere i pulsanti non utilizzabili,
ma solo per comodità dell'utente, non come protezione.