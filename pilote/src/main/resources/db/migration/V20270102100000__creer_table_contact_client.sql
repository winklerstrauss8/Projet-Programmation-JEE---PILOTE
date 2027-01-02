CREATE TABLE contact_client (
    id_contact_client BIGINT NOT NULL AUTO_INCREMENT,
    id_organisation BIGINT NOT NULL,
    nom VARCHAR(100) NOT NULL,
    prenom VARCHAR(100) NOT NULL,
    email VARCHAR(180) NOT NULL,
    telephone VARCHAR(30) NULL,
    fonction VARCHAR(100) NULL,
    actif BOOLEAN NOT NULL DEFAULT TRUE,
    date_creation DATETIME(6) NOT NULL,
    CONSTRAINT pk_contact_client PRIMARY KEY (id_contact_client),
    CONSTRAINT uk_contact_client_email UNIQUE (email),
    CONSTRAINT fk_contact_client_organisation
        FOREIGN KEY (id_organisation)
        REFERENCES organisation (id_organisation)
        ON DELETE RESTRICT,
    INDEX idx_contact_client_organisation (id_organisation)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;