package ca.vinaitsolution.pci.analytique.domaine.valeur;

import ca.vinaitsolution.pci.commun.domaine.exception.ValidationEchouee;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.IntStream;

/**
 * Tranches d'âge du tenant (ST-36 b, C-68) : bornes inférieures en années révolues, strictement croissantes, de 0 à 150, au plus
 * {@value #BORNES_MAXIMALES}. Chaque tranche va de sa borne à la veille de la suivante ; la dernière est ouverte. Un âge inférieur
 * à la première borne n'appartient à aucune tranche. Aucune borne n'est figée dans le code.
 */
public record TranchesAge(List<Integer> bornes) {

    public static final int BORNES_MAXIMALES = 12;
    public static final int AGE_MAXIMAL = 150;
    public static final String BORNES_INVALIDES = "analytique.tranches-age.bornes-invalides";

    public TranchesAge {
        Objects.requireNonNull(bornes, "bornes");
        bornes = List.copyOf(bornes);
        if (bornes.isEmpty() || bornes.size() > BORNES_MAXIMALES || !sontValides(bornes)) {
            throw ValidationEchouee.surLeChamp("bornes", BORNES_INVALIDES);
        }
    }

    private static boolean sontValides(List<Integer> bornes) {
        boolean dansLesLimites = bornes.stream().allMatch(borne -> borne >= 0 && borne <= AGE_MAXIMAL);
        return dansLesLimites && IntStream.range(1, bornes.size()).allMatch(rang -> bornes.get(rang) > bornes.get(rang - 1));
    }

    /** Les tranches, de la plus jeune à la plus âgée. */
    public List<TrancheAge> tranches() {
        return IntStream.range(0, bornes.size()).mapToObj(rang -> new TrancheAge(bornes.get(rang),
                rang + 1 < bornes.size() ? Optional.of(bornes.get(rang + 1) - 1) : Optional.empty())).toList();
    }

    /** La tranche de cet âge ; vide : âge inférieur à la première borne. */
    public Optional<TrancheAge> tranche(int age) {
        return tranches().stream().filter(tranche -> tranche.contient(age)).findFirst();
    }
}
