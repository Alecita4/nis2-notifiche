package it.alessia.citarella.nis2_notifiche.service;

import it.alessia.citarella.nis2_notifiche.model.Incidente;
import it.alessia.citarella.nis2_notifiche.model.StatoIncidente;
import it.alessia.citarella.nis2_notifiche.model.TipoDocumento;
import it.alessia.citarella.nis2_notifiche.repository.ServizioRepository;
import it.alessia.citarella.nis2_notifiche.repository.VoceTassonomiaRepository;
import it.alessia.citarella.nis2_notifiche.validazione.DocumentoIncompletoException;
import it.alessia.citarella.nis2_notifiche.validazione.GeneratoreMatrice;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

import static it.alessia.citarella.nis2_notifiche.model.TipoDocumento.*;
import static org.junit.jupiter.api.Assertions.*;

/** Validazione differenziata per adempimento e matrice dei campi generata dal codice. */
@SpringBootTest
@ActiveProfiles("test")
@Transactional
class ValidazioneAdempimentiTest {

    @Autowired private TrasmissioneService trasmissioni;
    @Autowired private IncidenteService incidenti;
    @Autowired private TassonomiaService tassonomia;
    @Autowired private ServizioRepository servizi;
    @Autowired private VoceTassonomiaRepository voci;
    @Autowired private GeneratoreMatrice matrice;

    private Long idVoce(String codice) {
        return voci.findByVersioneIdAndCodice(tassonomia.versioneAttiva().getId(), codice).orElseThrow().getId();
    }

    private DatiIncidente completi() {
        return DatiDiProva.completi(servizi.findByCodice("S1").orElseThrow().getId(),
                idVoce("TT:AC_NE"), idVoce("BC:IM_AV"), idVoce("BC:SE_HI"), 45);
    }

    private Incidente registraESalva(DatiIncidente d) {
        Incidente incidente = incidenti.registra(d);
        incidenti.salvaBozza(incidente.getId(), RELAZIONE_FINALE, d);
        return incidente;
    }

    // ---------- Rifiuto di un documento incompleto, per ciascun adempimento ----------

    @Test
    @DisplayName("Pre-notifica incompleta (manca il referente): trasmissione rifiutata")
    void preNotificaIncompletaRifiutata() {
        DatiIncidente d = completi();
        d.setReferenteNome(null);
        Incidente incidente = registraESalva(d);

        DocumentoIncompletoException e = assertThrows(DocumentoIncompletoException.class,
                () -> trasmissioni.trasmetti(incidente.getId(), PRE_NOTIFICA));

        assertEquals(List.of("Referente – nome e cognome (obbligatorio)"), e.getCampiMancanti());
        assertTrue(trasmissioni.documenti(incidente.getId()).isEmpty());
    }

    @Test
    @DisplayName("Notifica incompleta (mancano impatto e descrizione dell'impatto): trasmissione rifiutata")
    void notificaIncompletaRifiutata() {
        DatiIncidente d = completi();
        d.setImpattoId(null);
        d.setDescrizioneImpatto(null);
        Incidente incidente = registraESalva(d);
        trasmissioni.trasmetti(incidente.getId(), PRE_NOTIFICA);   // la pre-notifica è completa

        DocumentoIncompletoException e = assertThrows(DocumentoIncompletoException.class,
                () -> trasmissioni.trasmetti(incidente.getId(), NOTIFICA));

        assertEquals(List.of("Classificazione – impatto (obbligatorio)",
                "Descrizione dell'impatto (obbligatorio)"), e.getCampiMancanti());
    }

    @Test
    @DisplayName("Relazione finale incompleta (manca la causa originaria): trasmissione rifiutata")
    void relazioneFinaleIncompletaRifiutata() {
        DatiIncidente d = completi();
        d.setCausaOriginaria(null);
        Incidente incidente = registraESalva(d);
        trasmissioni.trasmetti(incidente.getId(), PRE_NOTIFICA);
        trasmissioni.trasmetti(incidente.getId(), NOTIFICA);

        DocumentoIncompletoException e = assertThrows(DocumentoIncompletoException.class,
                () -> trasmissioni.trasmetti(incidente.getId(), RELAZIONE_FINALE));

        assertEquals(List.of("Causa originaria (root cause) (obbligatorio)"), e.getCampiMancanti());
        assertNotEquals(StatoIncidente.CHIUSO, incidente.getStato());
    }

    @Test
    @DisplayName("E-mail del referente in formato errato: trasmissione rifiutata")
    void emailNonValida() {
        DatiIncidente d = completi();
        d.setReferenteEmail("non-una-email");
        Incidente incidente = registraESalva(d);

        DocumentoIncompletoException e = assertThrows(DocumentoIncompletoException.class,
                () -> trasmissioni.trasmetti(incidente.getId(), PRE_NOTIFICA));

        assertEquals(List.of("Referente – e-mail (formato non valido)"), e.getCampiMancanti());
    }

    @Test
    @DisplayName("Con tutti i dati, i tre adempimenti vengono trasmessi e l'incidente si chiude")
    void datiCompletiAccettati() {
        Incidente incidente = registraESalva(completi());

        trasmissioni.trasmetti(incidente.getId(), PRE_NOTIFICA);
        trasmissioni.trasmetti(incidente.getId(), NOTIFICA);
        trasmissioni.trasmetti(incidente.getId(), RELAZIONE_FINALE);

        assertEquals(StatoIncidente.CHIUSO, incidente.getStato());
    }

    // ---------- Matrice generata dal codice ----------

    @Test
    @DisplayName("Matrice: alcune celle di controllo corrispondono alle regole dichiarate")
    void celleDellaMatrice() {
        Map<String, Map<TipoDocumento, String>> celle = new java.util.HashMap<>();
        matrice.righe().forEach(r -> celle.put(r.campo(), r.celle()));

        assertEquals(Map.of(PRE_NOTIFICA, "O", NOTIFICA, "O", RELAZIONE_FINALE, "O"), celle.get("referenteNome"));
        assertEquals(Map.of(PRE_NOTIFICA, "F", NOTIFICA, "O", RELAZIONE_FINALE, "O"), celle.get("impatto"));
        assertEquals(Map.of(PRE_NOTIFICA, "–", NOTIFICA, "O", RELAZIONE_FINALE, "O"), celle.get("descrizioneImpatto"));
        assertEquals(Map.of(PRE_NOTIFICA, "–", NOTIFICA, "F", RELAZIONE_FINALE, "F"), celle.get("indicatoriCompromissione"));
        assertEquals(Map.of(PRE_NOTIFICA, "–", NOTIFICA, "–", RELAZIONE_FINALE, "O"), celle.get("causaOriginaria"));
    }

    @Test
    @DisplayName("La matrice in docs/matrice-campi.md coincide con quella generata dal codice")
    void matriceNelDocumentoCoincide() throws Exception {
        Path file = Path.of("docs", "matrice-campi.md");
        assertTrue(Files.exists(file), "Manca docs/matrice-campi.md: generala da /api/matrice-campi");

        String nelDocumento = Files.readString(file).replace("\r\n", "\n").strip();
        String generata = matrice.markdown().strip();

        assertEquals(generata, nelDocumento,
                "La matrice nel documento non è aggiornata: rigenerala da /api/matrice-campi");
    }
}