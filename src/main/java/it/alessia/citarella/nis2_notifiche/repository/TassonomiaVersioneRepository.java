package it.alessia.citarella.nis2_notifiche.repository;

import it.alessia.citarella.nis2_notifiche.model.TassonomiaVersione;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface TassonomiaVersioneRepository extends JpaRepository<TassonomiaVersione, Long> {

    Optional<TassonomiaVersione> findByNomeAndVersione(String nome, String versione);

    List<TassonomiaVersione> findByAttivaTrue();
}