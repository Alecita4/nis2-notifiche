package it.alessia.citarella.nis2_notifiche.validazione;

import it.alessia.citarella.nis2_notifiche.model.Incidente;
import it.alessia.citarella.nis2_notifiche.model.TipoDocumento;
import jakarta.validation.Validator;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.metadata.BeanDescriptor;
import jakarta.validation.metadata.PropertyDescriptor;
import org.springframework.stereotype.Component;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * Genera la matrice "campo × adempimento" leggendo le stesse regole usate dalla validazione.
 * O = obbligatorio, F = facoltativo, – = non previsto nell'adempimento.
 */
@Component
public class GeneratoreMatrice {

    public record Riga(String campo, String etichetta, Map<TipoDocumento, String> celle) { }

    private final Validator validator;

    public GeneratoreMatrice(Validator validator) {
        this.validator = validator;
    }

    public List<Riga> righe() {
        BeanDescriptor regole = validator.getConstraintsForClass(Incidente.class);
        List<Riga> righe = new ArrayList<>();
        for (Field campo : Incidente.class.getDeclaredFields()) {
            Campo info = campo.getAnnotation(Campo.class);
            if (info == null) {
                continue;   // campi tecnici (id, stato...) esclusi dalla matrice
            }
            Map<TipoDocumento, String> celle = new EnumMap<>(TipoDocumento.class);
            for (TipoDocumento fase : TipoDocumento.values()) {
                celle.put(fase, cella(regole, campo.getName(), info, fase));
            }
            righe.add(new Riga(campo.getName(), info.etichetta(), celle));
        }
        return righe;
    }

    private String cella(BeanDescriptor regole, String nomeCampo, Campo info, TipoDocumento fase) {
        if (fase.ordinal() < info.daFase().ordinal()) {
            return "–";
        }
        return obbligatorio(regole, nomeCampo, fase) ? "O" : "F";
    }

    /** Vero se il campo ha @NotNull o @NotBlank in un gruppo valido per quell'adempimento. */
    private boolean obbligatorio(BeanDescriptor regole, String nomeCampo, TipoDocumento fase) {
        PropertyDescriptor proprieta = regole.getConstraintsForProperty(nomeCampo);
        if (proprieta == null) {
            return false;
        }
        Class<?> gruppo = GruppiValidazione.di(fase);
        return proprieta.getConstraintDescriptors().stream()
                .filter(c -> c.getAnnotation() instanceof NotNull || c.getAnnotation() instanceof NotBlank)
                .anyMatch(c -> c.getGroups().stream().anyMatch(g -> g.isAssignableFrom(gruppo)));
    }

    /** La matrice in formato Markdown, pronta per la relazione. */
    public String markdown() {
        StringBuilder sb = new StringBuilder();
        sb.append("<!-- Generata automaticamente dal codice (GeneratoreMatrice): non modificare a mano -->\n");
        sb.append("| Campo | Pre-notifica | Notifica | Relazione finale |\n");
        sb.append("|---|:---:|:---:|:---:|\n");
        for (Riga r : righe()) {
            sb.append("| ").append(r.etichetta())
                    .append(" | ").append(r.celle().get(TipoDocumento.PRE_NOTIFICA))
                    .append(" | ").append(r.celle().get(TipoDocumento.NOTIFICA))
                    .append(" | ").append(r.celle().get(TipoDocumento.RELAZIONE_FINALE))
                    .append(" |\n");
        }
        sb.append("\nLegenda: O = obbligatorio, F = facoltativo, – = non previsto nell'adempimento.\n");
        return sb.toString();
    }
}