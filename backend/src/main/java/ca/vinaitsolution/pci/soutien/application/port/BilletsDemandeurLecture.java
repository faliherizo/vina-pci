package ca.vinaitsolution.pci.soutien.application.port;

import ca.vinaitsolution.pci.commun.application.pagination.Page;
import ca.vinaitsolution.pci.commun.application.pagination.Pagination;
import ca.vinaitsolution.pci.commun.domaine.valeur.Acteur;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.soutien.application.vue.BilletVue;
import ca.vinaitsolution.pci.soutien.application.vue.ResumeBilletVue;
import ca.vinaitsolution.pci.soutien.domaine.valeur.BilletId;

import java.time.Instant;
import java.util.Optional;

/** Billets de la personne connectée (ST-68, CA-3), dans la portée de son tenant ; le retard est évalué à {@code maintenant}. */
public interface BilletsDemandeurLecture {

    Page<ResumeBilletVue> lister(LocataireId locataire, Acteur demandeur, Pagination pagination, Instant maintenant);

    Optional<BilletVue> lire(LocataireId locataire, Acteur demandeur, BilletId billet, Instant maintenant);
}
