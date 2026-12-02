package it.alessia.citarella.nis2_notifiche.repository;

import it.alessia.citarella.nis2_notifiche.model.LivelloTassonomia;
import it.alessia.citarella.nis2_notifiche.model.VoceTassonomia;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface VoceTassonomiaRepository extends JpaRepository<VoceTassonomia, Long> {

    long countByVersioneIdAndLivello(Long versioneId, LivelloTassonomia livello);

    List<VoceTassonomia> findByVersioneIdAndLivelloOrderByCodice(Long versioneId, LivelloTassonomia livello);
    List<VoceTassonomia> findByVersioneIdAndLivelloAndCodiceStartingWithOrderByCodice(
            Long versioneId, LivelloTassonomia livello, String prefisso);

    Optional<VoceTassonomia> findByVersioneIdAndCodice(Long versioneId, String codice);
}