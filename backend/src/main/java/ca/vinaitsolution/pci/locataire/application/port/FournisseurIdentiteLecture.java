package ca.vinaitsolution.pci.locataire.application.port;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.locataire.application.vue.ReglageFournisseurVue;

import java.util.Optional;

/** Fournisseur du tenant, actif ou non (console de l'éditeur). */
public interface FournisseurIdentiteLecture {

    Optional<ReglageFournisseurVue> duLocataire(LocataireId locataire);
}
