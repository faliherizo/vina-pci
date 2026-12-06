package ca.vinaitsolution.pci.integration.domaine.valeur;

import java.time.LocalDate;
import java.util.Objects;

/**
 * Ligne d'un fichier de reprise des cas de surveillance (ST-49), repérée par son numéro dans le fichier (en-tête = 1) : lue, hors de
 * la profondeur reprise, ou refusée avec un code stable. La valeur de l'identifiant n'apparaît jamais dans un {@code toString()}.
 */
public sealed interface LigneCasRepris permits LigneCasRepris.Lu, LigneCasRepris.HorsProfondeur, LigneCasRepris.Refusee {

    int numero();

    /** Cas lu : identifiant du patient, codes du système source et date de début. */
    record Lu(int numero, String identifiant, Codes codes, LocalDate debut) implements LigneCasRepris {

        public Lu {
            Objects.requireNonNull(identifiant, "identifiant");
            Objects.requireNonNull(codes, "codes");
            Objects.requireNonNull(debut, "debut");
        }

        @Override
        public String toString() {
            return "Lu[numero=" + numero + ", identifiant=***]";
        }
    }

    /** Codes de l'installation (dans la plateforme), du programme et de l'état (dans le système source). */
    record Codes(String installation, String programme, String etat) {

        public Codes {
            Objects.requireNonNull(installation, "installation");
            Objects.requireNonNull(programme, "programme");
            Objects.requireNonNull(etat, "etat");
        }
    }

    /** Cas débuté avant la profondeur reprise : compté, non repris. */
    record HorsProfondeur(int numero) implements LigneCasRepris {
    }

    /** Ligne fautive et son motif. */
    record Refusee(int numero, String motif) implements LigneCasRepris {

        public Refusee {
            Objects.requireNonNull(motif, "motif");
        }
    }
}
