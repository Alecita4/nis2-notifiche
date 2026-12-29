package it.alessia.citarella.nis2_notifiche.api;

/** Corpo JSON della richiesta di riclassificazione. */
public record RichiestaRiclassificazione(Long tipoMinacciaId, Long impattoId, Long severitaId, String motivazione) {
}