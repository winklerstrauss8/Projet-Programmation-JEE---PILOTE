CREATE TABLE journal_audit (
    id_entree BIGINT AUTO_INCREMENT PRIMARY KEY,
    id_auteur BIGINT NULL,
    date_heure DATETIME NOT NULL,
    action VARCHAR(30) NOT NULL,
    type_objet VARCHAR(60) NOT NULL,
    id_objet BIGINT NOT NULL,
    ancienne_valeur TEXT NULL,
    nouvelle_valeur TEXT NULL,
    INDEX idx_audit_objet (type_objet, id_objet),
    INDEX idx_audit_date (date_heure)
);
