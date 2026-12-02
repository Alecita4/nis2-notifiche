package it.alessia.citarella.nis2_notifiche.service;

import it.alessia.citarella.nis2_notifiche.model.Incidente;
import it.alessia.citarella.nis2_notifiche.model.Risposta;
import it.alessia.citarella.nis2_notifiche.model.VoceTassonomia;
import lombok.Getter;
import lombok.Setter;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;

/**
 * Dati inseriti dall'operatore nei moduli dei tre adempimenti.
 */
@Getter
@Setter
public class DatiIncidente {

    // ----- gruppo pre-notifica -----
    private Long servizioId;
    private String referenteNome;
    private String referenteEmail;
    private String referenteTelefono;
    @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm")
    private LocalDateTime dataOraConoscenza;
    @DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm")
    private LocalDateTime dataOraInizio;
    private String descrizioneSintetica;
    private Risposta sospettoMalevolo;
    private Risposta impattoTransfrontaliero;
    private Integer minutiIndisponibilita;
    private Integer utentiDegradati;
    private Integer minutiDegrado;
    private Boolean datiCompromessi;
    private Integer utentiDatiCompromessi;
    private Long tipoMinacciaId;
    private Long impattoId;
    private Long severitaId;

    // ----- gruppo notifica -----
    private String descrizioneImpatto;
    private String indicatoriCompromissione;

    // ----- gruppo relazione finale -----
    private String descrizioneDettagliata;
    private String causaOriginaria;
    private String misureAdottate;
    private String misureInCorso;

    /**
     * Crea il modulo già compilato con i dati salvati (riuso fra adempimenti).
     */
    public static DatiIncidente da(Incidente i) {
        DatiIncidente d = new DatiIncidente();
        d.servizioId = i.getServizio().getId();
        d.referenteNome = i.getReferenteNome();
        d.referenteEmail = i.getReferenteEmail();
        d.referenteTelefono = i.getReferenteTelefono();
        d.dataOraConoscenza = i.getDataOraConoscenza();
        d.dataOraInizio = i.getDataOraInizio();
        d.descrizioneSintetica = i.getDescrizioneSintetica();
        d.sospettoMalevolo = i.getSospettoMalevolo();
        d.impattoTransfrontaliero = i.getImpattoTransfrontaliero();
        d.minutiIndisponibilita = i.getMinutiIndisponibilita();
        d.utentiDegradati = i.getUtentiDegradati();
        d.minutiDegrado = i.getMinutiDegrado();
        d.datiCompromessi = i.getDatiCompromessi();
        d.utentiDatiCompromessi = i.getUtentiDatiCompromessi();
        d.tipoMinacciaId = id(i.getTipoMinaccia());
        d.impattoId = id(i.getImpatto());
        d.severitaId = id(i.getSeverita());
        d.descrizioneImpatto = i.getDescrizioneImpatto();
        d.indicatoriCompromissione = i.getIndicatoriCompromissione();
        d.descrizioneDettagliata = i.getDescrizioneDettagliata();
        d.causaOriginaria = i.getCausaOriginaria();
        d.misureAdottate = i.getMisureAdottate();
        d.misureInCorso = i.getMisureInCorso();
        return d;
    }

    private static Long id(VoceTassonomia voce) {
        return voce == null ? null : voce.getId();
    }
}