package ca.vinaitsolution.pci.soutien.application.port;

import ca.vinaitsolution.pci.commun.domaine.valeur.Acteur;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.soutien.application.vue.CaptureStockeeVue;
import ca.vinaitsolution.pci.soutien.domaine.valeur.BilletId;

import java.util.Optional;

/** Capture d'un billet de la personne connectée, dans la portée de son tenant. */
public interface CapturesLecture {

    Optional<CaptureStockeeVue> duDemandeur(LocataireId locataire, Acteur demandeur, BilletId billet);
}
