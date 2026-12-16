package it.alessia.citarella.nis2_notifiche.repository;

import it.alessia.citarella.nis2_notifiche.model.Documento;
import it.alessia.citarella.nis2_notifiche.model.StatoDocumento;
import it.alessia.citarella.nis2_notifiche.model.TipoDocumento;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface DocumentoRepository extends JpaRepository<Documento, Long> {
    Optional<Documento> findFirstByIncidenteIdAndTipoAndStatoOrderByTrasmessoIlAsc(
            Long incidenteId, TipoDocumento tipo, StatoDocumento stato);

    boolean existsByIncidenteIdAndStato(Long incidenteId, StatoDocumento stato);

    List<Documento> findByIncidenteIdOrderByIdAsc(Long incidenteId);

    Optional<Documento> findTopByIncidenteIdAndTipoOrderByVersioneDesc(Long incidenteId, TipoDocumento tipo);
    long countByIncidenteIdAndTipo(Long incidenteId, TipoDocumento tipo);
}