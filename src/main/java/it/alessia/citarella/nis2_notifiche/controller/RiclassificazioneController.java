package it.alessia.citarella.nis2_notifiche.controller;

import it.alessia.citarella.nis2_notifiche.model.Riclassificazione;
import it.alessia.citarella.nis2_notifiche.service.RiclassificazioneService;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** Riceve il modulo di riclassificazione dalla pagina di dettaglio. */
@Controller
public class RiclassificazioneController {

    private final RiclassificazioneService riclassificazioni;

    public RiclassificazioneController(RiclassificazioneService riclassificazioni) {
        this.riclassificazioni = riclassificazioni;
    }

    @PostMapping("/incidenti/{id}/riclassificazione")
    public String riclassifica(@PathVariable Long id,
                               @RequestParam(required = false) Long tipoMinacciaId,
                               @RequestParam(required = false) Long impattoId,
                               @RequestParam(required = false) Long severitaId,
                               @RequestParam(required = false) String motivazione,
                               RedirectAttributes redirect) {
        try {
            Riclassificazione r = riclassificazioni.riclassifica(id, tipoMinacciaId, impattoId, severitaId, motivazione);
            redirect.addFlashAttribute("messaggio", "Riclassificazione n. " + r.getNumero()
                    + " registrata. I documenti già trasmessi non sono stati modificati.");
        } catch (IllegalArgumentException | IllegalStateException e) {
            redirect.addFlashAttribute("erroreRiclassificazione", e.getMessage());
        }
        return "redirect:/incidenti/" + id;
    }
}