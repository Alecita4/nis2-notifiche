package it.alessia.citarella.nis2_notifiche.controller;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;

/**
 * Trasforma gli errori dei service in una pagina leggibile.
 */
@ControllerAdvice(annotations = Controller.class)
public class GestoreErrori {

    @ExceptionHandler(IllegalArgumentException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public String richiestaNonValida(IllegalArgumentException e, Model model) {
        model.addAttribute("errore", e.getMessage());
        return "errore";
    }

    @ExceptionHandler(IllegalStateException.class)
    @ResponseStatus(HttpStatus.CONFLICT)
    public String operazioneNonPermessa(IllegalStateException e, Model model) {
        model.addAttribute("errore", e.getMessage());
        return "errore";
    }
}