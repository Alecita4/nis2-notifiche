package it.alessia.citarella.nis2_notifiche.controller;

import it.alessia.citarella.nis2_notifiche.model.Incidente;
import it.alessia.citarella.nis2_notifiche.service.DatiIncidente;
import it.alessia.citarella.nis2_notifiche.service.IncidenteService;
import it.alessia.citarella.nis2_notifiche.service.TrasmissioneService;
import it.alessia.citarella.nis2_notifiche.service.ValutatoreSignificativita;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDateTime;

@Controller
@RequestMapping("/incidenti")
public class IncidenteController {

    private final IncidenteService incidenti;
    private final ValutatoreSignificativita valutatore;
    private final TrasmissioneService trasmissioni;

    public IncidenteController(IncidenteService incidenti, ValutatoreSignificativita valutatore, TrasmissioneService trasmissioni) {
        this.incidenti = incidenti;
        this.valutatore = valutatore;
        this.trasmissioni = trasmissioni;
    }

    /**
     * Elenco degli incidenti.
     */
    @GetMapping
    public String elenco(Model model) {
        model.addAttribute("incidenti", incidenti.elenco());
        return "incidenti/elenco";
    }

    /**
     * Modulo vuoto per un nuovo incidente.
     */
    @GetMapping("/nuovo")
    public String nuovo(Model model) {
        DatiIncidente dati = new DatiIncidente();
        dati.setDataOraConoscenza(LocalDateTime.now().withSecond(0).withNano(0));
        model.addAttribute("dati", dati);
        model.addAttribute("servizi", incidenti.servizi());
        return "incidenti/nuovo";
    }

    /**
     * Riceve il modulo, registra l'incidente e lo valuta (RF-01, RF-02).
     */
    @PostMapping
    public String registra(@ModelAttribute("dati") DatiIncidente dati,
                           Model model,
                           RedirectAttributes redirect) {
        try {
            Incidente incidente = incidenti.registra(dati);
            redirect.addFlashAttribute("messaggio", "Incidente registrato e valutato.");
            return "redirect:/incidenti/" + incidente.getId();
        } catch (IllegalArgumentException e) {
            model.addAttribute("errore", e.getMessage());
            model.addAttribute("servizi", incidenti.servizi());
            return "incidenti/nuovo";
        }
    }

    /**
     * Dettaglio: dati, esito della valutazione e scadenze.
     */
    @GetMapping("/{id}")
    public String dettaglio(@PathVariable Long id, Model model) {
        Incidente incidente = incidenti.trova(id);
        model.addAttribute("incidente", incidente);
        model.addAttribute("esito", valutatore.valuta(incidente));
        model.addAttribute("scadenze", incidenti.scadenze(incidente));
        model.addAttribute("adesso", LocalDateTime.now());
        model.addAttribute("documenti", trasmissioni.documenti(id));
        return "incidenti/dettaglio";

    }
}