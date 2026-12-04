package ca.vinaitsolution.pci.organisation.application.port;

import ca.vinaitsolution.pci.commun.application.annotation.ReferentielBorne;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.organisation.application.vue.InstallationVue;
import ca.vinaitsolution.pci.organisation.application.vue.UniteVue;
import ca.vinaitsolution.pci.organisation.domaine.valeur.InstallationId;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/** Projections de la structure du tenant (référentiels bornés à 200). */
public interface InstallationLecture {

    @ReferentielBorne
    List<InstallationVue> lister(LocataireId locataire, LocalDate aujourdhui);

    Optional<InstallationVue> parIdentifiant(LocataireId locataire, InstallationId id, LocalDate aujourdhui);

    @ReferentielBorne
    List<UniteVue> unites(LocataireId locataire, InstallationId installation);

    /**
     * Unités d'une installation publiée (ST-36 b), pour les modules qui ne connaissent pas `InstallationId` ; méthode abstraite et non
     * par défaut, pour que l'appel traverse la transaction de l'adaptateur (portée du tenant).
     */
    @ReferentielBorne
    List<UniteVue> unites(LocataireId locataire, InstallationVue installation);
}
