package ca.vinaitsolution.pci.locataire.application.port;

import ca.vinaitsolution.pci.commun.application.annotation.RegistrePlateforme;
import ca.vinaitsolution.pci.commun.application.pagination.Page;
import ca.vinaitsolution.pci.commun.application.pagination.Pagination;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.locataire.application.critere.CriteresRegistre;
import ca.vinaitsolution.pci.locataire.application.vue.LocataireVue;

import java.util.Optional;

/** Lecture du registre par la console plateforme (ADR 0011) : couvre tous les tenants par nature. */
@RegistrePlateforme
public interface LocataireLecture {

    /** Page du registre filtré (ST-65, CA-2), triée par code. */
    Page<LocataireVue> lister(Pagination pagination, CriteresRegistre criteres);

    Optional<LocataireVue> parIdentifiant(LocataireId id);
}
