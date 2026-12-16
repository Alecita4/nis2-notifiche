package it.alessia.citarella.nis2_notifiche.service;

import it.alessia.citarella.nis2_notifiche.model.*;
import it.alessia.citarella.nis2_notifiche.repository.ServizioRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Verifica la trasmissione: ordine obbligato, immutabilità, integrità e chiusura.
 */
@SpringBootTest
@ActiveProfiles("test")
@Transactional
class TrasmissioneServiceTest {

    @Autowired
    private TrasmissioneService trasmissioni;
    @Autowired
    private IncidenteService incidenti;
    @Autowired
    private ServizioRepository servizi;

    private Incidente registra(int minutiIndisponibilita) {
        DatiIncidente d = new DatiIncidente();
        d.setServizioId(servizi.findByCodice("S1").orElseThrow().getId());
        d.setDataOraConoscenza(LocalDateTime.of(2026, 12, 1, 10, 0));
        d.setDescrizioneSintetica("Sito e-commerce irraggiungibile");
        d.setMinutiIndisponibilita(minutiIndisponibilita);
        return incidenti.registra(d);
    }

    @Test
    @DisplayName("La pre-notifica trasmessa diventa un documento versione 1 con impronta SHA-256 valida")
    void trasmissionePreNotifica() {
        Incidente incidente = registra(31);

        Documento d = trasmissioni.trasmetti(incidente.getId(), TipoDocumento.PRE_NOTIFICA);

        assertEquals(StatoDocumento.TRASMESSO, d.getStato());
        assertEquals(1, d.getVersione());
        assertEquals(64, d.getHashSha256().length());
        assertTrue(trasmissioni.verificaIntegrita(d));
    }

    @Test
    @DisplayName("Ordine obbligato: la notifica non si trasmette prima della pre-notifica")
    void notificaPrimaDellaPreNotifica() {
        Incidente incidente = registra(31);

        assertThrows(IllegalStateException.class,
                () -> trasmissioni.trasmetti(incidente.getId(), TipoDocumento.NOTIFICA));
    }

    @Test
    @DisplayName("Un adempimento si trasmette una volta sola")
    void preNotificaDueVolte() {
        Incidente incidente = registra(31);
        trasmissioni.trasmetti(incidente.getId(), TipoDocumento.PRE_NOTIFICA);

        assertThrows(IllegalStateException.class,
                () -> trasmissioni.trasmetti(incidente.getId(), TipoDocumento.PRE_NOTIFICA));
    }

    @Test
    @DisplayName("Incidente non significativo: nessuna trasmissione possibile")
    void nonSignificativo() {
        Incidente incidente = registra(30);

        assertThrows(IllegalStateException.class,
                () -> trasmissioni.trasmetti(incidente.getId(), TipoDocumento.PRE_NOTIFICA));
    }

    @Test
    @DisplayName("Immutabilità: modificare l'incidente dopo l'invio non cambia il documento trasmesso")
    void documentoNonCambia() {
        Incidente incidente = registra(31);
        trasmissioni.trasmetti(incidente.getId(), TipoDocumento.PRE_NOTIFICA);

        DatiIncidente modifica = DatiIncidente.da(incidente);
        modifica.setDescrizioneSintetica("Descrizione aggiornata");
        incidenti.salvaBozza(incidente.getId(), TipoDocumento.NOTIFICA, modifica);

        Documento pre = trasmissioni.trasmesso(incidente.getId(), TipoDocumento.PRE_NOTIFICA).orElseThrow();
        assertTrue(pre.getContenutoJson().contains("Sito e-commerce irraggiungibile"));
        assertFalse(pre.getContenutoJson().contains("Descrizione aggiornata"));
        assertTrue(trasmissioni.verificaIntegrita(pre));
    }

    @Test
    @DisplayName("Integrità: un'alterazione del contenuto viene rilevata dall'impronta")
    void alterazioneRilevata() {
        Incidente incidente = registra(31);
        Documento d = trasmissioni.trasmetti(incidente.getId(), TipoDocumento.PRE_NOTIFICA);

        d.setContenutoJson(d.getContenutoJson().replace("irraggiungibile", "raggiungibile"));

        assertFalse(trasmissioni.verificaIntegrita(d));
    }

    @Test
    @DisplayName("Flusso completo: dopo la relazione finale l'incidente è chiuso e la scadenza è notifica + 1 mese")
    void flussoCompleto() {
        Incidente incidente = registra(31);
        trasmissioni.trasmetti(incidente.getId(), TipoDocumento.PRE_NOTIFICA);
        Documento notifica = trasmissioni.trasmetti(incidente.getId(), TipoDocumento.NOTIFICA);
        trasmissioni.trasmetti(incidente.getId(), TipoDocumento.RELAZIONE_FINALE);

        assertEquals(StatoIncidente.CHIUSO, incidente.getStato());
        assertEquals(notifica.getTrasmessoIl().plusMonths(1),
                incidenti.scadenze(incidente).relazioneFinale());
        assertEquals(3, trasmissioni.documenti(incidente.getId()).size());
    }
}