package ca.vinaitsolution.pci.commun.application.port;

import ca.vinaitsolution.pci.commun.application.vue.PermissionsEffectivesVue;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;

/** Permissions d'un utilisateur du tenant, résolues côté serveur à chaque requête (MT-07, module identite). */
public interface ResolutionPermissions {

    PermissionsEffectivesVue permissions(LocataireId locataire, String sujet);
}
