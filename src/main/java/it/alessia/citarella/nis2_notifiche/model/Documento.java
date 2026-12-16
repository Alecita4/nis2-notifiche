package it.alessia.citarella.nis2_notifiche.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.Immutable;

import java.time.LocalDateTime;

@Entity
@Table(name = "documento")
@Getter
@Setter
@Immutable
public class Documento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "incidente_id")
    private Incidente incidente;

    @Enumerated(EnumType.STRING)
    private TipoDocumento tipo;

    @Enumerated(EnumType.STRING)
    private StatoDocumento stato;

    private Integer versione;
    private String contenutoJson;
    private String hashSha256;
    private LocalDateTime trasmessoIl;
}