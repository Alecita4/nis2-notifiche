package it.alessia.citarella.nis2_notifiche.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "servizio")
@Getter
@Setter
public class Servizio {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String codice;
    private String nome;
    private Integer utentiTotali;
}