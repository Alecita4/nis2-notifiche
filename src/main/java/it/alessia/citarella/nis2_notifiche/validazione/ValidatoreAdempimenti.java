package it.alessia.citarella.nis2_notifiche.validazione;

import it.alessia.citarella.nis2_notifiche.model.Incidente;
import it.alessia.citarella.nis2_notifiche.model.TipoDocumento;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validator;
import jakarta.validation.constraints.Email;
import org.springframework.stereotype.Component;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Controlla i campi obbligatori dell'incidente per un determinato adempimento. */
@Component
public class ValidatoreAdempimenti {

    private final Validator validator;

    public ValidatoreAdempimenti(Validator validator) {
        this.validator = validator;
    }

    /** Elenco leggibile dei problemi, nell'ordine dei campi; vuoto se il documento è completo. */
    public List<String> problemi(Incidente incidente, TipoDocumento tipo) {
        Set<ConstraintViolation<Incidente>> violazioni =
                validator.validate(incidente, GruppiValidazione.di(tipo));

        Map<String, String> perCampo = new HashMap<>();
        for (ConstraintViolation<Incidente> v : violazioni) {
            boolean formato = v.getConstraintDescriptor().getAnnotation() instanceof Email;
            perCampo.put(v.getPropertyPath().toString(), formato ? "formato non valido" : "obbligatorio");
        }

        List<String> problemi = new ArrayList<>();
        for (Field campo : Incidente.class.getDeclaredFields()) {
            String esito = perCampo.get(campo.getName());
            if (esito != null) {
                problemi.add(etichetta(campo) + " (" + esito + ")");
            }
        }
        return problemi;
    }

    /** Lancia DocumentoIncompletoException se mancano campi obbligatori. */
    public void verifica(Incidente incidente, TipoDocumento tipo) {
        List<String> problemi = problemi(incidente, tipo);
        if (!problemi.isEmpty()) {
            throw new DocumentoIncompletoException(tipo, problemi);
        }
    }

    private static String etichetta(Field campo) {
        Campo info = campo.getAnnotation(Campo.class);
        return info != null ? info.etichetta() : campo.getName();
    }
}