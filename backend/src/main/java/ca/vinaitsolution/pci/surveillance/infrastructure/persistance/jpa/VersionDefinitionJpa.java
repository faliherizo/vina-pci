package ca.vinaitsolution.pci.surveillance.infrastructure.persistance.jpa;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDate;
import java.util.UUID;

/** Ligne de {@code surveillance.version_definition} : critères en JSON typé (types fermés du code, jamais d'expression). */
@Embeddable
public class VersionDefinitionJpa {

    @Column(name = "locataire_id", nullable = false)
    private UUID locataireId;

    @Column(nullable = false)
    private int numero;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(nullable = false)
    private String criteres;

    @Column(nullable = false)
    private String auteur;

    @Column(name = "effet_du")
    private LocalDate effetDu;

    @Column
    private String approbateur;

    protected VersionDefinitionJpa() {
    }

    public VersionDefinitionJpa(UUID locataireId, Contenu contenu, Publication publication) {
        this.locataireId = locataireId;
        this.numero = contenu.numero();
        this.criteres = contenu.criteres();
        this.auteur = contenu.auteur();
        this.effetDu = publication.effetDu();
        this.approbateur = publication.approbateur();
    }

    /** Numéro, critères sérialisés, auteur. */
    public record Contenu(int numero, String criteres, String auteur) {
    }

    /** Date d'effet et approbateur ; tous deux {@code null} pour un brouillon. */
    public record Publication(LocalDate effetDu, String approbateur) {
    }

    public int numero() {
        return numero;
    }

    public String criteres() {
        return criteres;
    }

    public String auteur() {
        return auteur;
    }

    public LocalDate effetDu() {
        return effetDu;
    }

    public String approbateur() {
        return approbateur;
    }
}
