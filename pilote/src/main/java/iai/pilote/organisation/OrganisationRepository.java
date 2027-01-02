package iai.pilote.organisation;

import org.springframework.data.jpa.repository.JpaRepository;

public interface OrganisationRepository
        extends JpaRepository<Organisation, Long> {

    boolean existsByNom(String nom);
}