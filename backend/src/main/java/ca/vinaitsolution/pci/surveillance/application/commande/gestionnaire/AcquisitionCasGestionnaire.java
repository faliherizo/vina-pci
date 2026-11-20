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
 * détecté) ou du séjour en cours à la date de début (cas déclaré) ; ce même séjour est conservé sur le cas (ST-16 b, ADR 0027).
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

    /** Séjour en cours au début d'un cas déclaré (ST-17 pour l'acquisition, ST-16 b règle 8 pour le rattachement). */
    public Optional<SejourRefVue> sejourEnCours(LocataireId locataire, UUID patient, LocalDate debut) {
        return sejours.enCoursLe(locataire, patient.toString(), debut.atStartOfDay());
    }
}
