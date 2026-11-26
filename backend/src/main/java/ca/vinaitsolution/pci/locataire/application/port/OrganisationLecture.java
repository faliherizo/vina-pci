package ca.vinaitsolution.pci.locataire.application.port;

import ca.vinaitsolution.pci.commun.application.annotation.ReferentielBorne;
import ca.vinaitsolution.pci.commun.application.annotation.RegistrePlateforme;
import ca.vinaitsolution.pci.locataire.application.vue.OrganisationListeeVue;
import ca.vinaitsolution.pci.locataire.application.vue.OrganisationVue;
import ca.vinaitsolution.pci.locataire.domaine.valeur.CodeLocataire;

import java.util.List;
import java.util.Optional;

/** Organisation ouverte à la connexion (tenant actif, fournisseur actif), par son code. */
@RegistrePlateforme
public interface OrganisationLecture {

    Optional<OrganisationVue> parCode(CodeLocataire code);

    /** Organisations que l'éditeur a rendues visibles dans la liste (masquées par défaut), au plus {@link ReferentielBorne#MAXIMUM}. */
    @ReferentielBorne
    List<OrganisationListeeVue> visibles();
}
