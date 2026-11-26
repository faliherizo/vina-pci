package ca.vinaitsolution.pci.identite.application.port;

import ca.vinaitsolution.pci.commun.application.annotation.ReferentielBorne;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.identite.application.vue.IdentiteExterneRattacheeVue;
import ca.vinaitsolution.pci.identite.domaine.valeur.UtilisateurId;

import java.util.List;

public interface IdentitesExternesLecture {

    @ReferentielBorne
    List<IdentiteExterneRattacheeVue> duCompte(LocataireId locataire, UtilisateurId utilisateur);
}
