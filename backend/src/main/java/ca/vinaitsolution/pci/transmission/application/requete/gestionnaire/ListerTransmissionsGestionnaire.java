package ca.vinaitsolution.pci.transmission.application.requete.gestionnaire;

import ca.vinaitsolution.pci.commun.application.pagination.Page;
import ca.vinaitsolution.pci.commun.application.port.PorteeUtilisateur;
import ca.vinaitsolution.pci.transmission.application.critere.CriteresFileTransmissions;
import ca.vinaitsolution.pci.transmission.application.port.TransmissionLecture;
import ca.vinaitsolution.pci.transmission.application.requete.ListerTransmissionsRequete;
import ca.vinaitsolution.pci.transmission.application.vue.TransmissionVue;
import ca.vinaitsolution.pci.transmission.domaine.valeur.DestinationTransmission;
import ca.vinaitsolution.pci.transmission.domaine.valeur.PermissionTransmission;

import java.util.List;

/**
 * File des transmissions du tenant, paginée côté serveur (ST-07 a, règle 4), filtrable sur un statut et une destination (ST-76).
 * Refus par défaut : sans `transmission.administrer`, la file se limite aux déclarations destinées à SI-SPIN, les seules qu'une
 * conseillère saisit à la main ; les renvois au système d'admission (ST-28) n'y paraissent pas.
 */
public class ListerTransmissionsGestionnaire {

    private final TransmissionLecture lecture;
    private final PorteeUtilisateur portee;

    public ListerTransmissionsGestionnaire(TransmissionLecture lecture, PorteeUtilisateur portee) {
        this.lecture = lecture;
        this.portee = portee;
    }

    public Page<TransmissionVue> traiter(ListerTransmissionsRequete requete) {
        CriteresFileTransmissions criteres = CriteresFileTransmissions.depuis(requete.statut(), requete.destination());
        if (estAdministrateur()) {
            return lecture.lister(requete.locataire(), criteres, requete.pagination());
        }
        return criteres.limitesA(DestinationTransmission.SI_SPIN)
                .map(limites -> lecture.lister(requete.locataire(), limites, requete.pagination()))
                .orElseGet(() -> new Page<>(List.of(), requete.pagination().page(), requete.pagination().taille(), 0));
    }

    /** La file n'est pas rattachée à une installation : la permission détenue sur l'une d'elles suffit, comme pour la route. */
    private boolean estAdministrateur() {
        return portee.installationsAutorisees(PermissionTransmission.ADMINISTRER.code()).map(installations -> !installations.isEmpty())
                .orElse(true);
    }
}
