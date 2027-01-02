package iai.pilote.repositories;

import iai.pilote.repositories.ContactClientRepository;

import iai.pilote.models.ContactClient;

import org.springframework.data.jpa.repository.JpaRepository;

public interface ContactClientRepository
        extends JpaRepository<ContactClient, Long> {

    boolean existsByEmail(String email);
}