package iai.pilote.organisation;

import org.springframework.data.jpa.repository.JpaRepository;

public interface ContactClientRepository
        extends JpaRepository<ContactClient, Long> {

    boolean existsByEmail(String email);
}