package iai.pilote.repositories;

import iai.pilote.repositories.OrganisationRepository;

import iai.pilote.models.Organisation;

import org.springframework.data.jpa.repository.JpaRepository;

public interface OrganisationRepository
        extends JpaRepository<Organisation, Long> {

    boolean existsByNom(String nom);
}