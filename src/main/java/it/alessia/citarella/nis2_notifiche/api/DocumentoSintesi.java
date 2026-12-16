package it.alessia.citarella.nis2_notifiche.api;

import it.alessia.citarella.nis2_notifiche.model.Documento;
import it.alessia.citarella.nis2_notifiche.model.TipoDocumento;

import java.time.LocalDateTime;

/** Vista sintetica di un documento trasmesso restituita dalle API. */
public record DocumentoSintesi(Long id, Long incidenteId, TipoDocumento tipo, Integer versione,
                               LocalDateTime trasmessoIl, String hashSha256, boolean integro) {

    static DocumentoSintesi da(Documento d, boolean integro) {
        return new DocumentoSintesi(d.getId(), d.getIncidente().getId(), d.getTipo(), d.getVersione(),
                d.getTrasmessoIl(), d.getHashSha256(), integro);
    }
}