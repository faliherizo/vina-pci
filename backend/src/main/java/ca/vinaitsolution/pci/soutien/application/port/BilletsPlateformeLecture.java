package ca.vinaitsolution.pci.soutien.application.port;

import ca.vinaitsolution.pci.commun.application.annotation.ReferentielBorne;
import ca.vinaitsolution.pci.commun.application.annotation.RegistrePlateforme;
import ca.vinaitsolution.pci.commun.application.pagination.Page;
import ca.vinaitsolution.pci.commun.application.pagination.Pagination;
import ca.vinaitsolution.pci.soutien.application.critere.CriteresBillets;
import ca.vinaitsolution.pci.soutien.application.vue.BilletVue;
import ca.vinaitsolution.pci.soutien.application.vue.ResumeBilletVue;
import ca.vinaitsolution.pci.soutien.application.vue.SyntheseBilletsVue;
import ca.vinaitsolution.pci.soutien.domaine.valeur.BilletId;

import java.time.Instant;
import java.util.Optional;

/** File des billets de tous les tenants pour le soutien de l'éditeur (ADR 0060), triée par échéance courante. */
@RegistrePlateforme
public interface BilletsPlateformeLecture {

    Page<ResumeBilletVue> lister(CriteresBillets criteres, Pagination pagination, Instant maintenant);

    Optional<BilletVue> lire(BilletId billet, Instant maintenant);

    /** Quatre compteurs et un total : rien à paginer. */
    @ReferentielBorne
    SyntheseBilletsVue synthese(Instant maintenant);
}
