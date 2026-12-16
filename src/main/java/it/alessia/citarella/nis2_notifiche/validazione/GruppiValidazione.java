package it.alessia.citarella.nis2_notifiche.validazione;

import it.alessia.citarella.nis2_notifiche.model.TipoDocumento;

/** Associa ogni adempimento al proprio gruppo di validazione. */
public final class GruppiValidazione {

    private GruppiValidazione() {
    }

    public static Class<?> di(TipoDocumento tipo) {
        return switch (tipo) {
            case PRE_NOTIFICA -> ControlliPreNotifica.class;
            case NOTIFICA -> ControlliNotifica.class;
            case RELAZIONE_FINALE -> ControlliRelazioneFinale.class;
        };
    }
}