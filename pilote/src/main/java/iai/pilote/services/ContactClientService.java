package iai.pilote.services;

import iai.pilote.repositories.ContactClientRepository;

import iai.pilote.repositories.OrganisationRepository;

import iai.pilote.services.ContactClientService;

import iai.pilote.exceptions.ContactClientIntrouvableException;

import iai.pilote.exceptions.OrganisationIntrouvableException;

import iai.pilote.exceptions.ContactClientExistantException;

import iai.pilote.models.ContactClient;

import java.time.Clock;
import java.time.LocalDateTime;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ContactClientService {

    private final ContactClientRepository contactClientRepository;
    private final OrganisationRepository organisationRepository;
    private final Clock clock;

    public ContactClientService(
            ContactClientRepository contactClientRepository,
            OrganisationRepository organisationRepository,
            Clock clock) {
        this.contactClientRepository = contactClientRepository;
        this.organisationRepository = organisationRepository;
        this.clock = clock;
    }

    @Transactional
    public ContactClient creerContactClient(
            Long organisationId,
            String nom,
            String prenom,
            String email,
            String telephone,
            String fonction) {

        if (!organisationRepository.existsById(organisationId)) {
            throw new OrganisationIntrouvableException(organisationId);
        }

        if (contactClientRepository.existsByEmail(email)) {
            throw new ContactClientExistantException(email);
        }

        ContactClient contactClient = new ContactClient();
        contactClient.setOrganisationId(organisationId);
        contactClient.setNom(nom);
        contactClient.setPrenom(prenom);
        contactClient.setEmail(email);
        contactClient.setTelephone(telephone);
        contactClient.setFonction(fonction);
        contactClient.setActif(true);
        contactClient.setDateCreation(LocalDateTime.now(clock));

        return contactClientRepository.save(contactClient);
    }

    @Transactional(readOnly = true)
    public ContactClient lireContactClient(Long idContactClient) {
        return contactClientRepository.findById(idContactClient)
                .orElseThrow(() -> new ContactClientIntrouvableException(idContactClient));
    }
}