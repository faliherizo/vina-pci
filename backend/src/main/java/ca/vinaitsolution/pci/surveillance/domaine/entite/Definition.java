package ca.vinaitsolution.pci.surveillance.domaine.entite;

import ca.vinaitsolution.pci.commun.domaine.valeur.Acteur;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.surveillance.domaine.exception.AucunBrouillon;
import ca.vinaitsolution.pci.surveillance.domaine.exception.AutoApprobation;
import ca.vinaitsolution.pci.surveillance.domaine.exception.EffetAnterieur;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.CodeDefinition;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.Criteres;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.DefinitionId;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.Libelles;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.ValeurRef;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.Version;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Définition de surveillance et ses versions (ST-03, règles 2, 7 et 8) : au plus un brouillon, publié par une autre personne
 * avec une date d'effet postérieure à la précédente ; la version applicable à une date est la dernière publiée en vigueur.
 */
public final class Definition {

    private final DefinitionId id;
    private final LocataireId locataire;
    private final Identite identite;
    private final List<Version> versions;

    /** Code, libellés et programme (valeur du catalogue désigné par le tenant). */
    public record Identite(CodeDefinition code, Libelles libelles, ValeurRef programme) {

        public Identite {
            Objects.requireNonNull(code, "code");
            Objects.requireNonNull(libelles, "libelles");
            Objects.requireNonNull(programme, "programme");
        }
    }

    public Definition(DefinitionId id, LocataireId locataire, Identite identite, List<Version> versions) {
        this.id = Objects.requireNonNull(id, "id");
        this.locataire = Objects.requireNonNull(locataire, "locataire");
        this.identite = Objects.requireNonNull(identite, "identite");
        this.versions = new ArrayList<>(versions);
    }

    public static Definition creer(DefinitionId id, LocataireId locataire, Identite identite) {
        return new Definition(id, locataire, identite, List.of());
    }

    /** Rédige le brouillon : le remplace s'il existe, sinon ouvre la version suivante. */
    public void rediger(Criteres criteres, Acteur auteur) {
        brouillon().ifPresent(versions::remove);
        versions.add(new Version(versions.size() + 1, criteres, auteur, Optional.empty()));
    }

    public Version publier(LocalDate effetDu, Acteur approbateur) {
        Version brouillon = brouillon().orElseThrow(AucunBrouillon::new);
        if (brouillon.auteur().equals(approbateur)) {
            throw new AutoApprobation();
        }
        boolean estAnterieure = derniereVersionPubliee().flatMap(Version::publication)
                .filter(publiee -> !effetDu.isAfter(publiee.effetDu())).isPresent();
        if (estAnterieure) {
            throw new EffetAnterieur();
        }
        Version publiee = new Version(brouillon.numero(), brouillon.criteres(), brouillon.auteur(),
                Optional.of(new Version.Publication(effetDu, approbateur)));
        versions.set(versions.size() - 1, publiee);
        return publiee;
    }

    /** Version applicable à un fait de ce jour : publiée, de date d'effet la plus récente atteinte (CA-2). */
    public Optional<Version> versionApplicable(LocalDate jour) {
        return versions.stream().filter(version -> version.estEnVigueurLe(jour))
                .max(Comparator.comparing(version -> version.publication().orElseThrow().effetDu()));
    }

    public Optional<Version> version(int numero) {
        return versions.stream().filter(version -> version.numero() == numero).findFirst();
    }

    public Optional<Version> brouillon() {
        return versions.isEmpty() || versions.getLast().estPubliee() ? Optional.empty() : Optional.of(versions.getLast());
    }

    private Optional<Version> derniereVersionPubliee() {
        return versions.stream().filter(Version::estPubliee).reduce((premiere, suivante) -> suivante);
    }

    public DefinitionId id() {
        return id;
    }

    public LocataireId locataire() {
        return locataire;
    }

    public Identite identite() {
        return identite;
    }

    public List<Version> versions() {
        return List.copyOf(versions);
    }
}
