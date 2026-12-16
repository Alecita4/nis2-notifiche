package it.alessia.citarella.nis2_notifiche.service;

import com.lowagie.text.pdf.PdfReader;
import com.lowagie.text.pdf.parser.PdfTextExtractor;
import it.alessia.citarella.nis2_notifiche.model.Documento;
import it.alessia.citarella.nis2_notifiche.model.Incidente;
import it.alessia.citarella.nis2_notifiche.repository.ServizioRepository;
import it.alessia.citarella.nis2_notifiche.repository.VoceTassonomiaRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;

import static it.alessia.citarella.nis2_notifiche.model.TipoDocumento.*;
import static org.junit.jupiter.api.Assertions.*;

/** Verifica la versione stampabile (PDF) dei documenti trasmessi. */
@SpringBootTest
@ActiveProfiles("test")
@Transactional
class PdfServiceTest {

    @Autowired private PdfService pdf;
    @Autowired private TrasmissioneService trasmissioni;
    @Autowired private IncidenteService incidenti;
    @Autowired private TassonomiaService tassonomia;
    @Autowired private ServizioRepository servizi;
    @Autowired private VoceTassonomiaRepository voci;

    private Long idVoce(String codice) {
        return voci.findByVersioneIdAndCodice(tassonomia.versioneAttiva().getId(), codice).orElseThrow().getId();
    }

    private Incidente registraCompleto() {
        DatiIncidente d = DatiDiProva.completi(servizi.findByCodice("S1").orElseThrow().getId(),
                idVoce("TT:AC_NE"), idVoce("BC:IM_AV"), idVoce("BC:SE_HI"), 45);
        Incidente incidente = incidenti.registra(d);
        incidenti.salvaBozza(incidente.getId(), RELAZIONE_FINALE, d);
        return incidente;
    }

    /** Estrae il testo da tutte le pagine del PDF, per poterne controllare il contenuto. */
    private String testo(byte[] contenutoPdf) throws Exception {
        PdfReader lettore = new PdfReader(contenutoPdf);
        PdfTextExtractor estrattore = new PdfTextExtractor(lettore);
        StringBuilder sb = new StringBuilder();
        for (int pagina = 1; pagina <= lettore.getNumberOfPages(); pagina++) {
            sb.append(estrattore.getTextFromPage(pagina)).append('\n');
        }
        lettore.close();
        return sb.toString();
    }

    @Test
    @DisplayName("Il PDF della pre-notifica è un PDF valido con i dati del documento e l'impronta del JSON")
    void pdfPreNotifica() throws Exception {
        Incidente incidente = registraCompleto();
        Documento documento = trasmissioni.trasmetti(incidente.getId(), PRE_NOTIFICA);

        byte[] contenuto = pdf.genera(documento);
        String testo = testo(contenuto);

        assertEquals("%PDF", new String(contenuto, 0, 4, StandardCharsets.US_ASCII));
        assertTrue(testo.contains("Pre-notifica di incidente significativo"));
        assertTrue(testo.contains("Mario Rossi"));
        assertTrue(testo.contains(documento.getHashSha256()));
        assertFalse(testo.contains("Causa originaria"));   // sezione prevista solo nella relazione finale
    }

    @Test
    @DisplayName("Il PDF della relazione finale contiene la sezione della relazione")
    void pdfRelazioneFinale() throws Exception {
        Incidente incidente = registraCompleto();
        trasmissioni.trasmetti(incidente.getId(), PRE_NOTIFICA);
        trasmissioni.trasmetti(incidente.getId(), NOTIFICA);
        Documento relazione = trasmissioni.trasmetti(incidente.getId(), RELAZIONE_FINALE);

        String testo = testo(pdf.genera(relazione));

        assertTrue(testo.contains("Relazione finale sull'incidente significativo"));
        assertTrue(testo.contains("Causa originaria"));
        assertTrue(testo.contains("Protezione anti-DDoS non attiva sul bilanciatore"));
    }

    @Test
    @DisplayName("Il PDF nasce dal documento congelato: le modifiche dopo l'invio non vi compaiono")
    void pdfDalDocumentoCongelato() throws Exception {
        Incidente incidente = registraCompleto();
        Documento pre = trasmissioni.trasmetti(incidente.getId(), PRE_NOTIFICA);

        DatiIncidente modifica = DatiIncidente.da(incidente);
        modifica.setDescrizioneSintetica("Descrizione aggiornata");
        incidenti.salvaBozza(incidente.getId(), NOTIFICA, modifica);

        String testo = testo(pdf.genera(pre));

        assertTrue(testo.contains("Sito e-commerce irraggiungibile"));
        assertFalse(testo.contains("Descrizione aggiornata"));
    }
}