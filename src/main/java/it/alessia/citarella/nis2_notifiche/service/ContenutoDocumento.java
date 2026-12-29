package it.alessia.citarella.nis2_notifiche.service;

import com.fasterxml.jackson.annotation.JsonInclude;
import it.alessia.citarella.nis2_notifiche.model.Incidente;
import it.alessia.citarella.nis2_notifiche.model.Riclassificazione;
import it.alessia.citarella.nis2_notifiche.model.Risposta;
import it.alessia.citarella.nis2_notifiche.model.TipoDocumento;
import it.alessia.citarella.nis2_notifiche.model.VoceTassonomia;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Contenuto strutturato di un documento trasmesso (pre-notifica, notifica, relazione finale).
 * Viene serializzato in JSON e congelato al momento della trasmissione.
 * I campi non previsti per l'adempimento restano null e non compaiono nel JSON.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record ContenutoDocumento(
        String tipoDocumento,
        int versione,
        LocalDateTime trasmessoIl,
        String soggetto,
        Long incidenteId,
        String servizio,
        Referente referente,
        LocalDateTime dataOraConoscenza,
        LocalDateTime dataOraInizio,
        String descrizioneSintetica,
        Risposta sospettoMalevolo,
        Risposta impattoTransfrontaliero,
        Significativita significativita,
        Classificazione classificazione,
        // notifica
        String descrizioneImpatto,
        String indicatoriCompromissione,
        // relazione finale
        String descrizioneDettagliata,
        String causaOriginaria,
        String misureAdottate,
        String misureInCorso,
        List<VariazioneClassificazione> riclassificazioni) {

    public record Referente(String nome, String email, String telefono) { }

    public record Significativita(List<String> regoleSoddisfatte,
                                  Integer minutiIndisponibilita,
                                  Integer utentiDegradati,
                                  Integer minutiDegrado,
                                  Boolean datiCompromessi,
                                  Integer utentiDatiCompromessi) { }

    public record Voce(String codice, String nome) {
        static Voce da(VoceTassonomia voce) {
            return voce == null ? null : new Voce(voce.getCodice(), voce.getNome());
        }
    }

    public record Classificazione(String tassonomia, Voce tipoMinaccia, Voce impatto, Voce severita) { }

    /** Una riclassificazione riportata nella relazione finale: prima, dopo, quando, perché, rispetto a quale notifica. */
    public record VariazioneClassificazione(int numero,
                                            LocalDateTime effettuataIl,
                                            String motivazione,
                                            Voce tipoMinacciaPrecedente,
                                            Voce impattoPrecedente,
                                            Voce severitaPrecedente,
                                            Voce tipoMinacciaNuovo,
                                            Voce impattoNuovo,
                                            Voce severitaNuova,
                                            Long notificaRiferimentoId,
                                            Integer notificaRiferimentoVersione,
                                            String notificaRiferimentoImpronta) {

        static VariazioneClassificazione da(Riclassificazione r) {
            return new VariazioneClassificazione(r.getNumero(), r.getEffettuataIl(), r.getMotivazione(),
                    Voce.da(r.getTipoMinacciaPrecedente()), Voce.da(r.getImpattoPrecedente()),
                    Voce.da(r.getSeveritaPrecedente()),
                    Voce.da(r.getTipoMinacciaNuovo()), Voce.da(r.getImpattoNuovo()),
                    Voce.da(r.getSeveritaNuova()),
                    r.getNotificaRiferimento().getId(), r.getNotificaRiferimento().getVersione(),
                    r.getNotificaRiferimento().getHashSha256());
        }
    }

    /** Costruisce il contenuto a partire dai dati attuali dell'incidente. */
    public static ContenutoDocumento da(Incidente i, TipoDocumento tipo, int versione,
                                        LocalDateTime trasmessoIl, String soggetto,
                                        List<String> regoleSoddisfatte, String tassonomia,
                                        List<Riclassificazione> riclassificazioni) {
        boolean conNotifica = tipo != TipoDocumento.PRE_NOTIFICA;
        boolean conRelazione = tipo == TipoDocumento.RELAZIONE_FINALE;

        return new ContenutoDocumento(
                tipo.name(),
                versione,
                trasmessoIl,
                soggetto,
                i.getId(),
                i.getServizio().getCodice() + " – " + i.getServizio().getNome(),
                new Referente(i.getReferenteNome(), i.getReferenteEmail(), i.getReferenteTelefono()),
                i.getDataOraConoscenza(),
                i.getDataOraInizio(),
                i.getDescrizioneSintetica(),
                i.getSospettoMalevolo(),
                i.getImpattoTransfrontaliero(),
                new Significativita(regoleSoddisfatte,
                        i.getMinutiIndisponibilita(), i.getUtentiDegradati(), i.getMinutiDegrado(),
                        i.getDatiCompromessi(), i.getUtentiDatiCompromessi()),
                new Classificazione(tassonomia,
                        Voce.da(i.getTipoMinaccia()), Voce.da(i.getImpatto()), Voce.da(i.getSeverita())),
                conNotifica ? i.getDescrizioneImpatto() : null,
                conNotifica ? i.getIndicatoriCompromissione() : null,
                conRelazione ? i.getDescrizioneDettagliata() : null,
                conRelazione ? i.getCausaOriginaria() : null,
                conRelazione ? i.getMisureAdottate() : null,
                conRelazione ? i.getMisureInCorso() : null,
                conRelazione && !riclassificazioni.isEmpty()
                        ? riclassificazioni.stream().map(VariazioneClassificazione::da).toList()
                        : null);
    }
}