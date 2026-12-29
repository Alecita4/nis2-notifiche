package it.alessia.citarella.nis2_notifiche.service;

import it.alessia.citarella.nis2_notifiche.model.LivelloTassonomia;
import it.alessia.citarella.nis2_notifiche.model.TassonomiaVersione;
import it.alessia.citarella.nis2_notifiche.model.VoceTassonomia;
import it.alessia.citarella.nis2_notifiche.repository.TassonomiaVersioneRepository;
import it.alessia.citarella.nis2_notifiche.repository.VoceTassonomiaRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Fornisce le voci di tassonomia ammesse e verifica che una classificazione sia valida (RF-06).
 */
@Service
@Transactional(readOnly = true)
public class TassonomiaService {

    private final TassonomiaVersioneRepository versioniRepo;
    private final VoceTassonomiaRepository vociRepo;

    @Value("${tassonomia.prefisso.tipo-minaccia}")
    private String prefissoTipoMinaccia;
    @Value("${tassonomia.prefisso.impatto}")
    private String prefissoImpatto;
    @Value("${tassonomia.prefisso.severita}")
    private String prefissoSeverita;

    public TassonomiaService(TassonomiaVersioneRepository versioniRepo,
                             VoceTassonomiaRepository vociRepo) {
        this.versioniRepo = versioniRepo;
        this.vociRepo = vociRepo;
    }

    public TassonomiaVersione versioneAttiva() {
        List<TassonomiaVersione> attive = versioniRepo.findByAttivaTrue();
        if (attive.size() != 1) {
            throw new IllegalStateException("Deve esserci una sola tassonomia attiva, trovate: " + attive.size());
        }
        return attive.get(0);
    }

    // ----- voci da mostrare nei menu -----

    public List<VoceTassonomia> valoriTipoMinaccia() {
        return valori(prefissoTipoMinaccia);
    }

    public List<VoceTassonomia> valoriImpatto() {
        return valori(prefissoImpatto);
    }

    public List<VoceTassonomia> valoriSeverita() {
        return valori(prefissoSeverita);
    }

    private List<VoceTassonomia> valori(String prefisso) {
        return vociRepo.findByVersioneIdAndLivelloAndCodiceStartingWithOrderByCodice(
                versioneAttiva().getId(), LivelloTassonomia.VALORE, prefisso);
    }

    // ----- controllo delle scelte -----

    public VoceTassonomia tipoMinaccia(Long id) {
        return verifica(id, prefissoTipoMinaccia, "tipo di minaccia");
    }

    public VoceTassonomia impatto(Long id) {
        return verifica(id, prefissoImpatto, "impatto");
    }

    public VoceTassonomia severita(Long id) {
        return verifica(id, prefissoSeverita, "severità");
    }

    /**
     * Accetta solo un VALORE della tassonomia attiva appartenente alla parte prevista; null = non scelto.
     */
    private VoceTassonomia verifica(Long id, String prefisso, String campo) {
        if (id == null) {
            return null;
        }
        VoceTassonomia voce = vociRepo.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Voce di tassonomia inesistente: " + id));
        boolean ammessa = voce.getVersione().getId().equals(versioneAttiva().getId())
                && voce.getLivello() == LivelloTassonomia.VALORE
                && voce.getCodice().startsWith(prefisso);
        if (!ammessa) {
            throw new IllegalArgumentException("La voce " + voce.getCodice() + " non è ammessa come " + campo);
        }
        return voce;
    }

    /**
     * Valori di Threat Type raggruppati per predicato (es. "Malicious Code"), per i menu a sezioni.
     */
    public Map<String, List<VoceTassonomia>> valoriTipoMinacciaPerPredicato() {
        return valoriTipoMinaccia().stream().collect(Collectors.groupingBy(
                v -> v.getPadre().getNome(),
                LinkedHashMap::new,
                Collectors.toList()));
    }
}