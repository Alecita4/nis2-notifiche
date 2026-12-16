package it.alessia.citarella.nis2_notifiche.controller;

import org.springframework.beans.propertyeditors.StringTrimmerEditor;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.InitBinder;

/** Regole comuni a tutti i moduli web. */
@ControllerAdvice(annotations = Controller.class)
public class ConfigurazioneModuli {

    /** Toglie gli spazi iniziali e finali e trasforma i campi di testo vuoti in null. */
    @InitBinder
    public void configura(WebDataBinder binder) {
        binder.registerCustomEditor(String.class, new StringTrimmerEditor(true));
    }
}