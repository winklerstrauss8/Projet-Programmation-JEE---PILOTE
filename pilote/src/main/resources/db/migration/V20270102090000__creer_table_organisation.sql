CREATE TABLE organisation (
    id_organisation BIGINT NOT NULL AUTO_INCREMENT,
    nom VARCHAR(150) NOT NULL,
    email_contact VARCHAR(180) NULL,
    telephone VARCHAR(30) NULL,
    adresse VARCHAR(255) NULL,
    actif BOOLEAN NOT NULL DEFAULT TRUE,
    date_creation DATETIME(6) NOT NULL,
    CONSTRAINT pk_organisation PRIMARY KEY (id_organisation),
    CONSTRAINT uk_organisation_nom UNIQUE (nom)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;