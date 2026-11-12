package ca.vinaitsolution.pci.surveillance.application.requete.gestionnaire;

import ca.vinaitsolution.pci.commun.application.annotation.ReferentielBorne;
import ca.vinaitsolution.pci.commun.application.port.PorteeUtilisateur;
import ca.vinaitsolution.pci.surveillance.application.port.SurveillanceLecture;
import ca.vinaitsolution.pci.surveillance.application.requete.LireCasRequete;
import ca.vinaitsolution.pci.surveillance.application.vue.CasDetailVue;
import ca.vinaitsolution.pci.surveillance.domaine.exception.CasIntrouvable;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.CasId;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.PermissionSurveillance;

import java.util.Optional;
import java.util.Set;
import java.util.UUID;

/** Détail d'un cas et historique de ses décisions (ST-02, CA-3, CA-8) : hors de la portée, il répond comme absent (404). */
public class LireCasGestionnaire {

    private final SurveillanceLecture lecture;
    private final PorteeUtilisateur portee;

    public LireCasGestionnaire(SurveillanceLecture lecture, PorteeUtilisateur portee) {
        this.lecture = lecture;
        this.portee = portee;
    }

    /** Détail unique dont l'historique est borné à 200 décisions par le port de lecture : aucune pagination n'y ajoute rien. */
    @ReferentielBorne
    public CasDetailVue traiter(LireCasRequete requete) {
        Optional<Set<UUID>> autorisees = portee.installationsAutorisees(PermissionSurveillance.LIRE.code());
        return lecture.cas(requete.locataire(), new CasId(requete.cas()))
                .filter(detail -> autorisees.isEmpty() || detail.cas().constat().installationId()
                        .filter(installation -> autorisees.get().contains(installation)).isPresent())
                .orElseThrow(CasIntrouvable::new);
    }
}
