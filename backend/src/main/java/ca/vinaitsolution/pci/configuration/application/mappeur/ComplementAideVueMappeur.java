package ca.vinaitsolution.pci.configuration.application.mappeur;

import ca.vinaitsolution.pci.configuration.application.vue.BlocAideVue;
import ca.vinaitsolution.pci.configuration.application.vue.ComplementAideVue;
import ca.vinaitsolution.pci.configuration.domaine.entite.ComplementAide;
import ca.vinaitsolution.pci.configuration.domaine.valeur.BlocAide;

import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/** Complément d'aide ⇄ vues (MT-11). */
public final class ComplementAideVueMappeur {

    public static final String PARAGRAPHE = "PARAGRAPHE";
    public static final String LIEN = "LIEN";

    private ComplementAideVueMappeur() {
    }

    public static ComplementAideVue vue(ComplementAide complement) {
        return new ComplementAideVue(complement.cle().valeur(), complement.blocs().entrySet().stream().collect(Collectors.toMap(
                Map.Entry::getKey, entree -> entree.getValue().stream().map(ComplementAideVueMappeur::bloc).toList())));
    }

    public static BlocAideVue bloc(BlocAide bloc) {
        return switch (bloc) {
            case BlocAide.Paragraphe paragraphe -> new BlocAideVue(PARAGRAPHE, Optional.of(paragraphe.texte()), Optional.empty(), Optional.empty());
            case BlocAide.Lien lien -> new BlocAideVue(LIEN, Optional.empty(), Optional.of(lien.libelle()), Optional.of(lien.adresse()));
        };
    }
}
