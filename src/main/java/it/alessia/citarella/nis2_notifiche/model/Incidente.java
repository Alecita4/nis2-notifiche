package it.alessia.citarella.nis2_notifiche.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "incidente")
@Getter
@Setter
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

    // classificazione (TC-ACN)
    @ManyToOne
    @JoinColumn(name = "tipo_minaccia_id")
    private VoceTassonomia tipoMinaccia;

    @ManyToOne
    @JoinColumn(name = "impatto_id")
    private VoceTassonomia impatto;

    @ManyToOne
    @JoinColumn(name = "severita_id")
    private VoceTassonomia severita;

    // notifica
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
}