package iai.pilote.models;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDateTime;

@Entity
@Table(name = "journal_audit")
public class JournalAudit {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_entree")
    private Long idEntree;

    @Column(name = "id_auteur")
    private Long idAuteur;

    @Column(name = "date_heure", nullable = false)
    private LocalDateTime dateHeure;

    @Column(nullable = false, length = 30)
    private String action;

    @Column(name = "type_objet", nullable = false, length = 60)
    private String typeObjet;

    @Column(name = "id_objet", nullable = false)
    private Long idObjet;

    @Column(name = "ancienne_valeur", columnDefinition = "TEXT")
    private String ancienneValeur;

    @Column(name = "nouvelle_valeur", columnDefinition = "TEXT")
    private String nouvelleValeur;

    public JournalAudit() {
    }

    public Long getIdEntree() { return idEntree; }
    public Long getIdAuteur() { return idAuteur; }
    public void setIdAuteur(Long idAuteur) { this.idAuteur = idAuteur; }
    public LocalDateTime getDateHeure() { return dateHeure; }
    public void setDateHeure(LocalDateTime dateHeure) { this.dateHeure = dateHeure; }
    public String getAction() { return action; }
    public void setAction(String action) { this.action = action; }
    public String getTypeObjet() { return typeObjet; }
    public void setTypeObjet(String typeObjet) { this.typeObjet = typeObjet; }
    public Long getIdObjet() { return idObjet; }
    public void setIdObjet(Long idObjet) { this.idObjet = idObjet; }
    public String getAncienneValeur() { return ancienneValeur; }
    public void setAncienneValeur(String ancienneValeur) { this.ancienneValeur = ancienneValeur; }
    public String getNouvelleValeur() { return nouvelleValeur; }
    public void setNouvelleValeur(String nouvelleValeur) { this.nouvelleValeur = nouvelleValeur; }
}
