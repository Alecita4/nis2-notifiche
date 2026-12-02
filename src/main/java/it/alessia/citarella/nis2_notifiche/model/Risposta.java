package it.alessia.citarella.nis2_notifiche.model;

import lombok.Getter;

@Getter
public enum Risposta {
    SI("Sì"),
    NO("No"),
    NON_NOTO("Non ancora noto");

    private final String etichetta;

    Risposta(String etichetta) {
        this.etichetta = etichetta;
    }
}