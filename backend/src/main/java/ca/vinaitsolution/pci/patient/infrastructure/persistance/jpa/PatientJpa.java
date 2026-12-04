package ca.vinaitsolution.pci.patient.infrastructure.persistance.jpa;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.Table;

import java.io.Serializable;
import java.util.UUID;

/**
 * Vue JPA restreinte de {@code patient.patient} : les seules colonnes du nom, pour la migration vers la forme chiffrée (ADR 0040).
 * Les autres colonnes restent écrites par {@code PatientRepositoryAdaptateur}.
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

    /** Clé composée. */
    public record Cle(UUID locataireId, UUID id) implements Serializable {
    }

    /** Forme protégée du nom : valeurs chiffrées et empreinte. */
    public record FormeProtegee(byte[] nom, byte[] prenom, byte[] empreinte) {
    }

    protected PatientJpa() {
    }

    /** Ligne d'essai ou de reprise portant un nom en clair. */
    public PatientJpa(Cle cle, String nom, String prenom) {
        this.locataireId = cle.locataireId();
        this.id = cle.id();
        this.nom = nom;
        this.prenom = prenom;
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
