package it.alessia.citarella.nis2_notifiche.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "voce_tassonomia")
@Getter
@Setter
public class VoceTassonomia {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "versione_id")
    private TassonomiaVersione versione;

    @Enumerated(EnumType.STRING)
    private LivelloTassonomia livello;

    private String codice;
    private String nome;
    private String descrizione;

    @ManyToOne
    @JoinColumn(name = "padre_id")
    private VoceTassonomia padre;   // null per le macrocategorie
}