package it.alessia.citarella.nis2_notifiche.repository;

import it.alessia.citarella.nis2_notifiche.model.Servizio;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface ServizioRepository extends JpaRepository<Servizio, Long> {

    Optional<Servizio> findByCodice(String codice);
}