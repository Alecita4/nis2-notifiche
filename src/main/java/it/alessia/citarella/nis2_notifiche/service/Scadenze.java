package it.alessia.citarella.nis2_notifiche.service;

import java.time.LocalDateTime;

/**
 * Scadenze di legge (VT-01, VT-02, VT-03). relazioneFinale è null finché la notifica non è trasmessa.
 */
public record Scadenze(LocalDateTime preNotifica,
                       LocalDateTime notifica,
                       LocalDateTime relazioneFinale) {
}
