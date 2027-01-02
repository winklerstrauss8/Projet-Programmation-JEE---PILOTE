CREATE TABLE notification (
    id_notification BIGINT NOT NULL AUTO_INCREMENT,
    id_destinataire BIGINT NOT NULL,
    type VARCHAR(40) NOT NULL,
    titre VARCHAR(150) NOT NULL,
    message TEXT NOT NULL,
    statut_lecture VARCHAR(20) NOT NULL,
    date_creation DATETIME(6) NOT NULL,
    date_lecture DATETIME(6) NULL,
    statut_envoi VARCHAR(20) NOT NULL,
    nb_tentatives INT NOT NULL DEFAULT 0,
    cle_rappel VARCHAR(150) NULL,
    CONSTRAINT pk_notification PRIMARY KEY (id_notification),
    CONSTRAINT uk_notification_cle_rappel UNIQUE (cle_rappel),
    CONSTRAINT fk_notification_utilisateur
        FOREIGN KEY (id_destinataire)
        REFERENCES utilisateur (id_utilisateur)
        ON DELETE RESTRICT,
    INDEX idx_notification_destinataire_lecture (id_destinataire, statut_lecture),
    INDEX idx_notification_statut_envoi (statut_envoi)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;
