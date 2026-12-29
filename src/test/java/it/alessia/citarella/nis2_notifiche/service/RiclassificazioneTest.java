package it.alessia.citarella.nis2_notifiche.service;

import com.lowagie.text.pdf.PdfReader;
import com.lowagie.text.pdf.parser.PdfTextExtractor;
import it.alessia.citarella.nis2_notifiche.model.Documento;
import it.alessia.citarella.nis2_notifiche.model.Incidente;
import it.alessia.citarella.nis2_notifiche.model.Riclassificazione;
import it.alessia.citarella.nis2_notifiche.repository.ServizioRepository;
import it.alessia.citarella.nis2_notifiche.repository.VoceTassonomiaRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static it.alessia.citarella.nis2_notifiche.model.TipoDocumento.*;
import static org.junit.jupiter.api.Assertions.*;

/** Riclassificazione tardiva: documenti immutati, relazione finale con prima/dopo, traccia di esecuzione. */
@SpringBootTest
@ActiveProfiles("test")
@Transactional
class RiclassificazioneTest {

    private static final String MOTIVAZIONE = "L'analisi forense ha individuato un ransomware sul server";

    @Autowired private RiclassificazioneService riclassificazioni;
    @Autowired private TrasmissioneService trasmissioni;
    @Autowired private IncidenteService incidenti;
    @Autowired private TassonomiaService tassonomia;
    @Autowired private TracciaService traccia;
    @Autowired private PdfService pdf;
    @Autowired private ServizioRepository servizi;
    @Autowired private VoceTassonomiaRepository voci;

    private Long idVoce(String codice) {
        return voci.findByVersioneIdAndCodice(tassonomia.versioneAttiva().getId(), codice).orElseThrow().getId();
    }

    /** Incidente completo con classificazione iniziale Network Scanning / Availability / High. */
    private Incidente registraCompleto() {
        DatiIncidente d = DatiDiProva.completi(servizi.findByCodice("S2").orElseThrow().getId(),
                idVoce("TT:AC_NE"), idVoce("BC:IM_AV"), idVoce("BC:SE_HI"), 45);
        Incidente incidente = incidenti.registra(d);
        incidenti.salvaBozza(incidente.getId(), RELAZIONE_FINALE, d);
        return incidente;
    }

    /** Riclassifica in Ransomware / System Compromise / High. */
    private Riclassificazione riclassificaInRansomware(Incidente incidente) {
        return riclassificazioni.riclassifica(incidente.getId(),
                idVoce("TT:MA_RA"), idVoce("BC:IM_SY"), idVoce("BC:SE_HI"), MOTIVAZIONE);
    }

    @Test
    @DisplayName("Prima della notifica la riclassificazione non è prevista")
    void primaDellaNotificaRifiutata() {
        Incidente incidente = registraCompleto();
        trasmissioni.trasmetti(incidente.getId(), PRE_NOTIFICA);

        assertThrows(IllegalStateException.class, () -> riclassificaInRansomware(incidente));
    }

    @Test
    @DisplayName("Senza motivazione la riclassificazione è rifiutata")
    void motivazioneObbligatoria() {
        Incidente incidente = registraCompleto();
        trasmissioni.trasmetti(incidente.getId(), PRE_NOTIFICA);
        trasmissioni.trasmetti(incidente.getId(), NOTIFICA);

        assertThrows(IllegalArgumentException.class, () -> riclassificazioni.riclassifica(incidente.getId(),
                idVoce("TT:MA_RA"), idVoce("BC:IM_SY"), idVoce("BC:SE_HI"), "   "));
    }

    @Test
    @DisplayName("Una classificazione identica a quella attuale è rifiutata")
    void classificazioneIdenticaRifiutata() {
        Incidente incidente = registraCompleto();
        trasmissioni.trasmetti(incidente.getId(), PRE_NOTIFICA);
        trasmissioni.trasmetti(incidente.getId(), NOTIFICA);

        assertThrows(IllegalArgumentException.class, () -> riclassificazioni.riclassifica(incidente.getId(),
                idVoce("TT:AC_NE"), idVoce("BC:IM_AV"), idVoce("BC:SE_HI"), MOTIVAZIONE));
    }

