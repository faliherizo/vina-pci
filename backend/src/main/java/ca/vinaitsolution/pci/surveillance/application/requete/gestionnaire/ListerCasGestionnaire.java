package ca.vinaitsolution.pci.surveillance.application.requete.gestionnaire;

import ca.vinaitsolution.pci.commun.application.pagination.Page;
import ca.vinaitsolution.pci.commun.application.port.PorteeUtilisateur;
import ca.vinaitsolution.pci.surveillance.application.port.SurveillanceLecture;
import ca.vinaitsolution.pci.surveillance.application.requete.ListerCasRequete;
import ca.vinaitsolution.pci.surveillance.application.vue.CasVue;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.InstallationRef;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.PermissionSurveillance;

import java.util.stream.Collectors;

/** Cas candidats des installations visibles par l'utilisateur (ST-03, CA-6), paginés côté serveur. */
public class ListerCasGestionnaire {

    private final SurveillanceLecture lecture;
    private final PorteeUtilisateur portee;

    public ListerCasGestionnaire(SurveillanceLecture lecture, PorteeUtilisateur portee) {
        this.lecture = lecture;
        this.portee = portee;
    }

    public Page<CasVue> traiter(ListerCasRequete requete) {
        return lecture.cas(requete.locataire(), portee.installationsAutorisees(PermissionSurveillance.LIRE.code())
                .map(installations -> installations.stream().map(InstallationRef::new).collect(Collectors.toUnmodifiableSet())),
                requete.pagination());
    }
}
