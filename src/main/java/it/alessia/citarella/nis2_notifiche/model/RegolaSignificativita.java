package it.alessia.citarella.nis2_notifiche.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "regola_significativita")
@Getter
@Setter
public class RegolaSignificativita {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String codice;
    private String descrizione;
    private String fonte;
    private Boolean attiva;

    @OneToMany(mappedBy = "regola", fetch = FetchType.EAGER)
    private List<CondizioneRegola> condizioni = new ArrayList<>();
}