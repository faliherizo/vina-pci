package ca.vinaitsolution.pci.evenement.application.vue;

import java.util.List;
import java.util.Map;
import java.util.UUID;

/** Formulaires publiés du tenant et marque « désigné » pour l'alerte de complication (ST-23, règle 2). */
public record AlertesComplicationVue(List<Formulaire> formulaires) {

    public AlertesComplicationVue {
        formulaires = List.copyOf(formulaires);
    }

    /** Formulaire publié : code, libellés par langue, désignation. */
    public record Formulaire(UUID id, String code, Map<String, String> libelles, boolean estDesigne) {

        public Formulaire {
            libelles = Map.copyOf(libelles);
        }
    }
}
