package it.alessia.citarella.nis2_notifiche.service;

import it.alessia.citarella.nis2_notifiche.model.*;
import it.alessia.citarella.nis2_notifiche.repository.IncidenteRepository;
import it.alessia.citarella.nis2_notifiche.repository.RegolaSignificativitaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 * Applica le regole di significatività (salvate nel database) a un incidente.
 * Un incidente è significativo se almeno una regola attiva è soddisfatta;
 * una regola è soddisfatta se tutte le sue condizioni sono vere.
 */
@Service
public class ValutatoreSignificativita {

    private final RegolaSignificativitaRepository regoleRepo;
    private final IncidenteRepository incidentiRepo;

    public ValutatoreSignificativita(RegolaSignificativitaRepository regoleRepo,
                                     IncidenteRepository incidentiRepo) {
        this.regoleRepo = regoleRepo;
        this.incidentiRepo = incidentiRepo;
    }

    /**
     * Valuta l'incidente senza modificarlo.
     */
    @Transactional(readOnly = true)
    public EsitoValutazione valuta(Incidente incidente) {
        return applicaRegole(incidente, regoleRepo.findByAttivaTrueOrderByCodice());
    }

    /**
     * Valuta l'incidente e ne aggiorna lo stato: SIGNIFICATIVO attiva il flusso di notifica.
     */
    @Transactional
    public EsitoValutazione valutaEAggiorna(Incidente incidente) {
        EsitoValutazione esito = valuta(incidente);
        incidente.setSignificativo(esito.significativo());
        incidente.setStato(esito.significativo()
                ? StatoIncidente.SIGNIFICATIVO
                : StatoIncidente.NON_SIGNIFICATIVO);
        incidentiRepo.save(incidente);
        return esito;
    }

    static EsitoValutazione applicaRegole(Incidente incidente, List<RegolaSignificativita> regole) {
        List<String> attivate = new ArrayList<>();
        for (RegolaSignificativita regola : regole) {
            if (regolaSoddisfatta(regola, incidente)) {
                attivate.add(regola.getCodice());
            }
        }
        return new EsitoValutazione(!attivate.isEmpty(), attivate);
    }

    private static boolean regolaSoddisfatta(RegolaSignificativita regola, Incidente incidente) {
        if (regola.getCondizioni().isEmpty()) {
            return false;   // una regola senza condizioni non deve mai scattare
        }
        for (CondizioneRegola condizione : regola.getCondizioni()) {
            BigDecimal valore = condizione.getGrandezza().valoreDa(incidente);
            if (!condizione.getOperatore().verifica(valore, condizione.getSoglia())) {
                return false;   // basta una condizione falsa
            }
        }
        return true;
    }
}