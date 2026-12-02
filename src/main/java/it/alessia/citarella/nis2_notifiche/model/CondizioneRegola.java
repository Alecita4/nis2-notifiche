package it.alessia.citarella.nis2_notifiche.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Entity
@Table(name = "condizione_regola")
@Getter
@Setter
public class CondizioneRegola {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "regola_id")
    private RegolaSignificativita regola;

    @Enumerated(EnumType.STRING)
    private Grandezza grandezza;

    @Enumerated(EnumType.STRING)
    private Operatore operatore;

    private BigDecimal soglia;
}