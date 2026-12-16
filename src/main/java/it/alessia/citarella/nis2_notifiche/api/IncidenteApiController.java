package it.alessia.citarella.nis2_notifiche.api;

import it.alessia.citarella.nis2_notifiche.model.Documento;
import it.alessia.citarella.nis2_notifiche.model.Incidente;
import it.alessia.citarella.nis2_notifiche.model.TipoDocumento;
import it.alessia.citarella.nis2_notifiche.service.DatiIncidente;
import it.alessia.citarella.nis2_notifiche.service.IncidenteService;
import it.alessia.citarella.nis2_notifiche.service.PdfService;
import it.alessia.citarella.nis2_notifiche.service.TrasmissioneService;
import it.alessia.citarella.nis2_notifiche.validazione.GeneratoreMatrice;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * API REST: stesse operazioni delle pagine web, in formato JSON.
 */
@RestController
@RequestMapping("/api")
public class IncidenteApiController {
    private final IncidenteService incidenti;
    private final TrasmissioneService trasmissioni;
    private final GeneratoreMatrice matrice;
    private final PdfService pdf;

    public IncidenteApiController(IncidenteService incidenti, TrasmissioneService trasmissioni,
                                  GeneratoreMatrice matrice, PdfService pdf) {
        this.incidenti = incidenti;
        this.trasmissioni = trasmissioni;
        this.matrice = matrice;
        this.pdf = pdf;
    }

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