package it.alessia.citarella.nis2_notifiche.model;

import jakarta.persistence.*;

@Entity
@Table(name = "voce_tassonomia")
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

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public TassonomiaVersione getVersione() {
        return versione;
    }

    public void setVersione(TassonomiaVersione versione) {
        this.versione = versione;
    }

    public LivelloTassonomia getLivello() {
        return livello;
    }

    public void setLivello(LivelloTassonomia livello) {
        this.livello = livello;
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

    public String getDescrizione() {
        return descrizione;
    }

    public void setDescrizione(String descrizione) {
        this.descrizione = descrizione;
    }

    public VoceTassonomia getPadre() {
        return padre;
    }

    public void setPadre(VoceTassonomia padre) {
        this.padre = padre;
    }


}