package it.alessia.citarella.nis2_notifiche.service;

import it.alessia.citarella.nis2_notifiche.model.Documento;
import it.alessia.citarella.nis2_notifiche.model.Incidente;
import it.alessia.citarella.nis2_notifiche.model.Riclassificazione;
import it.alessia.citarella.nis2_notifiche.model.VoceTassonomia;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.ObjectMapper;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** Traccia di esecuzione di un incidente: cronologia, documenti con versioni e impronte, riclassificazioni. */
@Service
public class TracciaService {

    private static final DateTimeFormatter FORMATO = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");

    private final IncidenteService incidenti;
    private final TrasmissioneService trasmissioni;
    private final RiclassificazioneService riclassificazioni;
    private final ObjectMapper json;

    public TracciaService(IncidenteService incidenti, TrasmissioneService trasmissioni,
                          RiclassificazioneService riclassificazioni, ObjectMapper json) {
        this.incidenti = incidenti;
        this.trasmissioni = trasmissioni;
        this.riclassificazioni = riclassificazioni;
        this.json = json;
    }

    private record Evento(LocalDateTime quando, String descrizione) { }

    /** La traccia in formato Markdown. */
    @Transactional(readOnly = true)
    public String traccia(Long incidenteId) {
        Incidente incidente = incidenti.trova(incidenteId);
        List<Documento> documenti = trasmissioni.documenti(incidenteId);
        List<Riclassificazione> storico = riclassificazioni.storico(incidenteId);

        // cronologia
        List<Evento> eventi = new ArrayList<>();
        eventi.add(new Evento(incidente.getCreatoIl(), "Registrazione dell'incidente"));
        for (Documento d : documenti) {
            eventi.add(new Evento(d.getTrasmessoIl(), "Trasmissione " + d.getTipo().getEtichetta()
                    + " – documento n. " + d.getId() + ", versione " + d.getVersione()));
        }
        for (Riclassificazione r : storico) {
            eventi.add(new Evento(r.getEffettuataIl(), "Riclassificazione n. " + r.getNumero()
                    + ": da " + classificazione(r.getTipoMinacciaPrecedente(), r.getImpattoPrecedente(), r.getSeveritaPrecedente())
                    + " a " + classificazione(r.getTipoMinacciaNuovo(), r.getImpattoNuovo(), r.getSeveritaNuova())
                    + " – motivazione: " + pulisci(r.getMotivazione())));
        }
        eventi.sort(Comparator.comparing(Evento::quando));

        StringBuilder sb = new StringBuilder();
        sb.append("# Traccia di esecuzione – incidente n. ").append(incidente.getId()).append("\n\n");
        sb.append("- Servizio: ").append(incidente.getServizio().getCodice())
                .append(" – ").append(incidente.getServizio().getNome()).append("\n");
        sb.append("- Stato attuale: ").append(incidente.getStato()).append("\n");
        sb.append("- Classificazione attuale: ")
                .append(classificazione(incidente.getTipoMinaccia(), incidente.getImpatto(), incidente.getSeverita()))
                .append("\n\n");

        sb.append("## Cronologia\n\n");
        sb.append("| Momento | Evento |\n|---|---|\n");
        for (Evento e : eventi) {
            sb.append("| ").append(e.quando().format(FORMATO)).append(" | ").append(e.descrizione()).append(" |\n");
        }

        sb.append("\n## Documenti trasmessi\n\n");
        sb.append("| Documento | Adempimento | Versione | Stato | Trasmesso il | Classificazione nel documento | Impronta (inizio) | Integrità |\n");
        sb.append("|---|---|:---:|---|---|---|---|:---:|\n");
        for (Documento d : documenti) {
            sb.append("| n. ").append(d.getId())
                    .append(" | ").append(d.getTipo().getEtichetta())
                    .append(" | ").append(d.getVersione())
                    .append(" | ").append(d.getStato())
                    .append(" | ").append(d.getTrasmessoIl().format(FORMATO))
                    .append(" | ").append(classificazioneNelDocumento(d))
                    .append(" | `").append(d.getHashSha256(), 0, 16).append("…`")
                    .append(" | ").append(trasmissioni.verificaIntegrita(d) ? "✔" : "✖ ALTERATO")
                    .append(" |\n");
        }
        return sb.toString();
    }

    /** Legge la classificazione dal JSON congelato del documento, non dall'incidente. */
    private String classificazioneNelDocumento(Documento d) {
        ContenutoDocumento.Classificazione c =
                json.readValue(d.getContenutoJson(), ContenutoDocumento.class).classificazione();
        return codice(c.tipoMinaccia()) + " / " + codice(c.impatto()) + " / " + codice(c.severita());
    }

    private static String classificazione(VoceTassonomia tipo, VoceTassonomia impatto, VoceTassonomia severita) {
        return codice(tipo) + " / " + codice(impatto) + " / " + codice(severita);
    }

    private static String codice(VoceTassonomia voce) {
        return voce == null ? "—" : voce.getCodice();
    }

    private static String codice(ContenutoDocumento.Voce voce) {
        return voce == null ? "—" : voce.codice();
    }

    /** Evita che il carattere "|" rompa le tabelle Markdown. */
    private static String pulisci(String testo) {
        return testo.replace("|", "/").replace("\n", " ");
    }
}