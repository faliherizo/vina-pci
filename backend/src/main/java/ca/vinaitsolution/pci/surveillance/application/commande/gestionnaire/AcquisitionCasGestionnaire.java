package ca.vinaitsolution.pci.surveillance.application.commande.gestionnaire;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.parcours.application.port.RepertoireSejours;
import ca.vinaitsolution.pci.parcours.application.vue.SejourRefVue;
import ca.vinaitsolution.pci.surveillance.domaine.port.ParametresSurveillanceRepository;
import ca.vinaitsolution.pci.surveillance.domaine.valeur.AcquisitionCas;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

/**
 * Acquisition d'un cas à sa création (ST-17, règle 4, ADR 0025) : seuil du tenant appliqué à l'admission du séjour du résultat (cas
 * détecté) ou du séjour en cours à la date de début (cas déclaré).
 */
public class AcquisitionCasGestionnaire {

    private final ParametresSurveillanceRepository parametres;
    private final RepertoireSejours sejours;

    public AcquisitionCasGestionnaire(ParametresSurveillanceRepository parametres, RepertoireSejours sejours) {
        this.parametres = parametres;
        this.sejours = sejours;
    }

    public AcquisitionCas pourResultat(LocataireId locataire, Optional<SejourRefVue> sejour, LocalDateTime preleveLe) {
        return parametres.charger(locataire).acquisition().acquisition(sejour.map(SejourRefVue::admisLe), preleveLe);
    }

    public AcquisitionCas pourDeclaration(LocataireId locataire, UUID patient, LocalDate debut) {
        LocalDateTime moment = debut.atStartOfDay();
        return parametres.charger(locataire).acquisition().acquisition(sejours.enCoursLe(locataire, patient.toString(), moment)
                .map(SejourRefVue::admisLe), moment);
    }
}
