package ca.vinaitsolution.pci.alerte.application.port;

import ca.vinaitsolution.pci.alerte.application.vue.IssueReprisePortageVue;
import ca.vinaitsolution.pci.alerte.application.vue.PortageReprisVue;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;

/**
 * Port publié aux autres modules (ST-47, ADR 0050) : reprise d'un portage d'un système source. Chaque appel est une transaction ; un
 * refus métier (code sans correspondance, début futur, fin antérieure) est levé en {@code ExceptionMetier} à code stable.
 */
public interface RepriseDePortages {

    IssueReprisePortageVue reprendre(LocataireId locataire, PortageReprisVue portage);
}
