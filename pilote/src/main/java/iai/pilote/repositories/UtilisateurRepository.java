package iai.pilote.repositories;

import iai.pilote.models.Utilisateur;

import iai.pilote.repositories.UtilisateurRepository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

public interface UtilisateurRepository
        extends JpaRepository<Utilisateur, Long> {

    Optional<Utilisateur> findByUsername(String username);

    boolean existsByUsername(String username);

    boolean existsByEmail(String email);
}