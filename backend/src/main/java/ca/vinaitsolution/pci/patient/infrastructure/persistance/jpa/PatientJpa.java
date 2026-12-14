package ca.vinaitsolution.pci.patient.infrastructure.persistance.jpa;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.Table;

import java.io.Serializable;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

/**
 * Ligne de {@code patient.patient} (ST-70 d, ADR 0009) : nom et prénom écrits chiffrés avec l'empreinte du nom (ADR 0040) ; les
 * colonnes en clair ne servent plus qu'aux lignes antérieures au chiffrement, que la migration planifiée protège.
 */
@Entity
@Table(schema = "patient", name = "patient")
@IdClass(PatientJpa.Cle.class)
public class PatientJpa {

    @Id
    @Column(name = "locataire_id")
    private UUID locataireId;

    @Id
    private UUID id;

    private String nom;

    private String prenom;

    @Column(name = "nom_normalise")
    private String nomNormalise;

    @Column(name = "nom_chiffre")
    private byte[] nomChiffre;

    @Column(name = "prenom_chiffre")
    private byte[] prenomChiffre;

    @Column(name = "empreinte_nom")
    private byte[] empreinteNom;

    @Column(name = "date_naissance", nullable = false, updatable = false)
    private LocalDate dateNaissance;

    @Column(name = "etat_identite", nullable = false)
    private String etatIdentite;

    @Column(name = "sexe_id")
    private UUID sexeId;

    /** Posée par la base à l'insertion. */
    @Column(name = "cree_le", insertable = false, updatable = false)
    private Instant creeLe;

    /** Clé composée. */
    public record Cle(UUID locataireId, UUID id) implements Serializable {
    }

    /** Forme protégée du nom : valeurs chiffrées et empreinte. */
    public record FormeProtegee(byte[] nom, byte[] prenom, byte[] empreinte) {
    }

    /** Données d'état civil et d'identité, hors nom. */
    public record Fiche(LocalDate dateNaissance, String etatIdentite, UUID sexeId) {
    }

    protected PatientJpa() {
    }

    /** Nouveau patient : le nom n'est écrit que protégé. */
    public PatientJpa(Cle cle, FormeProtegee forme, Fiche fiche) {
        this.locataireId = cle.locataireId();
        this.id = cle.id();
        this.dateNaissance = fiche.dateNaissance();
        this.etatIdentite = fiche.etatIdentite();
        this.sexeId = fiche.sexeId();
        proteger(forme);
    }

    public UUID id() {
        return id;
    }

    public String nom() {
        return nom;
    }

    public String prenom() {
        return prenom;
    }

    public byte[] nomChiffre() {
        return nomChiffre == null ? null : nomChiffre.clone();
    }

    public byte[] prenomChiffre() {
        return prenomChiffre == null ? null : prenomChiffre.clone();
    }

    public LocalDate dateNaissance() {
        return dateNaissance;
    }

    public String etatIdentite() {
        return etatIdentite;
    }

    public UUID sexeId() {
        return sexeId;
    }

    /** Remplace le nom en clair par sa forme protégée : les trois colonnes en clair sont vidées dans la même écriture. */
    public void proteger(FormeProtegee forme) {
        this.nomChiffre = forme.nom().clone();
        this.prenomChiffre = forme.prenom().clone();
        this.empreinteNom = forme.empreinte().clone();
        this.nom = null;
        this.prenom = null;
        this.nomNormalise = null;
    }
}
