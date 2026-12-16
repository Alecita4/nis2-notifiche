package it.alessia.citarella.nis2_notifiche.controller;

import it.alessia.citarella.nis2_notifiche.model.*;
import it.alessia.citarella.nis2_notifiche.service.DatiIncidente;
import it.alessia.citarella.nis2_notifiche.service.IncidenteService;
import it.alessia.citarella.nis2_notifiche.service.TassonomiaService;
import it.alessia.citarella.nis2_notifiche.service.TrasmissioneService;
import it.alessia.citarella.nis2_notifiche.validazione.DocumentoIncompletoException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Moduli guidati dei tre adempimenti: pre-notifica, notifica, relazione finale.
 */
@Controller
@RequestMapping("/incidenti/{id}/{fase}")
public class AdempimentoController {

    private final IncidenteService incidenti;
    private final TassonomiaService tassonomia;
    private final TrasmissioneService trasmissioni;
    public AdempimentoController(IncidenteService incidenti, TassonomiaService tassonomia,TrasmissioneService trasmissioni) {
        this.incidenti = incidenti;
        this.tassonomia = tassonomia;
        this.trasmissioni = trasmissioni;
    }

    /**
     * Mostra il modulo già compilato con i dati salvati (riuso).
     */
    @GetMapping
    public String modulo(@PathVariable Long id, @PathVariable String fase, Model model) {
        Incidente incidente = incidenti.trova(id);
        TipoDocumento tipo = TipoDocumento.daPercorso(fase);
        incidenti.verificaFaseDisponibile(incidente, tipo);
        prepara(model, incidente, tipo, DatiIncidente.da(incidente));
        return "incidenti/adempimento";
    }

    /**
     * Salva la bozza del modulo (nessun controllo dei campi obbligatori).
     */
    @PostMapping
    public String salvaBozza(@PathVariable Long id, @PathVariable String fase,
                             @ModelAttribute("dati") DatiIncidente dati,
                             Model model, RedirectAttributes redirect) {
        TipoDocumento tipo = TipoDocumento.daPercorso(fase);
        try {
            incidenti.salvaBozza(id, tipo, dati);
            redirect.addFlashAttribute("messaggio", "Bozza salvata.");
            return "redirect:/incidenti/" + id + "/" + fase;
        } catch (IllegalArgumentException | IllegalStateException e) {
            model.addAttribute("errore", e.getMessage());
            prepara(model, incidenti.trova(id), tipo, dati);
            return "incidenti/adempimento";
        }
    }

    /**
     * Mette nel Model tutto ciò che serve alla pagina.
     */
    private void prepara(Model model, Incidente incidente, TipoDocumento fase, DatiIncidente dati) {
        model.addAttribute("incidente", incidente);
        model.addAttribute("fase", fase);
        model.addAttribute("fasi", TipoDocumento.values());
        model.addAttribute("dati", dati);
        model.addAttribute("flussoAttivo", incidenti.flussoAttivo(incidente));
        model.addAttribute("scadenze", incidenti.scadenze(incidente));
        model.addAttribute("servizi", incidenti.servizi());
        model.addAttribute("risposte", Risposta.values());
        model.addAttribute("tipiMinaccia", raggruppaPerPredicato(tassonomia.valoriTipoMinaccia()));
        model.addAttribute("impatti", tassonomia.valoriImpatto());
        model.addAttribute("livelliSeverita", tassonomia.valoriSeverita());
        Documento trasmesso = trasmissioni.trasmesso(incidente.getId(), fase).orElse(null);
        model.addAttribute("documentoTrasmesso", trasmesso);
        model.addAttribute("integro", trasmesso != null && trasmissioni.verificaIntegrita(trasmesso));
    }

    /**
     * Raggruppa i 62 valori di Threat Type sotto il nome del loro predicato (es. "Malicious Code").
     */
    private Map<String, List<VoceTassonomia>> raggruppaPerPredicato(List<VoceTassonomia> valori) {
        return valori.stream().collect(Collectors.groupingBy(
                v -> v.getPadre().getNome(),
                LinkedHashMap::new,
                Collectors.toList()));
        /** Salva i dati del modulo e trasmette l'adempimento (simulazione). */


    }
    @PostMapping("/trasmetti")
    public String trasmetti (@PathVariable Long id, @PathVariable String fase,
                             @ModelAttribute("dati") DatiIncidente dati,
                             Model model, RedirectAttributes redirect){
        TipoDocumento tipo = TipoDocumento.daPercorso(fase);
        try {
            incidenti.salvaBozza(id, tipo, dati);
            Documento documento = trasmissioni.trasmetti(id, tipo);
            redirect.addFlashAttribute("messaggio", tipo.getEtichetta()
                    + " trasmessa (simulazione) – versione " + documento.getVersione());
            return "redirect:/incidenti/" + id + "/" + fase;
        } catch (DocumentoIncompletoException e) {
            model.addAttribute("campiMancanti", e.getCampiMancanti());
            prepara(model, incidenti.trova(id), tipo, dati);
            return "incidenti/adempimento";
        } catch (IllegalArgumentException | IllegalStateException e) {
            model.addAttribute("errore", e.getMessage());
            prepara(model, incidenti.trova(id), tipo, dati);
            return "incidenti/adempimento";
        }
    }
}
