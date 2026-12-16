package it.alessia.citarella.nis2_notifiche.service;

import it.alessia.citarella.nis2_notifiche.model.Risposta;

import java.time.LocalDateTime;

/** Dati fittizi completi per i test (nessun dato personale reale). */
final class DatiDiProva {

    private DatiDiProva() {
    }

    static DatiIncidente completi(Long servizioId, Long tipoMinacciaId, Long impattoId, Long severitaId,
                                  int minutiIndisponibilita) {
        DatiIncidente d = new DatiIncidente();
        // pre-notifica
        d.setServizioId(servizioId);
        d.setReferenteNome("Mario Rossi");
        d.setReferenteEmail("referente.csirt@nuvolapmi.example");
        d.setReferenteTelefono("000 0000000");
        d.setDataOraConoscenza(LocalDateTime.of(2026, 12, 1, 10, 0));
        d.setDataOraInizio(LocalDateTime.of(2026, 12, 1, 9, 15));
        d.setDescrizioneSintetica("Sito e-commerce irraggiungibile");
        d.setSospettoMalevolo(Risposta.SI);
        d.setImpattoTransfrontaliero(Risposta.NO);
        d.setMinutiIndisponibilita(minutiIndisponibilita);
        d.setTipoMinacciaId(tipoMinacciaId);
        d.setImpattoId(impattoId);
        d.setSeveritaId(severitaId);
        // notifica
        d.setDescrizioneImpatto("Servizio di hosting non raggiungibile per i clienti");
        d.setIndicatoriCompromissione("IP sorgente 192.0.2.10");
        // relazione finale
        d.setDescrizioneDettagliata("Attacco DDoS volumetrico contro il bilanciatore");
        d.setCausaOriginaria("Protezione anti-DDoS non attiva sul bilanciatore");
        d.setMisureAdottate("Attivato filtro del traffico presso il provider di rete");
        d.setMisureInCorso("Revisione della configurazione dei bilanciatori");
        return d;
    }
}