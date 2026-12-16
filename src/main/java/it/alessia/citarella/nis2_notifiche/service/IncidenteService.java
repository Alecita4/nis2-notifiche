package it.alessia.citarella.nis2_notifiche.service;

import it.alessia.citarella.nis2_notifiche.model.*;
import it.alessia.citarella.nis2_notifiche.repository.DocumentoRepository;
import it.alessia.citarella.nis2_notifiche.repository.IncidenteRepository;
import it.alessia.citarella.nis2_notifiche.repository.ServizioRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/** Gestione degli incidenti: registrazione, bozze dei tre adempimenti (con riuso dei dati) e scadenze. */
@Service
public class IncidenteService {

    private final IncidenteRepository incidentiRepo;
    private final ServizioRepository serviziRepo;
    private final DocumentoRepository documentiRepo;
    private final TassonomiaService tassonomia;
    private final ValutatoreSignificativita valutatore;

    public IncidenteService(IncidenteRepository incidentiRepo, ServizioRepository serviziRepo,
                            DocumentoRepository documentiRepo, TassonomiaService tassonomia,
                            ValutatoreSignificativita valutatore) {
        this.incidentiRepo = incidentiRepo;
        this.serviziRepo = serviziRepo;
        this.documentiRepo = documentiRepo;
        this.tassonomia = tassonomia;
        this.valutatore = valutatore;
    }

    // ----- lettura -----

    @Transactional(readOnly = true)
    public List<Incidente> elenco() {
        return incidentiRepo.findAll(Sort.by(Sort.Direction.DESC, "dataOraConoscenza"));
    }

    @Transactional(readOnly = true)
    public Incidente trova(Long id) {
        return incidentiRepo.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Incidente non trovato: " + id));
    }

    @Transactional(readOnly = true)
    public List<Servizio> servizi() {
        return serviziRepo.findAll(Sort.by("codice"));
    }

    // ----- disponibilità delle fasi -----

    /** Il flusso di notifica è attivo se l'incidente è significativo (o già chiuso). */
    public boolean flussoAttivo(Incidente incidente) {
        return incidente.getStato() == StatoIncidente.SIGNIFICATIVO
                || incidente.getStato() == StatoIncidente.CHIUSO;
    }

    /** Notifica e relazione finale sono disponibili solo con il flusso attivo. */
    public void verificaFaseDisponibile(Incidente incidente, TipoDocumento fase) {
        if (fase != TipoDocumento.PRE_NOTIFICA && !flussoAttivo(incidente)) {
            throw new IllegalStateException("L'incidente non è significativo: "
                    + fase.getEtichetta() + " non disponibile");
        }
    }

    // ----- scrittura -----

    /** RF-01 e RF-02: registra un incidente e ne valuta subito la significatività. */
    @Transactional
    public Incidente registra(DatiIncidente dati) {
        Incidente incidente = new Incidente();
        applicaGruppoPreNotifica(dati, incidente);
        incidentiRepo.save(incidente);
        valutatore.valutaEAggiorna(incidente);
        return incidente;
    }

    /**
     * RF-03, RF-04, RF-05: salva in bozza il modulo di un adempimento.
     * Ogni modulo aggiorna il proprio gruppo di campi e quelli delle fasi precedenti.
     */
    @Transactional
    public Incidente salvaBozza(Long id, TipoDocumento fase, DatiIncidente dati) {
        Incidente incidente = trova(id);
        verificaFaseDisponibile(incidente, fase);
        applicaGruppoPreNotifica(dati, incidente);
        if (fase == TipoDocumento.NOTIFICA || fase == TipoDocumento.RELAZIONE_FINALE) {
            incidente.setDescrizioneImpatto(dati.getDescrizioneImpatto());
            incidente.setIndicatoriCompromissione(dati.getIndicatoriCompromissione());
        }
        if (fase == TipoDocumento.RELAZIONE_FINALE) {
            incidente.setDescrizioneDettagliata(dati.getDescrizioneDettagliata());
            incidente.setCausaOriginaria(dati.getCausaOriginaria());
            incidente.setMisureAdottate(dati.getMisureAdottate());
            incidente.setMisureInCorso(dati.getMisureInCorso());
        }
        // finché non è stato trasmesso nulla, i nuovi dati possono cambiare la significatività
        if (!documentiRepo.existsByIncidenteIdAndStato(id, StatoDocumento.TRASMESSO)) {
            valutatore.valutaEAggiorna(incidente);
        }
        return incidente;
    }

