# Guida utente

Questa guida spiega come usare l'applicazione per gestire un incidente significativo,
dalla registrazione alla relazione finale. È pensata per il **referente** che, all'interno
di NuvolaPMI S.r.l., si occupa delle comunicazioni con il CSIRT Italia.

Per installare e avviare l'applicazione vedi il [README](../README.md).

> L'applicazione **prepara e conserva** i documenti. Non li invia al CSIRT: l'invio vero
> e proprio avviene tramite i canali ufficiali dell'ACN.
> Tutti i dati mostrati nelle immagini sono **fittizi**.

## Indice
1. [Il percorso di un incidente](#1-il-percorso-di-un-incidente)
2. [Registrare un incidente](#2-registrare-un-incidente)
3. [Leggere la pagina di dettaglio](#3-leggere-la-pagina-di-dettaglio)
4. [Preparare e trasmettere un adempimento](#4-preparare-e-trasmettere-un-adempimento)
5. [Consultare i documenti trasmessi](#5-consultare-i-documenti-trasmessi)
6. [Riclassificare un incidente dopo la notifica](#6-riclassificare-un-incidente-dopo-la-notifica)
7. [La traccia di esecuzione](#7-la-traccia-di-esecuzione)
8. [Domande frequenti](#8-domande-frequenti)
9. [Glossario](#9-glossario)

---

## 1. Il percorso di un incidente

| Passo | Cosa fai | Entro quando |
|---|---|---|
| 1 | Registri l'incidente | Appena ne vieni a conoscenza |
| 2 | L'app valuta se è **significativo** | Subito, in automatico |
| 3 | Trasmetti la **pre-notifica** | Entro **24 ore** dalla conoscenza |
| 4 | Trasmetti la **notifica** | Entro **72 ore** dalla conoscenza |
| 5 | *(se serve)* **Riclassifichi** l'incidente | Dopo la notifica, prima della relazione finale |
| 6 | Trasmetti la **relazione finale** | Entro **un mese** dalla trasmissione della notifica |

Gli adempimenti vanno trasmessi **in ordine**: non si può trasmettere la notifica prima
della pre-notifica, né la relazione finale prima della notifica.

Se l'incidente **non è significativo**, non è previsto nessun adempimento verso il CSIRT
e l'applicazione non permette di trasmettere documenti.

L'elenco degli incidenti mostra per ciascuno il servizio, il momento della conoscenza,
la descrizione e lo stato (*significativo*, *non significativo*, *chiuso*).

![Elenco degli incidenti](img/01-elenco.png)

---

## 2. Registrare un incidente

Dalla pagina **Incidenti** premi **+ Nuovo incidente** e compila il modulo.

| Campo | Cosa scrivere |
|---|---|
| Servizio coinvolto | Il servizio colpito (S1 Hosting, S2 Posta, S3 Backup) |
| Data e ora di conoscenza | Quando l'azienda è venuta a sapere dell'incidente. **Da qui partono le scadenze** |
| Descrizione sintetica | Una frase su cosa è successo. Si può completare anche dopo, nella pre-notifica |
| Referente (nome, e-mail, telefono) | La persona che il CSIRT può contattare |
| Minuti di indisponibilità totale | Per quanto tempo il servizio è stato completamente inutilizzabile |
| Utenti con servizio degradato e minuti di degrado | Se il servizio funzionava, ma male |
| Dati compromessi e utenti con dati compromessi | Se dati dei clienti sono stati letti, modificati o persi |

I campi del riquadro "Grandezze per la valutazione di significatività" servono all'app per
decidere se l'incidente è significativo (regole R1–R3). Se un dato non è noto, si lascia vuoto.

Premi **Registra e valuta**. Con **Annulla** si torna all'elenco senza registrare nulla.

![Nuovo incidente](img/02-nuovo.png)

---

## 3. Leggere la pagina di dettaglio

Dopo la registrazione si apre il **dettaglio** dell'incidente.

![Dettaglio dell'incidente](img/03-dettaglio.png)

**Valutazione di significatività.** L'app confronta i dati con le soglie previste dal
Regolamento di esecuzione (UE) 2024/2690 per i fornitori di servizi cloud:

| Regola | Quando l'incidente è significativo |
|---|---|
| R1 | Servizio indisponibile per **più di 30 minuti** |
| R2 | Servizio degradato per **più del 5%** degli utenti e per **più di 60 minuti** |
| R3 | Dati compromessi per **più del 5%** degli utenti |

Basta **una** regola soddisfatta perché l'incidente sia significativo. L'app indica quali
regole sono state soddisfatte.

**Scadenze.** Per ogni adempimento è indicata la data e l'ora limite:
- pre-notifica e notifica sono calcolate dal momento della **conoscenza**;
- la relazione finale è calcolata dal momento in cui la **notifica è stata trasmessa**.

**Dati.** Riepilogo delle informazioni principali dell'incidente.

**Adempimenti.** I pulsanti **Pre-notifica**, **Notifica** e **Relazione finale** aprono
le pagine dei singoli adempimenti.

---

## 4. Preparare e trasmettere un adempimento

Nel dettaglio dell'incidente, nel riquadro **Adempimenti**, premi il pulsante dell'adempimento
da preparare: **Pre-notifica**, **Notifica** o **Relazione finale**.

La pagina riporta i dati già inseriti nelle fasi precedenti e aggiunge i campi
dell'adempimento scelto.

![Pagina di un adempimento](img/04-adempimento.png)

### I pulsanti
- **Salva bozza**: conserva quanto scritto, senza trasmettere. Si può riprendere in seguito.
  Una bozza **non** è un documento trasmesso.
- **Salva e trasmetti**: salva e trasmette l'adempimento.
- **← Torna al dettaglio**: torna alla pagina dell'incidente.

### Cosa serve per ogni adempimento
| Adempimento | Informazioni principali |
|---|---|
| Pre-notifica | Referente, data e ora di conoscenza e di inizio, descrizione sintetica, sospetto di atto illegittimo o malevolo, possibile impatto transfrontaliero |
| Notifica | Tutto quanto sopra, più la classificazione (tipo di minaccia, impatto, severità), la descrizione dell'impatto e gli eventuali indicatori di compromissione |
| Relazione finale | Tutto quanto sopra, più la descrizione dettagliata, la causa originaria e le misure di attenuazione adottate e in corso |

L'elenco completo, campo per campo, è nella [matrice dei campi obbligatori](matrice-campi.md).

### La classificazione
Si sceglie da tre menu, con le voci della tassonomia TC-ACN v2.0 dell'ACN:
- **Tipo di minaccia**: raggruppato per categoria (per esempio *Malicious Code → Ransomware*);
- **Impatto**: l'effetto principale (per esempio *Availability*);
- **Severità**: la gravità (per esempio *High*).

La classificazione è obbligatoria dalla notifica in poi. Se viene scelta prima, è riportata
anche nella pre-notifica.

### Trasmettere
Premi **Salva e trasmetti**. L'app controlla che tutti i campi obbligatori siano compilati.
Se manca qualcosa, la trasmissione viene bloccata e compare l'elenco dei campi da completare.

![Campi mancanti](img/05-campi-mancanti.png)

> ⚠️ Una volta trasmesso, il documento **non si può più modificare**. Controlla bene i dati
> prima di confermare.

---

## 5. Consultare i documenti trasmessi

Nel dettaglio dell'incidente, la tabella **Documenti trasmessi** elenca tutto ciò che è stato
trasmesso, con versione, data e ora e l'inizio dell'impronta digitale.

![Documenti trasmessi](img/06-documenti.png)

Per ogni documento puoi aprire:
- il **JSON**: il contenuto in formato strutturato, adatto ad altri sistemi;
- il **PDF**: la versione stampabile e archiviabile.

![PDF della relazione finale](img/07-pdf.png)

Ogni documento ha un'**impronta digitale** (SHA-256), calcolata al momento della trasmissione
e riportata anche in fondo al PDF. Se qualcuno modificasse il documento nel database,
l'impronta non corrisponderebbe più e l'app lo segnalerebbe.

---

## 6. Riclassificare un incidente dopo la notifica

Può succedere che, dopo la notifica, le indagini cambino il quadro: per esempio un'attività
che sembrava una semplice scansione si rivela un ransomware.

Dopo la trasmissione della notifica, nel dettaglio compare il riquadro
**Classificazione e riclassificazioni**:
1. scegli la nuova classificazione (i menu propongono quella attuale: cambia solo ciò che serve);
2. scrivi la **motivazione** (obbligatoria, almeno 10 caratteri);
3. premi **Registra la riclassificazione** e conferma.

![Riclassificazione](img/08-riclassificazione.png)

Cosa succede:
- i documenti già trasmessi **non cambiano**: restano la prova di quanto comunicato;
- la riclassificazione viene registrata nello **storico**, con data, motivazione,
  classificazione precedente e nuova, e la notifica a cui si riferisce;
- la **relazione finale** riporterà sia la nuova classificazione sia la riclassificazione.

![Riclassificazione nella relazione finale](img/07b-pdf-riclassificazione.png)

La riclassificazione non è possibile prima della notifica (basta modificare la bozza) né dopo
la relazione finale (l'incidente è chiuso).

---

## 7. La traccia di esecuzione

Dal dettaglio, sotto la tabella dei documenti, il link **Traccia di esecuzione** apre un resoconto con:
- la **cronologia** di tutti gli eventi dell'incidente;
- l'elenco dei **documenti**, con versione, stato, classificazione contenuta in ciascuno,
  impronta e verifica di integrità.

![Traccia di esecuzione](img/09-traccia.png)

La colonna "Classificazione nel documento" è letta dal documento trasmesso, non dall'incidente:
per questo, dopo una riclassificazione, la notifica mostra ancora la classificazione originaria
e la relazione finale quella nuova.

La traccia è utile per ricostruire cosa è stato comunicato e quando, per esempio in caso di
verifica da parte dell'autorità.

---

## 8. Domande frequenti

**Ho sbagliato un dato in un documento già trasmesso. Posso correggerlo?**
No. I documenti trasmessi sono immutabili. Le informazioni corrette vanno inserite
nell'adempimento successivo; se cambia la classificazione si usa la riclassificazione.

**Il pulsante "Salva e trasmetti" non c'è.**
Sei sulla pagina "Nuovo incidente": la trasmissione si fa dalla pagina dell'adempimento,
che si apre con i pulsanti del riquadro **Adempimenti** nel dettaglio dell'incidente.

**L'app dice che l'incidente non è significativo, ma voglio comunque avvisare il CSIRT.**
Le notifiche volontarie non sono gestite dall'applicazione.

**Ho superato una scadenza. Posso trasmettere lo stesso?**
Sì: comunicare in ritardo è comunque meglio che non comunicare. Le scadenze restano
visibili nel dettaglio dell'incidente.

**Posso cambiare classificazione nella bozza della relazione finale?**
No. Dopo la notifica la classificazione si cambia solo con la riclassificazione, così ogni
cambiamento resta motivato e registrato.

---

## 9. Glossario

| Termine | Significato |
|---|---|
| CSIRT Italia | Il gruppo dell'ACN che riceve le notifiche degli incidenti |
| ACN | Agenzia per la Cybersicurezza Nazionale |
| Incidente significativo | Incidente che supera almeno una delle soglie di legge |
| Pre-notifica | Primo avviso, entro 24 ore dalla conoscenza |
| Notifica | Comunicazione con la prima valutazione, entro 72 ore dalla conoscenza |
| Relazione finale | Resoconto completo, entro un mese dalla notifica |
| Tassonomia TC-ACN | Il "vocabolario" ufficiale dell'ACN per classificare gli incidenti |
| Riclassificazione | Cambio della classificazione dopo la notifica |
| Impronta (SHA-256) | Codice calcolato dal contenuto, che cambia se il contenuto viene alterato |
| Bozza | Adempimento in preparazione, non ancora trasmesso |