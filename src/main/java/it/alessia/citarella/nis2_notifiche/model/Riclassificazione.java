package it.alessia.citarella.nis2_notifiche.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.Immutable;

import java.time.LocalDateTime;

/** Riclassificazione di un incidente dopo la trasmissione della notifica. Una volta registrata non cambia. */
@Entity
@Table(name = "riclassificazione")
@Immutable
@Getter
@Setter
public class Riclassificazione {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "incidente_id")
    private Incidente incidente;

    private Integer numero;
    private LocalDateTime effettuataIl;
    private String motivazione;

    // classificazione precedente
    @ManyToOne
    @JoinColumn(name = "tipo_minaccia_prec_id")
    private VoceTassonomia tipoMinacciaPrecedente;

    @ManyToOne
    @JoinColumn(name = "impatto_prec_id")
    private VoceTassonomia impattoPrecedente;

    @ManyToOne
    @JoinColumn(name = "severita_prec_id")
    private VoceTassonomia severitaPrecedente;

    // classificazione nuova
    @ManyToOne(optional = false)
    @JoinColumn(name = "tipo_minaccia_nuovo_id")
    private VoceTassonomia tipoMinacciaNuovo;

    @ManyToOne(optional = false)
    @JoinColumn(name = "impatto_nuovo_id")
    private VoceTassonomia impattoNuovo;

    @ManyToOne(optional = false)
    @JoinColumn(name = "severita_nuova_id")
    private VoceTassonomia severitaNuova;

    @ManyToOne(optional = false)
    @JoinColumn(name = "notifica_riferimento_id")
    private Documento notificaRiferimento;
}