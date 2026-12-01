package it.alessia.citarella.nis2_notifiche.model;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "regola_significativita")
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

    public String getDescrizione() {
        return descrizione;
    }

    public void setDescrizione(String descrizione) {
        this.descrizione = descrizione;
    }

    public String getFonte() {
        return fonte;
    }

    public void setFonte(String fonte) {
        this.fonte = fonte;
    }

    public Boolean getAttiva() {
        return attiva;
    }

    public void setAttiva(Boolean attiva) {
        this.attiva = attiva;
    }

    public List<CondizioneRegola> getCondizioni() {
        return condizioni;
    }

    public void setCondizioni(List<CondizioneRegola> condizioni) {
        this.condizioni = condizioni;
    }


}