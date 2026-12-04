package ca.vinaitsolution.pci.surveillance.application.vue;

import java.util.List;
import java.util.Map;
import java.util.Objects;

/** Comparaison du jeu de référence aux définitions du tenant (ST-31, R-3) : état de chaque définition, codes manquants. */
public record EtatJeuReferenceVue(String revision, List<Definition> definitions) {

    public EtatJeuReferenceVue {
        Objects.requireNonNull(revision, "revision");
        definitions = List.copyOf(definitions);
    }

    /** État d'une définition de référence au regard du tenant. */
    public enum Etat {
        /** Code absent du tenant : importable. */
        NOUVELLE,
        /** Critères différents de la dernière version : importable en brouillon. */
        MODIFIEE,
        /** Mêmes critères que la dernière version (publiée ou brouillon de l'éditeur). */
        A_JOUR,
        /** Un code introuvable dans les catalogues désignés du tenant. */
        A_COMPLETER,
        /** Un brouillon rédigé par une personne existe : l'import ne l'écrase pas. */
        BROUILLON_EN_COURS;

        public boolean estImportable() {
            return this == NOUVELLE || this == MODIFIEE;
        }
    }

    public record Definition(String code, Map<String, String> libelles, Etat etat, List<String> manquants) {
        public Definition {
            Objects.requireNonNull(code, "code");
            Objects.requireNonNull(etat, "etat");
            libelles = Map.copyOf(libelles);
            manquants = List.copyOf(manquants);
        }
    }
}
