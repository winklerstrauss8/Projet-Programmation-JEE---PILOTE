package iai.pilote.moduletire;

import org.springframework.data.jpa.repository.JpaRepository;

public interface NotificationRepository extends JpaRepository<Notification, Long> {

    boolean existsByDestinataireIdAndCleRappel(
            Long destinataireId,
            String cleRappel);
}