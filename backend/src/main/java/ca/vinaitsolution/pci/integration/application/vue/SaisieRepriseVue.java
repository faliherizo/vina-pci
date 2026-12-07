package ca.vinaitsolution.pci.integration.application.vue;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/**
 * Paramètres d'une reprise saisis par le pilote (ST-47) : type d'identifiant du patient porté par le fichier, système source des codes
 * (correspondances MT-04), pour un fichier qui ne suit pas le gabarit, sa description, et la portée choisie (ST-52) : date à partir de
 * laquelle reprendre (absente : 2 ans) et codes d'agent retenus pour les portages (aucun : tous).
 */
public record SaisieRepriseVue(String typeIdentifiant, String systemeSource, Optional<Description> description, Portee portee) {

    public SaisieRepriseVue {
        Objects.requireNonNull(description, "description");
        Objects.requireNonNull(portee, "portee");
    }

    /** Portée saisie : date « depuis » facultative et codes d'agent (liste vide : tous). */
    public record Portee(Optional<LocalDate> depuis, List<String> agents) {

        /** Aucune portée saisie : 2 ans, tous les agents. */
        public static final Portee PAR_DEFAUT = new Portee(Optional.empty(), List.of());

        public Portee {
            Objects.requireNonNull(depuis, "depuis");
            agents = agents == null ? List.of() : agents.stream().toList();
        }
    }

    /** Description saisie : séparateur, colonne de chaque donnée par son code, format des dates ; une valeur absente prend celle du gabarit. */
    public record Description(String separateur, Map<String, String> colonnes, String formatDate) {

        public Description {
            colonnes = colonnes == null ? Map.of() : Map.copyOf(colonnes);
        }
    }
}
