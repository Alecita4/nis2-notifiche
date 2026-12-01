package it.alessia.citarella.nis2_notifiche.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "documento")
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

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Incidente getIncidente() {
        return incidente;
    }

    public void setIncidente(Incidente incidente) {
        this.incidente = incidente;
    }

    public TipoDocumento getTipo() {
        return tipo;
    }

    public void setTipo(TipoDocumento tipo) {
        this.tipo = tipo;
    }

    public StatoDocumento getStato() {
        return stato;
    }

    public void setStato(StatoDocumento stato) {
        this.stato = stato;
    }

    public Integer getVersione() {
        return versione;
    }

    public void setVersione(Integer versione) {
        this.versione = versione;
    }

    public String getContenutoJson() {
        return contenutoJson;
    }

    public void setContenutoJson(String contenutoJson) {
        this.contenutoJson = contenutoJson;
    }

    public String getHashSha256() {
        return hashSha256;
    }

    public void setHashSha256(String hashSha256) {
        this.hashSha256 = hashSha256;
    }

    public LocalDateTime getTrasmessoIl() {
        return trasmessoIl;
    }

    public void setTrasmessoIl(LocalDateTime trasmessoIl) {
        this.trasmessoIl = trasmessoIl;
    }
}