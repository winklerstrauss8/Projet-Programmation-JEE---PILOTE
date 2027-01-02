package iai.pilote.services;

import iai.pilote.services.UtilisateurDetailsService;

import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import iai.pilote.models.Utilisateur;
import iai.pilote.repositories.UtilisateurRepository;

@Service
public class UtilisateurDetailsService implements UserDetailsService {

    private final UtilisateurRepository utilisateurRepository;

    public UtilisateurDetailsService(
            UtilisateurRepository utilisateurRepository) {
        this.utilisateurRepository = utilisateurRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String username)
            throws UsernameNotFoundException {

        Utilisateur utilisateur = utilisateurRepository
                .findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException(
                        "Utilisateur introuvable : " + username));

        return User.withUsername(utilisateur.getUsername())
                .password(utilisateur.getMotDePasseHash())
                .roles(utilisateur.getRoleGlobal().name())
                .disabled(!utilisateur.isActif())
                .build();
    }
}