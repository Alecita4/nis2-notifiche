package it.alessia.citarella.nis2_notifiche.model;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "condizione_regola")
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

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public RegolaSignificativita getRegola() {
        return regola;
    }

    public void setRegola(RegolaSignificativita regola) {
        this.regola = regola;
    }

    public Grandezza getGrandezza() {
        return grandezza;
    }

    public void setGrandezza(Grandezza grandezza) {
        this.grandezza = grandezza;
    }

    public Operatore getOperatore() {
        return operatore;
    }

    public void setOperatore(Operatore operatore) {
        this.operatore = operatore;
    }

    public BigDecimal getSoglia() {
        return soglia;
    }

    public void setSoglia(BigDecimal soglia) {
        this.soglia = soglia;
    }

    // getter e setter (Alt + Insert)
}