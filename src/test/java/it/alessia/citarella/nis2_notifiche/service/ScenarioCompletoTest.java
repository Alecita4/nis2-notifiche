package it.alessia.citarella.nis2_notifiche.service;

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

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static it.alessia.citarella.nis2_notifiche.model.TipoDocumento.*;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Scenario simulato completo (Fase 10). Esegue lo scenario descritto in docs/scenario/scenario-nuvolapmi.md
 * e salva le evidenze (traccia, JSON dei documenti, PDF della relazione finale) in target/scenario.
 */
@SpringBootTest
@ActiveProfiles("test")
@Transactional
class ScenarioCompletoTest {

    private static final Path CARTELLA = Path.of("target", "scenario");

    @Autowired private IncidenteService incidenti;
    @Autowired private TrasmissioneService trasmissioni;
    @Autowired private RiclassificazioneService riclassificazioni;
    @Autowired private ValutatoreSignificativita valutatore;
    @Autowired private TassonomiaService tassonomia;
    @Autowired private TracciaService traccia;
    @Autowired private PdfService pdf;
    @Autowired private ServizioRepository servizi;
    @Autowired private VoceTassonomiaRepository voci;

    private Long idVoce(String codice) {
        return voci.findByVersioneIdAndCodice(tassonomia.versioneAttiva().getId(), codice).orElseThrow().getId();
    }

    /** Pausa di poco più di un secondo, così ogni evento ha un orario diverso e la cronologia resta in ordine. */
    private static void pausa() throws InterruptedException {
        Thread.sleep(1100);
    }

    /** "Fotografia" dei documenti trasmessi: id, versione, impronta e contenuto. */
    private List<String> fotografia(Long incidenteId) {
        return trasmissioni.documenti(incidenteId).stream()
                .map(d -> d.getId() + "|" + d.getVersione() + "|" + d.getHashSha256() + "|" + d.getContenutoJson())
                .toList();
    }

    @Test
    @DisplayName("Scenario A: incidente significativo su S2, riclassificato dopo la notifica")
    void scenarioA() throws Exception {
        Files.createDirectories(CARTELLA);

        // A1 – registrazione con classificazione iniziale "Network Scanning"
        DatiIncidente d = DatiDiProva.completi(servizi.findByCodice("S2").orElseThrow().getId(),
                idVoce("TT:AC_NE"), idVoce("BC:IM_AV"), idVoce("BC:SE_HI"), 45);
        d.setDescrizioneSintetica("Indisponibilità del servizio di posta S2 per circa 45 minuti "
                + "a causa di traffico anomalo sui server.");
        d.setDescrizioneImpatto("I clienti non hanno potuto inviare né ricevere email per circa 45 minuti; "
                + "i messaggi in arrivo sono stati consegnati al ripristino.");
        d.setIndicatoriCompromissione("Scansione delle porte dall'indirizzo IP 192.0.2.10.");

        Incidente incidente = incidenti.registra(d);
        Long id = incidente.getId();
        assertFalse(valutatore.valuta(incidente).regoleAttivate().isEmpty(), "A1: l'incidente deve essere significativo");
        incidenti.salvaBozza(id, NOTIFICA, d);
        pausa();

        // A2 – pre-notifica
        Documento preNotifica = trasmissioni.trasmetti(id, PRE_NOTIFICA);
        assertEquals(1, preNotifica.getVersione());
        pausa();

        // A3 – notifica
        Documento notifica = trasmissioni.trasmetti(id, NOTIFICA);
        assertTrue(notifica.getContenutoJson().contains("TT:AC_NE"));
        pausa();

        // A4 – riclassificazione: i documenti già trasmessi non devono cambiare
        List<String> prima = fotografia(id);
        riclassificazioni.riclassifica(id, idVoce("TT:MA_RA"), idVoce("BC:IM_SY"), idVoce("BC:SE_HI"),
                "L'analisi forense ha individuato un ransomware sul server di posta");
        assertEquals(prima, fotografia(id), "A4: i documenti trasmessi devono restare identici");
        pausa();

        // A5 – relazione finale (la bozza ora riporta la classificazione nuova)
        d.setTipoMinacciaId(idVoce("TT:MA_RA"));
        d.setImpattoId(idVoce("BC:IM_SY"));
        d.setDescrizioneDettagliata("Il blocco del servizio di posta, inizialmente attribuito a una scansione "
                + "delle porte, è stato causato da un ransomware che ha cifrato i file di configurazione del server.");
        d.setCausaOriginaria("Vulnerabilità non corretta nel pannello di amministrazione esposto su Internet.");
        d.setMisureAdottate("Isolamento del server, ripristino dai backup, aggiornamento di sicurezza, "
                + "blocco dell'IP 192.0.2.10, cambio delle password.");
        d.setMisureInCorso("Accesso al pannello solo tramite VPN e autenticazione a due fattori per gli amministratori.");
        incidenti.salvaBozza(id, RELAZIONE_FINALE, d);

        Documento relazione = trasmissioni.trasmetti(id, RELAZIONE_FINALE);
        assertTrue(relazione.getContenutoJson().contains("\"riclassificazioni\""));
        assertTrue(relazione.getContenutoJson().contains("TT:MA_RA"));

        // A6 – traccia di esecuzione e integrità
        String t = traccia.traccia(id);
        assertFalse(t.contains("ALTERATO"));
        for (Documento doc : trasmissioni.documenti(id)) {
            assertTrue(trasmissioni.verificaIntegrita(doc));
        }

        // evidenze salvate su file
        Files.writeString(CARTELLA.resolve("traccia-scenario-A.md"), t);
        for (Documento doc : trasmissioni.documenti(id)) {
            String nome = "documento-" + doc.getId() + "-" + doc.getTipo().name().toLowerCase() + ".json";
            Files.writeString(CARTELLA.resolve(nome), doc.getContenutoJson());
        }
        Files.write(CARTELLA.resolve("relazione-finale-scenario-A.pdf"), pdf.genera(relazione));
    }

    @Test
    @DisplayName("Scenario B: incidente non significativo su S1, nessun adempimento")
    void scenarioB() {
        DatiIncidente d = DatiDiProva.completi(servizi.findByCodice("S1").orElseThrow().getId(),
                idVoce("TT:AC_NE"), idVoce("BC:IM_AV"), idVoce("BC:SE_HI"), 20);

        Incidente incidente = incidenti.registra(d);

        assertTrue(valutatore.valuta(incidente).regoleAttivate().isEmpty(), "B1: nessuna regola deve essere soddisfatta");
        assertThrows(IllegalStateException.class,
                () -> trasmissioni.trasmetti(incidente.getId(), PRE_NOTIFICA), "B2: niente trasmissione");
        assertTrue(trasmissioni.documenti(incidente.getId()).isEmpty(), "B2: nessun documento trasmesso");
    }
}