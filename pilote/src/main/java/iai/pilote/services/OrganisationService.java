package iai.pilote.services;

import java.time.Clock;
import java.time.LocalDateTime;

import iai.pilote.exceptions.OrganisationExistanteException;
import iai.pilote.exceptions.OrganisationIntrouvableException;
import iai.pilote.models.Organisation;
import iai.pilote.repositories.OrganisationRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OrganisationService {

    private final OrganisationRepository organisationRepository;
    private final Clock clock;

    public OrganisationService(
            OrganisationRepository organisationRepository,
            Clock clock) {
        this.organisationRepository = organisationRepository;
        this.clock = clock;
    }

    @Transactional
    public Organisation creerOrganisation(
            String nom,
            String emailContact,
            String telephone,
            String adresse) {

        if (organisationRepository.existsByNom(nom)) {
            throw new OrganisationExistanteException(nom);
        }

        Organisation organisation = new Organisation();
        organisation.setNom(nom);
        organisation.setEmailContact(emailContact);
        organisation.setTelephone(telephone);
        organisation.setAdresse(adresse);
        organisation.setActif(true);
        organisation.setDateCreation(LocalDateTime.now(clock));

        return organisationRepository.save(organisation);
    }

    @Transactional(readOnly = true)
    public Organisation lireOrganisation(Long idOrganisation) {
        return organisationRepository.findById(idOrganisation)
                .orElseThrow(
                        () -> new OrganisationIntrouvableException(idOrganisation));
    }

    @Transactional(readOnly = true)
    public Organisation lireOrganisation(
            Long idOrganisation,
            Long organisationAutoriseeId) {

        if (idOrganisation == null
                || organisationAutoriseeId == null
                || !idOrganisation.equals(organisationAutoriseeId)) {
            throw new OrganisationIntrouvableException(idOrganisation);
        }

        return lireOrganisation(idOrganisation);
    }
    @Transactional(readOnly = true)
    public java.util.List<Organisation> listerOrganisations() {
        return organisationRepository.findAll();
    }

}