    @Test
    @DisplayName("Dopo la riclassificazione i documenti trasmessi restano identici (id, versione, contenuto, impronta)")
    void documentiTrasmessiImmutati() {
        Incidente incidente = registraCompleto();
        trasmissioni.trasmetti(incidente.getId(), PRE_NOTIFICA);
        Documento notifica = trasmissioni.trasmetti(incidente.getId(), NOTIFICA);

        // stato PRIMA della riclassificazione
        List<String> prima = trasmissioni.documenti(incidente.getId()).stream()
                .map(d -> d.getId() + "|" + d.getVersione() + "|" + d.getHashSha256() + "|" + d.getContenutoJson())
                .toList();

        riclassificaInRansomware(incidente);

        // stato DOPO la riclassificazione
        List<String> dopo = trasmissioni.documenti(incidente.getId()).stream()
                .map(d -> d.getId() + "|" + d.getVersione() + "|" + d.getHashSha256() + "|" + d.getContenutoJson())
                .toList();

        assertEquals(prima, dopo);
        assertTrue(notifica.getContenutoJson().contains("TT:AC_NE"));
        assertFalse(notifica.getContenutoJson().contains("TT:MA_RA"));
        assertTrue(trasmissioni.verificaIntegrita(notifica));
        assertEquals("TT:MA_RA", incidente.getTipoMinaccia().getCodice());
    }

    @Test
    @DisplayName("La relazione finale espone classificazione precedente, nuova, momento e motivazione")
    void relazioneFinaleEsponeLaRiclassificazione() throws Exception {
        Incidente incidente = registraCompleto();
        trasmissioni.trasmetti(incidente.getId(), PRE_NOTIFICA);
        Documento notifica = trasmissioni.trasmetti(incidente.getId(), NOTIFICA);
        Riclassificazione r = riclassificaInRansomware(incidente);

        Documento relazione = trasmissioni.trasmetti(incidente.getId(), RELAZIONE_FINALE);
        String json = relazione.getContenutoJson();

        assertTrue(json.contains("\"riclassificazioni\""));
        assertTrue(json.contains("\"tipoMinacciaPrecedente\":{\"codice\":\"TT:AC_NE\""));
        assertTrue(json.contains("\"tipoMinacciaNuovo\":{\"codice\":\"TT:MA_RA\""));
        assertTrue(json.contains(MOTIVAZIONE));
        assertTrue(json.contains("\"notificaRiferimentoId\":" + notifica.getId()));
        assertNotNull(r.getEffettuataIl());

        PdfReader lettore = new PdfReader(pdf.genera(relazione));
        String testoPdf = new PdfTextExtractor(lettore).getTextFromPage(lettore.getNumberOfPages());
        StringBuilder tutto = new StringBuilder();
        for (int p = 1; p <= lettore.getNumberOfPages(); p++) {
            tutto.append(new PdfTextExtractor(lettore).getTextFromPage(p));
        }
        lettore.close();
        assertTrue(tutto.toString().contains("Riclassificazione n. 1"));
        assertFalse(testoPdf.isEmpty());
    }

    @Test
    @DisplayName("Dopo la relazione finale l'incidente è chiuso e non si riclassifica")
    void dopoRelazioneFinaleRifiutata() {
        Incidente incidente = registraCompleto();
        trasmissioni.trasmetti(incidente.getId(), PRE_NOTIFICA);
        trasmissioni.trasmetti(incidente.getId(), NOTIFICA);
        trasmissioni.trasmetti(incidente.getId(), RELAZIONE_FINALE);

        assertThrows(IllegalStateException.class, () -> riclassificaInRansomware(incidente));
    }

    @Test
    @DisplayName("Traccia di esecuzione: la notifica conserva la classificazione vecchia, la relazione quella nuova")
    void tracciaDiEsecuzione() {
        Incidente incidente = registraCompleto();
        trasmissioni.trasmetti(incidente.getId(), PRE_NOTIFICA);
        Documento notifica = trasmissioni.trasmetti(incidente.getId(), NOTIFICA);
        riclassificaInRansomware(incidente);
        Documento relazione = trasmissioni.trasmetti(incidente.getId(), RELAZIONE_FINALE);

        String t = traccia.traccia(incidente.getId());

        assertTrue(t.contains("Riclassificazione n. 1: da TT:AC_NE / BC:IM_AV / BC:SE_HI a TT:MA_RA / BC:IM_SY / BC:SE_HI"));
        assertTrue(t.contains("| n. " + notifica.getId() + " | Notifica | 1 | TRASMESSO |"));
        assertTrue(t.contains("TT:AC_NE / BC:IM_AV / BC:SE_HI | `" + notifica.getHashSha256().substring(0, 16)));
        assertTrue(t.contains("TT:MA_RA / BC:IM_SY / BC:SE_HI | `" + relazione.getHashSha256().substring(0, 16)));
        assertFalse(t.contains("ALTERATO"));
    }
}