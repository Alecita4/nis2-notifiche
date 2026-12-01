package it.alessia.citarella.nis2_notifiche.model;

import java.math.BigDecimal;
import java.math.RoundingMode;

public enum Grandezza {
    MINUTI_INDISPONIBILITA,
    PERCENTUALE_UTENTI_DEGRADATI,
    MINUTI_DEGRADO,
    DATI_COMPROMESSI,
    PERCENTUALE_UTENTI_DATI_COMPROMESSI;

    /** Calcola il valore di questa grandezza per l'incidente indicato. */
    public BigDecimal valoreDa(Incidente incidente) {
        Integer utentiTotali = incidente.getServizio().getUtentiTotali();
        return switch (this) {
            case MINUTI_INDISPONIBILITA -> numero(incidente.getMinutiIndisponibilita());
            case PERCENTUALE_UTENTI_DEGRADATI -> percentuale(incidente.getUtentiDegradati(), utentiTotali);
            case MINUTI_DEGRADO -> numero(incidente.getMinutiDegrado());
            case DATI_COMPROMESSI -> Boolean.TRUE.equals(incidente.getDatiCompromessi())
                    ? BigDecimal.ONE : BigDecimal.ZERO;
            case PERCENTUALE_UTENTI_DATI_COMPROMESSI -> percentuale(incidente.getUtentiDatiCompromessi(), utentiTotali);
        };
    }

    /** Un dato non ancora inserito vale 0. */
    private static BigDecimal numero(Integer valore) {
        return valore == null ? BigDecimal.ZERO : BigDecimal.valueOf(valore);
    }

    private static BigDecimal percentuale(Integer utenti, Integer totale) {
        if (utenti == null || totale == null || totale == 0) {
            return BigDecimal.ZERO;
        }
        return BigDecimal.valueOf(utenti)
                .multiply(BigDecimal.valueOf(100))
                .divide(BigDecimal.valueOf(totale), 4, RoundingMode.HALF_UP);
    }
}