package ca.vinaitsolution.pci.surveillance.application.commande.gestionnaire;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.surveillance.application.port.JeuDefinitionsReference;
import ca.vinaitsolution.pci.surveillance.application.port.SurveillanceLecture;
import ca.vinaitsolution.pci.surveillance.application.vue.CritereSaisiVue;
import ca.vinaitsolution.pci.surveillance.application.vue.DefinitionVue;
import ca.vinaitsolution.pci.surveillance.application.vue.EtatJeuReferenceVue.Etat;

import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Compare le jeu de référence aux définitions du tenant (ST-31, R-3) : nouvelle, à jour, modifiée, à compléter, ou brouillon en
 * cours d'une personne, que l'import n'écrase jamais.
 */
public class ComparaisonJeuReferenceGestionnaire {

    /** Préfixe de l'auteur des brouillons importés : l'éditeur, suivi de la révision du jeu. */
    public static final String AUTEUR_EDITEUR = "editeur:inspq:";

    private final JeuDefinitionsReference jeu;
    private final TraductionJeuReferenceGestionnaire traduction;
    private final SurveillanceLecture lecture;

    public ComparaisonJeuReferenceGestionnaire(JeuDefinitionsReference jeu, TraductionJeuReferenceGestionnaire traduction,
                                               SurveillanceLecture lecture) {
        this.jeu = jeu;
        this.traduction = traduction;
        this.lecture = lecture;
    }

    public Optional<JeuCompare> comparer(LocataireId locataire) {
        return jeu.courant().map(source -> {
            TraductionJeuReferenceGestionnaire.CataloguesTenant catalogues = traduction.charger(locataire);
            Map<String, DefinitionVue> existantes = lecture.definitions(locataire).stream()
                    .collect(Collectors.toMap(DefinitionVue::code, Function.identity()));
            return new JeuCompare(source.revision(), source.definitions().stream()
                    .map(definition -> comparer(catalogues.traduire(definition), Optional.ofNullable(existantes.get(definition.code()))))
                    .toList());
        });
    }

    static DefinitionComparee comparer(TraductionJeuReferenceGestionnaire.DefinitionTraduite traduite, Optional<DefinitionVue> existante) {
        Optional<UUID> id = existante.map(DefinitionVue::id);
        if (!traduite.estComplete()) {
            return new DefinitionComparee(traduite, Etat.A_COMPLETER, id);
        }
        Optional<DefinitionVue.VersionVue> derniere = existante.flatMap(definition -> definition.versions().stream()
                .reduce((premiere, suivante) -> suivante));
        return new DefinitionComparee(traduite, etat(existante.isPresent(), derniere, traduite.criteres()), id);
    }

    private static Etat etat(boolean existe, Optional<DefinitionVue.VersionVue> derniere, List<CritereSaisiVue> criteres) {
        if (!existe) {
            return Etat.NOUVELLE;
        }
        boolean estBrouillonDUnePersonne = derniere.filter(version -> version.effetDu().isEmpty())
                .filter(version -> !version.auteur().startsWith(AUTEUR_EDITEUR)).isPresent();
        if (estBrouillonDUnePersonne) {
            return Etat.BROUILLON_EN_COURS;
        }
        boolean estIdentique = derniere.filter(version -> signature(version.criteres()).equals(signature(criteres))).isPresent();
        return estIdentique ? Etat.A_JOUR : Etat.MODIFIEE;
    }

    /** Critères comparés sans égard à l'ordre des critères ni des valeurs. */
    private static Set<Signature> signature(List<CritereSaisiVue> criteres) {
        return criteres.stream().map(critere -> new Signature(critere.type(), new HashSet<>(critere.valeurs()), critere.heures(),
                critere.heuresRetrait())).collect(Collectors.toSet());
    }

    private record Signature(String type, Set<UUID> valeurs, Optional<Integer> heures, Optional<Integer> heuresRetrait) {
    }

    /** Jeu comparé : révision et définitions avec leur état. */
    public record JeuCompare(String revision, List<DefinitionComparee> definitions) {

        public JeuCompare {
            definitions = List.copyOf(definitions);
        }
    }

    /** Définition traduite, son état et, si le tenant l'a déjà, son identifiant. */
    public record DefinitionComparee(TraductionJeuReferenceGestionnaire.DefinitionTraduite traduite, Etat etat,
                                     Optional<UUID> existante) {
    }
}
