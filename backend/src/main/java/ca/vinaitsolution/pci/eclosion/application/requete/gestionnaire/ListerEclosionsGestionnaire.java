package ca.vinaitsolution.pci.eclosion.application.requete.gestionnaire;

import ca.vinaitsolution.pci.commun.application.pagination.Page;
import ca.vinaitsolution.pci.commun.application.port.PorteeUtilisateur;
import ca.vinaitsolution.pci.eclosion.application.port.EclosionLecture;
import ca.vinaitsolution.pci.eclosion.application.requete.ListerEclosionsRequete;
import ca.vinaitsolution.pci.eclosion.application.vue.EclosionVue;
import ca.vinaitsolution.pci.eclosion.domaine.valeur.InstallationRef;
import ca.vinaitsolution.pci.eclosion.domaine.valeur.PermissionEclosion;

import java.util.stream.Collectors;

/** Registre des éclosions touchant une installation visible (ST-06, CA-5), paginé côté serveur. */
public class ListerEclosionsGestionnaire {

    private final EclosionLecture lecture;
    private final PorteeUtilisateur portee;

    public ListerEclosionsGestionnaire(EclosionLecture lecture, PorteeUtilisateur portee) {
        this.lecture = lecture;
        this.portee = portee;
    }

    public Page<EclosionVue> traiter(ListerEclosionsRequete requete) {
        return lecture.eclosions(requete.locataire(), new EclosionLecture.FiltreEclosions(
                portee.installationsAutorisees(PermissionEclosion.LIRE.code()).map(installations -> installations.stream()
                        .map(InstallationRef::new).collect(Collectors.toUnmodifiableSet())), requete.estOuverte()),
                requete.pagination());
    }
}
