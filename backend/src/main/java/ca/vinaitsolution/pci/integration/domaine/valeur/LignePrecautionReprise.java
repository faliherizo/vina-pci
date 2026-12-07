package ca.vinaitsolution.pci.integration.domaine.valeur;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.Optional;

/**
 * Ligne d'un fichier de reprise des précautions (ST-48), repérée par son numéro dans le fichier (en-tête = 1) : lue, hors de la
 * profondeur reprise, ou refusée avec un code stable. La valeur de l'identifiant n'apparaît jamais dans un {@code toString()}.
 */
public sealed interface LignePrecautionReprise permits LignePrecautionReprise.Lue, LignePrecautionReprise.HorsProfondeur,
        LignePrecautionReprise.Refusee {

    int numero();

    /**
     * Précaution lue : identifiant du patient, codes du système source, début, si elle est levée, sa levée et, si le fichier la porte,
     * l'identification de l'usager (ST-53) et l'origine (ST-54).
     */
    record Lue(int numero, String identifiant, Codes codes, LocalDateTime debut, Optional<Levee> levee, ComplementsRepris complements)
            implements LignePrecautionReprise {

        public Lue {
            Objects.requireNonNull(identifiant, "identifiant");
            Objects.requireNonNull(codes, "codes");
            Objects.requireNonNull(debut, "debut");
            Objects.requireNonNull(levee, "levee");
            Objects.requireNonNull(complements, "complements");
        }

        @Override
        public String toString() {
            return "Lue[numero=" + numero + ", identifiant=***]";
        }
    }

    /** Codes de l'installation (dans la plateforme), du type et du motif (dans le système source). */
    record Codes(String installation, String type, String motif) {

        public Codes {
            Objects.requireNonNull(installation, "installation");
            Objects.requireNonNull(type, "type");
            Objects.requireNonNull(motif, "motif");
        }
    }

    /** Fin de la précaution et code du motif de levée dans le système source. */
    record Levee(LocalDateTime fin, String motif) {

        public Levee {
            Objects.requireNonNull(fin, "fin");
            Objects.requireNonNull(motif, "motif");
        }
    }

    /** Précaution levée avant la profondeur reprise : comptée, non reprise. */
    record HorsProfondeur(int numero) implements LignePrecautionReprise {
    }

    /** Ligne fautive et son motif. */
    record Refusee(int numero, String motif) implements LignePrecautionReprise {

        public Refusee {
            Objects.requireNonNull(motif, "motif");
        }
    }
}
