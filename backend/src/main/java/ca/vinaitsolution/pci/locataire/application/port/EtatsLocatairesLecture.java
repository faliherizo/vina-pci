package ca.vinaitsolution.pci.locataire.application.port;

import ca.vinaitsolution.pci.commun.application.annotation.RegistrePlateforme;
import ca.vinaitsolution.pci.commun.application.pagination.Page;
import ca.vinaitsolution.pci.commun.application.pagination.Pagination;
import ca.vinaitsolution.pci.locataire.application.vue.EtatLocataireVue;

/** État des tenants du registre, triés par code (ST-65) : couvre tous les tenants par nature (ADR 0011). */
@RegistrePlateforme
public interface EtatsLocatairesLecture {

    Page<EtatLocataireVue> etats(Pagination pagination);
}
