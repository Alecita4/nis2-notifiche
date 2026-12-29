package it.alessia.citarella.nis2_notifiche.service;

import it.alessia.citarella.nis2_notifiche.model.*;
import it.alessia.citarella.nis2_notifiche.repository.RiclassificazioneRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

/**
 * Riclassificazione tardiva: dopo la trasmissione della notifica la classificazione
 * si cambia solo da qui, con motivazione obbligatoria e registrazione nello storico.
 * I documenti già trasmessi non vengono toccati.
 */
@Service
public class RiclassificazioneService {

    private static final int LUNGHEZZA_MINIMA_MOTIVAZIONE = 10;

    private final IncidenteService incidenti;
    private final TrasmissioneService trasmissioni;
    private final TassonomiaService tassonomia;
    private final RiclassificazioneRepository repo;

    public RiclassificazioneService(IncidenteService incidenti, TrasmissioneService trasmissioni,
                                    TassonomiaService tassonomia, RiclassificazioneRepository repo) {
        this.incidenti = incidenti;
        this.trasmissioni = trasmissioni;
        this.tassonomia = tassonomia;
        this.repo = repo;
    }

    @Transactional
    public Riclassificazione riclassifica(Long incidenteId, Long tipoMinacciaId, Long impattoId,
                                          Long severitaId, String motivazione) {
        Incidente incidente = incidenti.trova(incidenteId);

        Documento notifica = trasmissioni.trasmesso(incidenteId, TipoDocumento.NOTIFICA)
                .orElseThrow(() -> new IllegalStateException(
                        "La riclassificazione è prevista dopo la trasmissione della notifica: "
                                + "prima è sufficiente aggiornare la bozza"));
        if (trasmissioni.trasmesso(incidenteId, TipoDocumento.RELAZIONE_FINALE).isPresent()) {
            throw new IllegalStateException(
                    "La relazione finale è già stata trasmessa: l'incidente è chiuso e non può essere riclassificato");
        }
        if (motivazione == null || motivazione.strip().length() < LUNGHEZZA_MINIMA_MOTIVAZIONE) {
            throw new IllegalArgumentException(
                    "La motivazione è obbligatoria (almeno " + LUNGHEZZA_MINIMA_MOTIVAZIONE + " caratteri)");
        }

        VoceTassonomia tipo = obbligatoria(tassonomia.tipoMinaccia(tipoMinacciaId), "il tipo di minaccia");
        VoceTassonomia impatto = obbligatoria(tassonomia.impatto(impattoId), "l'impatto");
        VoceTassonomia severita = obbligatoria(tassonomia.severita(severitaId), "la severità");

        boolean identica = Objects.equals(id(incidente.getTipoMinaccia()), tipo.getId())
                && Objects.equals(id(incidente.getImpatto()), impatto.getId())
                && Objects.equals(id(incidente.getSeverita()), severita.getId());
        if (identica) {
            throw new IllegalArgumentException("La nuova classificazione coincide con quella attuale");
        }

        Riclassificazione r = new Riclassificazione();
        r.setIncidente(incidente);
        r.setNumero((int) repo.countByIncidenteId(incidenteId) + 1);
        r.setEffettuataIl(LocalDateTime.now().withNano(0));
        r.setMotivazione(motivazione.strip());
        r.setTipoMinacciaPrecedente(incidente.getTipoMinaccia());
        r.setImpattoPrecedente(incidente.getImpatto());
        r.setSeveritaPrecedente(incidente.getSeverita());
        r.setTipoMinacciaNuovo(tipo);
        r.setImpattoNuovo(impatto);
        r.setSeveritaNuova(severita);
        r.setNotificaRiferimento(notifica);
        repo.save(r);

        // la classificazione "di lavoro" dell'incidente diventa quella nuova; i documenti trasmessi restano invariati
        incidente.setTipoMinaccia(tipo);
        incidente.setImpatto(impatto);
        incidente.setSeverita(severita);
        return r;
    }

    @Transactional(readOnly = true)
    public List<Riclassificazione> storico(Long incidenteId) {
        return repo.findByIncidenteIdOrderByNumeroAsc(incidenteId);
    }

    /** Vero se la notifica è trasmessa e la relazione finale non ancora. */
    @Transactional(readOnly = true)
    public boolean riclassificabile(Long incidenteId) {
        return trasmissioni.trasmesso(incidenteId, TipoDocumento.NOTIFICA).isPresent()
                && trasmissioni.trasmesso(incidenteId, TipoDocumento.RELAZIONE_FINALE).isEmpty();
    }

    private static VoceTassonomia obbligatoria(VoceTassonomia voce, String campo) {
        if (voce == null) {
            throw new IllegalArgumentException("Nella riclassificazione è obbligatorio indicare " + campo);
        }
        return voce;
    }

    private static Long id(VoceTassonomia voce) {
        return voce == null ? null : voce.getId();
    }
}