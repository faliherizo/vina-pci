package ca.vinaitsolution.pci.analytique.application.vue;

import java.util.Map;
import java.util.Optional;

/**
 * Une ligne d'un taux ventilé (ST-16 b) : valeur de l'axe (clé, code reçu, nom reçu, libellés traduits ; période pour l'axe période
 * financière) et calcul.
 */
public record LigneVentileeVue(Valeur valeur, ResultatIndicateurVue.Calcul calcul) {

    public record Valeur(String cle, String code, Optional<String> nom, Map<String, String> libelles,
                         Optional<PeriodeFinanciereVue> periode) {

        public Valeur {
            libelles = Map.copyOf(libelles);
        }
    }
}
