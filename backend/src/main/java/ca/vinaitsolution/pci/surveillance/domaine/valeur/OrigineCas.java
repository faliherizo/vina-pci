package ca.vinaitsolution.pci.surveillance.domaine.valeur;

import ca.vinaitsolution.pci.commun.domaine.valeur.Acteur;

import java.util.Objects;

/**
 * D'où vient un cas : détecté par une définition publiée (ST-03), déclaré par une personne (ST-02, EF-014), ou repris d'un système
 * source (ST-49, ADR 0053).
 */
public sealed interface OrigineCas {

    /** Version de définition appliquée au résultat qui a produit le cas. */
    record Detection(Evaluation.Application application) implements OrigineCas {

        public Detection {
            Objects.requireNonNull(application, "application");
        }
    }

    /** Personne qui a déclaré le cas ; seul un cas déclaré se corrige avant décision (règle 8). */
    record Declaration(Acteur auteur) implements OrigineCas {

        public Declaration {
            Objects.requireNonNull(auteur, "auteur");
        }
    }

    /** Pilote qui a signé la reprise et système source du cas historique ; un cas repris n'est pas corrigeable (règle 8). */
    record Reprise(Acteur pilote, String systeme) implements OrigineCas {

        public Reprise {
            Objects.requireNonNull(pilote, "pilote");
            Objects.requireNonNull(systeme, "systeme");
        }
    }
}
