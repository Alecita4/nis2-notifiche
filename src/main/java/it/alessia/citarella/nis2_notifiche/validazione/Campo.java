package it.alessia.citarella.nis2_notifiche.validazione;

import it.alessia.citarella.nis2_notifiche.model.TipoDocumento;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/** Descrive un campo dei moduli: etichetta leggibile e adempimento da cui compare. */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.FIELD)
public @interface Campo {

    String etichetta();

    TipoDocumento daFase();
}