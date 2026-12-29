
# Scenario simulato – Incidente sul servizio di posta di NuvolaPMI S.r.l.

> Tutti i dati sono **fittizi**: persone, indirizzi email, numeri di telefono e indirizzi IP
> (192.0.2.0/24 è un intervallo riservato alla documentazione, RFC 5737).

## Contesto
NuvolaPMI S.r.l. è un fornitore di servizi cloud per PMI, soggetto NIS2.
Il servizio coinvolto è **S2 – Posta elettronica** (6.000 caselle).

## Scenario A – Incidente significativo con riclassificazione tardiva

### Cronologia reale (ipotizzata)
| Momento | Evento |
|---|---|
| Giorno 1, 10:00 | Inizio del blocco del servizio di posta |
| Giorno 1, 10:20 | Il monitoraggio segnala il blocco: **momento della conoscenza** |
| Giorno 1, 10:45 | Servizio ripristinato: **45 minuti** di indisponibilità |
| Giorno 1, 15:00 | Trasmissione della **pre-notifica** (entro 24 ore) |
| Giorno 3, 09:00 | Trasmissione della **notifica** (entro 72 ore), classificata come *Network Scanning* |
| Giorno 11 | L'analisi forense scopre un **ransomware**: **riclassificazione** |
| Giorno 30 | Trasmissione della **relazione finale** (entro un mese dalla notifica) |

### Dati inseriti
| Campo | Valore |
|---|---|
| Servizio | S2 – Posta elettronica |
| Minuti di indisponibilità | 45 |
| Classificazione iniziale | TT:AC_NE (Network Scanning) / BC:IM_AV (Availability) / BC:SE_HI (High) |
| Classificazione dopo la riclassificazione | TT:MA_RA (Ransomware) / BC:IM_SY (System Compromise) / BC:SE_HI (High) |
| Motivazione | L'analisi forense ha individuato un ransomware sul server di posta |

### Risultati attesi
| # | Passo | Risultato atteso |
|---|---|---|
| A1 | Registrazione | Incidente **significativo**: regola R1 soddisfatta (45 > 30 minuti) |
| A2 | Pre-notifica | Documento versione 1, stato TRASMESSO, con impronta SHA-256 |
| A3 | Notifica | Documento versione 1, classificazione TT:AC_NE |
| A4 | Riclassificazione | Storico n. 1; documenti già trasmessi **identici** (id, versione, impronta, contenuto) |
| A5 | Relazione finale | Contiene la classificazione nuova **e** la riclassificazione (prima, dopo, momento, motivazione) |
| A6 | Traccia | La notifica conserva TT:AC_NE, la relazione riporta TT:MA_RA, integrità ✔ per tutti |

## Scenario B – Incidente non significativo (caso di controllo)
Sul servizio **S1 – Hosting** si verifica un'indisponibilità di **20 minuti**, senza degrado e senza dati compromessi.

| # | Passo | Risultato atteso |
|---|---|---|
| B1 | Registrazione | Incidente **non significativo**: nessuna regola soddisfatta |
| B2 | Adempimenti | La trasmissione è rifiutata ("L'incidente non è significativo"), nessun documento trasmesso ||

## Nota sui tempi
Nella simulazione i passi avvengono a distanza di minuti, non di giorni. L'app non permette
di "spostare in avanti" l'orologio, quindi le date dei documenti sono quelle reali dell'esecuzione.
Le scadenze calcolate dall'app sono visibili nella pagina di dettaglio.

## Risultati ottenuti
*(da compilare dopo l'esecuzione – Passo 4)*