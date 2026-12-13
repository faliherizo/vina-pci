package ca.vinaitsolution.pci.transmission.application.requete.gestionnaire;

import ca.vinaitsolution.pci.commun.application.pagination.Page;
import ca.vinaitsolution.pci.commun.domaine.exception.ErreurChamp;
import ca.vinaitsolution.pci.commun.domaine.exception.ValidationEchouee;
import ca.vinaitsolution.pci.transmission.application.port.TransmissionLecture;
import ca.vinaitsolution.pci.transmission.application.requete.ListerTransmissionsRequete;
import ca.vinaitsolution.pci.transmission.application.vue.TransmissionVue;
import ca.vinaitsolution.pci.transmission.domaine.valeur.StatutTransmission;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

/** File des transmissions du tenant, paginée côté serveur (ST-07 a, règle 4), filtrable sur un statut connu (ST-76). */
public class ListerTransmissionsGestionnaire {

    static final String STATUT_INVALIDE = "transmission.statut-invalide";

    private final TransmissionLecture lecture;

    public ListerTransmissionsGestionnaire(TransmissionLecture lecture) {
        this.lecture = lecture;
    }

    public Page<TransmissionVue> traiter(ListerTransmissionsRequete requete) {
        return lecture.lister(requete.locataire(), statut(requete.statut()), requete.pagination());
    }

    private static Optional<StatutTransmission> statut(Optional<String> demande) {
        Optional<String> texte = demande.map(String::strip).filter(valeur -> !valeur.isEmpty());
        Optional<StatutTransmission> statut = texte.flatMap(valeur -> Arrays.stream(StatutTransmission.values())
                .filter(connu -> connu.name().equals(valeur)).findFirst());
        if (texte.isPresent() && statut.isEmpty()) {
            throw new ValidationEchouee(List.of(new ErreurChamp("statut", STATUT_INVALIDE)));
        }
        return statut;
    }
}
