package it.alessia.citarella.nis2_notifiche.service;

import java.util.List;

/**
 * Risultato della valutazione: è significativo? e quali regole sono scattate?
 */
public record EsitoValutazione(boolean significativo, List<String> regoleAttivate) {
}