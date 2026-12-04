package ca.vinaitsolution.pci.analytique.domaine.valeur;

import java.util.Arrays;
import java.util.Optional;

/**
 * Axe de ventilation d'un taux (ST-16 b, règle 9) : stratégies fermées du code. L'installation reste l'axe du taux global (ST-08) ;
 * l'unité de soins, la tranche d'âge et la clientèle sont reportées (ST-36 b).
 */
public enum AxeVentilation {
    SPECIALITE,
    MEDECIN,
    PERIODE_FINANCIERE,
    /** ST-21 (ADR 0033) : chirurgien et type de chirurgie de l'intervention attribuée au cas ; dénominateur : interventions. */
    CHIRURGIEN,
    TYPE_CHIRURGIE,
    /** ST-24 : organismes du résultat qui a déclenché le cas ; dénominateur : celui du taux global. */
    PATHOGENE,
    /** ST-36 : type d'installation du catalogue désigné (mission CH, CHSLD…), sur les installations de la portée ; taux poolé. */
    MISSION;

    public static Optional<AxeVentilation> parNom(String nom) {
        return Arrays.stream(values()).filter(axe -> axe.name().equals(nom)).findFirst();
    }
}
