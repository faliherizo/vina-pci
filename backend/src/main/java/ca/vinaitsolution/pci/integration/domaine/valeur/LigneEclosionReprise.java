package ca.vinaitsolution.pci.integration.domaine.valeur;

import java.time.LocalDate;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Ligne d'un fichier de reprise des éclosions (ST-50), repérée par son numéro dans le fichier (en-tête = 1) : lue, hors de la
 * profondeur reprise, ou refusée avec un code stable. Une éclosion ne désigne aucun patient : la ligne ne porte aucun renseignement
 * personnel.
 */
public sealed interface LigneEclosionReprise permits LigneEclosionReprise.Lue, LigneEclosionReprise.HorsProfondeur,
        LigneEclosionReprise.Refusee {

    int numero();

    /** Éclosion lue : son numéro dans le système maison, ses codes, son début et sa clôture éventuelle. */
    record Lue(int numero, String numeroEclosion, Codes codes, Periode periode) implements LigneEclosionReprise {

        public Lue {
            Objects.requireNonNull(numeroEclosion, "numeroEclosion");
            Objects.requireNonNull(codes, "codes");
            Objects.requireNonNull(periode, "periode");
        }
    }

    /** Codes des installations (dans la plateforme), de la catégorie, de l'agent et des mesures (dans le système source). */
    record Codes(List<String> installations, String categorie, Optional<String> agent, List<String> mesures) {

        public Codes {
            installations = List.copyOf(installations);
            Objects.requireNonNull(categorie, "categorie");
            Objects.requireNonNull(agent, "agent");
            mesures = List.copyOf(mesures);
        }
    }

    /** Début et clôture éventuelle (vide : éclosion encore ouverte). */
    record Periode(LocalDate debut, Optional<LocalDate> cloture) {

        public Periode {
            Objects.requireNonNull(debut, "debut");
            Objects.requireNonNull(cloture, "cloture");
        }
    }

    /** Éclosion clôturée avant la profondeur reprise : comptée, non reprise. */
    record HorsProfondeur(int numero) implements LigneEclosionReprise {
    }

    /** Ligne fautive et son motif. */
    record Refusee(int numero, String motif) implements LigneEclosionReprise {

        public Refusee {
            Objects.requireNonNull(motif, "motif");
        }
    }
}
