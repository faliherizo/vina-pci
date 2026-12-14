package ca.vinaitsolution.pci.organisation.infrastructure.persistance.adaptateur;

import ca.vinaitsolution.pci.commun.application.annotation.ReferentielBorne;
import ca.vinaitsolution.pci.commun.domaine.valeur.LocataireId;
import ca.vinaitsolution.pci.commun.infrastructure.locataire.PorteeLocataire;
import ca.vinaitsolution.pci.organisation.application.port.InstallationLecture;
import ca.vinaitsolution.pci.organisation.application.vue.InstallationVue;
import ca.vinaitsolution.pci.organisation.application.vue.UniteVue;
import ca.vinaitsolution.pci.organisation.domaine.valeur.InstallationId;
import ca.vinaitsolution.pci.organisation.infrastructure.persistance.depot.InstallationDepot;
import ca.vinaitsolution.pci.organisation.infrastructure.persistance.depot.UniteDepot;
import ca.vinaitsolution.pci.organisation.infrastructure.persistance.jpa.InstallationJpa;
import ca.vinaitsolution.pci.organisation.infrastructure.persistance.mappeur.OrganisationMappeur;
import org.springframework.data.domain.Limit;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public class InstallationLectureAdaptateur implements InstallationLecture {

    private final InstallationDepot installations;
    private final UniteDepot unites;
    private final PorteeLocataire portee;

    public InstallationLectureAdaptateur(InstallationDepot installations, UniteDepot unites, PorteeLocataire portee) {
        this.installations = installations;
        this.unites = unites;
        this.portee = portee;
    }

    @Override
    @ReferentielBorne
    @Transactional(readOnly = true)
    public List<InstallationVue> lister(LocataireId locataire, LocalDate aujourdhui) {
        portee.appliquer(locataire);
        return installations.findByLocataireIdOrderByCodeAsc(locataire.valeur(), Limit.of(ReferentielBorne.MAXIMUM)).stream()
                .map(ligne -> OrganisationMappeur.vue(ligne, aujourdhui)).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<InstallationVue> parIdentifiant(LocataireId locataire, InstallationId id, LocalDate aujourdhui) {
        portee.appliquer(locataire);
        return installations.findById(new InstallationJpa.Cle(locataire.valeur(), id.valeur()))
                .map(ligne -> OrganisationMappeur.vue(ligne, aujourdhui));
    }

    @Override
    @ReferentielBorne
    @Transactional(readOnly = true)
    public List<UniteVue> unites(LocataireId locataire, InstallationId installation) {
        portee.appliquer(locataire);
        return unites.findByLocataireIdAndInstallationIdOrderByCodeAsc(locataire.valeur(), installation.valeur(),
                Limit.of(ReferentielBorne.MAXIMUM)).stream().map(OrganisationMappeur::vue).toList();
    }

    @Override
    @ReferentielBorne
    @Transactional(readOnly = true)
    public List<UniteVue> unites(LocataireId locataire, InstallationVue installation) {
        return unites(locataire, new InstallationId(installation.id()));
    }
}
