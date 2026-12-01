package it.alessia.citarella.nis2_notifiche.repository;

import it.alessia.citarella.nis2_notifiche.model.Incidente;
import org.springframework.data.jpa.repository.JpaRepository;

public interface IncidenteRepository extends JpaRepository<Incidente, Long> {
}