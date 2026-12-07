package ca.vinaitsolution.pci.integration.domaine.valeur;

import java.time.LocalDate;
import java.util.Objects;
import java.util.Optional;

/**
 * Ligne d'un fichier de reprise des portages (ST-47), repérée par son numéro dans le fichier (en-tête = 1) : lue, hors de la profondeur
 * reprise, ou refusée avec un code stable. La valeur de l'identifiant n'apparaît jamais dans un {@code toString()}.
 */
public sealed interface LignePortageRepris permits LignePortageRepris.Lue, LignePortageRepris.HorsProfondeur,
        LignePortageRepris.Refusee {

    int numero();

    /**
     * Portage lu : identifiant du patient, code de l'agent, début, s'il est levé, sa levée et, si le fichier la porte, l'identification
     * de l'usager (ST-53).
     */
    record Lue(int numero, String identifiant, String agent, LocalDate debut, Optional<Levee> levee, ComplementsRepris complements)
            implements LignePortageRepris {

        public Lue {
            Objects.requireNonNull(identifiant, "identifiant");
            Objects.requireNonNull(agent, "agent");
            Objects.requireNonNull(debut, "debut");
            Objects.requireNonNull(levee, "levee");
            Objects.requireNonNull(complements, "complements");
        }

        @Override
        public String toString() {
            return "Lue[numero=" + numero + ", identifiant=***]";
        }
    }

    /** Fin du portage et code du motif de fin dans le système source. */
    record Levee(LocalDate fin, String motif) {

        public Levee {
            Objects.requireNonNull(fin, "fin");
            Objects.requireNonNull(motif, "motif");
        }
    }

    /** Portage levé avant la profondeur reprise : compté, non repris. */
    record HorsProfondeur(int numero) implements LignePortageRepris {
    }

    /** Ligne fautive et son motif. */
    record Refusee(int numero, String motif) implements LignePortageRepris {

        public Refusee {
            Objects.requireNonNull(motif, "motif");
        }
    }
}
