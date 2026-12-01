package it.alessia.citarella.nis2_notifiche.repository;

import it.alessia.citarella.nis2_notifiche.model.RegolaSignificativita;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface RegolaSignificativitaRepository extends JpaRepository<RegolaSignificativita, Long> {

    List<RegolaSignificativita> findByAttivaTrueOrderByCodice();
}