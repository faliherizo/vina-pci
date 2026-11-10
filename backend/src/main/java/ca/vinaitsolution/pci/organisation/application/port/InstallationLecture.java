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
}
