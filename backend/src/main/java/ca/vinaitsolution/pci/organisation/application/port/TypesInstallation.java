package ca.vinaitsolution.pci.organisation.application.port;

import ca.vinaitsolution.pci.commun.application.annotation.ReferentielBorne;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.organisation.application.vue.TypeInstallationVue;

import java.util.List;

/** Types d'installation du tenant (catalogue {@code type-installation}, module referentiel) ; vide si le catalogue n'existe pas. */
public interface TypesInstallation {

    @ReferentielBorne
    List<TypeInstallationVue> types(LocataireId locataire);
}
