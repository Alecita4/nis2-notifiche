package it.alessia.citarella.nis2_notifiche.service;

import it.alessia.citarella.nis2_notifiche.model.*;
import it.alessia.citarella.nis2_notifiche.repository.DocumentoRepository;
import it.alessia.citarella.nis2_notifiche.repository.RiclassificazioneRepository;
import it.alessia.citarella.nis2_notifiche.validazione.ValidatoreAdempimenti;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.ObjectMapper;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDateTime;
import java.util.HexFormat;
import java.util.List;
import java.util.Optional;

/** Trasmissione (simulata) degli adempimenti: ordine, copia congelata in JSON e impronta SHA-256. */
@Service
public class TrasmissioneService {
    private final IncidenteService incidenti;
    private final ValutatoreSignificativita valutatore;
    private final TassonomiaService tassonomia;
    private final DocumentoRepository documentiRepo;
    private final ObjectMapper json;
    private final ValidatoreAdempimenti validatoreAdempimenti;
    private final RiclassificazioneRepository riclassificazioniRepo;

    @Value("${organizzazione.nome}")
    private String organizzazione;

    public TrasmissioneService(IncidenteService incidenti, ValutatoreSignificativita valutatore,
                               TassonomiaService tassonomia, DocumentoRepository documentiRepo,
                               ObjectMapper json, ValidatoreAdempimenti validatoreAdempimenti,RiclassificazioneRepository riclassificazioniRepo) {
        this.incidenti = incidenti;
        this.valutatore = valutatore;
        this.tassonomia = tassonomia;
        this.documentiRepo = documentiRepo;
        this.json = json;
        this.validatoreAdempimenti = validatoreAdempimenti;
        this.riclassificazioniRepo = riclassificazioniRepo;
    }

    /** Trasmette un adempimento: dopo questa operazione il documento non cambia più. */
    @Transactional
    public Documento trasmetti(Long incidenteId, TipoDocumento tipo) {
        Incidente incidente = incidenti.trova(incidenteId);
        if (valutatore.valuta(incidente).regoleAttivate().isEmpty()) {
            throw new IllegalStateException(
                    "L'incidente non è significativo: non sono previsti adempimenti verso il CSIRT");
        }
        verificaOrdine(incidente, tipo);
        validatoreAdempimenti.verifica(incidente, tipo);

        LocalDateTime adesso = LocalDateTime.now().withNano(0);
        int versione = (int) documentiRepo.countByIncidenteIdAndTipo(incidenteId, tipo) + 1;
        TassonomiaVersione tc = tassonomia.versioneAttiva();

        ContenutoDocumento contenuto = ContenutoDocumento.da(incidente, tipo, versione, adesso, organizzazione,
                valutatore.valuta(incidente).regoleAttivate(), tc.getNome() + " " + tc.getVersione(),
                riclassificazioniRepo.findByIncidenteIdOrderByNumeroAsc(incidenteId));
        String testoJson = json.writeValueAsString(contenuto);

        Documento documento = new Documento();
        documento.setIncidente(incidente);
        documento.setTipo(tipo);
        documento.setStato(StatoDocumento.TRASMESSO);
        documento.setVersione(versione);
        documento.setTrasmessoIl(adesso);
        documento.setContenutoJson(testoJson);
        documento.setHashSha256(sha256(testoJson));
        documentiRepo.save(documento);

        if (tipo == TipoDocumento.RELAZIONE_FINALE) {
            incidente.setStato(StatoIncidente.CHIUSO);
        }
        return documento;
    }

    // ----- lettura -----

    @Transactional(readOnly = true)
    public Optional<Documento> trasmesso(Long incidenteId, TipoDocumento tipo) {
        return documentiRepo.findFirstByIncidenteIdAndTipoAndStatoOrderByTrasmessoIlAsc(
                incidenteId, tipo, StatoDocumento.TRASMESSO);
    }

    @Transactional(readOnly = true)
    public List<Documento> documenti(Long incidenteId) {
        return documentiRepo.findByIncidenteIdOrderByIdAsc(incidenteId);
    }

    @Transactional(readOnly = true)
    public Documento documento(Long id) {
        return documentiRepo.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Documento non trovato: " + id));
    }

    /** Ricalcola l'impronta: se non coincide con quella salvata, il contenuto è stato alterato. */
    public boolean verificaIntegrita(Documento documento) {
        return sha256(documento.getContenutoJson()).equals(documento.getHashSha256());
    }

    // ----- regole -----

    private void verificaOrdine(Incidente incidente, TipoDocumento tipo) {
        if (!incidenti.flussoAttivo(incidente)) {
            throw new IllegalStateException("L'incidente non è significativo: nessun adempimento da trasmettere");
        }
        if (trasmesso(incidente.getId(), tipo).isPresent()) {
            throw new IllegalStateException("Il documento \"" + tipo.getEtichetta() + "\" è già stato trasmesso");
        }
        TipoDocumento precedente = switch (tipo) {
            case PRE_NOTIFICA -> null;
            case NOTIFICA -> TipoDocumento.PRE_NOTIFICA;
            case RELAZIONE_FINALE -> TipoDocumento.NOTIFICA;
        };
        if (precedente != null && trasmesso(incidente.getId(), precedente).isEmpty()) {
            throw new IllegalStateException("Prima di trasmettere \"" + tipo.getEtichetta()
                    + "\" occorre trasmettere \"" + precedente.getEtichetta() + "\"");
        }
    }

    static String sha256(String testo) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            return HexFormat.of().formatHex(digest.digest(testo.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 non disponibile", e);
        }
    }
}