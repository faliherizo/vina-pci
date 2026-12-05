package ca.vinaitsolution.pci.integration.application.requete.gestionnaire;

import ca.vinaitsolution.pci.commun.application.pagination.Page;
import ca.vinaitsolution.pci.integration.application.port.RepriseLecture;
import ca.vinaitsolution.pci.integration.application.requete.ListerRejetsRepriseRequete;
import ca.vinaitsolution.pci.integration.application.vue.LigneRejeteeVue;
import ca.vinaitsolution.pci.integration.domaine.exception.RepriseIntrouvable;
import ca.vinaitsolution.pci.integration.domaine.valeur.RepriseId;

/** Lignes rejetées d'une reprise, paginées par numéro (ST-47) ; une reprise d'un autre tenant est introuvable. */
public class ListerRejetsRepriseGestionnaire {

    private final RepriseLecture lecture;

    public ListerRejetsRepriseGestionnaire(RepriseLecture lecture) {
        this.lecture = lecture;
    }

    public Page<LigneRejeteeVue> traiter(ListerRejetsRepriseRequete requete) {
        return lecture.rejets(requete.locataire(), new RepriseId(requete.reprise()), requete.pagination())
                .orElseThrow(RepriseIntrouvable::new);
    }
}
