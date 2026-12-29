package it.alessia.citarella.nis2_notifiche.api;

import it.alessia.citarella.nis2_notifiche.model.Documento;
import it.alessia.citarella.nis2_notifiche.model.Incidente;
import it.alessia.citarella.nis2_notifiche.model.TipoDocumento;
import it.alessia.citarella.nis2_notifiche.service.*;
import it.alessia.citarella.nis2_notifiche.validazione.GeneratoreMatrice;
import lombok.AllArgsConstructor;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * API REST: stesse operazioni delle pagine web, in formato JSON.
 */
@RestController
@RequestMapping("/api")
@AllArgsConstructor
public class IncidenteApiController {
    private final IncidenteService incidenti;
    private final TrasmissioneService trasmissioni;
    private final GeneratoreMatrice matrice;
    private final PdfService pdf;
    private final RiclassificazioneService riclassificazioni;
    private final TracciaService traccia;


    @GetMapping("/incidenti")
    public List<IncidenteSintesi> elenco() {
        return incidenti.elenco().stream().map(this::sintesi).toList();
    }

    @GetMapping("/incidenti/{id}")
    public IncidenteSintesi dettaglio(@PathVariable Long id) {
        return sintesi(incidenti.trova(id));
    }

    @PostMapping("/incidenti")
    @ResponseStatus(HttpStatus.CREATED)
    public IncidenteSintesi registra(@RequestBody DatiIncidente dati) {
        return sintesi(incidenti.registra(dati));
    }

    @PutMapping("/incidenti/{id}/{fase}")
    public IncidenteSintesi salvaBozza(@PathVariable Long id, @PathVariable String fase,
                                       @RequestBody DatiIncidente dati) {
        return sintesi(incidenti.salvaBozza(id, TipoDocumento.daPercorso(fase), dati));
    }

    @PostMapping("/incidenti/{id}/{fase}/trasmissione")
    @ResponseStatus(HttpStatus.CREATED)
    public DocumentoSintesi trasmetti(@PathVariable Long id, @PathVariable String fase) {
        Documento d = trasmissioni.trasmetti(id, TipoDocumento.daPercorso(fase));
        return DocumentoSintesi.da(d, trasmissioni.verificaIntegrita(d));
    }

    @GetMapping("/incidenti/{id}/documenti")
    public List<DocumentoSintesi> documenti(@PathVariable Long id) {
        return trasmissioni.documenti(id).stream()
                .map(d -> DocumentoSintesi.da(d, trasmissioni.verificaIntegrita(d)))
                .toList();
    }

    /**
     * Il documento in formato strutturato (JSON), esattamente come è stato congelato.
     */
    @GetMapping(value = "/documenti/{id}", produces = MediaType.APPLICATION_JSON_VALUE)
    public String contenuto(@PathVariable Long id) {
        return trasmissioni.documento(id).getContenutoJson();
    }

    private IncidenteSintesi sintesi(Incidente incidente) {
        return IncidenteSintesi.da(incidente, incidenti.scadenze(incidente));
    }
    /** Riclassificazione dopo la notifica. */
    @PostMapping("/incidenti/{id}/riclassificazione")
    @ResponseStatus(HttpStatus.CREATED)
    public IncidenteSintesi riclassifica(@PathVariable Long id, @RequestBody RichiestaRiclassificazione r) {
        riclassificazioni.riclassifica(id, r.tipoMinacciaId(), r.impattoId(), r.severitaId(), r.motivazione());
        return sintesi(incidenti.trova(id));
    }

    /** Traccia di esecuzione dell'incidente (Markdown). */
    @GetMapping(value = "/incidenti/{id}/traccia", produces = "text/plain;charset=UTF-8")
    public String traccia(@PathVariable Long id) {
        return traccia.traccia(id);
    }

    /**
     * Matrice campo × adempimento, generata dalle regole di validazione.
     */
    @GetMapping(value = "/matrice-campi", produces = "text/plain;charset=UTF-8")
    public String matriceCampi() {
        return matrice.markdown();
    }    /** Il documento in formato stampabile (PDF), generato dal JSON congelato. */
    @GetMapping("/documenti/{id}/pdf")
    public ResponseEntity<byte[]> pdf(@PathVariable Long id) {
        Documento documento = trasmissioni.documento(id);
        String nomeFile = documento.getTipo().getPercorso()
                + "_incidente-" + documento.getIncidente().getId()
                + "_v" + documento.getVersione() + ".pdf";
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        ContentDisposition.inline().filename(nomeFile).build().toString())
                .body(pdf.genera(documento));
    }
}