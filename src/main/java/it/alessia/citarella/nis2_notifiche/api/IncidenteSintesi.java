package it.alessia.citarella.nis2_notifiche.api;

import it.alessia.citarella.nis2_notifiche.model.Incidente;
import it.alessia.citarella.nis2_notifiche.model.StatoIncidente;
import it.alessia.citarella.nis2_notifiche.service.Scadenze;

import java.time.LocalDateTime;

/** Vista sintetica di un incidente restituita dalle API. */
public record IncidenteSintesi(Long id, String servizio, LocalDateTime dataOraConoscenza,
                               StatoIncidente stato, Boolean significativo,
                               LocalDateTime scadenzaPreNotifica, LocalDateTime scadenzaNotifica,
                               LocalDateTime scadenzaRelazioneFinale) {

    static IncidenteSintesi da(Incidente i, Scadenze s) {
        return new IncidenteSintesi(i.getId(), i.getServizio().getCodice(), i.getDataOraConoscenza(),
                i.getStato(), i.getSignificativo(),
                s.preNotifica(), s.notifica(), s.relazioneFinale());
    }
}