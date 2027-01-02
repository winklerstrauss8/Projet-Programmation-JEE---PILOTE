package iai.pilote.repositories;

import iai.pilote.repositories.NotificationRepository;

import iai.pilote.models.Notification;

import org.springframework.data.jpa.repository.JpaRepository;

public interface NotificationRepository extends JpaRepository<Notification, Long> {

    boolean existsByDestinataireIdAndCleRappel(
            Long destinataireId,
            String cleRappel);
}