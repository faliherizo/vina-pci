package ca.vinaitsolution.pci.soutien.infrastructure.persistance.adaptateur;

import ca.vinaitsolution.pci.commun.application.pagination.Page;
import ca.vinaitsolution.pci.commun.application.pagination.Pagination;
import ca.vinaitsolution.pci.commun.domaine.valeur.Acteur;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.commun.infrastructure.locataire.PorteeLocataire;
import ca.vinaitsolution.pci.soutien.application.port.BilletsDemandeurLecture;
import ca.vinaitsolution.pci.soutien.application.vue.BilletVue;
import ca.vinaitsolution.pci.soutien.application.vue.ResumeBilletVue;
import ca.vinaitsolution.pci.soutien.domaine.valeur.BilletId;
import ca.vinaitsolution.pci.soutien.infrastructure.persistance.depot.BilletDepot;
import ca.vinaitsolution.pci.soutien.infrastructure.persistance.mappeur.SoutienPersistanceMappeur;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Optional;

/** Billets de la personne connectée (ST-68, CA-3), dans la portée de son tenant. */
@Repository
public class BilletsDemandeurLectureAdaptateur implements BilletsDemandeurLecture {

    private final BilletDepot billets;
    private final LectureBilletsAdaptateur lecture;
    private final PorteeLocataire portee;

    public BilletsDemandeurLectureAdaptateur(BilletDepot billets, LectureBilletsAdaptateur lecture, PorteeLocataire portee) {
        this.billets = billets;
        this.lecture = lecture;
        this.portee = portee;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ResumeBilletVue> lister(LocataireId locataire, Acteur demandeur, Pagination pagination, Instant maintenant) {
        portee.appliquer(locataire);
        var page = billets.findByLocataireIdAndDemandeurOrderByCreeLeDescIdAsc(locataire.valeur(), demandeur.sujet(),
                PageRequest.of(pagination.page() - 1, pagination.taille()));
        return new Page<>(page.getContent().stream().map(billet -> SoutienPersistanceMappeur.resume(billet, maintenant)).toList(),
                pagination.page(), pagination.taille(), page.getTotalElements());
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<BilletVue> lire(LocataireId locataire, Acteur demandeur, BilletId billet, Instant maintenant) {
        portee.appliquer(locataire);
        return billets.findByLocataireIdAndIdAndDemandeur(locataire.valeur(), billet.valeur(), demandeur.sujet())
                .map(trouve -> lecture.detail(trouve, maintenant));
    }
}
