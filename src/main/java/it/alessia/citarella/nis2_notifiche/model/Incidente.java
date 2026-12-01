package it.alessia.citarella.nis2_notifiche.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "incidente")
public class Incidente {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "servizio_id")
    private Servizio servizio;

    @Enumerated(EnumType.STRING)
    private StatoIncidente stato;

    private Boolean significativo;
    private LocalDateTime creatoIl;

    // referente
    private String referenteNome;
    private String referenteEmail;
    private String referenteTelefono;

    // tempi
    private LocalDateTime dataOraConoscenza;
    private LocalDateTime dataOraInizio;

    // descrizione iniziale
    private String descrizioneSintetica;
    @Enumerated(EnumType.STRING)
    private Risposta sospettoMalevolo;
    @Enumerated(EnumType.STRING)
    private Risposta impattoTransfrontaliero;

    // grandezze per le regole R1-R3
    private Integer minutiIndisponibilita;
    private Integer utentiDegradati;
    private Integer minutiDegrado;
    private Boolean datiCompromessi;
    private Integer utentiDatiCompromessi;

    // notifica
    @Enumerated(EnumType.STRING)
    private Gravita gravita;
    private String descrizioneImpatto;
    private String indicatoriCompromissione;

    // relazione finale
    private String descrizioneDettagliata;
    private String causaOriginaria;
    private String misureAdottate;
    private String misureInCorso;

    @PrePersist
    void allaCreazione() {
        creatoIl = LocalDateTime.now();
        if (stato == null) {
            stato = StatoIncidente.REGISTRATO;
        }
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Servizio getServizio() {
        return servizio;
    }

    public void setServizio(Servizio servizio) {
        this.servizio = servizio;
    }

    public StatoIncidente getStato() {
        return stato;
    }

    public void setStato(StatoIncidente stato) {
        this.stato = stato;
    }

    public Boolean getSignificativo() {
        return significativo;
    }

    public void setSignificativo(Boolean significativo) {
        this.significativo = significativo;
    }

    public LocalDateTime getCreatoIl() {
        return creatoIl;
    }

    public void setCreatoIl(LocalDateTime creatoIl) {
        this.creatoIl = creatoIl;
    }

    public String getReferenteNome() {
        return referenteNome;
    }

    public void setReferenteNome(String referenteNome) {
        this.referenteNome = referenteNome;
    }

    public String getReferenteEmail() {
        return referenteEmail;
    }

    public void setReferenteEmail(String referenteEmail) {
        this.referenteEmail = referenteEmail;
    }

    public String getReferenteTelefono() {
        return referenteTelefono;
    }

    public void setReferenteTelefono(String referenteTelefono) {
        this.referenteTelefono = referenteTelefono;
    }

    public LocalDateTime getDataOraConoscenza() {
        return dataOraConoscenza;
    }

    public void setDataOraConoscenza(LocalDateTime dataOraConoscenza) {
        this.dataOraConoscenza = dataOraConoscenza;
    }

    public LocalDateTime getDataOraInizio() {
        return dataOraInizio;
    }

    public void setDataOraInizio(LocalDateTime dataOraInizio) {
        this.dataOraInizio = dataOraInizio;
    }

    public String getDescrizioneSintetica() {
        return descrizioneSintetica;
    }

    public void setDescrizioneSintetica(String descrizioneSintetica) {
        this.descrizioneSintetica = descrizioneSintetica;
    }

    public Risposta getSospettoMalevolo() {
        return sospettoMalevolo;
    }

    public void setSospettoMalevolo(Risposta sospettoMalevolo) {
        this.sospettoMalevolo = sospettoMalevolo;
    }

    public Risposta getImpattoTransfrontaliero() {
        return impattoTransfrontaliero;
    }

    public void setImpattoTransfrontaliero(Risposta impattoTransfrontaliero) {
        this.impattoTransfrontaliero = impattoTransfrontaliero;
    }

    public Integer getMinutiIndisponibilita() {
        return minutiIndisponibilita;
    }

    public void setMinutiIndisponibilita(Integer minutiIndisponibilita) {
        this.minutiIndisponibilita = minutiIndisponibilita;
    }

    public Integer getUtentiDegradati() {
        return utentiDegradati;
    }

    public void setUtentiDegradati(Integer utentiDegradati) {
        this.utentiDegradati = utentiDegradati;
    }

    public Integer getMinutiDegrado() {
        return minutiDegrado;
    }

    public void setMinutiDegrado(Integer minutiDegrado) {
        this.minutiDegrado = minutiDegrado;
    }

    public Boolean getDatiCompromessi() {
        return datiCompromessi;
    }

    public void setDatiCompromessi(Boolean datiCompromessi) {
        this.datiCompromessi = datiCompromessi;
    }

    public Integer getUtentiDatiCompromessi() {
        return utentiDatiCompromessi;
    }

    public void setUtentiDatiCompromessi(Integer utentiDatiCompromessi) {
        this.utentiDatiCompromessi = utentiDatiCompromessi;
    }

    public Gravita getGravita() {
        return gravita;
    }

    public void setGravita(Gravita gravita) {
        this.gravita = gravita;
    }

    public String getDescrizioneImpatto() {
        return descrizioneImpatto;
    }

    public void setDescrizioneImpatto(String descrizioneImpatto) {
        this.descrizioneImpatto = descrizioneImpatto;
    }

    public String getIndicatoriCompromissione() {
        return indicatoriCompromissione;
    }

    public void setIndicatoriCompromissione(String indicatoriCompromissione) {
        this.indicatoriCompromissione = indicatoriCompromissione;
    }

    public String getDescrizioneDettagliata() {
        return descrizioneDettagliata;
    }

    public void setDescrizioneDettagliata(String descrizioneDettagliata) {
        this.descrizioneDettagliata = descrizioneDettagliata;
    }

    public String getCausaOriginaria() {
        return causaOriginaria;
    }

    public void setCausaOriginaria(String causaOriginaria) {
        this.causaOriginaria = causaOriginaria;
    }

    public String getMisureAdottate() {
        return misureAdottate;
    }

    public void setMisureAdottate(String misureAdottate) {
        this.misureAdottate = misureAdottate;
    }

    public String getMisureInCorso() {
        return misureInCorso;
    }

    public void setMisureInCorso(String misureInCorso) {
        this.misureInCorso = misureInCorso;
    }
}