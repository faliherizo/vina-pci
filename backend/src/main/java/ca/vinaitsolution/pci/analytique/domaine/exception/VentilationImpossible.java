package ca.vinaitsolution.pci.analytique.domaine.exception;

import ca.vinaitsolution.pci.commun.domaine.exception.RegleMetierViolee;

/**
 * Taux bien demandé mais non ventilable (ST-16 b, 422) : dénominateur autre que les patients-jours (les expositions ne portent pas de
 * séjour), ou plus de séjours distincts que le plafond du calcul (ADR 0027).
 */
public class VentilationImpossible extends RegleMetierViolee {

    public static final String DENOMINATEUR = "analytique.ventilation.denominateur-non-ventilable";
    public static final String TROP_DE_SEJOURS = "analytique.ventilation.trop-de-sejours";
    public static final String DENOMINATEUR_INTERVENTION = "analytique.ventilation.denominateur-non-intervention";
    public static final String TROP_DE_CAS = "analytique.ventilation.trop-de-cas";
    /** ST-36 : ventilation par mission sur une liste d'installations qui atteint la borne du référentiel (résultat possiblement partiel). */
    public static final String TROP_D_INSTALLATIONS = "analytique.ventilation.trop-d-installations";

    public VentilationImpossible(String code) {
        super(code);
    }
}
