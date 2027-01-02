package iai.pilote.models;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.PrimaryKeyJoinColumn;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import iai.pilote.config.AuditEntityListener;
import jakarta.persistence.EntityListeners;

@EntityListeners(AuditEntityListener.class)


@Entity
@Table(name = "collaborateur")
@PrimaryKeyJoinColumn(name = "id_utilisateur")
public class Collaborateur extends Utilisateur {

    @Column(nullable = false, unique = true, length = 30)
    private String matricule;

    @Column(length = 100)
    private String poste;

    @Column(name = "capacite_hebdo", nullable = false, precision = 5, scale = 2)
    private BigDecimal capaciteHebdo = BigDecimal.valueOf(40);

    public Collaborateur() {
    }

    public String getMatricule() {
        return matricule;
    }

    public void setMatricule(String matricule) {
        this.matricule = matricule;
    }

    public String getPoste() {
        return poste;
    }

    public void setPoste(String poste) {
        this.poste = poste;
    }

    public BigDecimal getCapaciteHebdo() {
        return capaciteHebdo;
    }

    public void setCapaciteHebdo(BigDecimal capaciteHebdo) {
        this.capaciteHebdo = capaciteHebdo;
    }
}
