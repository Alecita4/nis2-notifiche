package it.alessia.citarella.nis2_notifiche.repository;

import it.alessia.citarella.nis2_notifiche.model.Riclassificazione;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RiclassificazioneRepository extends JpaRepository<Riclassificazione, Long> {

    List<Riclassificazione> findByIncidenteIdOrderByNumeroAsc(Long incidenteId);

    long countByIncidenteId(Long incidenteId);
}