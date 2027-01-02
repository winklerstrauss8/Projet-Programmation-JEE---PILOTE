package iai.pilote.models;

import iai.pilote.models.StatutEnvoi;

import iai.pilote.models.Notification;

import iai.pilote.models.Notification;

import iai.pilote.models.StatutLecture;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import iai.pilote.config.AuditEntityListener;
import jakarta.persistence.EntityListeners;

@EntityListeners(AuditEntityListener.class)


@Entity
@Table(name = "notification")
public class Notification {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idNotification;

    @Column(name = "id_destinataire", nullable = false)
    private Long destinataireId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 40)
    private TypeNotification type;

    @Column(nullable = false, length = 150)
    private String titre;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String message;

    @Enumerated(EnumType.STRING)
    @Column(name = "statut_lecture", nullable = false, length = 20)
    private StatutLecture statutLecture = StatutLecture.NON_LUE;

    @Column(name = "date_creation", nullable = false)
    private LocalDateTime dateCreation;

    @Column(name = "date_lecture")
    private LocalDateTime dateLecture;

    @Enumerated(EnumType.STRING)
    @Column(name = "statut_envoi", nullable = false, length = 20)
    private StatutEnvoi statutEnvoi = StatutEnvoi.EN_ATTENTE;

    @Column(name = "nb_tentatives", nullable = false)
    private int nbTentatives = 0;

    @Column(name = "cle_rappel", unique = true, length = 150)
    private String cleRappel;

    public Notification() {
    }

    public Long getIdNotification() {
        return idNotification;
    }

    public Long getDestinataireId() {
        return destinataireId;
    }

    public void setDestinataireId(Long destinataireId) {
        this.destinataireId = destinataireId;
    }

    public TypeNotification getType() {
        return type;
    }

    public void setType(TypeNotification type) {
        this.type = type;
    }

    public String getTitre() {
        return titre;
    }

    public void setTitre(String titre) {
        this.titre = titre;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public StatutLecture getStatutLecture() {
        return statutLecture;
    }

    public void setStatutLecture(StatutLecture statutLecture) {
        this.statutLecture = statutLecture;
    }

    public LocalDateTime getDateCreation() {
        return dateCreation;
    }

    public void setDateCreation(LocalDateTime dateCreation) {
        this.dateCreation = dateCreation;
    }

    public LocalDateTime getDateLecture() {
        return dateLecture;
    }

    public void setDateLecture(LocalDateTime dateLecture) {
        this.dateLecture = dateLecture;
    }

    public StatutEnvoi getStatutEnvoi() {
        return statutEnvoi;
    }

    public void setStatutEnvoi(StatutEnvoi statutEnvoi) {
        this.statutEnvoi = statutEnvoi;
    }

    public int getNbTentatives() {
        return nbTentatives;
    }

    public void setNbTentatives(int nbTentatives) {
        this.nbTentatives = nbTentatives;
    }

    public String getCleRappel() {
        return cleRappel;
    }

    public void setCleRappel(String cleRappel) {
        this.cleRappel = cleRappel;
    }
}