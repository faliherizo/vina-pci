package ca.vinaitsolution.pci.precaution.application.port;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.precaution.application.vue.IssueReprisePrecautionVue;
import ca.vinaitsolution.pci.precaution.application.vue.PrecautionReprisVue;

/**
 * Port publié aux autres modules (ST-48, ADR 0050) : reprise d'une précaution additionnelle d'un système source. Chaque appel est une
 * transaction ; un refus métier (installation inconnue ou inactive, code sans correspondance, date future, fin antérieure) est levé
 * en {@code ExceptionMetier} à code stable.
 */
public interface RepriseDePrecautions {

    IssueReprisePrecautionVue reprendre(LocataireId locataire, PrecautionReprisVue precaution);
}
