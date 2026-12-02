package it.alessia.citarella.nis2_notifiche.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "tassonomia_versione")
@Getter
@Setter
public class TassonomiaVersione {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nome;
    private String versione;
    private String dataPubblicazione;
    private LocalDate dataAcquisizione;
    private String fileOrigine;
    private Boolean attiva;
    private LocalDateTime caricataIl;
}