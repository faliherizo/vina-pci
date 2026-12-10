package ca.vinaitsolution.pci.soutien.infrastructure.persistance.adaptateur;

import ca.vinaitsolution.pci.commun.domaine.valeur.Acteur;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.commun.infrastructure.locataire.PorteeLocataire;
import ca.vinaitsolution.pci.soutien.application.port.CapturesLecture;
import ca.vinaitsolution.pci.soutien.application.vue.CaptureStockeeVue;
import ca.vinaitsolution.pci.soutien.domaine.valeur.BilletId;
import ca.vinaitsolution.pci.soutien.infrastructure.persistance.depot.BilletDepot;
import ca.vinaitsolution.pci.soutien.infrastructure.persistance.depot.CaptureBilletDepot;
import ca.vinaitsolution.pci.soutien.infrastructure.persistance.mappeur.SoutienPersistanceMappeur;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

/** Capture d'un billet relue par son demandeur, dans la portée de son tenant (ADR 0060). */
@Repository
public class CapturesDemandeurAdaptateur implements CapturesLecture {

    private final BilletDepot billets;
    private final CaptureBilletDepot captures;
    private final PorteeLocataire portee;

    public CapturesDemandeurAdaptateur(BilletDepot billets, CaptureBilletDepot captures, PorteeLocataire portee) {
        this.billets = billets;
        this.captures = captures;
        this.portee = portee;
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<CaptureStockeeVue> duDemandeur(LocataireId locataire, Acteur demandeur, BilletId billet) {
        portee.appliquer(locataire);
        return billets.findByLocataireIdAndIdAndDemandeur(locataire.valeur(), billet.valeur(), demandeur.sujet())
                .flatMap(trouve -> captures.findByLocataireIdAndBilletId(locataire.valeur(), billet.valeur()))
                .map(SoutienPersistanceMappeur::capture);
    }
}
