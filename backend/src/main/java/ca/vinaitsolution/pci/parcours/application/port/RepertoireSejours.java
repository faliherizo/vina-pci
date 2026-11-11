package ca.vinaitsolution.pci.parcours.application.port;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.parcours.application.vue.SejourRefVue;

import java.util.Optional;

/** Port publié aux autres modules (ST-01 bis) : le séjour de ce numéro de visite dans cette installation, s'il existe. */
public interface RepertoireSejours {

    Optional<SejourRefVue> parNumero(LocataireId locataire, String installationId, String numeroVisite);
}
