CREATE TABLE collaborateur (
    id_utilisateur BIGINT PRIMARY KEY,
    matricule VARCHAR(30) NOT NULL UNIQUE,
    poste VARCHAR(100),
    capacite_hebdo DECIMAL(5,2) NOT NULL DEFAULT 40.00,
    CONSTRAINT fk_collaborateur_utilisateur FOREIGN KEY (id_utilisateur) REFERENCES utilisateur(id_utilisateur),
    CONSTRAINT chk_capacite_hebdo CHECK (capacite_hebdo > 0)
);
