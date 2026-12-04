package ca.vinaitsolution.pci.surveillance.application.vue;

import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/**
 * Jeu de définitions de référence maintenu par l'éditeur (ST-31, ADR 0045) : révision et définitions, dont les valeurs sont
 * désignées par leur code, jamais par l'identifiant d'un tenant.
 */
public record JeuReferenceVue(String revision, List<Definition> definitions) {

    public JeuReferenceVue {
        Objects.requireNonNull(revision, "revision");
        definitions = List.copyOf(definitions);
    }

    /** Définition de référence : code, libellés par langue, code du programme, critères. */
    public record Definition(String code, Map<String, String> libelles, String programme, List<Critere> criteres) {
        public Definition {
            Objects.requireNonNull(code, "code");
            Objects.requireNonNull(programme, "programme");
            libelles = Map.copyOf(libelles);
            criteres = List.copyOf(criteres);
        }
    }

    /** Critère de référence : nom du type, codes des valeurs, seuils en heures (selon le type). */
    public record Critere(String type, List<String> codes, Optional<Integer> heures, Optional<Integer> heuresRetrait) {
        public Critere {
            Objects.requireNonNull(type, "type");
            Objects.requireNonNull(heures, "heures");
            Objects.requireNonNull(heuresRetrait, "heuresRetrait");
            codes = List.copyOf(codes);
        }
    }
}
