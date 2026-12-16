package it.alessia.citarella.nis2_notifiche.validazione;

import it.alessia.citarella.nis2_notifiche.model.TipoDocumento;
import lombok.Getter;

import java.util.List;

/** Un adempimento non può essere trasmesso perché mancano campi obbligatori. */
@Getter
public class DocumentoIncompletoException extends IllegalStateException {

    private final TipoDocumento tipo;
    private final List<String> campiMancanti;

    public DocumentoIncompletoException(TipoDocumento tipo, List<String> campiMancanti) {
        super("Impossibile trasmettere \"" + tipo.getEtichetta() + "\": "
                + String.join("; ", campiMancanti));
        this.tipo = tipo;
        this.campiMancanti = campiMancanti;
    }
}