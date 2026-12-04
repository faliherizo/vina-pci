package ca.vinaitsolution.pci.organisation.application.port;

import ca.vinaitsolution.pci.commun.application.annotation.ReferentielBorne;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.organisation.application.vue.ClienteleVue;

import java.util.List;

/**
 * Port publié aux autres modules (ST-36 b) : clientèles des unités, valeurs du catalogue que le tenant a désigné, retirées comprises ;
 * vide si aucun n'est désigné.
 */
public interface Clienteles {

    @ReferentielBorne
    List<ClienteleVue> clienteles(LocataireId locataire);
}
