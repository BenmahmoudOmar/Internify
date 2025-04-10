package tn.esprit.reclamationservice.Repository;

import tn.esprit.reclamationservice.Entities.Reclamation;
import org.springframework.data.jpa.repository.JpaRepository;
import tn.esprit.reclamationservice.Entities.Status;

import java.util.List;

public interface ReclamationRepository extends JpaRepository<Reclamation, Long> {

    List<Reclamation> findByUserId(Long userId);

    long countByStatus(Status status);


}
