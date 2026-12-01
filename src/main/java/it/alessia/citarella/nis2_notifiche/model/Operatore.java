package it.alessia.citarella.nis2_notifiche.model;

import java.math.BigDecimal;

public enum Operatore {
    MAGGIORE(">"),
    MAGGIORE_UGUALE(">="),
    UGUALE("=");

    private final String simbolo;

    Operatore(String simbolo) {
        this.simbolo = simbolo;
    }

    public String getSimbolo() {
        return simbolo;
    }

    public boolean verifica(BigDecimal valore, BigDecimal soglia) {
        int confronto = valore.compareTo(soglia);
        return switch (this) {
            case MAGGIORE -> confronto > 0;
            case MAGGIORE_UGUALE -> confronto >= 0;
            case UGUALE -> confronto == 0;
        };
    }
}