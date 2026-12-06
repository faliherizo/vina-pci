package ca.vinaitsolution.pci.surveillance.application.port;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.surveillance.application.vue.CasReprisVue;
import ca.vinaitsolution.pci.surveillance.application.vue.IssueRepriseCasVue;

/**
 * Port publié aux autres modules (ST-49, ADR 0050, ADR 0053) : reprise d'un cas de surveillance historique d'un système source.
 * Chaque appel est une transaction ; il ne consigne aucune décision et ne publie aucun événement. Un refus métier (patient hors du
 * tenant, installation inconnue ou fermée au début, code sans correspondance, date future) est levé en {@code ExceptionMetier} à
 * code stable.
 */
public interface RepriseDeCas {

    IssueRepriseCasVue reprendre(LocataireId locataire, CasReprisVue cas);
}
