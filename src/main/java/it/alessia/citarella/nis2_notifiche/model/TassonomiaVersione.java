package it.alessia.citarella.nis2_notifiche.model;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "tassonomia_versione")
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

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getVersione() {
        return versione;
    }

    public void setVersione(String versione) {
        this.versione = versione;
    }

    public String getDataPubblicazione() {
        return dataPubblicazione;
    }

    public void setDataPubblicazione(String dataPubblicazione) {
        this.dataPubblicazione = dataPubblicazione;
    }

    public LocalDate getDataAcquisizione() {
        return dataAcquisizione;
    }

    public void setDataAcquisizione(LocalDate dataAcquisizione) {
        this.dataAcquisizione = dataAcquisizione;
    }

    public String getFileOrigine() {
        return fileOrigine;
    }

    public void setFileOrigine(String fileOrigine) {
        this.fileOrigine = fileOrigine;
    }

    public Boolean getAttiva() {
        return attiva;
    }

    public void setAttiva(Boolean attiva) {
        this.attiva = attiva;
    }

    public LocalDateTime getCaricataIl() {
        return caricataIl;
    }

    public void setCaricataIl(LocalDateTime caricataIl) {
        this.caricataIl = caricataIl;
    }


}