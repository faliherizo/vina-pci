package ca.vinaitsolution.pci.parcours.application.port;

import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.parcours.application.vue.SejourRefVue;

import java.time.LocalDateTime;
import java.util.Optional;

/** Port publié aux autres modules (ST-01 bis, ST-03) : un séjour du tenant, par numéro de visite ou par identifiant. */
public interface RepertoireSejours {

    Optional<SejourRefVue> parNumero(LocataireId locataire, String installationId, String numeroVisite);

    /** Le séjour de cet identifiant (UUID textuel) dans le tenant, s'il existe. */
    Optional<SejourRefVue> parId(LocataireId locataire, String sejourId);

    /** Séjour du patient (UUID textuel) en cours à ce moment (admis avant, pas encore sorti), le plus récent s'il y en a plusieurs. */
    Optional<SejourRefVue> enCoursLe(LocataireId locataire, String patientId, LocalDateTime moment);
}
