package it.alessia.citarella.nis2_notifiche.service;

import com.lowagie.text.*;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import it.alessia.citarella.nis2_notifiche.model.Documento;
import it.alessia.citarella.nis2_notifiche.model.Risposta;
import it.alessia.citarella.nis2_notifiche.model.TipoDocumento;
import org.springframework.stereotype.Service;
import tools.jackson.databind.ObjectMapper;

import java.awt.Color;
import java.io.ByteArrayOutputStream;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * Genera la versione stampabile (PDF) di un documento trasmesso.
 * Il PDF è costruito a partire dal JSON congelato, quindi coincide sempre con il documento strutturato.
 */
@Service
public class PdfService {

    private static final DateTimeFormatter FORMATO = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private static final Color BLU = new Color(31, 58, 95);
    private static final Font TITOLO = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 16, BLU);
    private static final Font SOTTOTITOLO = FontFactory.getFont(FontFactory.HELVETICA, 10, Color.DARK_GRAY);
    private static final Font SEZIONE = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12, BLU);
    private static final Font ETICHETTA = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 9);
    private static final Font TESTO = FontFactory.getFont(FontFactory.HELVETICA, 9);
    private static final Font NOTA = FontFactory.getFont(FontFactory.HELVETICA_OBLIQUE, 8, Color.GRAY);
    private static final Font IMPRONTA = FontFactory.getFont(FontFactory.COURIER, 8);

    private final ObjectMapper json;

    public PdfService(ObjectMapper json) {
        this.json = json;
    }

    /**
     * Restituisce il PDF del documento come sequenza di byte.
     */
    public byte[] genera(Documento documento) {
        ContenutoDocumento c = json.readValue(documento.getContenutoJson(), ContenutoDocumento.class);
        TipoDocumento tipo = documento.getTipo();

        ByteArrayOutputStream out = new ByteArrayOutputStream();
        Document pdf = new Document(PageSize.A4, 50, 50, 50, 50);
        try {
            PdfWriter.getInstance(pdf, out);
            pdf.addTitle(titolo(tipo) + " – incidente " + c.incidenteId());
            pdf.addAuthor(c.soggetto());
            pdf.open();

            // intestazione
            pdf.add(new Paragraph(titolo(tipo), TITOLO));
            pdf.add(new Paragraph(riferimentoNormativo(tipo), SOTTOTITOLO));
            pdf.add(new Paragraph("Destinatario: CSIRT Italia – trasmissione simulata (ambiente dimostrativo)", SOTTOTITOLO));

            // sezioni comuni a tutti gli adempimenti
            pdf.add(sezione("Documento"));
            pdf.add(tabella(
                    "Soggetto", c.soggetto(),
                    "Incidente n.", testo(c.incidenteId()),
                    "Versione", testo(c.versione()),
                    "Trasmesso il", testo(c.trasmessoIl())));

            pdf.add(sezione("Dati dell'incidente"));
            pdf.add(tabella(
                    "Servizio coinvolto", c.servizio(),
                    "Data e ora di conoscenza", testo(c.dataOraConoscenza()),
                    "Data e ora di inizio", testo(c.dataOraInizio()),
                    "Descrizione sintetica", testo(c.descrizioneSintetica()),
                    "Sospetto atto illegittimo o malevolo", testo(c.sospettoMalevolo()),
                    "Possibile impatto transfrontaliero", testo(c.impattoTransfrontaliero())));

            pdf.add(sezione("Referente"));
            pdf.add(tabella(
                    "Nome e cognome", testo(c.referente().nome()),
                    "E-mail", testo(c.referente().email()),
                    "Telefono", testo(c.referente().telefono())));

            ContenutoDocumento.Significativita s = c.significativita();
            pdf.add(sezione("Significatività dell'incidente"));
            pdf.add(tabella(
                    "Regole soddisfatte", String.join(", ", s.regoleSoddisfatte()),
                    "Minuti di indisponibilità", testo(s.minutiIndisponibilita()),
                    "Utenti con servizio degradato", testo(s.utentiDegradati()),
                    "Minuti di degrado", testo(s.minutiDegrado()),
                    "Dati compromessi", testo(s.datiCompromessi()),
                    "Utenti con dati compromessi", testo(s.utentiDatiCompromessi())));

            ContenutoDocumento.Classificazione cl = c.classificazione();
            pdf.add(sezione("Classificazione (" + cl.tassonomia() + ")"));
            pdf.add(tabella(
                    "Tipo di minaccia", voce(cl.tipoMinaccia()),
                    "Impatto", voce(cl.impatto()),
                    "Severità", voce(cl.severita())));

            // sezioni specifiche
            if (tipo != TipoDocumento.PRE_NOTIFICA) {
                pdf.add(sezione("Notifica – valutazione iniziale"));
                pdf.add(tabella(
                        "Descrizione dell'impatto", testo(c.descrizioneImpatto()),
                        "Indicatori di compromissione", testo(c.indicatoriCompromissione())));
            }
            if (tipo == TipoDocumento.RELAZIONE_FINALE) {
                pdf.add(sezione("Relazione finale"));
                pdf.add(tabella(
                        "Descrizione dettagliata", testo(c.descrizioneDettagliata()),
                        "Causa originaria (root cause)", testo(c.causaOriginaria()),
                        "Misure di attenuazione adottate", testo(c.misureAdottate()),
                        "Misure di attenuazione in corso", testo(c.misureInCorso())));
            }
            // riclassificazioni (solo relazione finale)
            if (c.riclassificazioni() != null) {
                for (ContenutoDocumento.VariazioneClassificazione v : c.riclassificazioni()) {
                    pdf.add(sezione("Riclassificazione n. " + v.numero()));
                    pdf.add(tabella(
                            "Effettuata il", testo(v.effettuataIl()),
                            "Motivazione", testo(v.motivazione()),
                            "Tipo di minaccia", "da " + voce(v.tipoMinacciaPrecedente()) + " a " + voce(v.tipoMinacciaNuovo()),
                            "Impatto", "da " + voce(v.impattoPrecedente()) + " a " + voce(v.impattoNuovo()),
                            "Severità", "da " + voce(v.severitaPrecedente()) + " a " + voce(v.severitaNuova()),
                            "Notifica di riferimento", "documento n. " + v.notificaRiferimentoId()
                                    + ", versione " + v.notificaRiferimentoVersione()
                                    + ", impronta " + v.notificaRiferimentoImpronta().substring(0, 16) + "…"));
                }
            }

            // integrità
            pdf.add(sezione("Integrità"));
            pdf.add(new Paragraph("Impronta SHA-256 del documento strutturato (JSON) trasmesso:", TESTO));
            pdf.add(new Paragraph(documento.getHashSha256(), IMPRONTA));
            pdf.add(new Paragraph("Questo PDF è la versione stampabile del documento JSON registrato dal sistema. "
                    + "Per verificarne l'integrità si confronta l'impronta riportata con quella del documento strutturato.", NOTA));

            pdf.close();
        } catch (Exception e) {
            throw new IllegalStateException("Errore nella generazione del PDF", e);
        }
        return out.toByteArray();
    }

    // ----- pezzi del documento -----

    private static String titolo(TipoDocumento tipo) {
        return switch (tipo) {
            case PRE_NOTIFICA -> "Pre-notifica di incidente significativo";
            case NOTIFICA -> "Notifica di incidente significativo";
            case RELAZIONE_FINALE -> "Relazione finale sull'incidente significativo";
        };
    }

    private static String riferimentoNormativo(TipoDocumento tipo) {
        return switch (tipo) {
            case PRE_NOTIFICA -> "D.Lgs. 138/2024, art. 25, comma 5, lettera a)";
            case NOTIFICA -> "D.Lgs. 138/2024, art. 25, comma 5, lettera b)";
            case RELAZIONE_FINALE -> "D.Lgs. 138/2024, art. 25, comma 5, lettera d)";
        };
    }

    private static Paragraph sezione(String titolo) {
        Paragraph p = new Paragraph(titolo, SEZIONE);
        p.setSpacingBefore(14);
        p.setSpacingAfter(4);
        return p;
    }

    /**
     * Tabella a due colonne a partire da coppie etichetta/valore.
     */
    private static PdfPTable tabella(String... coppie) {
        PdfPTable t = new PdfPTable(new float[]{35, 65});
        t.setWidthPercentage(100);
        for (int i = 0; i < coppie.length; i += 2) {
            t.addCell(cella(coppie[i], ETICHETTA));
            t.addCell(cella(coppie[i + 1], TESTO));
        }
        return t;
    }

    private static PdfPCell cella(String testo, Font font) {
        PdfPCell cella = new PdfPCell(new Phrase(testo, font));
        cella.setPadding(4);
        cella.setBorderColor(new Color(228, 231, 235));
        return cella;
    }

    // ----- conversione dei valori in testo -----

    private static String testo(Object valore) {
        if (valore == null) {
            return "—";
        }
        if (valore instanceof LocalDateTime data) {
            return data.format(FORMATO);
        }
        if (valore instanceof Risposta risposta) {
            return risposta.getEtichetta();
        }
        if (valore instanceof Boolean b) {
            return b ? "Sì" : "No";
        }
        return valore.toString();
    }

    private static String voce(ContenutoDocumento.Voce voce) {
        return voce == null ? "—" : voce.nome() + " (" + voce.codice() + ")";
    }
}