package ca.vinaitsolution.pci.organisation.application.port;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.organisation.application.vue.InstallationVue;
import ca.vinaitsolution.pci.organisation.application.vue.UniteVue;

import java.util.Optional;

/** Port publié aux autres modules : une installation du tenant, son état d'activité évalué aujourd'hui. */
public interface RepertoireInstallations {

    /** Vide si l'identifiant (UUID textuel) ne désigne aucune installation du tenant. */
    Optional<InstallationVue> installation(LocataireId locataire, String installationId);

    /** Installation de ce code dans le tenant (ST-30 : établissement reçu dans un message) ; vide si aucune ne le porte. */
    Optional<InstallationVue> installationDeCode(LocataireId locataire, String code);

    /** Unité de ce code dans l'installation (UUID textuel) du tenant ; vide si l'une ou l'autre est inconnue (ST-01). */
    Optional<UniteVue> unite(LocataireId locataire, String installationId, String codeUnite);
}
