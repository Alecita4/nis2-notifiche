package it.alessia.citarella.nis2_notifiche.model;

public enum StatoIncidente {
    REGISTRATO,          // appena inserito, soglie non ancora valutate
    NON_SIGNIFICATIVO,   // nessuna regola R1-R3 è vera: niente notifica
    SIGNIFICATIVO,       // almeno una regola è vera: parte il flusso
    CHIUSO               // relazione finale trasmessa
}