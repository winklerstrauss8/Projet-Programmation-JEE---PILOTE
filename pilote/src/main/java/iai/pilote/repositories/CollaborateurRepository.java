package iai.pilote.repositories;

import iai.pilote.models.Collaborateur;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CollaborateurRepository extends JpaRepository<Collaborateur, Long> {
    Optional<Collaborateur> findByMatricule(String matricule);
    boolean existsByMatricule(String matricule);
}
