package it.alessia.citarella.nis2_notifiche.model;

import it.alessia.citarella.nis2_notifiche.validazione.Campo;
import it.alessia.citarella.nis2_notifiche.validazione.ControlliNotifica;
import it.alessia.citarella.nis2_notifiche.validazione.ControlliPreNotifica;
import it.alessia.citarella.nis2_notifiche.validazione.ControlliRelazioneFinale;
import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

import static it.alessia.citarella.nis2_notifiche.model.TipoDocumento.*;

/**
 * Incidente con i dati di lavoro riusati dai tre adempimenti.
 * Le annotazioni dei gruppi Controlli* definiscono i campi obbligatori per adempimento;
 * @Campo indica etichetta e adempimento da cui il campo compare (usati per la matrice).
 */
@Entity
@Table(name = "incidente")
@Getter
@Setter
public class Incidente {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Campo(etichetta = "Servizio coinvolto", daFase = PRE_NOTIFICA)
    @NotNull(groups = ControlliPreNotifica.class)
    @ManyToOne(optional = false)
    @JoinColumn(name = "servizio_id")
    private Servizio servizio;

    @Enumerated(EnumType.STRING)
    private StatoIncidente stato;

    private Boolean significativo;
    private LocalDateTime creatoIl;

    // ----- referente -----
    @Campo(etichetta = "Referente – nome e cognome", daFase = PRE_NOTIFICA)
    @NotBlank(groups = ControlliPreNotifica.class)
    private String referenteNome;

    @Campo(etichetta = "Referente – e-mail", daFase = PRE_NOTIFICA)
    @NotBlank(groups = ControlliPreNotifica.class)
    @Email(groups = ControlliPreNotifica.class)
    private String referenteEmail;

    @Campo(etichetta = "Referente – telefono", daFase = PRE_NOTIFICA)
    @NotBlank(groups = ControlliPreNotifica.class)
    private String referenteTelefono;

    // ----- tempi -----
    @Campo(etichetta = "Data e ora di conoscenza", daFase = PRE_NOTIFICA)
    @NotNull(groups = ControlliPreNotifica.class)
    private LocalDateTime dataOraConoscenza;

    @Campo(etichetta = "Data e ora di inizio", daFase = PRE_NOTIFICA)
    @NotNull(groups = ControlliNotifica.class)
    private LocalDateTime dataOraInizio;

    // ----- descrizione iniziale -----
    @Campo(etichetta = "Descrizione sintetica", daFase = PRE_NOTIFICA)
    @NotBlank(groups = ControlliPreNotifica.class)
    private String descrizioneSintetica;

    @Campo(etichetta = "Sospetto atto illegittimo o malevolo", daFase = PRE_NOTIFICA)
    @NotNull(groups = ControlliPreNotifica.class)
    @Enumerated(EnumType.STRING)
    private Risposta sospettoMalevolo;

    @Campo(etichetta = "Possibile impatto transfrontaliero", daFase = PRE_NOTIFICA)
    @NotNull(groups = ControlliPreNotifica.class)
    @Enumerated(EnumType.STRING)
    private Risposta impattoTransfrontaliero;

    // ----- grandezze per le regole R1-R3 (facoltative: la significatività è verificata dalle regole) -----
    @Campo(etichetta = "Minuti di indisponibilità", daFase = PRE_NOTIFICA)
    private Integer minutiIndisponibilita;

    @Campo(etichetta = "Utenti con servizio degradato", daFase = PRE_NOTIFICA)
    private Integer utentiDegradati;

    @Campo(etichetta = "Minuti di degrado", daFase = PRE_NOTIFICA)
    private Integer minutiDegrado;

    @Campo(etichetta = "Dati compromessi", daFase = PRE_NOTIFICA)
    private Boolean datiCompromessi;

    @Campo(etichetta = "Utenti con dati compromessi", daFase = PRE_NOTIFICA)
    private Integer utentiDatiCompromessi;

    // ----- classificazione (TC-ACN) -----
    @Campo(etichetta = "Classificazione – tipo di minaccia", daFase = PRE_NOTIFICA)
    @NotNull(groups = ControlliNotifica.class)
    @ManyToOne
    @JoinColumn(name = "tipo_minaccia_id")
    private VoceTassonomia tipoMinaccia;

    @Campo(etichetta = "Classificazione – impatto", daFase = PRE_NOTIFICA)
    @NotNull(groups = ControlliNotifica.class)
    @ManyToOne
    @JoinColumn(name = "impatto_id")
    private VoceTassonomia impatto;

    @Campo(etichetta = "Classificazione – severità", daFase = PRE_NOTIFICA)
    @NotNull(groups = ControlliNotifica.class)
    @ManyToOne
    @JoinColumn(name = "severita_id")
    private VoceTassonomia severita;

    // ----- notifica -----
    @Campo(etichetta = "Descrizione dell'impatto", daFase = NOTIFICA)
    @NotBlank(groups = ControlliNotifica.class)
    private String descrizioneImpatto;

    @Campo(etichetta = "Indicatori di compromissione", daFase = NOTIFICA)
    private String indicatoriCompromissione;

    // ----- relazione finale -----
    @Campo(etichetta = "Descrizione dettagliata", daFase = RELAZIONE_FINALE)
    @NotBlank(groups = ControlliRelazioneFinale.class)
    private String descrizioneDettagliata;

    @Campo(etichetta = "Causa originaria (root cause)", daFase = RELAZIONE_FINALE)
    @NotBlank(groups = ControlliRelazioneFinale.class)
    private String causaOriginaria;

    @Campo(etichetta = "Misure di attenuazione adottate", daFase = RELAZIONE_FINALE)
    @NotBlank(groups = ControlliRelazioneFinale.class)
    private String misureAdottate;

    @Campo(etichetta = "Misure di attenuazione in corso", daFase = RELAZIONE_FINALE)
    @NotBlank(groups = ControlliRelazioneFinale.class)
    private String misureInCorso;

    @PrePersist
    void allaCreazione() {
        creatoIl = LocalDateTime.now();
        if (stato == null) {
            stato = StatoIncidente.REGISTRATO;
        }
    }
}