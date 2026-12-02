package it.alessia.citarella.nis2_notifiche.model;

import lombok.Getter;

@Getter
public enum TipoDocumento {
    PRE_NOTIFICA("Pre-notifica", "pre-notifica"),
    NOTIFICA("Notifica", "notifica"),
    RELAZIONE_FINALE("Relazione finale", "relazione-finale");

    private final String etichetta;   // testo mostrato nelle pagine
    private final String percorso;    // pezzo dell'indirizzo web

    TipoDocumento(String etichetta, String percorso) {
        this.etichetta = etichetta;
        this.percorso = percorso;
    }

    /** Ricava l'adempimento dall'indirizzo, es. "relazione-finale" → RELAZIONE_FINALE. */
    public static TipoDocumento daPercorso(String percorso) {
        for (TipoDocumento tipo : values()) {
            if (tipo.percorso.equals(percorso)) {
                return tipo;
            }
        }
        throw new IllegalArgumentException("Adempimento sconosciuto: " + percorso);
    }
}