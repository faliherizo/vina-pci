package ca.vinaitsolution.pci.referentiel.infrastructure.persistance.jpa;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.Table;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.util.UUID;

/**
 * Entité JPA de {@code referentiel.type_identifiant} (ST-70 c) : la définition est figée à la création, seule l'activation (et sa
 * justification, exigée par la base pour un type de sensibilité élevée) se modifie.
 */
@Entity
@Table(schema = "referentiel", name = "type_identifiant")
@IdClass(CatalogueJpa.Cle.class)
public class TypeIdentifiantJpa {

    @Id
    @Column(name = "locataire_id")
    private UUID locataireId;

    @Id
    private UUID id;

    @Column(nullable = false, updatable = false)
    private String code;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(nullable = false, updatable = false)
    private String libelles;

    @Column(nullable = false, updatable = false)
    private String portee;

    @Column(name = "algorithme_validation", nullable = false, updatable = false)
    private String algorithmeValidation;

    @Column(name = "parametre_validation", updatable = false)
    private String parametreValidation;

    @Column(nullable = false, updatable = false)
    private String sensibilite;

    @Column(name = "caracteres_visibles", nullable = false, updatable = false)
    private short caracteresVisibles;

    @Column(name = "est_unique", nullable = false, updatable = false)
    private boolean estUnique;

    @Column(name = "exige_motif_demasquage", nullable = false, updatable = false)
    private boolean exigeMotifDemasquage;

    @Column(name = "est_actif", nullable = false)
    private boolean estActif;

    @Column(name = "justification_activation")
    private String justificationActivation;

    /** Définition figée du type, libellés sérialisés en JSON. */
    public record Definition(String code, String libelles, String portee, String algorithmeValidation, String parametreValidation,
                             String sensibilite, int caracteresVisibles, boolean estUnique, boolean exigeMotifDemasquage) {
    }

    protected TypeIdentifiantJpa() {
    }

    public TypeIdentifiantJpa(CatalogueJpa.Cle cle, Definition definition) {
        this.locataireId = cle.locataireId();
        this.id = cle.id();
        this.code = definition.code();
        this.libelles = definition.libelles();
        this.portee = definition.portee();
        this.algorithmeValidation = definition.algorithmeValidation();
        this.parametreValidation = definition.parametreValidation();
        this.sensibilite = definition.sensibilite();
        this.caracteresVisibles = (short) definition.caracteresVisibles();
        this.estUnique = definition.estUnique();
        this.exigeMotifDemasquage = definition.exigeMotifDemasquage();
    }

    public void activer(boolean actif, String justification) {
        this.estActif = actif;
        this.justificationActivation = justification;
    }

    public UUID locataireId() {
        return locataireId;
    }

    public UUID id() {
        return id;
    }

    public Definition definition() {
        return new Definition(code, libelles, portee, algorithmeValidation, parametreValidation, sensibilite, caracteresVisibles,
                estUnique, exigeMotifDemasquage);
    }

    public boolean estActif() {
        return estActif;
    }

    public String justificationActivation() {
        return justificationActivation;
    }
}
