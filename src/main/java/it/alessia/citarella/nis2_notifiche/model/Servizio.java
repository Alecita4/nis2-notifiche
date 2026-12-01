package it.alessia.citarella.nis2_notifiche.model;

import jakarta.persistence.*;

@Entity
@Table(name = "servizio")
public class Servizio {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String codice;
    private String nome;
    private Integer utentiTotali;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getCodice() {
        return codice;
    }

    public void setCodice(String codice) {
        this.codice = codice;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public Integer getUtentiTotali() {
        return utentiTotali;
    }

    public void setUtentiTotali(Integer utentiTotali) {
        this.utentiTotali = utentiTotali;
    }

}