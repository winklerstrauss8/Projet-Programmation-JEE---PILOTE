package iai.pilote.repositories;

import java.util.List;
import java.util.Optional;

import iai.pilote.models.ContactClient;

import org.springframework.data.jpa.repository.JpaRepository;

public interface ContactClientRepository
        extends JpaRepository<ContactClient, Long> {

    boolean existsByEmail(String email);

    List<ContactClient> findByOrganisationId(Long organisationId);

    Optional<ContactClient> findByIdContactClientAndOrganisationId(
            Long idContactClient,
            Long organisationId);
}