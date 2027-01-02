ALTER TABLE utilisateur
    ADD COLUMN id_organisation BIGINT NULL,
    ADD CONSTRAINT fk_utilisateur_organisation
        FOREIGN KEY (id_organisation)
        REFERENCES organisation (id_organisation)
        ON DELETE RESTRICT;

CREATE INDEX idx_utilisateur_organisation
    ON utilisateur (id_organisation);