    // ----- scadenze (VT-01, VT-02, VT-03) -----

    @Transactional(readOnly = true)
    public Scadenze scadenze(Incidente incidente) {
        LocalDateTime conoscenza = incidente.getDataOraConoscenza();
        LocalDateTime relazioneFinale = invioNotifica(incidente)
                .map(invio -> invio.plusMonths(1))
                .orElse(null);
        return new Scadenze(conoscenza.plusHours(24), conoscenza.plusHours(72), relazioneFinale);
    }

    private Optional<LocalDateTime> invioNotifica(Incidente incidente) {
        if (incidente.getId() == null) {
            return Optional.empty();
        }
        return documentiRepo.findFirstByIncidenteIdAndTipoAndStatoOrderByTrasmessoIlAsc(
                        incidente.getId(), TipoDocumento.NOTIFICA, StatoDocumento.TRASMESSO)
                .map(Documento::getTrasmessoIl);
    }

    // ----- copia dei campi -----

    private void applicaGruppoPreNotifica(DatiIncidente d, Incidente i) {
        if (d.getServizioId() == null) {
            throw new IllegalArgumentException("Il servizio coinvolto è obbligatorio");
        }
        if (d.getDataOraConoscenza() == null) {
            throw new IllegalArgumentException("La data e ora di conoscenza è obbligatoria");
        }
        i.setServizio(serviziRepo.findById(d.getServizioId())
                .orElseThrow(() -> new IllegalArgumentException("Servizio non trovato")));
        i.setReferenteNome(d.getReferenteNome());
        i.setReferenteEmail(d.getReferenteEmail());
        i.setReferenteTelefono(d.getReferenteTelefono());
        i.setDataOraConoscenza(d.getDataOraConoscenza());
        i.setDataOraInizio(d.getDataOraInizio());
        i.setDescrizioneSintetica(d.getDescrizioneSintetica());
        i.setSospettoMalevolo(d.getSospettoMalevolo());
        i.setImpattoTransfrontaliero(d.getImpattoTransfrontaliero());
        i.setMinutiIndisponibilita(d.getMinutiIndisponibilita());
        i.setUtentiDegradati(d.getUtentiDegradati());
        i.setMinutiDegrado(d.getMinutiDegrado());
        i.setDatiCompromessi(d.getDatiCompromessi());
        i.setUtentiDatiCompromessi(d.getUtentiDatiCompromessi());

        // classificazione: solo voci ammesse della tassonomia attiva (RF-06)
        VoceTassonomia tipo = tassonomia.tipoMinaccia(d.getTipoMinacciaId());
        VoceTassonomia impatto = tassonomia.impatto(d.getImpattoId());
        VoceTassonomia severita = tassonomia.severita(d.getSeveritaId());

        boolean cambiata = !Objects.equals(id(i.getTipoMinaccia()), id(tipo))
                || !Objects.equals(id(i.getImpatto()), id(impatto))
                || !Objects.equals(id(i.getSeverita()), id(severita));
        if (cambiata && invioNotifica(i).isPresent()) {
            throw new IllegalStateException(
                    "La notifica è già stata trasmessa: per cambiare la classificazione usare la riclassificazione");
        }
        i.setTipoMinaccia(tipo);
        i.setImpatto(impatto);
        i.setSeverita(severita);
    }

    private static Long id(VoceTassonomia voce) {
        return voce == null ? null : voce.getId();
    }
}