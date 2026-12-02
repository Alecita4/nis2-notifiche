package it.alessia.citarella.nis2_notifiche.service;

import it.alessia.citarella.nis2_notifiche.model.Incidente;
import it.alessia.citarella.nis2_notifiche.model.StatoIncidente;
import it.alessia.citarella.nis2_notifiche.model.TipoDocumento;
import it.alessia.citarella.nis2_notifiche.repository.ServizioRepository;
import it.alessia.citarella.nis2_notifiche.repository.VoceTassonomiaRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Verifica la gestione degli incidenti: registrazione, scadenze,
 * classificazione vincolata alla tassonomia, riuso dei dati fra adempimenti
 * e disponibilità delle fasi in base alla significatività.
 */
@SpringBootTest
@ActiveProfiles("test")
@Transactional
class IncidenteServiceTest {

    @Autowired
    private IncidenteService service;
    @Autowired
    private TassonomiaService tassonomia;
    @Autowired
    private ServizioRepository servizi;
    @Autowired
    private VoceTassonomiaRepository voci;

    private static final LocalDateTime CONOSCENZA = LocalDateTime.of(2026, 12, 1, 10, 0);

    /**
     * Dati minimi per registrare un incidente sul servizio S1.
     */
    private DatiIncidente datiBase() {
        DatiIncidente d = new DatiIncidente();
        d.setServizioId(servizi.findByCodice("S1").orElseThrow().getId());
        d.setDataOraConoscenza(CONOSCENZA);
        d.setDescrizioneSintetica("Sito e-commerce irraggiungibile");
        return d;
    }

    /**
     * Restituisce l'id di una voce della tassonomia attiva a partire dal suo codice.
     */
    private Long idVoce(String codice) {
        return voci.findByVersioneIdAndCodice(tassonomia.versioneAttiva().getId(), codice)
                .orElseThrow()
                .getId();
    }

    // ---------- Registrazione e significatività ----------

    @Test
    @DisplayName("Registrando un incidente sopra soglia, il flusso di notifica si attiva subito")
    void registraValutaSubito() {
        DatiIncidente d = datiBase();
        d.setMinutiIndisponibilita(31);

        Incidente incidente = service.registra(d);

        assertEquals(StatoIncidente.SIGNIFICATIVO, incidente.getStato());
    }

    // ---------- Scadenze (VT-01, VT-02, VT-03) ----------

    @Test
    @DisplayName("Scadenze: pre-notifica +24h, notifica +72h, relazione finale non ancora definita")
    void scadenze() {
        Incidente incidente = service.registra(datiBase());

        Scadenze s = service.scadenze(incidente);

        assertEquals(LocalDateTime.of(2026, 12, 2, 10, 0), s.preNotifica());
        assertEquals(LocalDateTime.of(2026, 12, 4, 10, 0), s.notifica());
        assertNull(s.relazioneFinale());
    }

    // ---------- Classificazione vincolata alla tassonomia (RF-06) ----------

    @Test
    @DisplayName("Una voce di Impact non è ammessa come tipo di minaccia")
    void classificazioneNonAmmessa() {
        DatiIncidente d = datiBase();
        d.setTipoMinacciaId(idVoce("BC:IM_AV"));

        assertThrows(IllegalArgumentException.class, () -> service.registra(d));
    }

    @Test
    @DisplayName("Una voce di Impact è ammessa come impatto")
    void classificazioneAmmessa() {
        DatiIncidente d = datiBase();
        d.setImpattoId(idVoce("BC:IM_AV"));

        Incidente incidente = service.registra(d);

        assertEquals("BC:IM_AV", incidente.getImpatto().getCodice());
    }

    // ---------- Riuso dei dati fra adempimenti (RF-04, RF-05) ----------

    @Test
    @DisplayName("Il modulo di pre-notifica non tocca i campi della relazione finale")
    void bozzaPreNotificaNonCancellaAltriCampi() {
        DatiIncidente d = datiBase();
        d.setMinutiIndisponibilita(31);   // significativo: tutte le fasi sono disponibili
        Incidente incidente = service.registra(d);

        DatiIncidente relazione = DatiIncidente.da(incidente);
        relazione.setCausaOriginaria("Configurazione errata del bilanciatore");
        service.salvaBozza(incidente.getId(), TipoDocumento.RELAZIONE_FINALE, relazione);

        DatiIncidente pre = DatiIncidente.da(incidente);
        pre.setCausaOriginaria(null);   // il modulo di pre-notifica non contiene questo campo
        service.salvaBozza(incidente.getId(), TipoDocumento.PRE_NOTIFICA, pre);

        assertEquals("Configurazione errata del bilanciatore", incidente.getCausaOriginaria());
    }

    // ---------- Disponibilità delle fasi ----------

    @Test
    @DisplayName("Incidente non significativo: la bozza di notifica viene rifiutata")
    void notificaNonDisponibileSeNonSignificativo() {
        DatiIncidente d = datiBase();
        d.setMinutiIndisponibilita(30);   // sotto soglia
        Incidente incidente = service.registra(d);

        assertThrows(IllegalStateException.class,
                () -> service.salvaBozza(incidente.getId(), TipoDocumento.NOTIFICA, DatiIncidente.da(incidente)));
    }
}
