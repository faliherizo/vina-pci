package ca.vinaitsolution.pci.parcours.application.vue;

import java.util.Objects;
import java.util.Set;

/**
 * Attribut du séjour selon lequel un taux se ventile (ST-16 b, règle 9) : stratégies fermées du code, valeurs du tenant. Record à
 * valeurs connues plutôt qu'énumération, pour rester une vue publiable entre modules.
 */
public record AxeSejourVue(String code) {

    private static final Set<String> CONNUS = Set.of("SPECIALITE", "MEDECIN", "AGE");
    public static final AxeSejourVue SPECIALITE = new AxeSejourVue("SPECIALITE");
    public static final AxeSejourVue MEDECIN = new AxeSejourVue("MEDECIN");
    /** ST-36 b : âge à l'admission en années révolues (ST-20) ; clé {@code AGE|<années>}, regroupé en tranches par l'appelant. */
    public static final AxeSejourVue AGE = new AxeSejourVue("AGE");

    public AxeSejourVue {
        Objects.requireNonNull(code, "code");
        if (!CONNUS.contains(code)) {
            throw new IllegalArgumentException("axe de séjour inconnu");
        }
    }
}
